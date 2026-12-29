package app.ownly.app

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * One zip file holding the stored events, the categories and every photo in the app's folder.
 */
class Parcel(private val folder: File) {
    fun write(out: OutputStream, texts: Map<String, String>) {
        ZipOutputStream(out).use { zip ->
            texts.forEach { (name, text) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
            File(folder, "photos").listFiles().orEmpty().filter { it.isFile }.forEach { photo ->
                zip.putNextEntry(ZipEntry("photos/${photo.name}"))
                photo.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
    fun read(input: InputStream): Map<String, String> {
        val photos = File(folder, "photos").also { it.mkdirs() }
        val texts = mutableMapOf<String, String>()
        ZipInputStream(input).use { zip ->
            generateSequence { zip.nextEntry }.forEach { entry ->
                val name = entry.name
                when {
                    name == "events.csv" || name == "categories.txt" -> texts[name] = zip.readBytes().decodeToString()
                    Regex("photos/[A-Za-z0-9-]+\\.jpg").matches(name) ->
                        File(photos, name.removePrefix("photos/")).outputStream().use { zip.copyTo(it) }
                }
            }
        }
        require(texts["events.csv"].orEmpty().isNotEmpty()) { "Import found no events.csv in the chosen file" }
        return texts
    }
}
