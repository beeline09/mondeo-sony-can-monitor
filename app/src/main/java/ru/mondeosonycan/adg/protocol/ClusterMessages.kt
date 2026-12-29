package ru.mondeosonycan.adg.protocol

import java.io.ByteArrayOutputStream
import java.util.Locale

/**
 * One line of a list on the cluster. [id] is its number in the whole list; the value after the name is the
 * number plus one, and it is its low byte that comes back when the cluster selects the line (seen on the
 * stand, 2026-12-27). [type] is 0 for a line the cluster selects — a folder — and 1 for a track.
 */
internal data class ClusterEntry(val id: Int, val name: String, val type: Int = TYPE_FOLDER) {
    init {
        require(type == TYPE_FOLDER || type == TYPE_TRACK) { "the type of a line is 0 or 1, not $type" }
    }

    companion object {
        const val TYPE_FOLDER = 0
        const val TYPE_TRACK = 1
    }
}

/** The messages the app sends to the cluster through the adapter: ISO-TP on 0x4C1, as raw frames. */
internal object ClusterMessages {

    /** The id the head unit talks to the cluster on; the flow control of the cluster comes back on 0x4C9. */
    const val ID = 0x4C1

    /** The id the phone module answers the cluster on; the flow control for its messages on 0x4CE goes there too. */
    const val PHONE_ID = 0x4C6

    /** The id the USB module answers the cluster on; the flow control for its messages comes back on 0x4CF. */
    const val MODULE_ID = 0x4C7

    /** The message type of the module of the additional inputs and the code of its list. */
    private const val TYPE_MODULE = 0x51
    private const val CODE_MODULE_LIST = 0x14

    /** A name of the list of the USB module is cut by the cluster at 21 characters. */
    const val MODULE_NAME_MAX = 21

    /** The message type of the title: it makes the cluster ask for the list of the media page afresh. */
    private const val TYPE_TITLE = 0x40

    /** The message type of the list. */
    private const val TYPE_LIST = 0x37

    /** The message types of the lists of the menu «Навигация» and of the stations of the radio. */
    private const val TYPE_NAV_LIST = 0x35
    private const val TYPE_STATIONS = 0x0A

    /** The name of a station is eight characters on the cluster, as the frame 1E9 carries the RDS name. */
    const val STATION_NAME_MAX = 8

    /** The lines the cluster keeps for one list. */
    const val VISIBLE_MAX = 6

    /** The name of a line is cut by the cluster at 19 characters. */
    const val NAME_MAX = 19

    /**
     * A list is numbered from 0, and the cluster returns the low byte of the number on OK: a list is at
     * most 255 lines long.
     */
    const val LIST_MAX = 0xFF

    /** The list id of the media list of the app; the cluster may know the list under another one, see `ClusterLink`. */
    const val LIST_ID = 0

    private const val FRAME_BYTES = 8

    /** Consecutive frames between the flow controls of the cluster. */
    private const val BLOCK_FRAMES = 8

    private const val FIRST_GAP_MS = 20L
    private const val BLOCK_GAP_MS = 20L
    private const val FRAME_GAP_MS = 10L

    /**
     * The message of a list: [entries] are the lines to show, each with its number in the whole list of
     * [total] lines. The type of every line is 0, as the stock head unit sends its folders, and the value
     * is the number of the line counted from 1.
     */
    fun list(total: Int, entries: List<ClusterEntry>, listId: Int = LIST_ID): ByteArray {
        require(entries.size in 1..VISIBLE_MAX) { "a list carries 1..$VISIBLE_MAX lines, not ${entries.size}" }
        require(total in 1..LIST_MAX) { "a list is at most $LIST_MAX lines long, not $total" }
        require(listId in 0..0xFF) { "the id of a list is a byte, not $listId" }
        val out = ByteArrayOutputStream(4 + entries.size * (2 + NAME_MAX + 6))
        out.write(TYPE_LIST)
        // The cluster takes the list only when this is the id it asked with
        out.write(listId)
        // "Total" in 13 bits and the number of the lines that follow in 5 bits
        val count = (total shl 5) or entries.size
        out.write(count shr 8)
        out.write(count)
        for (entry in entries) {
            require(entry.id in 0 until LIST_MAX) { "the number of a line is below $LIST_MAX, not ${entry.id}" }
            out.write(entry.id shr 8)
            out.write(entry.id)
            // The name ends with a zero; nothing follows the value before the next line
            out.write(ClusterCharset.encode(ClusterCharset.truncate(entry.name, NAME_MAX)))
            out.write(0)
            out.write(entry.type)
            out.write(entry.id + 1 shr 24)
            out.write(entry.id + 1 shr 16)
            out.write(entry.id + 1 shr 8)
            out.write(entry.id + 1)
        }
        return out.toByteArray()
    }

