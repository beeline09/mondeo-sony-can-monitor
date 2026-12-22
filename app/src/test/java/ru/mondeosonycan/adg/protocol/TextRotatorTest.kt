package ru.mondeosonycan.adg.protocol

import org.junit.Assert.assertEquals
import org.junit.Test

class TextRotatorTest {

    private val rotator = TextRotator()

    @Test
    fun `a text that fits is shown as it is`() {
        assertEquals("Улица", rotator.next("Улица"))
        assertEquals("Улица", rotator.next("Улица"))
        assertEquals("12345678", rotator.next("12345678"))
    }

    @Test
    fun `a long text is shown in pieces of 8, then from the start again`() {
        // The pieces are the frames the original app sent for this street name
        val text = "Улица Ленина, поворот направо и прямо"
        assertEquals(listOf("Улица Ле", "нина, по", "ворот на", "право и ", "прямо", "Улица Ле", "нина, по"),
            List(7) { rotator.next(text) })
    }

    @Test
    fun `pieces are cut out of the raw text, whatever is in them`() {
        // What is in a piece, like the long dash here, is dealt with when the piece is sent
        val text = "Улица Ленина — дом 10, потом направо"
        assertEquals("Улица Ле", rotator.next(text))
        assertEquals("нина — д", rotator.next(text))
        assertEquals("ом 10, п", rotator.next(text))
    }

    @Test
    fun `a blank text restarts the rotation`() {
        rotator.next("Очень длинный текст")
        assertEquals("", rotator.next(""))
        assertEquals("Новый те", rotator.next("Новый текст"))
    }

    @Test
    fun `a changed text goes on from its beginning when the old piece is not in it`() {
        assertEquals("Старая у", rotator.next("Старая улица"))
        assertEquals("Новая ул", rotator.next("Новая улица"))
    }

    @Test
    fun `two texts have their own rotation`() {
        val other = TextRotator()
        assertEquals("Первый т", other.next("Первый текст"))
        assertEquals("Второй т", other.next("Второй текст"))
        assertEquals("екст", other.next("Второй текст"))
    }
}
