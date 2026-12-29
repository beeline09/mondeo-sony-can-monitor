package ru.mondeosonycan.adg.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.ClusterMessages
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.HeadUnitProfile
import ru.mondeosonycan.adg.protocol.Mp3State
import ru.mondeosonycan.adg.settings.Mp3Mode
import ru.mondeosonycan.adg.source.BrowseLine
import ru.mondeosonycan.adg.source.ClusterLink
import ru.mondeosonycan.adg.source.Library
import ru.mondeosonycan.adg.source.EmulatedPlayer
import ru.mondeosonycan.adg.source.EmulationState
import ru.mondeosonycan.adg.source.MediaTrack
import ru.mondeosonycan.adg.source.MonitorList
import ru.mondeosonycan.adg.source.PlayerState
import ru.mondeosonycan.adg.protocol.UsbState
import ru.mondeosonycan.adg.protocol.MusicSource

/** Largest number of tracks and track number the cluster can show. */
private const val MAX_TRACK = 65533

/** The fields of the original app were limited to 14 characters. */
private const val MAX_TEXT_LENGTH = 14

/** The width an item of a row needs to be usable; narrower ones stack. */
private val ITEM_MIN_WIDTH = 240.dp

/** The width of the bar that marks the line the cluster highlights. */
private val BAR_WIDTH = 6.dp

/** Tags of the parts of the page, for the tests. */
internal object Mp3ScreenTags {
    const val MODE_MONITORING = "mp3Monitoring"
    const val MODE_EMULATION = "mp3Emulation"
    const val DEVICE_PREFIX = "mp3Device:"
    const val DISC_PREFIX = "mp3Disc:"
    const val DISC_INSERTED_PREFIX = "mp3DiscInserted:"
    const val TAB_FOLDERS = "mp3Folders"
    const val TAB_FLAT = "mp3Flat"
    const val ADD = "mp3Add"
    const val ADD_FOLDER = "mp3AddFolder"
    const val ADD_TRACK = "mp3AddTrack"
    const val ROW_PREFIX = "mp3Row:"
    const val LIST = "mp3List"
}

/**
 * The devices the emulated library is played from, as the chips of the page: the single disc, the changer
 * with its discs, the USB and the iPod of the module, and the input Line In. A chip switches the source on the
 * cluster only — its screen and the way it asks for the list; the library under them is the same for all.
 */
private enum class Device(@StringRes val label: Int, val source: MusicSource) {
    CD(R.string.mp3_device_cd, MusicSource.CD),
    CHANGER(R.string.mp3_device_changer, MusicSource.CHANGER),
    USB(R.string.mp3_device_usb, MusicSource.USB),
    IPOD(R.string.mp3_device_ipod, MusicSource.IPOD),
    LINE_IN(R.string.mp3_device_line_in, MusicSource.LINE_IN),
}

/** The discs of the magazine of the changer. */
private val DISCS = 1..6

@Composable
private fun discInsertedDescription(disc: Int): String = stringResource(R.string.mp3_disc_inserted_name, disc)

/**
 * The page MP3: what is played on the device and on the head unit is watched, or the emulated library
 * is walked. The library is shown in the folders or as one flat list, from the disc, from the changer
 * or from the USB — the device chosen on top of the list.
 */
@Composable
fun Mp3Screen(
    mp3: Mp3State,
    usb: UsbState,
    source: MusicSource,
    store: EmulatorStore,
    player: EmulatedPlayer,
    link: ClusterLink,
    mode: Mp3Mode,
    onMode: (Mp3Mode) -> Unit,
    onHeadUnit: (HeadUnitProfile) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Mp3Mode.entries.forEachIndexed { index, it ->
                SegmentedButton(
                    selected = mode == it,
                    onClick = { onMode(it) },
                    shape = SegmentedButtonDefaults.itemShape(index, Mp3Mode.entries.size),
                    modifier = Modifier.testTag(if (it == Mp3Mode.MONITORING) Mp3ScreenTags.MODE_MONITORING else Mp3ScreenTags.MODE_EMULATION),
                ) {
                    Text(stringResource(it.label))
                }
            }
        }
        when (mode) {
            Mp3Mode.MONITORING -> MonitoringMp3(mp3, store, link, Modifier.weight(1f))
            Mp3Mode.EMULATION -> EmulationBrowser(player, store, link, usb, source, onHeadUnit, Modifier.weight(1f))
        }
    }
}

