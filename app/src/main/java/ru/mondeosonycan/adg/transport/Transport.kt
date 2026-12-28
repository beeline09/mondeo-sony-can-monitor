package ru.mondeosonycan.adg.transport

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface TransportStatus {
    /** The link is not being set up: nothing is chosen or the work has not started yet. */
    data object Idle : TransportStatus
    data object Connecting : TransportStatus
    data object Connected : TransportStatus

    /** The user has to allow access to the device. */
    data object PermissionRequired : TransportStatus

    /** The chosen device is not attached or reachable right now. */
    data object WaitingForDevice : TransportStatus
    data class Error(val message: String) : TransportStatus
}

/** A link to the adapter that talks to the instrument cluster. */
interface Transport {

    val status: StateFlow<TransportStatus>

    /**
     * The lines the adapter sent, without their line endings: its ping as JSON every two seconds,
     * and the frames the cluster asks the head unit with, as `CH <id> <bytes>`, see ClusterFrame.
     * When the reader is faster than the takers, the oldest lines are dropped.
     */
    val incoming: SharedFlow<String>

    /** Tries to open the link. Returns true when it is open, a failure is reported through [status]. */
    suspend fun connect(): Boolean

    /**
     * Writes one frame to the cluster. The line ending is added by the transport. Returns the number the
     * adapter knows the command by in protocol v2 (its result comes as `TR <number> …`), or -1 with the text protocol.
     */
    suspend fun send(frame: String): Int

    suspend fun close()
}
