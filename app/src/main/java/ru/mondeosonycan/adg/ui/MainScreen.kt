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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mode

private class Tab(@StringRes val label: Int, @DrawableRes val icon: Int, val mode: Mode?)

/** Tags of the parts that come and go with the size of the window; for the tests. */
internal object MainScreenTags {
    const val RAIL = "destinationsRail"
    const val TABS = "destinationsTabs"
    const val STATUS_LINE = "statusLine"
    const val STATUS_CHIP = "statusChip"
}

/** Something the app needs but is missing, like a permission, with the way to get it. */
class PermissionHint(@StringRes val text: Int, @StringRes val actionLabel: Int, val action: () -> Unit)

/** The tabs that choose what the cluster shows. The two settings tabs leave the mode as it is. */
private val tabs = listOf(
    Tab(R.string.tab_off, R.drawable.ic_baseline_power_settings_new_24, Mode.OFF),
    Tab(R.string.tab_mp3, R.drawable.ic_baseline_music_note_24, Mode.CD_MP3),
    Tab(R.string.tab_radio, R.drawable.ic_baseline_radio_24, Mode.RADIO),
    Tab(R.string.tab_navigation, R.drawable.ic_baseline_navigation_24, null),
    Tab(R.string.tab_volumes, R.drawable.ic_volume_up_black_24dp, null),
    Tab(R.string.tab_aux, R.drawable.ic_input_black_24dp, Mode.AUX),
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
    hints: List<PermissionHint> = emptyList(),
    onOpenConnection: () -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass,
) {
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    // Selecting a destination, by a tap or by a swipe, is what switches the mode of the cluster
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            tabs[page].mode?.let(store::setMode)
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
        topBar = {
            if (typing) {
                Spacer(Modifier.statusBarsPadding())
            } else {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
        Row(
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
                    // The six destinations do not fit the height of a short window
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
                            1 -> Mp3Screen(state.mp3, store, content)
                            2 -> RadioScreen(state, store, content)
                            3 -> NavigationScreen(state.navigation, store, content)
                            4 -> VolumesScreen(state.volumes, store, content)
                            else -> StatusScreen(R.string.mode_aux, content)
                        }
                    }
                }
            }
        }
    }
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
