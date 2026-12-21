package com.glasskeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class GlassInputMethodService : InputMethodService() {
    private var hindi = false
    private lateinit var root: LinearLayout
    private val rowsEn = listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫")
    private val rowsHi = listOf("ौैाीूाभगद", "ोे्िुपयरत", "⇧ंमवनलस⌫")
    private val fg = Color.rgb(245, 248, 255)

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(7, 9, 7, 10)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(24, 31, 48), Color.rgb(12, 17, 29))
            ).apply { cornerRadius = 28f }
        }
        render()
        return root
    }

    private fun render() {
        root.removeAllViews()
        val toolbar = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        toolbar.addView(tool("◉", "Emoji (coming soon)") {}, weight())
        toolbar.addView(tool(if (hindi) "हिंदी" else "EN", "Switch language") {
            hindi = !hindi; render()
        }, weight(1.5f))
        toolbar.addView(tool("⚙", "Settings") {
            // Open the app's settings screen through the launcher icon.
        }, weight())
        root.addView(toolbar, rowParams(42))
        val rows = if (hindi) rowsHi else rowsEn
        rows.forEach { row ->
            val line = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                orientation = LinearLayout.HORIZONTAL
            }
            row.forEach { ch ->
                val label = ch.toString()
                line.addView(key(label) { press(label) }, weight(if (ch == '⇧' || ch == '⌫') 1.35f else 1f))
            }
            root.addView(line, rowParams(49))
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        listOf("?123", ",", "🌐", "English", ".", "↵").forEach { label ->
            bottom.addView(key(label) {
                when (label) {
                    "🌐" -> { hindi = !hindi; render() }
                    "English" -> currentInputConnection?.commitText(" ", 1)
                    "?123" -> currentInputConnection?.commitText("123", 1)
                    ",", "." -> currentInputConnection?.commitText(label, 1)
                    "↵" -> currentInputConnection?.commitText("\n", 1)
                }
            }, weight(if (label == "English") 3.2f else 1f))
        }
        root.addView(bottom, rowParams(49))
    }

    private fun press(value: String) {
        val ic = currentInputConnection ?: return
        when (value) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "⇧" -> { /* Shift state planned; keep current layout stable. */ }
            else -> ic.commitText(value, 1)
        }
    }

    private fun key(label: String, click: () -> Unit): TextView = TextView(this).apply {
        text = label; gravity = Gravity.CENTER; textSize = if (label.length > 1) 13f else 19f
        setTextColor(fg); typeface = Typeface.DEFAULT
        background = glassDrawable()
        setPadding(2, 2, 2, 2)
        isClickable = true; isFocusable = true
        setOnClickListener { click() }
        val p = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        p.setMargins(3, 3, 3, 3)
        layoutParams = p
    }

    private fun tool(label: String, description: String, click: () -> Unit) =
        TextView(this).apply {
            text = label; contentDescription = description
            gravity = Gravity.CENTER; textSize = 15f; setTextColor(fg)
            setOnClickListener { click() }
        }

    private fun glassDrawable() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.argb(72, 226, 238, 255), Color.argb(34, 150, 180, 230))
    ).apply {
        cornerRadius = 13f
        setStroke(1, Color.argb(90, 238, 246, 255))
    }

    private fun weight(w: Float = 1f) = LinearLayout.LayoutParams(0, -1, w).apply {
        setMargins(2, 1, 2, 1)
    }
    private fun rowParams(h: Int) = LinearLayout.LayoutParams(-1, h)
}
