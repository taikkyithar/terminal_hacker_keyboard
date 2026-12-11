package com.keygrid.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Kg.outlineVariant),
    )
}

@Composable
fun SectionHeader(label: String, trailing: String? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Kg.surfaceLow)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label.uppercase(), style = Kg.monoSmall, color = Kg.onSurfaceVariant)
        if (trailing != null) {
            Text(trailing.uppercase(), style = Kg.monoSmall, color = Kg.onSurfaceVariant)
        }
    }
    Hairline()
}

@Composable
fun KgButton(
    label: String,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val fg = when {
        !enabled -> Kg.onSurfaceVariant
        destructive -> Kg.error
        filled -> Kg.inverseOnSurface
        else -> Kg.onSurface
    }
    val bg = if (filled && enabled) Kg.inverseSurface else Kg.background
    Box(
        modifier
            .background(bg)
            .border(1.dp, if (enabled) Kg.outlineVariant else Kg.surfaceHigh)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label.uppercase(), style = Kg.monoSmall, color = fg)
    }
}

@Composable
fun KgRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = Kg.body, color = Kg.onSurface)
            if (subtitle != null) {
                Text(subtitle, style = Kg.mono, color = Kg.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            Box(Modifier.padding(start = 12.dp)) { trailing() }
        }
    }
    Hairline()
}

@Composable
fun KgToggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        Modifier
            .background(if (checked) Kg.inverseSurface else Kg.background)
            .border(1.dp, Kg.outlineVariant)
            .clickable { onChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            if (checked) "ON" else "OFF",
            style = Kg.monoSmall,
            color = if (checked) Kg.inverseOnSurface else Kg.onSurfaceVariant,
        )
    }
}

@Composable
fun KgStepper(value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepBox("−", onMinus)
        Box(
            Modifier.size(width = 56.dp, height = 36.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(value, style = Kg.mono, color = Kg.onSurface)
        }
        StepBox("+", onPlus)
    }
}

@Composable
private fun StepBox(glyph: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .border(1.dp, Kg.outlineVariant)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, style = Kg.mono, color = Kg.onSurface)
    }
}

@Composable
fun KgField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    mono: Boolean = true,
    singleLine: Boolean = true,
) {
    val style: TextStyle = (if (mono) Kg.mono else Kg.body).copy(color = Kg.onSurface)
    Box(
        modifier
            .fillMaxWidth()
            .background(Kg.surfaceLow)
            .border(1.dp, Kg.outlineVariant)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        if (value.isEmpty()) {
            Text(placeholder, style = style.copy(color = Kg.onSurfaceVariant))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = style,
            singleLine = singleLine,
            cursorBrush = SolidColor(Kg.onSurface),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
