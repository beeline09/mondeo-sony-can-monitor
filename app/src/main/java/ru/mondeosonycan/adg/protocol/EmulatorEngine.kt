package ru.mondeosonycan.adg.protocol

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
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
 * PHONE and USB: `M5`, the adapter as a raw pipe, and then every frame from here: the frames of the head
 * unit profile, the frame of the screen, the levels as 2D8 and 2D9, the line 1E9 and the block of the
 * navigation as two frames of 0x4C0 every half second.
 *
 * The profile of the head unit (the type of the unit and its devices) goes as `P` and `A` lines, see
 * [HeadUnitProfile.lines]: once the link is up, after every change of the profile and after the mode
 * changed, because the adapter drops the kept frames when its mode changes. For the default profile
 * outside the raw modes only the state of the phone module goes, the one frame the adapter has no
 * counterpart of; there the adapter's own frames are the rest of it. The questionnaire of the phone module
 * is a message of two frames, see [runPhoneModule]. The screen of the changer is not among these
 * lines: its function in 1E6 goes only while the changer plays in CD/MP3, next to the frame of the main menu.
 *
 * The levels of the head unit are the only frames the original app did not send: when the link
 * comes up, all five go 100 ms apart, and after that only a level that changed.
 *
 * The frames of one moment, like `M2`, `CN` and `CC` at the start of the CD mode, are sent in
 * the order they are listed here as long as the [scope] runs its coroutines one at a time.
 */
