package app.ownly.app

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

fun <T> brisk(): TweenSpec<T> = tween(220, easing = FastOutSlowInEasing)

fun <T> calm(): TweenSpec<T> = tween(700, easing = FastOutSlowInEasing)

fun swap(): ContentTransform = fadeIn(brisk()) togetherWith fadeOut(tween(120))

fun travel(from: String, to: String): ContentTransform {
    val deeper = depth(to) > depth(from)
    return if ("photo" in listOf(from, to)) {
        swap()
    } else if ("add" in listOf(from, to)) {
        (fadeIn(brisk()) + slideInVertically(brisk()) { if (deeper) it / 6 else 0 }) togetherWith
            (fadeOut(brisk()) + slideOutVertically(brisk()) { if (deeper) 0 else it / 6 })
    } else {
        (fadeIn(brisk()) + slideInHorizontally(brisk()) { if (deeper) it / 5 else -it / 5 }) togetherWith
            (fadeOut(brisk()) + slideOutHorizontally(brisk()) { if (deeper) -it / 5 else it / 5 })
    }
}

fun deal(forward: Boolean): ContentTransform {
    return if (forward) {
        (fadeIn(brisk()) + scaleIn(brisk(), 0.94f)) togetherWith (fadeOut(brisk()) + slideOutHorizontally(brisk()) { -it })
    } else {
        (fadeIn(brisk()) + slideInHorizontally(brisk()) { -it }) togetherWith (fadeOut(brisk()) + scaleOut(brisk(), 0.94f))
    }
}

@Composable
fun Modifier.sinking(source: InteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, tween(120), label = "press")
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

private fun depth(route: String): Int = when (route) {
    "tabs" -> 0
    "edit" -> 2
    else -> 1
}
