package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentWithReceiverOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Space between the items of a row, and between the rows. */
private val ITEM_SPACING = 8.dp
private val ROW_SPACING = 4.dp

private typealias RowContent = @Composable RowScope.() -> Unit

/** One item of the rows, with the key that keeps its state wherever the rows put it. */
internal class RowItem(val key: Any, val content: RowContent)

/** An item of [ItemRows]; [key] must be unique among the items of its rows. */
internal fun item(key: Any, content: RowContent) = RowItem(key, content)

/**
 * Rows of equally wide items, up to [maxPerRow] in a row, as on the wide screen of the original app.
 * A narrower screen gets fewer items in a row, down to one under another, so that an item which
 * shares its row always has at least [minItemWidth].
 *
 * Every item takes its share of the row itself, with `Modifier.weight`. The items of the last
 * row are as wide as the ones above them even where there are fewer of them.
 *
 * The items are keyed, and movable: the number of rows changes with the width of the window, even
 * between two frames of one activity, and an item that has moved to another row keeps its state,
 * like the focus of a field and what was being typed into it.
 */
@Composable
internal fun ItemRows(
    maxPerRow: Int,
    minItemWidth: Dp,
    items: List<RowItem>,
) {
    // One movable wrapper per key, taking the content of the item as it is now
    val movable = items.map { rowItem ->
        remember(rowItem.key) { movableContentWithReceiverOf<RowScope, RowContent> { content -> content(this) } }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val thatFit = ((maxWidth + ITEM_SPACING) / (minItemWidth + ITEM_SPACING)).toInt()
        val perRow = thatFit.coerceIn(1, maxPerRow)
        Column(verticalArrangement = Arrangement.spacedBy(ROW_SPACING)) {
            items.indices.chunked(perRow).forEach { indices ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    indices.forEach { index -> movable[index](items[index].content) }
                    // The shares that are missing keep the items of an incomplete last row
                    // from stretching over the whole width
                    repeat(perRow - indices.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
