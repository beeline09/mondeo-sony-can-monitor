package ru.mondeosonycan.adg.protocol

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Sends frames to the cluster while the link is up, on the schedule of the original app.
 *
 * The frames of the current [Mode] and the frames of a running navigation are independent
 * streams, so navigation guidance goes on whatever the cluster shows, only not in OFF.
 *
 * OFF: `M0` every second, and `NE0` every half a second, which also switches the navigation off.
 * CD/MP3: `M2` and `CN`/`CC` every 2 seconds, the five text frames every second, 100 ms apart.
 * RADIO: `RM`/`RT` and `RR` every second; `M1`, then `RC` after 100 ms and `RFF`/`RFA` after
 * another 100 ms, every 700 ms.
 * AUX: `M4` every second.
 * Navigation, every 2 seconds: `NE1`, then `NT`, `NA`, `NB`/`ND` and `NM`, 100 ms apart.
 *
 * The frames of one moment, like `M2`, `CN` and `CC` at the start of the CD mode, are sent in
 * the order they are listed here as long as the [scope] runs its coroutines one at a time.
 */
class EmulatorEngine(
    private val store: EmulatorStore,
    private val isConnected: StateFlow<Boolean>,
    private val send: suspend (String) -> Unit,
) {

    private val rdsRotator = TextRotator()
    private val navigationRotator = TextRotator()

    /** Sends frames until every returned job is cancelled. */
    fun start(scope: CoroutineScope): List<Job> = listOf(
        scope.launch { isConnected.collectLatest { if (it) runMode() } },
        scope.launch { isConnected.collectLatest { if (it) runNavigation() } },
    )

    private suspend fun runMode() = coroutineScope {
        store.state.map { it.mode }.distinctUntilChanged().collectLatest { mode ->
            when (mode) {
                Mode.OFF -> runOff()
                Mode.CD_MP3, Mode.BT_MUSIC -> runCdMp3()
                Mode.RADIO -> runRadio()
                Mode.AUX -> runAux()
            }
        }
    }

    private suspend fun runOff() {
        // Switching the cluster off ends the guidance, as it did in the original app
        store.stopNavigation()
        var tick = 0
        while (true) {
            send(Frames.navigationEnabled(false))
            if (tick % 2 == 0) send(Frames.modeOff())
            tick++
            delay(500)
        }
    }

    private suspend fun runCdMp3() = coroutineScope {
        launch {
            while (true) {
                send(Frames.modeCd())
                delay(2_000)
            }
        }
        launch {
            while (true) {
                val mp3 = store.state.value.mp3
                send(Frames.mp3Track(mp3.trackNumber))
                send(Frames.mp3Tracks(mp3.tracksCount))
                delay(2_000)
            }
        }
        // Like in the original app, the five texts start every second whatever the previous
        // five took, and not a second after they were sent
        launch {
            while (true) {
                launch { sendTagInfo(store.state.value.mp3) }
                delay(1_000)
            }
        }
    }

    private suspend fun sendTagInfo(mp3: Mp3State) {
        send(Frames.mp3Text("CTP", mp3.folderName))
        delay(100)
        send(Frames.mp3Text("CTF", mp3.fileName))
        delay(100)
        send(Frames.mp3Text("CTT", mp3.trackName))
        delay(100)
        send(Frames.mp3Text("CTA", mp3.artistName))
        delay(100)
        send(Frames.mp3Text("CTB", mp3.albumName))
    }

    private suspend fun runRadio() = coroutineScope {
        launch {
            while (true) {
                launch { sendStation() }
                delay(700)
            }
        }
        launch {
            while (true) {
                val radio = store.state.value.radio
                send(Frames.radioMode(radio.band))
                send(Frames.radioTrafficAnnouncement(radio.trafficAnnouncement || store.state.value.navigation.started))
                delay(1_000)
            }
        }
        launch {
            while (true) {
                send(rdsFrame(store.state.value))
                delay(1_000)
            }
        }
    }

    /** The mode frame, then the station and its frequency, 100 ms apart, as the original app sent them. */
    private suspend fun sendStation() {
        val radio = store.state.value.radio
        send(Frames.modeRadio())
        delay(100)
        send(Frames.radioStation(radio.stationNumber))
        delay(100)
        send(
            if (radio.band.isFm) {
                Frames.radioFrequency(radio.frequency)
            } else {
                Frames.radioFrequencyMw(radio.frequencyMw)
            }
        )
    }

    /** While a navigation is running, its text takes over the RDS line of the cluster. */
    private fun rdsFrame(state: EmulatorState): String {
        val navigationText = state.navigation.text
        val line = rdsRotator.next(
            if (state.navigation.started && navigationText.isNotBlank()) navigationText.toConversText() else state.radio.rds
        )
        return Frames.radioRds(state.radio.band, state.radio.frequency, line)
    }

    private suspend fun runAux() {
        while (true) {
            send(Frames.modeAux())
            delay(1_000)
        }
    }

    private suspend fun runNavigation() {
        var wasRunning = false
        // While the cluster is switched off, no guidance is sent, whatever the navigator reports
        store.state.map { it.navigation.started && it.mode != Mode.OFF }.distinctUntilChanged().collectLatest { running ->
            val ended = wasRunning && !running
            wasRunning = running
            if (running) {
                coroutineScope {
                    while (true) {
                        launch { sendGuidance() }
                        delay(2_000)
                    }
                }
            } else if (ended && store.state.value.mode != Mode.OFF) {
                // The cluster is only told about the end of a guidance that was running;
                // switching it off is announced by the frames of the OFF mode themselves
                send(Frames.navigationEnabled(false))
            }
        }
    }

    private suspend fun sendGuidance() {
        val navigation = store.state.value.navigation
        send(Frames.navigationEnabled(true))
        delay(100)
        send(Frames.navigationText(navigationText()))
        delay(100)
        send(Frames.navigationArrow(navigation.arrow))
        delay(100)
        send(
            if (navigation.showDistanceToAction) {
                Frames.navigationDistance(navigation.distanceToAction)
            } else {
                Frames.navigationFullDistance(navigation.fullDistance)
            }
        )
        delay(100)
        send(Frames.navigationMode(navigation.showDistanceToAction))
    }

    private fun navigationText(): String = navigationRotator
        .next(store.state.value.navigation.text)
        .replace("…", "...")
        .replace("—", "-")
        .replace(" - ", "-")
        .replace(" -", "-")
        .replace("- ", "-")
}
