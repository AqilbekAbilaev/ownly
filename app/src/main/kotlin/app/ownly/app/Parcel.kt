package app.ownly.app

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * One zip file holding the stored events and every photo, written to or read from wherever the owner chose.
 */
class Parcel(private val context: Context) {
    fun write(uri: Uri, events: String) {
        val out = checkNotNull(context.contentResolver.openOutputStream(uri)) { "Export could not open $uri for writing" }
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("events.csv"))
            zip.write(events.toByteArray())
            zip.closeEntry()
            File(context.filesDir, "photos").listFiles().orEmpty().filter { it.isFile }.forEach { photo ->
                zip.putNextEntry(ZipEntry("photos/${photo.name}"))
                photo.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
    fun read(uri: Uri): String {
        val input = checkNotNull(context.contentResolver.openInputStream(uri)) { "Import could not open $uri for reading" }
        val folder = File(context.filesDir, "photos").also { it.mkdirs() }
        var events = ""
        ZipInputStream(input).use { zip ->
            generateSequence { zip.nextEntry }.forEach { entry ->
                val name = entry.name
                when {
                    name == "events.csv" -> events = zip.readBytes().decodeToString()
                    Regex("photos/[A-Za-z0-9-]+\\.jpg").matches(name) ->
                        File(folder, name.removePrefix("photos/")).outputStream().use { zip.copyTo(it) }
                }
            }
        }
        require(events.isNotEmpty()) { "Import found no events.csv in the chosen file" }
        return events
    }
}
