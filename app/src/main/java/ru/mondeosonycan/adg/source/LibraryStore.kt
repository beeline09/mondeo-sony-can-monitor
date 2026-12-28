package ru.mondeosonycan.adg.source

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * The library of the emulation: kept in a text file of the app, filled from the demo library the
 * first time. Every change is written out at once, so that what was added or deleted survives.
 */
class LibraryStore(context: Context, private val scope: CoroutineScope) {

    private val file = File(context.filesDir, FILE_NAME)

    private val _library = MutableStateFlow(load(context))
    val library: StateFlow<MediaFolder> = _library.asStateFlow()

    /** The library becomes [library], in the app and in the file. */
    fun replace(library: MediaFolder) {
        if (library == _library.value) return
        _library.value = library
        scope.launch(Dispatchers.IO) {
            try {
                // Written beside the old one and moved over it: a file cut in the middle is not a library
                val temporary = File(file.path + ".tmp")
                temporary.writeText(LibraryText.encode(library))
                if (!temporary.renameTo(file)) {
                    file.delete()
                    temporary.renameTo(file)
                }
            } catch (e: Exception) {
                Log.w(TAG, "The library could not be written", e)
            }
        }
    }

    private fun load(context: Context): MediaFolder {
        val text = runCatching { if (file.exists()) file.readText() else null }.getOrNull()
        if (text != null) {
            try {
                return LibraryText.decode(text)
            } catch (e: LibraryFormatException) {
                // Kept under another name: what was typed in there is not lost over a broken line
                Log.w(TAG, "The library is not readable, the demo one is taken", e)
                file.renameTo(File(file.path + ".bad"))
            }
        }
        val demo = runCatching { context.assets.open(DEMO_ASSET).bufferedReader().use { it.readText() } }
            .onFailure { Log.w(TAG, "The demo library is not readable", it) }
            .getOrDefault(LibraryText.HEADER)
        return try {
            LibraryText.decode(demo)
        } catch (e: LibraryFormatException) {
            Log.w(TAG, "The demo library is not a library", e)
            Library.EMPTY
        }
    }

    companion object {
        private const val TAG = "LibraryStore"
        private const val FILE_NAME = "media_library.txt"
        private const val DEMO_ASSET = "demo_library.txt"
    }
}
