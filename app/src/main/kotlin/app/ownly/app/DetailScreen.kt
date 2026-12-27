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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.Amount
import app.ownly.domain.Donate
import app.ownly.domain.NoPrice
import app.ownly.domain.Sell
import app.ownly.domain.Trash
import app.ownly.domain.Verdict
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DetailScreen(
    face: Face,
    album: Album,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onLetGo: (Verdict) -> Unit,
    modifier: Modifier = Modifier,
) {
    var leaving by remember { mutableStateOf(false) }
    val owned = face.text("status") == "owned"
    Column(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(300.dp)) {
            Picture(
                face.text("photo").takeIf { it.isNotEmpty() }?.let { album.file(it) },
                face.text("name"),
                96.sp,
                Modifier.fillMaxSize(),
            )
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Text("Back", color = Ink)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text(face.text("name"), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(
                listOf(face.text("category"), face.text("place")).filter { it.isNotEmpty() }.joinToString(" · "),
                color = Muted,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            Fact("Notes", face.text("notes").ifEmpty { "None" })
            Fact("Added", day(face.text("added")))
            Fact("Last reviewed", face.text("reviewed").let { if (it.isEmpty()) "Not yet" else day(it) })
            Fact("Status", face.text("status").replaceFirstChar { it.uppercase() })
            if (face.text("amount").isNotEmpty()) {
                Fact("Sold for", "${face.text("amount")} UZS")
            }
        }
        if (owned) {
            Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(54.dp)) {
                    Text("Edit", color = Ink, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { leaving = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(54.dp),
                ) { Text("Let go", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
    if (leaving) {
        LetGoDialog({ leaving = false }) { verdict -> leaving = false; onLetGo(verdict) }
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
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Muted)
            Text(value, color = Ink)
        }
        HorizontalDivider(color = Line)
    }
}

fun day(millis: String): String = millis.toLongOrNull()?.let {
    DateTimeFormatter.ofPattern("d MMM yyyy").format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()))
} ?: ""
