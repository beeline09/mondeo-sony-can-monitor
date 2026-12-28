package ru.mondeosonycan.adg.source

import java.text.Collator
import java.util.Locale

/** A track of the emulated library: there is no audio behind it, only what the cluster shows. */
data class MediaTrack(val title: String, val artist: String = "", val album: String = "") {
    /** The track on one line: the artist in front when there is one. */
    val label: String
        get() = if (artist.isBlank()) title else "$artist — $title"
}

/**
 * A folder of the emulated library. The folders come first and the tracks after them, both in
 * alphabetical order: [Library] keeps them so.
 */
data class MediaFolder(val name: String, val folders: List<MediaFolder> = emptyList(), val tracks: List<MediaTrack> = emptyList()) {
    /** All the tracks of the folder and of everything inside it. */
    val trackCount: Int
        get() = tracks.size + folders.sumOf { it.trackCount }
}

/** Where a track is: the folder it lies in and its number there. */
data class TrackRef(val folder: List<Int>, val index: Int)

/** A track of the whole library, with where it is. */
data class LibraryTrack(val ref: TrackRef, val track: MediaTrack)

/** The order of names in the library: alphabetical, for Russian and Latin letters alike. */
internal val nameOrder: Comparator<String> = Collator.getInstance(Locale.forLanguageTag("ru-RU")).let { collator ->
    Comparator { a, b ->
        val blank = a.isBlank().compareTo(b.isBlank())
        if (blank != 0) blank else collator.compare(a.trim(), b.trim())
    }
}

/** Everything done with the library: it is a tree of [MediaFolder] that is replaced, never changed in place. */
internal object Library {

    /** The empty library: a root without a name, nothing inside. */
    val EMPTY = MediaFolder("")

    /** The folder at the [path] of folder numbers from the root, or null when there is none. */
    fun folder(root: MediaFolder, path: List<Int>): MediaFolder? {
        var folder = root
        for (number in path) {
            folder = folder.folders.getOrNull(number) ?: return null
        }
        return folder
    }

    /** The tracks of the folder at the [path], with their numbers. */
    fun tracks(root: MediaFolder, path: List<Int>): List<IndexedValue<MediaTrack>> {
        var number = 0
        return folder(root, path)?.tracks?.map { IndexedValue(number++, it) }.orEmpty()
    }

    /** The track at the [ref], or null when it is gone. */
    fun track(root: MediaFolder, ref: TrackRef): MediaTrack? = tracks(root, ref.folder).getOrNull(ref.index)?.value

    /** Every track of the library in one list: by artist, then by title. */
    fun flat(root: MediaFolder): List<LibraryTrack> = flatten(root, emptyList()).sortedWith(
        compareBy<LibraryTrack, String>(nameOrder) { it.track.artist }.thenBy(nameOrder) { it.track.title }
    )

    private fun flatten(folder: MediaFolder, path: List<Int>): List<LibraryTrack> =
        folder.tracks.mapIndexed { index, track -> LibraryTrack(TrackRef(path, index), track) } +
            folder.folders.flatMapIndexed { index, sub -> flatten(sub, path + index) }

    /** The [path] as long as its folders exist: the longest beginning of it that is still in the library. */
    fun existing(root: MediaFolder, path: List<Int>): List<Int> {
        var folder = root
        var length = 0
        for (number in path) {
            folder = folder.folders.getOrNull(number) ?: break
            length++
        }
        return path.take(length)
    }

    /** The folder at the [path] with the folders and the tracks put in their order. */
    private fun MediaFolder.sorted() = copy(
        folders = folders.sortedWith(compareBy(nameOrder) { it.name }),
        tracks = tracks.sortedWith(compareBy(nameOrder) { it.title }),
    )

    /** The library with the folder at the [path] replaced by what [transform] makes of it. */
    fun update(root: MediaFolder, path: List<Int>, transform: (MediaFolder) -> MediaFolder): MediaFolder {
        if (path.isEmpty()) return transform(root).sorted()
        val head = path.first()
        val rest = path.drop(1)
        require(root.folders.getOrNull(head) != null) { "there is no folder number $head" }
        return root.copy(folders = root.folders.mapIndexed { index, sub -> if (index == head) update(sub, rest, transform) else sub })
    }

    /** A new empty folder with the [name] inside the one at the [path]. */
    fun addFolder(root: MediaFolder, path: List<Int>, name: String): MediaFolder =
        update(root, path) { it.copy(folders = it.folders + MediaFolder(name.trim())) }

    /** A new [track] inside the folder at the [path]. */
    fun addTrack(root: MediaFolder, path: List<Int>, track: MediaTrack): MediaFolder =
        update(root, path) { it.copy(tracks = it.tracks + track.copy(title = track.title.trim(), artist = track.artist.trim(), album = track.album.trim())) }

    /** The library without the folder number [index] of the folder at the [path], with everything inside it. */
    fun deleteFolder(root: MediaFolder, path: List<Int>, index: Int): MediaFolder = update(root, path) {
        require(index in it.folders.indices) { "there is no folder number $index" }
        it.copy(folders = it.folders.filterIndexed { i, _ -> i != index })
    }

    /** The library without the track number [index] of the folder at the [path]. */
    fun deleteTrack(root: MediaFolder, path: List<Int>, index: Int): MediaFolder = update(root, path) {
        require(index in it.tracks.indices) { "there is no track number $index" }
        it.copy(tracks = it.tracks.filterIndexed { i, _ -> i != index })
    }
}