    /**
     * The list of the USB module, the page «AUX - iPod» of the cluster (on the stand, 2026-12-28): [total] is the
     * number of entries in the list shown and [names] the entries that follow, up to six. The cluster takes the
     * answer only when it repeats its ask — the words [path1] and [path2] in bytes 4…7, the third word and the
     * number of the line it asked for as [echo] in bytes 8…9, and the number of the first entry, which is 1, as
     * the number of the first record; it reads how many entries follow in bits 0..4 of byte 12, and with a zero
     * there it shows «Загрузка данных» for good. A record is its number, a word, and the name to a zero byte:
     * the numbers count the lines from 1 — only the first one is checked by the cluster; when a line is chosen,
     * the cluster sends the number of the line in its list and not this number (the frame 0x1FB).
     */
    fun moduleList(total: Int, names: List<String>, path1: Int = 0, path2: Int = 0, echo: Int = 0): ByteArray {
        require(names.size in 1..VISIBLE_MAX) { "the list of the module carries 1..$VISIBLE_MAX names, not ${names.size}" }
        require(total in 1..0xFFFF) { "the cluster counts the entries of the list of the module with a word, not $total" }
        require(path1 in 0..0xFF && path2 in 0..0xFF) { "the words of the ask are repeated as (high byte × 257 + low byte): only values below 256, not $path1 and $path2" }
        require(echo in 0..0xFFFF) { "the echo of the ask is a word, not $echo" }
        val out = ByteArrayOutputStream(14 + names.size * (2 + MODULE_NAME_MAX + 1))
        out.write(TYPE_MODULE)
        out.write(CODE_MODULE_LIST)
        // The list itself — not a state of the module — and the kind 1 of it
        out.write(0x01)
        out.write(0x01)
        // The ask repeated: two words, then the third word above the number of the line
        out.write(0)
        out.write(path1)
        out.write(0)
        out.write(path2)
        out.write(echo shr 8)
        out.write(echo)
        out.write(total shr 8)
        out.write(total)
        out.write(names.size)
        out.write(0)
        names.forEachIndexed { number, name ->
            out.write(0)
            out.write(number + 1)
            out.write(ClusterCharset.encode(ClusterCharset.truncate(name.ifBlank { " " }, MODULE_NAME_MAX)))
            out.write(0)
        }
        return out.toByteArray()
    }

    /**
     * The module's «I am here» without a list: a message of the module the cluster takes for no answer. It still
     * makes the cluster send the request for the list it was holding: after an ask that got no answer the cluster
     * asks nothing more until the module says something (on the stand, 2026-12-28).
     */
    fun moduleAlive(): ByteArray = byteArrayOf(TYPE_MODULE.toByte(), CODE_MODULE_LIST.toByte(), 0, 0, 0, 0, 0)

    /** The kind of a text of the track on the page of the iPod: [MODULE_TEXT_TITLE] is its name, [MODULE_TEXT_ARTIST] the artist. */
    const val MODULE_TEXT_TITLE = 0x46
    const val MODULE_TEXT_ARTIST = 0x42

    /** The page of the iPod reads its two lines from the texts of the slot 0x14 of the module (0x4000A921 and 0x4000AA39 of the firmware). */
    private const val MODULE_TEXT_SLOT = 0x14

