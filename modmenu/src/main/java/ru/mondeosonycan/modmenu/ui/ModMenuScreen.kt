package ru.mondeosonycan.modmenu.ui

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.launch
import ru.mondeosonycan.modmenu.cluster.BuiltInIcon
import ru.mondeosonycan.modmenu.cluster.ClusterPage
import ru.mondeosonycan.modmenu.cluster.ClusterPictures
import ru.mondeosonycan.modmenu.cluster.IconShrink
import ru.mondeosonycan.modmenu.cluster.ModMenuSession
import ru.mondeosonycan.modmenu.model.ModIcon
import ru.mondeosonycan.modmenu.model.ModNode
import ru.mondeosonycan.modmenu.model.ModTree
import ru.mondeosonycan.modmenu.platform.InstalledApp
import ru.mondeosonycan.modmenu.platform.ModMenuPlatform
import ru.mondeosonycan.modmenu.platform.PlaybackState

/** A tab the host adds to the mode next to «Media» and «Параметры» — the stock functions that work in parallel. */
data class ModExtraTab(val title: String, val content: @Composable () -> Unit)

/**
 * The mode «Mod Menu Android»: the tree of states in «Media» (the same pages the cluster shows, and the editor), the
 * tabs of the host, and «Параметры». [tree] gives the current tree, [onChange] is told when the editor changed it.
 */
@Composable
fun ModMenuScreen(
    session: ModMenuSession,
    tree: () -> ModTree,
    onChange: () -> Unit,
    platform: ModMenuPlatform,
    modifier: Modifier = Modifier,
    extraTabs: List<ModExtraTab> = emptyList(),
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Media") })
            extraTabs.forEachIndexed { i, extra -> Tab(selected = tab == i + 1, onClick = { tab = i + 1 }, text = { Text(extra.title) }) }
            Tab(selected = tab == extraTabs.size + 1, onClick = { tab = extraTabs.size + 1 }, text = { Text("Параметры") })
        }
        when (tab) {
            0 -> MediaBrowser(session, tree, onChange, platform)
            extraTabs.size + 1 -> ParametersTab(tree, onChange)
            else -> extraTabs[tab - 1].content()
        }
    }
}

