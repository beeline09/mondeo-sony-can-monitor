package ru.mondeosonycan.adg.source

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.mondeosonycan.adg.protocol.ClusterIds
import ru.mondeosonycan.adg.protocol.Destination
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Frames
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.protocol.MusicSource
import ru.mondeosonycan.adg.protocol.Mp3State
import ru.mondeosonycan.adg.protocol.NavigationState
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.RadioState
import ru.mondeosonycan.adg.protocol.RadioStation
import ru.mondeosonycan.adg.protocol.UsbSource
import ru.mondeosonycan.adg.protocol.navListName
import ru.mondeosonycan.adg.protocol.hexOf
import java.util.Locale
import ru.mondeosonycan.adg.protocol.CallLists
import ru.mondeosonycan.adg.protocol.ClusterEntry
import ru.mondeosonycan.adg.protocol.ClusterEvent
import ru.mondeosonycan.adg.protocol.ClusterFrame
import ru.mondeosonycan.adg.protocol.ClusterMessages
import ru.mondeosonycan.adg.protocol.IsotpReceiver
import ru.mondeosonycan.adg.protocol.PhoneState
import ru.mondeosonycan.adg.protocol.decode
import android.util.Log
import ru.mondeosonycan.adg.protocol.describe

/** What makes the list another one for the cluster: the folder, the kind of the list and the names of its lines. */
private typealias ListKey = Triple<List<Int>, Boolean, List<String>>

/**
 * What the user chose on the keys of the cluster in its menu «Навигация»; the app opens the navigator
 * with it and tells the user, see `MainScreen`.
 */
sealed interface NavigatorRequest {
    /**
     * A route to [target]: the name of a line of one of the lists, or the home address behind «Дома».
     * Empty when no address is set for «Дома»: then the navigator is opened alone.
     */
    data class Route(val target: String) : NavigatorRequest

    /** «Отм.проводн.»: the guidance is over. */
    object Cancel : NavigatorRequest
}

/** A line of the console: what went over the link to the adapter, in both directions. */
data class LogLine(
    val time: Long,
    /** Whether the line came from the cluster; otherwise the app sent it. */
    val fromCluster: Boolean,
    /** The line as it went over the link. */
    val text: String,
    /** What it means, in words; empty for a raw command of the console. */
    val note: String,
)

/** The list the cluster gets while the emulation is off: what the monitored player has in its queue. */
interface MonitorList {
    /** The player that is active; its queue is the list. Null when there is none. */
    val player: StateFlow<PlayerState?>

    /** The lines of the list, or null when the player has no list to show. */
    fun lines(): List<String>? = player.value?.queue?.takeIf { it.isNotEmpty() }

    /** The user chose the line number [index] on the cluster. */
    fun choose(index: Int)
}

/**
 * The exchange with the cluster through the adapter, both ways. The adapter only carries the frames:
 * `CH <id> <bytes>` from the cluster, `T<id> <bytes>` to it; what they mean is decided here.
 *
 * From the cluster: the request for a list is answered with a part of the list the app is looking at,
 * OK on a line opens the folder or chooses the track exactly as a tap in the app does, and the line
 * the cluster highlights is highlighted in the app.
 *
 * To the cluster: the title goes first — it makes the cluster open the list screen and ask for the list —
 * and the first part after it. It goes when the link comes up, when a track is chosen in the app, and when the
 * app has come into another folder and nothing was done in it for [SYNC_IDLE_MS] after that: walking the
 * folders in the app does not make the cluster flip through lists, and the texts of the emulator keep quiet
 * for that time as well. Should the cluster ask for a list while the app was walked, it gets the new one
 * at once. The track that was chosen reaches the cluster through the texts of the emulator too.
 *
 * What the user does on the keys of the cluster is followed in the app: OK on a line of the list, a cursor
 * or a pointer on a line, OK on an item of the cluster's menus — the app shows the page the cluster now
 * works with, whichever kind of player is on the page. The requests for the data of a list move nothing:
 * the cluster sends them for the screen it is on, its own menus included, and keeps sending them after
 * the app switched the mode, as a source change does not close those menus. Nor does a request move the
 * app right after the app switched the mode itself or sent the title of a list, or right after the link
 * came up. The station list (0x1F1) is no sign of anything: the cluster pulls it every few seconds while
 * its cursor is on the radio, and the firmware of the adapter sends that frame in the radio mode too.
 *
 * The cluster asks for the list itself (seen on the stand, 2026-12-26): six entries from the first when
 * the list opens, then one entry at a time until it has the whole list — «Загрузка данных» all the while —
 * and moves in it by its own means. It takes an answer only with the list id it asked with.
 *
 * What the cluster does with its keys is not all told to the head unit: the cursor moving in the list
 * sends nothing, and OK on a line only asks for another kind of list without naming the line — the line
 * is named once the head unit has switched to that kind, which the app cannot do yet.
 *
 * The lists of the cluster's own menus are answered whatever the page MP3 shows, on the same channel
 * (0x4C1, one message at a time): the three lists of its menu «Навигация», which the app keeps in
 * [NavigationState.lists], and the station lists of the radio bands, see [EmulatorState.stations]. OK in
 * the menu «Навигация» is told to the app as a [NavigatorRequest]; «Отм.проводн.» ends the guidance.
 */
/** The frame the modded cluster sends the keys of its «Android» page with. */
private const val MOD_MENU_EVENT_ID = 0x610

