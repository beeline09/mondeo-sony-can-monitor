package ru.mondeosonycan.adg.source

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.Mode
import ru.mondeosonycan.adg.protocol.Mp3State
import ru.mondeosonycan.adg.services.MyNotificationListener

/** What the player active on the device plays, the way its media session tells it. */
data class PlayerState(
    /** The name of the application of the player. */
    val name: String,
    val title: String,
    val artist: String,
    val album: String,
    /** The lines of the queue of the player, by their titles; empty when the player has no queue. */
    val queue: List<String>,
    /** The line of the queue that plays, from 0; -1 when the player does not say. */
    val position: Int,
    val playing: Boolean,
)

/**
 * Watches the media sessions of the device and shows the player that is active on the cluster:
 * the players that publish nothing but their session are seen this way. Only while the head unit
 * itself plays nothing, see [HeadUnitConnector], and only while the emulation is off.
 *
 * The sessions are read through the service that listens to the notifications: whoever may read them
 * may also see the sessions, no other permission is needed. A player that is only paused changes the
 * texts, one that plays also switches the cluster to the disc changer.
 */
class ActiveSessionsSource(
    private val context: Context,
    private val store: EmulatorStore,
    private val systemMode: StateFlow<Int>,
    private val emulationOn: StateFlow<Boolean>,
) : MonitorList {

    private val manager get() = context.getSystemService(MediaSessionManager::class.java)
    private val listener get() = ComponentName(context, MyNotificationListener::class.java)

    private val _player = MutableStateFlow<PlayerState?>(null)

    /** The player that was active last; it stays as it is while nothing can be read. */
    override val player: StateFlow<PlayerState?> = _player.asStateFlow()

    /** The controller of the player that was read last: it is what the choice of a line on the cluster goes through. */
    private var controller: MediaController? = null

    fun start(scope: CoroutineScope): Job = scope.launch {
        while (isActive) {
            read()
            delay(POLL_INTERVAL_MS)
        }
    }

    private suspend fun read() = withContext(Dispatchers.IO) {
        val sessions = try {
            // Nothing is readable until the user lets the app read the notifications
            manager.getActiveSessions(listener)
        } catch (e: SecurityException) {
            emptyList()
        } catch (e: Exception) {
            Log.w(TAG, "Media sessions are not readable", e)
            emptyList()
        }
        // The player that plays; when none does, the one that was active last
        val current = sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: sessions.firstOrNull()
        if (current == null) {
            _player.value = null
            return@withContext
        }
        val metadata = current.metadata
        val queue = current.queue.orEmpty()
        // The player tells the line that plays by the id of the item in its metadata
        val mediaId = metadata?.getString(MediaMetadata.METADATA_KEY_MEDIA_ID)
        val playing = current.playbackState?.state == PlaybackState.STATE_PLAYING
        val state = PlayerState(
            name = current.packageName,
            title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty(),
            artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty(),
            album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty(),
            queue = queue.mapNotNull { it.description?.title?.toString() },
            position = queue.indexOfFirst { mediaId != null && it.description?.mediaId == mediaId },
            playing = playing,
        )
        controller = current
        _player.value = state
        // The head unit itself plays something: what it reports wins. A player that only pauses does not
        // take the cluster over either: it would show its texts while nothing is heard
        if (playing && !emulationOn.value && systemMode.value == HeadUnitMode.UNKNOWN) show(state)
    }

    private fun show(player: PlayerState) {
        if (player.playing) store.setMode(Mode.CD_MP3)
        store.updateMp3 { old ->
            Mp3State(
                folderName = player.album.ifBlank { old.folderName },
                fileName = player.title.ifBlank { old.fileName },
                trackName = player.title,
                artistName = player.artist,
                albumName = player.album,
                trackNumber = if (player.position >= 0) player.position + 1 else old.trackNumber,
                tracksCount = if (player.queue.isNotEmpty()) player.queue.size else old.tracksCount,
                isPaused = !player.playing,
            )
        }
    }

    override fun choose(index: Int) {
        val session = controller ?: return
        val item = session.queue?.getOrNull(index) ?: return
        // The queue of a session is what skipToQueueItem needs the id of a line from
        session.transportControls.skipToQueueItem(item.queueId)
    }

    companion object {
        private const val TAG = "ActiveSessions"
        private const val POLL_INTERVAL_MS = 2_000L
    }
}
