package ru.mondeosonycan.adg.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.DeviceStream
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.Destination
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.HeadUnitProfile
import ru.mondeosonycan.adg.protocol.VolumeChannel
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.protocol.musicSource
import ru.mondeosonycan.adg.settings.Mp3Mode
import ru.mondeosonycan.adg.source.ClusterLink
import ru.mondeosonycan.adg.source.ModMenuHost
import ru.mondeosonycan.modmenu.ui.ModExtraTab
import ru.mondeosonycan.modmenu.ui.ModMenuScreen
import ru.mondeosonycan.adg.source.EmulatedPlayer
import ru.mondeosonycan.adg.source.NavigatorRequest

private class Tab(val destination: Destination, @StringRes val label: Int, @DrawableRes val icon: Int) {
    val mode: Mode? get() = destination.mode
}

/** Tags of the parts that come and go with the size of the window; for the tests. */
internal object MainScreenTags {
    const val RAIL = "destinationsRail"
    const val TABS = "destinationsTabs"
    const val STATUS_LINE = "statusLine"
    const val STATUS_CHIP = "statusChip"
}

/** Something the app needs but is missing, like a permission, with the way to get it. */
class PermissionHint(@StringRes val text: Int, @StringRes val actionLabel: Int, val action: () -> Unit)

/** The tabs in the order of [Destination]. A page that chooses what the cluster shows carries its mode; the page «Music» has the sources of [MusicSource] in it and returns to the one chosen; the settings pages and the console leave the mode as it is. */
private val tabs = listOf(
    Tab(Destination.OFF, R.string.tab_off, R.drawable.ic_baseline_power_settings_new_24),
    Tab(Destination.MP3, R.string.tab_mp3, R.drawable.ic_baseline_music_note_24),
    Tab(Destination.RADIO, R.string.tab_radio, R.drawable.ic_baseline_radio_24),
    Tab(Destination.NAVIGATION, R.string.tab_navigation, R.drawable.ic_baseline_navigation_24),
    Tab(Destination.VOLUMES, R.string.tab_volumes, R.drawable.ic_volume_up_black_24dp),
    Tab(Destination.PHONE, R.string.tab_phone, R.drawable.ic_baseline_phone_24),
    Tab(Destination.HEAD_UNIT, R.string.tab_head_unit, R.drawable.ic_baseline_head_unit_24),
    Tab(Destination.CONSOLE, R.string.tab_console, R.drawable.ic_baseline_receipt_long_24),
)

/** The rail of the destinations: wide enough for the longest label, NAVIGATION, in one line. */
private val RAIL_WIDTH = 96.dp

