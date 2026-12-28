package ru.mondeosonycan.adg.source

/**
 * The library as text, a line per folder and per track, so that it can be kept in a file of the app
 * and read by a person:
 *
 * ```
 * V1
 * F|Черкесская музыка|
 * F|Черкесская музыка|Азамат Биштов|
 * T|Черкесская музыка|Азамат Биштов|Сердце|Азамат Биштов|
 * T|Пачка сигарет|Кино|
 * ```
 *
 * A line `F` is a folder: the folders from the root, then its own name, each followed by a bar. A line
 * `T` is a track: the folders from the root, then its title, artist and album. The track of the second
 * example lies in the root. A backslash escapes itself, a bar and a line break in the names.
 */
internal object LibraryText {

    const val HEADER = "V1"

    fun encode(root: MediaFolder): String = buildString {
        append(HEADER).append('\n')
        write(emptyList(), root)
    }

    private fun StringBuilder.write(path: List<String>, folder: MediaFolder) {
        for (sub in folder.folders) {
            append('F')
            for (name in path + sub.name) append('|').append(escape(name))
            append("|\n")
        }
        for (track in folder.tracks) {
            append('T')
            for (field in path + listOf(track.title, track.artist, track.album)) append('|').append(escape(field))
            append("|\n")
        }
        for (sub in folder.folders) write(path + sub.name, sub)
    }

    private fun escape(text: String): String = text.replace("\\", "\\\\").replace("|", "\\p").replace("\n", "\\n").replace("\r", "\\r")

    /** The library of the [text]. [LibraryFormatException] when it is not the format: then nothing of it is used. */
    fun decode(text: String): MediaFolder {
        val lines = text.lineSequence().map { it.trimEnd('\r') }.filter { it.isNotBlank() }.iterator()
        if (!lines.hasNext() || lines.next().trim() != HEADER) throw LibraryFormatException("the first line is not $HEADER")
        var root = MediaFolder("")
        var number = 1
        while (lines.hasNext()) {
            val line = lines.next()
            try {
                val fields = split(line.substring(1))
                // Every bar ends the field before it: the first one is the empty field before the first bar
                require(fields.firstOrNull()?.isEmpty() == true) { "the line starts with a bar" }
                val values = fields.drop(1)
                when (line.take(1)) {
                    "F" -> {
                        require(values.isNotEmpty() && values.last().isNotBlank()) { "a folder has a name" }
                        val path = folderPath(root, values.dropLast(1))
                        root = Library.addFolder(root, path, values.last())
                    }
                    "T" -> {
                        require(values.size >= 3 && values[values.size - 3].isNotBlank()) { "a track has a folder, a title, an artist and an album" }
                        val path = folderPath(root, values.dropLast(3))
                        root = Library.addTrack(root, path, MediaTrack(values[values.size - 3], values[values.size - 2], values[values.size - 1]))
                    }
                    else -> throw IllegalArgumentException("a line starts with F or T")
                }
            } catch (e: IllegalArgumentException) {
                throw LibraryFormatException("line $number: ${e.message}", e)
            }
            number++
        }
        return root
    }

    /** The numbers of the folders with the [names] from the root. They all exist: a folder is written before what lies inside it. */
    private fun folderPath(root: MediaFolder, names: List<String>): List<Int> {
        var folder = root
        val path = ArrayList<Int>()
        for (name in names) {
            val index = folder.folders.indexOfFirst { it.name == name }
            require(index >= 0) { "there is no folder \"$name\"" }
            path += index
            folder = folder.folders[index]
        }
        return path
    }

    /** The fields between the bars of a line, with the escapes undone. */
    private fun split(line: String): List<String> {
        val fields = ArrayList<String>()
        val field = StringBuilder()
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '|' -> {
                    fields += field.toString()
                    field.setLength(0)
                }
                c == '\\' && i + 1 < line.length -> {
                    field.append(
                        when (line[i + 1]) {
                            'p' -> '|'
                            'n' -> '\n'
                            'r' -> '\r'
                            else -> line[i + 1]
                        }
                    )
                    i++
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty()) fields += field.toString()
        return fields
    }
}

/** The text is not a library. */
class LibraryFormatException(message: String, cause: Throwable? = null) : Exception(message, cause)
