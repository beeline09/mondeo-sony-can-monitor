package ru.mondeosonycan.adg.protocol

import android.media.AudioManager
import androidx.annotation.StringRes
import ru.mondeosonycan.adg.R

/**
 * A stream of the device: what the volume keys change and what a player, a navigator or a ringtone
 * is mixed at. A channel of the cluster can follow one of them instead of its slider, see
 * `DeviceVolumes`; how many steps a stream has is up to the device.
 */
enum class DeviceStream(val stream: Int, @StringRes val label: Int) {
    CALL(AudioManager.STREAM_VOICE_CALL, R.string.stream_call),
    SYSTEM(AudioManager.STREAM_SYSTEM, R.string.stream_system),
    RING(AudioManager.STREAM_RING, R.string.stream_ring),
    MUSIC(AudioManager.STREAM_MUSIC, R.string.stream_music),
    ALARM(AudioManager.STREAM_ALARM, R.string.stream_alarm),
    NOTIFICATION(AudioManager.STREAM_NOTIFICATION, R.string.stream_notification),
    DTMF(AudioManager.STREAM_DTMF, R.string.stream_dtmf),
    ACCESSIBILITY(AudioManager.STREAM_ACCESSIBILITY, R.string.stream_accessibility),
}
