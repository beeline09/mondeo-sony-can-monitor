package ru.mondeosonycan.adg.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.Arrows
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.NavigationState
import ru.mondeosonycan.adg.protocol.navListName
import java.util.Locale
import kotlin.math.roundToInt

/** Pictures of the arrows in the assets are 106 by 143 pixels. */
private const val ARROW_ASPECT_RATIO = 106f / 143f

/** Background of the cluster's «Навиг.» strip: the firmware's arrows are light grey and are drawn for this dark blue. */
private val ClusterStripColor = Color(0xFF304060)

/** The picture on the strip of the cluster it was taken from. */
private fun Modifier.onClusterStrip() = clip(RoundedCornerShape(4.dp)).background(ClusterStripColor)

/**
 * Manual guidance for the cluster: the arrow, the text and the distances are set by hand, and the
 * lists the cluster asks for in its menu «Навигация» are the user's own.
 */
@Composable
fun NavigationScreen(navigation: NavigationState, store: EmulatorStore, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(88.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(4.dp),
    ) {
        itemsIndexed(Arrows.all) { index, arrow ->
            ArrowCell(
                code = arrow.code,
                description = arrow.description,
                selected = navigation.arrow == index,
                onClick = { store.updateNavigation { it.copy(arrow = index) } },
            )
        }
        // The controls and the lists go under the arrows over the whole width, in the same scroll
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 4.dp)) {
                HorizontalDivider()
                NavigationControls(navigation, store)
                NavigationLists(navigation, store)
            }
        }
    }
}

@Composable
private fun ArrowCell(code: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(2.dp)
            .border(
                BorderStroke(2.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                RoundedCornerShape(6.dp),
            )
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(code, style = MaterialTheme.typography.labelSmall)
        AssetImage(
            assetPath = "arrows/$code.png",
            contentDescription = stringResource(R.string.nav_arrow, code),
            modifier = Modifier.fillMaxWidth().aspectRatio(ARROW_ASPECT_RATIO).onClusterStrip(),
        )
        Text(
            description,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NavigationControls(navigation: NavigationState, store: EmulatorStore) {
    val selectedArrow = Arrows.all.getOrNull(navigation.arrow)
    // The position of the slider in per cent of the range the cluster takes
    val distancePosition = if (navigation.showDistanceToAction) {
        (navigation.distanceToAction * 100 / NavigationState.MAX_DISTANCE_TO_ACTION).roundToInt()
    } else {
        (navigation.fullDistance * 100 / NavigationState.MAX_FULL_DISTANCE).roundToInt()
    }
    val distanceLabel = if (navigation.showDistanceToAction) {
        String.format(Locale.US, stringResource(R.string.nav_distance_to_action), navigation.distanceToAction)
    } else {
        String.format(Locale.US, stringResource(R.string.nav_full_distance), navigation.fullDistance)
    }

    Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        // The second chip goes under the first one when the screen is too narrow for both
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            AssetImage(
                assetPath = selectedArrow?.assetName ?: "",
                contentDescription = stringResource(R.string.nav_selected_arrow),
                modifier = Modifier.size(width = 40.dp, height = 56.dp).onClusterStrip(),
            )
            Text(stringResource(R.string.nav_switch), style = MaterialTheme.typography.bodyMedium)
            FilterChip(
                selected = navigation.started,
                onClick = {
                    if (navigation.started) store.stopNavigation() else store.updateNavigation { it.copy(started = true) }
                },
                label = { Text(stringResource(if (navigation.started) R.string.nav_on else R.string.nav_off)) },
            )
            FilterChip(
                selected = !navigation.showDistanceToAction,
                onClick = { store.updateNavigation { it.copy(showDistanceToAction = !it.showDistanceToAction) } },
                label = {
                    Text(
                        stringResource(
                            if (navigation.showDistanceToAction) R.string.nav_show_distance_to_action else R.string.nav_show_full_distance
                        )
                    )
                },
            )
        }
        ItemRows(maxPerRow = 2, minItemWidth = 280.dp, items = listOf(
            item("distance") {
                Column(Modifier.weight(1f)) {
                    Text(distanceLabel, style = MaterialTheme.typography.bodySmall)
                    TrackingSlider(
                        position = distancePosition.toFloat(),
                        onValueChange = { position ->
                            if (navigation.showDistanceToAction) {
                                store.setDistanceToAction(position.toDouble() * NavigationState.MAX_DISTANCE_TO_ACTION / 100)
                            } else {
                                store.setFullDistance(position.toDouble() * NavigationState.MAX_FULL_DISTANCE / 100)
                            }
                        },
                        valueRange = 0f..100f,
                    )
                }
            },
            item("progress") {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = String.format(Locale.US, stringResource(R.string.nav_route_progress), navigation.routeProgress),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TrackingSlider(
                        position = navigation.routeProgress.toFloat(),
                        onValueChange = { store.setRouteProgress(it.toInt()) },
                        valueRange = 0f..100f,
                    )
                }
            },
        ))
    }
}

/** The lists of the menu «Навигация» of the cluster and the address its «Дома» leads to. */
@Composable
private fun NavigationLists(navigation: NavigationState, store: EmulatorStore) {
    Column(
        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.nav_lists), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.nav_lists_hint), style = MaterialTheme.typography.bodySmall)
        // The samples stand in for the own lists until they are switched off: then the fields open
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.nav_demo_switch), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.nav_demo_hint), style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = navigation.demoLists, onCheckedChange = { demo -> store.updateNavigation { it.copy(demoLists = demo) } })
        }
        LabeledField(
            value = navigation.home,
            label = R.string.nav_home,
            maxLength = HOME_MAX,
            modifier = Modifier.fillMaxWidth(),
            onChange = store::setHome,
        )
        if (navigation.demoLists) {
            NavigationState.DEMO_LISTS.forEachIndexed { slot, names ->
                NavDemoList(title = navListName(slot), names = names)
            }
        } else {
            navigation.lists.forEachIndexed { slot, names ->
                NavListEditor(title = navListName(slot), names = names) { changed -> store.updateNavList(slot) { changed } }
            }
        }
    }
}

/** One of the sample lists as the cluster shows it: the names, one under another, not to be edited here. */
@Composable
private fun NavDemoList(title: String, names: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        names.forEach { name ->
            Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

/** The home address is looked up in the navigator, which takes a whole street with the house. */
private const val HOME_MAX = 120

/** One of the lists: a field for every name, a way to remove one and to add another. */
@Composable
private fun NavListEditor(title: String, names: List<String>, onChange: (List<String>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        if (names.isEmpty()) {
            Text(stringResource(R.string.nav_list_empty), style = MaterialTheme.typography.bodySmall)
        }
        names.forEachIndexed { index, name ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { text -> onChange(names.toMutableList().also { list -> list[index] = text }) },
                    label = { Text(stringResource(R.string.nav_list_line, index + 1)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).restoresFocus(),
                )
                ListButton(R.drawable.ic_baseline_remove_circle_outline_24, R.string.nav_list_remove) {
                    onChange(names.filterIndexed { other, _ -> other != index })
                }
            }
        }
        if (names.size < NavigationState.LIST_MAX) {
            TextButton(onClick = { onChange(names + "") }) {
                Icon(painterResource(R.drawable.ic_baseline_add_24), contentDescription = null)
                Text(stringResource(R.string.nav_list_add), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ListButton(@DrawableRes icon: Int, label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(icon), contentDescription = stringResource(label))
    }
}
