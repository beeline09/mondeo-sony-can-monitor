package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.Arrows
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.NavigationState
import java.util.Locale
import kotlin.math.roundToInt

/** Pictures of the arrows in the assets are 106 by 143 pixels. */
private const val ARROW_ASPECT_RATIO = 106f / 143f

/** Manual guidance for the cluster: the arrow, the text and the distances are set by hand. */
@Composable
fun NavigationScreen(navigation: NavigationState, store: EmulatorStore, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(88.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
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
        }
        HorizontalDivider()
        NavigationControls(navigation, store)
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
            assetPath = "arrows/$code.jpg",
            contentDescription = stringResource(R.string.nav_arrow, code),
            modifier = Modifier.fillMaxWidth().aspectRatio(ARROW_ASPECT_RATIO),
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
    val distancePosition = if (navigation.showDistanceToAction) {
        (navigation.distanceToAction * 100 / NavigationState.MAX_DISTANCE_TO_ACTION).roundToInt()
    } else {
        navigation.fullDistance * 100 / NavigationState.MAX_FULL_DISTANCE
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
                modifier = Modifier.size(width = 40.dp, height = 56.dp),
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
                                store.setFullDistance((position * NavigationState.MAX_FULL_DISTANCE / 100).toInt())
                            }
                        },
                        valueRange = 0f..100f,
                    )
                }
            },
            item("progress") {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.nav_route_progress), style = MaterialTheme.typography.bodySmall)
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