private val Mp3Mode.label: Int
    get() = when (this) {
        Mp3Mode.MONITORING -> R.string.mp3_mode_monitoring
        Mp3Mode.EMULATION -> R.string.mp3_mode_emulation
    }

/** The height the queue of the player grows to on the page; a longer one scrolls inside it. */
private val QUEUE_HEIGHT = 400.dp

/**
 * What the cluster shows in the CD/MP3 mode while the players are watched: the fields of the original app,
 * and under them the queue of the player — the list the cluster gets, with the line it highlights marked.
 */
@Composable
private fun MonitoringMp3(mp3: Mp3State, store: EmulatorStore, link: ClusterLink, modifier: Modifier = Modifier) {
    val monitor = link.monitor
    val player = monitorPlayer(monitor)
    val highlighted by link.monitorHighlighted.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // The name of the player's application, the way it is written under its icon
    val application = remember(player?.name) { player?.name?.let { applicationLabel(context, it) } }
    val queue = player?.queue.orEmpty()
    // The line the cluster highlights is seen here too: the list follows it when it is off the screen
    val listState = rememberLazyListState()
    LaunchedEffect(highlighted, queue.size) {
        val line = highlighted ?: return@LaunchedEffect
        if (line in queue.indices) listState.animateScrollToItem(line)
    }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ItemRows(maxPerRow = 2, minItemWidth = ITEM_MIN_WIDTH, items = listOf(
            item("folder") { LabeledField(mp3.folderName, R.string.mp3_folder, MAX_TEXT_LENGTH, Modifier.weight(1f)) { text ->
                store.updateMp3 { it.copy(folderName = text) }
            } },
            item("file") { LabeledField(mp3.fileName, R.string.mp3_file, MAX_TEXT_LENGTH, Modifier.weight(1f)) { text ->
                store.updateMp3 { it.copy(fileName = text) }
            } },
        ))
        ItemRows(maxPerRow = 2, minItemWidth = ITEM_MIN_WIDTH, items = listOf(
            item("artist") { LabeledField(mp3.artistName, R.string.mp3_artist, MAX_TEXT_LENGTH, Modifier.weight(1f)) { text ->
                store.updateMp3 { it.copy(artistName = text) }
            } },
            item("track") { LabeledField(mp3.trackName, R.string.mp3_track, MAX_TEXT_LENGTH, Modifier.weight(1f)) { text ->
                store.updateMp3 { it.copy(trackName = text) }
            } },
        ))
        ItemRows(maxPerRow = 2, minItemWidth = ITEM_MIN_WIDTH, items = listOf(
            item("album") { LabeledField(mp3.albumName, R.string.mp3_album, MAX_TEXT_LENGTH, Modifier.weight(1f)) { text ->
                store.updateMp3 { it.copy(albumName = text) }
            } },
            item("clear") {
                ActionButton(
                    label = R.string.mp3_clear,
                    icon = R.drawable.ic_delete_sweep_black_24dp,
                    modifier = Modifier.weight(1f),
                ) {
                    store.updateMp3 {
                        it.copy(folderName = "", fileName = "", albumName = "", trackName = "", artistName = "")
                    }
                }
            },
        ))
        ItemRows(maxPerRow = 3, minItemWidth = ITEM_MIN_WIDTH, items = listOf(
            item("tracksCount") {
                NumberStepper(mp3.tracksCount, R.string.mp3_tracks_count, Modifier.weight(1f)) { count ->
                    store.updateMp3 { it.copy(tracksCount = count.coerceIn(1, MAX_TRACK)) }
                }
            },
            item("trackNumber") {
                NumberStepper(mp3.trackNumber, R.string.mp3_track_number, Modifier.weight(1f)) { number ->
                    store.updateMp3 { it.copy(trackNumber = number.coerceIn(1, maxOf(1, minOf(it.tracksCount, MAX_TRACK)))) }
                }
            },
            item("play") {
                ActionButton(
                    label = if (mp3.isPaused) R.string.mp3_play else R.string.mp3_pause,
                    icon = if (mp3.isPaused) R.drawable.ic_baseline_play_arrow_24 else R.drawable.ic_baseline_pause_24,
                    modifier = Modifier.weight(1f),
                ) {
                    store.updateMp3 { it.copy(isPaused = !it.isPaused) }
                }
            },
        ))
        Text(
            if (application == null) stringResource(R.string.mp3_queue) else stringResource(R.string.mp3_queue_of, application),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = 12.dp),
        )
        when {
            // Nothing is read until the user lets the app read the notifications, and while nothing plays
            player == null -> Text(stringResource(R.string.mp3_no_player), style = MaterialTheme.typography.bodySmall)
            queue.isEmpty() -> Text(stringResource(R.string.mp3_queue_empty), style = MaterialTheme.typography.bodySmall)
            // A tap on a line does what OK on it does on the cluster
            else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = QUEUE_HEIGHT), state = listState) {
                itemsIndexed(queue, key = { index, _ -> index }) { index, title ->
                    QueueRow(title, current = index == player.position, highlighted = highlighted == index) {
                        monitor?.choose(index)
                    }
                }
            }
        }
    }
}

