package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.RadioState
import java.util.Locale
import kotlin.math.roundToInt

/** The frequency slider of the original app: 76.00..108.00 MHz in steps of 0.01, or 153..1432 kHz. */
private const val FM_SLIDER_MAX = 3200
private const val MW_SLIDER_MAX = 1279

/** What the cluster shows in the radio mode. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioScreen(state: EmulatorState, store: EmulatorStore, modifier: Modifier = Modifier) {
    val radio = state.radio
    val isFm = radio.band.isFm
    val frequencyPosition = if (isFm) {
        (radio.frequency * 100 - RadioState.FM_BAND_MIN_FREQUENCY * 100).roundToInt().coerceIn(0, FM_SLIDER_MAX)
    } else {
        (radio.frequencyMw - RadioState.MIN_FREQUENCY_MW).coerceIn(0, MW_SLIDER_MAX)
    }
    val frequencyText = if (isFm) {
        String.format(Locale.US, stringResource(R.string.radio_frequency_mhz), radio.frequency)
    } else {
        String.format(Locale.US, stringResource(R.string.radio_frequency_khz), radio.frequencyMw)
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            RadioBand.entries.forEachIndexed { index, band ->
                SegmentedButton(
                    selected = radio.band == band,
                    onClick = { store.setBand(band) },
                    shape = SegmentedButtonDefaults.itemShape(index, RadioBand.entries.size),
                ) {
                    Text(band.label, maxLines = 1)
                }
            }
        }
        // The stepper takes a larger share: its field is what is left of its share after the buttons
        ItemRows(maxPerRow = 3, minItemWidth = 230.dp, items = listOf(
            item("rds") { LabeledField(radio.rds, R.string.radio_rds, maxLength = 8, Modifier.weight(1.2f)) { store.setRds(it) } },
            item("frequency") {
                OutlinedTextField(
                    value = frequencyText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.radio_frequency)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            },
            item("station") { NumberStepper(radio.stationNumber, R.string.radio_station_number, Modifier.weight(1.2f)) { store.setStationNumber(it) } },
        ))
        // The frequency itself decides whether the position is any good: FM only takes the 50 kHz grid
        TrackingSlider(
            position = frequencyPosition.toFloat(),
            onValueChange = { position ->
                val progress = position.toInt()
                if (isFm) {
                    store.setFrequency((RadioState.FM_BAND_MIN_FREQUENCY * 100 + progress) / 100.0)
                } else {
                    store.setFrequencyMw(RadioState.MIN_FREQUENCY_MW + progress)
                }
            },
            valueRange = 0f..(if (isFm) FM_SLIDER_MAX else MW_SLIDER_MAX).toFloat(),
        )
        LabeledSwitch(R.string.radio_traffic_announcement, radio.trafficAnnouncement) { store.setTrafficAnnouncement(it) }
    }
}
