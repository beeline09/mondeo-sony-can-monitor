package ru.mondeosonycan.modmenu.cluster

import ru.mondeosonycan.modmenu.model.ModIcon
import ru.mondeosonycan.modmenu.model.ModNode
import ru.mondeosonycan.modmenu.model.PlaybackRef
import java.io.ByteArrayOutputStream

/** One row of a page as the cluster shows it: the number of an icon (0 none), the flags, the text in any encoding; a
 * row with a [picture] of its own sends it after the page (ClusterPages.OWN_ICON). */
data class ClusterRow(val icon: Int, val flags: Int, val text: String, val picture: ModIcon.Picture? = null)

/** A page of the item «Android» on the cluster — what the firmware mod builds its list record from. */
data class ClusterPage(
    val title: String,
    /** [ClusterFlags] of the page. */
    val flags: Int,
    /** How many elements the list has — the cluster draws its scrollbar from it. */
    val total: Int,
    /** The number of the first row shown. */
    val first: Int,
    val rows: List<ClusterRow>,
) {
    companion object {
        /** The record of the cluster holds ten rows; six are visible, the rest scroll. */
        const val ROWS_PER_PAGE = 10
    }
}

/** The flags of the page description, page_model.h of the firmware mod. */
object ClusterFlags {
    const val ROW_CHILDREN = 1
    const val ROW_OFF = 2
    const val ROW_FOCUS = 4

    /** The row has a checkbox, the stock glyph of the «Settings» page; [ROW_CHECKED] is its state. */
    const val ROW_CHECK = 8
    const val ROW_CHECKED = 16

    const val PAGE_PLAYBACK = 1
    const val PAGE_ROOT = 2
    const val PAGE_CURSOR_TOP = 4

    /** The playback is paused: the cluster draws the sign of pause under the picture. */
    const val PAGE_PAUSED = 32
}

/**
 * The picture of the playback page: one of the stock pictures of the cluster the size of the disc of its page of a
 * track of CD-MP3 (wide 92×83, narrow 72×60 under the navigation) — the firmware mod draws the one whose number is
 * in the flags of the first line of the page (PICTURE_TABLE, page_model.h). Nothing is transferred over the bus.
 */
object ClusterPictures {
    /** The file has no number of its own: by the kind of its playback ([of]). */
    const val AUTO = -1

    const val CD_MP3 = 0
    const val CD = 1
    const val RADIO = 2
    const val DISCS = 3
    const val DISCS_MP3 = 4
    const val CD_CASE = 5
    const val USB = 6
    const val BLUETOOTH = 7
    const val SD = 8
    const val AUX = 9
    const val IPOD = 10
    const val PHONE = 11

    const val COUNT = 12

    /** The pictures by number, as the editor names them; the first is what the stock page of a track shows. */
    val names = listOf("CD-MP3", "CD", "Радио", "Диски", "Диски MP3", "Коробка CD", "USB", "Bluetooth", "SD", "AUX", "iPod", "Телефон")

    /** What the playback page of the file shows: its own number, or by the kind of its playback — a station gets
     * «Радио», anything else the disc CD-MP3, as the stock page of a track. */
    fun of(file: ModNode.File): Int =
        if (file.picture in 0 until COUNT) file.picture else if (file.playback.kind == PlaybackRef.RADIO) RADIO else CD_MP3
}

/** A key of the cluster's page that reached the phone: which key, on which row, of which page. */
data class ClusterEvent(val key: Int, val row: Int, val page: Int, val rows: Int, val flags: Int) {
    companion object {
        /** The cluster entered the page: the root list is what it opens with. */
        const val ENTER = 0
        const val RIGHT = 1
        const val OK = 2
        const val LEFT = 3

        /** «Вверх»/«вниз» on the playback page: the previous / the next track. */
        const val UP = 5
        const val DOWN = 6
    }
}

/** The wire form of pages and events between the phone and the firmware mod (FordConversPlusMod, can_filter.c). */
object ClusterPages {
    const val EVENT_ID = 0x610
    const val BEGIN_ID = 0x601
    const val DATA_ID = 0x600
    const val COMMIT_ID = 0x602
    const val EVENT_MARK = 0xA5

    /** One stream carries 36 pieces of seven bytes. */
    const val STREAM_MAX = 252
    const val TEXT_MAX = 31

    /** The icon number that says: the row's own picture, sent as the next stream of its own (kind 2). */
    const val OWN_ICON = 255

    /** A line of the playback page is as long as the texts of the page are (page_model.h of the mod, 16 bytes). */
    const val PLAYBACK_TEXT_MAX = 15


    /**
     * The longest name of a row: between the icon and the arrow the stock CD-MP3 list leaves room for twelve
     * characters of the cluster's font (measured on the stand), the thirteenth would touch the arrow.
     */
    const val NAME_MAX = 12

    private val NUMBERING = Regex("^\\d+\\.\\s+")

    /** The name of a row as the cluster shows it: a leading «N. » (the number of a station, of a track) takes three
     * characters of the twelve and is dropped — the number stays in the application. */
    fun rowName(text: String): String = fit(text.replaceFirst(NUMBERING, ""))

