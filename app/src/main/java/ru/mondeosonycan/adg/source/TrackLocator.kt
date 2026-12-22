package ru.mondeosonycan.adg.source

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import java.io.File

/** What a music player tells about the track in its `com.android.music.metachanged` broadcast. */
data class TrackInfo(val artist: String, val album: String, val duration: Long)

/** Finds the place of a track among the media files of its folder, the way the original app did. */
class TrackLocator(private val context: Context) {

    /**
     * [number] is counted from 0. A track that was found in the media library but whose folder
     * can't be read is reported as `0` of `0` with an empty name, as the original app did.
     */
    data class FolderTrack(val number: Int, val count: Int, val fileName: String)

    /** Null when the media library has no such track. */
    fun locate(track: TrackInfo): FolderTrack? {
        val uri = findInMediaLibrary(track) ?: return null
        val path = mediaPath(uri)
        if (path == null) return FolderTrack(0, 0, "")
        val file = File(path)
        val folder = file.parentFile
        val files = folder?.listFiles()?.filter { it.extension in MEDIA_EXTENSIONS }
        if (files == null) return FolderTrack(0, 0, file.name)
        return FolderTrack(files.indexOfFirst { it.absolutePath == file.absolutePath }.coerceAtLeast(0), files.size, file.name)
    }

    private fun findInMediaLibrary(track: TrackInfo): Uri? = try {
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND " +
            "${MediaStore.Audio.Media.ARTIST} LIKE ? AND ${MediaStore.Audio.Media.ALBUM} LIKE ? AND " +
            "${MediaStore.Audio.Media.DURATION} = ?"
        val selectionArgs = arrayOf(track.artist, track.album, track.duration.toString())
        var found: Uri? = null
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Audio.Media._ID),
            selection,
            selectionArgs,
            null,
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                found = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
            }
        }
        found
    } catch (e: Exception) {
        // No access to the media library: nothing can be found
        null
    }

    /** The file behind a media library item; needs the permission to read the media library. */
    private fun mediaPath(uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (e: Exception) {
        null
    }

    companion object {
        private val MEDIA_EXTENSIONS = setOf("3gp", "mp4", "m4a", "aac", "flac", "mp3", "wav", "ogg", "mkv", "avi")
    }
}
