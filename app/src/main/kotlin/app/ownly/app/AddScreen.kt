package app.ownly.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
import app.ownly.domain.Photo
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
    onSave: (Label, Spot) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf(start.text("name")) }
    var category by remember { mutableStateOf(start.text("category").ifEmpty { names.first() }) }
    var place by remember { mutableStateOf(start.text("place")) }
    var notes by remember { mutableStateOf(start.text("notes")) }
    var photo by remember { mutableStateOf(start.text("photo")) }
    var drafts by remember { mutableStateOf(emptyList<String>()) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun keep(uris: List<Uri>, then: (List<String>) -> Unit) {
        busy = true
        scope.launch {
            then(withContext(Dispatchers.IO) { uris.map { album.keep(it) } })
            busy = false
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        if (taken) keep(listOf(album.shot())) { photo = it.first() }
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { keep(listOf(it)) { kept -> photo = kept.first() } }
    }
    val many = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(50)) { uris ->
        if (uris.isNotEmpty()) keep(uris) { kept -> photo = kept.first(); drafts = kept.drop(1) }
    }
    var today by remember { mutableIntStateOf(0) }
    fun save() = onSave(
        Label(name, Category(category), notes, if (photo.isEmpty()) NoPhoto() else Photo(photo)),
        if (place.isBlank()) Nowhere() else Place(place),
    )
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("Cancel", color = Muted) }
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, modifier = Modifier.weight(1f).padding(start = 40.dp))
            Text(
                listOf(if (today > 0) "$today added" else "", if (drafts.isNotEmpty()) "${drafts.size} photos waiting" else "")
                    .filter { it.isNotEmpty() }
                    .joinToString(" · "),
                color = Muted,
                fontSize = 13.sp,
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Picture(
                photo.takeIf { it.isNotEmpty() }?.let { album.file(it) },
                if (busy) "…" else "+",
                40.sp,
                Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(20.dp)),
                720,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { camera.launch(album.shot()) }, enabled = !busy) { Text("Take photo", color = Ink) }
                OutlinedButton(
                    onClick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !busy,
                ) { Text("Choose", color = Ink) }
                if (again) {
                    OutlinedButton(
                        onClick = { many.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        enabled = !busy,
                    ) { Text("Pick many", color = Ink) }
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Category", color = Muted, fontSize = 13.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (names + listOf(category).filter { it !in names }).forEach { option -> Chip(option, category == option) { category = option } }
            }
            OutlinedTextField(
                value = place,
                onValueChange = { place = it },
                label = { Text("Where it's kept") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                places.take(6).forEach { option -> Chip(option, place.trim() == option) { place = option } }
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Size, color, anything else") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { save(); onClose() },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(54.dp),
            ) { Text("Save", color = Ink, fontWeight = FontWeight.SemiBold) }
            if (again) {
                Button(
                    onClick = {
                        save()
                        name = ""
                        notes = ""
                        today += 1
                        photo = drafts.firstOrNull().orEmpty()
                        drafts = drafts.drop(1)
                    },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(54.dp),
                ) { Text("Save and add next", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}
