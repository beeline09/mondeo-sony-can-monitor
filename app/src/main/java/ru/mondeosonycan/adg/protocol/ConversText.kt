package ru.mondeosonycan.adg.protocol

/** Characters the cluster font has no glyphs for. They are dropped from the RDS line. */
private val UNSUPPORTED_RDS_CHARACTERS = "[^A-Za-z0-9А-Яа-яёйËЁЙ*+-]".toRegex()

/** Text preparation of the original app, kept as is: the cluster shows the result unchanged. */
fun String.toConversText(): String = this
    .replace("Unknown", "")
    .replace("—", "-")
    .replace(" - ", "-")
    .replace(" -", "-")
    .replace("- ", "-")
    .replace("\u0418\u0306", "\u0419")

/** The RDS line is 8 characters wide and shows only the characters of the cluster font. */
fun String.toRdsText(): String = (if (length > 8) substring(0, 8) else this)
    .replace(UNSUPPORTED_RDS_CHARACTERS, "")
    .toConversText()