/** The player of the [monitor], or null while there is none to watch. */
@Composable
private fun monitorPlayer(monitor: MonitorList?): PlayerState? {
    val none = remember { MutableStateFlow<PlayerState?>(null) }
    return (monitor?.player ?: none).collectAsStateWithLifecycle().value
}

/**
 * The name the application [packageName] is known by. The players that let themselves be browsed are
 * seen whatever package they are (the queries of the manifest); an application Android keeps from being
 * seen is named by its package.
 */
@Suppress("DEPRECATION")
private fun applicationLabel(context: Context, packageName: String): String =
    runCatching { context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(packageName, 0)).toString() }
        .getOrDefault(packageName)

/** What the "plus" adds to the folder: a folder or a file. */
private enum class Adding { FOLDER, TRACK }

/** A stable key for a line of the list, whatever happens to the lines around it. */
private fun keyOf(line: BrowseLine): String = when (line) {
    BrowseLine.Up -> "up"
    is BrowseLine.SubFolder -> "f:" + line.path.joinToString(".")
    is BrowseLine.Track -> "t:" + line.ref.folder.joinToString(".") + ":" + line.ref.index
}

/**
 * The emulated library: as folders that are walked one by one, or as one flat list. It is the same
 * list the cluster shows: what is opened or chosen here is opened or chosen there, and the other
 * way round. The device above the tabs tells what the cluster is shown: the disc, the changer with the disc
 * chosen among the discs — every one of them the folder of the root with its number —, the USB or the iPod of
 * the module, or the input Line In. A chip switches the source on the cluster and nothing else.
 */
