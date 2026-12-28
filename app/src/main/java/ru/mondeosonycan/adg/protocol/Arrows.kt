package ru.mondeosonycan.adg.protocol

/** Arrows the cluster can show. The index in this list is what the `NA` frame carries. */
object Arrows {

    data class Arrow(val code: String, val description: String) {
        /** Name of the picture in the app assets: decoded from the cluster firmware, 106×143 with a transparent background. */
        val assetName: String
            get() = "arrows/$code.png"
    }

    val all: List<Arrow> = listOf(
        Arrow(code = "cc0c", description = "Пустой экран"),
        Arrow(code = "0103", description = "Прямо"),
        Arrow(code = "0c03", description = "Налево 45º"),
        Arrow(code = "3603", description = "Налево 90º"),
        Arrow(code = "4c03", description = "Налево 135º"),
        Arrow(code = "8c03", description = "Направо 135º"),
        Arrow(code = "b603", description = "Направо 90º"),
        Arrow(code = "cc03", description = "Направо 45º"),
        Arrow(code = "0106", description = "Перестроение в левый ряд"),
        Arrow(code = "a006", description = "Перестроение в правый ряд"),
        Arrow(code = "0009", description = "Движение вперед. Съезды с обеих сторон."),
        Arrow(code = "0107", description = "Держитесь левого ряда"),
        Arrow(code = "a007", description = "Держитесь правого ряда"),
        Arrow(code = "0109", description = "Поверните налево"),
        Arrow(code = "a009", description = "Поверните направо"),
        Arrow(code = "0104", description = "Разворот с левой полосы"),
        Arrow(code = "0105", description = "Разворот с правой полосы"),
        Arrow(code = "9b0c", description = "Круговое движение 1"),
        Arrow(code = "a60c", description = "Круговое движение 2"),
        Arrow(code = "b60c", description = "Круговое движение 3"),
        Arrow(code = "db0c", description = "Круговое движение 4"),
        Arrow(code = "e60c", description = "Круговое движение 5"),
        Arrow(code = "f60c", description = "Круговое движение 6"),
        Arrow(code = "1b0c", description = "Круговое движение 7"),
        Arrow(code = "260c", description = "Круговое движение 8"),
        Arrow(code = "360c", description = "Круговое движение 9"),
        Arrow(code = "5b0c", description = "Круговое движение 10"),
        Arrow(code = "660c", description = "Круговое движение 11"),
        Arrow(code = "760c", description = "Круговое движение 12"),
        Arrow(code = "a00e", description = "Квадратное движение 1"),
        Arrow(code = "a80e", description = "Квадратное движение 2"),
        Arrow(code = "b80e", description = "Квадратное движение 3"),
        Arrow(code = "c80e", description = "Квадратное движение 4"),
        Arrow(code = "d80e", description = "Квадратное движение 5"),
        Arrow(code = "e80e", description = "Квадратное движение 6"),
        Arrow(code = "080e", description = "Квадратное движение 7"),
        Arrow(code = "000e", description = "Квадратное движение 8"),
        Arrow(code = "0110", description = "Компас"),
        Arrow(code = "0113", description = "Финиш"),
        Arrow(code = "0120", description = "Напр.движ. 0º (Север)"),
        Arrow(code = "0c20", description = "Напр.движ. 22.5º"),
        Arrow(code = "1b20", description = "Напр.движ. 45º (С-З)"),
        Arrow(code = "2620", description = "Напр.движ. 67.5º"),
        Arrow(code = "3620", description = "Напр.движ. 90º (Запад)"),
        Arrow(code = "4c20", description = "Напр.движ. 112.5º"),
        Arrow(code = "5b20", description = "Напр.движ. 135º (Ю-З)"),
        Arrow(code = "6620", description = "Напр.движ. 157.5º"),
        Arrow(code = "7620", description = "Напр.движ. 180º (Юг)"),
        Arrow(code = "8c20", description = "Напр.движ. 202.5º"),
        Arrow(code = "9b20", description = "Напр.движ. 225º (Ю-В)"),
        Arrow(code = "a620", description = "Напр.движ. 247.5º"),
        Arrow(code = "b620", description = "Напр.движ. 270º (Восток)"),
        Arrow(code = "cc20", description = "Напр.движ. 292.5º"),
        Arrow(code = "db20", description = "Напр.движ. 315º (С-В)"),
        Arrow(code = "e620", description = "Напр.движ. 337.5º"),
        Arrow(code = "f620", description = "Напр.движ. 360º (Север)"),
        Arrow(code = "0123", description = "Песочные часы"),
    )

    /** Part of the arrow code that Yandex Navigator names its notification icons with. */
    private val navigatorIcons = mapOf(
        "notification_uturn_right" to "0105",
        "notification_uturn_left" to "0104",
        "notification_straight" to "0103",
        "notification_slight_right" to "A006",
        "notification_slight_left" to "0106",
        "notification_right" to "B603",
        "notification_left" to "3603",
        "notification_leave_roundabout" to "060C",
        "notification_hard_right" to "8C03",
        "notification_hard_left" to "4C03",
        "notification_fork_right" to "A006",
        "notification_fork_left" to "0106",
        "notification_finish" to "0113",
        "notification_exit_right" to "A009",
        "notification_exit_left" to "0109",
        "notification_enter_roundabout" to "F60C",
    )

    /**
     * Index of the arrow for a notification icon of Yandex Navigator, given by the icon's resource name.
     * Null for icons that don't describe a maneuver. The icon of leaving a roundabout has no arrow
     * in this list, so it yields -1, exactly as the original app sent it.
     */
    fun forNavigatorIcon(iconName: String): Int? {
        val codePart = navigatorIcons[iconName] ?: return null
        return all.indexOfFirst { it.code.uppercase().contains(codePart) }
    }
}
