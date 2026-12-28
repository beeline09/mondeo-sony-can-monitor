package ru.mondeosonycan.adg.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmulatorStoreTest {

    private val store = EmulatorStore()

    private val radio get() = store.state.value.radio

    private val navigation get() = store.state.value.navigation

    @Test
    fun `fm frequency keeps to the 50 kHz grid`() {
        store.setFrequency(101.55)
        assertEquals(101.55, radio.frequency, 0.0)

        // Off the grid: the frequency stays where it was
        store.setFrequency(101.57)
        assertEquals(101.55, radio.frequency, 0.0)

        // Every position of the slider is accepted now: 101.05 used to fail the check in the original app
        store.setFrequency((7600 + 2505) / 100.0)
        assertEquals(101.05, radio.frequency, 1e-9)
    }

    @Test
    fun `fm frequency is clamped, and below 76 MHz any value is taken`() {
        store.setFrequency(110.0)
        assertEquals(108.0, radio.frequency, 0.0)
        store.setFrequency(60.0)
        assertEquals(65.0, radio.frequency, 0.0)
        store.setFrequency(70.03)
        assertEquals(70.03, radio.frequency, 0.0)
        store.setFrequency(Double.NaN)
        assertEquals(70.03, radio.frequency, 0.0)
    }

    @Test
    fun `medium wave frequency is clamped to 153 to 1620 kHz`() {
        store.setFrequencyMw(100)
        assertEquals(153, radio.frequencyMw)
        store.setFrequencyMw(2000)
        assertEquals(1620, radio.frequencyMw)
        store.setFrequencyMw(531)
        assertEquals(531, radio.frequencyMw)
    }

    @Test
    fun `rds line is prepared for the cluster`() {
        store.setRds("АБВГДЕЁЖ")
        assertEquals("АБВГДЕЁЖ", radio.rds)
        // Cut to 8 characters first, then cleaned: the ninth one is not shifted in
        store.setRds("Длинное имя станции")
        assertEquals("Длинное", radio.rds)
        store.setRds("<Нет>")
        assertEquals("Нет", radio.rds)
    }

    @Test
    fun `station number is clamped to 1 to 30`() {
        store.setStationNumber(31)
        assertEquals(30, radio.stationNumber)
        store.setStationNumber(0)
        assertEquals(1, radio.stationNumber)
        store.setStationNumber(7)
        assertEquals(7, radio.stationNumber)
    }

    @Test
    fun `distances are clamped to what the cluster can show`() {
        store.setDistanceToAction(700.0)
        assertEquals(655.35, navigation.distanceToAction, 0.0)
        store.setDistanceToAction(-1.0)
        assertEquals(0.0, navigation.distanceToAction, 0.0)
        store.setDistanceToAction(Double.NaN)
        assertEquals(0.0, navigation.distanceToAction, 0.0)
        store.setDistanceToAction(1.234)
        assertEquals(1.234, navigation.distanceToAction, 0.0)

        store.setFullDistance(70_000.0)
        assertEquals(6553.5, navigation.fullDistance, 0.0)
        store.setFullDistance(-5.0)
        assertEquals(0.0, navigation.fullDistance, 0.0)

        store.setRouteProgress(150)
        assertEquals(100, navigation.routeProgress)
        store.setRouteProgress(-1)
        assertEquals(0, navigation.routeProgress)
    }

    @Test
    fun `stopping the navigation clears it`() {
        store.updateNavigation { it.copy(started = true, text = "Улица") }
        store.stopNavigation()
        assertEquals(NavigationState(), navigation)
    }

    @Test
    fun `volumes are clamped to 0 to 30`() {
        store.setVolume { VolumesState(main = 45, navigation = -3, telephone = 15, traffic = 30, voice = 0) }
        assertEquals(VolumesState(main = 30, navigation = 0, telephone = 15, traffic = 30, voice = 0), store.state.value.volumes)
    }

    @Test
    fun `modes are switched by the tabs and by the head unit alike`() {
        store.setMode(Mode.RADIO)
        store.setMode(Mode.BT_MUSIC)
        assertEquals(Mode.BT_MUSIC, store.state.value.mode)
        // The navigation and the mode are parts of one state, so a change of one keeps the other
        assertTrue(store.state.value.navigation == NavigationState())
    }

    @Test
    fun `mp3 fields are changed one at a time`() {
        store.updateMp3 { it.copy(fileName = "Track01") }
        assertEquals(Mp3State(fileName = "Track01"), store.state.value.mp3)
    }

    @Test
    fun `bands`() {
        assertEquals(0, RadioBand.FM1.code)
        assertEquals(3, RadioBand.FM_AST.code)
        assertEquals(5, RadioBand.LW.code)
        assertTrue(RadioBand.FM_AST.isFm)
        assertTrue(!RadioBand.MW.isFm)
    }
}
