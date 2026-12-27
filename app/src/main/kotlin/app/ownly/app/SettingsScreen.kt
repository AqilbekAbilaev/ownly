package app.ownly.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ownly.domain.Catalog

@Composable
fun SettingsScreen(
    catalog: Catalog,
    onAdd: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onRemove: (String) -> Unit,
    extra: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    var fresh by remember { mutableStateOf("") }
    var renaming by remember { mutableStateOf("") }
    var removing by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        extra()
        Text("Categories", color = Muted, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 20.dp, bottom = 4.dp))
        catalog.names().forEach { name ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(name, color = Ink, modifier = Modifier.weight(1f))
                if (name != "Other") {
                    TextButton(onClick = { renaming = name }) { Text("Rename", color = Ink) }
                    TextButton(onClick = { removing = name }) { Text("Remove", color = Accent) }
                }
            }
            HorizontalDivider(color = Line)
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = fresh,
                onValueChange = { fresh = it },
                label = { Text("New category") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { onAdd(fresh); fresh = "" },
                enabled = fresh.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
            ) { Text("Add") }
        }
    }
    if (renaming.isNotEmpty()) {
        var name by remember(renaming) { mutableStateOf(renaming) }
        AlertDialog(
            onDismissRequest = { renaming = "" },
            title = { Text("Rename $renaming") },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { onRename(renaming, name); renaming = "" }, enabled = name.isNotBlank()) { Text("Rename", color = Ink) }
            },
            dismissButton = { TextButton(onClick = { renaming = "" }) { Text("Cancel", color = Muted) } },
        )
    }
    if (removing.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { removing = "" },
            title = { Text("Remove $removing?") },
            text = { Text("Things in $removing move to Other.") },
            confirmButton = { TextButton(onClick = { onRemove(removing); removing = "" }) { Text("Remove", color = Accent) } },
            dismissButton = { TextButton(onClick = { removing = "" }) { Text("Cancel", color = Muted) } },
        )
    }
}