/** Fields and sliders stop growing at this width; in a wider window the content sits in the middle. */
private val CONTENT_MAX_WIDTH = 1040.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeApi::class)
@Composable
fun MainScreen(
    state: EmulatorState,
    store: EmulatorStore,
    statusText: String,
    isConnected: Boolean,
    player: EmulatedPlayer,
    mp3Mode: Mp3Mode,
    link: ClusterLink,
    hints: List<PermissionHint> = emptyList(),
    onOpenConnection: () -> Unit,
    onMp3Mode: (Mp3Mode) -> Unit = {},
    onHeadUnit: (HeadUnitProfile) -> Unit = {},
    volumeStreams: StateFlow<Map<VolumeChannel, DeviceStream?>> = MutableStateFlow(emptyMap()),
    streamSteps: StateFlow<Map<DeviceStream, IntRange>> = MutableStateFlow(emptyMap()),
    onStream: (VolumeChannel, DeviceStream?) -> Unit = { _, _ -> },
    navigator: Flow<NavigatorRequest> = flowOf(),
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass,
) {
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    // The mode under the title: the usual app («Эмуляция») or the modded cluster's menu («Mod Menu Android») — a
    // mode of the emulation of its own: the adapter is a pipe, the cluster is told the head unit is on, nothing more
    val modMenu by remember { store.state.map { it.mode == Mode.MOD_MENU }.distinctUntilChanged() }.collectAsStateWithLifecycle(initialValue = store.state.value.mode == Mode.MOD_MENU)
    // The tree of the mod's item with its session: the pages of the cluster follow the tree, the keys of the cluster
    // come back as the frames of 0x610; the cluster keeps its stock functions for navigation and the phone
    val modHost = remember(link) { ModMenuHost(context.applicationContext, player, store, { player.state.value.library }, scope) }
    DisposableEffect(link) {
        modHost.sender = link::sendRaw
        link.modMenuKey = modHost::mediaKey
        onDispose {
            modHost.sender = { }
            link.modMenuKey = null
        }
    }
    LaunchedEffect(link) {
        link.modEvents.collect { modHost.onClusterEvent(it) }
    }
    LaunchedEffect(modMenu) {
        if (modMenu) {
            // the head unit is told to be on first, then the root of the tree goes to the cluster
            delay(800)
            modHost.session.showRoot()
        }
    }

    // OK in the menu «Навигация» of the cluster: the navigator is opened with what was chosen, or the
    // guidance is cancelled; either way the user is told here
    LaunchedEffect(navigator) {
        navigator.collect { request ->
            val target = (request as? NavigatorRequest.Route)?.target.orEmpty().trim()
            val text = when (request) {
                NavigatorRequest.Cancel -> context.getString(R.string.notice_navigation_cancelled)
                is NavigatorRequest.Route -> {
                    val name = target.ifEmpty { context.getString(R.string.notice_navigator_home) }
                    if (NavigatorLauncher.open(context, target)) {
                        context.getString(R.string.notice_navigator_opened, name)
                    } else {
                        context.getString(R.string.notice_navigator_missing, name)
                    }
                }
            }
            snackbar.showSnackbar(text)
        }
    }

    // Selecting a destination, by a tap or by a swipe, is what switches the mode of the cluster
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            // «Music» goes back to the source chosen on it — the disc, the changer, the USB, the iPod or the input
            if (tabs[page].destination == Destination.MP3) store.applyMusic() else tabs[page].mode?.let(store::setMode)
            // The page of the navigation starts the guidance, as it did in the original app: with the guidance
            // off the page would show nothing on the cluster until the switch is found
            if (tabs[page].destination == Destination.NAVIGATION && !store.state.value.navigation.started) {
                store.updateNavigation { it.copy(started = true) }
            }
        }
    }

    // A page the cluster opened with its own keys is opened here too; selecting it switches the mode as a tap does
    LaunchedEffect(pagerState, link) {
        link.tab.collect { destination ->
            tabs.indexOfFirst { it.destination == destination }.takeIf { it >= 0 }?.let { pagerState.scrollToPage(it) }
        }
    }

    // Everything follows the size of the window, whatever the device and the posture are.
    // From a medium width on, the destinations leave the top of the screen for a rail beside
    // the content, which then has the whole height.
    val rail = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    // The state of the link goes into the app bar when the window is wide, and on a short one
    // too, where a line of its own would cost the content a sixth of the height
    val short = !windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
    val statusInAppBar = rail || short
    // On a short window the keyboard leaves no room for the field under the title and the hints:
    // they step aside while the keyboard is up
    val typing = short && WindowInsets.isImeVisible
    val select: (Int) -> Unit = { index -> scope.launch { pagerState.animateScrollToPage(index) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (typing) {
                Spacer(Modifier.statusBarsPadding())
            } else {
                TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(R.string.app_title), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            // The mode of the app is chosen in a drop-down under the title. «Mod Menu Android» is a
                            // mode of its own: nothing of a source is emulated (the cluster would leave the page of
                            // the mod for the function emulated), only the head unit is on — with its navigation
                            ModeSwitch(modMenu = modMenu, onSelect = { mod ->
                                store.setMode(if (mod) Mode.MOD_MENU else Mode.OFF)
                                if (mod) scope.launch { pagerState.scrollToPage(0) }
                            })
                        }
                    },
                    actions = {
                        if (statusInAppBar) {
                            StatusChip(
                                text = statusText,
                                connected = isConnected,
                                onClick = onOpenConnection,
                                // The title needs its share of a narrow app bar
                                textMaxWidth = if (rail) 220.dp else 140.dp,
                                modifier = Modifier.testTag(MainScreenTags.STATUS_CHIP),
                            )
                        }
                    },
                )
            }
        },
    ) { padding ->
        if (modMenu) {
            // The mode «Mod Menu Android»: the tree of the mod's item, and the stock functions of the cluster that
            // work in parallel with it — the navigation and the phone, as on the pages of the emulation
            ModMenuScreen(
                session = modHost.session,
                tree = { modHost.tree.value },
                onChange = modHost::changed,
                platform = modHost.platform,
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
                extraTabs = listOf(
                    ModExtraTab(stringResource(R.string.tab_navigation)) { NavigationScreen(state.navigation, store, Modifier.fillMaxSize()) },
                    ModExtraTab(stringResource(R.string.tab_phone)) { PhoneScreen(state.phone, store, Modifier.fillMaxSize()) },
                ),
            )
        } else Row(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                // The keyboard must not cover the fields
                .imePadding(),
        ) {
            if (rail) {
                // The insets have been taken as padding above
                NavigationRail(Modifier.width(RAIL_WIDTH).testTag(MainScreenTags.RAIL), windowInsets = WindowInsets(0)) {
                    // The destinations do not fit the height of a short window
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        tabs.forEachIndexed { index, tab ->
                            NavigationRailItem(
                                selected = pagerState.currentPage == index,
                                onClick = { select(index) },
                                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                                label = { Text(stringResource(tab.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                if (!statusInAppBar) {
                    StatusLine(
                        text = statusText,
                        connected = isConnected,
                        onClick = onOpenConnection,
                        modifier = Modifier.testTag(MainScreenTags.STATUS_LINE),
                    )
                }
                // One hint at a time: the next one shows up once this one is granted
                if (!typing) hints.firstOrNull()?.let { PermissionBanner(it) }
                if (!rail) {
                    // The row scrolls where the six tabs do not fit side by side
                    PrimaryScrollableTabRow(
                        selectedTabIndex = pagerState.currentPage,
                        edgePadding = 16.dp,
                        modifier = Modifier.testTag(MainScreenTags.TABS),
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = { select(index) },
                                text = { Text(stringResource(tab.label), maxLines = 1) },
                                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            )
                        }
                    }
                }
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1,
                ) { page ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        val content = Modifier.widthIn(max = CONTENT_MAX_WIDTH)
                        when (page) {
                            0 -> StatusScreen(R.string.mode_off, content)
                            1 -> Mp3Screen(state.mp3, state.usb, state.musicSource, store, player, link, mp3Mode, onMp3Mode, onHeadUnitChange(store, onHeadUnit), content)
                            2 -> RadioScreen(state, store, content)
                            3 -> NavigationScreen(state.navigation, store, content)
                            4 -> VolumesScreen(
                                state.volumes,
                                volumeStreams.collectAsStateWithLifecycle().value,
                                streamSteps.collectAsStateWithLifecycle().value,
                                store,
                                onStream,
                                content,
                            )
                            5 -> PhoneScreen(state.phone, store, content)
                            6 -> HeadUnitScreen(
                                state.headUnit,
                                state.menuOnCluster,
                                onHeadUnitChange(store, onHeadUnit),
                                store::setMenuOnCluster,
                                content,
                            )
                            else -> ClusterLogScreen(link, content)
                        }
                    }
                }
            }
        }
    }
}

/**
 * The mode of the app in the subtitle under the title, as a drop-down: «Эмуляция» — the usual app, or
 * «Mod Menu Android» — the menu of the modded cluster. A tap opens the list, a choice switches the pages below.
 */
@Composable
private fun ModeSwitch(modMenu: Boolean, onSelect: (Boolean) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier.clickable { open = true }.padding(top = 2.dp, bottom = 2.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(if (modMenu) R.string.mode_mod_menu else R.string.mode_emulation),
                style = MaterialTheme.typography.labelMedium,
            )
            // The arrow of a drop-down, as a glyph: the app has no icon set of its own
            Text("▾", style = MaterialTheme.typography.labelMedium)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.mode_emulation)) },
                onClick = { onSelect(false); open = false },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.mode_mod_menu)) },
                onClick = { onSelect(true); open = false },
            )
        }
    }
}

