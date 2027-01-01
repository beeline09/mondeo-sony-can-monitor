package ru.mondeosonycan.modmenu.model

/** The icons of the mod's library by name, for the trees that name them (DefaultTree). */
object BuiltInIcons {
    fun id(name: String): Int = when (name) {
        "radio" -> 12; "fm" -> 13; "track" -> 14; "folder" -> 15; "youtube" -> 16; "yandex" -> 17; "music" -> 18
        "cam_front" -> 19; "cam_back" -> 20; "hud" -> 21; "gear" -> 22; "phone" -> 23; "star" -> 24; "playlist" -> 25
        else -> 0
    }
}
