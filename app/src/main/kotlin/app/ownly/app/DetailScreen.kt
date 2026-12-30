package app.ownly.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.Amount
import app.ownly.domain.Donate
import app.ownly.domain.NoPrice
import app.ownly.domain.Sell
import app.ownly.domain.Trash
import app.ownly.domain.Verdict
import kotlinx.coroutines.delay

@Composable
fun DetailScreen(
    face: Face,
    chapters: List<Face>,
    album: Album,
    page: Int,
    onPhoto: (Int) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onLetGo: (Verdict) -> Unit,
    modifier: Modifier = Modifier,
) {
    var leaving by remember { mutableStateOf(false) }
    var settled by remember { mutableStateOf(false) }
    val pause = LocalViewConfiguration.current.doubleTapTimeoutMillis
    LaunchedEffect(Unit) {
        delay(pause)
        settled = true
    }
    val owned = face.text("status") == "owned"
    Column(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(300.dp)) {
            Gallery(face, album, page, onPhoto)
            IconButton(
                onClick = { if (settled) onBack() },
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White, contentColor = Ink),
                modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 16.dp, top = 8.dp).size(44.dp),
            ) { Icon(BackIcon, "Back", modifier = Modifier.size(20.dp)) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, top = 22.dp, end = 20.dp)) {
            Heading(face.text("name"), 30.sp)
            Text(
                listOf(face.text("category"), face.text("place")).filter { it.isNotEmpty() }.joinToString(" · "),
                fontSize = 15.sp,
                color = Muted,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
            )
            HorizontalDivider(color = Rule)
            Fact("Notes", face.text("notes").ifEmpty { "None" })
            Fact("Added", day(face.text("added")))
            Fact("Last reviewed", face.text("reviewed").let { if (it.isEmpty()) "Not yet" else "${day(it)} · ${if (owned) "kept" else face.text("status")}" })
            Fact("Status", face.text("status").replaceFirstChar { it.uppercase() })
            if (face.text("amount").isNotEmpty()) {
                Fact("Sold for", money(face.text("amount")))
            }
            Text(
                "History",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Muted,
                modifier = Modifier.padding(top = 18.dp, bottom = 10.dp),
            )
            Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                chapters.reversed().forEach { Chapter(it) }
            }
        }
        if (owned) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LineButton("Edit", Modifier.weight(1f).height(54.dp), onClick = onEdit)
                SolidButton("Let go", Modifier.weight(1f).height(54.dp), Accent) { leaving = true }
            }
        }
    }
    if (leaving) {
        LetGoDialog({ leaving = false }) { verdict -> leaving = false; onLetGo(verdict) }
    }
}

@Composable
private fun Gallery(face: Face, album: Album, start: Int, onPhoto: (Int) -> Unit) {
    val paths = face.text("photos").lines()
    val pager = rememberPagerState(start) { paths.size }
    Box(Modifier.fillMaxSize()) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            Picture(
                paths[page].takeIf { it.isNotEmpty() }?.let { album.file(it) },
                face.text("name"),
                face.text("category"),
                120.dp,
                1f,
                Modifier.fillMaxSize().clickable(paths[page].isNotEmpty(), "Open photo") { onPhoto(page) },
            )
        }
        if (paths.size > 1) {
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .background(Color.White, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                paths.indices.forEach { page ->
                    Box(Modifier.size(7.dp).background(if (page == pager.currentPage) Ink else Line, CircleShape))
                }
            }
        }
    }
}

@Composable
fun LetGoDialog(onDismiss: () -> Unit, onChoose: (Verdict) -> Unit) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Let it go") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onChoose(Donate()) }, modifier = Modifier.fillMaxWidth()) { Text("Donate", color = Ink) }
                OutlinedButton(onClick = { onChoose(Trash()) }, modifier = Modifier.fillMaxWidth()) { Text("Trash", color = Accent) }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { text -> amount = text.filter { it.isDigit() } },
                    label = { Text("Sold for, UZS (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { onChoose(Sell(amount.toLongOrNull()?.let { Amount(it) } ?: NoPrice())) },
                    colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Sell") }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } },
    )
}

@Composable
fun Fact(label: String, value: String) {
    Column {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(label, fontSize = 15.sp, color = Muted)
            Text(value, fontSize = 15.sp, color = Ink, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
        }
        HorizontalDivider(color = Rule)
    }
}

@Composable
private fun Chapter(face: Face) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(Ink, CircleShape))
        Text(chapter(face), fontSize = 14.sp, color = Ink, modifier = Modifier.weight(1f))
        Text(brief(listOf("reviewed", "added", "edited").map { face.text(it) }.first { it.isNotEmpty() }), fontSize = 14.sp, color = Muted)
    }
}
