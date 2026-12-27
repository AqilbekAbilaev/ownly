package app.ownly.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun ProgressScreen(inventory: Inventory, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val gone = inventory.gone().map { it.print(Face()) }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        if (inventory.count() == 0 && gone.isEmpty()) {
            Text("Progress", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Add your things first; your count will show here.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            return@Column
        }
        val now = System.currentTimeMillis()
        val start = inventory.began()
        val moments = (0..12).map { start + (now - start) * it / 12 }
        val counts = inventory.counts(moments)
        val zone = ZoneId.systemDefault()
        val evening = Instant.ofEpochMilli(start).atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val first = inventory.counts(listOf(minOf(evening, now))).first()
        Text("From $first on logging day to", color = Muted, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${inventory.count()}", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = Ink)
            if (first > 0 && inventory.count() < first) {
                Text(
                    "  −${(first - inventory.count()) * 100 / first}%",
                    fontSize = 22.sp,
                    color = Accent,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
        }
        Canvas(Modifier.fillMaxWidth().height(150.dp).padding(vertical = 12.dp)) {
            val top = counts.max().coerceAtLeast(1).toFloat()
            val points = counts.mapIndexed { index, count ->
                Offset(size.width * index / (counts.size - 1), size.height * (1 - count / top))
            }
            drawLine(Line, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 2f)
            drawPath(
                Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                },
                Ink,
                style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawCircle(Accent, 10f, points.last())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(day(start.toString()), color = Muted, fontSize = 12.sp)
            Text("Today", color = Muted, fontSize = 12.sp)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("donated", "sold", "trashed").forEach { status ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Tile).padding(12.dp)) {
                    Text("${gone.count { it.text("status") == status }}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(status, color = Muted, fontSize = 13.sp)
                }
            }
        }
        val month = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        Text("${gone.count { (it.text("gone").toLongOrNull() ?: 0) >= month }} let go this month", color = Ink, fontWeight = FontWeight.SemiBold)
        Text("Let go recently", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
        gone.take(20).forEach { face ->
            Column(Modifier.clickable { onOpen(face.text("tag")) }) {
                Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(face.text("name"), color = Ink)
                    Text(
                        listOf(
                            face.text("status").replaceFirstChar { it.uppercase() },
                            face.text("amount").let { if (it.isEmpty()) "" else "$it UZS" },
                            day(face.text("gone")),
                        ).filter { it.isNotEmpty() }.joinToString(" · "),
                        color = Muted,
                    )
                }
                HorizontalDivider(color = Line)
            }
        }
    }
}
