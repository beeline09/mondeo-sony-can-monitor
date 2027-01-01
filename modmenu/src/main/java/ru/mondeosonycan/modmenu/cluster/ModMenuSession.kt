package ru.mondeosonycan.modmenu.cluster

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mondeosonycan.modmenu.model.ModIcon
import ru.mondeosonycan.modmenu.model.ModNode
import ru.mondeosonycan.modmenu.model.ModTree
import ru.mondeosonycan.modmenu.platform.ModMenuPlatform
import ru.mondeosonycan.modmenu.platform.PlaybackState

/**
 * The navigation of the item «Android»: one state machine for the phone and the cluster together. It holds the path
 * of the page shown, turns every page into the description the cluster draws (ClusterPages), takes the key events
 * the cluster sends (0x610) and answers with the page to show next; the playback state of one file of the tree is
 * the focus, and the pages mark the way to it with the stock orange bar. The tree comes from the screens (changed
 * through the editor, persisted by the owner); the session never changes it, only [shown] and [playbackFocus].
 */
class ModMenuSession(
    private val scope: CoroutineScope,
    private val send: suspend (String) -> Unit,
    private val platform: ModMenuPlatform,
    private val tree: () -> ModTree,
    /** The parameters of the item changed from the cluster (OK on a row of «Параметры»): the owner keeps them. */
    private val onParametersChanged: () -> Unit = {},
) {
    /** What the cluster shows. */
    sealed class Shown {
        data object Menu : Shown()

        /** A folder of the tree, from the row [first] on. */
        data class ListPage(val path: List<String>, val first: Int) : Shown()

        /** The playback page of a file. */
        data class Playback(val fileId: String, val from: Shown.ListPage) : Shown()

        data object Parameters : Shown()
    }

    val shown = MutableStateFlow<Shown>(Shown.Menu)
    val playbackFocus = MutableStateFlow<String?>(null)

    /** The playback page follows the playback while it is shown. */
    private var lastPlaybackPage: ClusterPage? = null

    /** The playback state shown last — what «пауза» toggles from. */
    private var lastState: PlaybackState? = null
    private var generation = 0

    init {
        scope.launch {
            platform.playbackState.collect { state ->
                val current = shown.value as? Shown.Playback ?: return@collect
                if (state != null && state.fileId == current.fileId) {
                    lastState = state
                    val page = playbackPage(current, state)
                    if (page != lastPlaybackPage) show(page)
                }
            }
        }
    }

    /** The root list goes to the cluster: the sources of the tree and, last, «Параметры». */
    suspend fun showRoot() = showList(emptyList(), 0)

    /** A folder of the tree is opened — here from the app, from the cluster with «вправо» or OK. */
    suspend fun openFolder(path: List<String>, first: Int = 0) {
        val folder = tree().folder(path) ?: return
        if (folder.children.isEmpty()) return
        showList(path, first)
    }

    /** A file is chosen: its playback starts, it becomes the focus of the tree, its page is shown. */
    suspend fun openFile(file: ModNode.File, from: Shown.ListPage) {
        val mine = ++generation
        playbackFocus.value = file.id
        shown.value = Shown.Playback(file.id, from)
        val state = platform.startPlayback(file)
        if (mine == generation) {
            lastState = state
            show(playbackPage(Shown.Playback(file.id, from), state))
        }
    }

    /** The next (1) or the previous (−1) track of the folder the playback came from: it starts, its page is shown. */
    suspend fun step(delta: Int) {
        val current = shown.value as? Shown.Playback ?: return
        val state = platform.step(current.fileId, delta) ?: return
        lastState = state
        playbackFocus.value = state.fileId
        shown.value = Shown.Playback(state.fileId, current.from)
        show(playbackPage(Shown.Playback(state.fileId, current.from), state))
    }

    /** Play and pause of the playback shown; the page tells the cluster about the pause. */
    suspend fun togglePause() {
        val current = shown.value as? Shown.Playback ?: return
        val state = platform.setPaused(current.fileId, !(lastState?.paused ?: false)) ?: return
        lastState = state
        shown.value = Shown.Playback(state.fileId, current.from)
        show(playbackPage(Shown.Playback(state.fileId, current.from), state))
    }

    /** An application node is chosen: the application starts, the cluster stays where it is. */
    fun openApp(node: ModNode.App) {
        node.packageName?.let(platform::launchApp) ?: node.intentUri?.let(platform::launchIntent)
    }

    suspend fun showParameters() {
        shown.value = Shown.Parameters
        show(parametersPage(cursorTop = true))
    }

    /** A key event of the cluster: what to show next. */
    suspend fun onClusterEvent(event: ClusterEvent) {
        if (event.key == ClusterEvent.ENTER) {
            // the item was opened on the cluster: the root list, with the way to the playback state marked
            showRoot()
            return
        }
        when (val current = shown.value) {
            Shown.Menu -> Unit
            is Shown.Parameters -> when (event.key) {
                ClusterEvent.LEFT -> showRoot()                       // «влево» leaves the parameters for the root list
                ClusterEvent.OK -> {
                    val parameters = tree().parameters
                    val changed = when (event.row) {
                        0 -> parameters.copy(menuIcons = !parameters.menuIcons)
                        else -> parameters
                    }
                    if (changed != parameters) {
                        tree().parameters = changed
                        onParametersChanged()
                        show(parametersPage(cursorTop = false))
                    }
                }
            }
            is Shown.Playback -> when (event.key) {
                ClusterEvent.LEFT -> openFolder(current.from.path, current.from.first)
                ClusterEvent.UP -> step(-1)
                ClusterEvent.DOWN -> step(1)
                ClusterEvent.OK -> togglePause()
            }
            is Shown.ListPage -> {
                val folder = tree().folder(current.path) ?: return
                val children = folder.children.drop(current.first)
                val more = children.size > ClusterPage.ROWS_PER_PAGE
                val shownChildren = if (more) children.take(ClusterPage.ROWS_PER_PAGE - 1) else children
                when (event.key) {
                    ClusterEvent.LEFT -> when {
                        current.path.isEmpty() -> Unit                     // the cluster went to the main menu itself
                        else -> openFolder(current.path.dropLast(1))
                    }
                    ClusterEvent.RIGHT, ClusterEvent.OK -> {
                        if (event.row >= shownChildren.size) {
                            if (more) openFolder(current.path, current.first + ClusterPage.ROWS_PER_PAGE - 1)
                            else if (current.path.isEmpty() && event.row == shownChildren.size && event.key == ClusterEvent.OK) showParameters()
                            return
                        }
                        when (val node = shownChildren[event.row]) {
                            is ModNode.Folder -> when {
                                node.children.isEmpty() -> Unit
                                event.key == ClusterEvent.OK -> okOnFolder(node, current)
                                else -> openFolder(current.path + node.id)
                            }
                            is ModNode.App -> if (event.key == ClusterEvent.OK) openApp(node)
                            is ModNode.File -> if (event.key == ClusterEvent.OK) openFile(node, current)
                        }
                    }
                }
            }
        }
    }

    /** OK on a folder: the playback state inside it when one is active, otherwise the first file inside it; a folder
     * without files just opens. */
    private suspend fun okOnFolder(folder: ModNode.Folder, from: Shown.ListPage) {
        val path = from.path + folder.id
        val focus = playbackFocus.value
        val files = tree().files(folder)
        val playing = focus?.let { id -> files.firstOrNull { it.id == id } }
        val file = playing ?: files.firstOrNull()
        if (file != null) openFile(file, Shown.ListPage(path, 0)) else openFolder(path)
    }

    /** The folder page goes to the cluster — here from the editor, when the tree changed under it. */
    suspend fun showList(path: List<String>, first: Int) {
        val current = tree()
        val folder = current.folder(path) ?: return
        val focus = playbackFocus.value
        val root = path.isEmpty()
        val parametersRow = root && first == 0
        val children = folder.children.drop(first)
        val more = children.size > ClusterPage.ROWS_PER_PAGE - (if (parametersRow) 1 else 0)
        val count = ClusterPage.ROWS_PER_PAGE - (if (parametersRow) 1 else 0) - (if (more) 1 else 0)
        val rows = ArrayList<ClusterRow>()
        children.take(count).forEach { node ->
            val icon = if (current.parameters.menuIcons) node.icon else ModIcon.None
            rows += ClusterRow(
                icon = ClusterPages.iconNumber(icon, menuIcons = true),
                flags = (if (node is ModNode.Folder && node.children.isNotEmpty()) ClusterFlags.ROW_CHILDREN else 0) or
                    (if (node is ModNode.Folder && node.children.isEmpty()) ClusterFlags.ROW_OFF else 0) or
                    (if (current.onPlaybackPath(node, focus)) ClusterFlags.ROW_FOCUS else 0),
                text = node.title,
                picture = icon as? ModIcon.Picture,
            )
        }
        if (more) rows += ClusterRow(0, ClusterFlags.ROW_CHILDREN, "Ещё…")
        if (parametersRow) rows += ClusterRow(ClusterPages.iconNumber(ModIcon.BuiltIn(22), current.parameters.menuIcons), 0, "Параметры")
        shown.value = Shown.ListPage(path, first)
        show(ClusterPage(title = if (root) "Android" else folder.title, flags = (if (root) ClusterFlags.PAGE_ROOT else 0) or ClusterFlags.PAGE_CURSOR_TOP, total = folder.children.size + (if (root) 1 else 0), first = first, rows = rows))
    }

    /** The playback page as the stock page of a track: the title, up to three lines (empty ones are not sent — the
     * firmware draws what is there at the places of the stock lines), the position for the bar. The flags of the
     * first line name the picture of the page — one of the stock pictures of the size of the disc, which the
     * firmware draws where the stock draws its own. */
    private fun playbackPage(page: Shown.Playback, state: PlaybackState): ClusterPage {
        val node = tree().find(page.fileId)?.first
        val picture = state.picture.coerceIn(0, ClusterPictures.COUNT - 1)
        return ClusterPage(
            title = state.title.ifBlank { node?.title.orEmpty() },
            flags = ClusterFlags.PAGE_PLAYBACK or (ClusterFlags.PAGE_PAUSED.takeIf { state.paused } ?: 0),
            total = state.length,
            first = state.position,
            rows = (state.lines.take(3).mapIndexed { index, text -> ClusterRow(0, if (index == 0) picture else 0, text) })
                .ifEmpty { listOf(ClusterRow(0, picture, "")) },
        )
    }

    /** The switch of the item, with the stock checkbox: OK on the row turns it over. */
    private fun parametersPage(cursorTop: Boolean): ClusterPage {
        val parameters = tree().parameters
        val check = ClusterFlags.ROW_CHECK
        return ClusterPage(
            title = "Параметры", flags = ClusterFlags.PAGE_CURSOR_TOP.takeIf { cursorTop } ?: 0, total = 1, first = 0,
            rows = listOf(ClusterRow(0, check or (ClusterFlags.ROW_CHECKED.takeIf { parameters.menuIcons } ?: 0), "Иконки")),
        )
    }

    private suspend fun show(page: ClusterPage) {
        lastPlaybackPage = page
        ClusterPages.lines(page).forEach { send(it) }
    }
}
