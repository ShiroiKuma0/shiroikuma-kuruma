package shiroikuma.kuruma

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.annotation.StringRes
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import net.prototux.aare.R
import net.prototux.aare.Settings
import net.prototux.aare.SettingsBackup
import org.json.JSONArray
import org.json.JSONObject

/**
 * The backup of the app: one ZIP, named "shiroikuma-kuruma_<yyyy-MM-dd_HH-mm-ss>.zip", with one
 * entry per category. Nothing here touches a screen; the panel and (later) the automation call it.
 *
 * What the settings category carries is decided by upstream's SettingsBackup, key by key: the
 * car's keys, paired cars, servers and tokens stay out there, and so they stay out here.
 */
object SkBackup {
    const val FORMAT = "shiroikuma-kuruma-backup"
    const val VERSION = 1
    const val FILE_PREFIX = "shiroikuma-kuruma_"
    private const val MIME_ZIP = "application/zip"

    /** A font file larger than this is not restored, and neither is a JSON entry larger than upstream's limit. */
    private const val FONT_LIMIT = 40 * 1024 * 1024
    /** The screenshots of the layouts, part of the UI category; ours are far under the limit. */
    private const val PICTURES = "layouts/"
    private const val PICTURE_LIMIT = 12 * 1024 * 1024

    /** A tickable part of the backup. [id] names its entry in the ZIP. */
    enum class Cat(val id: String, @StringRes val label: Int, val onByDefault: Boolean = true) {
        UI("ui", R.string.sk_backup_cat_ui),
        SETTINGS("settings", R.string.sk_backup_cat_settings),
        FONTS("fonts", R.string.sk_backup_cat_fonts, onByDefault = false);

        val entry: String get() = if (this == FONTS) "fonts/" else "$id.json"

        companion object {
            fun ofId(id: String): Cat? = entries.firstOrNull { it.id == id }
            val defaults: Set<Cat> get() = entries.filter { it.onByDefault }.toSet()
            fun ofEntry(name: String): Cat? = entries.firstOrNull { if (it == FONTS) name.startsWith("fonts/") else name == it.entry || (it == UI && name.startsWith(PICTURES)) }
        }
    }

    class Written(val name: String, val bytes: Long, val categories: Int)

    /** What a restore did: the categories taken, and the settings upstream's rules left out. */
    class Restored(val categories: Int, val skipped: Int, val blocked: List<String>)

    fun fileName(): String = FILE_PREFIX + SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(Date()) + ".zip"

    // ------------------------------------------------------------------ writing

