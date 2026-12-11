package com.keygrid.ime.ime

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Canvas-drawn key grid. Used both for the main plane (weights fill the width)
 * and for the extra bar (fixed cap width, scrolled by its parent).
 */
class KeyPanelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private class Cell(val key: KeyDef, val rect: RectF) {
        var pressed = false
    }

    var rows: List<List<KeyDef>> = emptyList()
        set(value) {
            field = value
            if (width > 0) layoutCells(width)
            requestLayout()
            invalidate()
        }

    /** Height of one row in pixels. */
    var rowHeightPx: Int = 0
        set(value) {
            field = value
            if (width > 0) layoutCells(width)
            requestLayout()
        }

    /** When set, every cap is this wide times its weight and the view scrolls. */
    var fixedKeyWidthPx: Int? = null

    var longPressMs: Int = 320
    var hapticsEnabled: Boolean = true

    /** Reports the live state of a modifier so its cap can render active. */
    var modStateProvider: (Mod) -> ModState = { ModState.OFF }

    var onKey: ((KeyDef, KeyAction) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val seam = KeyTheme.SEAM_DP * density
    private val hairline = max(1f, KeyTheme.HAIRLINE_DP * density)

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = hairline
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.RIGHT }

    private val mono: Typeface = Typeface.MONOSPACE
    private val sans: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

    private val cells = mutableListOf<Cell>()
    private val pointers = HashMap<Int, Cell>()
    private val longPressed = HashSet<Int>()

    private val handler = Handler(Looper.getMainLooper())
    private var repeatRunnable: Runnable? = null
    private val longPressRunnables = HashMap<Int, Runnable>()

    private val touchSlop = (12 * density)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = rows.size * rowHeightPx
        val fixed = fixedKeyWidthPx
        val width = if (fixed != null) {
            rows.maxOfOrNull { row -> row.sumOf { (it.weight * fixed).toDouble() } }?.roundToInt() ?: 0
        } else {
            MeasureSpec.getSize(widthMeasureSpec)
        }
        setMeasuredDimension(width, height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        layoutCells(w)
    }

    private fun layoutCells(width: Int) {
        cells.clear()
        if (rowHeightPx <= 0 || rows.isEmpty()) return
        val fixed = fixedKeyWidthPx
        rows.forEachIndexed { rowIndex, row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val unit = if (fixed != null) fixed.toFloat() else width / totalWeight
            var x = 0f
            val top = rowIndex * rowHeightPx.toFloat()
            row.forEach { key ->
                val w = unit * key.weight
                cells += Cell(key, RectF(x, top, x + w, top + rowHeightPx))
                x += w
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        fillPaint.color = KeyTheme.background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fillPaint)

        cells.forEach { cell ->
            val key = cell.key
            if (key.action is KeyAction.Noop) return@forEach

            val r = RectF(
                cell.rect.left + seam / 2f,
                cell.rect.top + seam / 2f,
                cell.rect.right - seam / 2f,
                cell.rect.bottom - seam / 2f,
            )

            val modState = key.reflectsMod?.let { modStateProvider(it) } ?: ModState.OFF
            val inverted = cell.pressed || modState == ModState.LOCKED
            val outlined = !inverted && modState == ModState.ONE_SHOT

            fillPaint.color = when {
                inverted -> KeyTheme.inverseSurface
                key.style == KeyStyle.NORMAL -> KeyTheme.surfaceHigh
                else -> KeyTheme.surfaceLow
            }
            canvas.drawRect(r, fillPaint)

            strokePaint.color = if (outlined) KeyTheme.onSurface else KeyTheme.outlineVariant
            strokePaint.strokeWidth = if (outlined) hairline * 2f else hairline
            canvas.drawRect(r, strokePaint)

            val ink = if (inverted) KeyTheme.inverseOnSurface else KeyTheme.onSurface

            if (key.action is KeyAction.Space) {
                fillPaint.color = ink
                val cy = r.centerY()
                canvas.drawRect(
                    r.centerX() - r.width() * 0.2f, cy - hairline / 2f,
                    r.centerX() + r.width() * 0.2f, cy + hairline / 2f,
                    fillPaint,
                )
                return@forEach
            }

            textPaint.typeface = if (key.mono) mono else sans
            textPaint.color = ink
            textPaint.textSize = labelSize(key, r)
            val baseline = r.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(key.label, r.centerX(), baseline, textPaint)

            val sub = key.sub
            if (sub != null) {
                subPaint.typeface = mono
                subPaint.color = if (inverted) KeyTheme.inverseOnSurface else KeyTheme.onSurfaceVariant
                subPaint.textSize = 9f * density
                canvas.drawText(sub, r.right - 4f * density, r.top + 12f * density, subPaint)
            }
        }
    }

    private fun labelSize(key: KeyDef, r: RectF): Float {
        val byHeight = r.height() * 0.40f
        val byWidth = r.width() / max(1, key.label.length) * 1.25f
        val cap = if (key.label.length > 2) 13f * density else 19f * density
        return minOf(byHeight, byWidth, cap)
    }

    private fun cellAt(x: Float, y: Float): Cell? =
        cells.firstOrNull { it.rect.contains(x, y) && it.key.action !is KeyAction.Noop }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                press(event.getPointerId(index), event.getX(index), event.getY(index))
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val cell = pointers[id] ?: continue
                    val x = event.getX(i)
                    val y = event.getY(i)
                    val inside = x >= cell.rect.left - touchSlop && x <= cell.rect.right + touchSlop &&
                        y >= cell.rect.top - touchSlop && y <= cell.rect.bottom + touchSlop
                    if (!inside) cancelPointer(id)
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val id = event.getPointerId(event.actionIndex)
                release(id)
            }

            MotionEvent.ACTION_CANCEL -> {
                pointers.keys.toList().forEach { cancelPointer(it) }
            }
        }
        return true
    }

    private fun press(pointerId: Int, x: Float, y: Float) {
        val cell = cellAt(x, y) ?: return
        pointers[pointerId] = cell
        cell.pressed = true
        invalidate()
        feedback()

        val key = cell.key
        if (key.fireOnDown) fire(key, key.action)
        if (key.repeatable) startRepeat(key)

        val longAction = key.longAction
        if (longAction != null) {
            val r = Runnable {
                longPressed += pointerId
                feedback()
                fire(key, longAction)
            }
            longPressRunnables[pointerId] = r
            handler.postDelayed(r, longPressMs.toLong())
        }
    }

    private fun release(pointerId: Int) {
        val cell = pointers.remove(pointerId)
        cancelLongPress(pointerId)
        stopRepeat()
        if (cell != null) {
            cell.pressed = false
            invalidate()
            val key = cell.key
            val wasLong = longPressed.remove(pointerId)
            if (!wasLong && !key.fireOnDown) fire(key, key.action)
        }
        longPressed.remove(pointerId)
    }

    private fun cancelPointer(pointerId: Int) {
        val cell = pointers.remove(pointerId) ?: return
        cell.pressed = false
        cancelLongPress(pointerId)
        longPressed.remove(pointerId)
        stopRepeat()
        invalidate()
    }

    private fun cancelLongPress(pointerId: Int) {
        longPressRunnables.remove(pointerId)?.let { handler.removeCallbacks(it) }
    }

    private fun startRepeat(key: KeyDef) {
        stopRepeat()
        val r = object : Runnable {
            override fun run() {
                fire(key, key.action)
                handler.postDelayed(this, REPEAT_INTERVAL_MS)
            }
        }
        repeatRunnable = r
        handler.postDelayed(r, REPEAT_DELAY_MS)
    }

    private fun stopRepeat() {
        repeatRunnable?.let { handler.removeCallbacks(it) }
        repeatRunnable = null
    }

    private fun fire(key: KeyDef, action: KeyAction) {
        if (action is KeyAction.Noop) return
        onKey?.invoke(key, action)
    }

    private fun feedback() {
        if (!hapticsEnabled) return
        performHapticFeedback(
            HapticFeedbackConstants.KEYBOARD_TAP,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING,
        )
    }

    /** Called by the service when the layer or settings change. */
    fun refresh() {
        layoutCells(width)
        invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopRepeat()
        longPressRunnables.values.forEach { handler.removeCallbacks(it) }
        longPressRunnables.clear()
        pointers.clear()
    }

    private companion object {
        const val REPEAT_DELAY_MS = 350L
        const val REPEAT_INTERVAL_MS = 55L
    }
}
