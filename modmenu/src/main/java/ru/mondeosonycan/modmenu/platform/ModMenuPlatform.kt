package ru.mondeosonycan.modmenu.platform

import android.graphics.drawable.Drawable
import kotlinx.coroutines.flow.StateFlow
import ru.mondeosonycan.modmenu.model.ModNode

/** An application installed on the phone. */
data class InstalledApp(val label: String, val packageName: String)

/**
 * What the playback page shows, as the stock page of a track of CD-MP3 does: the title over the picture and up to
 * three lines of text under it — the name, then the middle line (a number alone is drawn «Трек N» in the language of
 * the cluster), then the last one (the artist, the channel…) —, and the position in the list that the bar at the
 * right edge shows ([position] of [length]; 0 — no bar).
 */
data class PlaybackState(
    val fileId: String,
    val title: String,
    val lines: List<String>,
    val position: Int = 0,
    val length: Int = 0,
    /** The playback is paused (OK on the cluster's page). */
    val paused: Boolean = false,
    /** The picture of the page: a number of [ru.mondeosonycan.modmenu.cluster.ClusterPictures]. */
    val picture: Int = 0,
)

/**
 * What the tree needs from the phone: the application launches and the playbacks. The screens of the app give the
 * session an implementation; the library itself knows nothing of the emulators.
 */
interface ModMenuPlatform {
    /** Starts an application by its package name; nothing when it is not installed. */
    fun launchApp(packageName: String)

    /** Starts whatever a URI of a custom scheme names. */
    fun launchIntent(uri: String)

    /** The applications the user may choose from when a node of the tree launches one. */
    fun installedApps(): List<InstalledApp>

    /** The icon of an installed application, as the system draws it. */
    fun appIcon(packageName: String): Drawable?

    /** Starts the playback a file stands for (emulated for now) and returns what to show on the cluster. */
    suspend fun startPlayback(file: ModNode.File): PlaybackState

    /** The current playback and its changes, null when nothing plays; the page on the cluster follows it. */
    val playbackState: StateFlow<PlaybackState?>

    /** Pauses or resumes the virtual playback of the file: the state after it, or null when there is none. */
    suspend fun setPaused(fileId: String, paused: Boolean): PlaybackState?

    /** The track [delta] steps away from the file among the files of its folder (wrapping round): its playback starts
     * like its choice does, and the state is returned; null when the file is not in the tree any more. */
    suspend fun step(fileId: String, delta: Int): PlaybackState?
}