    /**
     * Writes [categories] into [out] as a ZIP and closes it. [onProgress] is told the category being
     * written, its position and the count; [isCancelled] is asked between categories and between
     * font files, so that a cancel unwinds at a boundary. Returns the categories written.
     */
    fun writeZip(
        context: Context, categories: Set<Cat>, out: OutputStream,
        onProgress: ((cat: Cat, position: Int, total: Int) -> Unit)? = null,
        isCancelled: () -> Boolean = { false },
    ): Set<Cat> {
        val ordered = Cat.entries.filter { it in categories }
        val written = LinkedHashSet<Cat>()
        ZipOutputStream(out).use { zip ->
            zip.json("manifest.json", JSONObject().apply {
                put("format", FORMAT)
                put("version", VERSION)
                put("app", context.packageName)
                put("appVersion", runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty())
                put("createdTs", System.currentTimeMillis())
                put("categories", JSONArray(ordered.map { it.id }))
            })
            ordered.forEachIndexed { index, cat ->
                if (isCancelled()) return written
                onProgress?.invoke(cat, index + 1, ordered.size)
                when (cat) {
                    Cat.UI -> {
                        zip.json(cat.entry, SkUi.toJson())
                        // The screenshots the layouts use; one left behind by a deleted layout is not taken.
                        SkDash.layouts.mapNotNull { l -> l.picture.takeIf { it.isNotEmpty() }?.let { File(SkLayoutPictures.dir(context), it) } }.filter { it.isFile }.forEach { picture ->
                            if (isCancelled()) return written
                            zip.putNextEntry(ZipEntry(PICTURES + picture.name))
                            picture.inputStream().use { it.copyTo(zip) }
                            zip.closeEntry()
                        }
                    }
                    Cat.SETTINGS -> zip.json(cat.entry, SettingsBackup.export(Settings(context).all))
                    Cat.FONTS -> SkFonts.dir(context).listFiles().orEmpty().filter { it.isFile && !it.name.endsWith(".part") }.sortedBy { it.name }.forEach { font ->
                        if (isCancelled()) return written
                        zip.putNextEntry(ZipEntry("fonts/${font.name}"))
                        font.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
                written += cat
            }
        }
        return written
    }

    /**
     * Writes the backup into the plain directory [dir] (made if missing): under a ".part" name
     * first, renamed once whole, removed on a failure or a cancel. Null when cancelled.
     */
    fun exportToDirectory(
        context: Context, dir: File, categories: Set<Cat>,
        onProgress: ((cat: Cat, position: Int, total: Int) -> Unit)? = null,
        isCancelled: () -> Boolean = { false },
    ): Written? {
        if (!dir.isDirectory && !dir.mkdirs()) error("cannot create ${dir.path}")
        val target = File(dir, fileName())
        val part = File(dir, "${target.name}.part")
        try {
            val written = writeZip(context, categories, part.outputStream(), onProgress, isCancelled)
            if (isCancelled()) return null
            if (!part.renameTo(target)) error("cannot rename to ${target.name}")
            return Written(target.absolutePath, target.length(), written.size)
        } finally {
            part.delete()
        }
    }

    /** "4.6 MB", "1.20 GB": the size as the batch's report shows it. */
    fun humanSize(bytes: Long): String = when {
        bytes >= 1_073_741_824L -> String.format(Locale.ROOT, "%.2f GB", bytes / 1_073_741_824.0)
        bytes >= 1_048_576L -> String.format(Locale.ROOT, "%.1f MB", bytes / 1_048_576.0)
        bytes >= 1024L -> String.format(Locale.ROOT, "%.1f kB", bytes / 1024.0)
        else -> "$bytes B"
    }

    /** The real path of a directory chosen on the device's own storage ("primary:Backups"), where there is one. */
    fun treePath(tree: String): String? = runCatching {
        val id = DocumentsContract.getTreeDocumentId(Uri.parse(tree))
        if (id.startsWith("primary:")) "/storage/emulated/0/" + id.removePrefix("primary:") else null
    }.getOrNull()

    private fun ZipOutputStream.json(name: String, json: JSONObject) {
        putNextEntry(ZipEntry(name))
        write(json.toString(2).toByteArray())
        closeEntry()
    }

    /**
     * Writes the backup into the directory [tree] names. The archive is written under a ".part"
     * name and takes its final name only once it is complete; a failure removes the part, so
     * that nothing half-written ever looks like a backup.
     */
    fun exportToTree(
        context: Context, tree: Uri, categories: Set<Cat>,
        onProgress: ((cat: Cat, position: Int, total: Int) -> Unit)? = null,
        isCancelled: () -> Boolean = { false },
    ): Written? {
        val resolver = context.contentResolver
        val name = fileName()
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        var part: Uri? = null
        try {
            part = DocumentsContract.createDocument(resolver, parent, MIME_ZIP, "$name.part") ?: error("no document")
            val counter = Counting(resolver.openOutputStream(part) ?: error("no stream"))
            val written = writeZip(context, categories, counter, onProgress, isCancelled)
            if (isCancelled()) { DocumentsContract.deleteDocument(resolver, part); return null }
            DocumentsContract.renameDocument(resolver, part, name) ?: error("no rename")
            return Written(name, counter.count, written.size)
        } catch (e: Exception) {
            part?.let { runCatching { DocumentsContract.deleteDocument(resolver, it) } }
            throw e
        }
    }

    internal class Counting(val out: OutputStream) : OutputStream() {
        var count = 0L
        override fun write(b: Int) { out.write(b); count++ }
        override fun write(b: ByteArray, off: Int, len: Int) { out.write(b, off, len); count += len }
        override fun flush() = out.flush()
        override fun close() = out.close()
    }

    // ------------------------------------------------------------------ reading

    /**
     * Reads a backup from [input] and returns what to apply; nothing is changed yet except the
     * font files, which are only added. A file is not trusted: entries are matched by name, sizes
     * are limited, and each JSON goes through the same checks as upstream's own import.
     */
    fun read(context: Context, input: InputStream, categories: Set<Cat>): Pending {
        var ui: JSONObject? = null
        var settings: SettingsBackup.Imported? = null
        var fonts = false
        var known = false
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.name == "manifest.json") {
                    val manifest = JSONObject(SettingsBackup.readLimited(zip).toString(Charsets.UTF_8))
                    require(manifest.optString("format") == FORMAT && manifest.optInt("version", -1) in 1..VERSION) { "not a backup of this app" }
                    known = true
                    continue
                }
                val cat = Cat.ofEntry(entry.name) ?: continue
                if (cat !in categories || entry.isDirectory) continue
                when (cat) {
                    Cat.UI -> if (entry.name.startsWith(PICTURES)) unpack(zip, SkLayoutPictures.dir(context), entry.name, PICTURE_LIMIT) else ui = JSONObject(SettingsBackup.readLimited(zip).toString(Charsets.UTF_8))
                    Cat.SETTINGS -> settings = SettingsBackup.import(JSONObject(SettingsBackup.readLimited(zip).toString(Charsets.UTF_8)))
                    Cat.FONTS -> if (unpack(zip, SkFonts.dir(context), entry.name, FONT_LIMIT)) fonts = true
                }
            }
        }
        require(known) { "not a backup of this app" }
        return Pending(ui, settings, fonts)
    }

    /** Writes one file of the archive into [dir], under its name alone, never a path out of it; false when the name is no file's. */
    private fun unpack(zip: ZipInputStream, dir: File, entry: String, limit: Int): Boolean {
        val name = File(entry).name
        if (name.isBlank() || name.startsWith(".")) return false
        val part = File(dir, "$name.part")
        try {
            part.outputStream().use { out ->
                val buffer = ByteArray(65536)
                var total = 0L
                while (true) {
                    val n = zip.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= limit) { "file too large" }
                    out.write(buffer, 0, n)
                }
            }
            return part.renameTo(File(dir, name))
        } finally {
            part.delete()
        }
    }

    /** A backup read and checked, to be applied on the main thread. */
    class Pending(private val ui: JSONObject?, private val settings: SettingsBackup.Imported?, private val fonts: Boolean) {
        fun apply(context: Context): Restored {
            settings?.let { Settings(context).restore(it.values) }
            SkUi.init(context)
            ui?.let { SkUi.fromJson(it) }
            if (fonts) SkUi.fontsChanged()
            return Restored(listOfNotNull(ui, settings, fonts.takeIf { it }).size, settings?.skipped?.size ?: 0, settings?.blocked.orEmpty())
        }
    }

    // ------------------------------------------------------------------ the directory

    /** Keeps the right to the directory the picker returned, across restarts. */
    fun keep(context: Context, tree: Uri) {
        context.contentResolver.takePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        SkUi.storeExportDir(tree.toString())
    }

    /** The directory as a person reads it: "Backups" of "primary:Backups", or the whole id. */
    fun directoryName(tree: String): String = runCatching {
        DocumentsContract.getTreeDocumentId(Uri.parse(tree)).substringAfter(':').ifBlank { DocumentsContract.getTreeDocumentId(Uri.parse(tree)) }
    }.getOrDefault(tree)

    /** The newest complete backup in the directory, with its time; a ".part" is never one. */
    fun newest(context: Context, tree: Uri): Pair<String, Long>? = runCatching {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        var best: Pair<String, Long>? = null
        context.contentResolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_LAST_MODIFIED), null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(0) ?: continue
                if (!name.startsWith(FILE_PREFIX) || !name.endsWith(".zip")) continue
                val modified = c.getLong(1)
                if (best == null || modified > best!!.second) best = name to modified
            }
        }
        best
    }.getOrNull()

    fun stamp(millis: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(Date(millis))

    /** Starts the app again from its launcher entry, then ends this process. */
    fun restart(context: Context) {
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        }
        Runtime.getRuntime().exit(0)
    }
}
