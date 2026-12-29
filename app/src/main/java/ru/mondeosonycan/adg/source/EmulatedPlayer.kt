package ru.mondeosonycan.adg.source

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mp3State

/** The name of the list with every track of the library, where a folder would be named on the cluster. */
const val FLAT_LIST_NAME = "Все треки"

/** What the emulated player shows: the list the app and the cluster are looking at, and the track chosen in it. */
data class EmulationState(
    val library: MediaFolder = Library.EMPTY,

    /** Whether everything is one flat list; otherwise the folders are walked one by one. */
    val flat: Boolean = false,

    /** The folder of the list: the numbers of its folders from the root. The root is the empty path. */
    val folder: List<Int> = emptyList(),

    /** The track the cluster is told it plays, if any was chosen yet. */
    val current: TrackRef? = null,

    /** The line the cluster highlights, as its number in [lines]; null when none is highlighted. */
    val highlighted: Int? = null,
) {
    /** The name of the folder of the list; the root has none. */
    val folderName: String
        get() = if (flat) FLAT_LIST_NAME else Library.folder(library, folder)?.name.orEmpty()
}

/** A line of the list of the [EmulationState]: what the app shows and what the cluster gets. */
sealed interface BrowseLine {
    /** Back into the folder above; only in a folder below the root. */
    data object Up : BrowseLine

    data class SubFolder(val path: List<Int>, val name: String) : BrowseLine

    data class Track(val ref: TrackRef, val track: MediaTrack) : BrowseLine
}

/**
 * The player of the emulation: a library of folders and tracks without any audio behind them. It is the
 * single truth for the app and for the cluster: whether a folder is opened on the cluster's keys or in
 * the app, the same state changes, and the cluster is told what it shows.
 *
 * While the emulation is on, the track the cluster shows is the chosen one of the library, whatever
 * the head unit or the players of the device play.
 */