@Composable
private fun EmulationBrowser(
    player: EmulatedPlayer,
    store: EmulatorStore,
    link: ClusterLink,
    usb: UsbState,
    source: MusicSource,
    onHeadUnit: (HeadUnitProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by player.state.collectAsStateWithLifecycle()
    val headUnit = store.state.collectAsStateWithLifecycle().value.headUnit
    val lines = player.lines(state)
    // A line dragged aside is deleted only once the user says so
    var toDelete by remember { mutableStateOf<BrowseLine?>(null) }
    var menu by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf<Adding?>(null) }

    // The device is a switch of the profile, as on the page of the head unit: what is changed here is kept there
    fun profile(transform: (HeadUnitProfile) -> HeadUnitProfile) {
        val next = transform(store.state.value.headUnit)
        store.updateHeadUnit { next }
        onHeadUnit(next)
    }
    fun playDisc(disc: Int) {
        profile { if (it.changer) it.copy(changerDisc = disc) else it.customized().copy(changer = true, changerDisc = disc) }
        player.open(listOf(disc - 1))
    }

    // «Диск вставлен»: the disc stands in the magazine or not. The cluster makes its row white or grey with it; the disc
    // that leaves the magazine can't play — the one that plays is the first that still stands in it
    fun insertDisc(disc: Int, inserted: Boolean) {
        val base = headUnit.let { if (it.changer) it else it.customized().copy(changer = true) }
        val discs = if (inserted) base.changerDiscs + disc else base.changerDiscs - disc
        val playing = base.changerDisc.takeIf { it in discs } ?: discs.minOrNull() ?: base.changerDisc
        profile { base.copy(changerDiscs = discs, changerDisc = playing) }
        player.open(listOf(playing - 1))
    }

    Column(modifier.fillMaxSize()) {
        DeviceRow(source, headUnit.changerDisc, headUnit.changerDiscs, onDisc = ::playDisc, onInsert = ::insertDisc, onDevice = { device ->
            when (device) {
                // The disc and the changer are the profile of the head unit, as on its page: what is changed here is kept there
                Device.CD -> {
                    if (headUnit.changer) profile { it.customized().copy(changer = false) }
                    player.open(emptyList())
                    store.setMusic(MusicSource.CD)
                }
                Device.CHANGER -> {
                    playDisc(headUnit.changerDisc)
                    store.setMusic(MusicSource.CHANGER)
                }
                // The module and the input are modes of their own; the page stays where it is
                Device.USB, Device.IPOD, Device.LINE_IN -> store.setMusic(device.source)
            }
        })
        if (source == MusicSource.USB || source == MusicSource.IPOD) {
            // The line of the module's screen: the title as the cluster shows it on «AUX - USB» / «AUX - iPod»
            LabeledField(
                value = usb.text,
                label = R.string.usb_text,
                maxLength = 8,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                onChange = { text -> store.updateUsb { it.copy(text = text) } },
            )
        }
        PrimaryTabRow(selectedTabIndex = if (state.flat) 1 else 0) {
            Tab(
                selected = !state.flat,
                onClick = { player.setFlat(false) },
                modifier = Modifier.testTag(Mp3ScreenTags.TAB_FOLDERS),
                text = { Text(stringResource(R.string.mp3_folders)) },
                icon = { Icon(painterResource(R.drawable.ic_baseline_folder_24), contentDescription = null) },
            )
            Tab(
                selected = state.flat,
                onClick = { player.setFlat(true) },
                modifier = Modifier.testTag(Mp3ScreenTags.TAB_FLAT),
                text = { Text(stringResource(R.string.mp3_flat_list)) },
                icon = { Icon(painterResource(R.drawable.ic_baseline_list_24), contentDescription = null) },
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Breadcrumb(state, player, Modifier.weight(1f))
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.testTag(Mp3ScreenTags.ADD)) {
                    Icon(painterResource(R.drawable.ic_baseline_add_24), contentDescription = stringResource(R.string.mp3_add))
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.mp3_add_folder)) },
                        onClick = {
                            menu = false
                            adding = Adding.FOLDER
                        },
                        modifier = Modifier.testTag(Mp3ScreenTags.ADD_FOLDER),
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.mp3_add_track)) },
                        onClick = {
                            menu = false
                            adding = Adding.TRACK
                        },
                        modifier = Modifier.testTag(Mp3ScreenTags.ADD_TRACK),
                    )
                }
            }
        }
        Text(
            text = when {
                // On the screen of the changer the cluster shows the disc and no list: what is chosen here is chosen in the app only
                source == MusicSource.CHANGER -> stringResource(R.string.mp3_device_hint_changer, headUnit.changerDisc)
                // The input has no list on the cluster either
                source == MusicSource.LINE_IN -> stringResource(R.string.mp3_device_hint_line_in)
                source == MusicSource.USB || source == MusicSource.IPOD -> stringResource(R.string.mp3_device_hint_module)
                lines.size > ClusterMessages.LIST_MAX -> stringResource(R.string.mp3_flat_limit, ClusterMessages.LIST_MAX - 1)
                state.flat -> stringResource(R.string.mp3_flat_hint)
                else -> stringResource(R.string.mp3_same_on_cluster)
            },
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        // Another folder starts from its first line
        val listState = rememberLazyListState()
        LaunchedEffect(state.folder, state.flat) { listState.scrollToItem(0) }
        // The line the cluster highlights is seen here too: the list follows it when it is off the screen
        LaunchedEffect(state.highlighted, lines.size) {
            val line = state.highlighted ?: return@LaunchedEffect
            if (line in lines.indices) listState.animateScrollToItem(line)
        }
        LazyColumn(Modifier.fillMaxSize().testTag(Mp3ScreenTags.LIST), state = listState) {
            itemsIndexed(lines, key = { _, line -> keyOf(line) }) { index, line ->
                LineRow(
                    line = line,
                    title = if (line is BrowseLine.Up) stringResource(R.string.mp3_up) else titleOf(line, state.flat),
                    support = supportOf(line, state),
                    highlighted = state.highlighted == index,
                    current = line is BrowseLine.Track && line.ref == state.current,
                    onClick = { player.choose(line) },
                    onDelete = { toDelete = line },
                )
            }
        }
    }

    toDelete?.let { line ->
        val library = state.library
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.mp3_delete_title, titleOf(line, state.flat))) },
            text = {
                Text(
                    when (line) {
                        BrowseLine.Up -> ""
                        is BrowseLine.SubFolder -> stringResource(
                            R.string.mp3_delete_folder_text,
                            pluralStringResource(R.plurals.mp3_tracks, Library.folder(library, line.path)?.trackCount ?: 0, Library.folder(library, line.path)?.trackCount ?: 0),
                        )
                        is BrowseLine.Track -> listOfNotNull(line.track.artist.takeIf { it.isNotBlank() }, line.track.album.takeIf { it.isNotBlank() })
                            .joinToString(" · ").ifBlank { stringResource(R.string.mp3_delete_track_text) }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (line) {
                            BrowseLine.Up -> Unit
                            is BrowseLine.SubFolder -> line.path.lastOrNull()?.let { player.deleteFolder(line.path.dropLast(1), it) }
                            is BrowseLine.Track -> player.deleteTrack(line.ref.folder, line.ref.index)
                        }
                        toDelete = null
                    },
                ) { Text(stringResource(R.string.mp3_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.mp3_cancel)) }
            },
        )
    }

    // In the flat list there is no folder open: what is added goes into the root
    val target = if (state.flat) emptyList() else state.folder
    when (adding) {
        Adding.FOLDER -> AddFolderDialog(
            onAdd = { player.addFolder(target, it) },
            onDismiss = { adding = null },
        )
        Adding.TRACK -> AddTrackDialog(
            onAdd = { player.addTrack(target, it) },
            onDismiss = { adding = null },
        )
        null -> Unit
    }
}

