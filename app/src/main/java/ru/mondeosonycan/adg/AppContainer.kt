package ru.mondeosonycan.adg

import android.app.Application
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import ru.mondeosonycan.adg.protocol.EmulatorEngine
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.settings.Mp3Mode
import ru.mondeosonycan.adg.settings.Settings
import ru.mondeosonycan.adg.source.ActiveSessionsSource
import ru.mondeosonycan.adg.source.CallLogSource
import ru.mondeosonycan.adg.source.ClusterLink
import ru.mondeosonycan.adg.source.DeviceVolumes
import ru.mondeosonycan.adg.source.EmulatedPlayer
import ru.mondeosonycan.adg.source.HeadUnitConnector
import ru.mondeosonycan.adg.source.LibraryStore
import ru.mondeosonycan.adg.source.NavigationSource
import ru.mondeosonycan.adg.source.HeadUnitKeys
import ru.mondeosonycan.adg.source.NowPlayingSource
import ru.mondeosonycan.adg.source.TrackLocator
import android.media.AudioManager
import ru.mondeosonycan.adg.transport.BluetoothTransport
import ru.mondeosonycan.adg.transport.ConnectionManager
import ru.mondeosonycan.adg.transport.TcpTransport
import ru.mondeosonycan.adg.transport.UsbSerialTransport

/** Wires the app together: everything that outlives an activity lives here. */
class AppContainer(app: Application) {

    /** Lives as long as the process; the foreground service runs its work in scopes of its own. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settings = Settings(app)

    /** What the cluster shows. */
    val state = EmulatorStore()

    /** Whether the page MP3 is in the emulation: then the sources of the head unit and of the players leave the cluster alone. */
    val emulationOn: StateFlow<Boolean> = settings.mp3Mode.map { it == Mp3Mode.EMULATION }
        .stateIn(appScope, SharingStarted.Eagerly, settings.mp3Mode.value == Mp3Mode.EMULATION)

    val usb = UsbSerialTransport(app, settings)
    val bluetooth = BluetoothTransport(app, settings)
    val stand = TcpTransport(app, settings)
    val connection = ConnectionManager(app, appScope, settings, usb, bluetooth, stand)

    val engine = EmulatorEngine(state, connection.isConnected, { connection.send(it) }, connection.resync)

    /** The library of the emulation and the player that walks it. */
    val library = LibraryStore(app, appScope)
    val player = EmulatedPlayer(state, emulationOn, appScope, flat = settings.flatList.value)

    val headUnit = HeadUnitConnector(app, state, emulationOn)
    val nowPlaying = NowPlayingSource(app, state, headUnit.systemMode, TrackLocator(app), emulationOn)
    val sessions = ActiveSessionsSource(app, state, headUnit.systemMode, emulationOn)
    val navigation = NavigationSource(state)

    /** The levels of the cluster that follow the streams of the device. */
    val deviceVolumes = DeviceVolumes(app.getSystemService(AudioManager::class.java), settings, state)

    /** The exchange with the cluster: the requests of the cluster, the lists it is given, the console. */
    val link = ClusterLink(player, state, emulationOn, connection.isConnected, { connection.send(it) }, appScope, resync = connection.resync).apply {
        monitor = sessions
    }

    /** The lists of calls «Пропущ. вызовы», «Вход. звон.» and «Исх. звон.» out of the call log of the phone. */
    val callLog = CallLogSource(app, state)

    init {
        link.callLogReader = { callLog.read() }
        val headUnitKeys = HeadUnitKeys(state, player, settings, app.getSystemService(AudioManager::class.java))
        link.onKey = { code ->
            // the keys of the head unit belong to the item «Android» of the modded cluster while the app drives it
            (if (state.state.value.mode == Mode.MOD_MENU) link.modMenuKey?.invoke(code) else null) ?: headUnitKeys.press(code)
        }
    }

    init {
        // The player starts on what is kept in the file, and only then both are bound together: what
        // the file has goes to the player, and the library of the player is written out as it changes
        player.replaceLibrary(library.library.value)
        appScope.launch { library.library.collect { player.replaceLibrary(it) } }
        appScope.launch { player.state.map { it.library }.distinctUntilChanged().collect { library.replace(it) } }
        appScope.launch { settings.flatList.collect { player.setFlat(it) } }
        state.updateHeadUnit { settings.headUnit.value }

        // The lists the cluster asks for are the user's own: they start from what was kept, and every change is written out
        state.updateNavigation {
            it.copy(lists = settings.navigation.value.lists, home = settings.navigation.value.home, demoLists = settings.navigation.value.demoLists)
        }
        state.replaceStations(settings.stations.value)
        keep(state.state.map { Triple(it.navigation.lists, it.navigation.home, it.navigation.demoLists) }) { (lists, home, demo) ->
            settings.setNavigation(lists, home, demo)
        }
        keep(state.state.map { it.stations }, settings::setStations)
        // The profile of the head unit is changed on its own page, on the page MP3 (the device and the disc of the
        // changer) and from the cluster: every change is kept the same way
        keep(state.state.map { it.headUnit }, settings::setHeadUnit)
    }

    /** Writes every new value of the [flow] out; the first one is what was just read, and writing it again changes nothing. */
    private fun <T> keep(flow: Flow<T>, write: (T) -> Unit) = appScope.launch {
        flow.collect { write(it) }
    }
}

val Context.container: AppContainer
    get() = (applicationContext as App).container
