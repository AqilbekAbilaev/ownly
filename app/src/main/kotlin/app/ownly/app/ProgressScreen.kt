package app.ownly.app

import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.Inventory
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun ProgressScreen(inventory: Inventory, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val gone = remember(inventory) { inventory.gone().map { it.print(Face()) } }
    val drawn = remember { Animatable(0f) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 20.dp)) {
        if (inventory.count() == 0 && gone.isEmpty()) {
            item {
                Heading("Progress", 28.sp)
                Text("Add your things first; your count will show here.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            }
        } else {
            item { Summary(inventory, gone, drawn) }
            items(gone, key = { it.text("tag") }) { face -> Parting(face) { onOpen(face.text("tag")) } }
        }
    }
}

@Composable
private fun Summary(inventory: Inventory, gone: List<Face>, drawn: Animatable<Float, AnimationVector1D>) {
    val now = remember(inventory) { System.currentTimeMillis() }
    val decline = remember(inventory) { Decline(inventory, now, ZoneId.systemDefault()) }
    val month = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    Column {
        Text("From ${decline.first()} on logging day to", color = Muted, fontSize = 13.sp)
        Count(inventory.count(), 64.sp, if (decline.lost() > 0) "−${decline.lost() * 100 / decline.first()}%" else "", Accent)
        Curve(remember(inventory) { inventory.counts(decline.moments()) }, drawn)
        Row(Modifier.fillMaxWidth().padding(top = 7.dp, start = 10.dp, end = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(brief(inventory.began().toString()), color = Muted, fontSize = 11.sp)
            Text(brief(now.toString()), color = Muted, fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("donated", "sold", "trashed").forEach { status ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Tile).padding(12.dp)) {
                    Heading("${gone.count { it.text("status") == status }}", 24.sp)
                    Text(status, color = Muted, fontSize = 13.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Let go recently", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("${gone.count { (it.text("gone").toLongOrNull() ?: 0) >= month }} this month", color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun Parting(face: Face, onOpen: () -> Unit) {
    Column(Modifier.clickable(onClick = onOpen)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(face.text("name"), fontSize = 15.sp, color = Ink, modifier = Modifier.weight(1f))
            Text(
                listOf(
                    "${chapter(face)} ${money(face.text("amount"))}".trim(),
                    brief(face.text("gone")),
                ).joinToString(" · "),
                fontSize = 15.sp,
                color = Muted,
            )
        }
        HorizontalDivider(color = Rule)
    }
}

@Composable
private fun Curve(counts: List<Int>, drawn: Animatable<Float, AnimationVector1D>) {
    LaunchedEffect(Unit) { drawn.animateTo(1f, calm()) }
    Canvas(Modifier.fillMaxWidth().padding(top = 18.dp).height(130.dp)) {
        val span = (counts.max() - counts.min()).coerceAtLeast(1)
        val points = counts.mapIndexed { index, count ->
            Offset(
                10.dp.toPx() + (size.width - 20.dp.toPx()) * index / (counts.size - 1),
                10.dp.toPx() + 114.dp.toPx() * (counts.max() - count) / span,
            )
        }
        drawLine(Rule, Offset(10.dp.toPx(), size.height), Offset(size.width - 10.dp.toPx(), size.height), strokeWidth = 1.dp.toPx())
        val measure = PathMeasure().apply {
            setPath(
                Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                },
                false,
            )
        }
        val reach = measure.length * drawn.value
        drawPath(
            Path().also { measure.getSegment(0f, reach, it, true) },
            Ink,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(Accent, 5.dp.toPx(), if (drawn.value < 1f) measure.getPosition(reach) else points.last())
    }
}
