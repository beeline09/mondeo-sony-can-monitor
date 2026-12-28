package ru.mondeosonycan.adg.transport

import android.content.Context
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.settings.ConnectionSettings
import ru.mondeosonycan.adg.settings.ConnectionType

data class ConnectionState(
    val settings: ConnectionSettings = ConnectionSettings(),
    val status: TransportStatus = TransportStatus.Idle,
) {
    val isConnected: Boolean
        get() = status is TransportStatus.Connected
}

/**
 * The link state in words, shared by the notification of the service and the status chip of the UI.
 * A connected link says which protocol the adapter speaks: v2 or the old text one.
 */
fun ConnectionState.describe(context: Context, v2: Boolean? = null): String = when (val current = status) {
    TransportStatus.Idle -> context.getString(
        if (settings.hasDevice) R.string.status_waiting else R.string.status_not_configured
    )
    TransportStatus.Connecting -> context.getString(R.string.status_connecting)
    TransportStatus.Connected -> context.getString(
        when (settings.type) {
            ConnectionType.USB -> R.string.status_connected_usb
            ConnectionType.BLUETOOTH -> R.string.status_connected_bluetooth
            else -> R.string.status_connected_stand
        }
    ) + if (v2 == null) "" else context.getString(if (v2) R.string.status_protocol_v2 else R.string.status_protocol_v1)
    TransportStatus.PermissionRequired -> context.getString(
        if (settings.type == ConnectionType.USB) R.string.status_usb_permission else R.string.status_bluetooth_permission
    )
    TransportStatus.WaitingForDevice -> context.getString(R.string.status_waiting)
    is TransportStatus.Error -> context.getString(R.string.status_connection_error, current.message)
}
