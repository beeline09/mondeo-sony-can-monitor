package ru.mondeosonycan.adg.protocol

/** The ids the cluster speaks to the head unit with (the transmit table of its firmware, docs/ai-agents/cluster-fw/07). */
internal object ClusterIds {
    /** The request of the list of the AUX/USB/Bluetooth module. */
    const val AUX_REQUEST = 0x1FC

    /** The choice of a line in that list: the same frame with the id of the line (on the stand, 2026-12-28; once taken for a phone request). */
    const val AUX_SELECT = 0x1FB
    const val MODULE_7E8 = 0x1FA

    /** SD card: a request of one entry by its index. */
    const val SD_REQUEST = 0x1F9
    const val MODULE_7E0 = 0x1F8

    /** The list of the media screen: a request for it and the selection of an entry. */
    const val LIST = 0x1F3

    /** A request to switch the head unit to a list of another kind. */
    const val SOURCE = 0x1F2

    /** The station list of the radio: the cluster pulls the entries of a bank. */
    const val STATIONS = 0x1F1

    /** The highlighted line of a list, or the entry the user pointed at. */
    const val HIGHLIGHT = 0x1F0
    const val PHONE = 0x1EF
    const val STATIONS_CMD8 = 0x1EE

    /** The channel of the phone module: the cluster sends ISO-TP messages to it, and gets the answers on 0x4C6. */
    const val PHONE_MODULE = 0x4CE

    val all: Set<Int> = setOf(
        AUX_REQUEST, AUX_SELECT, MODULE_7E8, SD_REQUEST, MODULE_7E0,
        LIST, SOURCE, STATIONS, HIGHLIGHT, PHONE, STATIONS_CMD8, PHONE_MODULE,
    )
}

/** What a frame of the cluster means. The formats are in docs/ai-agents/cluster-fw/07 and 13. */
internal sealed interface ClusterEvent {
    val frame: ClusterFrame

    /**
     * The cluster wants the list (code 0x14 in bits 1..5 of byte 0): [first] is the number of the entry
     * it wants to see first and [count] how many entries from it. When the list opens it asks for six
     * entries from the first; when the cursor goes past the entries it has, for one entry with the number
     * of the one the cursor came to. Six from there is what it gets every time.
     */
    data class ListRequest(val listId: Int, val first: Int, val count: Int, override val frame: ClusterFrame) : ClusterEvent

    /** OK on the line of the list with the entry [id]; only the low byte of the id comes back. */
    data class Select(val id: Int, override val frame: ClusterFrame) : ClusterEvent

    /**
     * The highlight moved to the line [index] (1..6, from the first), or the user pointed at the entry
     * [id] while turning the wheel; whichever of the two the frame carries.
     */
    data class Highlight(val index: Int?, val id: Int?, override val frame: ClusterFrame) : ClusterEvent

    /** The station list: [count] entries of the bank [bank], starting with the entry number [index]. */
    data class Stations(val bank: Int, val count: Int, val index: Int, override val frame: ClusterFrame) : ClusterEvent

    /**
     * The cluster asks the head unit to switch to a source or a kind of list of the type [type]. In a request
     * for a kind of list (OK on a line of the list) it stands in bits 0..3 of byte 0: 1 is the view of the
     * chosen entry, 2 the list, 3 the changer; bits 4..5 are a constant there. A request for another source
     * carries it in bits 4..7: 0x0C is navigation, 0x0F the AUX/USB/Bluetooth module, 0x08 the DAB station
     * list. [source] is byte 1, which tells the items of the menu apart: 7 is «Навигация» and «Радио»,
     * which ask with the same frame, 8 the disc and the changer, 0x0B the additional inputs.
     */
    data class Source(val type: Int, val source: Int, override val frame: ClusterFrame) : ClusterEvent {
        companion object {
            /** The source of OK on «Навигация» and on «Радио»: the two items ask with the same frame. */
            const val NAVIGATION_OR_RADIO = 7

            /** The source of the additional inputs: the cluster names the input reached in the menu with the type, OK on it sends nothing more. */
            const val INPUTS = 0x0B
            const val INPUT_LINE_IN = 9
            const val INPUT_USB = 0x0E
            const val INPUT_IPOD = 0x0F
        }
    }

