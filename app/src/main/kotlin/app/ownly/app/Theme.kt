package app.ownly.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF111111)
val Muted = Color(0xFF5F5F5A)
val Tile = Color(0xFFF3F3F0)
val Line = Color(0xFFE2E2DD)
val Accent = Color(0xFFC8410F)

val Starting = listOf(
    "Clothes", "Shoes and bags", "Electronics", "Books", "Documents", "Kitchen",
    "Furniture", "Sports and outdoor", "Personal care", "Tools", "Other",
)

@Composable
fun OwnlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink,
            onPrimary = Color.White,
            background = Color.White,
            surface = Color.White,
            onSurface = Ink,
            secondary = Accent,
        ),
        content = content,
    )
}
