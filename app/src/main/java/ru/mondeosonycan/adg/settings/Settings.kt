package ru.mondeosonycan.adg.settings

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnectionType { USB, BLUETOOTH, NOT_SELECTED }

data class ConnectionSettings(
    val type: ConnectionType = ConnectionType.NOT_SELECTED,

    /** [android.hardware.usb.UsbDevice.getDeviceId] of the chosen device. */
    val usbDeviceId: Int = Settings.NO_USB_DEVICE,
    val usbPort: Int = 0,

    /** Hardware address of the paired Bluetooth device. */
    val bluetoothAddress: String = "",
) {
    /** Whether there is something to connect to: a connection type alone is not enough. */
    val hasDevice: Boolean
        get() = when (type) {
            ConnectionType.USB -> usbDeviceId != Settings.NO_USB_DEVICE
            ConnectionType.BLUETOOTH -> bluetoothAddress.isNotBlank()
            ConnectionType.NOT_SELECTED -> false
        }
}

/** App settings, kept in the preferences of the original app so an update keeps the chosen devices. */
class Settings(context: Context) {

    // The same file the default preferences of the original app were kept in
    private val prefs = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
    private val servicePrefs = context.getSharedPreferences(SERVICE_PREFS, Context.MODE_PRIVATE)

    private val _connection = MutableStateFlow(readConnection())
    val connection: StateFlow<ConnectionSettings> = _connection.asStateFlow()

    private fun readConnection() = ConnectionSettings(
        type = when (prefs.getInt(KEY_CONNECTION_TYPE, NOT_SELECTED_CODE)) {
            USB_CODE -> ConnectionType.USB
            BLUETOOTH_CODE -> ConnectionType.BLUETOOTH
            else -> ConnectionType.NOT_SELECTED
        },
        usbDeviceId = prefs.getInt(KEY_USB_DEVICE, NO_USB_DEVICE),
        usbPort = prefs.getInt(KEY_USB_PORT, NO_USB_DEVICE).coerceAtLeast(0),
        // "macAddr" is where the original app stored the Bluetooth choice
        bluetoothAddress = prefs.getString(KEY_BLUETOOTH_DEVICE, null)
            ?: prefs.getString(KEY_LEGACY_BLUETOOTH_DEVICE, null)
            ?: "",
    )

    private fun write(settings: ConnectionSettings) {
        prefs.edit {
            putInt(
                KEY_CONNECTION_TYPE,
                when (settings.type) {
                    ConnectionType.USB -> USB_CODE
                    ConnectionType.BLUETOOTH -> BLUETOOTH_CODE
                    ConnectionType.NOT_SELECTED -> NOT_SELECTED_CODE
                }
            )
            putInt(KEY_USB_DEVICE, settings.usbDeviceId)
            putInt(KEY_USB_PORT, settings.usbPort)
            putString(KEY_BLUETOOTH_DEVICE, settings.bluetoothAddress)
        }
        _connection.value = settings
    }

    fun setConnectionType(type: ConnectionType) {
        write(_connection.value.copy(type = type))
    }

    fun selectUsbDevice(deviceId: Int, port: Int) {
        write(_connection.value.copy(type = ConnectionType.USB, usbDeviceId = deviceId, usbPort = port))
    }

    fun selectBluetoothDevice(address: String) {
        write(_connection.value.copy(type = ConnectionType.BLUETOOTH, bluetoothAddress = address))
    }

    /** Whether the service was running, to start it again after a reboot. */
    var isServiceEnabled: Boolean
        get() = servicePrefs.getString(KEY_SERVICE_STATE, null) == SERVICE_STATE_STARTED
        set(value) = servicePrefs.edit {
            putString(KEY_SERVICE_STATE, if (value) SERVICE_STATE_STARTED else SERVICE_STATE_STOPPED)
        }

    companion object {
        const val NO_USB_DEVICE = -1

        private const val USB_CODE = 0
        private const val BLUETOOTH_CODE = 1
        private const val NOT_SELECTED_CODE = 2

        private const val KEY_CONNECTION_TYPE = "ConnectionType"
        private const val KEY_USB_DEVICE = "selected_usb_device"
        private const val KEY_USB_PORT = "selected_usb_port_num"
        private const val KEY_BLUETOOTH_DEVICE = "selected_bt_device"
        private const val KEY_LEGACY_BLUETOOTH_DEVICE = "macAddr"

        private const val SERVICE_PREFS = "SPYSERVICE_KEY"
        private const val KEY_SERVICE_STATE = "SPYSERVICE_STATE"
        private const val SERVICE_STATE_STARTED = "STARTED"
        private const val SERVICE_STATE_STOPPED = "STOPPED"
    }
}
