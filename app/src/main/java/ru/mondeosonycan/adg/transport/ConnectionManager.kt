package ru.mondeosonycan.adg.transport

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import ru.mondeosonycan.adg.settings.ConnectionSettings
import ru.mondeosonycan.adg.settings.ConnectionType
import ru.mondeosonycan.adg.settings.Settings

/**
 * Keeps the link to the cluster adapter up: follows the chosen connection type and device,
 * and retries every [RETRY_DELAY_MS] while the adapter is not reachable.
 */
class ConnectionManager(
    context: Context,
    private val scope: CoroutineScope,
    private val settings: Settings,
    private val usb: UsbSerialTransport,
    private val bluetooth: BluetoothTransport,
    private val stand: TcpTransport,
) {

    private val context: Context = context.applicationContext

    /** The link status of the chosen connection type. */
    val state: StateFlow<ConnectionState> = combine(
        settings.connection,
        usb.status,
        bluetooth.status,
        stand.status,
    ) { chosen, usbStatus, bluetoothStatus, standStatus ->
        ConnectionState(
            chosen,
            when (chosen.type) {
                ConnectionType.USB -> usbStatus
                ConnectionType.BLUETOOTH -> bluetoothStatus
                ConnectionType.DEMO_STAND -> standStatus
                ConnectionType.NOT_SELECTED -> TransportStatus.Idle
            }
        )
    }.stateIn(scope, SharingStarted.Eagerly, ConnectionState())

    /** Whether frames can be sent right now. */
    val isConnected: StateFlow<Boolean> = state.map { it.isConnected }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.Eagerly, false)

    /**
     * The lines the adapter sent on the open link. Only the chosen transport is ever connected,
     * so the lines of both simply come together here.
     */
    val incoming: Flow<String> = merge(usb.incoming, bluetooth.incoming, stand.incoming)

    /**
     * The adapter on the open link speaks protocol v2 (see AdapterWire): a message to the cluster goes to it
     * as a whole, and it answers the flow control of the cluster itself.
     */
    val isV2: StateFlow<Boolean> = combine(settings.connection, usb.hello, bluetooth.hello, stand.hello) { chosen, usbHello, bluetoothHello, standHello ->
        when (chosen.type) {
            ConnectionType.USB -> usbHello != null
            ConnectionType.BLUETOOTH -> bluetoothHello != null
            ConnectionType.DEMO_STAND -> standHello != null
            ConnectionType.NOT_SELECTED -> false
        }
    }.distinctUntilChanged().stateIn(scope, SharingStarted.Eagerly, false)

    private val _resync = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /**
     * The adapter was reset while the link stayed up: over Bluetooth the module keeps the connection, and
     * nothing but the uptime in the HELLO of the adapter tells it. It keeps nothing of what the app sent
     * before — the frames, the texts, the mode —, and the app sends it all anew, as after a reconnect.
     */
    val resync: SharedFlow<Unit> = _resync.asSharedFlow()

    init {
        scope.launch {
            var previous: AdapterHello? = null
            merge(usb.hello, bluetooth.hello, stand.hello).collect { current ->
                if (AdapterWire.wasReset(previous, current)) _resync.tryEmit(Unit)
                previous = current
            }
        }
    }

    private var work: Job? = null
    private var usbReceiver: BroadcastReceiver? = null

    /** Keeps a slow connection attempt from being started twice. */
    private val attempt = Mutex()

    fun start() {
        if (work != null) return
        usbReceiver = watchUsbDevices()
        work = scope.launch {
            settings.connection.collectLatest {
                // The chosen device or the connection type changed, the old link is of no use anymore
                usb.close()
                bluetooth.close()
                stand.close()
                while (true) {
                    connectIfNeeded()
                    delay(RETRY_DELAY_MS)
                }
            }
        }
    }

    fun stop() {
        work?.cancel()
        work = null
        usbReceiver?.let { context.unregisterReceiver(it) }
        usbReceiver = null
        scope.launch {
            usb.close()
            bluetooth.close()
            stand.close()
        }
    }

    private suspend fun connectIfNeeded() {
        if (state.value.isConnected) return
        val transport = transportFor(settings.connection.value) ?: return
        if (!attempt.tryLock()) return
        try {
            transport.connect()
        } finally {
            attempt.unlock()
        }
    }

    private fun transportFor(chosen: ConnectionSettings): Transport? = when (chosen.type) {
        ConnectionType.USB -> usb
        ConnectionType.BLUETOOTH -> bluetooth
        ConnectionType.DEMO_STAND -> stand
        ConnectionType.NOT_SELECTED -> null
    }

    private fun watchUsbDevices(): BroadcastReceiver {
        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        // The system sends these, no matter whether the app is in the foreground
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    UsbManager.ACTION_USB_DEVICE_ATTACHED -> scope.launch { connectIfNeeded() }
                    UsbManager.ACTION_USB_DEVICE_DETACHED -> scope.launch {
                        if (usb.status.value is TransportStatus.Connected) usb.close()
                    }
                }
            }
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        return receiver
    }

    /** Writes one frame to the cluster, dropped while the link is down; see [Transport.send] for what it returns. */
    suspend fun send(frame: String): Int {
        val transport = transportFor(settings.connection.value) ?: return -1
        return if (transport.status.value is TransportStatus.Connected) transport.send(frame) else -1
    }

    /** The user has picked a USB port; asks for access when it is needed and connects to it. */
    fun connectToUsbPort(target: UsbSerialDevices.SerialPort) {
        settings.selectUsbDevice(target.device.deviceId, target.portNumber)
        if (!UsbSerialDevices.usbManager(context).hasPermission(target.device)) {
            usb.requestAccess(target)
        }
    }

    /** The answer of the user to a USB access request, see [UsbSerialTransport.requestAccess]. */
    fun onUsbPermission(granted: Boolean) {
        scope.launch { usb.onPermissionResult(granted) }
    }

    companion object {
        private const val RETRY_DELAY_MS = 2_000L
    }
}
