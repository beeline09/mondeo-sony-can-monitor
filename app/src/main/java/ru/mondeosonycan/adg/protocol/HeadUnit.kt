package ru.mondeosonycan.adg.protocol

/** Head units the cluster of the Mondeo Mk4 knew, as far as the app can depict them. */
enum class HeadUnitPreset {
    /** What the adapter told the cluster by itself so far: the app sends nothing beyond the adapter's own frames. */
    SONY,
    FORD_6000CD,
    FORD_6006CD,
    FORD_6500CD,
    SONY_6CD,
    SONY_DAB,
    BLAUPUNKT_FX,
    BLAUPUNKT_NX,
    FORD_MCA,

    /** Any set of devices of its own. */
    CUSTOM,
}

/** What is installed in the car around the head unit and what the cluster is told about it. */
data class HeadUnitProfile(
    val preset: HeadUnitPreset = HeadUnitPreset.SONY,

    /**
     * The disc text of the cluster's menu, 4D5.b0[4..7]: with it the item "CD changer" stands in for the disc,
     * where the folders of a disc are shown as discs — and nothing can be selected in the list of the disc
     * any more (the cluster waits for a type it never gets). The tags of a track go without it.
     */
    val cdText: Boolean = true,

    /** A CD changer: 4D0.b1[6..7] = 3 instead of 2. On the page MP3 it is the device "CD changer" against the single disc */
    val changer: Boolean = false,

    /** A Bluetooth module with the hands-free: the menu item "Phone". 4D4 = 1 and bit 6 of the configuration byte 0x15B */
    val phone: Boolean = true,

    /** A DAB tuner: bit 5 of the configuration byte 0x15B */
    val dab: Boolean = true,

    /**
     * A navigation head unit — the TravelPilot FX and NX and the MCA: the as-built value 0x187 = 6 (coded
     * into the cluster by diagnostics in a car) and the source type 6. What else the NX and the MCA tell the
     * cluster on the bus was not recorded yet: so far they are known here by their devices
     */
    val navigation: Boolean = false,

    /** The auxiliary input "Line In": bit 3 of 4DC, the one the other inputs go with */
    val aux: Boolean = true,

    /**
     * A USB module and an iPod module. The item "Дополнит. входа" of the cluster lists an input for every
     * bit of 4DC that is set (on the stand, 2026-12-26): bit 3 "Line In", bit 5 "iPod", bit 6 "USB".
     */
    val usb: Boolean = true,
    val ipod: Boolean = true,

    /** The disc of the changer that plays, 1…6: the cluster shows it on the screen of the changer, in the frame 2DA */
    val changerDisc: Int = 1,

    /**
     * The discs that stand in the magazine of the changer, 1…6. The cluster draws the row «CD n» of its page of discs
     * white while the disc n is in it, and grey otherwise — the row can't be chosen then; the item «Устройст. смены CD»
     * of the menu is openable only while at least the first disc is in. Byte 2 of the frame 2DA tells it (the firmware,
     * docs/ai-agents/cluster-fw/21.18; on the stand, 2026-12-29). A real magazine may miss a disc: 1, 2, 4 and 5 in, 3 and 6 out
     */
    val changerDiscs: Set<Int> = CHANGER_DISCS,
) {
    /** The profile of the adapter itself: the cluster is told nothing beyond the frames of the adapter. */
    val isDefault: Boolean get() = this == HeadUnitProfile()

    /**
     * The type of the source in 4D0.b0[4..7]. Five is what the adapter always sent, and the stand showed it
     * working for everything: the lists, the phone, the screens of the inputs. Six, tried for the navigation
     * units, kept «Телефон» grey and the screen of the iPod closed (2026-12-27); two is what the real Sony of
     * 2018 sent, with differences that were not recorded.
     */
    val sourceType: Int get() = 5

    /**
     * The lines that tell the adapter this profile, in the order they go: `A` lines with the configuration
     * of the cluster and `P` lines with the frames of capabilities, which take the place of the frames the
     * adapter sends with the same ids. For the default profile outside the raw modes only the state of the
     * phone module goes: the rest is what the adapter sends itself, and the exchange stays what it was.
     * In a raw mode (`M5`) the adapter sends nothing, so everything goes from here, the frames of the
     * default profile included. The questionnaire of the phone module is not among them: it is more than one
     * frame long, so `EmulatorEngine` sends it on its own.
     */
    fun lines(raw: Boolean = false): List<String> {
        if (isDefault && !raw) {
            return listOfNotNull(
                Frames.phoneState().takeIf { phone } ?: Frames.cyclicRemove(0x2D0),
                Frames.cyclicRemove(0x4B1),
                Frames.cyclicRemove(0x4DC),
                Frames.ownFrameMuted(0x4DC, muted = false),
            )
        }
        // 4DC: bit 3 the auxiliary input "Line In", bit 5 the iPod, bit 6 the USB; an input that is not there has no line
        val devices = if (aux) AUX_BASE or (if (usb) USB_MODULE else 0) or (if (ipod) IPOD_MODULE else 0) else -1
        return buildList {
            if (!isDefault) {
                add("A187=${if (navigation) 6 else 2}")
                add("A15B=${0x1F or (if (dab) 0x20 else 0) or (if (phone) 0x40 else 0)}")
            }
            if (raw) {
                add(Frames.cyclic(0x2E3, 1_000, 0x12))
                add(Frames.cyclic(0x2E4, 1_000, 0x80, 0x22, 0xA5))
            }
            // 4D0 as the adapter sends it, 52 94 4A 20, with the type of the source and the CD or the changer
            add(Frames.cyclic(0x4D0, 3_000, 0x02 or (sourceType shl 4), if (changer) 0xD4 else 0x94, 0x4A, 0x20))
            add(Frames.cyclic(0x4D4, 1_000, if (phone) 0x01 else 0x00))
            add(Frames.cyclic(0x4D5, 1_000, if (cdText) 0x10 else 0x00))
            // The frame of the adapter would keep the item "Дополнит. входа" on the cluster whatever the profile
            // says. The adapter keeps a frame it was given until it is taken back: without an input the frame of
            // the profile goes first, and outside a raw mode the one of the adapter is muted
            if (devices >= 0) {
                add(Frames.cyclic(0x4DC, 1_000, devices))
            } else {
                add(Frames.cyclicRemove(0x4DC))
                if (!raw) add(Frames.ownFrameMuted(0x4DC, muted = true))
            }
            // The adapter sends nothing like 2D0 in its own modes: without it the menu item "Phone" stays grey,
            // whatever 4D4 says (the cluster wants the state of the module, bits 0..4 of the last byte from 1 on)
            add(if (phone) Frames.phoneState() else Frames.cyclicRemove(0x2D0))
            // The questionnaire of the phone module (0x4B1) goes from EmulatorEngine as a message, never as a line
            add(Frames.cyclicRemove(0x4B1))
            // The changer: the disc that plays goes with the profile; the screen of it on the cluster is the
            // function of the head unit in 1E6, which belongs to the mode CD/MP3 (EmulatorEngine). Without a
            // changer the frame of the adapter goes back
            if (changer) {
                add(Frames.changerDisc(changerDisc, changerDiscs))
            } else {
                add(Frames.cyclicRemove(0x2DA))
            }
        }
    }

    fun withPreset(preset: HeadUnitPreset): HeadUnitProfile = when (preset) {
        // Choosing a unit sets its devices; from there every switch can be turned on its own
        // The disc text is off by default: with it on the cluster shows the item of the changer instead of the
        // disc and selects nothing in the list of the disc (seen on the stand, 2026-12-27)
        HeadUnitPreset.SONY, HeadUnitPreset.CUSTOM -> copy(preset = preset, cdText = false, changer = false, phone = true, dab = true, navigation = false, aux = true, usb = true, ipod = true)
        HeadUnitPreset.FORD_6000CD -> copy(preset = preset, cdText = false, changer = false, phone = false, dab = false, navigation = false, aux = false, usb = false, ipod = false)
        HeadUnitPreset.FORD_6006CD -> withPreset(HeadUnitPreset.FORD_6000CD).copy(preset = preset, changer = true)
        // The 6000CD with MP3 discs, a USB socket and the hands-free of the Bluetooth module
        HeadUnitPreset.FORD_6500CD -> withPreset(HeadUnitPreset.FORD_6000CD).copy(preset = preset, phone = true, aux = true, usb = true)
        HeadUnitPreset.SONY_6CD -> withPreset(HeadUnitPreset.SONY).copy(preset = preset, changer = true)
        HeadUnitPreset.SONY_DAB -> withPreset(HeadUnitPreset.SONY).copy(preset = preset)
        HeadUnitPreset.BLAUPUNKT_FX -> withPreset(HeadUnitPreset.SONY).copy(preset = preset, navigation = true)
        // The navigation units of the facelift: one disc, Bluetooth with the voice control, USB and iPod, no DAB
        HeadUnitPreset.BLAUPUNKT_NX, HeadUnitPreset.FORD_MCA ->
            withPreset(HeadUnitPreset.SONY).copy(preset = preset, navigation = true, dab = false)
    }

    /** Any change of a device makes the profile its own; the devices are what the cluster is told. */
    fun customized(): HeadUnitProfile = if (preset == HeadUnitPreset.CUSTOM) this else copy(preset = HeadUnitPreset.CUSTOM)

    /** The profile as one word of the settings: the unit, the switches behind it, the disc of the changer and the discs that stand in it. */
    fun encode(): String = (listOf(preset, cdText, changer, phone, dab, navigation, aux, usb, ipod) + changerDisc + Frames.changerMagazine(changerDiscs)).joinToString(",")

    companion object {
        /** The inputs of 4DC: bit 3 "Line In", bit 5 the iPod, bit 6 the USB. */
        private const val AUX_BASE = 0x08
        private const val IPOD_MODULE = 0x20
        private const val USB_MODULE = 0x40

        /** Every slot of the magazine of the changer. */
        val CHANGER_DISCS: Set<Int> = (1..6).toSet()

        fun decode(text: String?): HeadUnitProfile {
            // The unit goes first; an unknown or a shorter word is the default, as after an update of the app.
            // Nine parts come from a version before the disc of the changer was kept: there it is the first disc, and every
            // disc stands in the magazine — as with ten; with eleven the last part is byte 2 of 2DA, the discs that stand in it
            val parts = text?.split(",")?.takeIf { it.size == 9 || it.size == 10 || it.size == 11 } ?: return HeadUnitProfile()
            val unit = HeadUnitPreset.entries.firstOrNull { it.name == parts[0] } ?: return HeadUnitProfile()
            val on = parts.drop(1).take(8).map { it == "true" }
            val disc = parts.getOrNull(9)?.toIntOrNull()?.coerceIn(1, 6) ?: 1
            val magazine = parts.getOrNull(10)?.toIntOrNull() ?: Frames.changerMagazine(CHANGER_DISCS)
            return HeadUnitProfile(unit, on[0], on[1], on[2], on[3], on[4], on[5], on[6], on[7], changerDisc = disc,
                changerDiscs = CHANGER_DISCS.filter { magazine and (1 shl (it + 1)) != 0 }.toSet())
        }
    }
}
