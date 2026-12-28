package ru.mondeosonycan.adg.protocol

/**
 * Where the music of the page «Music» plays from — the device the cluster shows. The library in the app is
 * the same for every one of them: the source only tells the cluster which screen to show and how it asks
 * for the list, by a tap here as by its own keys.
 */
enum class MusicSource {
    /** The disc of the head unit: the screen CD/MP3; the list is asked with 0x1F3. */
    CD,

    /** The changer of the head unit: the screen «Устр. Смены CD <n>» without a list. */
    CHANGER,

    /** The USB module: the screen «AUX - USB»; the list of the module «AUX - iPod» is asked with 0x1FC. */
    USB,

    /** The iPod of the module: the screen «AUX - iPod»; the same list through 0x1FC. */
    IPOD,

    /** The input «AUX - Line In»: a screen without a list. */
    LINE_IN;

    /** The mode the cluster is put in for this source. The changer is the disc mode with the changer switched on in the profile of the head unit. */
    val mode: Mode
        get() = when (this) {
            CD, CHANGER -> Mode.CD_MP3
            USB, IPOD -> Mode.USB
            LINE_IN -> Mode.AUX
        }
}
