package ru.mondeosonycan.adg

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.settings.Mp3Mode
import ru.mondeosonycan.adg.source.ClusterLink
import ru.mondeosonycan.adg.source.EmulatedPlayer
import ru.mondeosonycan.adg.ui.MainScreen
import ru.mondeosonycan.adg.ui.MainScreenTags
import ru.mondeosonycan.adg.ui.theme.MondeoTheme

/**
 * The whole app follows the size class of its window, never the device: the same window sizes
 * occur on phones, foldables in both states, split-screen and desktop windows.
 */
@RunWith(AndroidJUnit4::class)
class AdaptiveLayoutTest {

    @get:Rule
    val rule = createComposeRule()

    /** A phone held upright: narrow and tall. */
    private val phone = WindowSizeClass(412, 915)

    /** The opened screen of a foldable with a square inner display. */
    private val fold = WindowSizeClass(851, 880)

    /** A foldable on its side, or the upper half of its screen in split-screen. */
    private val shortWide = WindowSizeClass(852, 410)

    /** A quarter of a foldable's screen in split-screen, or a small desktop window. */
    private val shortNarrow = WindowSizeClass(426, 410)

    private fun showApp(sizeClass: WindowSizeClass) {
        val store = EmulatorStore()
        val width = sizeClass.minWidthDp.dp
        val height = sizeClass.minHeightDp.dp
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(width, height))) {
                val state by store.state.collectAsState()
                val scope = rememberCoroutineScope()
                val emulationOn = remember { MutableStateFlow(false) }
                val player = remember { EmulatedPlayer(store, emulationOn, scope) }
                MondeoTheme {
                    MainScreen(
                        state = state,
                        store = store,
                        statusText = "Ожидание подключения устройства",
                        isConnected = false,
                        player = player,
                        mp3Mode = Mp3Mode.MONITORING,
                        link = remember { ClusterLink(player, store, emulationOn, MutableStateFlow(false), {}, scope) },
                        onOpenConnection = {},
                        windowSizeClass = sizeClass,
                    )
                }
            }
        }
    }

    /** Every destination can be reached; in a short window the last ones come by scrolling the rail. */
    private fun railDestinationsAreReachable() {
        rule.onNodeWithTag(MainScreenTags.TABS).assertDoesNotExist()
        for (label in listOf("OFF", "MP3", "RADIO", "NAVIGATION", "VOLUMES", "AUX", "ЖУРНАЛ")) {
            rule.onNodeWithText(label).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun aTallNarrowWindowKeepsTheDestinationsOnTopAndTheStatusUnderTheTitle() {
        showApp(phone)
        rule.onNodeWithTag(MainScreenTags.RAIL).assertDoesNotExist()
        rule.onNodeWithTag(MainScreenTags.STATUS_CHIP).assertDoesNotExist()
        rule.onNodeWithTag(MainScreenTags.STATUS_LINE).assertIsDisplayed()
        // The six tabs do not fit side by side: the row scrolls to the one that is chosen
        rule.onNodeWithText("OFF").assertIsDisplayed()
        rule.onNodeWithText("MP3").performClick()
        rule.onNodeWithText("MP3").assertIsDisplayed()
        rule.onNodeWithText("Название папки").assertIsDisplayed()
    }

    @Test
    fun aWideWindowPutsTheDestinationsInARailBesideTheContent() {
        showApp(fold)
        rule.onNodeWithTag(MainScreenTags.TABS).assertDoesNotExist()
        railDestinationsAreReachable()
        rule.onNodeWithTag(MainScreenTags.STATUS_CHIP).assertIsDisplayed()
        rule.onNodeWithTag(MainScreenTags.STATUS_LINE).assertDoesNotExist()
        rule.onNodeWithText("MP3").performClick()
        rule.onNodeWithText("Название папки").assertIsDisplayed()
        // The content has the whole height: the last control is on the screen without scrolling
        rule.onNodeWithText("PAUSE").assertIsDisplayed()
    }

    @Test
    fun aShortWideWindowScrollsTheRailAndKeepsTheStatusInTheAppBar() {
        showApp(shortWide)
        railDestinationsAreReachable()
        rule.onNodeWithTag(MainScreenTags.STATUS_CHIP).assertIsDisplayed()
        rule.onNodeWithTag(MainScreenTags.STATUS_LINE).assertDoesNotExist()
    }

    @Test
    fun aShortNarrowWindowKeepsTheStatusOutOfTheWayOfTheContent() {
        showApp(shortNarrow)
        rule.onNodeWithTag(MainScreenTags.RAIL).assertDoesNotExist()
        // A line of its own would cost a sixth of the height here
        rule.onNodeWithTag(MainScreenTags.STATUS_LINE).assertDoesNotExist()
        rule.onNodeWithTag(MainScreenTags.STATUS_CHIP).assertIsDisplayed()
        rule.onNodeWithText("MP3").performScrollTo().performClick()
        rule.onNodeWithText("Название папки").performScrollTo().assertIsDisplayed()
    }
}
