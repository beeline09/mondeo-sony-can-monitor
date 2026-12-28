package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.ClusterMessages
import ru.mondeosonycan.adg.protocol.EmulatorState
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.RadioBand
import ru.mondeosonycan.adg.protocol.RadioState
import ru.mondeosonycan.adg.protocol.RadioStation
import java.util.Locale
import kotlin.math.roundToInt

/** The frequency slider of the original app: 76.00..108.00 MHz in steps of 0.01, or 153..1432 kHz. */
private const val FM_SLIDER_MAX = 3200
private const val MW_SLIDER_MAX = 1279

/** The frequency of a station of the list as the app writes it. */
private fun frequencyText(band: RadioBand, station: RadioStation, patternMhz: String, patternKhz: String): String =
    if (band.isFm) String.format(Locale.US, patternMhz, station.frequency) else String.format(Locale.US, patternKhz, station.frequencyMw)

/** What the cluster shows in the radio mode, and the station list of the band it pulls from the app. */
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
        StationList(state, store)
    }
}

/** The station list of the current band: a name for every station, its frequency to tune to, and the current frequency to add. */
@Composable
private fun StationList(state: EmulatorState, store: EmulatorStore) {
    val band = state.radio.band
    val stations = state.stations[band].orEmpty()
    val patternMhz = stringResource(R.string.radio_frequency_mhz)
    val patternKhz = stringResource(R.string.radio_frequency_khz)
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HorizontalDivider()
        Text(stringResource(R.string.radio_stations, band.label), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.radio_stations_hint, band.label), style = MaterialTheme.typography.bodySmall)
        stations.forEachIndexed { index, station ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                LabeledField(
                    value = station.name,
                    label = R.string.radio_station_name,
                    maxLength = ClusterMessages.STATION_NAME_MAX,
                    modifier = Modifier.weight(1f),
                    onChange = { name -> store.updateStations(band) { list ->
                        list.mapIndexed { other, entry -> if (other == index) entry.copy(name = name) else entry }
                    } },
                )
                TextButton(onClick = { store.tuneTo(band, station) }) {
                    Text(frequencyText(band, station, patternMhz, patternKhz))
                }
                IconButton(onClick = { store.updateStations(band) { list -> list.filterIndexed { other, _ -> other != index } } }) {
                    Icon(
                        painterResource(R.drawable.ic_baseline_remove_circle_outline_24),
                        contentDescription = stringResource(R.string.radio_station_remove),
                    )
                }
            }
        }
        if (stations.size < RadioState.MAX_STATIONS) {
            // The station that plays now is the one to keep: its frequency, and the RDS name if there is one
            val radio = state.radio
            val current = RadioStation(name = radio.rds.take(ClusterMessages.STATION_NAME_MAX), frequency = radio.frequency, frequencyMw = radio.frequencyMw)
            TextButton(onClick = { store.updateStations(band) { it + current } }) {
                Icon(painterResource(R.drawable.ic_baseline_add_24), contentDescription = null)
                Text(stringResource(R.string.radio_station_add), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
