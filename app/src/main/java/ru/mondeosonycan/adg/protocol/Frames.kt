package ru.mondeosonycan.adg.protocol

import java.util.Locale
import kotlin.math.roundToLong

/** Bodies of the frames sent to the cluster. The line ending is added by the transport. */
internal object Frames {

    private const val TEXT_LIMIT = 19

    fun modeOff() = "M0"

    fun modeCd() = "M2"

    fun modeRadio() = "M1"

    fun modeAux() = "M4"

    fun radioMode(band: RadioBand) = "RM${band.code}"

    /** Traffic announcement is also switched on while a navigation is running. */
    fun radioTrafficAnnouncement(enabled: Boolean) = "RT${if (enabled) 1 else 0}"

    fun radioStation(number: Int) = "RC$number"

    /** Below 76 MHz the cluster is told "76.00", as the original app did. */
    fun radioFrequency(frequency: Double) = if (frequency >= RadioState.FM_BAND_MIN_FREQUENCY) {
        "RFF$frequency"
    } else {
        "RFF76.00"
    }

    fun radioFrequencyMw(frequency: Int) = "RFA$frequency"

    fun mp3Track(number: Int) = "CN$number"

    fun mp3Tracks(count: Int) = "CC$count"

    /** Text frames carry up to 19 characters; an empty value is sent as the bare prefix. */
    fun mp3Text(prefix: String, value: String): String {
        val text = value.toConversText()
        return if (text.isBlank()) prefix else prefix + text.take(TEXT_LIMIT)
    }

    fun navigationEnabled(enabled: Boolean) = if (enabled) "NE1" else "NE0"

    fun navigationText(text: String) = if (text.isBlank()) "NT" else "NT$text"

    fun navigationArrow(index: Int) = "NA$index"

    fun navigationDistance(kilometers: Double) = "NB$kilometers"

    /** Kilometers with one decimal, as the adapter reads them: tenths of a kilometer, at most 65535. */
    fun navigationFullDistance(kilometers: Double) = String.format(Locale.US, "ND%.1f", kilometers)

    fun navigationMode(showDistanceToAction: Boolean) = "NM${if (showDistanceToAction) 0 else 1}"

    /** Levels of the head unit, 0..30. The adapter has had the commands from the start; no app sent them. */
    fun volumeMain(level: Int) = "VM$level"

    fun volumeNavigation(level: Int) = "VN$level"

    fun volumeTelephone(level: Int) = "VP$level"

    fun volumeVoice(level: Int) = "VV$level"

    fun volumeTraffic(level: Int) = "VT$level"

    /** The five level frames in the order of [VolumesState.levels]. */
    fun volumes(volumes: VolumesState) = listOf(
        volumeMain(volumes.main),
        volumeNavigation(volumes.navigation),
        volumeTelephone(volumes.telephone),
        volumeVoice(volumes.voice),
        volumeTraffic(volumes.traffic),
    )

    /**
     * `P` line: a frame the adapter keeps sending with a period of its own, in place of its own frame with
     * the same id. The first frame goes out at once; up to eight bytes, the rest of the frame is zeros.
     */
    fun cyclic(id: Int, periodMs: Int, vararg bytes: Int): String {
        val data = bytes.map { it and 0xFF } + List(8 - bytes.size) { 0 }
        return String.format(Locale.US, "P%03X %d", id, periodMs) + data.joinToString("") { " %02X".format(it) }
    }

    /** The main menu of the cluster: the function of the head unit in 1E6 that makes it show the menu with the cursor in it. */
    fun menuFunction() = cyclic(0x1E6, 500, 0x00, 0x0C, 0xE4, 0x1C)

    /** `P<id> 0`: the kept frame with the id goes away, and the frame of the adapter with it, if it has one, returns. */
    fun cyclicRemove(id: Int) = String.format(Locale.US, "P%03X 0", id)

    /**
     * `Q<id>`: the frame of the adapter with this id goes away until the mode changes — for a device the
     * profile says is not there; `Q<id> 0` lets it return.
     */
    fun ownFrameMuted(id: Int, muted: Boolean) = String.format(Locale.US, "Q%03X", id) + if (muted) "" else " 0"

    /** The raw head unit: the adapter sends nothing of its own in this mode. */
    fun rawHeadUnit() = "M5"

