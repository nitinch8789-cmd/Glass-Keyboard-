package com.glasskeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class GlassInputMethodService : InputMethodService() {
    private var hindi = false
    private var shifted = false
    private lateinit var root: LinearLayout
    private val fg = Color.rgb(245, 248, 255)
    private val muted = Color.rgb(185, 201, 225)

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(6), dp(5), dp(8))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(242, 13, 19, 32), Color.argb(250, 18, 26, 43))
            ).apply { cornerRadius = dp(20).toFloat() }
        }
        render()
        return root
    }

    private fun render() {
        root.removeAllViews()
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        toolbar.addView(tool("☺", "Emoji panel (coming soon)") {}, weight())
        toolbar.addView(tool(if (hindi) "हिंदी" else "EN", "Switch language") {
            hindi = !hindi
            render()
        }, weight(3f))
        toolbar.addView(tool("⚙", "Keyboard settings (coming soon)") {}, weight())
        root.addView(toolbar, rowParams(38))

        if (hindi) {
            addKeyRow(listOf("ौ","ै","ा","ी","ू","भ","ग","द","ह","ज"), 0f)
            addKeyRow(listOf("ो","े","्","ि","ु","प","य","र","त"), 0.35f)
            addKeyRow(listOf("⇧","ं","म","न","व","ल","स","⌫"), 0f)
        } else {
            addKeyRow("qwertyuiop".map { if (shifted) it.uppercase() else it.toString() }, 0f)
            addKeyRow("asdfghjkl".map { if (shifted) it.uppercase() else it.toString() }, 0.35f)
            val third = mutableListOf("⇧")
            "zxcvbnm".forEach { third.add(if (shifted) it.uppercase() else it.toString()) }
            third.add("⌫")
            addKeyRow(third, 0f)
        }

        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(key("?123", 0.95f) { currentInputConnection?.commitText("123", 1) })
        bottom.addView(key(",", 0.55f) { currentInputConnection?.commitText(",", 1) })
        bottom.addView(key("🌐", 0.72f) { hindi = !hindi; render() })
        bottom.addView(key(if (hindi) "हिंदी" else "English", 3.1f) { currentInputConnection?.commitText(" ", 1) })
        bottom.addView(key(".", 0.55f) { currentInputConnection?.commitText(".", 1) })
        bottom.addView(key("↵", 0.85f) { currentInputConnection?.commitText("\n", 1) })
        root.addView(bottom, rowParams(48))
    }

    private fun addKeyRow(labels: List<String>, inset: Float) {
        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        if (inset > 0f) row.addView(View(this), LinearLayout.LayoutParams(0, 1, inset))
        labels.forEach { label ->
            val w = if (label == "⇧" || label == "⌫") 1.35f else 1f
            row.addView(key(label, w) { press(label) })
        }
        if (inset > 0f) row.addView(View(this), LinearLayout.LayoutParams(0, 1, inset))
        root.addView(row, rowParams(44))
    }

    private fun press(value: String) {
        val ic = currentInputConnection ?: return
        when (value) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "⇧" -> { shifted = !shifted; render() }
            else -> ic.commitText(value, 1)
        }
    }

    private fun key(label: String, width: Float = 1f, click: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = when { label.length > 5 -> 11f; label.length > 1 -> 14f; else -> 20f }
            setTextColor(if (label == "⇧" || label == "⌫") muted else fg)
            typeface = Typeface.DEFAULT
            background = glassDrawable(label)
            elevation = dp(2).toFloat()
            includeFontPadding = false
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setPadding(1, 1, 1, 1)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
            val p = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, width)
            p.setMargins(dp(2), dp(2), dp(2), dp(2))
            layoutParams = p
        }

    private fun tool(label: String, description: String, click: () -> Unit) =
        TextView(this).apply {
            text = label
            contentDescription = description
            gravity = Gravity.CENTER
            textSize = 17f
            setTextColor(fg)
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.argb(32, 210, 226, 255))
                setStroke(dp(1), Color.argb(45, 220, 235, 255))
            }
            setOnClickListener { click() }
        }

    private fun glassDrawable(label: String): StateListDrawable {
        fun surface(top: Int, bottom: Int, stroke: Int) = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom)
        ).apply {
            cornerRadius = dp(if (label == "English" || label == "हिंदी") 18 else 12).toFloat()
            setStroke(dp(1), stroke)
        }
        val special = label in listOf("⇧", "⌫", "?123", "↵", "🌐")
        val normal = if (special) {
            surface(Color.argb(170, 112, 145, 196), Color.argb(112, 38, 55, 88), Color.argb(150, 210, 228, 255))
        } else {
            surface(Color.argb(132, 188, 211, 246), Color.argb(72, 76, 99, 141), Color.argb(118, 232, 242, 255))
        }
        val pressed = surface(Color.argb(210, 120, 174, 255), Color.argb(150, 65, 112, 190), Color.argb(220, 235, 246, 255))
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun weight(w: Float = 1f) = LinearLayout.LayoutParams(0, -1, w)
    private fun rowParams(h: Int) = LinearLayout.LayoutParams(-1, dp(h))
}
