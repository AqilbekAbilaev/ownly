package app.ownly.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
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
    var done by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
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
    val current = queue.drop(done.size).firstOrNull()
    val share by animateFloatAsState(
        if (queue.isEmpty()) 0f else minOf(done.size + 1, queue.size).toFloat() / queue.size,
        brisk(),
        label = "share",
    )
    fun decide(verdict: Verdict) {
        current?.let {
            done = done + (verdict.event(0).print(Face()).text("status").ifEmpty { "kept" } to inventory.thing(it).print(Face()).text("name"))
            onDecide(it, verdict)
        }
    }
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            SetPicker(set, sets, Modifier.weight(1f)) { start(it) }
            if (queue.isNotEmpty()) {
                Text("${minOf(done.size + 1, queue.size)} of ${queue.size}", fontSize = 14.sp, color = Muted)
            }
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Rule)) {
            if (queue.isNotEmpty()) {
                Box(Modifier.fillMaxWidth(share).height(6.dp).background(Ink))
            }
        }
        AnimatedContent(
            done.size to current,
            Modifier.weight(1f),
            transitionSpec = { if (targetState.first == initialState.first) swap() else deal(targetState.first > initialState.first) },
            label = "card",
        ) { (_, tag) ->
            if (tag == null) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Heading(if (inventory.count() == 0) "Add some things first" else "All reviewed", 22.sp)
                    Text("Tap the title to pick another set, or come back later.", color = Muted, modifier = Modifier.padding(top = 6.dp))
                }
            } else {
                val face = remember(tag) { inventory.thing(tag).print(Face()) }
                Column(
                    Modifier.fillMaxSize().padding(top = 18.dp, bottom = 14.dp).clip(RoundedCornerShape(24.dp)).background(Tile),
                ) {
                    Picture(
                        face.text("photo").takeIf { it.isNotEmpty() }?.let { album.file(it) },
                        face.text("name"),
                        face.text("category"),
                        110.dp,
                        1f,
                        Modifier.weight(1f).fillMaxWidth(),
                    )
                    Column(Modifier.padding(start = 20.dp, top = if (face.text("photo").isEmpty()) 0.dp else 16.dp, end = 20.dp, bottom = 20.dp)) {
                        Heading(face.text("name"), 24.sp)
                        Text(
                            listOf(
                                face.text("place"),
                                "added ${brief(face.text("added"))}",
                                face.text("reviewed").let { if (it.isEmpty()) "first review" else "reviewed ${brief(it)}" },
                            ).filter { it.isNotEmpty() }.joinToString(" · "),
                            color = Muted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        Text(
                            "Do I use it? Would I buy it again today? Would I miss it?",
                            color = Soft,
                            fontSize = 14.sp,
                            lineHeight = 1.5.em,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
            }
        }
        if (current != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SolidButton("Keep", Modifier.weight(1f).height(56.dp)) { decide(Keep()) }
                LineButton("Donate", Modifier.weight(1f).height(56.dp)) { decide(Donate()) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 10.dp)) {
                LineButton("Sell", Modifier.weight(1f).height(56.dp)) { selling = true }
                LineButton("Trash", Modifier.weight(1f).height(56.dp), Accent) { decide(Trash()) }
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = 14.dp).height(44.dp), contentAlignment = Alignment.Center) {
            AnimatedContent(done.lastOrNull(), transitionSpec = { swap() }, label = "undo") { last ->
                if (last != null) {
                    TextButton(onClick = { if (last == done.lastOrNull()) { onUndo(); done = done.dropLast(1) } }) {
                        Text("Undo last: ${last.first} “${last.second}”", color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    if (selling) {
        LetGoDialog({ selling = false }) { verdict -> selling = false; decide(verdict) }
    }
}

@Composable
private fun SetPicker(set: String, sets: List<String>, modifier: Modifier, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier.clickable(onClickLabel = "Change set") { open = true },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Heading("Review: $set", 28.sp, Modifier.weight(1f, fill = false))
            Icon(DownIcon, "Change set", tint = Muted, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(open, { open = false }) {
            sets.forEach { name ->
                DropdownMenuItem(
                    text = { Text(name, color = Ink, fontWeight = if (name == set) FontWeight.SemiBold else FontWeight.Normal) },
                    onClick = { open = false; onPick(name) },
                )
            }
        }
    }
}
