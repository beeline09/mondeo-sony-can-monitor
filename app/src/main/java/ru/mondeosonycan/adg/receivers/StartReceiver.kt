package ru.mondeosonycan.adg.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ru.mondeosonycan.adg.container
import ru.mondeosonycan.adg.services.EndlessService

/**
 * Starts the emulator service after a reboot when it was running before.
 *
 * The intent filter of this receiver lists many more actions, kept from the original app: on
 * head units they make the system create the app process on all kinds of events, and the process
 * start is another chance to get the service up.
 */
class StartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && context.container.settings.isServiceEnabled) {
            EndlessService.start(context)
        }
    }
}
