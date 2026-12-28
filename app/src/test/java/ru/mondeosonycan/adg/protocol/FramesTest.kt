package ru.mondeosonycan.adg.protocol

import org.junit.Assert.assertEquals
import org.junit.Test

class FramesTest {

    @Test
    fun `mode frames`() {
        assertEquals("M0", Frames.modeOff())
        assertEquals("M1", Frames.modeRadio())
        assertEquals("M2", Frames.modeCd())
        assertEquals("M4", Frames.modeAux())
    }

    @Test
    fun `radio band, traffic announcement and station`() {
        assertEquals("RM0", Frames.radioMode(RadioBand.FM1))
        assertEquals("RM3", Frames.radioMode(RadioBand.FM_AST))
        assertEquals("RM4", Frames.radioMode(RadioBand.MW))
        assertEquals("RM5", Frames.radioMode(RadioBand.LW))

        assertEquals("RT0", Frames.radioTrafficAnnouncement(false))
        assertEquals("RT1", Frames.radioTrafficAnnouncement(true))

        assertEquals("RC1", Frames.radioStation(1))
        assertEquals("RC30", Frames.radioStation(30))
    }

    @Test
    fun `fm frequency is sent as is from 76 MHz and as 76_00 below`() {
        assertEquals("RFF101.5", Frames.radioFrequency(101.5))
        assertEquals("RFF76.0", Frames.radioFrequency(76.0))
        assertEquals("RFF108.0", Frames.radioFrequency(108.0))
        assertEquals("RFF76.00", Frames.radioFrequency(75.95))
        assertEquals("RFF76.00", Frames.radioFrequency(65.0))
    }

    @Test
    fun `medium wave frequency`() {
        assertEquals("RFA531", Frames.radioFrequencyMw(531))
    }

    @Test
    fun `track numbers`() {
        assertEquals("CN3", Frames.mp3Track(3))
        assertEquals("CC12", Frames.mp3Tracks(12))
    }

    @Test
    fun `text frames carry up to 19 characters of the prepared text`() {
        assertEquals("CTPМузыка", Frames.mp3Text("CTP", "Музыка"))
        assertEquals("CTFTrack01", Frames.mp3Text("CTF", "Track01"))
        assertEquals("CTT", Frames.mp3Text("CTT", "Unknown"))
        assertEquals("CTB", Frames.mp3Text("CTB", " "))
        assertEquals("CTA" + "a".repeat(19), Frames.mp3Text("CTA", "a".repeat(25)))
        // The dashes are replaced before cutting, so more of the text fits
        assertEquals("CTP" + "a-b".repeat(6), Frames.mp3Text("CTP", "a - b".repeat(6)))
        assertEquals("CTP" + "a" + "-".repeat(18), Frames.mp3Text("CTP", "a" + " - ".repeat(19) + "a"))
    }

    @Test
    fun `navigation frames`() {
        assertEquals("NE1", Frames.navigationEnabled(true))
        assertEquals("NE0", Frames.navigationEnabled(false))
        assertEquals("NTУлица", Frames.navigationText("Улица"))
        assertEquals("NT", Frames.navigationText(""))
        assertEquals("NA7", Frames.navigationArrow(7))
        assertEquals("NA-1", Frames.navigationArrow(-1))
        assertEquals("NB1.234", Frames.navigationDistance(1.234))
        assertEquals("ND12.5", Frames.navigationFullDistance(12.46))
        assertEquals("NM0", Frames.navigationMode(true))
        assertEquals("NM1", Frames.navigationMode(false))
    }

    @Test
    fun `levels of the head unit`() {
        assertEquals("VM0", Frames.volumeMain(0))
        assertEquals("VN30", Frames.volumeNavigation(30))
        assertEquals("VP7", Frames.volumeTelephone(7))
        assertEquals("VV1", Frames.volumeVoice(1))
        assertEquals("VT15", Frames.volumeTraffic(15))
        assertEquals(listOf("VM2", "VN3", "VP4", "VV5", "VT6"), Frames.volumes(VolumesState(2, 3, 4, 6, 5)))
    }

    @Test
    fun `rds line`() {
        assertEquals("RRАБВГДЕЁЖ", Frames.radioRds(RadioBand.FM1, 101.5, "АБВГДЕЁЖ"))
        assertEquals("RR", Frames.radioRds(RadioBand.FM1, 101.5, ""))
        assertEquals("RR", Frames.radioRds(RadioBand.FM1, 101.5, "А"))
        // FM-AST below 76 MHz shows its frequency when there is no station name
        assertEquals("RR70.00МГц", Frames.radioRds(RadioBand.FM_AST, 70.0, ""))
        assertEquals("RR", Frames.radioRds(RadioBand.FM1, 70.0, ""))
        assertEquals("RR", Frames.radioRds(RadioBand.FM_AST, 80.0, ""))
        assertEquals("RRИмя", Frames.radioRds(RadioBand.FM_AST, 70.0, "Имя"))
    }
}
