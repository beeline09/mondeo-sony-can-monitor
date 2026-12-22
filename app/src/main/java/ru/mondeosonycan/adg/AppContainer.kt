package ru.mondeosonycan.adg

import android.app.Application
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import ru.mondeosonycan.adg.protocol.EmulatorEngine
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.settings.Settings
import ru.mondeosonycan.adg.source.HeadUnitConnector
import ru.mondeosonycan.adg.source.NavigationSource
import ru.mondeosonycan.adg.source.NowPlayingSource
import ru.mondeosonycan.adg.source.TrackLocator
import ru.mondeosonycan.adg.transport.BluetoothTransport
import ru.mondeosonycan.adg.transport.ConnectionManager
import ru.mondeosonycan.adg.transport.UsbSerialTransport

/** Wires the app together: everything that outlives an activity lives here. */
class AppContainer(app: Application) {

    /** Lives as long as the process; the foreground service runs its work in scopes of its own. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settings = Settings(app)

    /** What the cluster shows. */
    val state = EmulatorStore()

    val usb = UsbSerialTransport(app, settings)
    val bluetooth = BluetoothTransport(app, settings)
    val connection = ConnectionManager(app, appScope, settings, usb, bluetooth)

    val engine = EmulatorEngine(state, connection.isConnected) { connection.send(it) }
    val headUnit = HeadUnitConnector(app, state)
    val nowPlaying = NowPlayingSource(app, state, headUnit.systemMode, TrackLocator(app))
    val navigation = NavigationSource(state)
}

val Context.container: AppContainer
    get() = (applicationContext as App).container
