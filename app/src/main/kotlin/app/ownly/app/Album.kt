package app.ownly.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.util.UUID

/**
 * The app's private folder of photos, which shrinks every picture it keeps to save space.
 */
class Album(private val context: Context) {
    fun keep(uri: Uri): String {
        val name = "photos/${UUID.randomUUID()}.jpg"
        val target = File(context.filesDir, name).also { it.parentFile?.mkdirs() }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
        val scale = generateSequence(1) { it * 2 }.first { maxOf(bounds.outWidth, bounds.outHeight) / (it * 2) < 1600 }
        val bitmap = context.contentResolver.openInputStream(uri).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = scale })
        } ?: error("Photo at $uri could not be read")
        val turn = context.contentResolver.openInputStream(uri).use {
            ExifInterface(checkNotNull(it) { "Photo at $uri could not be opened" }).rotationDegrees
        }
        target.outputStream().use {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(turn.toFloat()) }, true)
                .compress(Bitmap.CompressFormat.JPEG, 82, it)
        }
        return name
    }
    fun shot(): Uri = FileProvider.getUriForFile(
        context,
        "app.ownly.camera",
        File(context.cacheDir, "camera/shot.jpg").also { it.parentFile?.mkdirs() },
    )
    fun file(path: String): File = File(context.filesDir, path)
}
