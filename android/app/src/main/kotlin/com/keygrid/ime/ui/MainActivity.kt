package com.keygrid.ime.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import com.keygrid.ime.ui.screens.ExtraBarScreen
import com.keygrid.ime.ui.screens.SettingsScreen
import com.keygrid.ime.ui.screens.SetupScreen
import com.keygrid.ime.ui.screens.SnippetsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val store = KeygridStore(this)
        setContent {
            KeygridTheme {
                KeygridApp(store)
            }
        }
    }
}

private enum class Tab(val label: String) {
    SETUP("Setup"),
    BAR("Extra bar"),
    SNIPPETS("Snippets"),
    SETTINGS("Config"),
}

@Composable
private fun KeygridApp(store: KeygridStore) {
    var tab by remember { mutableStateOf(Tab.SETUP) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Kg.background)
            .safeDrawingPadding()
            .imePadding(),
    ) {
        AppHeader(tab.label)
        Box(Modifier.weight(1f)) {
            when (tab) {
                Tab.SETUP -> SetupScreen()
                Tab.BAR -> ExtraBarScreen(store)
                Tab.SNIPPETS -> SnippetsScreen(store)
                Tab.SETTINGS -> SettingsScreen(store)
            }
        }
        Hairline()
        TabBar(tab) { tab = it }
    }
}

@Composable
private fun AppHeader(subtitle: String) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("KEYGRID", style = Kg.headline, color = Kg.onSurface)
            Box(Modifier.weight(1f))
            Text(subtitle.uppercase(), style = Kg.monoSmall, color = Kg.onSurfaceVariant)
        }
        Hairline()
    }
}

@Composable
private fun TabBar(current: Tab, onSelect: (Tab) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Kg.background)) {
        Tab.entries.forEach { tab ->
            val selected = tab == current
            Box(
                Modifier
                    .weight(1f)
                    .background(if (selected) Kg.inverseSurface else Kg.background)
                    .border(1.dp, Kg.outlineVariant)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    tab.label.uppercase(),
                    style = Kg.monoSmall,
                    color = if (selected) Kg.inverseOnSurface else Kg.onSurfaceVariant,
                )
            }
        }
    }
}
