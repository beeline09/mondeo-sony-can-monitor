package ru.mondeosonycan.adg.settings

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import ru.mondeosonycan.adg.protocol.DeviceStream
import ru.mondeosonycan.adg.protocol.HeadUnitProfile
import ru.mondeosonycan.adg.protocol.NavigationState
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.RadioState
import ru.mondeosonycan.adg.protocol.RadioStation
import ru.mondeosonycan.adg.protocol.VolumeChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnectionType { USB, BLUETOOTH, DEMO_STAND, NOT_SELECTED }

/** What the page MP3 shows: what is played on the device and on the head unit, or the emulated library. */
enum class Mp3Mode {

    /** The players are watched and what they play is shown on the cluster. */
    MONITORING,

    /** The library of the app is shown and walked on the cluster and in the app. */
    EMULATION,
}

data class ConnectionSettings(
    val type: ConnectionType = ConnectionType.NOT_SELECTED,

    /** [android.hardware.usb.UsbDevice.getDeviceId] of the chosen device. */
    val usbDeviceId: Int = Settings.NO_USB_DEVICE,
    val usbPort: Int = 0,

    /** Hardware address of the paired Bluetooth device. */
    val bluetoothAddress: String = "",

    /** Where the adapter of the demo stand listens: the firmware of the adapter running next to the emulator of the cluster. */
    val standHost: String = "",
    val standPort: Int = Settings.DEFAULT_STAND_PORT,
) {
    /** Whether there is something to connect to: a connection type alone is not enough. */
    val hasDevice: Boolean
        get() = when (type) {
            ConnectionType.USB -> usbDeviceId != Settings.NO_USB_DEVICE
            ConnectionType.BLUETOOTH -> bluetoothAddress.isNotBlank()
            ConnectionType.DEMO_STAND -> standHost.isNotBlank()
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

    private val _mp3Mode = MutableStateFlow(
        if (prefs.getInt(KEY_MP3_MODE, MONITORING_CODE) == EMULATION_CODE) Mp3Mode.EMULATION else Mp3Mode.MONITORING
    )

    /** What the page MP3 shows; kept from one start of the app to the next. */
    val mp3Mode: StateFlow<Mp3Mode> = _mp3Mode.asStateFlow()

    private val _flatList = MutableStateFlow(prefs.getBoolean(KEY_FLAT_LIST, false))

    private val _headUnit = MutableStateFlow(HeadUnitProfile.decode(prefs.getString(KEY_HEAD_UNIT, null)))

    /** The head unit the app depicts for the cluster; kept from one start of the app to the next. */
    val headUnit: StateFlow<HeadUnitProfile> = _headUnit.asStateFlow()

    /** Whether the emulation shows one flat list of every track instead of the folders. */
    val flatList: StateFlow<Boolean> = _flatList.asStateFlow()

    private val _volumeStreams = MutableStateFlow(readVolumeStreams())

    /** The stream of the device whose volume each channel of the cluster shows; kept from one start of the app to the next. */
    val volumeStreams: StateFlow<Map<VolumeChannel, DeviceStream?>> = _volumeStreams.asStateFlow()

    private val _navigation = MutableStateFlow(readNavigation())
    private val _stations = MutableStateFlow(readStations())

    /** The lists of the menu «Навигация» of the cluster and the address behind «Дома»; kept from one start of the app to the next. */
    val navigation: StateFlow<StoredNavigation> = _navigation.asStateFlow()

    /** The station lists of the radio bands; kept from one start of the app to the next. */
    val stations: StateFlow<Map<RadioBand, List<RadioStation>>> = _stations.asStateFlow()

    private fun readConnection() = ConnectionSettings(
        type = when (prefs.getInt(KEY_CONNECTION_TYPE, NOT_SELECTED_CODE)) {
            USB_CODE -> ConnectionType.USB
            BLUETOOTH_CODE -> ConnectionType.BLUETOOTH
            DEMO_STAND_CODE -> ConnectionType.DEMO_STAND
            else -> ConnectionType.NOT_SELECTED
        },
        usbDeviceId = prefs.getInt(KEY_USB_DEVICE, NO_USB_DEVICE),
        usbPort = prefs.getInt(KEY_USB_PORT, NO_USB_DEVICE).coerceAtLeast(0),
        // "macAddr" is where the original app stored the Bluetooth choice
        bluetoothAddress = prefs.getString(KEY_BLUETOOTH_DEVICE, null)
            ?: prefs.getString(KEY_LEGACY_BLUETOOTH_DEVICE, null)
            ?: "",
        standHost = prefs.getString(KEY_STAND_HOST, null) ?: "",
        standPort = prefs.getInt(KEY_STAND_PORT, DEFAULT_STAND_PORT),
    )

    private fun write(settings: ConnectionSettings) {
        prefs.edit {
            putInt(
                KEY_CONNECTION_TYPE,
                when (settings.type) {
                    ConnectionType.USB -> USB_CODE
                    ConnectionType.BLUETOOTH -> BLUETOOTH_CODE
                    ConnectionType.DEMO_STAND -> DEMO_STAND_CODE
                    ConnectionType.NOT_SELECTED -> NOT_SELECTED_CODE
                }
            )
            putInt(KEY_USB_DEVICE, settings.usbDeviceId)
            putInt(KEY_USB_PORT, settings.usbPort)
            putString(KEY_BLUETOOTH_DEVICE, settings.bluetoothAddress)
            putString(KEY_STAND_HOST, settings.standHost)
            putInt(KEY_STAND_PORT, settings.standPort)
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

    fun setStandAddress(host: String, port: Int) {
        write(_connection.value.copy(type = ConnectionType.DEMO_STAND, standHost = host.trim(), standPort = port))
    }

    fun setMp3Mode(mode: Mp3Mode) {
        prefs.edit { putInt(KEY_MP3_MODE, if (mode == Mp3Mode.EMULATION) EMULATION_CODE else MONITORING_CODE) }
        _mp3Mode.value = mode
    }

    fun setFlatList(flat: Boolean) {
        prefs.edit { putBoolean(KEY_FLAT_LIST, flat) }
        _flatList.value = flat
    }

    fun setHeadUnit(profile: HeadUnitProfile) {
        prefs.edit { putString(KEY_HEAD_UNIT, profile.encode()) }
        _headUnit.value = profile
    }

    fun setNavigation(lists: List<List<String>>, home: String, demoLists: Boolean) {
        val word = JSONArray().also { root -> lists.forEach { list -> root.put(JSONArray(list)) } }.toString()
        prefs.edit {
            putString(KEY_NAVIGATION, word)
            putString(KEY_HOME, home)
            putBoolean(KEY_NAV_DEMO, demoLists)
        }
        _navigation.value = StoredNavigation(lists, home, demoLists)
    }

    fun setStations(stations: Map<RadioBand, List<RadioStation>>) {
        val root = JSONObject()
        stations.forEach { (band, list) ->
            root.put(band.name, JSONArray().also { array -> list.forEach { station -> array.put(station.encode()) } })
        }
        prefs.edit { putString(KEY_STATIONS, root.toString()) }
        _stations.value = stations
    }

    fun setVolumeStream(channel: VolumeChannel, stream: DeviceStream?) {
        val streams = _volumeStreams.value + (channel to stream)
        prefs.edit {
            putString(KEY_VOLUME_STREAMS, VolumeChannel.entries.joinToString(";") { "${it.name}=${streams[it]?.name ?: ""}" })
        }
        _volumeStreams.value = streams
    }

    /** The streams as they were kept; a channel without a word keeps the stream agreed on as its default. */
    private fun readVolumeStreams(): Map<VolumeChannel, DeviceStream?> {
        val words: Map<String, String> = runCatching {
            buildMap {
                prefs.getString(KEY_VOLUME_STREAMS, null)?.split(";")?.forEach { word ->
                    word.split("=").takeIf { it.size == 2 }?.let { put(it[0], it[1]) }
                }
            }
        }.getOrNull().orEmpty()
        val streams = VolumeChannel.entries.associateWith<VolumeChannel, DeviceStream?> { channel ->
            when (val name = words[channel.name]) {
                null -> DEFAULT_STREAMS[channel]
                // Kept as a channel without a stream: the level is set by hand
                "" -> null
                else -> DeviceStream.entries.firstOrNull { it.name == name } ?: DEFAULT_STREAMS[channel]
            }
        }
        return streams
    }

    /** The lists as they were kept; a missing or broken word is the empty lists. */
    private fun readNavigation(): StoredNavigation {
        val lists = runCatching {
            JSONArray(prefs.getString(KEY_NAVIGATION, null) ?: "[]").let { root ->
                (0 until root.length()).map { index -> root.getJSONArray(index).let { list -> (0 until list.length()).map(list::getString) } }
            }
        }.getOrDefault(emptyList())
        return StoredNavigation(
            List(NavigationState.LIST_COUNT) { lists.getOrNull(it).orEmpty().take(NavigationState.LIST_MAX) },
            prefs.getString(KEY_HOME, null) ?: "",
            // Not kept yet is the samples standing in for the own lists, as on a fresh installation
            prefs.getBoolean(KEY_NAV_DEMO, true),
        )
    }

    private fun readStations(): Map<RadioBand, List<RadioStation>> = runCatching {
        JSONObject(prefs.getString(KEY_STATIONS, null) ?: "{}").let { root ->
            RadioBand.entries.mapNotNull { band ->
                val key = band.name
                if (!root.has(key)) return@mapNotNull null
                val list = root.getJSONArray(key)
                band to (0 until list.length()).mapNotNull { decodeStation(list.getString(it)) }
            }.toMap()
        }
    }.getOrDefault(emptyMap())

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
        private const val DEMO_STAND_CODE = 3

        /** The port of the USB of the virtual adapter in the emulator of the cluster. */
        const val DEFAULT_STAND_PORT = 8785

        private const val KEY_CONNECTION_TYPE = "ConnectionType"
        private const val KEY_USB_DEVICE = "selected_usb_device"
        private const val KEY_USB_PORT = "selected_usb_port_num"
        private const val KEY_BLUETOOTH_DEVICE = "selected_bt_device"
        private const val KEY_LEGACY_BLUETOOTH_DEVICE = "macAddr"
        private const val KEY_STAND_HOST = "demo_stand_host"
        private const val KEY_STAND_PORT = "demo_stand_port"

        private const val KEY_MP3_MODE = "Mp3Mode"
        private const val MONITORING_CODE = 0
        private const val EMULATION_CODE = 1
        private const val KEY_FLAT_LIST = "FlatList"
        private const val KEY_HEAD_UNIT = "HeadUnit"
        private const val KEY_NAVIGATION = "NavigationLists"
        private const val KEY_NAV_DEMO = "NavigationDemo"
        private const val KEY_VOLUME_STREAMS = "VolumeStreams"
        private const val KEY_HOME = "NavigationHome"
        private const val KEY_STATIONS = "RadioStations"

        /** The table agreed on with the user (2026-12-26): what each channel of the cluster is on the device. */
        private val DEFAULT_STREAMS = mapOf(
            VolumeChannel.MAIN to DeviceStream.MUSIC,
            VolumeChannel.NAVIGATION to DeviceStream.MUSIC,
            VolumeChannel.TELEPHONE to DeviceStream.RING,
            VolumeChannel.VOICE to DeviceStream.SYSTEM,
            VolumeChannel.TRAFFIC to DeviceStream.NOTIFICATION,
        )

        private const val SERVICE_PREFS = "SPYSERVICE_KEY"
        private const val KEY_SERVICE_STATE = "SPYSERVICE_STATE"
        private const val SERVICE_STATE_STARTED = "STARTED"
        private const val SERVICE_STATE_STOPPED = "STOPPED"
    }
}

/** The lists of the menu «Навигация» of the cluster and the address behind «Дома», as they are kept between the starts of the app. */
data class StoredNavigation(val lists: List<List<String>>, val home: String, val demoLists: Boolean)

/** A station of a list as one word of the settings: the name, the FM frequency and the AM frequency. */
private fun RadioStation.encode(): String = JSONArray(listOf(name, frequency.toString(), frequencyMw.toString())).toString()

private fun decodeStation(word: String): RadioStation? = runCatching {
    JSONArray(word).let {
        RadioStation(
            name = it.optString(0),
            frequency = it.optString(1).toDoubleOrNull() ?: RadioState.MAX_FREQUENCY,
            frequencyMw = it.optString(2).toIntOrNull() ?: RadioState.MIN_FREQUENCY_MW,
        )
    }
}.getOrNull()