/** The pages of the cluster mirrored here, with the editor: a tap does what OK does on the cluster. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MediaBrowser(session: ModMenuSession, tree: () -> ModTree, onChange: () -> Unit, platform: ModMenuPlatform) {
    val scope = rememberCoroutineScope()
    val shown by session.shown.collectAsState()
    val focus by session.playbackFocus.collectAsState()
    var editing by remember { mutableStateOf<ModNode?>(null) }
    var creating by remember { mutableStateOf<Boolean>(false) }
    val current = tree()
    val page = shown as? ModMenuSession.Shown.ListPage
    val playback = shown as? ModMenuSession.Shown.Playback
    val path = page?.path.orEmpty()
    val folder = current.folder(path) ?: current.root
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { creating = true }) { Text("+ Создать") }
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { scope.launch { session.showRoot() } }, enabled = path.isNotEmpty()) { Text("Android") }
            path.forEachIndexed { i, id ->
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
                val name = current.folder(path.take(i + 1))?.title.orEmpty()
                TextButton(onClick = { scope.launch { session.openFolder(path.take(i + 1)) } }) { Text(name, maxLines = 1) }
            }
            val playbackFrom = playback?.from
            if (playbackFrom != null) {
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { scope.launch { session.openFolder(playbackFrom.path, playbackFrom.first) } }) { Text("Воспроизведение") }
            }
            if (shown is ModMenuSession.Shown.Parameters) {
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { scope.launch { session.showRoot() } }) { Text("Параметры") }
            }
            }
        }
        when (shown) {
            is ModMenuSession.Shown.Parameters -> ParametersTab(tree, onChange)
            is ModMenuSession.Shown.Playback -> {
                val state by platform.playbackState.collectAsState()
                val playing = shown as ModMenuSession.Shown.Playback
                val node = current.find(playing.fileId)?.first
                val from = playing.from
                PlaybackCard(node, state)
                TextButton(onClick = { scope.launch { session.openFolder(from.path, from.first) } }, modifier = Modifier.padding(8.dp)) { Text("← Назад (как «влево» на приборке)") }
            }
            else -> {
                val children = folder.children.drop(page?.first ?: 0)
                val more = children.size > ClusterPage.ROWS_PER_PAGE - (if (path.isEmpty()) 1 else 0)
                val count = ClusterPage.ROWS_PER_PAGE - (if (path.isEmpty()) 1 else 0) - (if (more) 1 else 0)
                LazyColumn(Modifier.weight(1f)) {
                    items(children.take(count)) { node ->
                        NodeRow(
                            node = node, platform = platform, focused = current.onPlaybackPath(node, focus),
                            onOpen = {
                                scope.launch {
                                    when (node) {
                                        is ModNode.Folder -> session.openFolder(path + node.id)
                                        is ModNode.App -> session.openApp(node)
                                        is ModNode.File -> session.openFile(node, ModMenuSession.Shown.ListPage(path, page?.first ?: 0))
                                    }
                                }
                            },
                            onEdit = { editing = node },
                            onDelete = {
                                folder.children.remove(node)
                                if (focus == node.id) session.playbackFocus.value = null
                                onChange()
                                scope.launch { session.showList(path, page?.first ?: 0) }
                            },
                        )
                        HorizontalDivider()
                    }
                    if (more) item {
                        TextButton(onClick = { scope.launch { session.openFolder(path, (page?.first ?: 0) + ClusterPage.ROWS_PER_PAGE - 1) } }) { Text("Ещё…") }
                    }
                    if (path.isEmpty()) item {
                        TextButton(onClick = { scope.launch { session.showParameters() } }) { Text("Параметры (всегда последним)") }
                    }
                }
            }
        }
    }

    if (creating) {
        ChooseTypeDialog(
            onChoose = { type ->
                creating = false
                val fresh: ModNode = when (type) {
                    "folder" -> ModNode.Folder()
                    "app" -> ModNode.App()
                    else -> ModNode.File(ru.mondeosonycan.modmenu.model.PlaybackRef(ru.mondeosonycan.modmenu.model.PlaybackRef.SIMULATED))
                }
                editing = fresh
            },
            onDismiss = { creating = false },
        )
    }
    editing?.let { node ->
        val isNew = folder.children.none { it === node }
        NodeDialog(
            node = node, isNew = isNew, platform = platform,
            onSave = {
                if (isNew) {
                    folder.children += node
                    if (shown is ModMenuSession.Shown.ListPage && path.isEmpty()) {
                        // the root list is the only one the cluster shows from the start: nothing else to do
                    }
                }
                onChange()
                editing = null
                scope.launch { session.showList(path, page?.first ?: 0) }
            },
            onDelete = {
                folder.children.remove(node)
                onChange()
                editing = null
                scope.launch { session.showList(path, page?.first ?: 0) }
            },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun NodeRow(node: ModNode, platform: ModMenuPlatform, focused: Boolean, onOpen: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().combinedClickable(onClick = onOpen, onLongClick = { confirm = true }).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NodeIcon(node, platform, Modifier.size(28.dp))
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(node.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            val note = when (node) {
                is ModNode.Folder -> "${node.children.size} эл."
                is ModNode.App -> node.packageName ?: node.intentUri ?: "приложение не выбрано"
                is ModNode.File -> when (node.playback.kind) {
                    ru.mondeosonycan.modmenu.model.PlaybackRef.RADIO -> "радио · ${node.playback.extra}"
                    ru.mondeosonycan.modmenu.model.PlaybackRef.YOUTUBE -> "видео · канал"
                    else -> "файл · воспроизведение"
                }
            }
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (focused) Text("▶", color = MaterialTheme.colorScheme.primary)
        TextButton(onClick = onEdit) { Text("✎") }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Удалить «${node.title}»?") },
            text = { Text("Вместе с тем, что лежит внутри.") },
            confirmButton = { TextButton(onClick = { confirm = false; onDelete() }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Отмена") } },
        )
    }
}

/** The icon as the cluster draws it: a built-in grid, a shrunk picture, or the application's own icon. */
@Composable
fun NodeIcon(node: ModNode, platform: ModMenuPlatform?, modifier: Modifier = Modifier) {
    val icon = node.icon
    val appIcon = if (icon is ModIcon.None && node is ModNode.App && platform != null) node.packageName?.let(platform::appIcon) else null
    val builtIn = (icon as? ModIcon.BuiltIn)?.let { BuiltInIcon.byId(it.id) }
    val empty = Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
    when {
        appIcon != null -> {
            val bitmap = remember(appIcon) { appIcon.toBitmap(56, 56).asImageBitmap() }
            Image(bitmap, contentDescription = null, modifier = modifier)
        }
        builtIn != null && builtIn.grid.isNotEmpty() -> IconCanvas(builtIn.grid, builtIn.width, builtIn.height, modifier)
        icon is ModIcon.Picture -> PictureCanvas(icon.levels, modifier)
        else -> Box(if (icon is ModIcon.BuiltIn) modifier.then(empty) else modifier)
    }
}

