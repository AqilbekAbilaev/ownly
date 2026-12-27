package app.ownly.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.AtPlace
import app.ownly.domain.Category
import app.ownly.domain.Donate
import app.ownly.domain.Everything
import app.ownly.domain.InCategory
import app.ownly.domain.Inventory
import app.ownly.domain.Keep
import app.ownly.domain.Place
import app.ownly.domain.Query
import app.ownly.domain.Trash
import app.ownly.domain.Verdict

@Composable
fun ReviewScreen(
    inventory: Inventory,
    album: Album,
    names: List<String>,
    onDecide: (String, Verdict) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var set by remember { mutableStateOf("All") }
    var queue by remember { mutableStateOf(emptyList<String>()) }
    var done by remember { mutableStateOf(emptyList<String>()) }
    var selling by remember { mutableStateOf(false) }
    val sets = listOf("All") + names.filter { inventory.count(Category(it)) > 0 } + inventory.places().map { "At $it" }
    fun query(name: String): Query = when {
        name == "All" -> Everything()
        name.startsWith("At ") -> AtPlace(Place(name.removePrefix("At ")))
        else -> InCategory(Category(name))
    }
    fun start(name: String) {
        set = name
        queue = inventory.due(query(name)).map { it.print(Face()).text("tag") }
        done = emptyList()
    }
    LaunchedEffect(inventory.count() > 0) {
        if (queue.isEmpty()) start(set)
    }
    val current = queue.firstOrNull { it !in done }
    fun decide(verdict: Verdict) {
        current?.let { onDecide(it, verdict); done = done + it }
    }
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 24.dp), verticalAlignment = Alignment.Bottom) {
            Text("Review: $set", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Text("${done.size} of ${queue.size}", color = Muted)
        }
        LinearProgressIndicator(
            progress = { if (queue.isEmpty()) 0f else done.size.toFloat() / queue.size },
            color = Ink,
            trackColor = Line,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sets) { name -> Chip(name, set == name) { start(name) } }
        }
        if (current == null) {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (inventory.count() == 0) "Add some things first." else "All reviewed.", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Pick another set above, or come back later.", color = Muted, modifier = Modifier.padding(top = 6.dp))
            }
        } else {
            val face = inventory.thing(current).print(Face())
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 14.dp).clip(RoundedCornerShape(24.dp)).background(Tile),
            ) {
                Picture(
                    face.text("photo").takeIf { it.isNotEmpty() }?.let { album.file(it) },
                    face.text("name"),
                    96.sp,
                    Modifier.weight(1f).fillMaxWidth(),
                )
                Column(Modifier.padding(20.dp)) {
                    Text(face.text("name"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(
                        listOf(
                            face.text("place"),
                            "added ${day(face.text("added"))}",
                            face.text("reviewed").let { if (it.isEmpty()) "first review" else "reviewed ${day(it)}" },
                        ).filter { it.isNotEmpty() }.joinToString(" · "),
                        color = Muted,
                        fontSize = 14.sp,
                    )
                    Text(
                        "Do I use it? Would I buy it again today? Would I miss it?",
                        color = Ink,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { decide(Keep()) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(56.dp),
                ) { Text("Keep", fontWeight = FontWeight.SemiBold) }
                OutlinedButton(onClick = { decide(Donate()) }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(56.dp)) {
                    Text("Donate", color = Ink, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 10.dp)) {
                OutlinedButton(onClick = { selling = true }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(56.dp)) {
                    Text("Sell", color = Ink, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = { decide(Trash()) }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(56.dp)) {
                    Text("Trash", color = Accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        TextButton(
            onClick = { onUndo(); done = done.dropLast(1) },
            enabled = done.isNotEmpty(),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) { Text("Undo last decision", color = Muted) }
    }
    if (selling) {
        LetGoDialog({ selling = false }) { verdict -> selling = false; decide(verdict) }
    }
}
