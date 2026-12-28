package ru.mondeosonycan.adg.source

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.services.ITsCommon
import ru.mondeosonycan.adg.services.ITsRadioCommon
import java.io.File

/** Work modes of the head unit, as its UI service reports them. */
object HeadUnitMode {
    const val UNKNOWN = 0
    const val RADIO = 1
    const val MUSIC = 4
    const val BT_MUSIC = 5
}

/**
 * Reads what the head unit itself is doing, through the services of its system app, and makes
 * the cluster follow it: while the head unit plays the radio or its own music, the emulator
 * shows that instead of what was picked in this app. Not while the emulation is on: then the
 * cluster shows the emulated library, and the head unit is only watched, so that what it plays
 * is shown again as soon as the emulation is off.
 */
class HeadUnitConnector(
    private val context: Context,
    private val store: EmulatorStore,
    private val emulationOn: StateFlow<Boolean>,
) {

    /** Work mode the head unit reported last; it stays as it is while the head unit is unreachable. */
    private val _systemMode = MutableStateFlow(HeadUnitMode.UNKNOWN)
    val systemMode: StateFlow<Int> = _systemMode.asStateFlow()

    private var common: ITsCommon? = null
    private var radio: ITsRadioCommon? = null
    private val connections = mutableListOf<ServiceConnection>()

    fun start(scope: CoroutineScope): Job {
        bindRadioService()
        return scope.launch {
            while (isActive) {
                poll()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    fun stop() {
        connections.forEach { context.unbindService(it) }
        connections.clear()
        common = null
        radio = null
    }

    private suspend fun poll() = withContext(Dispatchers.IO) {
        val service = common ?: run {
            bindCommonService()
            return@withContext
        }
        try {
            val mode = service.nGetWorkMode()
            if (emulationOn.value) {
                _systemMode.value = mode
                return@withContext
            }
            when (mode) {
                HeadUnitMode.RADIO -> readRadio(mode)
                HeadUnitMode.MUSIC, HeadUnitMode.BT_MUSIC -> readMusic(mode, service)
                else -> readAnythingElse()
            }
        } catch (e: Exception) {
            // The service of the head unit died in the middle of the call: start over on the next poll
            Log.w(TAG, "Head unit service is gone", e)
            connections.forEach { runCatching { context.unbindService(it) } }
            connections.clear()
            common = null
            radio = null
            bindRadioService()
        }
    }

    private fun readRadio(mode: Int) {
        _systemMode.value = mode
        store.setMode(Mode.RADIO)
        val radioService = radio
        store.setBand(
            when (radioService?.band) {
                Band.FM1 -> RadioBand.FM1
                Band.FM2 -> RadioBand.FM2
                Band.FM3 -> RadioBand.FM3
                Band.OT -> RadioBand.FM_AST
                Band.AM1 -> RadioBand.MW
                Band.AM2 -> RadioBand.LW
                else -> RadioBand.FM1
            }
        )

        val selectedStation = radioService?.selectedMem ?: 0
        val frequency = radioService?.GetFreq() ?: ""
        if (store.state.value.radio.band.isFm) {
            store.setFrequency(frequency.replace(",", ".").toDoubleOrNull() ?: 76.00)
        } else {
            store.setFrequencyMw(frequency.toIntOrNull() ?: 153)
        }

        // The head unit reports the frequency as the name of a station that has no name
        val psName = radioService?.Radio_GetPsName() ?: ""
        val stationName = radioService
            ?.memList
            ?.getOrNull(selectedStation - 1)
            ?.toString()
            ?.replace(",", ".")
            .orEmpty()
        val frequencyText = frequency.replace(",", ".")
        store.setRds(
            if (frequencyText.isNotBlank() && frequencyText == stationName && psName.isBlank()) "" else psName
        )
        store.setStationNumber(if (selectedStation > 0) selectedStation else 0)
    }

    private fun readMusic(mode: Int, service: ITsCommon) {
        // Bluetooth music counts as music as far as the players' broadcasts are concerned
        _systemMode.value = HeadUnitMode.MUSIC
        store.setMode(Mode.CD_MP3)

        val trackName = service.GetSongName()
        val allTracks = service.GetListMedia()
        var current = 0
        var found = false
        allTracks.toList().sortedBy { it.second.toString() }.forEachIndexed { index, entry ->
            if (entry.first.toString() == trackName && !found) {
                current = index + 1
                found = true
            }
        }
        val folderName = allTracks.toList()
            .firstOrNull { it.first.toString() == trackName }
            ?.second?.toString()
            ?.let { path -> File(path).takeIf { it.exists() }?.parentFile?.name ?: "" }
            ?: ""

        val isBluetoothMusic = mode == HeadUnitMode.BT_MUSIC
        store.updateMp3 {
            it.copy(
                folderName = folderName,
                fileName = trackName,
                albumName = service.GetId3Album(),
                artistName = service.GetId3Artist(),
                trackName = if (isBluetoothMusic) trackName else service.GetId3Title(),
                trackNumber = if (isBluetoothMusic) 1 else current,
                tracksCount = if (isBluetoothMusic) 0 else allTracks.size,
            )
        }
    }

    /** Whatever else the head unit does, the cluster shows it as an Android player. */
    private fun readAnythingElse() {
        _systemMode.value = HeadUnitMode.UNKNOWN
        store.setMode(Mode.CD_MP3)
        store.updateMp3 {
            it.copy(fileName = "Android", folderName = "Неизв.приложение", trackNumber = 1, tracksCount = 10)
        }
    }

    private fun bindCommonService() {
        bind(SERVICE_MAIN_UI) { binder ->
            common = ITsCommon.Stub.asInterface(binder)
            radio = ITsRadioCommon.Stub.asInterface(common?.getSpecialBinder("Radio"))
            Log.i(TAG, "Head unit UI service connected")
        }
    }

    private fun bindRadioService() {
        bind(SERVICE_MAIN_SERVICE) { binder ->
            radio = ITsRadioCommon.Stub.asInterface(binder)
            Log.i(TAG, "Head unit radio service connected")
        }
    }

    private fun bind(action: String, onConnected: (IBinder) -> Unit) {
        // Only an explicit intent may bind a service of another app
        val resolved = context.packageManager.queryIntentServices(Intent(action), 0).singleOrNull() ?: return
        val explicit = Intent(action).setClassName(resolved.serviceInfo.packageName, resolved.serviceInfo.name)
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) = onConnected(binder)

            override fun onServiceDisconnected(name: ComponentName) {
                common = null
                radio = null
            }
        }
        try {
            if (context.bindService(explicit, connection, 0)) connections += connection
        } catch (e: Exception) {
            Log.w(TAG, "Head unit service could not be bound", e)
        }
    }

    private companion object {
        const val TAG = "HeadUnitConnector"
        const val POLL_INTERVAL_MS = 500L
        const val SERVICE_MAIN_UI = "android.intent.action.MAIN_UI"
        const val SERVICE_MAIN_SERVICE = "android.intent.action.MAIN_SERVICE"

        /** Bands as the radio service of the head unit numbers them. */
        object Band {
            const val FM1 = 0
            const val FM2 = 1
            const val FM3 = 2
            const val OT = 3 // УКВ, shown as FM-AST on the cluster
            const val AM1 = 4
            const val AM2 = 5
        }
    }
}