    /** The cluster keeps twenty characters of such a text. */
    private const val MODULE_TEXT_MAX = 20

    /**
     * A text of the track for the page of the iPod («AUX - iPod», on the stand, 2026-12-29): `<kind> 14 01 01 <text>` to a
     * zero byte, a message of the module. The page shows the name over the number of the track and the artist under it
     * when the state of the module is 5 ([Frames.ipodState]); it forgets both texts whenever the number of the track
     * in 2E9 or their count in 2E8 changes, so they follow those frames.
     */
    fun moduleText(kind: Int, text: String): ByteArray =
        byteArrayOf(kind.toByte(), MODULE_TEXT_SLOT.toByte(), 0x01, 0x01) + ClusterCharset.encode(ClusterCharset.truncate(text.toConversText(), MODULE_TEXT_MAX)) + byteArrayOf(0)

    /**
     * A list of the menu «Навигация» of the cluster: [total] is the number of the names in the whole
     * list, [slot] the list (0 is «Люб. пользв.», 1 «Фавориты A-Z», 2 «Последнее исп.»), and the
     * [entries] are the names that follow, each with its number counted from 1. The cluster loads
     * a list six names at a time when it opens and one name at a time after that, see `ClusterLink`.
     */
    fun navList(total: Int, slot: Int, entries: List<ClusterEntry>): ByteArray {
        require(total in 1..0xFF) { "the cluster numbers the names of a list with a byte, not $total names" }
        require(slot in 0 until NavigationState.LIST_COUNT) { "there are ${NavigationState.LIST_COUNT} lists, not the number $slot" }
        require(entries.isNotEmpty()) { "a list carries at least one name" }
        val out = ByteArrayOutputStream(4 + entries.size * (1 + NAME_MAX + 1))
        out.write(TYPE_NAV_LIST)
        out.write(total)
        // The cluster knows the list as its number plus two: the id of its dialog
        out.write(slot + 2)
        out.write(entries.size)
        for (entry in entries) {
            require(entry.id in 1..0xFF) { "the number of a name is 1..255, not ${entry.id}" }
            out.write(entry.id)
            out.write(ClusterCharset.encode(ClusterCharset.truncate(entry.name, NAME_MAX)))
            out.write(0)
        }
        return out.toByteArray()
    }

    /**
     * The station list of the bank number [bank] (1 is FM1, 2 FM2, 3 FM3, 4 FM-AST, 5 LW, 6 MW): the
     * [entries] with their numbers from 1 and eight characters of the name each, spaces to the end.
     * The cluster asks for the bank of the band that plays (on the stand, 2026-12-26: six lines from
     * the first, then the lines 7…10 one at a time) and shows what it gets on the page «Радио - FM1»
     * and the like; it does that only while the function of the radio in 1E6 has its bit 2 set, which
     * the adapter sends since the same day.
     */
    fun stations(bank: Int, entries: List<ClusterEntry>): ByteArray {
        require(bank in 0..7) { "the bank of a station list is three bits, not $bank" }
        require(entries.isNotEmpty()) { "a station list carries at least one line" }
        val out = ByteArrayOutputStream(2 + entries.size * (1 + STATION_NAME_MAX))
        out.write(TYPE_STATIONS)
        out.write(bank shl 5 or STATION_LIST)
        for (entry in entries) {
            require(entry.id in 1..0xFF) { "the number of a station is 1..255, not ${entry.id}" }
            val name = ClusterCharset.encode(ClusterCharset.truncate(entry.name, STATION_NAME_MAX)).map { it.toInt() }.take(STATION_NAME_MAX)
            out.write(entry.id)
            name.forEach(out::write)
            repeat(STATION_NAME_MAX - name.size) { out.write(' '.code) }
        }
        return out.toByteArray()
    }

    /** What the second byte of the station list carries in bits 0..4 with the bank: ten, as the stock Sony sends it. */
    private const val STATION_LIST = 0x0A