    /**
     * The cluster asks for one of the lists of its menu «Навигация», with the same id as the station
     * list but 0x14 in bits 0..4 of byte 4 (seen on the stand, 2026-12-26). [slot] is 0 for «Люб. пользв.»,
     * 1 for «Фавориты A-Z» and 2 for «Последнее исп.». When the list opens it asks for [rows] names
     * from the number [first]; after that it loads the rest of the list one name at a time, asking
     * with the number of the last name it has, and reads exactly one name after it ([continuation]).
     */
    data class NavListRequest(
        val slot: Int,
        val rows: Int,
        val first: Int,
        val continuation: Boolean,
        override val frame: ClusterFrame,
    ) : ClusterEvent

    /**
     * OK in the menu «Навигация» of the cluster: [action] is 0x40 for a name of a list, and [index] the
     * number of the line it stands on, the first one being 1 (bytes 5 and 6 of the frame; checked on the
     * stand, 2026-12-26); 0x20 for «Дома»; 0 for «Отм.проводн.», the end of the guidance.
     */
    data class NavAction(val action: Int, val index: Int, override val frame: ClusterFrame) : ClusterEvent

    /** A frame of the channel of the phone module; its frames make a message, see `ClusterLink`. */
    data class Phone(override val frame: ClusterFrame) : ClusterEvent

    /**
     * The cluster asks the USB module for a list — the page «AUX - iPod» that opens on the line «iPod» of
     * «Дополнит. входа» (on the stand, 2026-12-28). The frame carries the ask in the layout of 0x1FC: the words
     * [path1] and [path2] (bytes 0…3), the word [path3] (byte 5 and bits 0…1 of byte 4), [count] in bits 2…6 of
     * byte 4 and the number [entry] in bytes 6…7. With [count] = 0 it asks the top of the list —
     * when the page opens, after «влево» and after a choice; with [count] = n it asks for the line n of the list
     * it shows («вправо» on the line): its content is shown as the next list. The words are the module's path from
     * 2E9, zero without it; the answer repeats them and [count], see `ClusterMessages.moduleList`.
     */
    data class ModuleListRequest(
        val entry: Int,
        val path1: Int,
        val path2: Int,
        val path3: Int,
        val count: Int,
        override val frame: ClusterFrame,
    ) : ClusterEvent {
        /** What the answer repeats in bytes 8…9: the third word above the count, as the cluster compares them. */
        val echo: Int get() = path3 shl 5 or (count and 0x1F)
    }

    /** OK on a line of the list of the module: the frame 0x1FB with the [id] the app gave the line in its answer. */
    data class ModuleSelect(val id: Int, override val frame: ClusterFrame) : ClusterEvent

    /** A frame nothing is done for yet; it is still shown in the log. */
    data class Other(override val frame: ClusterFrame) : ClusterEvent
}

/** Byte 3 of the frame 0x1F0 that selects a track; the same code stands in byte 2 of the selecting frame 0x1F3. */
private const val SELECT_OF_TRACK = 0x07

/** The code of the list request in bits 1..5 of byte 0 of the frame 0x1F3. */
private const val CODE_LIST = 0x14

/** The code of the selection: bits 1..5 of byte 0 are zero then. */
private const val CODE_SELECT = 0x00

/** The code of a request for a list of the menu «Навигация»: bits 0..4 of byte 4 of the frame 0x1F1. */
private const val CODE_NAV_LIST = 0x14

