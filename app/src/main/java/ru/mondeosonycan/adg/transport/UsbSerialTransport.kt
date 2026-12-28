package ru.mondeosonycan.adg.transport

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbManager
import android.os.Build
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.util.SerialInputOutputManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.mondeosonycan.adg.receivers.UsbPermissionReceiver
import ru.mondeosonycan.adg.settings.Settings
import java.io.IOException

/** USB serial link to the cluster adapter: 115200 baud, 8N1, no handshake lines. */
class UsbSerialTransport(
    private val context: Context,
    private val settings: Settings,
) : Transport {

    private val usbManager = UsbSerialDevices.usbManager(context)
    private val writeLock = Mutex()

    @Volatile
    private var port: UsbSerialPort? = null
    private var inputOutput: SerialInputOutputManager? = null

    /** Id of the device the access was asked for: a refusal is not asked about again while it stays attached. */
    private var askedDeviceId = Settings.NO_USB_DEVICE

    private val _status = MutableStateFlow<TransportStatus>(TransportStatus.Idle)
    override val status: StateFlow<TransportStatus> = _status.asStateFlow()

    private val _incoming = MutableSharedFlow<String>(
        extraBufferCapacity = INCOMING_BUFFER,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val incoming: SharedFlow<String> = _incoming

    /** The lines end with two CR characters over USB, see [AdapterWire]. */
    private val wire = AdapterWire({ _incoming.tryEmit(it) })

    /** What the adapter told about itself; see [AdapterWire.hello]. */
    val hello: StateFlow<AdapterHello?> = wire.hello

    /** Owns the keep-alive of the wire, as it has to outlive the call that opened the link. */
    private val linkScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val listener = object : SerialInputOutputManager.Listener {
        // The adapter's ping and the requests of the cluster arrive here from the reading thread
        override fun onNewData(data: ByteArray) = wire.feed(data)

        override fun onRunError(e: Exception) {
            lose("connection lost: ${e.message}")
        }
    }

    /**
     * Opens the chosen port. The device id can change when the adapter is plugged into another
     * socket, so the adapters the app was made for are recognised by their vendor and product id too.
     */
    override suspend fun connect(): Boolean {
        if (port?.isOpen == true) return true
        val chosen = settings.connection.value
        if (chosen.usbDeviceId == Settings.NO_USB_DEVICE) {
            _status.value = TransportStatus.Idle
            return false
        }
        val target = UsbSerialDevices.find(context, chosen.usbDeviceId, chosen.usbPort)
            ?: UsbSerialDevices.findKnown(context).firstOrNull()
        if (target == null) {
            _status.value = TransportStatus.WaitingForDevice
            return false
        }
        if (!usbManager.hasPermission(target.device)) {
            // Access is asked for by the system dialog, as the original app did, but only once
            // per attachment: a refusal stands until the adapter is plugged in again or picked in the settings
            if (askedDeviceId != target.device.deviceId) requestAccess(target) else _status.value = TransportStatus.PermissionRequired
            return false
        }
        return open(target)
    }

    private suspend fun open(target: UsbSerialDevices.SerialPort): Boolean = withContext(Dispatchers.IO) {
        _status.value = TransportStatus.Connecting
        try {
            val connection = usbManager.openDevice(target.device) ?: throw IOException("open failed")
            val serialPort = target.driver.ports[target.portNumber]
            serialPort.open(connection)
            serialPort.setParameters(BAUD_RATE, UsbSerialPort.DATABITS_8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
            serialPort.rts = false
            serialPort.dtr = false

            port = serialPort
            inputOutput = SerialInputOutputManager(serialPort, listener).apply {
                setReadTimeout(READ_TIMEOUT_MS)
                start()
            }
            // The adapter tells whether it speaks protocol v2; the old one stays with the text
            wire.start(linkScope) { serialPort.write(it, WRITE_TIMEOUT_MS) }
            _status.value = TransportStatus.Connected
            true
        } catch (e: Exception) {
            lose("connection failed: ${e.message}")
            false
        }
    }

    /** Asks the user to allow access to the port; the answer arrives in [onPermissionResult]. */
    fun requestAccess(target: UsbSerialDevices.SerialPort) {
        askedDeviceId = target.device.deviceId
        _status.value = TransportStatus.Connecting
        usbManager.requestPermission(target.device, permissionIntent())
    }

    private fun permissionIntent(): PendingIntent {
        val intent = Intent(context, UsbPermissionReceiver::class.java).setAction(UsbPermissionReceiver.ACTION_GRANT_USB)
        // The system puts the answer into the intent, so the PendingIntent has to be mutable,
        // and a mutable PendingIntent has to be explicit starting from Android 12
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(context, 0, intent, flags)
    }

    suspend fun onPermissionResult(granted: Boolean) {
        if (granted) {
            askedDeviceId = Settings.NO_USB_DEVICE
            connect()
        } else {
            _status.value = TransportStatus.Error("permission denied")
        }
    }

    override suspend fun send(frame: String): Int {
        val serialPort = port ?: return -1
        return try {
            // The original app ended USB frames with two CR characters, the adapter expects them
            // The lock is taken before the writing goes to its own thread, so that frames
            // sent one after another are also written one after another
            val command = wire.encode(frame)
            writeLock.withLock { withContext(Dispatchers.IO) { serialPort.write(command.bytes, WRITE_TIMEOUT_MS) } }
            command.sequence
        } catch (e: Exception) {
            lose("connection lost: ${e.message}")
            -1
        }
    }

    override suspend fun close() {
        wire.reset()
        withContext(Dispatchers.IO) {
            inputOutput?.stop()
            inputOutput = null
            try {
                port?.close()
            } catch (ignored: IOException) {
            }
            port = null
        }
        _status.value = TransportStatus.Idle
    }

    private fun lose(message: String) {
        // Called from the reading thread too, so the reader is left to finish on its own
        wire.reset()
        val deadPort = port
        port = null
        try {
            deadPort?.close()
        } catch (ignored: IOException) {
        }
        _status.value = TransportStatus.Error(message)
    }

    companion object {
        private const val BAUD_RATE = 115200
        private const val WRITE_TIMEOUT_MS = 2000
        private const val READ_TIMEOUT_MS = 500

        /** Lines that may wait for the taker: more than a second of the adapter's fastest talk. */
        private const val INCOMING_BUFFER = 64
    }
}
