package com.keygrid.ime.ime

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.keygrid.ime.data.Snippet

/** In-keyboard snippet list. Tapping a row commits the snippet body. */
class SnippetPanelView(
    context: Context,
    private val onPick: (Snippet) -> Unit,
    private val onClose: () -> Unit,
) : LinearLayout(context) {

    private val density = resources.displayMetrics.density
    private val list = LinearLayout(context).apply { orientation = VERTICAL }

    init {
        orientation = VERTICAL
        setBackgroundColor(KeyTheme.background)
        addView(header())
        addView(
            ScrollView(context).apply { addView(list) },
            LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f),
        )
    }

    private fun header(): View = LinearLayout(context).apply {
        orientation = HORIZONTAL
        setBackgroundColor(KeyTheme.surfaceLow)
        addView(
            TextView(context).apply {
                text = "SNIPPETS"
                typeface = Typeface.MONOSPACE
                setTextColor(KeyTheme.onSurfaceVariant)
                textSize = 11f
                letterSpacing = 0.12f
                gravity = Gravity.CENTER_VERTICAL
                setPadding((16 * density).toInt(), 0, 0, 0)
            },
            LayoutParams(0, (40 * density).toInt(), 1f),
        )
        addView(
            TextView(context).apply {
                text = "CLOSE"
                typeface = Typeface.MONOSPACE
                setTextColor(KeyTheme.onSurface)
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding((16 * density).toInt(), 0, (16 * density).toInt(), 0)
                setOnClickListener { onClose() }
            },
            LayoutParams(LayoutParams.WRAP_CONTENT, (40 * density).toInt()),
        )
    }

    fun submit(snippets: List<Snippet>) {
        list.removeAllViews()
        if (snippets.isEmpty()) {
            list.addView(emptyRow())
            return
        }
        snippets.forEach { list.addView(row(it)) }
    }

    private fun emptyRow(): View = TextView(context).apply {
        text = "No snippets saved. Add them in the Keygrid app."
        setTextColor(KeyTheme.onSurfaceVariant)
        textSize = 13f
        setPadding((16 * density).toInt(), (20 * density).toInt(), (16 * density).toInt(), 0)
    }

    private fun row(snippet: Snippet): View = LinearLayout(context).apply {
        orientation = VERTICAL
        isClickable = true
        setPadding(
            (16 * density).toInt(), (10 * density).toInt(),
            (16 * density).toInt(), (10 * density).toInt(),
        )
        setBackgroundColor(KeyTheme.background)
        addView(
            TextView(context).apply {
                text = snippet.title.ifBlank { snippet.body }
                setTextColor(KeyTheme.onSurface)
                textSize = 14f
            },
        )
        addView(
            TextView(context).apply {
                text = snippet.body
                typeface = Typeface.MONOSPACE
                setTextColor(KeyTheme.onSurfaceVariant)
                textSize = 12f
                maxLines = 2
            },
        )
        addView(
            View(context).apply { setBackgroundColor(KeyTheme.outlineVariant) },
            LayoutParams(LayoutParams.MATCH_PARENT, 1).apply {
                topMargin = (10 * density).toInt()
            },
        )
        setOnClickListener { onPick(snippet) }
    }
}