internal fun ClusterFrame.decode(): ClusterEvent = when (id) {
    ClusterIds.LIST -> {
        val code = bits(0, 1, 5)
        when (code) {
            CODE_LIST -> ClusterEvent.ListRequest(
                listId = this[1],
                // The number of the first entry wanted: byte 4 and bits 6..7 of byte 5
                first = this[4] shl 2 or bits(5, 6, 7),
                count = bits(2, 3, 7),
                frame = this,
            )
            // The cluster names the line with the value the app gave it: the number of the line plus one
            CODE_SELECT -> ClusterEvent.Select(id = (this[7] - 1).coerceAtLeast(0), frame = this)
            else -> ClusterEvent.Other(this)
        }
    }
    ClusterIds.HIGHLIGHT -> if (this[0] == 0 && this[1] == 0 && this[2] == 0 && this[3] == SELECT_OF_TRACK && word(5, 6) != 0) {
        // OK or RIGHT on a track — a line of type 1: the cluster names it with the value the app gave it, in bytes 5 and 6
        ClusterEvent.Select(id = word(5, 6) - 1, frame = this)
    } else {
        // The builders fill one field and clear the rest: an id in bytes 1..2 or 5..6, or the line in byte 0
        ClusterEvent.Highlight(
            index = bits(0, 0, 3).takeIf { it != 0 } ?: bits(0, 4, 7).takeIf { it != 0 },
            id = word(1, 2).takeIf { it != 0 } ?: word(5, 6).takeIf { it != 0 },
            frame = this,
        )
    }
    ClusterIds.STATIONS -> if (this[2] == 0 && this[3] == 0 && bits(4, 0, 4) == CODE_NAV_LIST) {
        // The number of the list stands in bits 5..7 of byte 4 as the list plus two: the id of its dialog
        ClusterEvent.NavListRequest(
            slot = (bits(4, 5, 7) - 2).coerceIn(0, NavigationState.LIST_COUNT - 1),
            rows = this[5],
            first = this[6],
            continuation = bits(7, 6, 7) == 2,
            frame = this,
        )
    } else {
        ClusterEvent.Stations(bank = bits(2, 5, 7), count = bits(2, 0, 4), index = this[3], frame = this)
    }
    ClusterIds.SOURCE -> if (this[0] == 0x0C && this[1] == 0x0E) {
        ClusterEvent.NavAction(action = this[5], index = this[6], frame = this)
    } else {
        ClusterEvent.Source(type = bits(0, 0, 3).takeIf { it != 0 } ?: bits(0, 4, 7), source = this[1], frame = this)
    }
    ClusterIds.PHONE_MODULE -> ClusterEvent.Phone(this)
    // The list of the USB module: the three words of the ask are zero, and the number of the first entry stands in bytes 6 and 7
    ClusterIds.AUX_REQUEST, ClusterIds.AUX_SELECT -> {
        // The ask of the module's list: the words are read back as (high byte × 257 + low byte), so only values below 256 repeat
        val entry = word(6, 7)
        val path1 = word(0, 1)
        val path2 = word(2, 3)
        val path3 = this[5] or (this[4] and 3 shl 8)
        val count = (this[4] shr 2) and 0x1F
        if (entry != 0 && this[4] and 0x80 == 0 && path1 < 256 && path2 < 256 && path3 < 2048) {
            if (id == ClusterIds.AUX_REQUEST) {
                ClusterEvent.ModuleListRequest(entry, path1, path2, path3, count, this)
            } else {
                ClusterEvent.ModuleSelect(entry, this)
            }
        } else {
            ClusterEvent.Other(this)
        }
    }
    else -> ClusterEvent.Other(this)
}

/** The names of the lists of the menu «Навигация» as the cluster shows them. */
internal fun navListName(slot: Int): String = when (slot) {
    0 -> "Люб. пользв."
    1 -> "Фавориты A-Z"
    else -> "Последнее исп."
}

