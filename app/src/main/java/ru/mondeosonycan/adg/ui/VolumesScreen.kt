package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.VolumesState

/** Levels of the head unit. They are only kept here: the cluster protocol has no frames for them. */
@Composable
fun VolumesScreen(volumes: VolumesState, store: EmulatorStore, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        VolumeSlider(R.string.volume_main, volumes.main) { level -> store.setVolume { it.copy(main = level) } }
        VolumeSlider(R.string.volume_navigation, volumes.navigation) { level -> store.setVolume { it.copy(navigation = level) } }
        VolumeSlider(R.string.volume_traffic, volumes.traffic) { level -> store.setVolume { it.copy(traffic = level) } }
        VolumeSlider(R.string.volume_voice, volumes.voice) { level -> store.setVolume { it.copy(voice = level) } }
        VolumeSlider(R.string.volume_phone, volumes.telephone) { level -> store.setVolume { it.copy(telephone = level) } }
        Text(
            text = stringResource(R.string.volume_note),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun VolumeSlider(label: Int, level: Int, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.volume_value, stringResource(label), level), style = MaterialTheme.typography.bodyMedium)
        // A mark for every level, the slider snaps to them
        TrackingSlider(
            position = level.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = 0f..VolumesState.MAX_LEVEL.toFloat(),
            steps = VolumesState.MAX_LEVEL - 1,
        )
    }
}