    /**
     * The message that tells the cluster the list of the media page is another one now: the cluster drops
     * what it had and asks for the list with the id it finds here.
     *
     * The bytes behind the id are the ids of the lists above this one, the top one first: the cluster keeps
     * them as a stack of levels. «Назад» in the list takes one off the top and asks for that list — the
     * folder above, then the one above it…; the last one, the top, is shown as a plain page, where «назад»
     * leaves for the main menu. Without any bytes behind the id the list is the top one from the start
     * (on the stand, 2026-12-28). This is how the folders are walked from the keys of the cluster: the app
     * holds the tree, the cluster only asks for lists.
     */
    fun title(listId: Int = LIST_ID, above: List<Int> = emptyList()): ByteArray {
        require(listId in 0..0xFF) { "the id of a list is a byte, not $listId" }
        require(above.all { it in 0..0xFF }) { "the id of a list is a byte, not $above" }
        val out = ByteArrayOutputStream(2 + above.size)
        out.write(TYPE_TITLE)
        // The cluster asks with the id it finds here, and takes the list only with the id it asked with
        out.write(listId)
        above.forEach(out::write)
        return out.toByteArray()
    }

    /** The message in ISO-TP frames of eight bytes: one frame for up to seven bytes, a first frame and numbered ones after it. */
    fun isotp(message: ByteArray): List<ByteArray> {
        require(message.size in 1..0xFFF) { "a message is 1..4095 bytes long, not ${message.size}" }
        if (message.size <= 7) return listOf(frame(message.size, message, 1))
        val frames = ArrayList<ByteArray>(1 + (message.size - 6 + 6) / 7)
        frames += frame(0x1000 or message.size, message, 2, 6)
        var position = 6
        var number = 1
        while (position < message.size) {
            frames += frame(0x20 or number, message.copyOfRange(position, minOf(position + 7, message.size)), 1)
            number = (number + 1) and 0xF
            position += 7
        }
        return frames
    }

    /** One frame: the header, then [length] bytes of the data, zeros to the end. */
    private fun frame(header: Int, data: ByteArray, headerLength: Int, length: Int = data.size): ByteArray {
        val out = ByteArray(FRAME_BYTES)
        if (headerLength == 2) {
            out[0] = (header shr 8).toByte()
            out[1] = header.toByte()
        } else {
            out[0] = header.toByte()
        }
        data.copyInto(out, headerLength, 0, length)
        return out
    }

    /** The message types of the phone module: the book with its lines, and the notice that ends the loading page. */
    private const val TYPE_PHONE_BOOK = 0x24
    private const val PHONE_BOOK_READY = 0x20

    /**
     * The phone book the module sends on 0x4C6 when the cluster opens «Телеф. книга»: [entries] with their
     * numbers from 1. A line is its four-byte number, the name and the number, each ended with a zero. The
     * cluster shows the name, 18 characters of its set at the very most, and a general icon; the first byte
     * of the number is 1, the value the module of the stand sends (2026-12-27; what it means is not known).
     * The cluster takes at most [PhoneState.BOOK_PAGE] lines.
     */
    fun phoneBook(entries: List<PhoneEntry>): ByteArray {
        require(entries.size in 1..PhoneState.BOOK_PAGE) { "the book carries 1..${PhoneState.BOOK_PAGE} lines, not ${entries.size}" }
        val out = ByteArrayOutputStream(4 + entries.size * (4 + PhoneState.NAME_MAX + PhoneState.NUMBER_MAX + 2))
        out.write(TYPE_PHONE_BOOK)
        out.write(entries.size)
        // The kind of the list: the cluster keeps a book only of kind 1
        out.write(1)
        out.write(entries.size)
        entries.forEachIndexed { index, entry ->
            out.write(1)
            out.write(0)
            out.write(0)
            out.write(index + 1)
            out.write(ClusterCharset.encode(ClusterCharset.truncate(entry.name, PhoneState.NAME_MAX)))
            out.write(0)
            out.write(ClusterCharset.encode(ClusterCharset.truncate(entry.number, PhoneState.NUMBER_MAX)))
            out.write(0)
        }
        return out.toByteArray()
    }

