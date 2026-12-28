package ru.mondeosonycan.adg.protocol

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The frames and the moments they are sent in, on the schedule of the original app.
 * The times are the virtual milliseconds from the start of the engine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EmulatorEngineTest {

    private val linkUp = MutableStateFlow(true)
    private val sent = mutableListOf<Pair<Long, String>>()

    private val cd = Mp3State(
        folderName = "Музыка", fileName = "Track01", trackName = "Песня", artistName = "Artist-X",
        albumName = "Album", tracksCount = 12, trackNumber = 3,
    )

    /** Starts the engine on a new [EmulatorStore] and runs up to the first frames. */
    private fun TestScope.startEngine(setup: EmulatorStore.() -> Unit = {}): EmulatorStore {
        val store = EmulatorStore().apply(setup)
        EmulatorEngine(store, linkUp) { sent += currentTime to it }.start(backgroundScope)
        runCurrent()
        return store
    }

    /** Runs everything that is due up to the given moment, the moment itself included. */
    private fun TestScope.until(time: Long) {
        advanceTimeBy(time - currentTime)
        runCurrent()
    }

    /** Moments a frame was sent at. */
    private fun at(frame: String) = sent.filter { it.second == frame }.map { it.first }

    /** The frames that start with a prefix, in the order they were sent. */
    private fun startingWith(prefix: String) = sent.map { it.second }.filter { it.startsWith(prefix) }

    /** The frames without the five level frames: the levels are the only ones the original app did not send. */
    private fun withoutVolumes() = sent.filterNot { it.second.startsWith("V") }

    /** The level frames with their moments. */
    private fun volumes() = sent.filter { it.second.startsWith("V") }

    @Test
    fun `nothing is sent while the link is down`() = runTest {
        linkUp.value = false
        startEngine()
        until(10_000)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun `off mode is switched off every half a second and is off every second`() = runTest {
        startEngine()
        until(1_000)
        assertEquals(listOf(0L to "NE0", 0L to "M0", 500L to "NE0", 1_000L to "NE0", 1_000L to "M0"), withoutVolumes())
    }

    @Test
    fun `cd mode sends its state every 2 seconds and the texts every second`() = runTest {
        startEngine {
            updateMp3 { cd }
            setMode(Mode.CD_MP3)
        }
        until(2_000)
        assertEquals(listOf(0L, 2_000L), at("M2"))
        assertEquals(listOf(0L, 2_000L), at("CN3"))
        assertEquals(listOf(0L, 2_000L), at("CC12"))
        // The five texts take 400 ms, and still start every second, as in the original app
        assertEquals(listOf(0L, 1_000L, 2_000L), at("CTPМузыка"))
        assertEquals(listOf(400L, 1_400L), at("CTBAlbum"))
        assertEquals(listOf(100L, 1_100L), at("CTFTrack01"))
    }

    @Test
    fun `the mode frame comes first, then the track numbers, then the texts`() = runTest {
        startEngine {
            updateMp3 { cd }
            setMode(Mode.CD_MP3)
        }
        // The level frame of the link-up goes out first: the frames of the mode start from their own coroutines
        assertEquals(listOf("VM0", "M2", "CN3", "CC12", "CTPМузыка"), sent.map { it.second }.take(5))
    }

    @Test
    fun `empty texts are sent as the bare prefixes`() = runTest {
        startEngine { setMode(Mode.CD_MP3) }
        until(500)
        assertEquals(listOf("M2", "CN1", "CC10", "CTP", "CTF", "CTT", "CTA", "CTB"), withoutVolumes().map { it.second })
    }

    @Test
    fun `radio mode in the fm band`() = runTest {
        startEngine {
            setBand(RadioBand.FM1)
            setFrequency(101.5)
            setRds("АБВГДЕЁЖ")
            setStationNumber(7)
            setMode(Mode.RADIO)
        }
        until(2_000)
        assertEquals(listOf(0L, 700L, 1_400L), at("M1"))
        assertEquals(listOf(100L, 800L, 1_500L), at("RC7"))
        assertEquals(listOf(200L, 900L, 1_600L), at("RFF101.5"))
        assertEquals(listOf(0L, 1_000L, 2_000L), at("RM0"))
        assertEquals(listOf(0L, 1_000L, 2_000L), at("RT0"))
        assertEquals(listOf(0L, 1_000L, 2_000L), at("RRАБВГДЕЁЖ"))
    }

    @Test
    fun `fm-ast below 76 MHz tells the cluster 76_00 and shows its frequency in the rds line`() = runTest {
        startEngine {
            setBand(RadioBand.FM_AST)
            setFrequency(70.0)
            setMode(Mode.RADIO)
        }
        until(300)
        assertEquals(listOf("RR70.00МГц"), startingWith("RR"))
        assertEquals(listOf("RFF76.00"), startingWith("RF"))
    }

    @Test
    fun `medium wave sends its frequency in kHz`() = runTest {
        startEngine {
            setBand(RadioBand.MW)
            setFrequencyMw(531)
            setMode(Mode.RADIO)
        }
        until(300)
        assertEquals(listOf("RM4"), startingWith("RM"))
        assertEquals(listOf("RFA531"), startingWith("RF"))
        assertEquals(listOf("RR"), startingWith("RR"))
    }

    @Test
    fun `a running navigation switches the traffic announcement on`() = runTest {
        startEngine {
            updateNavigation { it.copy(started = true) }
            setMode(Mode.RADIO)
        }
        assertEquals(listOf("RT1"), startingWith("RT"))
    }

    @Test
    fun `navigation guidance goes on top of the radio, and its text takes over the rds line`() = runTest {
        startEngine {
            setBand(RadioBand.MW)
            setFrequencyMw(531)
            setRds("Radio")
            updateNavigation { it.copy(started = true, text = "Улица Ленина, поворот направо и прямо") }
            setMode(Mode.RADIO)
        }
        until(4_400)
        assertEquals(listOf(0L, 2_000L, 4_000L), at("NE1"))
        assertEquals(listOf("NE1", "NTУлица Ле", "NA0", "NB0.0", "NM0"), startingWith("N").take(5))
        // Every two seconds the guidance is sent again, with the next piece of the street name
        assertEquals(listOf(100L to "NTУлица Ле", 2_100L to "NTнина, по", 4_100L to "NTворот на"),
            sent.filter { it.second.startsWith("NT") })
        assertEquals(listOf(300L, 2_300L, 4_300L), at("NB0.0"))
        assertEquals(listOf(400L, 2_400L, 4_400L), at("NM0"))
        assertEquals(listOf(0L, 700L, 1_400L, 2_100L, 2_800L, 3_500L, 4_200L), at("M1"))
        assertEquals(listOf(200L, 900L, 1_600L, 2_300L, 3_000L, 3_700L, 4_400L), at("RFA531"))
        // The street name is shown in pieces, the radio name is not shown while it is
        assertEquals(listOf("RRУлица Ле", "RRнина, по", "RRворот на", "RRправо и ", "RRпрямо"), startingWith("RR"))
        assertEquals(listOf("NTУлица Ле", "NTнина, по", "NTворот на"), startingWith("NT"))
    }

    @Test
    fun `a long dash in a piece of the navigation text becomes a plain one`() = runTest {
        startEngine {
            updateNavigation { it.copy(started = true, text = "Улица Ленина — дом 10, потом направо", arrow = 7, distanceToAction = 1.234) }
            setMode(Mode.CD_MP3)
        }
        until(4_100)
        assertEquals(listOf("NE1", "NTУлица Ле", "NA7", "NB1.234", "NM0"), startingWith("N").take(5))
        assertEquals(listOf("NTУлица Ле", "NTнина-д", "NTом 10, п"), startingWith("NT"))
    }

    @Test
    fun `the whole distance is sent instead of the distance to the action`() = runTest {
        startEngine {
            updateNavigation { it.copy(started = true, showDistanceToAction = false, fullDistance = 123.4) }
            setMode(Mode.AUX)
        }
        until(500)
        assertEquals(listOf("ND123.4"), startingWith("ND"))
        assertTrue(startingWith("NB").isEmpty())
        assertEquals(listOf("NM1"), startingWith("NM"))
    }

    @Test
    fun `a guidance that ends is announced once`() = runTest {
        val store = startEngine {
            updateNavigation { it.copy(started = true, text = "Test") }
            setMode(Mode.AUX)
        }
        until(2_500)
        store.stopNavigation()
        runCurrent()
        assertEquals(listOf(2_500L), at("NE0"))
        until(7_500)
        assertEquals(listOf(2_500L), at("NE0"))
        assertEquals(listOf(0L, 2_000L), at("NE1"))
    }

    @Test
    fun `switching the cluster off ends the guidance and sends none while it is off`() = runTest {
        val store = startEngine {
            updateNavigation { it.copy(started = true, text = "Test") }
            setMode(Mode.CD_MP3)
        }
        until(2_500)
        store.setMode(Mode.OFF)
        // A navigator that keeps reporting must not get through to the cluster
        store.updateNavigation { it.copy(started = true, text = "Test") }
        until(6_500)
        assertEquals(listOf(0L, 2_000L), at("NE1"))
        // The off mode starts with NE0 itself, there is no second one for the ended guidance
        assertEquals(listOf(2_500L, 3_000L, 3_500L, 4_000L, 4_500L, 5_000L, 5_500L, 6_000L, 6_500L), at("NE0"))
        assertTrue(startingWith("NT").drop(2).isEmpty())
    }

    @Test
    fun `aux mode announces itself every second`() = runTest {
        startEngine { setMode(Mode.AUX) }
        until(3_000)
        assertEquals(listOf(0L, 1_000L, 2_000L, 3_000L), at("M4"))
        assertEquals(4, withoutVolumes().size)
    }

    @Test
    fun `all five levels are told when the link comes up, and then only the ones that change`() = runTest {
        val store = startEngine { setVolume { it.copy(main = 12, navigation = 3) } }
        until(1_000)
        assertEquals(
            listOf(0L to "VM12", 100L to "VN3", 200L to "VP0", 300L to "VV0", 400L to "VT0"),
            volumes(),
        )
        store.setVolume { it.copy(main = 13, voice = 7) }
        until(1_300)
        assertEquals(listOf(1_000L to "VM13", 1_100L to "VV7"), volumes().drop(5))
        // A level that did not change is not told again
        store.setVolume { it.copy(main = 13) }
        until(3_000)
        assertEquals(7, volumes().size)
    }

    @Test
    fun `a level that changes while the others are still being told is not lost`() = runTest {
        val store = startEngine()
        until(50)
        // Only the main level was told: the rest of the round goes on with the values of this moment
        store.setVolume { it.copy(main = 5, telephone = 9) }
        until(600)
        assertEquals(
            listOf(0L to "VM0", 50L to "VM5", 150L to "VN0", 250L to "VP9", 350L to "VV0", 450L to "VT0"),
            volumes(),
        )
    }

    @Test
    fun `levels changed while the link is down are told when it comes back`() = runTest {
        val store = startEngine()
        until(500)
        linkUp.value = false
        runCurrent()
        store.setVolume { it.copy(traffic = 4) }
        until(1_500)
        assertEquals(5, volumes().size)

        linkUp.value = true
        runCurrent()
        until(2_100)
        // What the adapter knew before the link was lost does not count: the round starts over
        assertEquals(
            listOf(1_500L to "VM0", 1_600L to "VN0", 1_700L to "VP0", 1_800L to "VV0", 1_900L to "VT4"),
            volumes().drop(5),
        )
    }

    @Test
    fun `levels go in the radio mode too, next to its own frames`() = runTest {
        startEngine {
            setVolume { it.copy(traffic = 4) }
            setMode(Mode.RADIO)
        }
        until(800)
        assertEquals(listOf(0L, 100L, 200L, 300L, 400L), volumes().map { it.first })
        assertEquals(listOf("VM0", "VN0", "VP0", "VV0", "VT4"), volumes().map { it.second })
        assertEquals(listOf(0L, 700L), at("M1"))
    }

    @Test
    fun `bluetooth music of the head unit is shown as the disc changer`() = runTest {
        startEngine {
            updateMp3 { cd.copy(tracksCount = 0, trackNumber = 1, trackName = "Song") }
            setMode(Mode.BT_MUSIC)
        }
        assertEquals(listOf("M2", "CN1", "CC0", "CTPМузыка"), withoutVolumes().map { it.second }.take(4))
    }

    @Test
    fun `a lost link stops the frames and a new link starts them anew`() = runTest {
        startEngine()
        until(600)
        linkUp.value = false
        runCurrent()
        val before = sent.size
        until(5_600)
        assertEquals(before, sent.size)

        linkUp.value = true
        runCurrent()
        // The frames start over from the first one, as if the cluster was just switched on
        assertEquals(listOf(0L, 500L, 5_600L), at("NE0"))
        assertEquals(listOf(0L, 5_600L), at("M0"))
        until(6_100)
        assertEquals(6_100L, at("NE0").last())
    }

    @Test
    fun `a new value is sent with the next frames`() = runTest {
        val store = startEngine {
            updateMp3 { cd }
            setMode(Mode.CD_MP3)
        }
        until(1_500)
        store.updateMp3 { it.copy(folderName = "Новая папка") }
        until(2_000)
        assertEquals(listOf("CTPМузыка", "CTPМузыка", "CTPНовая папка"), startingWith("CTP"))
    }
}
