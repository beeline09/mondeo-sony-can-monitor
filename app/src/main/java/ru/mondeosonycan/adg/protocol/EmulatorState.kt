package ru.mondeosonycan.adg.protocol

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** What the cluster is told it is doing right now. */
enum class Mode {
    OFF,
    CD_MP3,
    RADIO,
    AUX,

    /** Reported by the head unit for Bluetooth music; the cluster shows it as the disc changer. */
    BT_MUSIC,

    /** The screen "Phone" of the cluster, as a Bluetooth module shows it: the adapter is a raw pipe here, see [Mode.USB]. */
    PHONE,

    /**
     * The screen of a USB, iPod or Bluetooth module. The adapter sends nothing of its own in these two modes (`M5`):
     * the app builds every frame, which is what a head unit of its own would do.
     */
    USB,

    /**
     * The item «Android» of the modded cluster (FordConversPlusMod). The adapter is a raw pipe as in [USB]; the
     * app tells the cluster that the head unit is on — its profile with the frames of the navigation — and nothing of
     * a source, so the cluster stays on the pages of the mod and shows the navigation pane on them as on its own.
     */
    MOD_MENU,
}

/** One line of the phone book of the cluster: the name it shows and the number OK dials. */
data class PhoneEntry(val name: String = "", val number: String = "")

/** One line of a list of calls of the cluster: the number OK dials, and the name it shows in the line when there is one. */
data class PhoneCall(val number: String = "", val name: String = "")

/**
 * The lists of calls of the menu «Телефон» of the cluster, numbered as its requests number them: 1 is
 * «Вход. звон.», 2 «Исх. звон.», 3 «Пропущ. вызовы».
 */
data class CallLists(
    val incoming: List<PhoneCall> = emptyList(),
    val outgoing: List<PhoneCall> = emptyList(),
    val missed: List<PhoneCall> = emptyList(),
) {
    /** The list the cluster asks for with the number [list]; any other number is an empty list. */
    operator fun get(list: Int): List<PhoneCall> = when (list) {
        LIST_INCOMING -> incoming
        LIST_OUTGOING -> outgoing
        LIST_MISSED -> missed
        else -> emptyList()
    }

    companion object {
        const val LIST_INCOMING = 1
        const val LIST_OUTGOING = 2
        const val LIST_MISSED = 3

        /** The name a line of a list of calls shows; the number after it has room for 25. */
        const val NAME_MAX = 18
        const val NUMBER_MAX = 25
    }
}

data class PhoneState(
    val text: String = "",
    val book: List<PhoneEntry> = DEMO_BOOK,
    /** The lists of calls for the items «Пропущ. вызовы», «Вход. звон.» and «Исх. звон.»: the sample ones until the call log of the phone is taken. */
    val calls: CallLists = DEMO_CALLS,
    /** The lists of calls are read from the call log of the phone (it takes the permission to read it); the sample ones otherwise. */
    val callLog: Boolean = false,
    /** OK on a line dials at once (it takes the permission to call); otherwise the dialer of the phone opens with the number. */
    val directDial: Boolean = false,
    /** The number asked for last: «Перезвонить» in the menu of the cluster dials it again. */
    val lastNumber: String = "",
) {
    companion object {
        val DEMO_CALLS = CallLists(
            incoming = listOf(PhoneCall("+79001234567", "Иван Петров"), PhoneCall("+79002345678", "Пётр Сидоров"), PhoneCall("+79003456789", "Анна Смирнова")),
            outgoing = listOf(PhoneCall("+79004567890", "Ольга Кузнецова"), PhoneCall("+79005678901", "Сергей Попов")),
            missed = listOf(PhoneCall("+79006789012", "Мария Иванова"), PhoneCall("+79007890123", "Алексей Смирнов"), PhoneCall("+79008901234", "Екатерина Козлова")),
        )

        /** How many lines of a list of calls go to the cluster: it keeps them as the lines of a page. */
        const val CALLS_MAX = 10

        /**
         * The lines of the book the cluster takes in one message. It asks with the byte 06 and the firmware
         * would take six, but the sixth line is followed by a phantom «Номер неизвест.» on the stand
         * (2026-12-27), and four lines came to «Нет записи» once; five is what it shows cleanly.
         */
        const val BOOK_PAGE = 5

        /** The cluster shows the name in 18 characters of its set; the number after it has room for 25. */
        const val NAME_MAX = 18
        const val NUMBER_MAX = 25

        val DEMO_BOOK = listOf(
            PhoneEntry("Иван Петров", "+79001234567"),
            PhoneEntry("Пётр Сидоров", "+79002345678"),
            PhoneEntry("Анна Смирнова", "+79003456789"),
            PhoneEntry("Ольга Кузнецова", "+79004567890"),
            PhoneEntry("Сергей Попов", "+79005678901"),
        )
    }
}

enum class UsbSource(val label: String) {
    USB("USB"),
    IPOD("iPod"),
    BLUETOOTH("Bluetooth"),
}

data class UsbState(val source: UsbSource = UsbSource.USB, val text: String = "")

