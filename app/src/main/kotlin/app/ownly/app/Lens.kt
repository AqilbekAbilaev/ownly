package app.ownly.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

/**
 * The view of one photo in a window, which enlarges it up to five times and stops at its edges.
 */
class Lens(private val window: Size, private val picture: Size, private val scale: Float, private val shift: Offset) {
    constructor(window: Size, picture: Size) : this(window, picture, 1f, Offset.Zero)
    fun moved(factor: Float, spot: Offset, pan: Offset): Lens {
        val next = (scale * factor).coerceIn(1f, 5f)
        val free = spot - (spot - shift) * (next / scale) + pan
        val fit = next * minOf(window.width / picture.width, window.height / picture.height)
        return Lens(
            window,
            picture,
            next,
            Offset(held(free.x, picture.width * fit - window.width), held(free.y, picture.height * fit - window.height)),
        )
    }
    fun toggled(spot: Offset): Lens = if (scale > 1f) Lens(window, picture) else moved(2.5f, spot, Offset.Zero)
    fun scale(): Float = scale
    fun shift(): Offset = shift
    private fun held(place: Float, spare: Float): Float = if (spare > 0f) place.coerceIn(-spare / 2, spare / 2) else 0f
}
