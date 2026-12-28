package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.flow.MutableStateFlow
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.Arrows
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.Mp3State
import ru.mondeosonycan.adg.protocol.MusicSource
import ru.mondeosonycan.adg.protocol.UsbState
import ru.mondeosonycan.adg.protocol.NavigationState
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.RadioState
import ru.mondeosonycan.adg.protocol.VolumesState
import ru.mondeosonycan.adg.settings.ConnectionSettings
import ru.mondeosonycan.adg.settings.ConnectionType
import ru.mondeosonycan.adg.settings.Mp3Mode
import ru.mondeosonycan.adg.source.ClusterLink
import ru.mondeosonycan.adg.source.EmulatedPlayer
import ru.mondeosonycan.adg.source.Library
import ru.mondeosonycan.adg.source.MediaTrack
import ru.mondeosonycan.adg.ui.theme.MondeoTheme

// The screens are seen in a window as wide as a head unit, and in the portrait of a phone
private const val WIDE_WIDTH_DP = 800
private const val WIDE_HEIGHT_DP = 400
private const val PHONE_WIDTH_DP = 412
private const val PHONE_HEIGHT_DP = 915
private const val FOLD_WIDTH_DP = 851
private const val FOLD_HEIGHT_DP = 880

// The whole app follows the size class of the window: a phone held upright has its destinations
// on top of the content, a foldable opened up has them in a rail beside it
private val PHONE = WindowSizeClass(PHONE_WIDTH_DP, PHONE_HEIGHT_DP)
private val FOLD = WindowSizeClass(FOLD_WIDTH_DP, FOLD_HEIGHT_DP)

private val demoMp3 = Mp3State(folderName = "Rock", fileName = "01 song.mp3", trackName = "Track", artistName = "Artist")

private val demoRadio = EmulatorState(radio = RadioState(band = RadioBand.FM1, frequency = 101.70, rds = "EUROPE"))

private val demoNavigation =
    NavigationState(started = true, arrow = Arrows.all.indexOfFirst { it.code == "0c03" }, distanceToAction = 1.2)

/** The emulation and the exchange with the cluster as the app makes them, on a small library. */
private class PreviewRig(scope: kotlinx.coroutines.CoroutineScope) {
    val store = EmulatorStore()
    val emulationOn = MutableStateFlow(true)
    val player = EmulatedPlayer(store, emulationOn, scope).apply {
        replaceLibrary(previewLibrary())
        open(listOf(2))
    }
    val link = ClusterLink(player, store, emulationOn, MutableStateFlow(false), { -1 }, scope)
}

private fun previewLibrary(): ru.mondeosonycan.adg.source.MediaFolder {
    var root = Library.addFolder(Library.EMPTY, emptyList(), "Моя подборка")
    root = Library.addFolder(root, emptyList(), "Рок")
    root = Library.addTrack(root, listOf(1), MediaTrack("Пачка сигарет", "Кино"))
    root = Library.addTrack(root, listOf(1), MediaTrack("Дым", "Кино"))
    root = Library.addFolder(root, emptyList(), "Черкесская музыка")
    root = Library.addFolder(root, listOf(2), "Азамат Биштов")
    root = Library.addTrack(root, listOf(2, 0), MediaTrack("Сердце", "Азамат Биштов", "Дуэты"))
    root = Library.addTrack(root, listOf(2, 0), MediaTrack("Хожу хмельной", "Азамат Биштов"))
    return root
}

@Composable
private fun rig(): PreviewRig {
    val scope = rememberCoroutineScope()
    return remember { PreviewRig(scope) }
}

@Preview(showBackground = true, widthDp = FOLD_WIDTH_DP, heightDp = FOLD_HEIGHT_DP)
@Composable
private fun MainScreenFoldPreview() {
    MainScreenPreview(FOLD)
}

@Preview(showBackground = true, widthDp = PHONE_WIDTH_DP, heightDp = PHONE_HEIGHT_DP)
@Composable
private fun MainScreenPhonePreview() {
    MainScreenPreview(PHONE)
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Composable
private fun MainScreenShortPreview() {
    // A phone on its side: wide enough for the rail, but short
    MainScreenPreview(WindowSizeClass(WIDE_WIDTH_DP, WIDE_HEIGHT_DP))
}

@Composable
private fun MainScreenPreview(windowSizeClass: WindowSizeClass) {
    val previewRig = rig()
    val store = previewRig.store
    val state by store.state.collectAsState()
    MondeoTheme {
        MainScreen(
            state = state,
            store = store,
            statusText = "Ожидание подключения устройства",
            isConnected = false,
            player = previewRig.player,
            mp3Mode = Mp3Mode.EMULATION,
            link = previewRig.link,
            onOpenConnection = {},
            windowSizeClass = windowSizeClass,
        )
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Preview(showBackground = true, widthDp = PHONE_WIDTH_DP, heightDp = PHONE_HEIGHT_DP)
@Composable
private fun Mp3ScreenMonitoringPreview() {
    val store = remember { EmulatorStore() }
    MondeoTheme {
        Mp3Screen(demoMp3, UsbState(), MusicSource.CD, store, rig().player, rig().link, Mp3Mode.MONITORING, {})
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Preview(showBackground = true, widthDp = PHONE_WIDTH_DP, heightDp = PHONE_HEIGHT_DP)
@Composable
private fun Mp3ScreenEmulationPreview() {
    val previewRig = rig()
    MondeoTheme {
        Mp3Screen(previewRig.store.state.value.mp3, previewRig.store.state.value.usb, MusicSource.CD, previewRig.store, previewRig.player, previewRig.link, Mp3Mode.EMULATION, {})
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Preview(showBackground = true, widthDp = PHONE_WIDTH_DP, heightDp = PHONE_HEIGHT_DP)
@Composable
private fun RadioScreenPreview() {
    val store = remember { EmulatorStore() }
    MondeoTheme {
        RadioScreen(demoRadio, store)
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Preview(showBackground = true, widthDp = PHONE_WIDTH_DP, heightDp = PHONE_HEIGHT_DP)
@Composable
private fun NavigationScreenPreview() {
    val store = remember { EmulatorStore() }
    MondeoTheme {
        NavigationScreen(demoNavigation, store)
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Composable
private fun ConnectionScreenPreview() {
    MondeoTheme {
        ConnectionScreen(
            settings = ConnectionSettings(ConnectionType.USB),
            statusText = "Ожидание подключения устройства",
            usbPorts = emptyList(),
            bluetoothPermissionGranted = true,
            pairedDevices = emptyList(),
            onSelectType = {},
            onSelectStand = { _, _ -> },
            onPickUsbPort = {},
            onPickBluetoothDevice = {},
            onRequestBluetoothPermission = {},
            onRefresh = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Composable
private fun StatusScreenPreview() {
    MondeoTheme {
        StatusScreen(R.string.mode_off)
    }
}
