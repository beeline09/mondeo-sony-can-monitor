package ru.mondeosonycan.adg.protocol

/**
 * The pages of the app in the order of its tabs. A page that chooses what the cluster shows carries
 * its [Mode]; the settings pages and the console leave the mode as it is.
 *
 * The cluster can ask for a page with its own keys, see `ClusterLink.tab`: the app shows the same page then.
 */
enum class Destination(val mode: Mode?) {
    OFF(Mode.OFF),
    MP3(Mode.CD_MP3),
    RADIO(Mode.RADIO),
    NAVIGATION(null),
    VOLUMES(null),
    AUX(Mode.AUX),
    USB(Mode.USB),
    PHONE(Mode.PHONE),
    HEAD_UNIT(null),
    CONSOLE(null),
}