    /** The screen "Phone": the function of the head unit in 1E6 and the state of the module in 2D0 that makes the menu item come alive. */
    fun phoneFunction() = cyclic(0x1E6, 500, 0x00, 0x0C, 0xE4, 0x6C)

    /** The state of the module that makes the menu item "Phone" come alive; it goes with the profile, see [HeadUnitProfile.lines]. */
    fun phoneState() = cyclic(0x2D0, 500, 0x14, 0x02, 0x58, 0x81)

    /**
     * The function of the head unit in 1E6 that makes the cluster show the screen of the changer. It belongs to
     * the mode CD/MP3 and not to the profile: it takes the place of the function of the adapter only while the
     * changer plays there, see `EmulatorEngine`.
     */
    fun changerFunction() = cyclic(0x1E6, 500, 0x00, 0x0C, 0xE8, 0x38)

    /**
     * The frame 2DC of the adapter (`7F FF 00 00`: bits 5…7 of the first byte the state of the disc, bits 0…4 its index —
     * 31 is «no changer») with the state [state] of the disc [disc]: the cluster keeps the state of the current disc
     * and leaves the page of the list for its own page while the state is not 3 (`FUN_0005dce6`), entering it anew —
     * and asking for the list anew — when the state is 3 again. See `ClusterLink.rejoinFunction`.
     */
    fun discState(state: Int, disc: Int = 0x1F) = cyclic(0x2DC, 1_000, (state shl 5) or disc, 0xFF, 0x00, 0x00)

    /**
     * The frame 2DA of the adapter (`80 4A 00 26 20`) with the disc [disc] of the changer that plays: the cluster takes
     * the number of the disc from bits 5…7 of the last byte and shows «Устр. Смены CD <диск>» (1…6; on the stand,
     * 2026-12-27). The state of the disc stays what the adapter sends in 2DC.
     */
    fun changerDisc(disc: Int, inserted: Collection<Int> = emptyList(), listKind: Int = LIST_KIND_READY) =
        cyclic(0x2DA, 1_000, listKind shl 6, 0x4A, changerMagazine(inserted), 0x26, disc.coerceIn(1, 6) shl 5)

    /**
     * Bits 6…7 of the first byte of 2DA (`80 …` of the adapter = 2): the cluster opens its page of the list only while
     * they are 2 (`FUN_0005e992`); with another value a title only redraws the page it is on, see `ClusterLink.rejoinFunction`.
     */
    const val LIST_KIND_READY = 2
    const val LIST_KIND_QUIET = 1

    /**
     * Byte 2 of 2DA — the discs that stand in the magazine of the changer: bit 1 says there are discs at all, bits 2…7
     * stand for the discs 1…6. The firmware keeps the seven bits as `2DA.b2[1..7]` and lets the row «CD n» be chosen
     * while bit 0 and bit n of that are set — the masks 3, 5, 9, 0x11, 0x21, 0x41 — or the same bits of a byte fed by
     * the frames 2E2; so all six discs are 0xFE and the first alone is 0x06 (docs/ai-agents/cluster-fw/21.18,
     * both on the stand, 2026-12-29). With nothing in the magazine the byte is 0, as the adapter always sent it
     */
    fun changerMagazine(inserted: Collection<Int>): Int = inserted.fold(if (inserted.isEmpty()) 0 else 0x02) { mask, disc -> mask or (1 shl (disc.coerceIn(1, 6) + 1)) }

    /** The id the phone module answers the questionnaire of the cluster on; its flow control comes back on 0x4C9. */
    const val PHONE_QUESTIONNAIRE_ID = 0x4B1

    /**
     * What the phone module answers about itself on the diagnostic channel of the cluster (ISO-TP on 0x4B1, the
     * "questionnaire" of the module: `55 <type> <groups> <group> <count> <elements…>`; every questionnaire starts
     * with the flags of the module cleared, so all the elements go in one message). The elements are what the
     * module has: 0x13 is the one the cluster looks for — without it the menu item "Phone" is not opened, whatever
     * 2D0 and 4D4 say; 1 is the phone book, 2 the lists of the calls taken and made, 3 the missed calls. With the
     * last three the menu of the phone on the cluster grew from two items to six (on the stand, 2026-12-27).
     * Nine bytes do not fit in one frame, so this is a message and not a line for the table of the adapter:
     * `EmulatorEngine` sends it as a first frame and a numbered one.
     */
    fun phoneQuestionnaire(): ByteArray = byteArrayOf(0x55, 0x01, 0x01, 0x01, 0x04, 0x13, 0x01, 0x02, 0x03)

