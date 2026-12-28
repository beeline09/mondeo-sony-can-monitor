package ru.mondeosonycan.adg.source

import android.media.AudioManager
import android.view.KeyEvent
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.protocol.VolumeChannel
import ru.mondeosonycan.adg.protocol.VolumesState
import ru.mondeosonycan.adg.settings.Settings

/**
 * The keys of the head unit on the wheel and on its panel, as the adapter hands them over (protocol v2,
 * the event KEY). In the car these buttons go straight to the head unit and not over the bus; on the
 * stand they are the keys «Мультимедиа» of the page.
 *
 * The volume keys turn the level of the current source — the main level of the cluster — by one step:
 * when it follows a stream of the device, that stream is turned on the device, so the music really
 * gets louder. The track keys take the emulated player to the next or the previous track (in the radio:
 * to the next or the previous preset) and tell the player of the device the same. The key M is play
 * and pause: it goes to the player of the device.
 */
class HeadUnitKeys(
    private val store: EmulatorStore,
    private val player: EmulatedPlayer,
    private val settings: Settings,
    private val audio: AudioManager,
) {

    /** Does what the key is for; tells what it did, for the console. */
    fun press(code: Int): String = when (code) {
        KEY_VOL_UP -> stepVolume(1)
        KEY_VOL_DOWN -> stepVolume(-1)
        KEY_TRACK_NEXT -> stepTrack(1)
        KEY_TRACK_PREV -> stepTrack(-1)
        KEY_MODE -> mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        else -> "клавиша $code: не известно, что с ней делать"
    }

    private fun stepVolume(step: Int): String {
        val louder = step > 0
        settings.volumeStreams.value[VolumeChannel.MAIN]?.let { stream ->
            audio.adjustStreamVolume(stream.stream, if (louder) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER, 0)
            return "громкость: ${if (louder) "громче" else "тише"} (${stream})"
        }
        val level = (store.state.value.volumes.level(VolumeChannel.MAIN) + step).coerceIn(0, VolumesState.MAX_LEVEL)
        store.setVolume(VolumeChannel.MAIN, level)
        return "громкость: уровень $level"
    }

    private fun stepTrack(step: Int): String {
        val forward = step > 0
        mediaKey(if (forward) KeyEvent.KEYCODE_MEDIA_NEXT else KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        val what = if (forward) "следующий" else "предыдущий"
        if (store.state.value.mode == Mode.RADIO) {
            // The station of the band is numbered 1…30; the store keeps it in these bounds
            store.setStationNumber(store.state.value.radio.stationNumber + step)
            return "радио: $what — станция ${store.state.value.radio.stationNumber}"
        }
        val emulation = player.state.value
        val tracks = player.linesAt(emulation.folder).filterIsInstance<BrowseLine.Track>()
        if (tracks.isEmpty()) return "$what трек: в этой папке треков нет"
        val at = tracks.indexOfFirst { it.ref == emulation.current }.let { if (it < 0) 0 else it }
        val next = tracks[Math.floorMod(at + step, tracks.size)]
        player.choose(next)
        return "$what трек: ${next.track.title.ifBlank { next.track.label }}"
    }

    private fun mediaKey(key: Int): String {
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, key))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, key))
        return when (key) {
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> "M: воспроизведение и пауза — игроку телефона"
            KeyEvent.KEYCODE_MEDIA_NEXT -> "следующий трек"
            else -> "предыдущий трек"
        }
    }

    companion object {
        const val KEY_VOL_UP = 1
        const val KEY_VOL_DOWN = 2
        const val KEY_TRACK_NEXT = 3
        const val KEY_TRACK_PREV = 4
        const val KEY_MODE = 5
    }
}
