package com.keygrid.ime.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.keygrid.ime.ui.Hairline
import com.keygrid.ime.ui.Kg
import com.keygrid.ime.ui.KgButton
import com.keygrid.ime.ui.KgField
import com.keygrid.ime.ui.SectionHeader
import kotlinx.coroutines.delay

private fun isEnabled(context: Context): Boolean {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    return imm.enabledInputMethodList.any { it.packageName == context.packageName }
}

private fun isSelected(context: Context): Boolean {
    val current = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.DEFAULT_INPUT_METHOD,
    )
    return current?.startsWith(context.packageName) == true
}

@Composable
fun SetupScreen() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(false) }
    var probe by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            enabled = isEnabled(context)
            selected = isSelected(context)
            delay(1000)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        SectionHeader("Enablement", if (selected) "active" else if (enabled) "enabled" else "off")

        Step(
            index = "01",
            title = "Enable Keygrid in system settings",
            body = "Android requires every keyboard to be switched on manually. " +
                "Find Keygrid in the on-screen keyboard list and turn it on.",
            done = enabled,
            action = "Open keyboard settings",
        ) {
            context.startActivity(
                Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }

        Step(
            index = "02",
            title = "Select Keygrid as the active keyboard",
            body = "Pick Keygrid in the input method picker. You can switch back " +
                "at any time with a long press on the space bar.",
            done = selected,
            action = "Open input picker",
            enabled = enabled,
        ) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        SectionHeader("03 — Test pad")
        Column(Modifier.padding(16.dp)) {
            Text(
                "Tap the field and try the extra bar: ESC, TAB, CTRL and the arrow " +
                    "cluster. CTRL+C commits 0x03, the interrupt character a terminal expects.",
                style = Kg.body,
                color = Kg.onSurfaceVariant,
            )
            Column(Modifier.padding(top = 12.dp)) {
                KgField(
                    value = probe,
                    onValueChange = { probe = it },
                    placeholder = "$ _",
                    singleLine = false,
                    modifier = Modifier.height(120.dp),
                )
            }
            Row(
                Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KgButton("Clear", Modifier.weight(1f)) { probe = "" }
                KgButton("Show bytes", Modifier.weight(1f)) {
                    probe = probe.map { c ->
                        if (c.code < 32) "<0x%02X>".format(c.code) else c.toString()
                    }.joinToString("")
                }
            }
        }
    }
}

@Composable
private fun Step(
    index: String,
    title: String,
    body: String,
    done: Boolean,
    action: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(index, style = Kg.monoSmall, color = Kg.onSurfaceVariant)
            Text(
                title,
                style = Kg.title,
                color = Kg.onSurface,
                modifier = Modifier.padding(start = 12.dp).weight(1f),
            )
            StatusTag(done)
        }
        Text(
            body,
            style = Kg.body,
            color = Kg.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        KgButton(
            label = action,
            modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
            filled = !done && enabled,
            enabled = enabled,
            onClick = onClick,
        )
    }
    Hairline()
}

@Composable
private fun StatusTag(done: Boolean) {
    Text(
        if (done) "DONE" else "PENDING",
        style = Kg.monoSmall,
        color = if (done) Kg.inverseOnSurface else Kg.onSurfaceVariant,
        modifier = Modifier
            .background(if (done) Kg.inverseSurface else Kg.background)
            .border(1.dp, Kg.outlineVariant)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}
