package ru.mondeosonycan.adg.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Opens a navigator for what the user chose in the menu «Навигация» of the cluster. Yandex Navigator
 * comes first: it is the one the app reads the guidance from. Without it any maps app is asked for the
 * place, and a device without one is told so.
 */
internal object NavigatorLauncher {

    /**
     * Looks [target] up in the navigator — an address or the name of a place — and shows it; with an
     * empty [target] the navigator is merely opened. Tells whether an app took it.
     */
    fun open(context: Context, target: String): Boolean {
        val query = target.trim()
        val addresses = when {
            query.isEmpty() -> listOf("yandexnavi://map")
            // The scheme of Yandex Navigator; `geo` is understood by every maps app
            else -> listOf("yandexnavi://search?text=${Uri.encode(query)}", "geo:0,0?q=${Uri.encode(query)}")
        }
        for (address in addresses) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)))
                return true
            } catch (missing: ActivityNotFoundException) {
                // No app for this address on the device: the next one
            }
        }
        return false
    }
}
