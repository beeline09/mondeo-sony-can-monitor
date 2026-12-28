package ru.mondeosonycan.adg.protocol

/**
 * Puts together the messages the cluster sends as ISO-TP frames: one of up to seven bytes is a single
 * frame; a longer one is a first frame with its length in the two bytes of its header, and numbered
 * frames of seven bytes after it. The numbered frames come once the sender has its flow control
 * — `30 <frames a block> <gap in ms>` — which [accept] asks for with [onFirstFrame] the moment the first
 * frame comes: the cluster does not go on without it (seen on the stand, 2026-12-27: a request of nine
 * bytes stood at its first frame until the flow control was answered on 0x4C6). A frame out of order
 * drops the message it belonged to; the cluster asks anew when it gets no answer.
 */
internal class IsotpReceiver {
    private var message = ByteArray(0)
    private var received = 0

    /** The number, in the low nibble of the frame, of the numbered frame that comes next. */
    private var expected = 0

    /** Feeds one frame; returns the message once its last frame came, and null for every other. */
    suspend fun accept(frame: ClusterFrame, onFirstFrame: suspend () -> Unit): ByteArray? = when (frame[0] shr 4) {
        SINGLE -> if (frame[0] in 1..7) frame.bytes.copyOfRange(1, 1 + frame[0]) else null
        FIRST -> {
            val length = frame.bits(0, 0, 3) shl 8 or frame[1]
            if (length < 8) {
                null
            } else {
                message = ByteArray(length)
                received = 0
                expected = 1
                // Six bytes of the message follow the two of the header
                append(frame, 2, 6)
                onFirstFrame()
                null
            }
        }
        CONSECUTIVE -> {
            if (frame.bits(0, 0, 3) != expected) {
                message = ByteArray(0)
                null
            } else {
                append(frame, 1, 7)
                expected = (expected + 1) and 0xF
                message.takeIf { received == it.size }?.also { message = ByteArray(0) }
            }
        }
        else -> null
    }

    /** Adds up to [count] bytes of the frame from its byte [from] to the message. */
    private fun append(frame: ClusterFrame, from: Int, count: Int) {
        val length = minOf(count, message.size - received, frame.bytes.size - from)
        for (i in 0 until length) message[received + i] = frame[from + i].toByte()
        received += length
    }

    private companion object {
        const val SINGLE = 0x0
        const val FIRST = 0x1
        const val CONSECUTIVE = 0x2
    }
}