/** The source of the page «Music» the state shows: what the mode is, with the changer of the profile and the source of the module. */
val EmulatorState.musicSource: MusicSource
    get() = when (mode) {
        Mode.CD_MP3, Mode.BT_MUSIC -> if (headUnit.changer) MusicSource.CHANGER else MusicSource.CD
        Mode.USB -> if (usb.source == UsbSource.IPOD) MusicSource.IPOD else MusicSource.USB
        Mode.AUX -> MusicSource.LINE_IN
        else -> music
    }

private val MusicSource.usbSource: UsbSource
    get() = if (this == MusicSource.IPOD) UsbSource.IPOD else UsbSource.USB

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

        /** The cluster numbers the lines of a station list with a byte and scrolls them to the tenth. */
        const val MAX_STATIONS = 0xFF
    }
}

/**
 * One line of the station list of a band. The cluster shows [name] in eight characters, or the
 * frequency when there is no name; a tap on the line in the app tunes the radio to the station.
 */
data class RadioStation(
    val name: String = "",

    /** MHz in the FM bands. */
    val frequency: Double = RadioState.MAX_FREQUENCY,

    /** kHz in MW and LW. */
    val frequencyMw: Int = RadioState.MIN_FREQUENCY_MW,
)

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

    /** km with one decimal, 0..6553.5: the line `ND` carries tenths of a kilometer, 0..65535. */
    val fullDistance: Double = 0.0,

    /**
     * The three lists the cluster asks for in its menu «Навигация»: «Люб. пользв.», «Фавориты A-Z»
     * and «Последнее исп.». The names are what the cluster shows; OK on one of them is the request
     * for a route to that name.
     */
    val lists: List<List<String>> = NavigationState.NO_LISTS,

    /** The lists are the sample ones, not the user's own: what the cluster asks for is answered with [DEMO_LISTS]. */
    val demoLists: Boolean = true,

    /** Where «Дома» in the menu «Навигация» of the cluster leads; empty opens the navigator alone. */
    val home: String = "",
) {
    /** The lists the cluster gets: the samples while they stand in for the own ones. */
    val shownLists: List<List<String>> get() = if (demoLists) DEMO_LISTS else lists

    companion object {
        const val MAX_DISTANCE_TO_ACTION = 655.35
        const val MAX_ROUTE_PROGRESS = 100
        const val MAX_FULL_DISTANCE = 6553.5

        /** «Люб. пользв.», «Фавориты A-Z», «Последнее исп.»: the cluster asks for them by their number. */
        const val LIST_COUNT = 3

        /** The cluster numbers the lines with a byte. */
        const val LIST_MAX = 0xFF

        /** The cluster cuts the name of a line at this many characters. */
        const val NAME_MAX = 19

        val NO_LISTS: List<List<String>> = List(LIST_COUNT) { emptyList() }

        /**
         * The sample points, as a navigator of the car would keep them: «Люб. пользв.», «Фавориты A-Z»
         * (by the alphabet, as the title promises) and «Последнее исп.». Later they are to come from the
         * API of a map; for now they only stand in.
         */
        val DEMO_LISTS: List<List<String>> = listOf(
            listOf("Дом", "Работа", "Дача", "Родители", "Магазин", "Школа", "Спортзал", "АЗС"),
            listOf("Аптека", "Банк", "Вокзал", "Гостиница", "Кафе", "Кинотеатр", "Музей", "Парк", "Ресторан", "Стадион", "Театр", "Шиномонтаж"),
            listOf("Красная пл., 1", "Тверская ул., 12", "Ленинский пр., 30", "Парк Горького", "Киевский вокзал", "Внуково, аэропорт"),
        )
    }
}

/**
 * Levels of the head unit, 0..30. They go to the adapter as the frames `VM`, `VN`, `VP`, `VV` and `VT`:
 * the first app sent the levels as ready CAN frames, and in the text protocol no app sent them until now.
 */
/** The channels of the cluster the levels of the head unit go to, in the order their frames go. */
enum class VolumeChannel {
    MAIN,
    NAVIGATION,
    TELEPHONE,
    VOICE,
    TRAFFIC,
}

data class VolumesState(
    val main: Int = 0,
    val navigation: Int = 0,
    val telephone: Int = 0,
    val traffic: Int = 0,
    val voice: Int = 0,
) {
    /** The levels in the order their frames go. */
    fun levels(): List<Int> = listOf(main, navigation, telephone, voice, traffic)

    fun level(channel: VolumeChannel): Int = levels()[channel.ordinal]

    fun withLevel(channel: VolumeChannel, level: Int): VolumesState = when (channel) {
        VolumeChannel.MAIN -> copy(main = level)
        VolumeChannel.NAVIGATION -> copy(navigation = level)
        VolumeChannel.TELEPHONE -> copy(telephone = level)
        VolumeChannel.VOICE -> copy(voice = level)
        VolumeChannel.TRAFFIC -> copy(traffic = level)
    }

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

    /** The station lists, by band. */
    val stations: Map<RadioBand, List<RadioStation>> = emptyMap(),

    val volumes: VolumesState = VolumesState(),
    val headUnit: HeadUnitProfile = HeadUnitProfile(),
    val phone: PhoneState = PhoneState(),
    val usb: UsbState = UsbState(),

    /** The source of music the page «Music» shows on the cluster; the library is the same for all of them. */
    val music: MusicSource = MusicSource.CD,

    /** Whether the main menu of the cluster is asked for, to see what it holds with this head unit. */
    val menuOnCluster: Boolean = false,
)

