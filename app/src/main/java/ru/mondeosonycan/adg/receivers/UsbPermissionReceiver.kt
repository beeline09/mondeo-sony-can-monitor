package ru.mondeosonycan.adg.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbManager
import ru.mondeosonycan.adg.BuildConfig
import ru.mondeosonycan.adg.container

/** Receives the answer of the user to a USB access request. */
class UsbPermissionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_GRANT_USB) return
        context.container.connection.onUsbPermission(
            granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false),
        )
    }

    companion object {
        const val ACTION_GRANT_USB = BuildConfig.APPLICATION_ID + ".GRANT_USB"
    }
}
