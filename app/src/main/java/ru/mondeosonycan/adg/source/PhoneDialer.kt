package ru.mondeosonycan.adg.source

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat

/** Dials on the phone what the cluster asked for with OK on a line or with «Перезвонить». */
object PhoneDialer {

    /** Dials [number] at once when [direct] and the phone allows it; otherwise opens its dialer with the number typed in. */
    fun dial(context: Context, number: String, direct: Boolean) {
        val uri = Uri.parse("tel:${number.filter { it.isDigit() || it in "+*#" }}")
        val allowed = direct && ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        val intent = Intent(if (allowed) Intent.ACTION_CALL else Intent.ACTION_DIAL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: RuntimeException) {
            // There is nothing on the phone to dial with: the number is in the console of the app all the same
        }
    }
}
