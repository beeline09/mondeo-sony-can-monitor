package ru.mondeosonycan.modmenu.model

/** A folder of the emulated music library as the default tree takes it: subfolders, and tracks with their artist. */
data class LibraryFolder(val name: String, val folders: List<LibraryFolder> = emptyList(), val tracks: List<Pair<String, String>> = emptyList())

/**
 * The tree the item comes with: the sources, their folders and files, the applications (the session adds
 * «Параметры» last by itself). The owner may then change everything.
 */
object DefaultTree {
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"

    /** The real package names of the applications whose choice depends on the phone: the camera and the HUD. */
    data class Packages(val camera: String? = null, val backCamera: String? = null, val hud: String? = null)

    fun create(library: (String) -> LibraryFolder?, packages: Packages = Packages()): ModTree {
        val root = ModNode.Folder(mutableListOf())
        with(Scope(root)) {
        +folder("Радио", "radio") {
            +band("FM1", listOf(
                "1. Европа Плюс" to 104.2, "2. ДиФМ" to 101.0, "3. Радио Рекордс" to 106.3, "4. На семи холмах" to 91.2,
                "5. Русское радио" to 105.7, "6. Черкес ФМ" to 103.8, null to 107.3, "8. Радио Маяк" to 102.3, "9. Хит FM" to 99.6,
            ))
            +band("FM2", listOf("Ретро FM", "Дорожное радио", "Авторадио", "Наше радио", "Радио Шансон", "Юмор FM", "Радио Дача",
                "Energy", "Радио Maximum", "Love Radio", "Радио Ваня", "Mir").mapIndexed { i, name -> "${i + 1}. $name" to (99.0 + 0.9 * i) })
            +band("FM3", listOf("Вести FM", "Радио Культура", "Comedy Radio", "Романтика", "Monte Carlo", "Детское радио", "Спорт FM",
                "Бизнес FM", "Радио России", "Маяк", "Техно FM", "Радио Джаз", "Кекс FM", "Новая волна").mapIndexed { i, name -> "${i + 1}. $name" to (87.5 + 1.4 * i) },
                iconEveryOther = true)
            +band("MW", listOf("Радио России" to 873.0, null to 873.0, null to 918.0, "Радио Маяк" to 1278.0, null to 1116.0, "Подмосковье" to 1332.0))
            +folder("AM", "fm")                 // empty in the application: shown on the cluster, never opened
        }
        +folder("Яндекс музыка", "yandex") {
            +folder("Моя волна", "star") {
                +track("Матушка земля.mp3"); +track("А тучи как люди.mp3"); +track("Дым сигарет с ментолом.mp3"); +track("Ах, какая женщина.mp3")
            }
            +folder("Плейлисты", "playlist") {
                +libraryTree("Черкесская музыка", library); +libraryTree("Русская музыка", library); +libraryTree("Шансон", library)
                +track("Матушка земля.mp3"); +track("А тучи как люди.mp3")
            }
        }
        +folder("Музыка", "music") {
            +folder("Плейлисты", "playlist") {
                +libraryTree("Русская музыка", library); +libraryTree("Черкесская музыка", library); +libraryTree("Моя подборка", library)
            }
            +folder("Избранное", "star") { +track("А тучи как люди.mp3"); +track("Матушка земля.mp3") }
        }
        root.children += ModNode.File(PlaybackRef(PlaybackRef.YOUTUBE, YOUTUBE_PACKAGE, "Название видео\nНазвание канала")).also {
            it.title = "Ютуб"; it.icon = ModIcon.BuiltIn(BuiltInIcons.id("youtube"))
        }
        root.children += app("Передняя камера", "cam_front", packages.camera)
        root.children += app("Задняя камера", "cam_back", packages.backCamera ?: packages.camera)
        +app("HUD", "hud", packages.hud)
        }
        return ModTree(root)
    }

    /** A band of the radio: the stations are files, a nameless one is an empty preset the application shows by its frequency. */
    private fun band(name: String, stations: List<Pair<String?, Double>>, iconEveryOther: Boolean = false): ModNode.Folder {
        val folder = folder(name, "fm")
        stations.forEachIndexed { index, (title, frequency) ->
            val mw = frequency >= 153
            val text = title ?: if (mw) "${frequency.toInt()}" else "%.1f".format(frequency)
            folder.children += ModNode.File(PlaybackRef(PlaybackRef.RADIO, "$name:$index", if (mw) "${frequency.toInt()}" else "%.1f".format(frequency))).also {
                it.title = text
                if (!iconEveryOther || index % 2 == 0) it.icon = ModIcon.BuiltIn(BuiltInIcons.id("track"))
            }
        }
        return folder
    }

    /** A folder of the library with everything inside; when the library has no such folder, two files stand in. */
    private fun libraryTree(name: String, library: (String) -> LibraryFolder?): ModNode.Folder {
        val source = library(name) ?: return folder(name, "folder") { +track("$name 1"); +track("$name 2") }
        return fromLibrary(source)
    }

    private fun fromLibrary(source: LibraryFolder): ModNode.Folder = folder(source.name, "folder") {
        source.folders.forEach { +fromLibrary(it) }
        source.tracks.forEach { (title, artist) ->
            +ModNode.File(PlaybackRef(PlaybackRef.TRACK, source.name, artist)).also { it.title = title; it.icon = ModIcon.BuiltIn(BuiltInIcons.id("track")) }
        }
    }

    private fun track(title: String) = ModNode.File(PlaybackRef(PlaybackRef.TRACK, title, "")).also {
        it.title = title; it.icon = ModIcon.BuiltIn(BuiltInIcons.id("track"))
    }

    private fun app(title: String, iconName: String, packageName: String?) = ModNode.App(packageName = packageName).also {
        it.title = title; it.icon = ModIcon.BuiltIn(BuiltInIcons.id(iconName))
    }

    /** Inside a folder's block a node is added with `+`. */
    private class Scope(val folder: ModNode.Folder) {
        operator fun ModNode.unaryPlus() {
            folder.children += this
        }
    }

    private fun folder(title: String, iconName: String, fill: Scope.() -> Unit = {}): ModNode.Folder {
        val folder = ModNode.Folder(mutableListOf())
        folder.title = title
        folder.icon = ModIcon.BuiltIn(BuiltInIcons.id(iconName))
        Scope(folder).fill()
        return folder
    }
}
