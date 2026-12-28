package ru.mondeosonycan.adg

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.services.EndlessService
import ru.mondeosonycan.adg.settings.ConnectionSettings
import ru.mondeosonycan.adg.settings.ConnectionType
import ru.mondeosonycan.adg.transport.BluetoothTransport
import ru.mondeosonycan.adg.transport.UsbSerialDevices
import ru.mondeosonycan.adg.transport.describe
import ru.mondeosonycan.adg.ui.ConnectionScreen
import ru.mondeosonycan.adg.ui.MainScreen
import ru.mondeosonycan.adg.ui.PermissionHint
import ru.mondeosonycan.adg.ui.theme.MondeoTheme

/** Key of [MainActivity]'s flag for the connection settings in the saved state. */
private const val SHOW_CONNECTION = "connection"

class MainActivity : ComponentActivity() {

    private val container: AppContainer get() = application.container

    /** Whether the connection settings are shown in place of the tabs. */
    private val showConnection = mutableStateOf(false)

    /** Bumped whenever a permission might have changed, to rebuild the hints about missing ones. */
    private val permissionRevision = MutableStateFlow(0)

    /** Bumped to list the USB ports and the paired devices anew. */
    private val deviceListRevision = MutableStateFlow(0)

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            permissionRevision.value++
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A turn of the screen or a fold recreates the activity, and the settings stay open
        showConnection.value = savedInstanceState?.getBoolean(SHOW_CONNECTION) ?: false
        // The system starts the app for the attached adapter: offer to pick it right away.
        // Nothing is picked on a fresh install either, and so the settings are the place to start.
        val launchedForAdapter = savedInstanceState == null && startedForUsbDevice(intent)
        if (launchedForAdapter || container.settings.connection.value.type == ConnectionType.NOT_SELECTED) {
            showConnection.value = true
        }
        EndlessService.start(this)

        // The settings close by themselves as soon as the link that was missing comes up
        lifecycleScope.launch {
            var wasConnected = container.connection.isConnected.value
            container.connection.isConnected.collect { connected ->
                if (connected && !wasConnected) showConnection.value = false
                wasConnected = connected
            }
        }

        setContent {
            MondeoTheme { EmulatorApp() }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(SHOW_CONNECTION, showConnection.value)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (startedForUsbDevice(intent)) {
            showConnection.value = true
            deviceListRevision.value++
        }
    }

    override fun onResume() {
        super.onResume()
        permissionRevision.value++
    }

    private fun startedForUsbDevice(intent: Intent?) =
        intent?.action == UsbManager.ACTION_USB_DEVICE_ATTACHED

    private fun missingPermissionHints(): List<PermissionHint> {
        val hints = mutableListOf<PermissionHint>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            hints += PermissionHint(R.string.permission_notifications, R.string.permission_allow) {
                permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        }
        if (!NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)) {
            hints += PermissionHint(R.string.permission_notification_listener, R.string.permission_open_settings) {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        if (container.settings.connection.value.type == ConnectionType.BLUETOOTH && !container.bluetooth.hasConnectPermission()) {
            hints += PermissionHint(R.string.status_bluetooth_permission, R.string.permission_allow) {
                permissionLauncher.launch(arrayOf(BluetoothTransport.CONNECT_PERMISSION))
            }
        }
        val mediaPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(this, mediaPermission) != PackageManager.PERMISSION_GRANTED) {
            hints += PermissionHint(R.string.permission_media, R.string.permission_allow) {
                permissionLauncher.launch(arrayOf(mediaPermission))
            }
        }
        return hints
    }

    @Composable
    private fun EmulatorApp() {
        val emulator by container.state.state.collectAsStateWithLifecycle()
        val connection by container.connection.state.collectAsStateWithLifecycle()
        val settings by container.settings.connection.collectAsStateWithLifecycle()
        val revision by permissionRevision.collectAsStateWithLifecycle()
        val isV2 by container.connection.isV2.collectAsStateWithLifecycle()
        val showSettings by showConnection
        val mp3Mode by container.settings.mp3Mode.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val statusText = remember(connection, isV2) { connection.describe(context, isV2) }

        if (showSettings) {
            BackHandler { showConnection.value = false }
            ConnectionSetup(settings, statusText, revision)
        } else {
            MainScreen(
                state = emulator,
                store = container.state,
                statusText = statusText,
                isConnected = connection.isConnected,
                player = container.player,
                mp3Mode = mp3Mode,
                link = container.link,
                hints = remember(revision, settings.type) { missingPermissionHints() },
                onOpenConnection = { showConnection.value = true },
                onMp3Mode = container.settings::setMp3Mode,
                onHeadUnit = container.settings::setHeadUnit,
                navigator = container.link.navigator,
                volumeStreams = container.settings.volumeStreams,
                streamSteps = container.deviceVolumes.steps,
                onStream = container.settings::setVolumeStream,
            )
        }
    }

    @Composable
    private fun ConnectionSetup(settings: ConnectionSettings, statusText: String, revision: Int) {
        val refresh by deviceListRevision.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val usbPorts by produceState(initialValue = emptyList<UsbSerialDevices.SerialPort>(), refresh, settings.type) {
            value = withContext(Dispatchers.IO) { UsbSerialDevices.list(context) }
        }
        val pairedDevices by produceState(initialValue = emptyList<BluetoothDevice>(), refresh, revision, settings.type) {
            value = container.bluetooth.pairedDevices()
        }

        ConnectionScreen(
            settings = settings,
            statusText = statusText,
            usbPorts = usbPorts,
            bluetoothPermissionGranted = remember(revision) { container.bluetooth.hasConnectPermission() },
            pairedDevices = pairedDevices,
            onSelectType = container.settings::setConnectionType,
            onSelectStand = container.settings::setStandAddress,
            onPickUsbPort = container.connection::connectToUsbPort,
            onPickBluetoothDevice = { device -> container.settings.selectBluetoothDevice(device.address) },
            onRequestBluetoothPermission = { permissionLauncher.launch(arrayOf(BluetoothTransport.CONNECT_PERMISSION)) },
            onRefresh = { deviceListRevision.value++ },
            onBack = { showConnection.value = false },
        )
    }
}
