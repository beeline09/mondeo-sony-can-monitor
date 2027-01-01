package ru.mondeosonycan.adg.source

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.modmenu.cluster.ClusterFlags
import ru.mondeosonycan.modmenu.cluster.ClusterPage
import ru.mondeosonycan.adg.source.HeadUnitKeys
import ru.mondeosonycan.modmenu.cluster.ClusterEvent
import ru.mondeosonycan.modmenu.cluster.ClusterPages
import ru.mondeosonycan.modmenu.cluster.ClusterPictures
import ru.mondeosonycan.modmenu.cluster.ClusterRow
import ru.mondeosonycan.modmenu.cluster.ModMenuSession
import ru.mondeosonycan.modmenu.model.DefaultTree
import ru.mondeosonycan.modmenu.model.LibraryFolder
import ru.mondeosonycan.modmenu.model.ModNode
import ru.mondeosonycan.modmenu.model.PlaybackRef as ModPlaybackRef
import ru.mondeosonycan.modmenu.model.ModTree
import ru.mondeosonycan.modmenu.model.ModTreeJson
import ru.mondeosonycan.modmenu.platform.InstalledApp
import ru.mondeosonycan.modmenu.platform.ModMenuPlatform
import ru.mondeosonycan.modmenu.platform.PlaybackState
import java.io.File

/**
 * The mode «Mod Menu Android» of the app: the tree of states (kept in a file, filled with the default one the first
 * time), the platform the tree acts through (the applications and the emulators of the app) and the session that
 * drives the cluster's pages. The cluster's events arrive through [ClusterLink.modEvents].
 */
