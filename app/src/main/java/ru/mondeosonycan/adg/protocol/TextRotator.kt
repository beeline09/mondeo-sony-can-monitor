package ru.mondeosonycan.adg.protocol

import kotlin.math.min

/**
 * Steps through a long text in 8-character pieces, one piece per call, so a text that doesn't fit
 * the line of the cluster can still be read. The advance logic is the one of the original app.
 */
class TextRotator {

    private var current = ""

    /** Returns the piece to show for the [text]. A blank [text] restarts the rotation. */
    fun next(text: String): String {
        if (text.isBlank()) {
            current = ""
            return ""
        }
        if (current.isBlank()) {
            current = text.substring(0, min(8, text.length))
            return current
        }

        val pieces = text.chunked(8)
        if (pieces.size > 1 && current == pieces[pieces.size - 1]) {
            current = pieces[0]
            return current
        }
        for (index in pieces.indices) {
            if (pieces[index].contains(current) && index < pieces.size - 1) {
                current = pieces[index + 1]
                break
            } else if (index == pieces.size - 1) {
                current = pieces[0]
                break
            }
        }
        return current
    }
}
