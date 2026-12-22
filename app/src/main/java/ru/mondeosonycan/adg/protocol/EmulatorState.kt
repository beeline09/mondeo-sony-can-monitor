package ru.mondeosonycan.adg.protocol

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToLong

/** What the cluster is told it is doing right now. */
enum class Mode {
    OFF,
    CD_MP3,
    RADIO,
    AUX,

    /** Reported by the head unit for Bluetooth music; the cluster shows it as the disc changer. */
    BT_MUSIC,
}

data class Mp3State(
    val folderName: String = "",
    val fileName: String = "",
    val albumName: String = "",
    val trackName: String = "",
    val artistName: String = "",
    val tracksCount: Int = 10,
    val trackNumber: Int = 1,
    val isPaused: Boolean = false,
)

enum class RadioBand(val code: Int, val label: String) {
    FM1(0, "FM1"),
    FM2(1, "FM2"),
    FM3(2, "FM3"),
    FM_AST(3, "FM-AST"),
    MW(4, "MW"),
    LW(5, "LW");

    val isFm: Boolean
        get() = this == FM1 || this == FM2 || this == FM3 || this == FM_AST
}

data class RadioState(
    val band: RadioBand = RadioBand.FM1,

    /** MHz in the FM bands: 76.00..108.00 on a 50 kHz grid, and 65.00..76.00 in FM-AST. */
    val frequency: Double = RadioState.MAX_FREQUENCY,

    /** kHz in MW and LW: 153..1620. */
    val frequencyMw: Int = RadioState.MIN_FREQUENCY_MW,

    /** Shown on the RDS line, see [toRdsText]. */
    val rds: String = "",

    /** 1..30. */
    val stationNumber: Int = 1,

    val trafficAnnouncement: Boolean = false,
) {
    companion object {
        const val MIN_FREQUENCY = 65.00
        const val FM_BAND_MIN_FREQUENCY = 76.00
        const val MAX_FREQUENCY = 108.00
        const val MIN_FREQUENCY_MW = 153
        const val MAX_FREQUENCY_MW = 1620
        const val MIN_STATION_NUMBER = 1
        const val MAX_STATION_NUMBER = 30
    }
}

data class NavigationState(
    val started: Boolean = false,

    /** Index of the arrow in [Arrows.all] that is shown on the cluster. */
    val arrow: Int = 0,

    /** Street name or maneuver text, rotated through the RDS line of the cluster. */
    val text: String = "",

    /** Whether the cluster shows [distanceToAction] or [fullDistance]. */
    val showDistanceToAction: Boolean = true,

    /** km, 0..655.35. */
    val distanceToAction: Double = 0.0,

    /** 0..100. */
    val routeProgress: Int = 0,

    /** 0..65535. */
    val fullDistance: Int = 0,
) {
    companion object {
        const val MAX_DISTANCE_TO_ACTION = 655.35
        const val MAX_ROUTE_PROGRESS = 100
        const val MAX_FULL_DISTANCE = 65535
    }
}

/** Levels of the head unit, 0..30. The original app never sent them anywhere, so neither does this one. */
data class VolumesState(
    val main: Int = 0,
    val navigation: Int = 0,
    val telephone: Int = 0,
    val traffic: Int = 0,
    val voice: Int = 0,
) {
    companion object {
        const val MAX_LEVEL = 30
    }
}

/** Everything that is shown on the cluster. Changed through [EmulatorStore], read by the emitters and the UI. */
data class EmulatorState(
    val mode: Mode = Mode.OFF,
    val mp3: Mp3State = Mp3State(),
    val radio: RadioState = RadioState(),
    val navigation: NavigationState = NavigationState(),
    val volumes: VolumesState = VolumesState(),
)

/** Single source of truth for the cluster state. Values outside of the cluster's range are clamped. */
class EmulatorStore {

    private val _state = MutableStateFlow(EmulatorState())
    val state: StateFlow<EmulatorState> = _state.asStateFlow()

    fun setMode(mode: Mode) = _state.update { it.copy(mode = mode) }

    fun updateMp3(transform: (Mp3State) -> Mp3State) =
        _state.update { it.copy(mp3 = transform(it.mp3)) }

    fun setBand(band: RadioBand) = _state.update { it.copy(radio = it.radio.copy(band = band)) }

    /**
     * Sets the FM frequency. As before, 76..108 MHz is only taken on the 50 kHz grid of the cluster,
     * an off-grid value keeps the current frequency. 65..76 MHz is taken as is for FM-AST.
     */
    fun setFrequency(value: Double) {
        if (value.isNaN()) return
        _state.update { state ->
            val frequency = when {
                value < RadioState.MIN_FREQUENCY -> RadioState.MIN_FREQUENCY
                value > RadioState.MAX_FREQUENCY -> RadioState.MAX_FREQUENCY
                value >= RadioState.FM_BAND_MIN_FREQUENCY ->
                    if (isOnFrequencyGrid(value)) value else state.radio.frequency
                else -> value
            }
            state.copy(radio = state.radio.copy(frequency = frequency))
        }
    }

    private fun isOnFrequencyGrid(value: Double) = (value * 100.0).roundToLong() % 5 == 0L

    fun setFrequencyMw(value: Int) = _state.update {
        it.copy(radio = it.radio.copy(frequencyMw = value.coerceIn(RadioState.MIN_FREQUENCY_MW, RadioState.MAX_FREQUENCY_MW)))
    }

    fun setRds(value: String) = _state.update { it.copy(radio = it.radio.copy(rds = value.toRdsText())) }

    fun setStationNumber(value: Int) = _state.update {
        it.copy(radio = it.radio.copy(stationNumber = value.coerceIn(RadioState.MIN_STATION_NUMBER, RadioState.MAX_STATION_NUMBER)))
    }

    fun setTrafficAnnouncement(enabled: Boolean) =
        _state.update { it.copy(radio = it.radio.copy(trafficAnnouncement = enabled)) }

    fun updateNavigation(transform: (NavigationState) -> NavigationState) =
        _state.update { it.copy(navigation = transform(it.navigation)) }

    /** Switches the navigation off; the cluster is told about it by [EmulatorEngine]. */
    fun stopNavigation() = updateNavigation { it.copy(started = false, text = "") }

    fun setRouteProgress(value: Int) = updateNavigation {
        it.copy(routeProgress = value.coerceIn(0, NavigationState.MAX_ROUTE_PROGRESS))
    }

    fun setDistanceToAction(value: Double) {
        if (value.isNaN()) return
        updateNavigation {
            it.copy(distanceToAction = value.coerceIn(0.0, NavigationState.MAX_DISTANCE_TO_ACTION))
        }
    }

    fun setFullDistance(value: Int) = updateNavigation {
        it.copy(fullDistance = value.coerceIn(0, NavigationState.MAX_FULL_DISTANCE))
    }

    fun setVolume(transform: (VolumesState) -> VolumesState) = _state.update {
        val volumes = transform(it.volumes)
        it.copy(volumes = VolumesState(
            main = volumes.main.clampLevel(),
            navigation = volumes.navigation.clampLevel(),
            telephone = volumes.telephone.clampLevel(),
            traffic = volumes.traffic.clampLevel(),
            voice = volumes.voice.clampLevel(),
        ))
    }

    private fun Int.clampLevel() = coerceIn(0, VolumesState.MAX_LEVEL)
}