class EmulatedPlayer(
    private val store: EmulatorStore,
    private val enabled: StateFlow<Boolean>,
    scope: CoroutineScope,
    flat: Boolean = false,
) {

    private val _state = MutableStateFlow(EmulationState(flat = flat))
    val state: StateFlow<EmulationState> = _state.asStateFlow()

    private val _picks = MutableSharedFlow<Boolean>(extraBufferCapacity = EXTRA_BUFFER)

    /** A track was chosen: `true` on the keys of the cluster, `false` in the app. */
    val picks: SharedFlow<Boolean> = _picks

    init {
        // The emulation switched on: the cluster is shown what the player has
        scope.launch { enabled.collect { if (it) show(_state.value) } }
    }

    /**
     * Every change is shown in the app at once. The cluster hears of it at once as well while the emulation
     * is on, but for a change made by walking the folders in the app: that one waits for [sync], so that the
     * cluster does not flip through lists while the user only looks around.
     */
    private fun change(walked: Boolean = false, transform: (EmulationState) -> EmulationState) {
        _state.update(transform)
        if (enabled.value && !walked) show(_state.value)
    }

    /** The lines of the list of the state, in their order on the cluster: folders first, then tracks. */
    fun lines(emulation: EmulationState = _state.value): List<BrowseLine> {
        if (emulation.flat) return Library.flat(emulation.library).map { BrowseLine.Track(it.ref, it.track) }
        val path = emulation.folder
        val folder = Library.folder(emulation.library, path) ?: return emptyList()
        return (if (path.isEmpty()) emptyList() else listOf(BrowseLine.Up)) +
            folder.folders.mapIndexed { index, sub -> BrowseLine.SubFolder(path + index, sub.name) } +
            folder.tracks.mapIndexed { index, track -> BrowseLine.Track(TrackRef(path, index), track) }
    }

    /** The lines of the folder at the [path] — the list the cluster is to show for a level it is not in itself; the flat list has no folders. */
    fun linesAt(path: List<Int>): List<BrowseLine> {
        val state = _state.value
        return if (state.flat || path == state.folder) lines(state) else lines(state.copy(folder = Library.existing(state.library, path)))
    }

    fun replaceLibrary(library: MediaFolder) = change { reconcile(it, library) }

    fun setFlat(flat: Boolean) = change(walked = true) { it.copy(flat = flat, highlighted = null) }

    /** Shows the folder at the [path], or the nearest one that still exists. */
    fun open(path: List<Int>) = change(walked = true) { it.copy(folder = Library.existing(it.library, path), highlighted = null) }

    /**
     * Does what a tap on the [line] does: up, into the folder, or the track is chosen. [byCluster] tells
     * that the line was chosen on the keys of the cluster and not in the app: what the cluster opens
     * itself it is told of at once, and so is the chosen track, wherever it was chosen.
     */
    fun choose(line: BrowseLine, byCluster: Boolean = false) {
        when (line) {
            BrowseLine.Up -> change(walked = !byCluster) { it.copy(folder = it.folder.dropLast(1), highlighted = null) }
            is BrowseLine.SubFolder -> change(walked = !byCluster) {
                it.copy(folder = Library.existing(it.library, line.path), highlighted = null)
            }
            is BrowseLine.Track -> {
                change { it.copy(current = line.ref, highlighted = null) }
                _picks.tryEmit(byCluster)
            }
        }
    }

    /** The line the cluster highlights, as its number in [lines]; null when it highlights none. */
    fun highlight(line: Int?) = change { it.copy(highlighted = line) }

    /** The cluster gets what was walked to in the app since it heard of the player the last time. */
    fun sync() {
        if (enabled.value) show(_state.value)
    }

    fun addFolder(parent: List<Int>, name: String) = replaceLibrary(Library.addFolder(_state.value.library, parent, name))

    fun addTrack(folder: List<Int>, track: MediaTrack) = replaceLibrary(Library.addTrack(_state.value.library, folder, track))

    fun deleteFolder(parent: List<Int>, index: Int) = replaceLibrary(Library.deleteFolder(_state.value.library, parent, index))

    fun deleteTrack(folder: List<Int>, index: Int) = replaceLibrary(Library.deleteTrack(_state.value.library, folder, index))

    /** The new library with the folder kept where it is and the chosen track found again by what it is. */
    private fun reconcile(old: EmulationState, library: MediaFolder): EmulationState {
        val chosen = old.current?.let { ref -> Library.track(old.library, ref)?.let { ref to it } }
        val found = chosen?.let { (ref, track) -> Library.tracks(library, ref.folder).indexOfFirst { it.value == track } }
        val state = old.copy(
            library = library,
            folder = Library.existing(library, old.folder),
            current = chosen?.first?.copy(index = found ?: -1).takeIf { found != null && found >= 0 },
        )
        return state.copy(highlighted = old.highlighted?.takeIf { it < lines(state).size })
    }

    /** Tells the cluster, through the store, what the emulated player plays. */
    private fun show(emulation: EmulationState) {
        val chosen = emulation.current?.let { Library.track(emulation.library, it) }
        val flat = if (emulation.flat) Library.flat(emulation.library) else null
        // The count is that of the folder the chosen track lies in — the list of the iPod leads to tracks of folders
        // the page of the app is not in —, and of the folder shown while nothing is chosen yet
        val count = flat?.size ?: Library.tracks(emulation.library, emulation.current?.folder ?: emulation.folder).size
        val number = when {
            flat != null -> flat.indexOfFirst { it.ref == emulation.current } + 1
            else -> emulation.current?.index?.plus(1) ?: 1
        }.coerceAtLeast(1)
        store.updateMp3 { old ->
            Mp3State(
                folderName = emulation.folderName,
                fileName = chosen?.title.orEmpty(),
                trackName = chosen?.title.orEmpty(),
                artistName = chosen?.artist.orEmpty(),
                albumName = chosen?.album.orEmpty(),
                trackNumber = number,
                tracksCount = count,
                isPaused = old.isPaused,
            )
        }
    }

    private companion object {
        const val EXTRA_BUFFER = 8
    }
}
