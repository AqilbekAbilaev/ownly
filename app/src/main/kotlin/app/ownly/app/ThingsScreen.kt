package app.ownly.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.AtPlace
import app.ownly.domain.Both
import app.ownly.domain.Category
import app.ownly.domain.Everything
import app.ownly.domain.InCategory
import app.ownly.domain.Inventory
import app.ownly.domain.Mentioning
import app.ownly.domain.Place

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
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("You own", color = Muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = onSettings) { Icon(SlidersIcon, "Settings", tint = Ink) }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${inventory.count()}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(" things", fontSize = 22.sp, color = Muted, modifier = Modifier.padding(bottom = 6.dp))
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search things") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
                item {
                    Chip("All ${inventory.count()}", chosen.isEmpty()) { chosen = "" }
                }
                items(names.filter { inventory.count(Category(it)) > 0 }) { name ->
                    Chip("$name ${inventory.count(Category(name))}", chosen == name) { chosen = if (chosen == name) "" else name }
                }
            }
            if (inventory.places().isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                    items(inventory.places()) { name ->
                        Chip("At $name", spot == name) { spot = if (spot == name) "" else name }
                    }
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
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                items(things.map { it.print(Face()) }, key = { it.text("tag") }) { face ->
                    ThingTile(face, album) { onOpen(face.text("tag")) }
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            shape = CircleShape,
            containerColor = Ink,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp).size(60.dp),
        ) {
            Icon(PlusIcon, "Add item", modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink, selectedLabelColor = Color.White),
    )
}

@Composable
fun ThingTile(face: Face, album: Album, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)) {
        Picture(
            face.text("photo").takeIf { it.isNotEmpty() }?.let { album.file(it) },
            face.text("name"),
            40.sp,
            Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)),
            360,
        )
        Text(face.text("name"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))
        Text(face.text("place"), color = Muted, fontSize = 13.sp)
    }
}
