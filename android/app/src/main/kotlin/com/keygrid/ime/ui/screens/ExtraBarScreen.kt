package com.keygrid.ime.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.keygrid.ime.data.KeygridStore
import com.keygrid.ime.ime.Catalog
import com.keygrid.ime.ui.Hairline
import com.keygrid.ime.ui.Kg
import com.keygrid.ime.ui.KgButton
import com.keygrid.ime.ui.KgField
import com.keygrid.ime.ui.SectionHeader

private fun List<String>.swapped(a: Int, b: Int): List<String> {
    if (a !in indices || b !in indices) return this
    val next = toMutableList()
    val tmp = next[a]
    next[a] = next[b]
    next[b] = tmp
    return next
}

/** Decode the escapes a user can type into a custom sequence. */
fun decodeEscapes(input: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < input.length) {
        val c = input[i]
        if (c == '\\' && i + 1 < input.length) {
            when (val next = input[i + 1]) {
                'e' -> { out.append('\u001B'); i += 2 }
                't' -> { out.append('\t'); i += 2 }
                'n' -> { out.append('\n'); i += 2 }
                'r' -> { out.append('\r'); i += 2 }
                '\\' -> { out.append('\\'); i += 2 }
                'x' -> {
                    val hex = input.substring(i + 2, minOf(i + 4, input.length))
                    val code = hex.toIntOrNull(16)
                    if (code != null) {
                        out.append(code.toChar()); i += 2 + hex.length
                    } else {
                        out.append(next); i += 2
                    }
                }
                else -> { out.append(next); i += 2 }
            }
        } else {
            out.append(c)
            i++
        }
    }
    return out.toString()
}

@Composable
fun ExtraBarScreen(store: KeygridStore) {
    var slots by remember { mutableStateOf(store.extraBar) }
    var picking by remember { mutableStateOf(false) }

    fun commit(next: List<String>) {
        slots = next
        store.extraBar = next
    }

    if (picking) {
        CatalogPicker(
            onPick = { id ->
                commit(slots + id)
                picking = false
            },
            onCancel = { picking = false },
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
        SectionHeader("Extra bar slots", "${slots.size} slots")
        LazyColumn(Modifier.weight(1f)) {
            items(slots.size) { index ->
                SlotRow(
                    index = index,
                    id = slots[index],
                    isFirst = index == 0,
                    isLast = index == slots.lastIndex,
                    onUp = { commit(slots.swapped(index, index - 1)) },
                    onDown = { commit(slots.swapped(index, index + 1)) },
                    onRemove = { commit(slots.filterIndexed { i, _ -> i != index }) },
                )
            }
            item {
                Row(
                    Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KgButton("Add slot", Modifier.weight(1f), filled = true) { picking = true }
                    KgButton("Reset", Modifier.weight(1f)) {
                        store.resetExtraBar()
                        slots = store.extraBar
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotRow(
    index: Int,
    id: String,
    isFirst: Boolean,
    isLast: Boolean,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onRemove: () -> Unit,
) {
    val key = Catalog.key(id)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "%02d".format(index + 1),
            style = Kg.monoSmall,
            color = Kg.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )
        Box(
            Modifier
                .size(width = 54.dp, height = 40.dp)
                .background(Kg.surfaceHigh)
                .border(1.dp, Kg.outlineVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(key?.label ?: "?", style = Kg.mono, color = Kg.onSurface, maxLines = 1)
        }
        Text(
            if (key == null) "Unknown binding" else Catalog.label(id),
            style = Kg.body,
            color = if (key == null) Kg.error else Kg.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            maxLines = 1,
        )
        IconBox("▲", enabled = !isFirst, onClick = onUp)
        IconBox("▼", enabled = !isLast, onClick = onDown)
        IconBox("×", destructive = true, onClick = onRemove)
    }
    Hairline()
}

@Composable
private fun IconBox(
    glyph: String,
    enabled: Boolean = true,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(32.dp)
            .border(1.dp, Kg.outlineVariant)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            glyph,
            style = Kg.monoSmall,
            color = when {
                !enabled -> Kg.outlineVariant
                destructive -> Kg.error
                else -> Kg.onSurface
            },
        )
    }
}

@Composable
private fun CatalogPicker(onPick: (String) -> Unit, onCancel: () -> Unit) {
    var label by remember { mutableStateOf("") }
    var sequence by remember { mutableStateOf("") }
    val grouped = Catalog.entries.groupBy { it.group }

    Column(Modifier.fillMaxSize()) {
        SectionHeader("Assign slot", "tap to add")
        LazyColumn(Modifier.weight(1f)) {
            item {
                Column(Modifier.padding(16.dp)) {
                    Text("Custom sequence", style = Kg.title, color = Kg.onSurface)
                    Text(
                        "Escapes: \\e ESC, \\t TAB, \\n newline, \\xNN hex byte.",
                        style = Kg.bodySmall,
                        color = Kg.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
                    )
                    KgField(label, { label = it }, "Cap legend, e.g. ^B%")
                    Box(Modifier.padding(top = 8.dp)) {
                        KgField(sequence, { sequence = it }, "Sequence, e.g. \\x02%")
                    }
                    KgButton(
                        "Add custom slot",
                        Modifier.padding(top = 8.dp).fillMaxWidth(),
                        enabled = label.isNotBlank() && sequence.isNotEmpty(),
                    ) {
                        onPick(Catalog.customId(label.trim(), decodeEscapes(sequence)))
                    }
                }
                Hairline()
            }
            grouped.forEach { (group, entries) ->
                item { SectionHeader(group) }
                items(entries) { entry ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(entry.id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(width = 54.dp, height = 36.dp)
                                .background(Kg.surfaceHigh)
                                .border(1.dp, Kg.outlineVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(entry.key.label, style = Kg.mono, color = Kg.onSurface, maxLines = 1)
                        }
                        Text(
                            entry.label,
                            style = Kg.body,
                            color = Kg.onSurface,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                    Hairline()
                }
            }
        }
        Hairline()
        KgButton("Cancel", Modifier.fillMaxWidth().padding(16.dp), onClick = onCancel)
    }
}
