package ru.mondeosonycan.adg.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrowsTest {

    @Test
    fun `the arrows are in the order the cluster numbers them, like in the original app`() {
        assertEquals(57, Arrows.all.size)
        assertEquals("cc0c", Arrows.all[0].code)
        assertEquals("0103", Arrows.all[1].code)
        assertEquals("b603", Arrows.all[6].code)
        assertEquals("a60c", Arrows.all[18].code)
        assertEquals("0110", Arrows.all[37].code)
        assertEquals("0123", Arrows.all[56].code)
        assertEquals(Arrows.all.size, Arrows.all.map { it.code.lowercase() }.toSet().size)
    }

    @Test
    fun `pictures of the arrows are named after their codes`() {
        assertEquals("arrows/0103.jpg", Arrows.all[1].assetName)
    }

    @Test
    fun `icons of yandex navigator`() {
        assertEquals(1, Arrows.forNavigatorIcon("notification_straight"))
        assertEquals(3, Arrows.forNavigatorIcon("notification_left"))
        assertEquals(6, Arrows.forNavigatorIcon("notification_right"))
        assertEquals(16, Arrows.forNavigatorIcon("notification_uturn_right"))
        assertEquals(22, Arrows.forNavigatorIcon("notification_enter_roundabout"))
        assertEquals(38, Arrows.forNavigatorIcon("notification_finish"))
        // Icons that are no maneuver leave the arrow alone
        assertNull(Arrows.forNavigatorIcon("notification_icon"))
        // Leaving a roundabout has no arrow: the original app sent -1, and so does this one
        assertEquals(-1, Arrows.forNavigatorIcon("notification_leave_roundabout"))
        assertTrue(Arrows.all.none { it.code.contains("060C", ignoreCase = true) })
    }
}
