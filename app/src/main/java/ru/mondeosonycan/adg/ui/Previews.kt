package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.window.core.layout.WindowSizeClass
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.Arrows
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.Mp3State
import ru.mondeosonycan.adg.protocol.NavigationState
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.RadioState
import ru.mondeosonycan.adg.protocol.VolumesState
import ru.mondeosonycan.adg.settings.ConnectionSettings
import ru.mondeosonycan.adg.settings.ConnectionType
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
    val store = remember { EmulatorStore() }
    val state by store.state.collectAsState()
    MondeoTheme {
        MainScreen(
            state = state,
            store = store,
            statusText = "Ожидание подключения устройства",
            isConnected = false,
            onOpenConnection = {},
            windowSizeClass = windowSizeClass,
        )
    }
}

@Preview(showBackground = true, widthDp = WIDE_WIDTH_DP, heightDp = WIDE_HEIGHT_DP)
@Preview(showBackground = true, widthDp = PHONE_WIDTH_DP, heightDp = PHONE_HEIGHT_DP)
@Composable
private fun Mp3ScreenPreview() {
    val store = remember { EmulatorStore() }
    MondeoTheme {
        Mp3Screen(demoMp3, store)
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