class ModMenuHost(
    private val context: Context,
    private val player: EmulatedPlayer,
    private val store: EmulatorStore,
    private val library: () -> MediaFolder,
    val scope: CoroutineScope,
) {
    private val file = File(context.filesDir, "modmenu-tree.json")

    private val _tree = MutableStateFlow(load(library()))
    val tree: StateFlow<ModTree> = _tree.asStateFlow()

    /** The adapter link while there is one: the pages go out as its lines. */
    var sender: suspend (String) -> Unit = { }

    val platform: ModMenuPlatform = Platform(context, player, store, { _tree.value }, library)

    val session = ModMenuSession(scope, send = { sender(it) }, platform = platform, tree = { _tree.value }, onParametersChanged = { changed() })

    /** A key of the head unit («Мультимедиа» of the stand: next, previous, M) while the mod's playback is shown:
     * what it did, for the console; null — the mod has nothing playing. */
    fun mediaKey(code: Int): String? {
        if (session.shown.value !is ModMenuSession.Shown.Playback) return null
        val text = when (code) {
            HeadUnitKeys.KEY_TRACK_NEXT -> "следующий трек"
            HeadUnitKeys.KEY_TRACK_PREV -> "предыдущий трек"
            HeadUnitKeys.KEY_MODE -> "воспроизведение и пауза"
            else -> return null
        }
        scope.launch {
            when (code) {
                HeadUnitKeys.KEY_TRACK_NEXT -> session.step(1)
                HeadUnitKeys.KEY_TRACK_PREV -> session.step(-1)
                HeadUnitKeys.KEY_MODE -> session.togglePause()
            }
        }
        return "$text — дереву пункта «Android»"
    }

    /** The editor changed the tree: it is published and written. */
    fun changed() {
        val tree = _tree.value
        _tree.value = tree
        runCatching { file.writeText(ModTreeJson.encode(tree)) }
    }

    /** The last event of the cluster and when it came: an event repeated at once is the same key twice on the bus. */
    private var lastEvent: ClusterEvent? = null
    private var lastEventAt = 0L

    /** The cluster sent the keys of its page. The stand's cluster now and then puts the same event frame on the bus
     *  twice, three milliseconds apart (01.01.2026: OK on a row opened the file and paused it at once) — the second
     *  one is dropped; a hand does not press the same key twice in [DOUBLED_EVENT_MS]. */
    fun onClusterEvent(bytes: ByteArray) {
        val event = ClusterPages.event(bytes) ?: return
        val now = SystemClock.elapsedRealtime()
        if (event == lastEvent && now - lastEventAt < DOUBLED_EVENT_MS) return
        lastEvent = event
        lastEventAt = now
        Log.d("ModMenu", "← кластер: key=${event.key} row=${event.row} page=${event.page} rows=${event.rows} flags=${event.flags}; приложение: ${session.shown.value}")
        scope.launch {
            session.onClusterEvent(event)
            Log.d("ModMenu", "→ показано: ${session.shown.value}")
        }
    }

    private fun load(library: MediaFolder): ModTree {
        val saved = runCatching { if (file.exists()) file.readText() else null }.getOrNull()
        if (saved != null) runCatching { return ModTreeJson.decode(saved).also { resolveApplications(it, packages()) } }
        return DefaultTree.create({ name -> findFolder(library, name) }, packages())
    }

    /** The nodes that launch an application and have none yet (the tree was made before the applications could be
     * looked up) take the application their name stands for. */
    private fun resolveApplications(tree: ModTree, packages: DefaultTree.Packages) {
        fun visit(folder: ModNode.Folder) {
            folder.children.forEach { node ->
                when {
                    node is ModNode.App && node.packageName == null && node.intentUri == null && node.title.contains("камера", true) && node.title.contains("задн", true) -> node.packageName = packages.backCamera ?: packages.camera
                    node is ModNode.App && node.packageName == null && node.intentUri == null && node.title.contains("камера", true) -> node.packageName = packages.camera
                    node is ModNode.App && node.packageName == null && node.intentUri == null && node.title.equals("HUD", true) -> node.packageName = packages.hud
                    node is ModNode.Folder -> visit(node)
                }
            }
        }
        visit(tree.root)
    }

    private fun packages(): DefaultTree.Packages {
        val manager = context.packageManager
        val camera = runCatching { manager.resolveActivity(Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), 0)?.activityInfo?.packageName }.getOrNull()
        val apps = runCatching { installed() }.getOrDefault(emptyList())
        val hud = apps.firstOrNull { it.label.contains("HUD", true) || it.label.contains("антирадар", true) || it.packageName.contains("hud", true) }?.packageName
        return DefaultTree.Packages(camera = camera, hud = hud)
    }

    private fun installed(): List<InstalledApp> {
        val manager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return manager.queryIntentActivities(intent, 0).map { resolve -> InstalledApp(resolve.loadLabel(manager).toString(), resolve.activityInfo.packageName) }
            .distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }

    /** The platform of the tree for this app: launches, and playbacks through the emulators. */
    private class Platform(
        private val context: Context,
        private val player: EmulatedPlayer,
        private val store: EmulatorStore,
        private val tree: () -> ModTree,
        private val library: () -> MediaFolder,
    ) : ModMenuPlatform {
        private val _state = MutableStateFlow<PlaybackState?>(null)
        override val playbackState: StateFlow<PlaybackState?> = _state.asStateFlow()

        override fun launchApp(packageName: String) {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

        override fun launchIntent(uri: String) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }

        override fun installedApps(): List<InstalledApp> {
            val manager = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            return manager.queryIntentActivities(intent, 0).map { InstalledApp(it.loadLabel(manager).toString(), it.activityInfo.packageName) }
                .distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
        }

        override fun appIcon(packageName: String): Drawable? = runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()

        /** Starts the playback: the page of the cluster is the stock page of a track — the source over the picture,
         * then up to three lines; a number alone in the middle is «Трек N». */
        override suspend fun startPlayback(file: ModNode.File): PlaybackState {
            val ref = file.playback
            val (first, second) = ref.extra.lines() + listOf("", "")
            val state = when (ref.kind) {
                ModPlaybackRef.RADIO -> radio(ref, file.title)
                ModPlaybackRef.YOUTUBE -> {
                    runCatching { launchApp(ref.key.ifBlank { DefaultTree.YOUTUBE_PACKAGE }) }
                    PlaybackState(file.id, file.title, listOfNotNull(first.ifBlank { null }, second.ifBlank { null }))
                }
                ModPlaybackRef.TRACK -> track(ref, file.title)
                else -> PlaybackState(file.id, file.title, listOfNotNull(first.ifBlank { null }, second.ifBlank { null }))
            }
            // every kind names the file it plays: «вверх»/«вниз» and the pause come to it by the id; the picture of
            // its page is one of the stock pictures of the cluster, by the number of the file or the kind of playback
            val named = state.copy(fileId = file.id, picture = ClusterPictures.of(file))
            _state.value = named
            return named
        }

        /** Play and pause of the virtual playback: the flag of the state; the cluster's page follows it. */
        override suspend fun setPaused(fileId: String, paused: Boolean): PlaybackState? {
            val state = _state.value?.takeIf { it.fileId == fileId } ?: return null
            val changed = state.copy(paused = paused)
            _state.value = changed
            return changed
        }

        /** The next or the previous file of the folder the playback came from: it starts as if it were chosen. */
        override suspend fun step(fileId: String, delta: Int): PlaybackState? {
            val (file, folder) = tree().find(fileId) ?: return null
            val files = folder.children.filterIsInstance<ModNode.File>()
            if (files.size < 2) return _state.value
            val next = files[Math.floorMod(files.indexOf(file) + delta, files.size)]
            return startPlayback(next)
        }

        /** A station: the radio emulation takes the band, the frequency and the name; the page shows the band, the name
         * and the frequency. */
        private fun radio(ref: ModPlaybackRef, title: String): PlaybackState {
            val bandName = ref.key.substringBefore(':')
            val band = RadioBand.entries.firstOrNull { it.name == bandName || it.label == bandName }
            band?.let(store::setBand)
            val frequency = ref.extra.replace(',', '.').toDoubleOrNull()
            if (frequency != null) {
                if (band?.isFm != false) store.setFrequency(frequency) else store.setFrequencyMw(frequency.toInt())
            }
            store.setRds(if (title.toDoubleOrNull() == null) title else "")
            return PlaybackState("", band?.label ?: "Радио", listOf(title, "${ref.extra} ${if (band?.isFm != false) "МГц" else "кГц"}"))
        }

        /** A track of the emulated library: the player chooses it where it lies; one that is not there is shown only.
         * The page is the folder, the name of the track, its number and the artist, the bar — its place in the folder. */
        private fun track(ref: ModPlaybackRef, title: String): PlaybackState {
            val found = findTrack(library(), title)
            if (found != null) {
                player.open(found.first)
                player.choose(BrowseLine.Track(TrackRef(found.first, found.second), Library.track(library(), TrackRef(found.first, found.second)) ?: MediaTrack(title)), false)
            }
            val count = found?.let { (path, _) -> Library.tracks(library(), path).size } ?: 0
            val number = (found?.second ?: -1) + 1
            val artist = ref.extra.ifBlank { found?.let { (path, index) -> Library.track(library(), TrackRef(path, index))?.artist }.orEmpty() }.orEmpty()
            var folder = library()
            found?.first?.forEach { index -> folder.folders.getOrNull(index)?.let { folder = it } }
            return PlaybackState("", folder.name, listOf(title, number.toString(), artist), position = number.coerceAtLeast(0), length = count)
        }
    }

    companion object {
        /** How close to the same event before it counts as the same press (onClusterEvent). */
        const val DOUBLED_EVENT_MS = 150L

        /** The folder of the library by its name, anywhere in the tree; null when there is none. */
        fun findFolder(root: MediaFolder, name: String): LibraryFolder? {
            if (root.name == name && root.name.isNotBlank()) return convert(root)
            root.folders.forEach { sub -> findFolder(sub, name)?.let { return it } }
            return null
        }

        private fun convert(folder: MediaFolder): LibraryFolder = LibraryFolder(folder.name, folder.folders.map { convert(it) }, folder.tracks.map { it.title to it.artist })

        private fun findTrack(root: MediaFolder, title: String, path: List<Int> = emptyList()): Pair<List<Int>, Int>? {
            val index = root.tracks.indexOfFirst { it.title == title }
            if (index >= 0) return path to index
            root.folders.forEachIndexed { i, sub -> findTrack(sub, title, path + i)?.let { return it } }
            return null
        }
    }
}
