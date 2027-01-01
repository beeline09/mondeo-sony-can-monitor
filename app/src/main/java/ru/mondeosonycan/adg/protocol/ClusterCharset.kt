package ru.mondeosonycan.adg.protocol

/** The font of the cluster: the table lives in the modmenu module now, this keeps the old name for the protocol code. */
internal object ClusterCharset {
    fun encode(text: String): ByteArray = ru.mondeosonycan.modmenu.cluster.ClusterCharset.encode(text)
    fun truncate(text: String, maxBytes: Int): String = ru.mondeosonycan.modmenu.cluster.ClusterCharset.truncate(text, maxBytes)
}
