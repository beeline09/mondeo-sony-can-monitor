package ru.mondeosonycan.adg.transport

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.mondeosonycan.adg.settings.ConnectionType
import ru.mondeosonycan.adg.settings.Settings
import java.io.IOException
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Link to the adapter of the demo stand over TCP: the firmware of the adapter, running on the computer
 * next to the emulator of the instrument cluster. For the app it is the same adapter as over USB:
 * the lines end the same way, and when the firmware is rebuilt the link comes back by itself.
 */
class TcpTransport(
    private val context: Context,
    private val settings: Settings,
) : Transport {

    /** Owns the reading coroutine, as it has to outlive the call that opened the link. */
    private val linkScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeLock = Mutex()

    @Volatile
    private var link: Socket? = null

    /** Held while [link] is up; see [holdWifi]. */
    private var wifiLock: WifiManager.WifiLock? = null

    private val _status = MutableStateFlow<TransportStatus>(TransportStatus.Idle)
    override val status: StateFlow<TransportStatus> = _status.asStateFlow()

    private val _incoming = MutableSharedFlow<String>(
        extraBufferCapacity = INCOMING_BUFFER,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val incoming: SharedFlow<String> = _incoming

    /** The lines end with two CR characters over TCP and USB, see [AdapterWire]. */
    private val wire = AdapterWire({ _incoming.tryEmit(it) })

    /** What the adapter told about itself; see [AdapterWire.hello]. */
    val hello: StateFlow<AdapterHello?> = wire.hello

    override suspend fun connect(): Boolean {
        val chosen = settings.connection.value
        if (chosen.type != ConnectionType.DEMO_STAND || chosen.standHost.isBlank()) {
            _status.value = TransportStatus.Idle
            return false
        }
        if (link != null) return true
        _status.value = TransportStatus.Connecting
        val address = InetSocketAddress(chosen.standHost.trim(), chosen.standPort)
        // Nothing answers while the firmware is being rebuilt: the attempt must not hang
        val socket = withContext(Dispatchers.IO) {
            try {
                Socket().apply {
                    tcpNoDelay = true
                    connect(address, CONNECT_TIMEOUT_MS)
                }
            } catch (e: Exception) {
                null
            }
        }
        if (socket == null) {
            _status.value = TransportStatus.WaitingForDevice
            return false
        }
        try {
            val input: InputStream = socket.getInputStream()
            link = socket
            linkScope.launch { drain(socket, input) }
            // The adapter tells whether it speaks protocol v2; the old one stays with the text
            wire.start(linkScope) { write(socket, it) }
            holdWifi()
            _status.value = TransportStatus.Connected
            return true
        } catch (e: IOException) {
            close(socket)
            _status.value = TransportStatus.Error("connection failed: ${e.message}")
            return false
        }
    }

    /**
     * Keeps the Wi-Fi of the device out of its power saving for as long as the link is up. The cluster waits for
     * the flow control of a message of the phone module only some twenty milliseconds (2026-12-27), and a Wi-Fi
     * that dozes between the beacons answers a ping in fifty to a hundred and fifty; awake, in under ten. The
     * lock of low latency works while the screen is on and the service of the app is in the foreground.
     */
    private fun holdWifi() {
        if (wifiLock != null) return
        val manager = context.applicationContext.getSystemService(WifiManager::class.java) ?: return
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) WifiManager.WIFI_MODE_FULL_LOW_LATENCY else WifiManager.WIFI_MODE_FULL_HIGH_PERF
        wifiLock = try {
            manager.createWifiLock(mode, "ConversPlusStand").apply {
                setReferenceCounted(false)
                acquire()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun releaseWifi() {
        wifiLock?.let { if (it.isHeld) it.release() }
        wifiLock = null
    }

    private fun close(socket: Socket) {
        try {
            socket.close()
        } catch (ignored: IOException) {
        }
    }

    /** The adapter's ping and the requests of the cluster are cut into lines; the link lives as long as the read does not fail. */
    private fun drain(socket: Socket, input: InputStream) {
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
        val socket = link ?: return -1
        return try {
            val command = wire.encode(frame)
            write(socket, command.bytes)
            command.sequence
        } catch (e: IOException) {
            lose("connection lost: ${e.message}")
            -1
        }
    }

    /** The lock is taken before the writing goes to its own thread, so that frames sent one after another are also written one after another. */
    private suspend fun write(socket: Socket, bytes: ByteArray) {
        writeLock.withLock { withContext(Dispatchers.IO) { socket.getOutputStream().write(bytes) } }
    }

    override suspend fun close() {
        val socket = link
        link = null
        wire.reset()
        socket?.let(::close)
        releaseWifi()
        _status.value = TransportStatus.Idle
    }

    private fun lose(message: String) {
        val socket = link
        link = null
        wire.reset()
        socket?.let(::close)
        releaseWifi()
        _status.value = TransportStatus.Error(message)
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 2_000

        /** Lines that may wait for the taker: more than a second of the adapter's fastest talk. */
        private const val INCOMING_BUFFER = 64
    }
}
