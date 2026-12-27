package app.ownly.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SolidButton(label: String, modifier: Modifier = Modifier, color: Color = Ink, enabled: Boolean = true, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        interactionSource = source,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = modifier.sinking(source),
    ) { Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
}

@Composable
fun LineButton(label: String, modifier: Modifier = Modifier, color: Color = Ink, enabled: Boolean = true, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        interactionSource = source,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (enabled) color else Line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = modifier.sinking(source),
    ) { Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val fill by animateColorAsState(if (selected) Ink else Color.White, brisk(), label = "fill")
    val edge by animateColorAsState(if (selected) Ink else Line, brisk(), label = "edge")
    val text by animateColorAsState(if (selected) Color.White else Ink, brisk(), label = "text")
    Box(
        Modifier
            .height(36.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, edge, shape)
            .selectable(selected, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = text, maxLines = 1) }
}

@Composable
fun Hint(label: String, selected: Boolean, onClick: () -> Unit) {
    val fill by animateColorAsState(if (selected) Ink else Tile, brisk(), label = "fill")
    val text by animateColorAsState(if (selected) Color.White else Soft, brisk(), label = "text")
    Box(
        Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(fill)
            .selectable(selected, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, fontSize = 13.sp, color = text, maxLines = 1) }
}

@Composable
fun Field(
    label: String,
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    tall: Boolean = false,
    onChange: (String) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 13.sp, color = Muted)
        Entry(
            value,
            hint,
            label,
            source,
            TextStyle(
                fontFamily = Inter,
                fontSize = if (strong) 17.sp else 16.sp,
                fontWeight = if (strong) FontWeight.Medium else FontWeight.Normal,
                color = Ink,
            ),
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(if (strong || focused) 1.5.dp else 1.dp, if (strong || focused) Ink else Line, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            tall,
            onChange,
        )
    }
}

@Composable
fun SearchField(value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    Row(
        modifier.fillMaxWidth().height(44.dp).background(Tile, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(SearchIcon, null, tint = Muted, modifier = Modifier.size(18.dp))
        Entry(
            value,
            "Search things",
            "Search",
            remember { MutableInteractionSource() },
            TextStyle(fontFamily = Inter, fontSize = 15.sp, color = Ink),
            Modifier.weight(1f).height(44.dp),
            false,
            onChange,
        )
    }
}

@Composable
private fun Entry(
    value: String,
    hint: String,
    label: String,
    source: MutableInteractionSource,
    style: TextStyle,
    modifier: Modifier,
    tall: Boolean,
    onChange: (String) -> Unit,
) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = !tall,
        textStyle = style,
        cursorBrush = SolidColor(Ink),
        interactionSource = source,
        modifier = modifier.semantics { contentDescription = label },
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(hint, style = style, color = Muted, maxLines = 1)
                inner()
            }
        },
    )
}

@Composable
fun Emblem(category: String, size: Dp, stroke: Float, modifier: Modifier = Modifier) {
    Icon(remember(category, stroke) { line(sketch(category), stroke) }, null, tint = Soft, modifier = modifier.size(size))
}

private fun sketch(category: String): String = when (category) {
    "Clothes" -> "M8 4l-5 3 2 4 3-1v11h8V10l3 1 2-4-5-3a4 4 0 0 1-8 0z"
    "Shoes and bags" -> "M3 17v-6l5 1 3-3 4 5 5 1a1 1 0 0 1 1 1v1z M3 20h18"
    "Electronics" -> "M5 5h14v10H5z M2 19h20"
    "Books" -> "M5 3h11a2 2 0 0 1 2 2v16H7a2 2 0 0 1-2-2z M5 19a2 2 0 0 1 2-2h11"
    "Documents" -> "M6 2h9l4 4v16H6z M14 2v5h5 M9 13h7 M9 17h5"
    "Kitchen" -> "M5 10h14v8a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2z M2 10h20 M9 6h6"
    "Furniture" -> "M7 3v18 M7 13h10v8 M7 5h2v8"
    "Sports and outdoor" -> "M3 10v4 M6 7v10 M18 7v10 M21 10v4 M6 12h12"
    "Personal care" -> "M8 10h8v11H8z M10 10V6h4v4 M12 6V3h4"
    "Tools" -> "M4 4h11l5 4H4z M9 8v13h4V8"
    else -> "M4 8l8-4 8 4v9l-8 4-8-4z M4 8l8 4 8-4 M12 12v9"
}