/** A built-in icon from its grid: `.` transparent, `1`…`4` the coverage steps, as on the cluster. */
@Composable
private fun IconCanvas(grid: List<String>, width: Int, height: Int, modifier: Modifier = Modifier) =
    CoverageCanvas(width, height, { x, y -> grid.getOrNull(y)?.getOrNull(x)?.let { if (it == '.') 0 else it.digitToInt() } ?: 0 }, modifier)

/** A picture shrunk by the app: the coverage steps themselves. */
@Composable
private fun PictureCanvas(levels: ByteArray, modifier: Modifier = Modifier) =
    CoverageCanvas(IconShrink.SIZE, IconShrink.SIZE, { x, y -> levels.getOrNull(y * IconShrink.SIZE + x)?.toInt()?.and(0xFF) ?: 0 }, modifier)

@Composable
private fun CoverageCanvas(width: Int, height: Int, level: (Int, Int) -> Int, modifier: Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val cell = size.minDimension / maxOf(width, height)
        val ox = (size.width - cell * width) / 2
        val oy = (size.height - cell * height) / 2
        for (y in 0 until height) for (x in 0 until width) {
            val value = level(x, y)
            if (value > 0) {
                val coverage = floatArrayOf(0f, 0.13f, 0.4f, 0.75f, 1f)[value.coerceAtMost(4)]
                drawRect(ink.copy(alpha = coverage), topLeft = androidx.compose.ui.geometry.Offset(ox + x * cell, oy + y * cell), size = androidx.compose.ui.geometry.Size(cell, cell))
            }
        }
    }
}

@Composable
private fun ParametersTab(tree: () -> ModTree, onChange: () -> Unit) {
    val parameters = tree().parameters
    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("На приборке: OK на строке переключает", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Иконки меню", Modifier.weight(1f))
            Switch(checked = parameters.menuIcons, onCheckedChange = { tree().parameters = parameters.copy(menuIcons = it); onChange() })
        }
    }
}

