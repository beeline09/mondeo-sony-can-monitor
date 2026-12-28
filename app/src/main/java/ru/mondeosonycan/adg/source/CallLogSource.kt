package ru.mondeosonycan.adg.source

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.mondeosonycan.adg.protocol.CallLists
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.PhoneCall
import ru.mondeosonycan.adg.protocol.PhoneState

/**
 * The lists of calls of the cluster out of the call log of the phone: the last [PhoneState.CALLS_MAX] calls
 * of every kind, the newest first. It takes the permission to read the log; without it the lists stay what
 * they are — the sample ones. The log is read when the tab «Телефон» takes it, and again every time the
 * cluster asks for a list, so that a call just made is in it.
 */
class CallLogSource(private val context: Context, private val store: EmulatorStore) {

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED

    /** Reads the log and keeps what came out; false when there is no permission or the phone did not give the log. */
    suspend fun read(): Boolean {
        val lists = query() ?: return false
        store.updatePhone { it.copy(calls = lists) }
        return true
    }

    private suspend fun query(): CallLists? = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext null
        val incoming = ArrayList<PhoneCall>()
        val outgoing = ArrayList<PhoneCall>()
        val missed = ArrayList<PhoneCall>()
        try {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.TYPE),
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )?.use { cursor ->
                val nameColumn = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
                val numberColumn = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val typeColumn = cursor.getColumnIndex(CallLog.Calls.TYPE)
                while (cursor.moveToNext() && (incoming.size < PhoneState.CALLS_MAX || outgoing.size < PhoneState.CALLS_MAX || missed.size < PhoneState.CALLS_MAX)) {
                    val number = cursor.getString(numberColumn)?.trim().orEmpty()
                    if (number.isEmpty()) continue
                    val call = PhoneCall(number, cursor.getString(nameColumn)?.trim().orEmpty())
                    val list = when (cursor.getInt(typeColumn)) {
                        CallLog.Calls.INCOMING_TYPE -> incoming
                        CallLog.Calls.OUTGOING_TYPE -> outgoing
                        CallLog.Calls.MISSED_TYPE -> missed
                        else -> continue
                    }
                    if (list.size < PhoneState.CALLS_MAX) list += call
                }
            }
        } catch (e: RuntimeException) {
            // The log is there to read or it is not: a list the phone would not give stays as it was
            return@withContext null
        }
        CallLists(incoming = incoming, outgoing = outgoing, missed = missed)
    }
}
