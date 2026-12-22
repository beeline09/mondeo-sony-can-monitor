package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mp3State

/** Largest number of tracks and track number the cluster can show. */
private const val MAX_TRACK = 65533

/** The fields of the original app were limited to 14 characters. */
private const val MAX_TEXT_LENGTH = 14

/** The width an item of a row needs to be usable; narrower ones stack. */
private val ITEM_MIN_WIDTH = 240.dp

/** What the cluster shows in the CD/MP3 mode. */
@Composable
fun Mp3Screen(mp3: Mp3State, store: EmulatorStore, modifier: Modifier = Modifier) {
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
    }
}