private fun titleOf(line: BrowseLine, flat: Boolean): String = when (line) {
    BrowseLine.Up -> ClusterLink.UP_NAME
    is BrowseLine.SubFolder -> line.name
    is BrowseLine.Track -> if (flat) line.track.label else line.track.title
}

/**
 * The devices of the page as chips in a row that scrolls sideways; under the changer — the discs of its
 * magazine, the one that plays marked. A chip only switches the source on the cluster: the list under them is
 * the same library for every device.
 */
@Composable
private fun DeviceRow(source: MusicSource, changerDisc: Int, changerDiscs: Set<Int>, onDevice: (Device) -> Unit, onDisc: (Int) -> Unit, onInsert: (Int, Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Device.entries.forEach { device ->
                FilterChip(
                    selected = source == device.source,
                    onClick = { onDevice(device) },
                    label = { Text(stringResource(device.label)) },
                    modifier = Modifier.testTag(Mp3ScreenTags.DEVICE_PREFIX + device.name),
                )
            }
        }
        if (source == MusicSource.CHANGER) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DISCS.forEach { disc ->
                    val inserted = disc in changerDiscs
                    val insertedName = discInsertedDescription(disc)
                    // Under the disc: whether it stands in the magazine. A disc that is out can't be chosen
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilterChip(
                            selected = changerDisc == disc,
                            onClick = { onDisc(disc) },
                            enabled = inserted,
                            label = { Text(stringResource(R.string.mp3_disc, disc)) },
                            modifier = Modifier.testTag(Mp3ScreenTags.DISC_PREFIX + disc),
                        )
                        Switch(
                            checked = inserted,
                            onCheckedChange = { onInsert(disc, it) },
                            modifier = Modifier
                                .testTag(Mp3ScreenTags.DISC_INSERTED_PREFIX + disc)
                                .semantics { contentDescription = insertedName },
                        )
                        Text(
                            text = stringResource(R.string.mp3_disc_inserted),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** The second line of a row: how much is inside a folder, who plays a track and from which album. */
@Composable
private fun supportOf(line: BrowseLine, state: EmulationState): String? = when (line) {
    BrowseLine.Up -> null
    is BrowseLine.SubFolder -> {
        val count = Library.folder(state.library, line.path)?.trackCount ?: 0
        pluralStringResource(R.plurals.mp3_tracks, count, count)
    }
    is BrowseLine.Track -> listOfNotNull(
        // In the flat list the title already begins with the artist
        line.track.artist.takeIf { it.isNotBlank() && !state.flat },
        line.track.album.takeIf { it.isNotBlank() && !state.flat },
    ).joinToString(" · ").ifBlank { null }
}

/** The folders from the root to the one shown; a folder is opened by tapping its name. */
@Composable
private fun Breadcrumb(state: EmulationState, player: EmulatedPlayer, modifier: Modifier = Modifier) {
    if (state.flat) {
        Text(
            stringResource(R.string.mp3_flat_list),
            style = MaterialTheme.typography.titleSmall,
            modifier = modifier.padding(horizontal = 8.dp),
        )
        return
    }
    Row(modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { player.open(emptyList()) }, enabled = state.folder.isNotEmpty()) {
            Text(stringResource(R.string.mp3_root), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        var path = emptyList<Int>()
        for (number in state.folder) {
            path = path + number
            val folder = Library.folder(state.library, path) ?: break
            Text("›", style = MaterialTheme.typography.titleSmall)
            val target = path
            TextButton(onClick = { player.open(target) }) {
                Text(folder.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** One line of the list: tapped it is opened or chosen, dragged to the left it is to be deleted. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LineRow(line: BrowseLine, title: String, support: String?, highlighted: Boolean, current: Boolean, onClick: () -> Unit, onDelete: () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState()
    // Dragged all the way aside, the line springs back: it is deleted by the dialog that asks whether to
    // The value the box has settled at: it changes only when the finger is gone and the box has come
    // to rest. The current value changes while the box is still being dragged, and a dialog that opens
    // under the finger is closed by the finger being lifted
    // The value the box has settled at changes only once the finger is gone and the box has come to rest
    LaunchedEffect(dismissState) {
        snapshotFlow { dismissState.settledValue }.filter { it == SwipeToDismissBoxValue.EndToStart }.collect {
            dismissState.reset()
            onDelete()
        }
    }
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        // The way up into the folder above is not a thing to delete
        enableDismissFromEndToStart = line !is BrowseLine.Up,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
            ) {
                Icon(
                    painterResource(R.drawable.ic_baseline_delete_24),
                    contentDescription = stringResource(R.string.mp3_delete),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp),
                )
            }
        },
    ) {
        // The mark of the line the cluster highlights: a bar along the edge, as a cursor on the cluster.
        // It is drawn behind the row, not laid out in it: a box in the row would take the width of the whole line
        val bar = MaterialTheme.colorScheme.primary
        Row(
            Modifier
                .fillMaxWidth()
                .lineSurface(highlighted, bar)
                .clickable(onClick = onClick)
                .testTag(Mp3ScreenTags.ROW_PREFIX + title)
                .padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(
                    when (line) {
                        BrowseLine.Up -> R.drawable.ic_baseline_arrow_back_24
                        is BrowseLine.SubFolder -> R.drawable.ic_baseline_folder_24
                        is BrowseLine.Track -> R.drawable.ic_baseline_music_note_24
                    }
                ),
                contentDescription = when (line) {
                    BrowseLine.Up -> stringResource(R.string.mp3_up)
                    else -> null
                },
                tint = if (line is BrowseLine.SubFolder) MaterialTheme.colorScheme.primary else LocalContentColor.current,
            )
            Column(Modifier.weight(1f).padding(start = 16.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                support?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
            if (current) {
                Icon(
                    painterResource(R.drawable.ic_baseline_play_arrow_24),
                    contentDescription = stringResource(R.string.mp3_now_playing),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/**
 * The look of a line of a list: the surface — or the surface and the [bar] along the edge for the line
 * the cluster highlights, as a cursor on the cluster.
 */
@Composable
private fun Modifier.lineSurface(highlighted: Boolean, bar: Color): Modifier =
    background(if (highlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
        .drawBehind { if (highlighted) drawRect(bar, size = Size(BAR_WIDTH.toPx(), size.height)) }

/** One line of the queue of the monitored player: the list the cluster gets while the emulation is off. */
@Composable
private fun QueueRow(title: String, current: Boolean, highlighted: Boolean, onClick: () -> Unit) {
    val bar = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .lineSurface(highlighted, bar)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_baseline_music_note_24), contentDescription = null)
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 16.dp),
        )
        if (current) {
            Icon(
                painterResource(R.drawable.ic_baseline_play_arrow_24),
                contentDescription = stringResource(R.string.mp3_now_playing),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun AddFolderDialog(onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.mp3_new_folder)) },
        text = {
            LabeledField(name, R.string.mp3_folder, MAX_TEXT_LENGTH, Modifier.fillMaxWidth()) { name = it }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(name); onDismiss() }, enabled = name.isNotBlank()) { Text(stringResource(R.string.mp3_add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.mp3_cancel)) } },
    )
}

@Composable
private fun AddTrackDialog(onAdd: (MediaTrack) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.mp3_new_track)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LabeledField(title, R.string.mp3_file_title, MAX_TEXT_LENGTH, Modifier.fillMaxWidth()) { title = it }
                LabeledField(artist, R.string.mp3_artist, MAX_TEXT_LENGTH, Modifier.fillMaxWidth()) { artist = it }
                LabeledField(album, R.string.mp3_album, MAX_TEXT_LENGTH, Modifier.fillMaxWidth()) { album = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(MediaTrack(title, artist, album)); onDismiss() }, enabled = title.isNotBlank()) { Text(stringResource(R.string.mp3_add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.mp3_cancel)) } },
    )
}