class EmulatorEngine(
    private val store: EmulatorStore,
    private val isConnected: StateFlow<Boolean>,
    private val send: suspend (String) -> Unit,
    /** The adapter was reset under the link: it knows nothing any more, and everything is sent to it anew. */
    resync: Flow<Unit> = emptyFlow(),
) {
    /** The link came up, or the adapter was reset under it: the connected state counts again from this moment. */
    private val session: Flow<Boolean> = merge(isConnected.map { Unit }, resync).map { isConnected.value }


    private val rdsRotator = TextRotator()
    private val navigationRotator = TextRotator()

    /** Sends frames until every returned job is cancelled. */
    fun start(scope: CoroutineScope): List<Job> = listOf(
        scope.launch { session.collectLatest { if (it) runMode() } },
        scope.launch { session.collectLatest { if (it) runNavigation() } },
        scope.launch { session.collectLatest { if (it) runProfile() } },
        scope.launch { session.collectLatest { if (it) runPhoneModule() } },
        scope.launch { session.collectLatest { if (it) runClusterMenu() } },
        scope.launch { session.collectLatest { if (it) runDiscText() } },
        scope.launch { session.collectLatest { if (it) runVolumes() } },
    )

    /**
     * The questionnaire of the phone module on 0x4B1, in whatever mode: the item "Phone" of the menu and the
     * items of the phone itself depend on it and not on the source the cluster shows. It is more than one frame
     * long, so it goes as a message each time and not as a line of the adapter's table, a few times a minute
     * while the module is in the profile: the cluster starts with the flags of the module clear, as it does
     * after the cluster itself was restarted.
     */
    private suspend fun runPhoneModule() {
        val questionnaire = Frames.phoneQuestionnaire()
        store.state.map { it.headUnit.phone }.distinctUntilChanged().collectLatest { phone ->
            while (phone) {
                ClusterMessages.commands(questionnaire, Frames.PHONE_QUESTIONNAIRE_ID).forEachIndexed { index, line ->
                    send(line)
                    delay(ClusterMessages.delayAfter(index, questionnaire))
                }
                delay(5_000)
            }
        }
    }

    private suspend fun runMode() = coroutineScope {
        store.state.map { it.mode }.distinctUntilChanged().collectLatest { mode ->
            when (mode) {
                Mode.OFF -> runOff()
                Mode.CD_MP3, Mode.BT_MUSIC -> runCdMp3()
                Mode.RADIO -> runRadio()
                Mode.AUX -> runAux()
                Mode.PHONE, Mode.USB -> runRaw(mode)
                Mode.MOD_MENU -> runModMenu()
            }
        }
    }

    /** A change of the profile while the link is up; the mode of the cluster has just sent the profile when it started. */
    private suspend fun runProfile() {
        store.state.map { it.headUnit }.distinctUntilChanged().drop(1).collect { headUnit ->
            headUnit.lines(raw = store.state.value.mode.isRaw()).forEach { line ->
                send(line)
                delay(20)
            }
        }
    }

    /** The first frame of a mode: the adapter drops the kept frames when its mode changes, so the profile follows right away. */
    private suspend fun sendMode(frame: String) {
        send(frame)
        val state = store.state.value
        state.headUnit.lines().forEach { line ->
            delay(20)
            send(line)
        }
        // The function of the menu or of the changer takes the place of the function of the adapter; in a raw
        // mode the function is the screen's own
        delay(20)
        screenFunction(state)?.let { send(it) }
        discText(state)?.let { send(it) }
    }

    /**
     * The frame 4D5 of the disc while the source is the CD: without the disc text of the adapter. With that text
     * the cluster sends the request of the type alone on OK in the list of the disc and chooses nothing, so a folder
     * is never entered (on the stand, 2026-12-29 01:11); without it OK chooses the line — a folder is entered, a
     * track is played. The changer needs the text: the folders are shown as the discs of its screen, and the list
     * there is not chosen from —, so with the changer the frame of the adapter stands. Null in the other modes.
     */
    private fun discText(state: EmulatorState): String? {
        if (state.mode != Mode.CD_MP3 && state.mode != Mode.BT_MUSIC) return null
        return if (state.music == MusicSource.CD) Frames.cyclic(0x4D5, 1_000, 0) else Frames.cyclicRemove(0x4D5)
    }

    /** The source — the CD or the changer — or the mode changes: the disc text follows. */
    private suspend fun runDiscText() {
        store.state.map { listOf(it.mode, it.music) }.distinctUntilChanged().collect { discText(store.state.value)?.let { send(it) } }
    }

    /**
     * The function of the head unit in 1E6 outside the raw modes, where the adapter sends its own: the main
     * menu while it is asked for, or else the screen of the changer while the changer plays in CD/MP3, or
     * nothing of ours — then the kept frame goes away and the function of the adapter returns. Null in a raw
     * mode: there every frame comes from the mode.
     */
    private fun screenFunction(state: EmulatorState): String? {
        if (state.mode.isRaw()) return null
        return when {
            state.menuOnCluster -> Frames.menuFunction()
            state.headUnit.changer && state.mode == Mode.CD_MP3 -> Frames.changerFunction()
            else -> Frames.cyclicRemove(0x1E6)
        }
    }

    /**
     * The menu is asked for or let go, the changer is switched on or off, the disc of it changes — or the mode
     * does: whatever of these changes, the function of the moment goes again.
     */
    private suspend fun runClusterMenu() {
        store.state
            .map { listOf(it.mode, it.menuOnCluster, it.headUnit.changer) }
            .distinctUntilChanged()
            .collect { screenFunction(store.state.value)?.let { send(it) } }
    }

    /**
     * A raw mode: the adapter is a pipe and every frame comes from here. The block of the navigation goes
     * as two frames of 0x4C0 every half second: the cluster forgets it about a second after the last one.
     */
    private suspend fun runRaw(mode: Mode) = coroutineScope {
        fun screen(state: EmulatorState): List<String> = when (mode) {
            Mode.PHONE -> listOf(Frames.phoneFunction())
            else -> Frames.source(state.usb.source)
        }
        fun text(state: EmulatorState): String = if (mode == Mode.PHONE) state.phone.text else state.usb.text
        suspend fun List<String>.go() = forEach { line ->
            send(line)
            delay(20)
        }
        send(Frames.rawHeadUnit())
        delay(60)
        launch { store.state.map { it.headUnit }.distinctUntilChanged().collect { it.lines(raw = true).go() } }
        launch {
            // Leaving the menu for a raw mode: the function of the adapter must not come back over the screen of the mode
            store.state.map { it.menuOnCluster }.distinctUntilChanged().drop(1).collect { screen(store.state.value).go() }
        }
        launch {
            store.state.map { screen(it) }.distinctUntilChanged().collectLatest { frames ->
                // The frames of the source that was shown before go first: the USB and the iPod are told apart
                // by more than the function in 1E6, and what is left of the other would stay on the cluster
                Frames.SOURCE_IDS.map { Frames.cyclicRemove(it) }.go()
                // With the iPod the track keeps its own frames; their collector sends them right after these
                if (store.state.value.usb.source != UsbSource.IPOD) Frames.IPOD_TRACK_IDS.map { Frames.cyclicRemove(it) }.go()
                frames.go()
            }
        }
        launch {
            // The track of the iPod: its number and the count of the tracks as kept frames; the texts of it follow
            // from `ClusterLink`, which waits for these. Without a chosen track the number is 0
            store.state.map { state ->
                state.mp3.takeIf { mode == Mode.USB && state.usb.source == UsbSource.IPOD }
                    ?.let { Frames.ipodTrack(if (it.trackName.isBlank()) 0 else it.trackNumber, it.tracksCount) }
            }.distinctUntilChanged().collectLatest { it?.go() }
        }
        launch { store.state.map { it.volumes }.distinctUntilChanged().collect { Frames.volumeFrames(it).go() } }
        launch { store.state.map { text(it) }.map { Frames.textLine(it) }.distinctUntilChanged().collect { send(it) } }
        var wasRunning = false
        while (true) {
            val state = store.state.value
            val running = state.navigation.started
            val arrow = Arrows.all.getOrNull(state.navigation.arrow)
            val block = when {
                running && arrow != null -> Frames.navigationBlock(state.navigation, arrow.code)
                wasRunning -> Frames.navigationOffBlock()
                else -> emptyList()
            }
            block.go()
            wasRunning = running
            delay(500)
        }
    }

    private suspend fun runOff() {
        // Switching the cluster off ends the guidance, as it did in the original app
        store.stopNavigation()
        var tick = 0
        while (true) {
            send(Frames.navigationEnabled(false))
            if (tick == 0) sendMode(Frames.modeOff()) else if (tick % 2 == 0) send(Frames.modeOff())
            tick++
            delay(500)
        }
    }

    /**
     * The item «Android» of the modded cluster: the adapter is a pipe, the profile of the head unit goes with its
     * «on» frames — the cluster then takes the navigation, and its pages (those of the mod too) show the navigation
     * pane —, the volumes and the block of the navigation go as in the other raw modes; nothing of a source does, the
     * pages are the mod's own (MainScreen, ModMenuHost).
     */
    private suspend fun runModMenu() = coroutineScope {
        send(Frames.rawHeadUnit())
        delay(60)
        launch { store.state.map { it.headUnit }.distinctUntilChanged().collect { it.lines(raw = true).forEach { line -> send(line); delay(20) } } }
        launch { store.state.map { it.volumes }.distinctUntilChanged().collect { Frames.volumeFrames(it).forEach { line -> send(line); delay(20) } } }
        var wasRunning = false
        while (true) {
            val state = store.state.value
            val running = state.navigation.started
            val arrow = Arrows.all.getOrNull(state.navigation.arrow)
            val block = when {
                running && arrow != null -> Frames.navigationBlock(state.navigation, arrow.code)
                wasRunning -> Frames.navigationOffBlock()
                else -> emptyList()
            }
            block.forEach { send(it) }
            wasRunning = running
            delay(500)
        }
    }

    private suspend fun runCdMp3() = coroutineScope {
        launch {
            var first = true
            while (true) {
                if (first) sendMode(Frames.modeCd()) else send(Frames.modeCd())
                first = false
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
            var first = true
            while (true) {
                // The value is read when the coroutine runs, not where it is started: the first station goes with the profile
                val withProfile = first
                launch { sendStation(withProfile) }
                first = false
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
    private suspend fun sendStation(withProfile: Boolean = false) {
        val radio = store.state.value.radio
        if (withProfile) sendMode(Frames.modeRadio()) else send(Frames.modeRadio())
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
        sendMode(Frames.modeAux())
        while (true) {
            delay(1_000)
            send(Frames.modeAux())
        }
    }

    /**
     * Tells the adapter the levels of the head unit: all five when the link comes up, because the adapter
     * knows none of them, and after that only the ones that changed. The adapter keeps a level on the cluster
     * by itself and takes a changed one there within 100 ms, so nothing has to be repeated.
     */
    private suspend fun runVolumes() {
        // What the adapter has been told on this link: nothing until the link is up
        var told: List<Int?>? = null
        store.state.map { it.volumes }.distinctUntilChanged().collectLatest { volumes ->
            val levels = volumes.levels()
            val before = told
            val now = before?.toMutableList() ?: mutableListOf<Int?>(null, null, null, null, null)
            // A slider that is being dragged gives a new value every few milliseconds, and every new value
            // ends the work on the previous one: a level is marked as told only once its frame has gone out
            Frames.volumes(volumes).forEachIndexed { index, frame ->
                if (before == null || before[index] != levels[index]) {
                    send(frame)
                    now[index] = levels[index]
                    told = now
                    delay(100)
                }
            }
        }
    }

    private suspend fun runNavigation() {
        var wasRunning = false
        // While the cluster is switched off, no guidance is sent, whatever the navigator reports
        // In a raw mode the block is sent by the mode itself, as frames
        store.state.map { it.navigation.started && it.mode != Mode.OFF && !it.mode.isRaw() }.distinctUntilChanged().collectLatest { running ->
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
