package ru.mondeosonycan.adg.transport

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

/** What the adapter told about itself in HELLO; known from the first frame of protocol v2 it answered. */
data class AdapterHello(
    val protocol: Int,
    val firmware: String,
    val uptimeSeconds: Long,
    val mode: Int,
    val cyclicFrames: Int,
    val capabilities: Int,
) {
    /** The adapter answers the flow control of the cluster on its own messages itself. */
    val confirmsFlow: Boolean get() = capabilities and CAP_FLOW != 0

    companion object {
        const val CAP_MESSAGES = 0x0001
        const val CAP_FLOW = 0x0002
    }
}

/** What the adapter reports besides the frames of the cluster; the console of the app shows it. */
sealed interface AdapterEvent {
    data class Hello(val hello: AdapterHello) : AdapterEvent
    data class Ack(val sequence: Int, val status: Int, val detail: Int) : AdapterEvent
    data class TxResult(val sequence: Int, val status: Int, val id: Int) : AdapterEvent
    data class Info(val code: Int, val a: Int, val b: Int) : AdapterEvent
}

/**
 * The wire between the app and the adapter: protocol v2 only (`link_v2.c` of the firmware) — frames
 * `0x00 <COBS> 0x00` with a CRC, a number on every command and its ACK, the frames of the cluster and its
 * whole messages as events, and a message to the cluster as one command, which the adapter cuts into
 * ISO-TP frames itself, waits for the flow control of the cluster and paces.
 *
 * Inside the app a command is still a short line — it is what the console shows and what the rest of the
 * code writes; [encode] turns it into its frame:
 *
 * | line of the app                     | command to the adapter                                      |
 * |-------------------------------------|-------------------------------------------------------------|
 * | `M<n>`                              | SET_MODE                                                    |
 * | `P<id> <period> <bytes>`, `P<id> 0` | SET_FRAME, CLEAR_FRAME                                      |
 * | `Q<id>`, `Q<id> 0`                  | MUTE                                                        |
 * | `T<id> <bytes>`                     | SEND_FRAME                                                  |
 * | `A<addr>=<value>`                   | ASBUILT                                                     |
 * | `SM <id> <flags> <hex…>`            | SEND_MSG: the whole message at once                         |
 * | `RM RC RT RF… RR`, `CN CC CT…`, `NE…`, `V…` | MODE_CMD: the state of the adapter's own modes — radio, MP3, navigation, volumes |
 *
 * A line that is none of these is no command: it is not sent. The adapter of an older firmware, the one
 * with the text protocol, answers no HELLO; [hello] stays null and the connection is shown as «протокол
 * не поддерживается».
 *
 * | frame from the adapter              | what the app gets                                           |
 * |-------------------------------------|-------------------------------------------------------------|
 * | CLUSTER_FRAME                       | the line `CH <id> <bytes>`                                  |
 * | CLUSTER_MSG                         | the line `MSG <id> <hex…>`                                  |
 * | ACK, TX_RESULT, EVENT, HELLO        | [AdapterEvent]s, for the console                            |
 */