@Composable
private fun PlaybackCard(node: ModNode?, state: PlaybackState?) {
    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        node?.let { NodeIcon(it, null, Modifier.size(48.dp)) }
        Spacer(Modifier.height(8.dp))
        Text(state?.title?.ifBlank { null } ?: node?.title.orEmpty(), style = MaterialTheme.typography.titleLarge)
        state?.lines?.filter { it.isNotBlank() }?.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        if (state?.paused == true) Text("Пауза", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
}

/** «What do you want to create?» — the three kinds of a node. */
@Composable
private fun ChooseTypeDialog(onChoose: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Создать в меню «Android»") },
        text = {
            Column {
                TextButton(onClick = { onChoose("folder") }) { Text("Папка") }
                TextButton(onClick = { onChoose("app") }) { Text("Запуск приложения без состояния воспроизведения") }
                TextButton(onClick = { onChoose("file") }) { Text("Файл — запускает воспроизведение и отдаёт его состояние") }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun NodeDialog(
    node: ModNode, isNew: Boolean, platform: ModMenuPlatform, onSave: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(node.title) }
    var icon by remember { mutableStateOf(node.icon) }
    var useAppIcon by remember { mutableStateOf(false) }
    var choosingApp by remember { mutableStateOf(false) }
    var packageName by remember { mutableStateOf((node as? ModNode.App)?.packageName ?: "") }
    var intent by remember { mutableStateOf((node as? ModNode.App)?.intentUri ?: "") }
    var kind by remember { mutableStateOf((node as? ModNode.File)?.playback?.kind ?: ru.mondeosonycan.modmenu.model.PlaybackRef.SIMULATED) }
    var extraA by remember { mutableStateOf((node as? ModNode.File)?.playback?.extra?.lines()?.getOrNull(0).orEmpty()) }
    var extraB by remember { mutableStateOf((node as? ModNode.File)?.playback?.extra?.lines()?.getOrNull(1).orEmpty()) }
    var picture by remember { mutableStateOf((node as? ModNode.File)?.picture ?: ClusterPictures.AUTO) }
    val pickPicture = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        val bitmap = runCatching {
            if (Build.VERSION.SDK_INT >= 28) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ -> decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE; decoder.setTargetSize(IconShrink.SIZE * 8, IconShrink.SIZE * 8) }
            } else {
                BitmapFactory.decodeStream(context.contentResolver.openInputStream(uri))
            }
        }.getOrNull()
        if (bitmap != null) icon = ModIcon.Picture(IconShrink.shrink(bitmap))
    }
    val letters = title.count { it.isLetter() }
    val chosenId = (icon as? ModIcon.BuiltIn)?.id
    val builtInSelected = { id: Int -> chosenId == id }
    val titleOk = letters >= 3
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(when (node) { is ModNode.Folder -> "Папка"; is ModNode.App -> "Запуск приложения"; is ModNode.File -> "Файл" }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val preview = remember(icon) { ModNode.Folder().also { it.icon = icon } }
                    NodeIcon(preview, null, Modifier.size(40.dp))
                    Spacer(Modifier.size(10.dp))
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Текст") }, isError = !titleOk, supportingText = { Text("Не менее трёх букв; на приборке вмещается ${ru.mondeosonycan.modmenu.cluster.ClusterPages.NAME_MAX}") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Иконка (по желанию): 14×14 на приборке, монохромная; любую картинку приложение ужмёт само", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = icon is ModIcon.None, onClick = { icon = ModIcon.None }, label = { Text("Нет") })
                    BuiltInIcon.library.forEach { builtIn ->
                        FilterChip(selected = builtInSelected(builtIn.id), onClick = { icon = ModIcon.BuiltIn(builtIn.id) },
                            label = { Row(verticalAlignment = Alignment.CenterVertically) { IconCanvas(builtIn.grid, builtIn.width, builtIn.height, Modifier.size(16.dp)); Spacer(Modifier.size(4.dp)); Text(builtIn.label) } })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { pickPicture.launch("image/*") }) { Text("Картинка…") }
                    if (icon is ModIcon.Picture) TextButton(onClick = { icon = ModIcon.None }) { Text("Убрать картинку") }
                }
                when (node) {
                    is ModNode.App -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(selected = packageName.isNotEmpty(), onClick = { choosingApp = true }, label = { Text(if (packageName.isEmpty()) "Выбрать приложение" else "Приложение: $packageName") })
                        }
                        if (choosingApp) AppPicker(platform, onPick = { app ->
                            choosingApp = false
                            packageName = app.packageName
                            intent = ""
                            runCatching { platform.appIcon(app.packageName)?.toBitmap(112, 112) }.getOrNull()?.let { icon = ModIcon.Picture(IconShrink.shrink(it)) }
                        }, onDismiss = { choosingApp = false })
                        OutlinedTextField(value = intent, onValueChange = { intent = it; packageName = "" }, label = { Text("…или интент (URI своей схемы)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (packageName.isNotEmpty() && icon !is ModIcon.Picture) TextButton(onClick = {
                            runCatching { platform.appIcon(packageName)?.toBitmap(112, 112) }.getOrNull()?.let { icon = ModIcon.Picture(IconShrink.shrink(it)) }
                        }) { Text("Взять иконку приложения") }
                    }
                    is ModNode.File -> {
                        Text("Воспроизведение (пока эмулируется):", style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                ru.mondeosonycan.modmenu.model.PlaybackRef.TRACK to "Трек", ru.mondeosonycan.modmenu.model.PlaybackRef.RADIO to "Радио",
                                ru.mondeosonycan.modmenu.model.PlaybackRef.YOUTUBE to "YouTube", ru.mondeosonycan.modmenu.model.PlaybackRef.SIMULATED to "Своя имитация",
                            ).forEach { (value, label) -> FilterChip(selected = kind == value, onClick = { kind = value }, label = { Text(label) }) }
                        }
                        when (kind) {
                            ru.mondeosonycan.modmenu.model.PlaybackRef.RADIO -> {
                                OutlinedTextField(value = extraA, onValueChange = { extraA = it }, label = { Text("Диапазон: FM1, FM2, FM3, MW…") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = extraB, onValueChange = { extraB = it }, label = { Text("Частота, МГц (или кГц для MW)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            }
                            ru.mondeosonycan.modmenu.model.PlaybackRef.TRACK -> OutlinedTextField(value = extraA, onValueChange = { extraA = it }, label = { Text("Исполнитель") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            else -> {
                                OutlinedTextField(value = extraA, onValueChange = { extraA = it }, label = { Text("Строка 1 (видео / исполнитель)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = extraB, onValueChange = { extraB = it }, label = { Text("Строка 2 (канал / альбом)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        Text("Картинка страницы воспроизведения — штатная, размером с диск CD-MP3:", style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(selected = picture == ClusterPictures.AUTO, onClick = { picture = ClusterPictures.AUTO }, label = { Text("По типу") })
                            ClusterPictures.names.forEachIndexed { number, name ->
                                FilterChip(selected = picture == number, onClick = { picture = number }, label = { Text(name) })
                            }
                        }
                    }
                    is ModNode.Folder -> Unit
                }
            }
        },
        confirmButton = {
            TextButton(enabled = titleOk, onClick = {
                node.title = title.trim()
                node.icon = icon
                when (node) {
                    is ModNode.App -> { node.packageName = packageName.ifBlank { null }; node.intentUri = intent.trim().ifBlank { null } }
                    is ModNode.File -> {
                        node.playback = ru.mondeosonycan.modmenu.model.PlaybackRef(kind, node.playback.key.ifBlank { title.trim() }, listOf(extraA, extraB).joinToString("\n"))
                        node.picture = picture
                    }
                    is ModNode.Folder -> Unit
                }
                onSave()
            }) { Text("Сохранить") }
        },
        dismissButton = {
            Row {
                if (!isNew) TextButton(onClick = onDelete) { Text("Удалить") }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        },
    )
}

/** The installed applications, with a search line. */
@Composable
private fun AppPicker(platform: ModMenuPlatform, onPick: (InstalledApp) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val apps = remember { platform.installedApps().sortedBy { it.label.lowercase() } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Приложение") },
        text = {
            Column {
                OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Поиск") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyColumn(Modifier.height(300.dp)) {
                    items(apps.filter { query.isBlank() || it.label.contains(query, true) || it.packageName.contains(query, true) }) { app ->
                        Row(Modifier.fillMaxWidth().clickable { onPick(app) }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            platform.appIcon(app.packageName)?.let { Image(remember(app) { it.toBitmap(40, 40).asImageBitmap() }, null, Modifier.size(28.dp)) }
                            Spacer(Modifier.size(8.dp))
                            Column { Text(app.label, maxLines = 1); Text(app.packageName, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
