package com.keygrid.ime.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.keygrid.ime.data.KeygridStore
import com.keygrid.ime.data.Snippet
import com.keygrid.ime.ui.Hairline
import com.keygrid.ime.ui.Kg
import com.keygrid.ime.ui.KgButton
import com.keygrid.ime.ui.KgField
import com.keygrid.ime.ui.SectionHeader

@Composable
fun SnippetsScreen(store: KeygridStore) {
    var snippets by remember { mutableStateOf(store.snippets) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Snippet?>(null) }

    fun commit(next: List<Snippet>) {
        snippets = next
        store.snippets = next
    }

    val target = editing
    if (target != null) {
        SnippetEditor(
            initial = target,
            onCancel = { editing = null },
            onDelete = {
                commit(snippets.filterNot { it.id == target.id })
                editing = null
            },
            onSave = { saved ->
                val exists = snippets.any { it.id == saved.id }
                commit(
                    if (exists) snippets.map { if (it.id == saved.id) saved else it }
                    else snippets + saved,
                )
                editing = null
            },
        )
        return
    }

    val filtered = snippets.filter {
        query.isBlank() ||
            it.title.contains(query, true) ||
            it.body.contains(query, true) ||
            it.category.contains(query, true)
    }

    Column(Modifier.fillMaxSize()) {
        SectionHeader("Snippet vault", "${snippets.size} saved")
        Box(Modifier.padding(16.dp)) {
            KgField(query, { query = it }, "Filter by title, body or category")
        }
        LazyColumn(Modifier.weight(1f)) {
            items(filtered) { snippet ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row {
                        Text(snippet.title, style = Kg.title, color = Kg.onSurface, modifier = Modifier.weight(1f))
                        Text(snippet.category.uppercase(), style = Kg.monoSmall, color = Kg.onSurfaceVariant)
                    }
                    Text(
                        snippet.body,
                        style = Kg.mono,
                        color = Kg.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    KgButton("Edit", Modifier.padding(top = 10.dp)) { editing = snippet }
                }
                Hairline()
            }
            item {
                Box(Modifier.padding(16.dp)) {
                    KgButton("New snippet", Modifier.fillMaxWidth(), filled = true) {
                        editing = Snippet(
                            id = "s" + System.currentTimeMillis(),
                            title = "",
                            body = "",
                            category = "general",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnippetEditor(
    initial: Snippet,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onSave: (Snippet) -> Unit,
) {
    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var body by remember(initial.id) { mutableStateOf(initial.body) }
    var category by remember(initial.id) { mutableStateOf(initial.category) }

    Column(Modifier.fillMaxSize()) {
        SectionHeader("Edit snippet", initial.id)
        Column(Modifier.padding(16.dp)) {
            KgField(title, { title = it }, "Title", mono = false)
            Box(Modifier.padding(top = 8.dp)) {
                KgField(body, { body = it }, "Command body", singleLine = false)
            }
            Box(Modifier.padding(top = 8.dp)) {
                KgField(category, { category = it }, "Category")
            }
            Text(
                "Committed verbatim at the cursor. No trailing newline is added, " +
                    "so the command is staged for review before you press ENTER.",
                style = Kg.bodySmall,
                color = Kg.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(
                Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KgButton("Cancel", Modifier.weight(1f), onClick = onCancel)
                KgButton(
                    "Save",
                    Modifier.weight(1f),
                    filled = true,
                    enabled = body.isNotBlank(),
                ) {
                    onSave(
                        initial.copy(
                            title = title.ifBlank { body.take(24) },
                            body = body,
                            category = category.ifBlank { "general" },
                        ),
                    )
                }
            }
            KgButton(
                "Delete",
                Modifier.padding(top = 8.dp).fillMaxWidth(),
                destructive = true,
                onClick = onDelete,
            )
        }
    }
}
