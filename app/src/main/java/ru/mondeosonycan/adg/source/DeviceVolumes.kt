package ru.mondeosonycan.adg.source

import android.media.AudioManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.protocol.DeviceStream
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.VolumeChannel
import ru.mondeosonycan.adg.settings.Settings

/**
 * The levels of the cluster that follow the device: a channel whose stream is chosen in the settings
 * shows the volume of that stream, its steps spread over the thirty of the cluster. The device has no
 * word for "the volume changed", so the streams are read over and over while the service runs, and
 * a channel is only written when its stream really moved.
 */
class DeviceVolumes(
    private val audio: AudioManager,
    private val settings: Settings,
    private val store: EmulatorStore,
) {
    private val _steps = MutableStateFlow<Map<DeviceStream, IntRange>>(emptyMap())

    /** The steps every stream has on this device: what the page of the volumes offers. */
    val steps: StateFlow<Map<DeviceStream, IntRange>> = _steps.asStateFlow()

    /** What each followed channel last read on the device, so that it is written only when that moves. */
    private val lastVolume = mutableMapOf<Pair<VolumeChannel, DeviceStream>, Int>()

    fun start(scope: CoroutineScope) = scope.launch {
        while (true) {
            // A stream may be there or not and its range may change: what the device answers now is what is offered
            _steps.value = DeviceStream.entries.associateWith(::rangeOf)
            settings.volumeStreams.value.forEach { (channel, stream) ->
                val range = stream?.let { _steps.value[it] } ?: return@forEach
                if (range.isEmpty()) return@forEach
                val volume = audio.getStreamVolume(stream.stream).coerceIn(range)
                if (lastVolume[channel to stream] != volume) {
                    lastVolume[channel to stream] = volume
                    store.setDeviceLevel(channel, volume, range.last)
                }
            }
            delay(POLL_MS)
        }
    }

    /** The steps of a stream; an empty range where the device has none. */
    private fun rangeOf(stream: DeviceStream): IntRange = runCatching {
        val maximum = audio.getStreamMaxVolume(stream.stream)
        val minimum = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) audio.getStreamMinVolume(stream.stream) else 0
        if (maximum >= minimum) minimum..maximum else IntRange.EMPTY
    }.getOrDefault(IntRange.EMPTY)

    private companion object {
        private const val POLL_MS = 500L
    }
}
