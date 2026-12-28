package ru.mondeosonycan.adg.protocol

/** The bytes as two capital signs each, the way the adapter writes them (a byte is signed in Kotlin). */
internal fun hexOf(bytes: ByteArray): String = bytes.joinToString(" ") { "%02X".format(it.toInt() and 0xFF) }

/** A frame the cluster put on the bus, as the adapter forwards it to the app. */
internal data class ClusterFrame(val id: Int, val bytes: ByteArray) {

    operator fun get(index: Int): Int = bytes[index].toInt() and 0xFF

    /** Bits [low]..[high] of the byte [index]; bit 0 is the least significant one. */
    fun bits(index: Int, low: Int, high: Int = low): Int {
        val mask = (1 shl (high - low + 1)) - 1
        return (this[index] shr low) and mask
    }

    /** The big-endian word of the bytes [highIndex] and [lowIndex]. */
    fun word(highIndex: Int, lowIndex: Int): Int = (this[highIndex] shl 8) or this[lowIndex]

    fun hex(): String = hexOf(bytes)

    override fun equals(other: Any?): Boolean = other is ClusterFrame && other.id == id && other.bytes.contentEquals(bytes)

    override fun hashCode(): Int = id * 31 + bytes.contentHashCode()

    companion object {

        /** The cluster's bus carries 11-bit ids. */
        const val ID_MAX = 0x7FF

        /**
         * The line `CH <id> <bytes>` of the adapter, or null for anything else: its ping, an error text,
         * an echo. Spaces between the bytes may be any number.
         */
        fun parse(line: String): ClusterFrame? {
            if (!line.startsWith("CH ")) return null
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.size < 4) return null
            val id = parts[1].toIntOrNull(16) ?: return null
            if (id > ID_MAX) return null
            val bytes = ByteArray(parts.size - 2)
            for (i in bytes.indices) {
                // Every byte is two signs, as the adapter writes them
                val sign = parts[i + 2]
                if (sign.length != 2) return null
                bytes[i] = (sign.toIntOrNull(16) ?: return null).toByte()
            }
            return ClusterFrame(id, bytes)
        }
    }
}
