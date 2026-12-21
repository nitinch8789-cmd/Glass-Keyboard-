package com.glasskeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class GlassInputMethodService : InputMethodService() {
    private var hindi = false
    private var shifted = false
    private var capsLocked = false
    private var symbols = false
    private var emojiPage = false
    private var themeIndex = 0
    private lateinit var root: LinearLayout
    private fun fg() = if (themeIndex == 1) Color.rgb(20, 35, 55) else Color.rgb(246, 249, 255)
    private fun accent() = when (themeIndex) {
        1 -> Color.rgb(28, 125, 190)
        2 -> Color.rgb(220, 230, 245)
        else -> Color.rgb(158, 202, 255)
    }

    private fun withAlpha(alpha: Int, color: Int): Int = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(10))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(panelTop(), panelBottom())
            ).apply {
                cornerRadius = dp(25).toFloat()
                setStroke(dp(1), withAlpha(125, accent()))
            }
        }
        render()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shifted = capsLocked || (info?.let { it.inputType and android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES != 0 } ?: false)
        if (::root.isInitialized) render()
    }

    private fun render() {
        root.removeAllViews()
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        toolbar.addView(tool("G", "Change keyboard theme") { themeIndex = (themeIndex + 1) % 3; render() }, weight(1f))
        toolbar.addView(tool(if (hindi) "हिंदी" else "ENGLISH", "Switch language") {
            hindi = !hindi
            symbols = false
            render()
        }, weight(2.5f))
        toolbar.addView(tool("⋯", "More options") { symbols = !symbols; render() }, weight(1f))
        root.addView(toolbar, rowParams(40))
        val glow = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.TRANSPARENT, withAlpha(210, accent()), Color.TRANSPARENT)
            )
        }
        root.addView(glow, LinearLayout.LayoutParams(-1, dp(1)).apply {
            setMargins(dp(22), dp(3), dp(22), dp(5))
        })

        if (emojiPage) {
            addKeyRow(listOf("😀","😂","🥰","😍","😎","😭","😊","😉"), 0f)
            addKeyRow(listOf("👍","🙏","👏","🔥","❤️","🎉","💯","✨"), 0f)
            addKeyRow(listOf("😢","😡","🤔","🤗","😘","🙌","💖","⌫"), 0f)
        } else if (symbols) {
            addKeyRow(listOf("1","2","3","4","5","6","7","8","9","0"), 0f)
            addKeyRow(listOf("@","#","$","%","&","-","+","(",")","/"), 0f)
            addKeyRow(listOf("=","_","\\\\",":",";","!","?","⌫"), 0f)
        } else if (hindi) {
            addKeyRow(listOf("ौ","ै","ा","ी","ू","भ","ग","द","ह","ज"), 0f)
            addKeyRow(listOf("ो","े","्","ि","ु","प","य","र","त"), 0.35f)
            addKeyRow(listOf("⇧","ं","म","न","व","ल","स","⌫"), 0f)
        } else {
            addKeyRow(listOf("1","2","3","4","5","6","7","8","9","0"), 0f, 38)
            addKeyRow("qwertyuiop".map { if (shifted) it.uppercase() else it.toString() }, 0f)
            addKeyRow("asdfghjkl".map { if (shifted) it.uppercase() else it.toString() }, 0.35f)
            val third = mutableListOf("⇧")
            "zxcvbnm".forEach { third.add(if (shifted) it.uppercase() else it.toString()) }
            third.add("⌫")
            addKeyRow(third, 0f)
        }

        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(key(if (emojiPage || symbols) "ABC" else "?123", 0.95f) {
            if (emojiPage) emojiPage = false else symbols = !symbols
            render()
        })
        bottom.addView(key(",", 0.55f) { currentInputConnection?.commitText(",", 1) })
        bottom.addView(key("🌐", 0.72f) { hindi = !hindi; symbols = false; render() })
        bottom.addView(key(if (hindi) "हिंदी" else "English", 3.1f) { currentInputConnection?.commitText(" ", 1); shifted = false })
        bottom.addView(key(".", 0.55f) { currentInputConnection?.commitText(".", 1) })
        bottom.addView(key(actionLabel(), 0.85f) { performEditorAction() })
        root.addView(bottom, rowParams(49))
    }

    private fun actionLabel(): String = when (currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)) {
        EditorInfo.IME_ACTION_GO -> "Go"
        EditorInfo.IME_ACTION_SEARCH -> "⌕"
        EditorInfo.IME_ACTION_SEND -> "➤"
        EditorInfo.IME_ACTION_NEXT -> "→"
        EditorInfo.IME_ACTION_DONE -> "✓"
        else -> "↵"
    }

    private fun performEditorAction() {
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            currentInputConnection?.performEditorAction(action)
        } else {
            currentInputConnection?.commitText("\\n", 1)
        }
    }

    private fun addKeyRow(labels: List<String>, inset: Float, height: Int = 45) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        if (inset > 0f) row.addView(View(this), LinearLayout.LayoutParams(0, 1, inset))
        labels.forEach { label ->
            val w = if (label == "⇧" || label == "⌫") 1.35f else 1f
            row.addView(key(label, w) { press(label) })
        }
        if (inset > 0f) row.addView(View(this), LinearLayout.LayoutParams(0, 1, inset))
        root.addView(row, rowParams(height))
    }

    private fun press(value: String) {
        val ic = currentInputConnection ?: return
        when (value) {
            "⌫" -> {
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) ic.commitText("", 1) else ic.deleteSurroundingText(1, 0)
            }
            "⇧" -> { shifted = if (capsLocked) false else !shifted; render() }
            else -> {
                ic.commitText(value, 1)
                if (emojiPage) { emojiPage = false; render() }
                if (shifted && !capsLocked && !hindi) { shifted = false; render() }
            }
        }
    }

    private fun key(label: String, width: Float = 1f, click: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = when { label.length > 5 -> 12f; label.length > 1 -> 14f; else -> 19f }
            setTextColor(if (label in listOf("⇧", "⌫", "?123", "ABC", "↵", "✓", "➤", "⌕", "Go", "→", "🌐")) accent() else fg())
            background = glassDrawable(label)
            elevation = dp(4).toFloat()
            includeFontPadding = false
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            letterSpacing = if (label.length == 1) 0.02f else 0f
            setPadding(1, 1, 1, 1)
            isClickable = true
            isFocusable = true
            contentDescription = when (label) {
                "⌫" -> "Backspace"
                "⇧" -> "Shift"
                "🌐" -> "Switch language"
                else -> label
            }
            setOnClickListener { performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP); click() }
            if (label == "⇧") setOnLongClickListener { capsLocked = !capsLocked; shifted = capsLocked; render(); true }
            if (label == "⌫") {
                setOnLongClickListener {
                    val before = currentInputConnection?.getTextBeforeCursor(80, 0)?.toString().orEmpty()
                    val count = before.takeLastWhile { !it.isWhitespace() }.length
                    if (count > 0) currentInputConnection?.deleteSurroundingText(count, 0)
                    else currentInputConnection?.deleteSurroundingText(1, 0)
                    true
                }
            }
            val p = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, width)
            p.setMargins(dp(2), dp(3), dp(2), dp(3))
            layoutParams = p
        }

    private fun tool(label: String, description: String, click: () -> Unit) =
        TextView(this).apply {
            text = label
            contentDescription = description
            gravity = Gravity.CENTER
            textSize = 15f
            setTextColor(fg())
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(withAlpha(90, accent()), withAlpha(30, accent()))
            ).apply {
                cornerRadius = dp(17).toFloat()
                setStroke(dp(1), withAlpha(110, accent()))
            }
            setOnClickListener { click() }
        }

    private fun glassDrawable(label: String): StateListDrawable {
        fun glassSurface(top: Int, bottom: Int, stroke: Int): LayerDrawable {
            val radius = dp(if (label == "English" || label == "हिंदी") 18 else 15).toFloat()
            val base = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom)
            ).apply {
                cornerRadius = radius
                setStroke(dp(1), stroke)
            }
            val shine = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(82, 255, 255, 255), Color.argb(8, 255, 255, 255))
            ).apply { cornerRadius = radius }
            val lowerEdge = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(0, 255, 255, 255), Color.argb(42, 255, 255, 255))
            ).apply { cornerRadius = radius }
            return LayerDrawable(arrayOf(base, shine, lowerEdge)).apply {
                setLayerInset(1, dp(3), dp(2), dp(3), dp(25))
                setLayerInset(2, dp(3), dp(25), dp(3), dp(2))
            }
        }
        val special = label in listOf("⇧", "⌫", "?123", "ABC", "↵", "✓", "➤", "⌕", "Go", "→", "🌐")
        val normal = if (special) {
            glassSurface(withAlpha(175, accent()), withAlpha(95, panelBottom()), withAlpha(205, accent()))
        } else {
            glassSurface(withAlpha(205, keyTop()), withAlpha(155, keyBottom()), withAlpha(165, accent()))
        }
        val pressed = glassSurface(withAlpha(235, accent()), withAlpha(185, panelBottom()), withAlpha(245, fg()))
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    private fun panelTop() = when (themeIndex) {
        1 -> Color.argb(245, 224, 239, 252)
        2 -> Color.argb(250, 12, 14, 20)
        else -> Color.argb(250, 10, 20, 39)
    }
    private fun panelBottom() = when (themeIndex) {
        1 -> Color.argb(250, 198, 220, 241)
        2 -> Color.argb(253, 3, 5, 9)
        else -> Color.argb(253, 38, 19, 59)
    }
    private fun keyTop() = if (themeIndex == 1) Color.argb(220, 255, 255, 255) else if (themeIndex == 2) Color.argb(145, 255, 255, 255) else Color.argb(150, 194, 218, 250)
    private fun keyBottom() = if (themeIndex == 1) Color.argb(125, 220, 237, 252) else if (themeIndex == 2) Color.argb(55, 255, 255, 255) else Color.argb(78, 76, 103, 151)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun weight(w: Float = 1f) = LinearLayout.LayoutParams(0, -1, w)
    private fun rowParams(h: Int) = LinearLayout.LayoutParams(-1, dp(h))
}
