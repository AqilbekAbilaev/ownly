package app.ownly.app

import androidx.compose.animation.Crossfade
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun developed(file: File?, width: Int): ImageBitmap? {
    val image by produceState<ImageBitmap?>(null, file) {
        value = file?.takeIf { it.exists() }?.let {
            withContext(Dispatchers.IO) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(it.path, bounds)
                val scale = generateSequence(1) { step -> step * 2 }.first { step -> bounds.outWidth / (step * 2) < width }
                BitmapFactory.decodeFile(it.path, BitmapFactory.Options().apply { inSampleSize = scale })?.asImageBitmap()
            }
        }
    }
    return image
}

@Composable
fun Picture(file: File?, name: String, category: String, size: Dp, stroke: Float, modifier: Modifier = Modifier, width: Int = 1080) {
    Box(modifier.background(Tile), contentAlignment = Alignment.Center) {
        Crossfade(developed(file, width), Modifier.fillMaxSize(), brisk(), "photo") { shown ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (shown != null) {
                    Image(shown, name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Emblem(category, size, stroke)
                }
            }
        }
    }
}
