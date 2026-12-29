package app.ownly.app

import androidx.compose.runtime.getValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GridIcon = line("M5.5 4h4A1.5 1.5 0 0 1 11 5.5v4A1.5 1.5 0 0 1 9.5 11h-4A1.5 1.5 0 0 1 4 9.5v-4A1.5 1.5 0 0 1 5.5 4z M14.5 4h4A1.5 1.5 0 0 1 20 5.5v4a1.5 1.5 0 0 1-1.5 1.5h-4A1.5 1.5 0 0 1 13 9.5v-4A1.5 1.5 0 0 1 14.5 4z M5.5 13h4a1.5 1.5 0 0 1 1.5 1.5v4A1.5 1.5 0 0 1 9.5 20h-4A1.5 1.5 0 0 1 4 18.5v-4A1.5 1.5 0 0 1 5.5 13z M14.5 13h4a1.5 1.5 0 0 1 1.5 1.5v4a1.5 1.5 0 0 1-1.5 1.5h-4a1.5 1.5 0 0 1-1.5-1.5v-4a1.5 1.5 0 0 1 1.5-1.5z")
val ReviewIcon = line("M8 3h8a3 3 0 0 1 3 3v12a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V6a3 3 0 0 1 3-3z M9 12l2 2 4-4")
val ProgressIcon = line("M4 6l6 6 4-3 6 8")
val SlidersIcon = line("M4 7h9 M17 7h3 M15 5v4 M4 17h3 M11 17h9 M9 15v4")
val PlusIcon = line("M12 5v14 M5 12h14", 2.2f)
val CloseIcon = line("M6 6l12 12 M18 6L6 18", 2.4f)
val BackIcon = line("M15 5l-7 7 7 7", 2.2f)
val DownIcon = line("M6 9l6 6 6-6")
val SearchIcon = line("M4 11a7 7 0 1 0 14 0a7 7 0 1 0-14 0z M20 20l-4-4")
val CameraIcon = line("M3 8h4l2-3h6l2 3h4v12H3z M8 13a4 4 0 1 0 8 0a4 4 0 1 0-8 0z", 1.6f)

fun line(path: String, stroke: Float = 2f): ImageVector = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    .addPath(
        PathParser().parsePathString(path).toNodes(),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = stroke,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
    .build()

@Composable
fun BottomBar(route: String, onPick: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = Rule)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(Triple("things", "Things", GridIcon), Triple("review", "Review", ReviewIcon), Triple("progress", "Progress", ProgressIcon))
                .forEach { (key, label, icon) ->
                    val chosen = route == key
                    val tint by animateColorAsState(if (chosen) Ink else Muted, brisk(), label = "tab")
                    Column(
                        Modifier
                            .weight(1f)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onPick(key) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(icon, label, tint = tint, modifier = Modifier.size(24.dp))
                        Text(
                            label,
                            fontSize = 12.sp,
                            color = tint,
                            fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                }
        }
    }
}