internal class AdapterWire(
    private val onLine: (String) -> Unit,
    /** What goes to the console of the app: the result of a message, an error, an event of the adapter. */
    private val onEvent: (AdapterEvent) -> Unit = { event ->
        when (event) {
            is AdapterEvent.TxResult -> onLine("TR %d %d %03X".format(Locale.US, event.sequence, event.status, event.id))
            is AdapterEvent.Info -> onLine("EV %d %d %d".format(Locale.US, event.code, event.a, event.b))
            // A command that was not taken; the ones that were are the rule and would flood the console
            is AdapterEvent.Ack -> if (event.status != STATUS_OK) onLine("ACK %d %d %d".format(Locale.US, event.sequence, event.status, event.detail))
            is AdapterEvent.Hello -> {}
        }
    },
) {

    private val said = MutableStateFlow<AdapterHello?>(null)

    /** The last HELLO of the adapter; null until it answered — an adapter of the text protocol never does. */
    val hello: StateFlow<AdapterHello?> = said.asStateFlow()

    private val isV2: Boolean get() = said.value != null

    // The decoder of the frames: the frame without its COBS codes, and where the decoder is in a block
    private val frame = ByteArray(FRAME_MAX)
    private var frameLength = 0
    private var code = 0
    private var run = 0
    private var zeroPending = false
    private var overflow = false

    /** Counts the commands of one link: the adapter names it in the ACK. */
    private var sequence = 0
    private var keepAlive: Job? = null

    /** Called from the reading thread, also by several chunks at once. */
    @Synchronized
    fun feed(data: ByteArray, length: Int = data.size) {
        for (i in 0 until length) {
            val byte = data[i].toInt() and 0xFF
            if (byte == 0) {
                if (frameLength != 0 && !overflow) decode(frameLength)
                frameLength = 0
                code = 0
                run = 0
                zeroPending = false
                overflow = false
                continue
            }
            if (run == 0) {
                if (zeroPending) put(0)
                code = byte
                run = byte - 1
                zeroPending = byte != 0xFF
                continue
            }
            put(byte)
            run--
        }
    }

    private fun put(byte: Int) {
        if (frameLength < frame.size) {
            frame[frameLength++] = byte.toByte()
        } else {
            // Longer than any frame of the protocol: the rest is dropped, and the frame with it
            overflow = true
        }
    }

    /** One frame between two delimiters. Returns whether it was a frame of the protocol at all. */
    private fun decode(length: Int): Boolean {
        val payloadLength = (frame[2].toInt() and 0xFF) or ((frame[3].toInt() and 0xFF) shl 8)
        if (payloadLength + 6 != length) return false
        val crc = Crc16.of(frame, 0, length - 2)
        if (crc != ((frame[length - 2].toInt() and 0xFF) or ((frame[length - 1].toInt() and 0xFF) shl 8))) return false
        val type = frame[0].toInt() and 0xFF
        // The second byte of a frame from the adapter counts its events; the command an answer belongs to is
        // named in the payload — the first byte of it
        val size = length - 6
        fun byte(at: Int) = frame[at].toInt() and 0xFF
        when (type) {
            TYPE_HELLO -> if (size >= 14) {
                val hello = AdapterHello(
                    protocol = byte(4),
                    firmware = String(frame, 5, 5, Charsets.ISO_8859_1),
                    uptimeSeconds = word(10).toLong(),
                    mode = byte(14),
                    cyclicFrames = byte(15),
                    capabilities = word(16),
                )
                said.value = hello
                onEvent(AdapterEvent.Hello(hello))
            }
            TYPE_ACK -> if (size >= 3) onEvent(AdapterEvent.Ack(byte(4), byte(5), byte(6)))
            TYPE_CLUSTER_FRAME -> if (size >= 15) {
                val count = byte(10)
                onLine("CH %03X %s".format(Locale.US, word(8), hex(11, count.coerceIn(0, 8))))
            }
            TYPE_CLUSTER_MSG -> if (size >= 8) {
                val count = word(10)
                onLine("MSG %03X %s".format(Locale.US, word(8), hex(12, count.coerceIn(0, size - 8))))
            }
            TYPE_TX_RESULT -> if (size >= 4) onEvent(AdapterEvent.TxResult(byte(4), byte(5), word(6)))
            TYPE_EVENT -> if (size >= 5) onEvent(AdapterEvent.Info(byte(4), word(5), word(7)))
            // A key of the head unit: `KEY <code> <1 pressed | 0 released>`, see HeadUnitKeys
            TYPE_KEY -> if (size >= 2) onLine("KEY %d %d".format(Locale.US, byte(4), byte(5)))
            TYPE_PONG -> {}
            else -> onEvent(AdapterEvent.Info(TYPE_UNKNOWN, type, 0))
        }
        return true
    }

    /** Two bytes of the frame, least significant first. */
    private fun word(at: Int): Int = (frame[at].toInt() and 0xFF) or ((frame[at + 1].toInt() and 0xFF) shl 8)

    private fun hex(from: Int, count: Int): String = (0 until count).joinToString(" ") { "%02X".format(Locale.US, frame[from + it].toInt() and 0xFF) }

    /**
     * Asks the adapter with HELLO and waits for the answer a moment: an adapter of protocol v2 answers
     * in milliseconds over any line. HELLO is asked again every [KEEP_ALIVE_MS]: the answer tells the
     * uptime of the adapter, and an uptime that went backwards means the adapter was reset, see [wasReset];
     * an adapter that has not answered yet is asked further — it may be still starting.
     */
    suspend fun start(scope: CoroutineScope, write: suspend (ByteArray) -> Unit) {
        reset()
        write(build(REQ_HELLO, APP_NAME))
        withTimeoutOrNull(HELLO_TIMEOUT_MS) { said.first { it != null } }
        keepAlive = scope.launch {
            while (true) {
                delay(KEEP_ALIVE_MS)
                write(build(REQ_HELLO, APP_NAME))
            }
        }
    }

    /** The link is closed or opened anew: nothing is known about the adapter until it answers again. */
    @Synchronized
    fun reset() {
        keepAlive?.cancel()
        keepAlive = null
        said.value = null
        frameLength = 0
        code = 0
        run = 0
        zeroPending = false
        overflow = false
    }

    /** The bytes for one line of the app on the wire, and the number of the command (-1 when nothing goes: no command). */
    class Encoded(val bytes: ByteArray, val sequence: Int)

    /**
     * One line of the app on the wire: its frame of v2. A line that is no command is not sent — the bytes
     * are empty and the number -1.
     */
    @Synchronized
    fun encode(line: String): Encoded {
        val text = line.trim()
        val frame = command(text) ?: return Encoded(ByteArray(0), -1)
        return Encoded(frame, sequence)
    }

    /** The line of the app as a command of v2; null for a line that is no command. */
    private fun command(line: String): ByteArray? {
        val words = line.split(' ')
        val head = words[0]
        return when {
            // `SM <id> <flags> <hex…>`: a message to the cluster as a whole
            head == "SM" && words.size >= 4 -> {
                val id = words[1].toIntOrNull(16) ?: return null
                val flags = words[2].toIntOrNull() ?: return null
                val message = bytesOf(words.subList(3, words.size).joinToString(" "))
                if (message.isEmpty() || message.size > PAYLOAD_MAX - 3) return null
                build(REQ_SEND_MSG, pair(id) + byteArrayOf(flags.toByte()) + message)
            }
            // `M<n>`
            head.length == 2 && head[0] == 'M' && head[1] in '0'..'5' -> build(REQ_SET_MODE, byteArrayOf((head[1] - '0').toByte()))
            // `A<addr>=<value>`
            words.size == 1 && head.length in 6..8 && head[0] == 'A' && head[4] == '=' -> {
                val address = head.substring(1, 4).toIntOrNull(16) ?: return null
                val value = head.substring(5).toIntOrNull()?.takeIf { it in 0..0xFF } ?: return null
                build(REQ_ASBUILT, pair(address) + byteArrayOf(value.toByte()))
            }
            // `P<id> 0` and `P<id> <period> <8 bytes>`
            head.length == 4 && head[0] == 'P' -> {
                val id = head.substring(1).toIntOrNull(16) ?: return null
                if (words.size == 2 && words[1] == "0") return build(REQ_CLEAR_FRAME, pair(id))
                if (words.size != 10) return null
                val period = words[1].toIntOrNull() ?: return null
                val bytes = bytesOf(words.subList(2, 10).joinToString(" "))
                if (bytes.size != 8) return null
                build(REQ_SET_FRAME, pair(id) + pair(period) + bytes)
            }
            // `Q<id>` and `Q<id> 0`
            head.length == 4 && head[0] == 'Q' -> {
                val id = head.substring(1).toIntOrNull(16) ?: return null
                val muted = !(words.size == 2 && words[1] == "0")
                if (!muted && words.size != 2) return null
                build(REQ_MUTE, pair(id) + byteArrayOf(if (muted) 1 else 0))
            }
            // `T<id> <bytes>`
            head.length == 4 && head[0] == 'T' -> {
                val id = head.substring(1).toIntOrNull(16) ?: return null
                val bytes = bytesOf(words.subList(1, words.size).joinToString(" "))
                if (bytes.isEmpty() || bytes.size > 8) return null
                build(REQ_SEND_FRAME, pair(id) + byteArrayOf(bytes.size.toByte()) + bytes)
            }
            // The state of the adapter's own modes: `R…` the radio, `C…` MP3, `N…` navigation, `V…` the volumes
            // (Frames.kt writes them); the kind of a command is its first letters, the rest is a number or a text
            head.length >= 2 && head[0] in "RCNV" && words.size == 1 -> modeCommand(head)
            // `CT<P|F|T|A|B><text>` is one tag text, and the text has spaces of its own: the whole line is the command.
            // Until 2026-12-29 such a line was cut at its first space and dropped, so only one-word tags reached the cluster
            head.length >= 3 && head.startsWith("CT") && head[2] in TAG_KINDS -> modeCommand(line)
            // `RR <text>` and `NT <text>` from the console: the text behind the kind, without the separating space
            (head == "RR" || head == "NT") && words.size >= 2 -> modeCommand(head + line.substring(head.length).trimStart())
            else -> null
        }
    }

    /**
     * `R…`, `C…`, `N…` and `V…` of the app as MODE_CMD: the kind of the command, then its argument — a number
     * (a number with a point counts as the firmware counts it: `101.4` in hundredths is 10140) or a text in UTF-8.
     * Null when the argument is missing or is no number.
     */
    private fun modeCommand(line: String): ByteArray? {
        val kind = line.substring(0, 2)
        val rest = line.substring(2)
        fun command(vararg payload: Int) = build(REQ_MODE_CMD, payload.map { it.toByte() }.toByteArray())
        fun word(code: Int, value: Int?) = value?.let { command(code, it and 0xFF, it shr 8) }
        fun one(code: Int, value: Int?) = value?.let { command(code, it) }
        fun text(): ByteArray? = rest.toByteArray(Charsets.UTF_8).takeIf { it.size <= TEXT_MAX }
        fun withText(code: Int, text: ByteArray) = build(REQ_MODE_CMD, byteArrayOf(code.toByte()) + text)
        return when (kind) {
            "RM" -> one(MC_RADIO_BAND, number(rest))
            "RT" -> one(MC_RADIO_TA, number(rest))
            "RC" -> word(MC_RADIO_STATION, number(rest))
            "RF" -> when (rest.firstOrNull()) {
                'F' -> word(MC_RADIO_FM, number(rest.drop(1), 2))
                'A' -> word(MC_RADIO_AM, number(rest.drop(1)))
                else -> null
            }
            "RR" -> text()?.let { withText(MC_RADIO_RDS, it) }
            "CN" -> word(MC_MP3_TRACK, number(rest))
            "CC" -> word(MC_MP3_TRACKS, number(rest))
            "CT" -> when {
                // `CTC` clears the tags; `CT<P|F|T|A|B><text>` is one tag text
                rest == "C" -> command(MC_MP3_TAGS_CLEAR)
                rest.length >= 2 && rest[0] in TAG_KINDS -> rest.substring(1).toByteArray(Charsets.UTF_8).takeIf { it.size <= TAG_MAX }
                    ?.let { withText(MC_MP3_TEXT, byteArrayOf(TAG_KINDS.indexOf(rest[0]).toByte()) + it) }
                else -> null
            }
            "NE" -> one(MC_NAV_ENABLED, number(rest))
            "NM" -> one(MC_NAV_MODE, number(rest))
            "NB" -> word(MC_NAV_DISTANCE, number(rest, 2))
            "ND" -> word(MC_NAV_FULL, number(rest, 1))
            "NP" -> one(MC_NAV_PROGRESS, number(rest))
            "NA" -> one(MC_NAV_ARROW, number(rest))
            "NT" -> text()?.let { withText(MC_NAV_TEXT, it) }
            "VM", "VN", "VP", "VV", "VT" -> one(MC_VOLUME_MAIN + "MNPVT".indexOf(line[1]), number(rest))
            else -> null
        }
    }

    /**
     * A non-negative number, with a point counted as the firmware's readNumber did: [decimals] digits behind the
     * point, the missing ones zeros and the extra ones ignored (`101.4` with two is 10140, `1.2` with two is 120).
     * Null when it is no number.
     */
    private fun number(text: String, decimals: Int = 0): Int? {
        val whole = text.substringBefore('.')
        val fraction = text.substringAfter('.', "")
        if (whole.isEmpty() || !whole.all { it in '0'..'9' } || !fraction.all { it in '0'..'9' }) return null
        return (whole + fraction.take(decimals).padEnd(decimals, '0')).toIntOrNull()
    }

    /** A frame of the app: a new number on every command, so that its ACK is told from the others. */
    @Synchronized
    private fun build(type: Int, payload: ByteArray): ByteArray {
        sequence = (sequence + 1) and 0xFF
        val body = byteArrayOf(type.toByte(), sequence.toByte(), payload.size.toByte(), (payload.size shr 8).toByte()) + payload
        val crc = Crc16.of(body, 0, body.size)
        val all = body + byteArrayOf(crc.toByte(), (crc shr 8).toByte())
        // COBS: the code of a block stands before its data and tells how many bytes follow until the zero it replaces
        val out = ByteArray(all.size + all.size / 254 + 3)
        var at = 0
        out[at++] = 0
        var code = 1
        var codeAt = at++
        for (signed in all) {
            val byte = signed.toInt() and 0xFF
            if (byte == 0) {
                out[codeAt] = code.toByte()
                codeAt = at++
                code = 1
            } else {
                out[at++] = byte.toByte()
                code++
                if (code == 0xFF) {
                    out[codeAt] = code.toByte()
                    codeAt = at++
                    code = 1
                }
            }
        }
        out[codeAt] = code.toByte()
        out[at++] = 0
        return out.copyOf(at)
    }

    private class Crc16 {
        companion object {
            /** CRC-16/CCITT-FALSE: polynomial 0x1021, start 0xFFFF, as in link_v2.c. */
            fun of(data: ByteArray, from: Int, to: Int): Int {
                var crc = 0xFFFF
                for (i in from until to) {
                    crc = crc xor ((data[i].toInt() and 0xFF) shl 8)
                    repeat(8) { crc = if (crc and 0x8000 != 0) (crc shl 1) xor 0x1021 and 0xFFFF else (crc shl 1) and 0xFFFF }
                }
                return crc and 0xFFFF
            }
        }
    }

    companion object {
        /** The adapter of the second HELLO was reset after the first: its uptime went backwards. */
        fun wasReset(previous: AdapterHello?, current: AdapterHello?): Boolean =
            previous != null && current != null && current.uptimeSeconds < previous.uptimeSeconds

        /** The status of an ACK that says the command was taken. */
        const val STATUS_OK = 0

        private const val REQ_HELLO = 0x80
        const val REQ_SET_MODE = 0x82
        const val REQ_SET_FRAME = 0x83
        const val REQ_CLEAR_FRAME = 0x84
        const val REQ_MUTE = 0x86
        const val REQ_SEND_FRAME = 0x87
        const val REQ_SEND_MSG = 0x88
        const val REQ_ASBUILT = 0x89
        const val REQ_MODE_CMD = 0x8A
        const val TYPE_HELLO = 0x00
        const val TYPE_PONG = 0x01
        const val TYPE_ACK = 0x02
        const val TYPE_CLUSTER_FRAME = 0x03
        const val TYPE_CLUSTER_MSG = 0x04
        const val TYPE_TX_RESULT = 0x05
        const val TYPE_EVENT = 0x06
        const val TYPE_KEY = 0x07
        const val TYPE_UNKNOWN = -1
        const val FRAME_MAX = 518
        const val PAYLOAD_MAX = 512

        /** An adapter of v2 answers at once. */
        const val HELLO_TIMEOUT_MS = 400L

        // The commands of MODE_CMD (link_v2.h of the firmware): the state of the adapter's own modes
        private const val MC_RADIO_BAND = 0x01
        private const val MC_RADIO_TA = 0x02
        private const val MC_RADIO_STATION = 0x03
        private const val MC_RADIO_FM = 0x04
        private const val MC_RADIO_AM = 0x05
        private const val MC_RADIO_RDS = 0x06
        private const val MC_MP3_TRACK = 0x10
        private const val MC_MP3_TRACKS = 0x11
        private const val MC_MP3_TEXT = 0x12
        private const val MC_MP3_TAGS_CLEAR = 0x13
        private const val MC_NAV_ENABLED = 0x20
        private const val MC_NAV_MODE = 0x21
        private const val MC_NAV_DISTANCE = 0x22
        private const val MC_NAV_FULL = 0x23
        private const val MC_NAV_PROGRESS = 0x24
        private const val MC_NAV_ARROW = 0x25
        private const val MC_NAV_TEXT = 0x26
        private const val MC_VOLUME_MAIN = 0x30

        /** The kinds of the tag texts of MODE_CMD: 0 folder, 1 file, 2 track, 3 artist, 4 album — as `CT<P|F|T|A|B>`. */
        private const val TAG_KINDS = "PFTAB"

        /** The longest text the adapter takes for a line of RDS or of navigation: bytes of UTF-8. */
        private const val TEXT_MAX = 62

        /** The longest text of a tag: bytes of UTF-8. */
        private const val TAG_MAX = 61
        const val KEEP_ALIVE_MS = 2_000L
        val APP_NAME = "MondeoConver+".toByteArray(Charsets.ISO_8859_1)

        fun pair(value: Int) = byteArrayOf(value.toByte(), (value shr 8).toByte())

        fun bytesOf(hex: String): ByteArray = hex.split(' ').filter { it.isNotEmpty() }.map { it.toIntOrNull(16)?.toByte() ?: return ByteArray(0) }.toByteArray()
    }
}
