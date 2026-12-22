package ru.mondeosonycan.adg.protocol

import org.junit.Assert.assertEquals
import org.junit.Test

class ConversTextTest {

    @Test
    fun `unknown artist and long dashes are replaced`() {
        assertEquals("Artist-X", "UnknownArtist-X".toConversText())
        assertEquals("", "Unknown".toConversText())
        assertEquals("a-b", "a — b".toConversText())
        assertEquals("a-b", "a - b".toConversText())
        assertEquals("a-b", "a -b".toConversText())
        assertEquals("a-b", "a- b".toConversText())
        assertEquals("Й", "И\u0306".toConversText())
        assertEquals("a-b-c-d-e", "a — b - c- d -e".toConversText())
    }

    @Test
    fun `replacements are safe to apply twice`() {
        val once = "a — b - c- d -e".toConversText()
        assertEquals(once, once.toConversText())
    }

    @Test
    fun `rds line is cut to 8 characters before the unsupported ones are dropped`() {
        assertEquals("АБВГДЕЁЖ", "АБВГДЕЁЖ".toRdsText())
        // The ninth character is cut first, so the rest is not shifted in
        assertEquals("АБВГДЕЁ", "АБВГД ЕЁЖ".toRdsText())
        assertEquals("", "[]{};:".toRdsText())
        assertEquals("A1*+-", "A1*+-".toRdsText())
        assertEquals("ёйËЁЙ", "ёйËЁЙ".toRdsText())
    }
}
