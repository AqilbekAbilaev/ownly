package app.ownly.app

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.ownly.domain.AtPlace
import app.ownly.domain.Both
import app.ownly.domain.Category
import app.ownly.domain.Everything
import app.ownly.domain.InCategory
import app.ownly.domain.Inventory
import app.ownly.domain.Mentioning
import app.ownly.domain.Place
import java.time.ZoneId

@Composable
fun ThingsScreen(
    inventory: Inventory,
    album: Album,
    names: List<String>,
    onAdd: () -> Unit,
    onSettings: () -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf("") }
    var spot by remember { mutableStateOf("") }
    val query = Both(
        Both(
            if (chosen.isEmpty()) Everything() else InCategory(Category(chosen)),
            if (spot.isEmpty()) Everything() else AtPlace(Place(spot)),
        ),
        if (search.isBlank()) Everything() else Mentioning(search),
    )
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Header(inventory, onSettings)
            SearchField(search, Modifier.padding(top = 14.dp)) { search = it }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 14.dp, bottom = 12.dp)) {
                item {
                    Chip("All ${inventory.count()}", chosen.isEmpty() && spot.isEmpty()) { chosen = ""; spot = "" }
                }
                items(names.filter { inventory.count(Category(it)) > 0 }) { name ->
                    Chip("$name ${inventory.count(Category(name))}", chosen == name) { chosen = if (chosen == name) "" else name }
                }
                items(inventory.places()) { name ->
                    Chip("At $name", spot == name) { spot = if (spot == name) "" else name }
                }
            }
            val things = inventory.owned(query)
            if (things.isEmpty()) {
                Text(
                    if (inventory.count() == 0) "Nothing here yet. Tap + to add the first thing you own." else "No things match.",
                    color = Muted,
                    modifier = Modifier.padding(top = 32.dp),
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 92.dp),
            ) {
                items(things.map { it.print(Face()) }, key = { it.text("tag") }) { face ->
                    ThingTile(face, album, Modifier.animateItem()) { onOpen(face.text("tag")) }
                }
            }
        }
        val source = remember { MutableInteractionSource() }
        FloatingActionButton(
            onClick = onAdd,
            interactionSource = source,
            shape = CircleShape,
            containerColor = Ink,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 16.dp).sinking(source).size(60.dp),
        ) {
            Icon(PlusIcon, "Add item", modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun Header(inventory: Inventory, onSettings: () -> Unit) {
    val decline = remember(inventory) { Decline(inventory, System.currentTimeMillis(), ZoneId.systemDefault()) }
    val started = inventory.count() > 0 || inventory.gone().isNotEmpty()
    Box(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Column(Modifier.align(Alignment.BottomStart)) {
            Text("You own", color = Muted, fontSize = 13.sp)
            Count(inventory.count(), 48.sp, "things", Muted)
        }
        IconButton(onClick = onSettings, modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-12).dp)) {
            Icon(SlidersIcon, "Settings", tint = Muted, modifier = Modifier.size(22.dp))
        }
        if (started && decline.lost() > 0) {
            Text(
                "−${decline.lost()} since ${brief(inventory.began().toString())}",
                color = Accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 4.dp),
            )
        }
    }
}

@Composable
fun Count(count: Int, size: TextUnit, note: String, color: Color) {
    val rolling by animateIntAsState(count, calm(), label = "count")
    Text(
        buildAnnotatedString {
            append("$rolling ")
            withStyle(SpanStyle(fontSize = 22.sp, fontWeight = FontWeight.Medium, color = color, letterSpacing = 0.sp)) { append(note) }
        },
        fontFamily = Grotesk,
        fontWeight = FontWeight.Bold,
        fontSize = size,
        lineHeight = 1.em,
        letterSpacing = (-0.03).em,
        color = Ink,
    )
}

@Composable
fun ThingTile(face: Face, album: Album, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Column(modifier.sinking(source).clickable(interactionSource = source, indication = null, onClick = onClick)) {
        Picture(
            face.text("photo").takeIf { it.isNotEmpty() }?.let { album.file(it) },
            face.text("name"),
            face.text("category"),
            44.dp,
            1.5f,
            Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)),
            360,
        )
        Text(face.text("name"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 1.25.em, color = Ink, modifier = Modifier.padding(top = 8.dp))
        Text(face.text("place"), color = Muted, fontSize = 13.sp)
    }
}
