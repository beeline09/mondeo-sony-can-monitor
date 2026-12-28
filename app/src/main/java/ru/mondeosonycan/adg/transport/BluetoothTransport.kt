package ru.mondeosonycan.adg.transport

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import ru.mondeosonycan.adg.settings.Settings
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/** Bluetooth link to the cluster adapter over the Serial Port Profile. */
class BluetoothTransport(
    private val context: Context,
    private val settings: Settings,
) : Transport {

    private val adapter: BluetoothAdapter?
        get() = (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter

    /** Owns the reading coroutine, as it has to outlive the call that opened the link. */
    private val linkScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeLock = Mutex()

    @Volatile
    private var link: BluetoothSocket? = null
    private var output: OutputStream? = null

    private val _status = MutableStateFlow<TransportStatus>(TransportStatus.Idle)
    override val status: StateFlow<TransportStatus> = _status.asStateFlow()

    private val _incoming = MutableSharedFlow<String>(
        extraBufferCapacity = INCOMING_BUFFER,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val incoming: SharedFlow<String> = _incoming

    /** Over Bluetooth the lines end with a single CR, see [AdapterWire]. */
    private val wire = AdapterWire({ _incoming.tryEmit(it) })

    /** What the adapter told about itself; see [AdapterWire.hello]. */
    val hello: StateFlow<AdapterHello?> = wire.hello

    override suspend fun connect(): Boolean {
        val address = settings.connection.value.bluetoothAddress
        if (address.isBlank()) {
            _status.value = TransportStatus.Idle
            return false
        }
        if (!hasConnectPermission()) {
            _status.value = TransportStatus.PermissionRequired
            return false
        }
        // The socket is told to be connected by nothing before Android 14, so it is kept track of here
        if (link != null) return true
        val bluetooth = adapter
        if (bluetooth == null || !bluetooth.isEnabled) {
            _status.value = TransportStatus.Error("Bluetooth is off")
            return false
        }
        return try {
            open(bluetooth, address)
        } catch (e: SecurityException) {
            _status.value = TransportStatus.PermissionRequired
            false
        }
    }

    /** Opening an RFCOMM socket blocks for seconds when the adapter is absent, hence the timeout. */
    private suspend fun open(adapter: BluetoothAdapter, address: String): Boolean = coroutineScope {
        _status.value = TransportStatus.Connecting
        val device = try {
            adapter.getRemoteDevice(address)
        } catch (e: IllegalArgumentException) {
            _status.value = TransportStatus.Error("Invalid Bluetooth address")
            return@coroutineScope false
        }
        val socket = try {
            device.createRfcommSocketToServiceRecord(SPP_UUID)
        } catch (e: IOException) {
            _status.value = TransportStatus.Error("connection failed: ${e.message}")
            return@coroutineScope false
        }
        val attempt = async(Dispatchers.IO) {
            try {
                socket.connect()
                true
            } catch (e: Exception) {
                // Not reachable right now, or the permission was revoked in the meantime
                false
            }
        }
        // Closing the socket is the only way to interrupt a connect() that hangs
        val connected = withTimeoutOrNull(CONNECT_TIMEOUT_MS) { attempt.await() } ?: false
        if (!connected) {
            close(socket)
            _status.value = if (hasConnectPermission()) TransportStatus.WaitingForDevice else TransportStatus.PermissionRequired
            return@coroutineScope false
        }
        try {
            val input = socket.inputStream
            val stream = socket.outputStream
            link = socket
            output = stream
            linkScope.launch { drain(socket, input) }
            // The adapter tells whether it speaks protocol v2; the old one stays with the text
            wire.start(linkScope) { write(stream, it) }
            _status.value = TransportStatus.Connected
            return@coroutineScope true
        } catch (e: IOException) {
            lose("connection failed: ${e.message}")
            return@coroutineScope false
        }
    }

    private fun close(socket: BluetoothSocket) {
        try {
            socket.close()
        } catch (ignored: IOException) {
        }
    }

    /** The adapter's ping and the requests of the cluster are cut into lines; the link lives as long as the read does not fail. */
    private fun drain(socket: BluetoothSocket, input: InputStream) {
        try {
            val buffer = ByteArray(1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                wire.feed(buffer, count)
            }
        } catch (e: IOException) {
            // The link is gone
        }
        // Left unnoticed when the link was closed on purpose
        if (link === socket) lose("connection lost")
    }

    override suspend fun send(frame: String): Int {
        val stream = output ?: return -1
        return try {
            // The original app ended Bluetooth frames with a single CR, the adapter expects it
            // The lock is taken before the writing goes to its own thread, so that frames
            // sent one after another are also written one after another
            val command = wire.encode(frame)
            writeLock.withLock { withContext(Dispatchers.IO) { stream.write(command.bytes); stream.flush() } }
            command.sequence
        } catch (e: IOException) {
            lose("connection lost")
            -1
        }
    }

    /** Writes to the link from the thread of the caller: the negotiation of the wire runs before anything else is sent. */
    private suspend fun write(stream: java.io.OutputStream, bytes: ByteArray) {
        withContext(Dispatchers.IO) { stream.write(bytes); stream.flush() }
    }

    override suspend fun close() {
        val socket = link
        link = null
        output = null
        wire.reset()
        socket?.let(::close)
        _status.value = TransportStatus.Idle
    }

    private fun lose(message: String) {
        val socket = link
        link = null
        output = null
        wire.reset()
        socket?.let(::close)
        _status.value = TransportStatus.Error(message)
    }

    fun hasConnectPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    /** Paired devices, empty while there is no permission to see them. */
    @SuppressLint("MissingPermission")
    fun pairedDevices(): List<BluetoothDevice> {
        if (!hasConnectPermission()) return emptyList()
        return try {
            adapter?.bondedDevices.orEmpty().sortedBy { it.address }
        } catch (e: SecurityException) {
            emptyList()
        }
    }

    companion object {
        /** Serial Port Profile. */
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        private const val CONNECT_TIMEOUT_MS = 12_000L

        /** Lines that may wait for the taker: more than a second of the adapter's fastest talk. */
        private const val INCOMING_BUFFER = 64

        /** The permission the head unit has to grant since Android 12; it is only a name before that. */
        @SuppressLint("InlinedApi")
        const val CONNECT_PERMISSION = Manifest.permission.BLUETOOTH_CONNECT
    }
}
