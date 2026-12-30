package app.ownly.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PhotoScreen(face: Face, album: Album, page: Int, onClose: (Int) -> Unit) {
    val paths = face.text("photos").lines()
    val pager = rememberPagerState(page) { paths.size }
    BackHandler { onClose(pager.currentPage) }
    Box(Modifier.fillMaxSize().background(Color.White)) {
        HorizontalPager(pager, Modifier.fillMaxSize(), pageSpacing = 16.dp) { index ->
            developed(album.file(paths[index]), 3200)?.let { Zoomed(it, face.text("name")) }
        }
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            IconButton(
                onClick = { onClose(pager.currentPage) },
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White, contentColor = Ink),
                modifier = Modifier.align(Alignment.TopStart).size(44.dp),
            ) { Icon(CloseIcon, "Close photo", modifier = Modifier.size(20.dp)) }
            if (paths.size > 1) {
                Text(
                    "${pager.currentPage + 1} of ${paths.size}",
                    fontSize = 14.sp,
                    color = Ink,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .background(Color.White, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
        }
    }
}

@Composable
private fun Zoomed(image: ImageBitmap, name: String) {
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val window = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        var lens by remember(window, image) { mutableStateOf(Lens(window, Size(image.width.toFloat(), image.height.toFloat()))) }
        var tapped by remember { mutableStateOf(false) }
        val scale by animateFloatAsState(lens.scale(), if (tapped) brisk() else snap(), label = "scale")
        val shift by animateOffsetAsState(lens.shift(), if (tapped) brisk() else snap(), label = "shift")
        Image(
            image,
            name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(window, image) {
                    detectTapGestures(onDoubleTap = { spot -> tapped = true; lens = lens.toggled(spot - window.center) })
                }
                .pointerInput(window, image) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var path = Offset.Zero
                        do {
                            val event = awaitPointerEvent()
                            val pinched = event.changes.count { it.pressed && it.previousPressed } > 1
                            path += event.calculatePan()
                            if (pinched || (lens.scale() > 1f && path.getDistance() > viewConfiguration.touchSlop)) {
                                val spot = event.calculateCentroid(useCurrent = false)
                                if (spot != Offset.Unspecified) {
                                    tapped = false
                                    lens = lens.moved(event.calculateZoom(), spot - window.center, event.calculatePan())
                                }
                                event.changes.filter { it.positionChanged() }.forEach { it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
                .graphicsLayer { scaleX = scale; scaleY = scale; translationX = shift.x; translationY = shift.y },
        )
    }
}
