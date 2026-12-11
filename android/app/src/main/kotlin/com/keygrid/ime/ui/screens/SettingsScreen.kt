package com.keygrid.ime.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.keygrid.ime.data.KeygridStore
import com.keygrid.ime.ui.Kg
import com.keygrid.ime.ui.KgButton
import com.keygrid.ime.ui.KgRow
import com.keygrid.ime.ui.KgStepper
import com.keygrid.ime.ui.KgToggle
import com.keygrid.ime.ui.SectionHeader

@Composable
fun SettingsScreen(store: KeygridStore) {
    var keyHeight by remember { mutableStateOf(store.keyHeightDp) }
    var longPress by remember { mutableStateOf(store.longPressMs) }
    var haptics by remember { mutableStateOf(store.haptics) }
    var extraBar by remember { mutableStateOf(store.showExtraBar) }
    var ctrlMode by remember { mutableStateOf(store.ctrlAsControlChar) }
    var altMode by remember { mutableStateOf(store.altAsEscPrefix) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        SectionHeader("Grid")
        KgRow(
            title = "Row height",
            subtitle = "$keyHeight dp per row",
            trailing = {
                KgStepper(
                    value = "$keyHeight",
                    onMinus = {
                        keyHeight = (keyHeight - 2).coerceAtLeast(36)
                        store.keyHeightDp = keyHeight
                    },
                    onPlus = {
                        keyHeight = (keyHeight + 2).coerceAtMost(80)
                        store.keyHeightDp = keyHeight
                    },
                )
            },
        )
        KgRow(
            title = "Extra bar",
            subtitle = "Scrolling terminal key strip above the grid",
            trailing = {
                KgToggle(extraBar) {
                    extraBar = it
                    store.showExtraBar = it
                }
            },
        )
        KgRow(
            title = "Long press delay",
            subtitle = "$longPress ms before the corner legend fires",
            trailing = {
                KgStepper(
                    value = "$longPress",
                    onMinus = {
                        longPress = (longPress - 20).coerceAtLeast(150)
                        store.longPressMs = longPress
                    },
                    onPlus = {
                        longPress = (longPress + 20).coerceAtMost(800)
                        store.longPressMs = longPress
                    },
                )
            },
        )
        KgRow(
            title = "Haptics",
            subtitle = "Key tap vibration",
            trailing = {
                KgToggle(haptics) {
                    haptics = it
                    store.haptics = it
                }
            },
        )

        SectionHeader("Modifier behaviour")
        KgRow(
            title = "Ctrl commits control characters",
            subtitle = if (ctrlMode) "Ctrl+C → 0x03 (terminal)" else "Ctrl+C → key event with META_CTRL_ON",
            trailing = {
                KgToggle(ctrlMode) {
                    ctrlMode = it
                    store.ctrlAsControlChar = it
                }
            },
        )
        KgRow(
            title = "Alt prefixes ESC",
            subtitle = if (altMode) "Alt+b → ESC b (Meta)" else "Alt+b → key event with META_ALT_ON",
            trailing = {
                KgToggle(altMode) {
                    altMode = it
                    store.altAsEscPrefix = it
                }
            },
        )

        SectionHeader("Modifier states")
        Column(Modifier.padding(16.dp)) {
            Text(
                "Tap a modifier once for one-shot (hairline outline), twice to lock " +
                    "(inverted cap), three times to clear. One-shot modifiers clear " +
                    "after the next key.",
                style = Kg.body,
                color = Kg.onSurfaceVariant,
            )
        }

        SectionHeader("Reset")
        Box(Modifier.padding(16.dp)) {
            KgButton("Restore default extra bar", Modifier.fillMaxWidth(), destructive = true) {
                store.resetExtraBar()
            }
        }
    }
}
