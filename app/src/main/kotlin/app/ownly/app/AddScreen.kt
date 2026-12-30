package app.ownly.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.Category
import app.ownly.domain.Label
import app.ownly.domain.NoPhoto
import app.ownly.domain.Nowhere
import app.ownly.domain.Photos
import app.ownly.domain.Place
import app.ownly.domain.Spot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddScreen(
    title: String,
    start: Face,
    album: Album,
    names: List<String>,
    again: Boolean,
    places: List<String>,
    today: Int,
    onSave: (Label, Spot) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf(start.text("name")) }
    var category by rememberSaveable { mutableStateOf(start.text("category").ifEmpty { names.first() }) }
    var place by rememberSaveable { mutableStateOf(start.text("place")) }
    var notes by rememberSaveable { mutableStateOf(start.text("notes")) }
    var photos by rememberSaveable { mutableStateOf(start.text("photos").lines().filter { it.isNotEmpty() }) }
    var drafts by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var fresh by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var apart by rememberSaveable { mutableStateOf(false) }
    var warning by rememberSaveable { mutableStateOf("") }
    val waiting = fresh
    val busy = waiting.isNotEmpty()
    LaunchedEffect(waiting) {
        if (waiting.isNotEmpty()) {
            val fitting = if (apart) waiting else waiting.take(Reel(photos).room())
            val kept = withContext(Dispatchers.IO) { fitting.mapNotNull { runCatching { album.keep(Uri.parse(it)) }.getOrNull() } }
            warning = Shortfall(fitting.size - kept.size, waiting.size - fitting.size).text()
            photos = Reel(photos).with(if (apart) kept.take(1) else kept).paths()
            drafts = drafts + if (apart) kept.drop(1) else emptyList()
            apart = false
            fresh = emptyList()
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        if (taken) fresh = listOf(album.shot().toString())
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { fresh = listOf(it.toString()) }
    }
    val several = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        fresh = uris.map { it.toString() }
    }
    val many = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(50)) { uris ->
        apart = uris.isNotEmpty()
        fresh = uris.map { it.toString() }
    }
    fun choose() {
        val room = Reel(photos).room()
        if (room > 1) {
            several.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly, room))
        } else {
            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
    val changed = listOf("name" to name, "category" to category, "place" to place, "notes" to notes, "photos" to photos.joinToString("\n"))
        .any { (key, text) -> start.text(key) != text }
    fun save() = onSave(
        Label(name, Category(category), notes, if (photos.isEmpty()) NoPhoto() else Photos(photos)),
        if (place.isBlank()) Nowhere() else Place(place),
    )
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp).height(44.dp)) {
            TextButton(onClick = onClose, contentPadding = PaddingValues(0.dp), modifier = Modifier.align(Alignment.CenterStart)) {
                Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Normal, color = Muted)
            }
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Ink, modifier = Modifier.align(Alignment.Center))
            Text(
                listOf(if (again && today > 0) "$today today" else "", if (drafts.isNotEmpty()) "${drafts.size} waiting" else "")
                    .filter { it.isNotEmpty() }
                    .joinToString(" · "),
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (photos.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PhotoBox(busy, Modifier.fillMaxWidth(), onShoot = { camera.launch(album.shot()) }, onChoose = { choose() })
                    if (again) {
                        Chip("Add many items", false) {
                            if (!busy) many.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    }
                }
            } else {
                PhotoRow(
                    photos,
                    album,
                    busy,
                    onLead = { photos = Reel(photos).led(it).paths() },
                    onRemove = { photos = Reel(photos).without(it).paths() },
                    onShoot = { camera.launch(album.shot()) },
                    onChoose = { choose() },
                )
            }
            if (warning.isNotEmpty()) {
                Text(warning, color = Accent, fontSize = 13.sp)
            }
            Field("Name", name, "What is it?", strong = true) { name = it }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Category", color = Muted, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (names + listOf(category).filter { it !in names }).forEach { option -> Chip(option, category == option) { category = option } }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Field("Place", place, "Where is it kept?") { place = it }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(places.take(6)) { option -> Hint(option, place.trim() == option) { place = option } }
                }
            }
            Field("Notes", notes, "Size, color, anything else", tall = true) { notes = it }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LineButton("Save", Modifier.weight(1f).height(54.dp), enabled = name.isNotBlank() && !busy) {
                if (again || changed) save()
                onClose()
            }
            if (again) {
                SolidButton("Save and add next", Modifier.weight(1f).height(54.dp), enabled = name.isNotBlank() && !busy) {
                    save()
                    name = ""
                    notes = ""
                    warning = ""
                    photos = drafts.take(1)
                    drafts = drafts.drop(1)
                }
            }
        }
    }
}

@Composable
private fun PhotoBox(busy: Boolean, modifier: Modifier = Modifier, more: Boolean = false, onShoot: () -> Unit, onChoose: () -> Unit) {
    Column(
        modifier
            .height(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF7F7F4))
            .drawBehind {
                drawRoundRect(
                    Color(0xFFCFCFC9),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
                )
            }
            .clickable(enabled = !busy, onClick = onShoot),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(CameraIcon, null, tint = Soft, modifier = Modifier.size(34.dp))
        Text(
            if (busy) "Saving photo…" else "Take photo",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Soft,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            if (more) "or gallery" else "or choose from gallery · optional",
            fontSize = 13.sp,
            color = Muted,
            modifier = Modifier.clickable(enabled = !busy, onClick = onChoose).padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun PhotoRow(
    photos: List<String>,
    album: Album,
    busy: Boolean,
    onLead: (String) -> Unit,
    onRemove: (String) -> Unit,
    onShoot: () -> Unit,
    onChoose: () -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(photos, key = { it }) { path ->
            Box(
                Modifier
                    .animateItem()
                    .size(160.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(enabled = path != photos.first(), onClickLabel = "Make main photo") { onLead(path) },
            ) {
                Picture(album.file(path), "Photo", "", 44.dp, 1.5f, Modifier.fillMaxSize(), 480)
                IconButton(
                    onClick = { onRemove(path) },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White, contentColor = Ink),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp),
                ) { Icon(CloseIcon, "Remove photo", modifier = Modifier.size(14.dp)) }
                if (path == photos.first() && photos.size > 1) {
                    Text(
                        "Main",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .background(Color.White, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
        if (Reel(photos).room() > 0) {
            item(key = "more") { PhotoBox(busy, Modifier.animateItem().width(160.dp), true, onShoot, onChoose) }
        }
    }
}