class ClusterLink(
    private val player: EmulatedPlayer,
    private val store: EmulatorStore,
    private val emulationOn: StateFlow<Boolean>,
    private val isConnected: StateFlow<Boolean>,
    /** A line to the adapter; gives back the number of the command, -1 when the line is no command. */
    private val send: suspend (String) -> Int,
    private val scope: CoroutineScope,
    private val now: () -> Long = System::currentTimeMillis,
    /** The adapter was reset under the link: the cluster gets the list anew, as after a reconnect. */
    resync: Flow<Unit> = emptyFlow(),
) {

    private val _log = MutableStateFlow<List<LogLine>>(emptyList())

    /** The link came up, or the adapter was reset under it. */
    private val linkSession: Flow<Boolean> = merge(isConnected.map { Unit }, resync.onStart { emit(Unit) }).map { isConnected.value }
    val log: StateFlow<List<LogLine>> = _log.asStateFlow()

    private val _tab = MutableSharedFlow<Destination>(extraBufferCapacity = TAB_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** The page the cluster opened with its keys; the app shows the same page. */
    val tab: SharedFlow<Destination> = _tab

    /**
     * Shows the [destination] as the cluster's keys would: for a page the user picks on another one, like the
     * device USB of the page MP3. It goes at once, whatever the cluster is doing: the user asked for it.
     */
    fun showTab(destination: Destination) {
        _tab.tryEmit(destination)
    }

    private val _monitorHighlighted = MutableStateFlow<Int?>(null)

    /** The line of the list of the monitored player that the cluster highlights, as its number in the queue. */
    val monitorHighlighted: StateFlow<Int?> = _monitorHighlighted.asStateFlow()

    /** What the monitored player has to list, while the emulation is off. */
    var monitor: MonitorList? = null

    private val _navigator = MutableSharedFlow<NavigatorRequest>(extraBufferCapacity = TAB_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** A key of the head unit while the app drives the item «Android» of the modded cluster (Mode.MOD_MENU): what it
     * did for the console, or null — the key is not the mod's, and the usual handling follows. */
    var modMenuKey: ((Int) -> String?)? = null

    /** What the user chose in the menu «Навигация» of the cluster with its keys. */
    val navigator: SharedFlow<NavigatorRequest> = _navigator

    private val _dials = MutableSharedFlow<String>(extraBufferCapacity = TAB_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** The frames of the cluster that the pages of the item «Android» go by (0x610): a key, the row under the cursor, the page. */
    private val _modEvents = MutableSharedFlow<ByteArray>(extraBufferCapacity = TAB_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val modEvents: SharedFlow<ByteArray> = _modEvents

    /** The number the cluster asks to dial with OK on a line of the book or of a list of calls, or with «Перезвонить». */
    val dials: SharedFlow<String> = _dials

    /** The list of the menu «Навигация» the cluster asked for last: OK on one of its names does not say which list it was. */
    private var navSlot = 0

    /** One message at a time goes to the cluster: the lines of two must not get mixed up. */
    private val transmitter = Mutex()

    /** Reads the call log of the phone into the lists of calls; null when the app has no way to, and the lists stay as they are. */
    var callLogReader: (suspend () -> Boolean)? = null

    /** Does what a key of the head unit is for and tells what it did; see HeadUnitKeys. */
    var onKey: ((Int) -> String)? = null

    /** The first line of the part of the list the cluster shows, as its number in the whole list. */
    private var partStart = 0

    /** The length of the list the cluster was sent last. */
    private var partLength = 0

    /** The sync that is waiting for the app to be left alone; cancelled by the next change, by a chosen track or by a request of the cluster. */
    private var syncJob: Job? = null

    @Volatile
    /** When the cluster chose a line with its OK the last time: the player changes right after that on the cluster's own account, see the collector of [player]. */
    private var clusterOpenedAt = 0L

    /**
     * One level of the folders as the cluster knows it: the id of its list and the folder it shows.
     *
     * The cluster is a terminal here: it asks for a list, and the app says which one. Every level has an
     * id of its own; the title of a list carries the ids of the levels above it as a stack, and «назад» on
     * the cluster takes one off it and asks for that list (see `ClusterMessages.title`). [levels] is that
     * stack, from the root to the level the cluster shows.
     */
    private class Level(var id: Int, val path: List<Int>)

    private var levels = listOf(Level(ROOT_LEVEL_ID, emptyList()))
    private var nextLevelId = ROOT_LEVEL_ID + 1

    /** The lines sent to the cluster for a level, by the id of its list: OK on the cluster names a line of them. */
    private val levelLines = mutableMapOf<Int, List<BrowseLine>>()

    private val current: Level get() = levels.last()

    /** An id no level of the stack has: a byte. */
    private fun newLevelId(): Int {
        val used = levels.map { it.id }.toSet()
        while (true) {
            val id = nextLevelId
            nextLevelId = if (nextLevelId == 0xFF) 1 else nextLevelId + 1
            if (id !in used) return id
        }
    }

    /**
     * The stack for the folder at [path]: the levels it has in common with the present stack keep their ids; [reserve] is
     * not given to a new one. The tree starts at the root of the library — or at the disc the changer plays: the disc is
     * the top of its tree, the cluster has no level above it (the page of the other discs is its own, 21.18)
     */
    private fun stackFor(path: List<Int>, reserve: Int? = null): List<Level> {
        val from = if (changer()) 1 else 0
        return (from..maxOf(from, path.size)).map { depth -> path.take(depth) }.map { sub ->
            levels.firstOrNull { it.path == sub } ?: Level(newLevelId().let { if (it == reserve) newLevelId() else it }, sub)
        }
    }

    /** The stack now stands for the folder at [path]; the lines of the levels that are gone are forgotten. */
    private fun setStack(path: List<Int>, reserve: Int? = null) {
        levels = stackFor(path, reserve)
        levelLines.keys.retainAll(levels.map { it.id }.toSet())
    }

    /** When the app switched the mode of the cluster the last time. */
    private var modeChangedAt = 0L

    /** The page the app left with its last switch of the mode; the cluster goes on asking for it while it is still on it. */
    private var modeChangedFrom: Destination? = null

    /** The mode before the last switch. */
    private var lastMode: Mode? = null

    /** When the link came up the last time. */
    private var linkUpAt = 0L

    /** The title went to the cluster at this moment: the list screen it opens now is the app's own doing. */
    private var titleAt = 0L

    /**
     * Where the cluster is in the list of the USB module: the folder of the library and the first entry of its page in
     * it. The cluster asks the top of the list when the page opens and after OK, and the line n of what it shows on
     * «вправо» — it does not say which folder that is, so the app keeps the way there. «Влево» from a nested list
     * it does not tell at all (it shows its cached copy of the list above), so the place is what the app believes,
     * and [answerModuleList] corrects it from the line asked for.
     */
    private var modulePlace = ModulePlace.TOP

    /** A line was chosen with OK: the cluster asks the top of the list again although its page is closed — the app does not follow that ask. */
    private var moduleAfterChoice = false

    /** When the line was chosen: the ask that follows comes at once, and a later one is the page opened again. */
    private var moduleAfterChoiceAt = 0L

    /** The messages of the cluster to the phone module on 0x4CE, see [ClusterEvent.Phone]. */
    private val phoneChannel = IsotpReceiver()

    /** The answers of the phone module go one at a time, in the order the cluster asked: the book, then the notice of a key that came meanwhile. */
    private val phoneAnswers = Mutex()

    /**
     * The results of the messages sent in protocol v2: the number of the command and the status of [txResultText].
     * The last ones are kept: the answer to a one-frame message comes before the sender gets to wait for it.
     */
    private val _transmitted = MutableSharedFlow<Pair<Int, Int>>(replay = 16, extraBufferCapacity = 16, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val transmitted = _transmitted.asSharedFlow()

    /**
     * Waits until the adapter reports the message [number] sent to the cluster — or not sent. With the text protocol
     * the frames were on the bus as soon as they were written, and the pauses between them were the app's own; in v2
     * the adapter paces them, and only it knows when a message is over. The status of the message, or null when
     * the adapter said nothing in time.
     */
    private suspend fun awaitTransmitted(number: Int): Int? =
        withTimeoutOrNull(TX_RESULT_TIMEOUT_MS) { transmitted.first { it.first == number }?.second }

    fun start() {
        lastMode = store.state.value.mode
        linkUpAt = now()
        // The link is up or the emulation was switched on: the cluster gets to know what is to be shown.
        // The emulation switched off, or the link down: the cluster shows no list of the player
        scope.launch {
            combine(linkSession, emulationOn) { up, on -> up && on }.distinctUntilChanged().collect {
                if (it) {
                    linkUpAt = now()
                    showList()
                } else {
                    _monitorHighlighted.value = null
                }
            }
        }
        // Another folder, another kind of list or other lines in it. The first state is left to the collector
        // of the link: it shows the list when the link is up. The user walking the folders in the app does not
        // reach the cluster at once: only when a track is chosen in the app, or after SYNC_IDLE_MS without a change.
        // What the cluster opened itself it asks for by itself: the change of the player that follows its OK
        // is not told back. The moment is taken before the player changes, so it holds whichever of the two
        // runs first — they are on different threads
        scope.launch {
            player.state.map(::keyOf).distinctUntilChanged().drop(1).collect {
                if (now() - clusterOpenedAt >= CLUSTER_OPEN_SETTLE_MS) scheduleSync()
            }
        }
        // The app switched the mode: the cluster needs a moment to follow, and the requests of that moment
        // are of the page it is leaving
        scope.launch {
            store.state.map { it.mode }.distinctUntilChanged().drop(1).collect { mode ->
                modeChangedAt = now()
                modeChangedFrom = Destination.of(lastMode)
                Log.d(TAG, "режим → $mode (был $lastMode, страница ${modeChangedFrom})")
                lastMode = mode
                // The media page of the cluster starts afresh: it gets to know the list of the player
                if (mode == Mode.CD_MP3 || mode == Mode.BT_MUSIC) showList()
                // The list of the USB module: an ask the cluster got no answer to (the app was on another page) it
                // holds until the module speaks — the module says it is here, and the cluster asks again
                if (mode == Mode.USB) scope.launch {
                    delay(MODULE_WAKE_MS)
                    transmit(ClusterMessages.moduleAlive(), "Модуль USB: «жив» — приборка повторяет задержанный запрос", ClusterMessages.MODULE_ID)
                }
            }
        }
        scope.launch {
            // A track chosen in the app: the cluster gets the list with it right away, and the waiting sync is not
            // needed any more. Chosen on the cluster itself, it knows already, and the title would only make it open
            // the list screen over the track
            player.picks.collect {
                if (!it) {
                    cancelSync()
                    showList()
                }
            }
        }
        // The texts of the track for the page of the iPod: the cluster forgets them when the number of the track in
        // 2E9 or the count in 2E8 changes — those frames go from `EmulatorEngine` on the same change —, so they
        // follow with a pause, and the cluster asks for the top of its list again after a choice on its keys, which
        // the answer of the list must reach first. Nothing is sent while no track is chosen
        scope.launch {
            store.state.map { Triple(it.mode, it.usb.source, it.mp3) }.map { (mode, source, mp3) ->
                mp3.takeIf { mode == Mode.USB && source == UsbSource.IPOD && it.trackName.isNotBlank() }
            }.distinctUntilChanged().collectLatest { mp3 ->
                if (mp3 != null) repeat(IPOD_TEXT_TIMES) { attempt ->
                    delay(if (attempt == 0) IPOD_TEXT_DELAY_MS else IPOD_TEXT_AGAIN_MS)
                    ipodTexts(mp3)
                }
            }
        }
    }

    /** The name and the artist of the track as the texts of the module, one message after the other. */
    private suspend fun ipodTexts(mp3: Mp3State) {
        transmit(ClusterMessages.moduleText(ClusterMessages.MODULE_TEXT_TITLE, mp3.trackName), "iPod: название «${mp3.trackName}»", ClusterMessages.MODULE_ID)
        delay(IPOD_TEXT_GAP_MS)
        transmit(ClusterMessages.moduleText(ClusterMessages.MODULE_TEXT_ARTIST, mp3.artistName), "iPod: исполнитель «${mp3.artistName}»", ClusterMessages.MODULE_ID)
    }

    /**
     * A page of the list of the USB module the cluster is on: the way to its list in the tree of the module (the
     * folders of the library, or the categories of the iPod) and the first entry of the page in it; [TOP] is the
     * first page of the root, the list the page opens with.
     */
    private data class ModulePlace(val path: List<Int>, val offset: Int = 0) {
        /** The first page of the root: no list is above it. */
        val isTop: Boolean get() = path.isEmpty() && offset == 0

        /** The list the cluster shows after «влево» from this one: the page before, or the first page of the folder above. */
        fun up(): ModulePlace = if (offset > 0) copy(offset = maxOf(0, offset - MODULE_PAGE)) else ModulePlace(path.dropLast(1), 0)

        companion object {
            val TOP = ModulePlace(emptyList(), 0)
        }
    }

/** A line the adapter sent. Everything but the frames of the cluster is left out: its ping, errors. */
    suspend fun onLine(line: String) {
        when {
            // Protocol v2: the adapter collected a whole message of the cluster (0x4CE) and answered its flow control itself
            line.startsWith("MSG ") -> line.split(' ').drop(2).mapNotNull { it.toIntOrNull(16)?.toByte() }.toByteArray().takeIf { it.isNotEmpty() }
                ?.let { message -> onPhoneMessage(message) }
            // What the adapter reports about a message of ours, an error or an event: for the console; the result
            // of a message also wakes the one that waits for it, see [awaitTransmitted]
            // Protocol v2: a key of the head unit — the volume, the tracks, play and pause, see HeadUnitKeys
            line.startsWith("KEY ") -> line.split(' ').takeIf { it.size == 3 }?.let { parts ->
                val code = parts[1].toIntOrNull()
                val down = parts[2].toIntOrNull()
                if (code != null && down == 1) onKey?.invoke(code)?.let {
                    write("", "Клавиша: $it", fromCluster = false)
                    Log.d(TAG, "клавиша $code: $it")
                }
            }
            line.startsWith("TR ") -> {
                val parts = line.split(' ')
                val number = parts.getOrNull(1)?.toIntOrNull()
                val status = parts.getOrNull(2)?.toIntOrNull()
                if (number != null && status != null) _transmitted.tryEmit(number to status)
                write("", "Адаптер: ${txResultText(line)}", fromCluster = false)
            }
            line.startsWith("EV ") -> write("", "Адаптер: событие ${line.substring(3)}", fromCluster = false)
            line.startsWith("ACK ") -> write("", "Адаптер: команда не принята ${line.substring(4)}", fromCluster = false)
            else -> {}
        }
        val frame = ClusterFrame.parse(line) ?: return
        if (frame.id == MOD_MENU_EVENT_ID) _modEvents.tryEmit(frame.bytes.copyOf())
        val event = frame.decode()
        write("CH %03X %s".format(Locale.US, frame.id, frame.hex()), event.describe(), fromCluster = true)
        if (event !is ClusterEvent.Stations) Log.d(TAG, "← ${"%03X".format(frame.id)} ${frame.hex()}: ${event.describe()}")
        // The cluster speaks ISO-TP to the phone module: the flow control goes back at once, or the rest of
        // the message never comes
        if (event is ClusterEvent.Phone) {
            phoneChannel.accept(event.frame) { send(ClusterMessages.frameCommand(ClusterMessages.PHONE_ID, PHONE_FLOW_CONTROL)) }
                ?.let { onPhoneMessage(it) }
        }
        // What the user did on the keys of the cluster names a page: the app shows the same page. The requests for the
        // data of a list are left out of this — the cluster sends them for whatever screen it is on, its own menus
        // included, and a source change does not close those (seen on the stand, 2026-12-27: after the app switched
        // to the radio, the cluster went on asking for the lists of its open menu, and the app jumped there)
        when (event) {
            // The cursor or OK in the list of the media page
            is ClusterEvent.Highlight, is ClusterEvent.Select -> askTab(Destination.MP3)
            is ClusterEvent.Source -> when {
                // OK on «Навигация» or on «Радио»: the two ask with the same frame, and it is the radio when the radio is on
                event.type == 2 && event.source == ClusterEvent.Source.NAVIGATION_OR_RADIO ->
                    askTab(if (store.state.value.mode == Mode.RADIO) Destination.RADIO else Destination.NAVIGATION)
                // An input of «Дополнит. входа»: the cluster names it when its line is reached — with «Дополнит. входа»
                // itself in the main menu, the one that plays — and OK on it sends nothing more. 9 is «Line In», E
                // «USB», F «iPod» (on the stand, 2026-12-27); the cluster stays where it is until the head unit
                // shows the screen of the input
                event.source == ClusterEvent.Source.INPUTS -> when (event.type) {
                    // An input named in the menu is a source of the page «Music»: the cluster is put on its screen and the
                    // page shows it as its device; the page itself is the one already shown when the user works the menu
                    ClusterEvent.Source.INPUT_LINE_IN -> { store.setMusic(MusicSource.LINE_IN); askTab(Destination.MP3) }
                    ClusterEvent.Source.INPUT_USB -> openUsb(UsbSource.USB)
                    ClusterEvent.Source.INPUT_IPOD -> openUsb(UsbSource.IPOD)
                    else -> {}
                }
                // OK on a line of the list, or on the disc or the changer in the menu: the user works with the media on the cluster
                event.type == 1 || event.type == 2 || event.type == 3 -> askTab(Destination.MP3)
                // OK on «Устройст. смены CD» in the menu: the cluster asks the head unit for the changer — the media
                // page is shown; which device plays there is chosen on it (the cluster sends this on the stand,
                // 2026-12-27; its item does not open there, see docs/ai-agents/cluster-fw/21)
                event.type == 0x09 -> askTab(Destination.MP3)
                event.type == 0x0C -> askTab(Destination.NAVIGATION)
                else -> {}
            }
            is ClusterEvent.NavAction -> askTab(Destination.NAVIGATION)
            else -> {}
        }
        // The lists of the cluster's own menus are answered whatever the page MP3 shows
        when (event) {
            is ClusterEvent.NavListRequest -> scope.launch { answerNavList(event) }
            is ClusterEvent.NavAction -> onNavAction(event)
            is ClusterEvent.Stations -> scope.launch { answerStations(event) }
            // The list of the USB module is the module's own: it is answered while the app is that module (the USB tab),
            // not from the OFF page or another source
            is ClusterEvent.ModuleListRequest -> if (store.state.value.mode == Mode.USB) scope.launch { answerModuleList(event) }
            is ClusterEvent.ModuleSelect -> if (store.state.value.mode == Mode.USB) onModuleSelect(event)
            else -> {}
        }
        if (emulationOn.value) {
            when (event) {
                // The cluster asks for a list. «Назад» in it asks for the level above: the app goes up to it as well.
                // Zero is what the cluster asks with when it has lost the id — entering the page of the disc
                // does that, and a zero in the title is no id for the cluster: the list goes under it for this
                // once, and the title names the level properly. Any other id out of the stack was left in the
                // cluster by an earlier stack — as after the app was walked to another folder: the current
                // level goes under that id
                is ClusterEvent.ListRequest -> {
                    if (event.listId != 0) lastAskedId = event.listId
                    val asked = levels.lastOrNull { it.id == event.listId }
                    val walked = cancelSync()
                    when {
                        asked != null && asked !== current -> {
                            // The cluster already has the stack of that level in its title: nothing is announced,
                            // or the list would become one under the head unit again and «назад» would not
                            // leave it for the main menu. The moment is taken before the player changes, so
                            // that the change is not taken for a walk in the app (see the collector of the player)
                            clusterOpenedAt = now()
                            levels = levels.take(levels.indexOf(asked) + 1)
                            player.open(asked.path)
                            scope.launch { answer(lines(current), event.first, event.count, event.listId) }
                        }
                        walked || asked == null -> {
                            if (walked || event.listId != 0) setStack(playerFolder(), event.listId)
                            if (event.listId != 0) current.id = event.listId
                            // In the mode of the changer the cluster asks with 0 whenever it enters its own page anew (after
                            // a disc change or an OK); a title in answer to that starts its loading anew (on the stand,
                            // 2026-12-29) — then the list goes under the 0 as it is
                            val lost = changer() && !walked && event.listId == 0 && titleAt != 0L
                            scope.launch { if (lost) answer(lines(current), event.first, event.count, 0) else announce(event.listId) }
                        }
                        else -> scope.launch { answer(lines(current), event.first, event.count, event.listId) }
                    }
                }
                // OK on a line: what the cluster opens itself it is told of at once; the pause is not to tell it again
                is ClusterEvent.Select -> {
                    cancelSync()
                    clusterOpenedAt = now()
                    // «Назад» to the top level may show it from the cache of the cluster without a word to the
                    // app (on the stand, 2026-12-28: it asks only when the column of its cache has less than the
                    // list before held). The frame tells the kind of the line OK was on — a folder or a track —,
                    // and that finds the level the cluster shows: the one from the top of the stack where such
                    // a line stands on that row
                    val folder = event.frame.id == ClusterIds.LIST
                    val shown = levels.lastOrNull { level ->
                        levelLines[level.id]?.getOrNull(event.id)?.let { (it !is BrowseLine.Track) == folder } == true
                    }
                    if (shown != null && shown !== current) {
                        levels = levels.take(levels.indexOf(shown) + 1)
                        player.open(shown.path)
                    }
                    // The list the cluster shows is not the one the app believes it does — another disc was chosen in the app
                    // and the cluster has not asked for its list yet (on the stand, 2026-12-29 18:20: OK on a track of the
                    // previous disc took a folder of the new one). Known by the kind: the frame says whether the line is a
                    // folder or a track, and the line of that number here is of the other kind. Nothing is chosen then; the
                    // title under the id the cluster asks with makes it ask for the list anew
                    val row = levelLines[current.id]?.getOrNull(event.id)
                    if (row != null && (row is BrowseLine.Track) != (event.frame.id != ClusterIds.LIST)) {
                        Log.d(TAG, "выбор прибора оставлен: строка ${event.id} здесь иного рода, чем приборка показала — её список устарел")
                        if (lastAskedId != 0) current.id = lastAskedId
                        scope.launch { announce() }
                        return
                    }
                    when (val chosen = levelLines[current.id]?.getOrNull(event.id)) {
                        // Into the folder: a new level on top of the stack. The cluster closes the list on OK, and
                        // «вправо» is the only way to open it again — inside the list the cluster does not act on
                        // «вправо» at all (on the stand, 2026-12-29) —; the title makes it ask for the new level then.
                        // What OK starts is the folder's first track: the cluster shows it on the screen of the disc
                        is BrowseLine.SubFolder -> {
                            levels = levels + Level(newLevelId(), chosen.path)
                            player.open(chosen.path)
                            firstTrack(chosen.path)?.let { player.choose(it, byCluster = true) }
                            scope.launch { announce() }
                        }
                        is BrowseLine.Track -> player.choose(chosen, byCluster = true)
                        else -> {}
                    }
                }
                is ClusterEvent.Highlight -> player.highlight(
                    event.index?.let { partStart + it - 1 } ?: event.id?.takeIf { it < player.lines().size }
                )
                else -> {}
            }
        } else {
            val monitor = monitor ?: return
            when (event) {
                // A line without a name would be an empty line on the cluster
                is ClusterEvent.ListRequest -> scope.launch {
                    monitor.lines()?.let { lines ->
                        answer(lines.map { name -> name.ifBlank { " " } to ClusterEntry.TYPE_FOLDER }, event.first, event.count, event.listId)
                    }
                }
                is ClusterEvent.Select -> if (event.id < partLength) monitor.choose(event.id)
                // The line the cluster highlights is highlighted in the app too
                is ClusterEvent.Highlight -> _monitorHighlighted.value =
                    event.index?.let { partStart + it - 1 } ?: event.id?.takeIf { it < partLength }
                else -> {}
            }
        }
    }

    /** A command typed in the console, as it is. */
    suspend fun sendRaw(text: String) {
        val command = text.trim()
        if (command.isEmpty()) return
        write(command, "", fromCluster = false)
        send(command)
    }

    /**
     * The messages the cluster sends the phone module on 0x4CE, put together out of its frames (on the stand,
     * 2026-12-27). `58 <key> <key> <key> 00 <page> <kind> 00 00` tells the module what happened on the keys
     * of the cluster: three bytes of the key, all zero when it is a state notice, the page it is on and the
     * kind of the event. The kind 1 is a page opened or changed — with the page 06 the book is wanted, see
     * [sendPhoneBook]; the kinds 5 and 8 are a key and a long one: the cluster raises such a request by itself
     * right after the book is announced, and again every four seconds while the page waits, and the page
     * shows the lines only once that request is answered too, see [sendPhoneStatus]. `0E <n>` asks for the
     * line [slot] of a list of calls — the bits 0…1 of `n` name the list and the rest number the line minus
     * one — see [sendPhoneCalls]. `0D 01 <number>` is OK on a line — the number is to be dialled — and
     * `0D 03` asks for the last number to be dialled again, «Перезвонить» in the menu of the phone; both
     * go to [dials].
     */
    private suspend fun onPhoneMessage(message: ByteArray) {
        // A message may be two bytes long, like `0D 03`: every part is cut to what there is
        fun part(from: Int, to: Int) = message.copyOfRange(from, minOf(to, message.size))
        val key = part(1, 4)
        val note = when {
            message.isEmpty() -> return
            message[0] == PHONE_KEY_EVENT.toByte() && message.size >= 7 ->
                "Телефон: событие приборки модулю: экран ${hexOf(part(5, 6))}, " +
                    (if (key.all { it == 0.toByte() }) "без клавиши" else "клавиша ${hexOf(key)}") +
                    ", код ${hexOf(part(6, 7))}"
            message[0] == PHONE_CALLS.toByte() && message.size >= 2 ->
                "Телефон: приборка просит ${callSlot(message[1])}-ю строку списка «${callListName(message[1].toInt() and 3)}»"
            message[0] == PHONE_DIAL.toByte() && message.size >= 2 && message[1] == PHONE_DIAL_NUMBER.toByte() ->
                "Телефон: приборка просит набрать номер ${number(part(2, message.size))} — OK на строке списка"
            message[0] == PHONE_DIAL.toByte() && message.size >= 2 && message[1] == PHONE_DIAL_AGAIN.toByte() ->
                "Телефон: приборка просит перезвонить — «Перезвонить» в её меню"
            else -> "Телефон: сообщение приборки модулю"
        }
        write(hexOf(message), note, fromCluster = true)
        // The answers go one at a time: a notice that comes while the book is still going is answered after it
        val first = message.firstOrNull()?.toInt()?.and(0xFF) ?: return
        when {
            first == PHONE_KEY_EVENT && message.size >= 7 -> when (message[6].toInt() and 0xFF) {
                PHONE_KIND_PAGE -> answerPhone { sendPhoneBook(BOOK_ANSWER_DELAY_MS) }
                PHONE_KIND_KEY, PHONE_KIND_LONG -> answerPhone { delay(PHONE_NOTICE_DELAY_MS); sendPhoneStatus("Телефон: событие клавиши подтверждено") }
            }
            first == PHONE_CALLS && message.size >= 2 -> {
                val list = message[1].toInt() and 3
                val slot = callSlot(message[1])
                answerPhone { sendPhoneCalls(list, slot) }
            }
            first == PHONE_DIAL && message.size >= 2 && message[1] == PHONE_DIAL_NUMBER.toByte() ->
                dial(number(part(2, message.size)), "набрать номер")
            first == PHONE_DIAL && message.size >= 2 && message[1] == PHONE_DIAL_AGAIN.toByte() -> {
                val last = store.state.value.phone.lastNumber
                if (last.isEmpty()) write("", "Телефон: перезвонить нечем — номера ещё не набирали", fromCluster = false)
                else dial(last, "перезвонить")
            }
        }
    }

    /** The line of a list of calls the cluster asks for with the byte of its request: the bits 2…7 are the number of the line minus one. */
    private fun callSlot(request: Byte): Int = ((request.toInt() and 0xFF) shr 2) + 1

    /** The name of a list of calls as the cluster shows it in its menu, by the number of its request. */
    private fun callListName(list: Int): String = when (list) {
        CallLists.LIST_INCOMING -> "Вход. звон."
        CallLists.LIST_OUTGOING -> "Исх. звон."
        CallLists.LIST_MISSED -> "Пропущ. вызовы"
        else -> "неизвестный список"
    }

    /** The number the cluster asks to dial goes to [dials] and is remembered for «Перезвонить». */
    private fun dial(number: String, what: String) {
        if (number.isEmpty()) {
            write("", "Телефон: приборка просит $what, но строки нет", fromCluster = false)
            return
        }
        store.updatePhone { it.copy(lastNumber = number) }
        write("", "Телефон: $what $number", fromCluster = false)
        _dials.tryEmit(number)
    }

    /**
     * A list of calls in answer to «Пропущ. вызовы», «Вход. звон.» or «Исх. звон.» opened on the cluster
     * (on the stand, 2026-12-27). The page takes its lines one message each, all of them before the notice
     * that ends «Загрузка данных». The cluster then asks for the second line, the third and the fourth, a
     * quarter of a second apart, and goes on asking for the line behind the last one every four seconds
     * until it gets the end of the list: a line sent for one of those asks does not show.
     */
    private suspend fun sendPhoneCalls(list: Int, slot: Int) {
        val name = callListName(list)
        // A call just made or missed is to be in the list: the log of the phone is read again before the answer
        if (store.state.value.phone.callLog) callLogReader?.invoke()
        val calls = store.state.value.phone.calls[list].filter { it.number.isNotBlank() }.take(PhoneState.CALLS_MAX)
        if (slot > 1) {
            delay(BOOK_ANSWER_DELAY_MS)
            transmit(ClusterMessages.phoneCallsEnd(), "Телефон: конец списка «$name»", ClusterMessages.PHONE_ID)
            return
        }
        delay(BOOK_ANSWER_DELAY_MS)
        calls.forEachIndexed { index, call ->
            val number = transmit(
                ClusterMessages.phoneCall(list, call.copy(name = call.name.ifBlank { call.number })),
                "Телефон: список «$name», строка ${index + 1} из ${calls.size}",
                ClusterMessages.PHONE_ID,
            )
            // The receiver of the cluster is still handing the last message to its handlers when the next
            // one would come: its first frame is dropped without a trace (two lines of three lost with
            // 15 ms on the stand, 2026-12-27). In v2 the adapter keeps this pause itself, and the line
            // goes once the last one is through
            if (number >= 0) awaitTransmitted(number) else delay(PHONE_MESSAGE_GAP_MS)
        }
        if (calls.isNotEmpty()) delay(BOOK_PUBLISH_DELAY_MS)
        sendPhoneStatus("Телефон: список «$name» передан")
    }

    /** One answer of the phone module at a time, in the order the cluster asked for them. */
    private fun answerPhone(answer: suspend () -> Unit) {
        scope.launch { phoneAnswers.withLock { answer() } }
    }

    /**
     * The phone book in answer to «Телеф. книга» opened on the cluster: its lines in one message and the
     * notice that ends the page «Загрузка данных». The cluster keeps loading for some five seconds and
     * then gives up, and the lines without the notice stay invisible (on the stand, 2026-12-27).
     *
     * The book does not go at once: right after its request the cluster still sends frames of its own, and
     * the flow control for the first frame of the book waits behind them — up to a second on the stand
     * (2026-12-27) — while its receiver gives up waiting for it in some sixty milliseconds. The cluster
     * waits for the book for five seconds, so the answer starts a moment later.
     */
    private suspend fun sendPhoneBook(answerDelay: Long) {
        delay(answerDelay)
        val lines = store.state.value.phone.book.filter { it.name.isNotBlank() || it.number.isNotBlank() }.take(PhoneState.BOOK_PAGE)
        if (lines.isNotEmpty()) {
            val number = transmit(ClusterMessages.phoneBook(lines), "Телефон: книга, строк ${lines.size}", ClusterMessages.PHONE_ID)
            // In v2 the book is still going while the app could already be sending: its twenty-odd frames take
            // a third of a second on the bus, and the notice that went meanwhile ended the list empty
            // («Нет записи», on the stand 2026-12-27)
            if (number >= 0) awaitTransmitted(number)
            // The cluster copies the lines into the list a moment after the message, and only while it still
            // counts them: the notice that follows zeroes the count, and a list copied after it comes out
            // empty — «Нет записи» (on the stand, 2026-12-27: without a pause two of two, with 30 ms one
            // of fourteen)
            delay(BOOK_PUBLISH_DELAY_MS)
        }
        sendPhoneStatus("Телефон: книга передана")
    }

    /**
     * The notice that the module is through: the page leaves «Загрузка данных». The cluster raises a request
     * of its own right behind it — the key that opened the page — and that request puts the page back to
     * waiting: the page shows the lines only when a notice follows that request too, so every request of
     * a key is answered with this one (on the stand, 2026-12-27). The lines are not sent again for it: a
     * list sent again makes the cluster raise the same request once more, every 350 milliseconds.
     */
    private suspend fun sendPhoneStatus(note: String) {
        transmit(ClusterMessages.phoneBookReady(), note, ClusterMessages.PHONE_ID)
    }

    /** The line `TR <sequence> <status> <id>` of the adapter: whether a message of ours went to the cluster. */
    private fun txResultText(line: String): String {
        val parts = line.split(' ')
        val id = parts.getOrNull(3)?.toIntOrNull(16)?.let { "0x%03X".format(Locale.US, it) } ?: "?"
        val what = when (parts.getOrNull(2)?.toIntOrNull()) {
            0 -> "сообщение $id передано приборке"
            1 -> "приборка не подтвердила поток сообщения $id — сообщение не принято"
            2 -> "приборка не подтвердила поток после блока частей сообщения $id — сообщение прервано"
            3 -> "приборка ответила «переполнение» на сообщение $id"
            4 -> "сообщение $id снято адаптером"
            else -> "сообщение $id: статус ${parts.getOrNull(2)}"
        }
        return what
    }

    /** The number of a dial request: its bytes up to the zero that ends it; a number is plain ASCII. */
    private fun number(bytes: ByteArray): String = bytes.takeWhile { it != 0.toByte() }.toByteArray().toString(Charsets.ISO_8859_1)

    /** The console is emptied. */
    fun clearLog() {
        _log.value = emptyList()
    }

    /** The list of the player goes to the cluster again, from its first part, with what the app walked to. */
    suspend fun showList() {
        setStack(playerFolder())
        val quiet = changer() && rejoinFunction()
        announce()
        if (quiet) {
            // The page of the disc is served by now; the page of the list may open again
            delay(DISC_READY_GAP_MS)
            val loud = Frames.changerDisc(playerFolder().first().let { it + 1 }, store.state.value.headUnit.changerDiscs)
            write(loud, "Чейнджер: вид списка снова 2 — страница списка может открываться", fromCluster = false)
            send(loud)
        }
    }

    /** The disc the cluster was told of the last time in the mode of the changer; null when it was not told of one. */
    private var toldDisc: Int? = null

    /** The id the cluster asked the list with the last time: the one it asks with again when it shows its page anew. */
    private var lastAskedId = 0

    /**
     * In the mode of the changer the cluster draws the list on its page itself, out of what it loaded when it entered
     * that page — a new title only redraws it: after another disc was chosen in the app the old list stood until an OK
     * (on the stand, 2026-12-29 18:26). What makes it enter its page is the state of the disc (`FUN_0005dce6`: while it
     * is not 3 its own page is asked for anew, with the id 0) — so the new disc is «loading» in 2DC for a moment and then
     * ready again, as a changer does. While it loads, and until its page is served after the title, the bits of the list
     * kind in 2DA are not 2: then the page of the list does not open beside it, and the cluster takes an answer only for
     * its last request (on the stand, 18:53…19:03: with both pages asking, the answer for the page of the disc was
     * dropped and its old rows stayed, cut to the count of the new list). Tells whether the kind is left quiet for
     * `showList` to restore. Nothing of this on the first list of the mode: the cluster enters the function by itself then
     */
    private suspend fun rejoinFunction(): Boolean {
        val disc = playerFolder().firstOrNull() ?: return false
        val told = toldDisc
        toldDisc = disc
        if (told == null || told == disc) return false
        val head = store.state.value.headUnit
        suspend fun sendLines(state: Int, kind: Int, note: String) = listOf(
            Frames.discState(state, disc + 1),
            Frames.changerDisc(disc + 1, head.changerDiscs, kind),
        ).forEach {
            write(it, note, fromCluster = false)
            send(it)
        }
        sendLines(DISC_LOADING, Frames.LIST_KIND_QUIET, "Чейнджер: диск ${disc + 1} «загружается» — приборка войдёт в свою страницу и спросит список")
        delay(DISC_LOAD_MS)
        sendLines(DISC_READY, Frames.LIST_KIND_QUIET, "Чейнджер: диск готов, вид списка пока не 2 — страница списка не открывается")
        return true
    }

    /**
     * The folder the cluster is told of: the one the app shows — but the changer has no root of the library to show,
     * the disc it plays is its top level, so with the app at the root the cluster gets the tracks of the disc
     */
    private fun playerFolder(): List<Int> {
        val folder = player.state.value.folder
        return if (changer() && folder.isEmpty()) listOf(store.state.value.headUnit.changerDisc - 1) else folder
    }

    /**
     * The cluster gets to know the current level: the title with the stack of the levels above it and the
     * first part of its list. A title alone makes the cluster ask for the list when it opens it. When the
     * cluster is asking already, [listId] is the id it asked with — the part goes under it, or the cluster
     * would not take it.
     */
    private suspend fun announce(listId: Int = current.id) {
        if (!emulationOn.value || !isConnected.value) return
        // The title is the list of the disc; the module and the input are asked for in their own way, see `answerModuleList`
        if (store.state.value.mode != Mode.CD_MP3 && store.state.value.mode != Mode.BT_MUSIC) return
        // The texts of the emulator were kept back while the app was walked: they go with the list
        player.sync()
        val above = levels.dropLast(1).map { it.id }
        transmit(ClusterMessages.title(current.id, above), "Заголовок списка")
        titleAt = now()
        // The cluster wants a list of at least one line: an empty folder is told so in the only line
        sendPart(lines(current), 0, listId = listId)
    }

    /** The lines of the level as the cluster gets them: folders and tracks, no way up — «назад» is the way up. */
    private fun lines(level: Level): List<Pair<String, Int>> {
        val lines = player.linesAt(level.path).filterNot { it is BrowseLine.Up }
        levelLines[level.id] = lines
        return if (lines.isEmpty()) listOf(EMPTY_LIST to ClusterEntry.TYPE_FOLDER) else lines.map(::line)
    }

    /**
     * The request of the cluster for the list: [count] lines from the entry number [first], the one
     * the cluster names, under the id it asked with. Six from the first when the list opens; after that
     * the cluster loads the rest of the list one entry at a time and shows nothing until it has them all
     * (seen on the stand, 2026-12-26), so those are answered with the one entry asked for.
     */
    private suspend fun answer(lines: List<Pair<String, Int>>, first: Int, count: Int, listId: Int) {
        // A request that «назад» raises comes while the cluster is still reopening the page of the list: an answer
        // that arrives at once is dropped, and it asks again in four seconds — the list stands at «Загрузка данных»
        // all that time (on the stand, 2026-12-28)
        delay(BACK_ANSWER_DELAY_MS)
        val length = minOf(lines.size, ClusterMessages.LIST_MAX)
        sendPart(lines, first.coerceIn(0, length - 1), count.coerceAtLeast(1), listId)
    }

    /** The [count] lines that start with the line [start] go out under the id [listId], and the app forgets a highlight outside them. */
    private suspend fun sendPart(lines: List<Pair<String, Int>>, start: Int, count: Int = ClusterMessages.VISIBLE_MAX, listId: Int = current.id) {
        val length = minOf(lines.size, ClusterMessages.LIST_MAX)
        val end = minOf(start + count, length)
        val entries = (start until end).map { ClusterEntry(it, lines[it].first, lines[it].second) }
        transmit(ClusterMessages.list(length, entries, listId), "Список: строки ${start + 1}…$end из $length")
        partStart = start
        partLength = length
        player.highlight(player.state.value.highlighted?.takeIf { it in start until end })
        _monitorHighlighted.value = _monitorHighlighted.value?.takeIf { it in start until end }
    }

    /**
     * The message goes to the cluster as raw frames, with the pauses its ISO-TP receiver needs; the lists
     * go on 0x4C1, the phone book on 0x4C6. On the phone channel a block of frames goes only once the
     * cluster confirmed with its flow control (`30 <frames a block>` on 0x4CE) that it takes the message:
     * its receiver drops every frame that comes before the confirmation, and it does not confirm at all
     * when its bus is busy at that moment (on the stand, 2026-12-27, every second message) — without a
     * confirmation the first frame goes again, the receiver takes it as a new message.
     *
     * Gives back the number of the command, to wait for its result with [awaitTransmitted]; -1 when the line
     * is no command.
     */
    private suspend fun transmit(message: ByteArray, note: String, id: Int = ClusterMessages.ID): Int = transmitter.withLock {
        // The adapter cuts the message into ISO-TP frames, pads them, waits for the flow control of the cluster,
        // sends the first frame again when none comes and paces the rest; the result comes as a line `TR` for the console
        val hex = message.joinToString(" ") { "%02X".format(Locale.US, it.toInt() and 0xFF) }
        val line = "SM %03X 0 %s".format(Locale.US, id, hex)
        write(line, note, fromCluster = false)
        // Numbers of commands come round: a result kept from a command with this number long ago must not pass
        // for the result of this one
        _transmitted.resetReplayCache()
        send(line)
    }

    /**
     * The request of the cluster for a list of its menu «Навигация» (on the stand, 2026-12-26): when the
     * list opens it asks for six names from the first, and the answer tells with its second byte how
     * many names the whole list has. After that the cluster loads the rest one name at a time, asking
     * with the number of the last name it has, and reads exactly one name after it; until it has them
     * all it shows «Загрузка данных» and asks again every 2.8 seconds. The answer goes on 0x4C1, like
     * every list; on 0x4C0, the channel of the block of the navigation, the cluster does not take it.
     */
    private suspend fun answerNavList(request: ClusterEvent.NavListRequest) {
        navSlot = request.slot
        val list = navListName(request.slot)
        val names = store.state.value.navigation.shownLists.getOrNull(request.slot).orEmpty()
        if (request.continuation) {
            val name = names.getOrNull(request.first) ?: return
            transmit(
                ClusterMessages.navList(names.size, request.slot, listOf(ClusterEntry(request.first + 1, name))),
                "Список навигации «$list»: строка ${request.first + 1}",
            )
            return
        }
        // The cluster wants a list of at least one line: an empty one is told so in the only line
        val total = maxOf(1, names.size)
        val first = request.first.coerceIn(1, total)
        val rows = if (request.rows in 1..ClusterMessages.VISIBLE_MAX) request.rows else ClusterMessages.VISIBLE_MAX
        val end = minOf(first + rows, total + 1)
        val entries = (first until end)
            .mapNotNull { number -> names.getOrNull(number - 1)?.let { ClusterEntry(number, it) } }
            .ifEmpty { listOf(ClusterEntry(first, EMPTY_LIST)) }
        transmit(ClusterMessages.navList(total, request.slot, entries), "Список навигации «$list»: строки $first…${end - 1} из $total")
    }

    /**
     * The request of the cluster for the list of the USB module, the page «AUX - iPod» of its menu «Дополнит.
     * входа» (on the stand, 2026-12-28). «Вправо» on a line asks for that line with its number — the number of the
     * line in the list the cluster shows — and what is answered is shown as the next list: the list a
     * [ModuleLine.Into] line opens (a folder, a category of the iPod, the next page), or the same list again when
     * the line is a track or there is no such line: a track has nothing to open, OK plays it ([onModuleSelect]).
     * The ask does not say which list is meant, and «влево» from a nested list is not told to the module at all —
     * the cluster shows its cached copy of the list above —, so the app keeps the place ([modulePlace]); when the
     * list has no line with that number, the cluster is higher than the app believed, and the way up is walked one
     * list at a time. The page of the app follows the folder of the library that was opened, as it does in the list
     * of the disc.
     *
     * The page of the cluster is the menu of an iPod (on the stand, 2026-12-28: the icon of a line is fixed by its
     * number — a playlist, an artist, an album, folders, a song —, and the arrow is drawn on the first five lines),
     * so with the source iPod the top list is made as that menu expects, [IPOD_CATEGORIES]; with the source USB
     * the top list is the root of the library.
     *
     * Every page holds at most six lines — the cluster takes six and gives every answer's first line the number
     * 1, so a longer list would have lines the choice could not tell apart; a longer one ends with the line
     * «Ещё» that asks for the next page. The answer repeats the words of the ask and the number of the line
     * it asked for, or the cluster drops it.
     */
    private suspend fun answerModuleList(request: ClusterEvent.ModuleListRequest) {
        if (request.count == 0) {
            // The top of the list: the page opened — or the ask that follows a choice, which the app does not
            // follow: the page of the app stays where the chosen track is
            val afterChoice = moduleAfterChoice && now() - moduleAfterChoiceAt <= MODULE_CHOICE_SETTLE_MS
            modulePlace = ModulePlace.TOP
            if (!afterChoice) openOnApp(emptyList())
            moduleAfterChoice = false
        } else {
            var place = modulePlace
            var line = moduleLines(place).getOrNull(request.count - 1)
            // No line with that number: the cluster shows a list above the one the app believed it was on
            while (line == null && !place.isTop) {
                place = place.up()
                line = moduleLines(place).getOrNull(request.count - 1)
            }
            modulePlace = if (line is ModuleLine.Into) line.place.also(::openedOnApp) else place
        }
        val rows = moduleLines(modulePlace)
        transmit(
            ClusterMessages.moduleList(rows.size, rows.map { it.name }, request.path1, request.path2, request.echo),
            "Список модуля USB: ${if (modulePlace.isTop) "начало" else "строка ${request.count}"}, ${rows.size} записей",
            ClusterMessages.MODULE_ID,
        )
    }

    /** A line of the list of the USB module as the app keeps it: [Into] opens another list, [Play] is a track; [track] is null when the list is the monitor's, which has nothing to play. */
    private sealed interface ModuleLine {
        val name: String

        data class Into(override val name: String, val place: ModulePlace) : ModuleLine

        data class Play(override val name: String, val track: BrowseLine.Track?) : ModuleLine
    }

    /** The lines of the page of the list of the module the cluster is on: the entries of its list from the first entry of the page, the sixth line being «Ещё» for the rest. */
    private fun moduleLines(place: ModulePlace): List<ModuleLine> {
        val entries = if (emulationOn.value) moduleEntries(place.path) else monitor?.lines().orEmpty().filterNot { it.isBlank() }.map { ModuleLine.Play(it, null) }
        val shown = entries.drop(place.offset)
        return when {
            entries.isEmpty() -> listOf(ModuleLine.Play(EMPTY_LIST, null))
            shown.size <= ClusterMessages.VISIBLE_MAX -> shown
            else -> shown.take(MODULE_PAGE) + ModuleLine.Into(MODULE_MORE, place.copy(offset = place.offset + MODULE_PAGE))
        }
    }

    /**
     * The entries of the list of the module the [path] leads to. With the source iPod it is the menu of an iPod:
     * «Плейлисты» are the folders of the root with everything inside them, «Исполнители» and «Альбомы» come from
     * the tags of the tracks, «Папки» is the tree of the library, «Песни» is every track of it — a playlist is a
     * folder of the root, with everything inside it. With the source USB
     * it is the tree of the library itself.
     */
    private fun moduleEntries(path: List<Int>): List<ModuleLine> {
        val library = player.state.value.library
        val ipod = store.state.value.music == MusicSource.IPOD
        if (!ipod) return folderLines(library, path, emptyList())
        if (path.isEmpty()) return IPOD_CATEGORIES.mapIndexed { index, name -> ModuleLine.Into(name, ModulePlace(listOf(index))) }
        val inside = path.drop(1)
        return when (path[0]) {
            IPOD_PLAYLISTS -> if (inside.isEmpty()) folderLines(library, emptyList(), path).filterIsInstance<ModuleLine.Into>() else Library.folder(library, inside)?.let { tracksInside(it, inside) }.orEmpty()
            IPOD_FOLDERS -> folderLines(library, inside, path.dropLast(inside.size))
            IPOD_ARTISTS -> grouped(iPodGroups(library) { it.artist }, inside, path)
            IPOD_ALBUMS -> grouped(iPodGroups(library) { if (it.artist.isBlank()) it.album else "${it.artist} — ${it.album}" }, inside, path)
            else -> Library.flat(library).map { play(it.ref, it.track) }
        }
    }

    /** The folders and the tracks of the folder of the library at [folder] as lines of the list of the module; [prefix] is the way to that folder in the tree of the module. */
    private fun folderLines(library: MediaFolder, folder: List<Int>, prefix: List<Int>): List<ModuleLine> {
        val node = Library.folder(library, folder) ?: return emptyList()
        return node.folders.mapIndexed { index, sub -> ModuleLine.Into(name(BrowseLine.SubFolder(folder + index, sub.name)), ModulePlace(prefix + folder + index)) } +
            node.tracks.mapIndexed { index, track -> play(TrackRef(folder, index), track) }
    }

    /** Every track of the folder and of everything inside it, with where it is. */
    private fun tracksInside(folder: MediaFolder, path: List<Int>): List<ModuleLine> =
        folder.tracks.mapIndexed { index, track -> play(TrackRef(path, index), track) } +
            folder.folders.flatMapIndexed { index, sub -> tracksInside(sub, path + index) }

    /** The tracks of the library by [tag] — an artist or an album — in the order of the tags; the tracks without the tag are left out. */
    private fun iPodGroups(library: MediaFolder, tag: (MediaTrack) -> String): List<Pair<String, List<LibraryTrack>>> =
        Library.flat(library).filter { tag(it.track).isNotBlank() }.groupBy { tag(it.track) }
            .map { (name, tracks) -> name to tracks }.sortedWith(compareBy(nameOrder) { it.first })

    /** The list of the groups, or the tracks of the group number [inside] when the way leads into one. */
    private fun grouped(groups: List<Pair<String, List<LibraryTrack>>>, inside: List<Int>, path: List<Int>): List<ModuleLine> =
        if (inside.isEmpty()) groups.mapIndexed { index, (name, _) -> ModuleLine.Into(name, ModulePlace(path + index)) }
        else groups.getOrNull(inside.first())?.second.orEmpty().map { play(it.ref, it.track) }

    private fun play(ref: TrackRef, track: MediaTrack): ModuleLine.Play {
        val line = BrowseLine.Track(ref, track)
        return ModuleLine.Play(name(line), line)
    }

    /**
     * OK on a line of the list of the module: the frame 0x1FB with the number of the line — its place in the list
     * the cluster shows, whatever number the app gave the record. A track is played, as OK on a track in the list
     * of the disc; a folder is not opened — «вправо» does that on the cluster, and the page of the cluster closes on
     * OK anyway. A folder — or a category of the iPod — starts its first track, the first one met inside it
     * ([firstPlay]). The line is taken from the list the app believes the cluster is on; after «влево», which is not
     * told, that may be another list, and the choice is wrong once — the cluster asks for the top of the list again
     * after OK, and the app is back at the root.
     */
    private fun onModuleSelect(event: ClusterEvent.ModuleSelect) {
        moduleAfterChoice = true
        moduleAfterChoiceAt = now()
        if (!emulationOn.value) return
        when (val line = moduleLines(modulePlace).getOrNull(event.id - 1)) {
            is ModuleLine.Play -> line.track?.let { player.choose(it, byCluster = true) }
            is ModuleLine.Into -> firstPlay(line.place)?.let { player.choose(it, byCluster = true) }
            null -> {}
        }
    }

    /** The first track of the list the [place] leads to, looking into the first folder of it when the list has none of its own. */
    private fun firstPlay(place: ModulePlace, depth: Int = 0): BrowseLine.Track? {
        if (depth > 6) return null
        val lines = moduleEntries(place.path)
        (lines.firstOrNull { it is ModuleLine.Play } as? ModuleLine.Play)?.let { return it.track }
        return (lines.firstOrNull { it is ModuleLine.Into } as? ModuleLine.Into)?.let { firstPlay(it.place, depth + 1) }
    }

    /** The cluster walked into a folder of the library: the page of the app shows it too; the categories of the iPod have no page of their own. */
    private fun openedOnApp(place: ModulePlace) {
        val folder = if (store.state.value.music == MusicSource.IPOD) place.path.takeIf { it.firstOrNull() == IPOD_FOLDERS }?.drop(1) ?: return else place.path
        openOnApp(folder)
    }

    /**
     * The disc mode with the changer of the profile — the cluster shows its changer screen then whatever chip of the
     * page «Music» is marked (the chip "CD" turns the changer of the profile off itself). Decided by the profile and not
     * by the chip: at link-up the chip of the page may not be restored yet, and the cluster must not get the root of the
     * library for the list of a disc (on the stand, 2026-12-29)
     */
    private fun changer(): Boolean = store.state.value.headUnit.changer && store.state.value.mode.let { it == Mode.CD_MP3 || it == Mode.BT_MUSIC }

    /** The first track of the folder of the library at [path] — or of the first folder inside it that has one. */
    private fun firstTrack(path: List<Int>): BrowseLine.Track? {
        val node = Library.folder(player.state.value.library, path) ?: return null
        node.tracks.firstOrNull()?.let { return BrowseLine.Track(TrackRef(path, 0), it) }
        return node.folders.indices.firstNotNullOfOrNull { firstTrack(path + it) }
    }

    /** The cluster walked into a folder: the page of the app shows it too, and the list of the disc is not told of it. */
    private fun openOnApp(path: List<Int>) {
        if (!emulationOn.value) return
        clusterOpenedAt = now()
        cancelSync()
        player.open(path)
    }

    /** OK in the menu «Навигация» of the cluster, pressed on its keys: the guidance is cancelled, or the navigator is asked for a route. */
    private fun onNavAction(event: ClusterEvent.NavAction) {
        val navigation = store.state.value.navigation
        when (event.action) {
            NAV_ACTION_CANCEL -> {
                store.stopNavigation()
                _navigator.tryEmit(NavigatorRequest.Cancel)
            }
            NAV_ACTION_HOME -> _navigator.tryEmit(NavigatorRequest.Route(navigation.home))
            // The index is the number of the line, the first one being 1. A list the cluster has cached it opens
            // without asking, so the list it asked for last is a guess only: the name comes from that list when
            // it has one on this line, and otherwise from the first list that has
            NAV_ACTION_ENTRY -> {
                val number = event.index - 1
                val lists = navigation.shownLists
                val withName = (0 until NavigationState.LIST_COUNT).filter { !lists.getOrNull(it).orEmpty().getOrNull(number).isNullOrBlank() }
                (if (navSlot in withName) navSlot else withName.firstOrNull())
                    ?.let { lists[it].getOrNull(number) }
                    ?.let { _navigator.tryEmit(NavigatorRequest.Route(it)) }
            }
        }
    }

    /**
     * The request of the cluster for the station list of a bank (on the stand, 2026-12-26): [ClusterEvent.Stations.count]
     * lines from the number [ClusterEvent.Stations.index], six at a time when it opens the page of a band
     * and one at a time after that; a line beyond the list is empty, which the cluster takes. It asks
     * for the bank of the band that plays, when the preset number changes and while it shows the radio.
     */
    private suspend fun answerStations(request: ClusterEvent.Stations) {
        val band = RadioBand.entries.firstOrNull { radioBank(it) == request.bank } ?: return
        val stations = store.state.value.stations[band].orEmpty()
        val count = request.count.coerceIn(1, ClusterMessages.VISIBLE_MAX)
        val entries = (request.index until request.index + count)
            .filter { it in 1..RadioState.MAX_STATIONS }
            .map { number -> ClusterEntry(number, stations.getOrNull(number - 1)?.let { stationName(band, it) } ?: "") }
        if (entries.isEmpty()) return
        val last = entries.last().id
        transmit(
            ClusterMessages.stations(request.bank, entries),
            "Список станций ${band.label}: записи ${entries.first().id}…$last из ${stations.size}",
        )
    }

    /** The line as the cluster gets it: its name and its type, a track being told apart from a folder. */
    private fun line(line: BrowseLine): Pair<String, Int> =
        name(line) to if (line is BrowseLine.Track) ClusterEntry.TYPE_TRACK else ClusterEntry.TYPE_FOLDER

    private fun name(line: BrowseLine): String = when (line) {
        BrowseLine.Up -> UP_NAME
        is BrowseLine.SubFolder -> line.name
        is BrowseLine.Track -> if (player.state.value.flat) line.track.label else line.track.title
    }

    /** What makes the list on the cluster another one: the folder, the kind of the list and the lines of it. */
    private fun keyOf(state: EmulationState): ListKey =
        Triple(state.folder, state.flat, player.lines(state).map(::name))

    /** The cluster hears of the change in the list once the app is left alone for SYNC_IDLE_MS. */
    private fun scheduleSync() {
        cancelSync()
        syncJob = scope.launch {
            delay(SYNC_IDLE_MS)
            syncJob = null
            showList()
        }
    }

    /** The cluster named the USB or the iPod: it is put on that screen, and the page «Music» shows it as its device. */
    private fun openUsb(source: UsbSource) {
        store.setMusic(if (source == UsbSource.IPOD) MusicSource.IPOD else MusicSource.USB)
        askTab(Destination.MP3)
    }

    /**
     * The page the cluster asked for is opened in the app. Not right after the app switched the mode or made
     * the cluster open its list with the title: the requests of that moment are of the page the cluster is
     * leaving, or the app's own doing, and the user may have gone to another page meanwhile. The page the app
     * has just left is the one the cluster keeps asking for while it is still on it — in the emulator that
     * took more than three seconds — so only its requests wait; a request for any other page is followed at
     * once. Nor right after the link came up: the cluster then asks for the page it was thrown off by the
     * frames of the adapter starting again.
     */
    private fun askTab(destination: Destination) {
        val time = now()
        val why = when {
            time - linkUpAt < LINK_SETTLE_MS -> "канал только что поднялся"
            time - titleAt < TITLE_SETTLE_MS -> "заголовок списка только что ушёл"
            destination == modeChangedFrom && time - modeChangedAt < MODE_SETTLE_MS -> "приборка ещё на странице $modeChangedFrom, которую приложение покинуло"
            else -> null
        }
        if (why != null) {
            Log.d(TAG, "запрос страницы $destination оставлен: $why")
            return
        }
        Log.d(TAG, "страница $destination открыта по запросу приборки")
        _tab.tryEmit(destination)
    }

    /** The waiting sync is dropped; tells whether one was waiting. */
    private fun cancelSync(): Boolean {
        val waiting = syncJob != null
        syncJob?.cancel()
        syncJob = null
        return waiting
    }

    private fun write(text: String, note: String, fromCluster: Boolean) {
        _log.value = (_log.value + LogLine(now(), fromCluster, text, note)).takeLast(LOG_SIZE)
    }

    companion object {
        /** The line that leads into the folder above. */
        const val UP_NAME = ".."

        /** The id of the list of the root: zero is what the cluster is left with when its stack of levels runs out. */
        private const val ROOT_LEVEL_ID = 1

        /** What an empty folder is called on the cluster. */
        const val EMPTY_LIST = "Пусто"

        /** What the console sends to switch the cluster off: the frames of the adapter stop then, the bus is free for experiments. */
        const val OFF_COMMAND = "M0"

        /** What OK in the menu «Навигация» carries in byte 6: a name of a list, «Дома», «Отм.проводн.». */
        private const val NAV_ACTION_ENTRY = 0x40
        private const val NAV_ACTION_HOME = 0x20
        private const val NAV_ACTION_CANCEL = 0x00

        /** The bank of the station list in bits 5..7 of byte 2 of the frame 0x1F1, as the cluster numbers the bands. */
        private fun radioBank(band: RadioBand): Int = when (band) {
            RadioBand.FM1 -> 1
            RadioBand.FM2 -> 2
            RadioBand.FM3 -> 3
            RadioBand.FM_AST -> 4
            RadioBand.MW -> 6
            RadioBand.LW -> 5
        }

        /** What the phone module answers to a first frame of the cluster: eight frames a block, ten milliseconds between them. */
        private val PHONE_FLOW_CONTROL = byteArrayOf(0x30, 0x08, 0x0A, 0, 0, 0, 0, 0)

        private const val TAG = "ClusterLink"

        /** The first bytes of the messages of the cluster: about its pages and keys, a list of calls, a request to dial. */
        private const val PHONE_KEY_EVENT = 0x58
        private const val PHONE_CALLS = 0x0E

        /** The cluster asks the module to dial with this type of message: `0D 01 <number>` a number of the book, `0D 03` the last one again. */
        private const val PHONE_DIAL = 0x0D
        private const val PHONE_DIAL_NUMBER = 0x01
        private const val PHONE_DIAL_AGAIN = 0x03

        /** The kinds of the message of the cluster about its pages and keys: a page opened or changed, a key, a key held. */
        private const val PHONE_KIND_PAGE = 0x01
        private const val PHONE_KIND_KEY = 0x05
        private const val PHONE_KIND_LONG = 0x08

        /** The pause between the request of the cluster and the first frame of the book. */
        private const val BOOK_ANSWER_DELAY_MS = 150L

        /** The pause between the last frame of the book and its notice: the cluster copies the lines into its list in this time, see [sendPhoneBook]. */
        private const val BOOK_PUBLISH_DELAY_MS = 200L

        /** The pause between two messages of the lines of a list of calls: the receiver of the cluster needs it to take the next first frame. */
        private const val PHONE_MESSAGE_GAP_MS = 80L

        /** How long the adapter may take to report a message of v2 sent or not: the book is the longest, about a second and a half. */
        private const val TX_RESULT_TIMEOUT_MS = 3_000L

        /** How long after a request of a key its notice goes: the cluster raises the request the moment the book is announced. */
        private const val PHONE_NOTICE_DELAY_MS = 150L


        /** What the cluster shows for a station: its name, or its frequency when there is none. */
        private fun stationName(band: RadioBand, station: RadioStation): String = station.name.ifBlank {
            if (band.isFm) String.format(Locale.US, "%.2f", station.frequency) else station.frequencyMw.toString()
        }


        /**
         * How long the app may be walked through the folders without the cluster hearing of it: the list goes
         * to the cluster when this much time passes without a change.
         */
        const val SYNC_IDLE_MS = 7_000L

        /** The pause between a request of the cluster and the answer: «назад» raises one while the page is still opening, see [answer]. */
        private const val BACK_ANSWER_DELAY_MS = 150L

        /** How long after OK on the cluster a change of the player is still taken for the cluster's own doing. */
        private const val CLUSTER_OPEN_SETTLE_MS = 2_000L

        /** How long the new disc of the changer is «loading» in 2DC before it is ready, and how long after the title the kind of the list is 2 again, see `rejoinFunction`. */
        private const val DISC_LOAD_MS = 4_000L
        private const val DISC_READY_GAP_MS = 2_500L
        private const val DISC_LOADING = 1
        private const val DISC_READY = 3

        /** How long after the app left a page the requests of the cluster for that page are left alone. */
        private const val MODE_SETTLE_MS = 10_000L

        /** How long after the link came up the requests of the cluster are left alone. */
        private const val LINK_SETTLE_MS = 6_000L

        /** How long after the title the list request of the cluster is the app's own doing. */
        private const val TITLE_SETTLE_MS = 3_000L

        /** How many entries a page of the list of the module holds before the line «Ещё»: the cluster takes six lines at the most. */
        private const val MODULE_PAGE = ClusterMessages.VISIBLE_MAX - 1

        /** How long after OK the ask for the top of the list of the module is the one that follows the choice; later the page was opened again. */
        private const val MODULE_CHOICE_SETTLE_MS = 3_000L

        /** How long after the app became the USB module the cluster is told the module is here: it follows the new function first. */
        private const val MODULE_WAKE_MS = 1_000L

        /**
         * The texts of the track for the page of the iPod: how long after the track changed the first pair goes —
         * the frames of the number and the count are out by then, and so is the answer to the ask for the list that
         * follows a choice on the keys of the cluster —, how long after that the second pair goes (the cluster
         * forgot the texts of the first one on the stand, 2026-12-29, when they came before its frames), and the
         * pause between the name and the artist.
         */
        private const val IPOD_TEXT_DELAY_MS = 1_500L
        private const val IPOD_TEXT_AGAIN_MS = 4_000L
        private const val IPOD_TEXT_GAP_MS = 400L
        private const val IPOD_TEXT_TIMES = 2

        /** The line that leads to the next page of a long list of the module: no dots — the cluster's font has no ellipsis, and the answer with three of them was rejected on the stand (2026-12-28 20:11). */
        private const val MODULE_MORE = "Ещё"

        /** The menu of the iPod as the page of the cluster expects it: an icon for each of the five lines, in this order (on the stand, 2026-12-28). */
        private val IPOD_CATEGORIES = listOf("Плейлисты", "Исполнители", "Альбомы", "Папки", "Песни")

        private const val IPOD_PLAYLISTS = 0
        private const val IPOD_ARTISTS = 1
        private const val IPOD_ALBUMS = 2
        private const val IPOD_FOLDERS = 3

        private const val TAB_BUFFER = 4

        private const val LOG_SIZE = 300
    }
}
