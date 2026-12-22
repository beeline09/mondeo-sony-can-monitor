package ru.mondeosonycan.adg.source

import android.app.Notification
import android.content.res.Resources
import android.graphics.drawable.Icon
import android.os.Build
import ru.mondeosonycan.adg.protocol.Arrows
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.NavigationState

/** Reads the guidance of Yandex Navigator from its notification and shows it on the cluster. */
class NavigationSource(private val store: EmulatorStore) {

    /** The package Yandex Navigator is installed under. */
    companion object {
        const val NAVIGATOR_PACKAGE = "ru.yandex.yandexnavi"
        private val RESOURCE_ID_IN_TEXT = Regex("""id=(0x[0-9a-fA-F]+)""")
    }

    /** Called for every notification of the navigator, as long as its resources can be read. */
    fun onNavigatorNotification(notification: Notification, resources: Resources) {
        val iconName = notification.smallIcon
            ?.let { resourceName(it, resources) }
            ?.substringAfterLast('/')
            ?: return

        // The title is the distance to the maneuver, like "300 м" or "1,5 км"
        val distanceText = (notification.extras.getString(Notification.EXTRA_TITLE) ?: "").replace(",", ".")
        val text = notification.extras.getString(Notification.EXTRA_TEXT) ?: ""
        var distance = 0.0
        var inKilometers = false
        if (distanceText.isNotBlank()) {
            val words = distanceText.split(" ")
            for (index in words.indices) {
                if (index == 0) {
                    distance = words[0].toDoubleOrNull() ?: 0.0
                } else if (words[index] != " ") {
                    inKilometers = words[index].contains("км")
                }
            }
        }
        val kilometers = if (inKilometers) distance else distance / 1000.00

        store.updateNavigation {
            it.copy(
                started = true,
                text = text,
                showDistanceToAction = true,
                distanceToAction = kilometers.coerceIn(0.0, NavigationState.MAX_DISTANCE_TO_ACTION),
            )
        }
        // Icons that don't describe a maneuver leave the arrow as it is
        Arrows.forNavigatorIcon(iconName)?.let { arrow ->
            store.updateNavigation { it.copy(arrow = arrow) }
        }
    }

    /** The user dismissed the notification of the navigator, or the route is over. */
    fun stop() = store.stopNavigation()

    /**
     * Name of the resource the icon was built from, or null if it can't be resolved.
     * [Icon.getResId] only exists from Android 9; on older versions the id is taken from the
     * text form of the icon, like `Icon(typ=RESOURCE pkg=ru.yandex.yandexnavi id=0x7f08012a)`.
     */
    private fun resourceName(icon: Icon, res: Resources): String? {
        val resId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            icon.resId
        } else {
            RESOURCE_ID_IN_TEXT.find(icon.toString())?.groupValues?.get(1)?.toIntOrNull(16)
        } ?: return null
        return try {
            res.getResourceName(resId)
        } catch (e: Resources.NotFoundException) {
            null
        }
    }
}
