package ru.mondeosonycan.adg.source

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mode
import java.io.File

/**
 * Listens to the state broadcasts of music players and shows the track on the cluster.
 * Only while the head unit itself doesn't play anything, see [HeadUnitConnector], and while
 * the emulation is off: then the cluster shows the emulated library.
 */
class NowPlayingSource(
    private val context: Context,
    private val store: EmulatorStore,
    private val systemMode: StateFlow<Int>,
    private val trackLocator: TrackLocator,
    private val emulationOn: StateFlow<Boolean>,
) {

    private var receiver: BroadcastReceiver? = null

    fun start(scope: CoroutineScope) {
        // The broadcasts come from other apps, so the receiver has to be exported
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                // Sticky broadcasts, like the network state, are delivered at once on registration.
                // Taken for a player starting, they would switch the cluster on at every start
                if (isInitialStickyBroadcast) return
                // Looking the track up touches the media library and the disk
                scope.launch(Dispatchers.IO) { handle(intent) }
            }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter().apply { ACTIONS.forEach(::addAction) }, ContextCompat.RECEIVER_EXPORTED)
        this.receiver = receiver
    }

    fun stop() {
        receiver?.let { context.unregisterReceiver(it) }
        receiver = null
    }

    private fun handle(intent: Intent) {
        // While the head unit itself plays something, what it reports wins
        if (systemMode.value != HeadUnitMode.UNKNOWN || emulationOn.value) return
        val extras = intent.extras
        when (intent.action) {
            ACTION_META_CHANGED -> {
                store.setMode(Mode.CD_MP3)
                store.updateMp3 {
                    it.copy(
                        albumName = "",
                        artistName = "",
                        fileName = "Файл не определен",
                        folderName = "Папка не определена",
                        isPaused = true,
                        trackName = "",
                        trackNumber = 1,
                        tracksCount = 10,
                    )
                }
                if (extras != null) locateTrack(extras)
            }

            ACTION_PLAY_STATE_CHANGED -> {
                store.setMode(Mode.CD_MP3)
                store.updateMp3 { it.copy(fileName = "Android", folderName = "Музыка") }
                if (extras != null) readPlayingState(extras)
            }

            ACTION_POWERAMP_TRACK_CHANGED -> {
                store.setMode(Mode.CD_MP3)
                store.updateMp3 {
                    it.copy(
                        albumName = "",
                        artistName = "",
                        fileName = "PowerAMP",
                        folderName = "Неизв. файл",
                        isPaused = true,
                        trackName = "",
                        trackNumber = 1,
                        tracksCount = 10,
                    )
                }
                extras?.getBundle("track")?.let { track -> readPowerAmpTrack(track) }
            }

            // Any other player: the cluster only learns that some Android app is playing
            else -> {
                store.setMode(Mode.CD_MP3)
                store.updateMp3 { it.copy(fileName = "Android", folderName = "Неизв.приложение", trackNumber = 1, tracksCount = 10) }
            }
        }
    }

    /** The track is found in the media library by artist, album and length, then placed in its folder. */
    private fun locateTrack(extras: android.os.Bundle) {
        val located = trackLocator.locate(
            TrackInfo(
                artist = extras.getString("artist", ""),
                album = extras.getString("album", ""),
                duration = extras.getLong("duration"),
            )
        ) ?: return
        store.updateMp3 { it.copy(trackNumber = located.number, tracksCount = located.count, fileName = located.fileName) }
    }

    private fun readPlayingState(extras: android.os.Bundle) {
        val isPlaying = if (extras.containsKey("playing")) extras.getBoolean("playing", false) else false
        if (!isPlaying) return
        store.updateMp3 {
            it.copy(
                artistName = extras.getString(MediaStore.Audio.Media.ARTIST, ""),
                trackName = extras.getString(MediaStore.Audio.Media.TRACK, ""),
                albumName = extras.getString(MediaStore.Audio.Media.ALBUM, ""),
            )
        }
    }

    private fun readPowerAmpTrack(track: android.os.Bundle) {
        val filePath = track.getString("path", "")
        store.updateMp3 {
            it.copy(
                albumName = track.getString("album", ""),
                artistName = track.getString("artist", ""),
                fileName = File(filePath).name,
                folderName = File(filePath).parentFile?.name ?: "Неизв. файл",
                isPaused = false,
                trackName = track.getString("title", ""),
                trackNumber = track.getInt("posInList", 0),
                tracksCount = track.getInt("listSize", 0),
            )
        }
    }

    companion object {
        private const val ACTION_META_CHANGED = "com.android.music.metachanged"
        private const val ACTION_PLAY_STATE_CHANGED = "com.android.music.playstatechanged"
        private const val ACTION_POWERAMP_TRACK_CHANGED = "com.maxmpz.audioplayer.TRACK_CHANGED"

        /** State broadcasts of the players that were known when the original app was written. */
        private val ACTIONS = listOf(
            ACTION_META_CHANGED,
            ACTION_PLAY_STATE_CHANGED,
            "com.android.music.playbackcomplete",
            "com.android.music.queuechanged",
            "fm.last.android.metachanged",
            "fm.last.android.playbackpaused",
            "com.sec.android.app.music.metachanged",
            "com.nullsoft.winamp.metachanged",
            "com.nullsoft.winamp.playstatechanged",
            "com.amazon.mp3.metachanged",
            "com.amazon.mp3.playstatechanged",
            "com.miui.player.metachanged",
            "com.miui.player.playstatechanged",
            "com.real.IMP.metachanged",
            "com.real.IMP.playstatechanged",
            "com.sonyericsson.music.metachanged",
            "com.sonyericsson.music.playstatechanged",
            "com.rdio.android.metachanged",
            "com.rdio.android.playstatechanged",
            "com.samsung.sec.android.MusicPlayer.metachanged",
            "com.samsung.sec.android.MusicPlayer.playstatechanged",
            "com.andrew.apollo.metachanged",
            "com.andrew.apollo.playstatechanged",
            "com.htc.music.metachanged",
            "com.htc.music.playstatechanged",
            "com.spotify.music.playbackstatechanged",
            "com.spotify.music.metadatachanged",
            "com.rhapsody.playstatechanged",
            ACTION_POWERAMP_TRACK_CHANGED,
            "ru.yandex.yandexnavi.action.BACKGROUND_ACTION",
            "ru.yandex.navikit.notifications.GUIDE_NOTIFICATION_INTENT",
            "com.globalconstant.BROADCAST_SEND_CMD",
            "com.ts.media.listupdate",
            "com.ts.dvdplayer.exit",
            "com.mxtech.videoplayer.ad.ACTION_MEDIA_STYLE_AD",
            "AUTONAVI_STANDARD_BROADCAST_SEND",
            "check_cardvr.RESP_USB_CAMERA",
            "broadcast_request_top_activity",
            "broadcast_request_tpms_state",
            "broadcast_request_carinfo",
            "broadcast_local_request_state",
            "SYSTEM_VERSION_UPDATE_COMPLETED",
            "com.txznet.txz.record.show",
            "com.txznet.txz.record.dismiss",
            "android.hardware.usb.action.USB_DEVICE_ATTACHED",
            "android.hardware.usb.action.USB_DEVICE_DETACHED",
            "android.intent.action.LOCALE_CHANGED",
            "com.ts.dvdplayer.MEDIA_CHANGE",
            "com.cusc.action.phone.answer",
            "com.cusc.action.phone.endcall",
            "cn.manstep.phonemirrorBox.AUTO_BOX_MODE_CHANGE_EVT",
            "android.intent.action.SET_MYBRIGHTNESS",
            "net.easyconn.iphone.inner.mirror.resume",
            "com.didi365.miudrive.navi.connect_Miudrive",
            "com.didi365.miudrive.navi.main.navigation_startSpeak",
            "com.didi365.miudrive.navi.main.navigation_stopSpeak",
            "net.easyconn.usb.netlink.status",
            "com.didi365.miudrive.navi.usb_connected",
            "com.didi365.miudrive.navi.usb_disconnect",
            "net.easyconn.bt.checkstatus",
            "net.easyconn.a2dp.acquire",
            "net.easyconn.a2dp.release",
            "com.didi365.showscreen.a2dp.acquire",
            "android.net.conn.CONNECTIVITY_CHANGE",
            "forfan.intent.action.ACCELERATION",
            "forfan.intent.action.MUTE",
            "forfan.intent.action.VOLUME",
            "forfan.intent.action.BRIGHTNESS",
            "forfan.intent.action.BLUETOOTH",
            "forfan.intent.action.VOLUMEUP",
            "forfan.intent.action.VOLUMEDN",
            "forfan.intent.action.SCREENOFF",
            "forfan.intent.action.MODE",
            "ActivityWarm_Closed",
            "txz_get_weather_data",
            "com.glsx.ddbox.action.VOICE",
        )
    }
}
