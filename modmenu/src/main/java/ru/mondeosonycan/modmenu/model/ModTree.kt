package ru.mondeosonycan.modmenu.model

import org.json.JSONArray
import org.json.JSONObject
import ru.mondeosonycan.modmenu.cluster.ClusterPictures
import java.util.Base64
import java.util.UUID

/**
 * What a file plays. Every playback is emulated on the phone for now; the real players come later — the kind names
 * the emulator that answers: [RADIO] a station of the radio emulation (`<band>:<preset>`, the frequency in [extra]),
 * [TRACK] a track of the emulated library (the key names it), [YOUTUBE] the YouTube application with a state of its
 * own (video and channel in [extra], separated by a newline), [SIMULATED] anything else with a text of its own.
 */
data class PlaybackRef(val kind: String, val key: String = "", val extra: String = "") {
    companion object {
        const val RADIO = "radio"
        const val TRACK = "track"
        const val YOUTUBE = "youtube"
        const val SIMULATED = "simulated"
    }
}

/** The icon of a node: none, one of the mod's built-in icons (its number on the cluster), or a shrunk picture. */
sealed class ModIcon {
    data object None : ModIcon()

    /** A picture of the mod's library (BuiltInIcons): the number the page description names, 12 on. */
    data class BuiltIn(val id: Int) : ModIcon()

    /** 14×14 coverage steps 0…4 of any picture the app shrunk; the cluster shows it once its transfer exists. */
    class Picture(val levels: ByteArray) : ModIcon()
}

/** A node of the tree the cluster browses in its item «Android». */
sealed class ModNode(val type: String) {
    var id: String = UUID.randomUUID().toString()
    var title: String = ""
    var icon: ModIcon = ModIcon.None

    /** A component with children, for structuring the tree; an empty folder is shown on the cluster as inactive. */
    class Folder(val children: MutableList<ModNode> = mutableListOf()) : ModNode("folder")

    /** Launches an application without a playback state: by its package name, or by the URI of a custom scheme. */
    class App(var packageName: String? = null, var intentUri: String? = null) : ModNode("app")

    /** A final state: starts a playback and shows its state on the cluster. */
    class File(var playback: PlaybackRef) : ModNode("file") {
        /** The picture of its playback page on the cluster: a number of the stock pictures of the size of the disc
         * (ClusterPictures), or [ClusterPictures.AUTO] — by the kind of the playback. */
        var picture: Int = ClusterPictures.AUTO
    }
}

/** The parameters of the item, the last row of the root list on the cluster. */
data class ModParameters(
    /** The icons of the rows are sent to the cluster. */
    val menuIcons: Boolean = true,
)

/** The whole tree of states with its parameters. Screens hand it to the session; the session changes the path only. */
class ModTree(val root: ModNode.Folder, var parameters: ModParameters = ModParameters()) {
    /** The folder at the path of node ids from the root, the empty path being the root. */
    fun folder(path: List<String>): ModNode.Folder? {
        var folder = root
        for (id in path) {
            folder = folder.children.firstOrNull { it.id == id } as? ModNode.Folder ?: return null
        }
        return folder
    }

    /** The node with the id and the folder it lies in. */
    fun find(id: String, folder: ModNode.Folder = root): Pair<ModNode, ModNode.Folder>? {
        folder.children.forEach { node ->
            if (node.id == id) return node to folder
            if (node is ModNode.Folder) find(id, node)?.let { return it }
        }
        return null
    }

    /** The path of folder ids from the root to the node, or null when it is not in the tree. */
    fun pathTo(id: String, path: List<String> = emptyList()): List<String>? {
        val folder = folder(path) ?: return null
        folder.children.forEach { node ->
            if (node.id == id) return path
            if (node is ModNode.Folder) pathTo(id, path + node.id)?.let { return it }
        }
        return null
    }

    /** Every file inside the folder, the tree walked in order. */
    fun files(folder: ModNode.Folder = root): List<ModNode.File> =
        folder.children.flatMap { if (it is ModNode.Folder) files(it) else if (it is ModNode.File) listOf(it) else emptyList() }

    /** Whether the node is the file with the playback state or a folder on the way to it. */
    fun onPlaybackPath(node: ModNode, focusId: String?): Boolean {
        if (focusId == null) return false
        if (node.id == focusId) return true
        return node is ModNode.Folder && node.children.any { onPlaybackPath(it, focusId) }
    }
}

/** The tree as JSON: one file, changed as a whole. */
object ModTreeJson {
    fun encode(tree: ModTree): String = JSONObject().put("root", encodeNode(tree.root)).put(
        "parameters", JSONObject().put("menuIcons", tree.parameters.menuIcons),
    ).toString(1)

    fun decode(text: String): ModTree {
        val json = JSONObject(text)
        val root = decodeNode(json.getJSONObject("root")) as? ModNode.Folder ?: ModNode.Folder()
        val parameters = json.optJSONObject("parameters")
        return ModTree(root, ModParameters(parameters?.optBoolean("menuIcons", true) ?: true))
    }

    private fun encodeNode(node: ModNode): JSONObject = JSONObject().put("type", node.type).put("id", node.id).put("title", node.title).put("icon", encodeIcon(node.icon)).also { json ->
        when (node) {
            is ModNode.Folder -> json.put("children", JSONArray().also { array -> node.children.forEach { array.put(encodeNode(it)) } })
            is ModNode.App -> json.put("package", node.packageName ?: "").put("intent", node.intentUri ?: "")
            is ModNode.File -> {
                json.put("kind", node.playback.kind).put("key", node.playback.key).put("extra", node.playback.extra)
                if (node.picture != ClusterPictures.AUTO) json.put("picture", node.picture)
            }
        }
    }

    private fun decodeNode(json: JSONObject): ModNode {
        val icon = decodeIcon(json.optJSONObject("icon"))
        return when (json.getString("type")) {
            "folder" -> ModNode.Folder(json.getJSONArray("children").let { array -> MutableList(array.length()) { decodeNode(array.getJSONObject(it)) } })
            "app" -> ModNode.App(json.optString("package").ifBlank { null }, json.optString("intent").ifBlank { null })
            else -> ModNode.File(PlaybackRef(json.optString("kind"), json.optString("key"), json.optString("extra")))
        }.also { node ->
            node.id = json.optString("id").ifBlank { UUID.randomUUID().toString() }
            node.title = json.optString("title")
            node.icon = icon
            if (node is ModNode.File) node.picture = json.optInt("picture", ClusterPictures.AUTO)
        }
    }

    private fun encodeIcon(icon: ModIcon): JSONObject = when (icon) {
        is ModIcon.None -> JSONObject().put("type", "none")
        is ModIcon.BuiltIn -> JSONObject().put("type", "builtin").put("id", icon.id)
        is ModIcon.Picture -> JSONObject().put("type", "picture").put("levels", Base64.getEncoder().encodeToString(icon.levels))
    }

    private fun decodeIcon(json: JSONObject?): ModIcon = when (json?.optString("type")) {
        "builtin" -> ModIcon.BuiltIn(json.optInt("id"))
        "picture" -> runCatching { ModIcon.Picture(Base64.getDecoder().decode(json.optString("levels"))) }.getOrDefault(ModIcon.None)
        else -> ModIcon.None
    }
}
