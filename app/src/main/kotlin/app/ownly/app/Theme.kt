package app.ownly.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.ownly.R

val Ink = Color(0xFF111111)
val Soft = Color(0xFF3A3A36)
val Muted = Color(0xFF5F5F5A)
val Tile = Color(0xFFF3F3F0)
val Line = Color(0xFFE2E2DD)
val Rule = Color(0xFFECECE8)
val Accent = Color(0xFFC8410F)

val Inter = family(R.font.inter, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
val Grotesk = family(R.font.space_grotesk, FontWeight.Medium, FontWeight.Bold)

val Starting = listOf(
    "Clothes", "Shoes and bags", "Electronics", "Books", "Documents", "Kitchen",
    "Furniture", "Sports and outdoor", "Personal care", "Tools", "Other",
)

@OptIn(ExperimentalTextApi::class)
private fun family(file: Int, vararg weight: FontWeight): FontFamily = FontFamily(
    weight.map { Font(file, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight))) },
)

private fun plain(size: Int, weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
    fontFamily = Inter,
    fontSize = size.sp,
    fontWeight = weight,
)

@Composable
fun OwnlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink,
            onPrimary = Color.White,
            background = Color.White,
            surface = Color.White,
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = Tile,
            onSurface = Ink,
            onSurfaceVariant = Muted,
            outline = Line,
            outlineVariant = Line,
            secondary = Accent,
        ),
        typography = Typography(
            headlineSmall = TextStyle(fontFamily = Grotesk, fontSize = 24.sp, fontWeight = FontWeight.Bold),
            bodyLarge = plain(15),
            bodyMedium = plain(14),
            bodySmall = plain(13),
            labelLarge = plain(14, FontWeight.Medium),
            labelMedium = plain(12),
            labelSmall = plain(11),
        ),
        content = content,
    )
}

@Composable
fun Heading(text: String, size: TextUnit, modifier: Modifier = Modifier) {
    Text(
        text,
        fontFamily = Grotesk,
        fontWeight = FontWeight.Bold,
        fontSize = size,
        lineHeight = 1.1.em,
        letterSpacing = (-0.02).em,
        color = Ink,
        modifier = modifier,
    )
}