    /**
     * The notice of the module that ends the page «Загрузка данных» of the book: without it the cluster
     * keeps loading although it has the lines (seen on the stand, 2026-12-27).
     */
    fun phoneBookReady(): ByteArray = byteArrayOf(TYPE_PHONE_BOOK.toByte(), PHONE_BOOK_READY.toByte())

    /** The message type of the lists of calls: a line of the list and the end of it. */
    private const val TYPE_PHONE_CALL = 0x5A
    private const val PHONE_CALL_LINE = 0x01
    private const val PHONE_CALLS_END = 0x30

    /**
     * One line of a list of calls of the menu «Телефон»: `5A 01 00 <list − 1> 00 <number>\0<text>\0`. The
     * cluster dials the first string and shows the second, 18 characters of its set at the very most; the
     * low bits of the fourth byte name the list, as the request of the cluster numbered it, and a line of
     * another list is dropped. The lines go one message each, all of them before the notice: the lines that
     * come after it are not shown (on the stand, 2026-12-27).
     */
    fun phoneCall(list: Int, call: PhoneCall): ByteArray {
        require(list in 1..3) { "the cluster numbers its lists of calls 1…3, not $list" }
        val out = ByteArrayOutputStream(5 + CallLists.NUMBER_MAX + CallLists.NAME_MAX + 2)
        out.write(TYPE_PHONE_CALL)
        out.write(PHONE_CALL_LINE)
        out.write(0)
        out.write(list - 1)
        out.write(0)
        out.write(ClusterCharset.encode(ClusterCharset.truncate(call.number, CallLists.NUMBER_MAX)))
        out.write(0)
        out.write(ClusterCharset.encode(ClusterCharset.truncate(call.name, CallLists.NAME_MAX)))
        out.write(0)
        return out.toByteArray()
    }

    /** The end of a list of calls: the answer to the cluster asking for a line behind the last one; it asks again otherwise. */
    fun phoneCallsEnd(): ByteArray = byteArrayOf(TYPE_PHONE_CALL.toByte(), PHONE_CALLS_END.toByte())

    /** The command of the adapter that sends the frame onto the bus of the car: `T<id> <8 bytes>`. */
    fun frameCommand(id: Int, frame: ByteArray): String {
        require(frame.size == FRAME_BYTES) { "a frame on the bus is 8 bytes long, not ${frame.size}" }
        return "T%03X %s".format(Locale.US, id, hexOf(frame))
    }

    /** The message as the commands that carry it to the cluster, in their order. */
    fun commands(message: ByteArray, id: Int = ID): List<String> = isotp(message).map { frameCommand(id, it) }

    /**
     * How long to wait after the command [index] of the message before the next one goes out, in
     * milliseconds. The cluster answers a first frame with its flow control (`30 08 28`: blocks of
     * eight frames) two milliseconds later, and after every eight consecutive frames with another one.
     * Its receiver (the ISO-TP task of its firmware) drops the message unless the next frame comes
     * within five ticks of a flow control, some fifty milliseconds, and within eight ticks, some
     * eighty, of the frame before; the gaps it asks for itself are not enforced. A consecutive frame
     * that comes before the flow control was sent is dropped too. So the frames follow one another
     * quickly and give the flow control time to be sent: on the stand, 2026-12-26, gaps of 50 and 60 ms
     * between the frames lost every second answer and the Sony's 47 and 150 ms every one. The messages
     * of the phone channel go their own way, see `ClusterLink.transmit`: there every block waits for
     * the flow control of the cluster.
     */
    fun delayAfter(index: Int, message: ByteArray): Long = when {
        message.size <= 7 || index == isotp(message).lastIndex -> 0L
        index == 0 -> FIRST_GAP_MS
        index % BLOCK_FRAMES == 0 -> BLOCK_GAP_MS
        else -> FRAME_GAP_MS
    }
}