/** The frame in words, for the log. */
internal fun ClusterEvent.describe(): String = when (this) {
    is ClusterEvent.ListRequest -> "Запрос списка: listId $listId, с записи №${first + 1}, нужно $count"
    is ClusterEvent.Select -> "Выбрана запись id=$id"
    is ClusterEvent.Highlight -> buildString {
        append("Подсветка")
        index?.let { append(": строка $it") }
        id?.let { append(": id $it") }
    }
    is ClusterEvent.Stations -> "Список станций: банк $bank, записей $count с №$index"
    is ClusterEvent.NavListRequest -> if (continuation) {
        "Список навигации «${navListName(slot)}»: ещё одна строка после №$first"
    } else {
        "Список навигации «${navListName(slot)}»: строк $rows с №$first"
    }
    is ClusterEvent.NavAction -> when (action) {
        0x40 -> "OK в меню навигации: строка №$index"
        0x20 -> "OK в меню навигации: «Дома»"
        0x00 -> "OK в меню навигации: «Отм.проводн.»"
        else -> "OK в меню навигации: действие 0x%02X".format(action)
    }
    is ClusterEvent.Source -> when (type) {
        // An input of «Дополнит. входа», named when its line is reached: the cluster itself goes on showing what it showed
        ClusterEvent.Source.INPUT_LINE_IN, ClusterEvent.Source.INPUT_USB, ClusterEvent.Source.INPUT_IPOD ->
            if (source == ClusterEvent.Source.INPUTS) {
                "В меню «Дополнит. входа»: ${when (type) { ClusterEvent.Source.INPUT_LINE_IN -> "Line In"; ClusterEvent.Source.INPUT_USB -> "USB"; else -> "iPod" }}"
            } else {
                "OK в меню: «Устройст. смены CD» — запрос источника «чейнджер»"
            }
        // The line the cursor stands on is not named: the cluster tells it only once the head unit has gone
        // over to that kind of list
        1 -> if (source == 8) "OK в меню: «Компакт-диск»" else "OK в списке: показать выбранную запись (вид трека), затем список"
        // The item of the main menu is told by byte 1: 7 is «Навигация» or «Радио», 8 the disc or the changer
        2 -> if (source == ClusterEvent.Source.NAVIGATION_OR_RADIO) "OK в меню: «Навигация» или «Радио»" else "OK в меню: «Компакт-диск» или «Устр. смены CD»"
        3 -> "Запрос вида списка: чейнджер"
        0x0C -> "Запрос источника: навигация"
        0x0F -> "Запрос источника: AUX / USB / Bluetooth"
        0x08 -> "Запрос источника: список станций DAB"
        else -> "Запрос источника: тип 0x%02X".format(type)
    }
    is ClusterEvent.Phone -> when (frame[0] shr 4) {
        // A message of eight bytes or more: its length stands in the low nibble of byte 0 and in byte 1
        0x1 -> "Телефон: начало сообщения, ${frame.bits(0, 0, 3) shl 8 or frame[1]} байт"
        0x2 -> "Телефон: продолжение, кадр ${frame.bits(0, 0, 3)}"
        // The answer of the cluster to the first frame of a message of ours: `30 <frames a block> <gap>`
        0x3 -> "Телефон: подтверждение потока приборки — можно слать дальше"
        else -> "Телефон: сообщение, ${frame[0]} байт"
    }
    is ClusterEvent.ModuleListRequest -> if (count == 0) "Запрос списка модуля USB: начало" else "Запрос списка модуля USB: строка $count"
    is ClusterEvent.ModuleSelect -> "Выбрана строка модуля USB: id=$id"
    is ClusterEvent.Other -> when (frame.id) {
        ClusterIds.STATIONS_CMD8 -> "Команда 8 списка станций: ${frame.bits(0, 4, 7)}, индекс ${frame[1]}, аргумент ${frame.bits(2, 3, 7)}"
        ClusterIds.SD_REQUEST -> "Запрос SD-карты"
        else -> "Кадр приборки"
    }
}
