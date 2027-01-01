package ru.mondeosonycan.adg.protocol

/**
 * The pages of the app in the order of its tabs. A page that chooses what the cluster shows carries
 * its [Mode] — the page «Music» several, see [MusicSource]; the settings pages and the console leave the
 * mode as it is.
 *
 * The cluster can ask for a page with its own keys, see `ClusterLink.tab`: the app shows the same page then.
 */
enum class Destination(val mode: Mode?) {
    OFF(Mode.OFF),
    MP3(Mode.CD_MP3),
    RADIO(Mode.RADIO),
    NAVIGATION(null),
    VOLUMES(null),
    PHONE(Mode.PHONE),
    HEAD_UNIT(null),
    CONSOLE(null),
    ;

    companion object {
        /** The page that shows what the cluster shows in this [mode]; null where none does. The disc, the module and the input are the page «Music». */
        fun of(mode: Mode?): Destination? = when (mode) {
            Mode.OFF -> OFF
            Mode.CD_MP3, Mode.BT_MUSIC, Mode.AUX, Mode.USB -> MP3
            Mode.RADIO -> RADIO
            Mode.PHONE -> PHONE
            Mode.MOD_MENU, null -> null
        }
    }
}