/** Single source of truth for the cluster state. Values outside of the cluster's range are clamped. */
class EmulatorStore {

    private val _state = MutableStateFlow(EmulatorState())
    val state: StateFlow<EmulatorState> = _state.asStateFlow()

    fun setMode(mode: Mode) = _state.update { it.copy(mode = mode) }

    /**
     * The source of music the page «Music» shows: the cluster is put in the mode of the source at once. The USB
     * and the iPod are one mode with a source of their own; the changer is the disc mode with the changer of the
     * profile, which the page switches itself.
     */
    fun setMusic(source: MusicSource) = _state.update { state ->
        state.copy(
            music = source,
            mode = source.mode,
            usb = if (source == MusicSource.USB || source == MusicSource.IPOD) state.usb.copy(source = source.usbSource) else state.usb,
        )
    }

    /** The page «Music» is selected again: the cluster goes back to the source chosen on it. */
    fun applyMusic() = setMode(state.value.music.mode)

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

    fun setFullDistance(value: Double) {
        if (value.isNaN()) return
        updateNavigation { it.copy(fullDistance = value.coerceIn(0.0, NavigationState.MAX_FULL_DISTANCE)) }
    }

    fun setHome(address: String) = updateNavigation { it.copy(home = address) }

    /** Changes the list number [slot] of the menu «Навигация»: 0 is «Люб. пользв.», 1 «Фавориты A-Z», 2 «Последнее исп.». */
    fun updateNavList(slot: Int, transform: (List<String>) -> List<String>) {
        if (slot !in 0 until NavigationState.LIST_COUNT) return
        updateNavigation { state ->
            state.copy(lists = state.lists.toMutableList().also { it[slot] = transform(it[slot]).take(NavigationState.LIST_MAX) })
        }
    }

    /** The station lists as a whole, as they were kept. */
    fun replaceStations(stations: Map<RadioBand, List<RadioStation>>) = _state.update { it.copy(stations = stations) }

    /** Changes the station list of the [band]. */
    fun updateStations(band: RadioBand, transform: (List<RadioStation>) -> List<RadioStation>) = _state.update { state ->
        state.copy(stations = state.stations + (band to transform(state.stations[band].orEmpty()).take(RadioState.MAX_STATIONS)))
    }

    /** Tunes the radio to the [station]: its frequency, and the band it belongs to. */
    fun tuneTo(band: RadioBand, station: RadioStation) = _state.update { state ->
        val radio = state.radio.copy(band = band)
        state.copy(
            radio = if (band.isFm) {
                radio.copy(frequency = station.frequency.coerceIn(RadioState.MIN_FREQUENCY, RadioState.MAX_FREQUENCY))
            } else {
                radio.copy(frequencyMw = station.frequencyMw.coerceIn(RadioState.MIN_FREQUENCY_MW, RadioState.MAX_FREQUENCY_MW))
            },
        )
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

    /** The head unit the app depicts; the emitters tell the adapter when it changes. */
    fun updateHeadUnit(transform: (HeadUnitProfile) -> HeadUnitProfile) = _state.update { it.copy(headUnit = transform(it.headUnit)) }

    fun updatePhone(transform: (PhoneState) -> PhoneState) = _state.update { it.copy(phone = transform(it.phone)) }

    /** Changes the phone book the cluster shows; it is asked for again the next time «Телеф. книга» is opened. */
    fun updatePhoneBook(transform: (List<PhoneEntry>) -> List<PhoneEntry>) =
        updatePhone { it.copy(book = transform(it.book).take(PhoneState.BOOK_PAGE)) }

    fun updateUsb(transform: (UsbState) -> UsbState) = _state.update { it.copy(usb = transform(it.usb)) }

    /** The level of one [channel], as the device reports it for its stream: the steps of the device spread over the steps of the cluster. */
    fun setDeviceLevel(channel: VolumeChannel, volume: Int, maximum: Int) {
        val level = if (maximum <= 0) 0 else (volume.toDouble() * VolumesState.MAX_LEVEL / maximum).roundToInt()
        setVolume(channel, level)
    }

    fun setVolume(channel: VolumeChannel, level: Int) = setVolume { it.withLevel(channel, level) }

    fun setMenuOnCluster(shown: Boolean) = _state.update { it.copy(menuOnCluster = shown) }

    private fun Int.clampLevel() = coerceIn(0, VolumesState.MAX_LEVEL)
}

/** Whether the adapter is a raw pipe in this mode and every frame comes from the app. */
fun Mode.isRaw(): Boolean = this == Mode.PHONE || this == Mode.USB || this == Mode.MOD_MENU