/** The profile goes to the cluster at once and is kept for the next start of the app. */
private fun onHeadUnitChange(store: EmulatorStore, keep: (HeadUnitProfile) -> Unit): (HeadUnitProfile) -> Unit = { profile ->
    store.updateHeadUnit { profile }
    keep(profile)
}

/** A line under the app bar that tells about a missing permission and offers to grant it. */
@Composable
private fun PermissionBanner(hint: PermissionHint) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(hint.text), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        TextButton(onClick = hint.action) { Text(stringResource(hint.actionLabel)) }
    }
}

/** The state of the link in the app bar. Summons the connection settings when tapped. */
@Composable
private fun StatusChip(text: String, connected: Boolean, onClick: () -> Unit, textMaxWidth: Dp, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LinkLamp(connected)
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp).widthIn(max = textMaxWidth),
            )
        }
    }
}

/** The same state under the app bar of a tall narrow window, where it does not fit beside the title. */
@Composable
private fun StatusLine(text: String, connected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LinkLamp(connected)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f),
            )
            TextButton(onClick = onClick) { Text(stringResource(R.string.connection_title)) }
        }
    }
}

/** Green while the frames reach the cluster, amber otherwise. */
@Composable
private fun LinkLamp(connected: Boolean) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(if (connected) Color(0xFF2E7D32) else Color(0xFFB26A00)),
    )
}
