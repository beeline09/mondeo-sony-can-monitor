package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.DeviceStream
import ru.mondeosonycan.adg.protocol.EmulatorEngine
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.VolumeChannel
import ru.mondeosonycan.adg.protocol.VolumesState

/**
 * Levels of the head unit. [EmulatorEngine] tells them to the adapter when the link is up and whenever
 * one changes. A channel follows a stream of the device when one is chosen for it — [streams] — and
 * shows its volume; without a stream the slider sets the level by hand.
 */
@Composable
fun VolumesScreen(
    volumes: VolumesState,
    streams: Map<VolumeChannel, DeviceStream?>,
    steps: Map<DeviceStream, IntRange>,
    store: EmulatorStore,
    onStream: (VolumeChannel, DeviceStream?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        VolumeChannel.entries.forEach { channel ->
            val stream = streams[channel]
            ItemRows(maxPerRow = 2, minItemWidth = 260.dp, items = listOf(
                item("level") {
                    Column(Modifier.weight(1.3f)) {
                        Text(
                            text = stringResource(R.string.volume_value, stringResource(channel.label), volumes.level(channel)),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        // A mark for every level, the slider snaps to them; it is turned off where the level follows the device
                        TrackingSlider(
                            position = volumes.level(channel).toFloat(),
                            onValueChange = { store.setVolume(channel, it.roundToInt()) },
                            valueRange = 0f..VolumesState.MAX_LEVEL.toFloat(),
                            steps = VolumesState.MAX_LEVEL - 1,
                            enabled = stream == null,
                        )
                    }
                },
                item("stream") {
                    StreamPicker(stream, steps, Modifier.weight(1f)) { onStream(channel, it) }
                },
            ))
        }
        Text(
            text = stringResource(R.string.volume_note),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = stringResource(R.string.volume_device_note),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** The stream of the device the channel follows, or none for a level set by hand; a stream is offered with the steps it has here. */
@Composable
private fun StreamPicker(current: DeviceStream?, steps: Map<DeviceStream, IntRange>, modifier: Modifier, onPick: (DeviceStream?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.volume_stream, current?.let { stringResource(it.label) } ?: stringResource(R.string.stream_manual)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.stream_manual)) },
                onClick = {
                    onPick(null)
                    open = false
                },
            )
            DeviceStream.entries.forEach { stream ->
                val range = steps[stream]
                // A stream the device does not have is not offered
                if (range != null && !range.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("${stringResource(stream.label)} — ${stringResource(R.string.stream_steps, range.first, range.last)}") },
                        onClick = {
                            onPick(stream)
                            open = false
                        },
                    )
                }
            }
        }
    }
}

/** The name of the channel as the page shows it. */
private val VolumeChannel.label: Int
    get() = when (this) {
        VolumeChannel.MAIN -> R.string.volume_main
        VolumeChannel.NAVIGATION -> R.string.volume_navigation
        VolumeChannel.TELEPHONE -> R.string.volume_phone
        VolumeChannel.VOICE -> R.string.volume_voice
        VolumeChannel.TRAFFIC -> R.string.volume_traffic
    }