    /**
     * The screen of an iPod: the function of the head unit in 1E6, as the firmware of the cluster tells the
     * functions apart by the last two bytes (docs/ai-agents/cluster-fw/05): `E4 FB` is the iPod, «AUX - iPod»; `E4 9B`
     * would be the input "Line In".
     */
    fun ipodFunction() = cyclic(0x1E6, 500, 0x00, 0x0C, 0xE4, 0xFB)

    /**
     * The screen "AUX - USB": the function of the head unit in 1E6 that makes the cluster show the USB stick
     * under that title. The firmware (docs/ai-agents/cluster-fw/21.14.2) knows the module by the last two bytes: `b2 = E4`
     * (bit 0 clear, bits 1…3 = 2) and `b3 = EB` — with 2E3 of a live head unit that sets the "USB module" bits
     * of the auxiliary input and the screen opens; `E2 EB` of the stock module shows a changer-like browser
     * instead, and `E4 97` is the main menu (on the stand, 2026-12-28).
     */
    fun usbFunction() = cyclic(0x1E6, 500, 0x00, 0x0C, 0xE4, 0xEB, 0x00)

    /**
     * The USB and Bluetooth module as the stock one reports itself, frame for frame as the adapter's
     * `aux_worker.c` kept them from a recording, but with the function of the screen "AUX - USB" in 1E6
     * and the state in 2E5 that the cluster wants of a module ready to be browsed: `b1[2..4] = 3` is the
     * type and `b3[0..3] = 1` the state (0x4000AE6A and 0x4000AE69 of the firmware, docs/ai-agents/cluster-fw/21.14.2);
     * the stock module sent `6D 25 20 10 11` — type 1, state 0. The cluster makes the line "USB" of
     * «Дополнит. входа» come alive with the state in 2E5 (on the stand, 2026-12-26). 4DC `68 03` is the
     * module with its list: bits 3 and 5 of byte 0 name the iPod, and bits 0 and 1 of byte 1 set the bit
     * of the module's state (0x4000AE68, bit 6) without which the line "iPod" does not open the list
     * «AUX - iPod» (on the stand, 2026-12-28); the adapter's own 4DC is `A8 00`.
     */
    fun moduleFrames(): List<String> = listOf(
        usbFunction(),
        cyclic(0x4DC, 1_000, 0x68, 0x03, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
        cyclic(0x1E7, 1_000, 0x00, 0x00, 0x00, 0x40),
        cyclic(0x2E7, 1_000, 0xFF, 0xFF, 0x01, 0x20),
        moduleState(),
        cyclic(0x50F, 1_000, 0x11, 0x02, 0x08, 0xE9, 0x00, 0x0D, 0x01, 0x42),
    )

    private fun moduleState() = cyclic(0x2E5, 1_000, 0x6D, 0x2D, 0x20, 0x11, 0x11)

    /**
     * The state of the module in 2E5 while the iPod plays: the same frame with bit 6 of byte 1 set. The page of the
     * iPod («AUX - iPod») has a state of its own that the firmware counts of this frame (0x4000AC0E): with `2D`
     * it is 0 and the page is empty, with `4D` it is 5 — the page of the track, «Трек N» with the name of the
     * track over the number and the artist under it ([ClusterMessages.moduleText]); `25` (byte 1 without bit 5)
     * is «Инициализация…», `AD`…`ED` «Поиск…», and bit 6 of byte 4 set to 2 or 3 «Поиск» (on the stand, 2026-12-29).
     */
    private fun ipodState() = cyclic(0x2E5, 1_000, 0x6D, 0x4D, 0x20, 0x11, 0x11)

    /**
     * The frames of the screen of a USB, iPod or Bluetooth module. The iPod is the same module with the
     * function of the iPod in 1E6: its list «AUX - iPod» opens from the module's state in 4DC and 2E5 exactly as
     * the USB one (on the stand, 2026-12-28), so it needs every frame of the module and not the function alone.
     */
    fun source(source: UsbSource): List<String> = when (source) {
        UsbSource.IPOD -> moduleFrames().map { frame ->
            when (frame) {
                usbFunction() -> ipodFunction()
                moduleState() -> ipodState()
                else -> frame
            }
        }
        else -> moduleFrames()
    }

    val SOURCE_IDS = listOf(0x1E6, 0x4DC, 0x1E7, 0x2E7, 0x2E5, 0x50F)

    /** The ids of the frames of the track of the iPod, [ipodTrack]; they go away with the source. */
    val IPOD_TRACK_IDS = listOf(0x2E9, 0x2E8)

    /**
     * The track the iPod plays, as the module tells it: 2E9 carries its number in the last word — the page of the
     * iPod shows «Трек N» of it (0x4000AE6C of the firmware) —, and the count of the tracks in the low word of 2E8
     * (0x4000A74C) is the length of the bar the page draws beside the track. The high word of 2E8 stays zero: a
     * change of it makes the cluster open the menu «Дополнит. входа». A number of 0 leaves the page without the
     * line of the track (on the stand, 2026-12-29).
     */
    fun ipodTrack(number: Int, total: Int): List<String> = listOf(
        cyclic(0x2E9, 500, 0, 0, 0, 0, 0, 0, number shr 8, number),
        cyclic(0x2E8, 500, 0, 0, total shr 8, total, 0),
    )

    /** Eight characters of the line of 1E9, as a raw pipe carries them: the text of the screens "Phone" and "USB". */
    fun textLine(text: String): String {
        val line = ClusterCharset.encode(ClusterCharset.truncate(text.toConversText(), 8)).map { it.toInt() }.take(8)
        return cyclic(0x1E9, 1_000, *(line + List(8 - line.size) { ' '.code }).toIntArray())
    }

    /**
     * The levels as the frames 2D8 and 2D9 that the adapter would build of them: the main volume alone in 2D8,
     * the navigation, the traffic announcement, the phone and the voice assistant in 2D9.
     */
    fun volumeFrames(volumes: VolumesState) = listOf(
        cyclic(0x2D8, 1_000, 0x88, volumeByte(volumes.main), 0x10),
        cyclic(0x2D9, 1_000, 0x0C, 0x77, 0x77, 0x31, volumeByte(volumes.navigation), volumeByte(volumes.traffic),
            volumeByte(volumes.telephone), volumeByte(volumes.voice)),
    )

    /** The level in the units of the cluster: eight steps a level, from 2. */
    private fun volumeByte(level: Int) = if (level in 1..VolumesState.MAX_LEVEL) level * 8 + 2 else 2

    /**
     * The block of the navigation as two frames of 0x4C0, a message of ISO-TP: the distance, the progress and
     * the arrow. The cluster forgets the block a second after the last one, so they go every half second.
     */
    fun navigationBlock(navigation: NavigationState, arrowCode: String): List<String> {
        val toAction = navigation.showDistanceToAction
        val distance = if (toAction) (navigation.distanceToAction * 100).roundToLong().toInt() else (navigation.fullDistance * 10).roundToLong().toInt()
        val code = arrowCode.toInt(16)
        return listOf(
            ClusterMessages.frameCommand(0x4C0, byteArrayOf(0x10, 0x08, 0x22, if (toAction) 0 else 1, (distance and 0xFF).toByte(),
                ((distance shr 8) and 0xFF).toByte(), (255 - navigation.routeProgress * 255 / 100).toByte(), 0x01)),
            ClusterMessages.frameCommand(0x4C0, byteArrayOf(0x21, (code shr 8).toByte(), code.toByte(), 0x0C, 0, 0, 0, 0)),
        )
    }

    /** The block that ends the navigation on the cluster: an arrow of the empty set. */
    fun navigationOffBlock() = listOf(
        ClusterMessages.frameCommand(0x4C0, byteArrayOf(0x10, 0x08, 0x22, 0x01, 0, 0, 0, 0x01)),
        ClusterMessages.frameCommand(0x4C0, byteArrayOf(0x21, 0x01, 0, 0, 0, 0, 0, 0)),
    )

    /** RDS line of the cluster: the text, or the frequency in FM-AST below 76 MHz when there is nothing to show. */
    fun radioRds(band: RadioBand, frequency: Double, text: String): String = when {
        band == RadioBand.FM_AST && frequency < RadioState.FM_BAND_MIN_FREQUENCY && text.isBlank() ->
            String.format(Locale.US, "RR%.02fМГц", frequency)
        text.length > 1 -> "RR${text.toConversText()}"
        else -> "RR"
    }
}
