package ru.mondeosonycan.adg

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.protocol.Mp3State
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.VolumesState

/** The app itself on a device: the destinations and the fields change what the cluster is shown. */
@RunWith(AndroidJUnit4::class)
class MainScreenTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    /** What the cluster is being shown right now. */
    private val shown get() = rule.activity.container.state.state.value

    /** The five sliders of the volumes tab: the only ones that have marks for discrete levels. */
    private val volumeSliders = SemanticsMatcher("volume slider") { node ->
        node.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo)?.steps == VolumesState.MAX_LEVEL - 1
    }

    @Before
    fun startAtTheTabs() {
        // The state outlives the tests: what another one has typed must not be here any more
        rule.activity.container.state.updateMp3 { Mp3State() }
        // Nothing is picked on a fresh install, so the connection settings come up first
        if (rule.onAllNodesWithContentDescription("Назад").fetchSemanticsNodes().isNotEmpty()) {
            rule.onAllNodesWithContentDescription("Назад")[0].performClick()
        }
    }

    @Test
    fun theDestinationsSwitchTheModeOfTheCluster() {
        // A fresh start is off: nothing that is played anywhere switches the cluster on by itself
        rule.waitUntil(5_000) { shown.mode == Mode.OFF }

        rule.onNodeWithText("MP3").performClick()
        rule.waitUntil(5_000) { shown.mode == Mode.CD_MP3 }
        rule.onNodeWithText("Название папки").assertIsDisplayed()

        rule.onNodeWithText("RADIO").performClick()
        rule.waitUntil(5_000) { shown.mode == Mode.RADIO }
        rule.onNodeWithText("RDS строка").assertIsDisplayed()

        rule.onNodeWithText("AUX").performClick()
        rule.waitUntil(5_000) { shown.mode == Mode.AUX }

        // The two settings tabs leave the mode as it is
        rule.onNodeWithText("VOLUMES").performClick()
        rule.onNodeWithText("Основная громкость: 0").assertIsDisplayed()
        assertEquals(Mode.AUX, shown.mode)

        rule.onNodeWithText("OFF").performClick()
        rule.waitUntil(5_000) { shown.mode == Mode.OFF }
    }

    @Test
    fun whatIsTypedIntoTheMp3FieldsIsKeptForTheCluster() {
        rule.onNodeWithText("MP3").performClick()
        rule.waitUntil(5_000) { shown.mode == Mode.CD_MP3 }

        rule.onNodeWithText("Название папки").performTextInput("Rock")
        rule.onNodeWithText("Название трека").performTextInput("Song")
        assertEquals("Rock", shown.mp3.folderName)
        assertEquals("Song", shown.mp3.trackName)

        // The fields take 14 characters, like the ones of the original app
        rule.onNodeWithText("Имя файла").performTextInput("0123456789abcdefghij")
        assertEquals("0123456789abcd", shown.mp3.fileName)
    }

    @Test
    fun aTurnOfTheScreenKeepsTheDestinationWhatWasTypedAndTheFocus() {
        rule.onNodeWithText("MP3").performClick()
        rule.onNodeWithText("Название папки").performTextInput("Rock")

        // The activity is recreated when the screen turns, the device folds or the window is resized
        rule.activityRule.scenario.recreate()
        rule.waitUntil(5_000) { rule.onAllNodesWithText("Название папки").fetchSemanticsNodes().isNotEmpty() }

        rule.onNodeWithText("Название папки").assertIsDisplayed()
        rule.onNodeWithText("Rock").assertIsFocused()
        assertEquals("Rock", shown.mp3.folderName)
    }

    @Test
    fun theBandAndTheVolumeSlidersReachTheState() {
        rule.onNodeWithText("RADIO").performClick()
        rule.onNodeWithText("MW").performClick()
        rule.waitUntil(5_000) { shown.radio.band == RadioBand.MW }

        rule.onNodeWithText("VOLUMES").performClick()
        rule.waitUntil(5_000) { rule.onAllNodes(volumeSliders).fetchSemanticsNodes().size == 5 }
        // A slider reports the level through its progress semantics
        rule.onAllNodes(volumeSliders)[1].performSemanticsAction(SemanticsActions.SetProgress) { it(12f) }
        rule.waitUntil(5_000) { shown.volumes.navigation == 12 }
    }
}