    /** The name cut to what a row holds. */
    fun fit(text: String, max: Int = NAME_MAX): String {
        var count = 0
        val out = StringBuilder()
        for (c in text) {
            if (Character.isLowSurrogate(c)) continue
            if (count >= max) break
            out.append(c)
            count++
        }
        return out.toString().trim()
    }

    /** The lines for the adapter: the begin, the pieces of the stream, the commit — of the page and then of the picture
     * of every row that has one. The stream of the page is the description the firmware mod builds its list record
     * from (android_build.c): [2][title length][title][flags of the page][total, two bytes][first, two bytes][n]
     * then n times [icon, flags, text, 0]; of a playback page the rows are the lines of the page, as long as its
     * texts hold, the flags of its first line are the number of the picture of the page ([ClusterPictures]), and
     * total/first are the position for the bar. */
    fun lines(page: ClusterPage): List<String> {
        val playback = page.flags and ClusterFlags.PAGE_PLAYBACK != 0
        val title = ClusterCharset.encode(fit(page.title, 16))
        val stream = ByteArrayOutputStream(STREAM_MAX)
        stream.write(2)
        stream.write(title.size)
        stream.write(title)
        stream.write(byteArrayOf(page.flags.toByte(), (page.total ushr 8).toByte(), page.total.toByte(), (page.first ushr 8).toByte(), page.first.toByte(), page.rows.size.toByte()))
        for (row in page.rows) {
            val text = ClusterCharset.encode(if (playback) fit(row.text.replaceFirst(NUMBERING, ""), PLAYBACK_TEXT_MAX) else rowName(row.text))
            if (stream.size() + 3 + text.size > STREAM_MAX) break
            stream.write(if (row.picture != null) OWN_ICON else row.icon)
            stream.write(row.flags)
            stream.write(text)
            stream.write(0)
        }
        val out = ArrayList<String>(40)
        out += stream(1, stream.toByteArray())
        if (out.isEmpty()) return emptyList()
        page.rows.forEachIndexed { index, row -> row.picture?.let { out += stream(2, iconBytes(index, it)) } }
        return out
    }

    /** One stream for the adapter: the begin, the pieces, the commit; empty when the stream does not fit. */
    private fun stream(kind: Int, payload: ByteArray): List<String> {
        val pieces = payload.asList().chunked(7)
        if (pieces.isEmpty() || pieces.size > 36) return emptyList()
        val out = ArrayList<String>(pieces.size + 2)
        out += "T%03X %s".format(BEGIN_ID, hex(byteArrayOf(0, 0, pieces.size.toByte(), kind.toByte(), 0, 0, 0, 0)))
        pieces.forEachIndexed { k, piece ->
            val data = ByteArray(8)
            data[0] = k.toByte()
            piece.forEachIndexed { i, byte -> data[i + 1] = byte }
            out += "T%03X %s".format(DATA_ID, hex(data))
        }
        out += "T%03X 00 00 00 00 00 00 00 00".format(COMMIT_ID)
        return out
    }

    /** The picture of a row for the firmware (stream kind 2): [row][the pixel stream of the cluster, 14×14] — the
     * runs of the firmware's RLE (a count and a value; count 0 — a count and that many single values) over the palette
     * indices of the stock row icons, 0 for a transparent pixel and the four coverage steps 56, 53, 52, 51. */
    private fun iconBytes(row: Int, picture: ModIcon.Picture): ByteArray {
        val out = ByteArrayOutputStream(2 + IconShrink.SIZE * IconShrink.SIZE + 2)
        out.write(row)
        val levels = picture.levels
        var i = 0
        while (i < levels.size) {
            var run = 1
            while (i + run < levels.size && levels[i + run] == levels[i] && run < 255) run++
            if (run >= 3) {
                out.write(run)
                out.write(COLOURS[levels[i].toInt().coerceIn(0, 4)])
                i += run
                continue
            }
            val literal = ArrayList<Byte>(4)
            while (i < levels.size && literal.size < 255) {
                var r = 1
                while (i + r < levels.size && levels[i + r] == levels[i] && r < 3) r++
                if (r >= 3) break
                literal += levels[i]
                i++
            }
            out.write(0)
            out.write(literal.size)
            literal.forEach { out.write(COLOURS[it.toInt().coerceIn(0, 4)]) }
        }
        return out.toByteArray()
    }

    private val COLOURS = intArrayOf(0, 56, 53, 52, 51)

    /** The event frame of the cluster, or null when it is not one. */
    fun event(data: ByteArray): ClusterEvent? {
        if (data.size < 7 || data[0].toInt() and 0xFF != EVENT_MARK) return null
        return ClusterEvent(
            key = data[1].toInt() and 0xFF,
            row = data[2].toInt() and 0xFF,
            page = (data[3].toInt() and 0xFF) shl 8 or (data[4].toInt() and 0xFF),
            rows = data[5].toInt() and 0xFF,
            flags = data[6].toInt() and 0xFF,
        )
    }

    /** The icon number of a node's icon for the cluster; a picture of its own is 0 here — the row carries it itself. */
    fun iconNumber(icon: ModIcon, menuIcons: Boolean): Int = when {
        !menuIcons -> 0
        icon is ModIcon.BuiltIn -> icon.id
        else -> 0
    }

    private fun hex(bytes: ByteArray): String = bytes.joinToString(" ") { "%02X".format(it.toInt() and 0xFF) }
}
