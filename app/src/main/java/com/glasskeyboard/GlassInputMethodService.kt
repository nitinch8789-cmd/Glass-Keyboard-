package com.glasskeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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
    private lateinit var root: LinearLayout
    private val fg = Color.rgb(246, 249, 255)
    private val accent = Color.rgb(158, 202, 255)

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(10))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(250, 9, 15, 28), Color.argb(253, 25, 38, 63))
            ).apply {
                cornerRadius = dp(25).toFloat()
                setStroke(dp(1), Color.argb(100, 174, 210, 255))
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
        toolbar.addView(tool(if (emojiPage) "ABC" else "☺", "Emoji panel") { emojiPage = !emojiPage; symbols = false; render() }, weight(1f))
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
                intArrayOf(Color.TRANSPARENT, Color.argb(185, 120, 184, 255), Color.TRANSPARENT)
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
            setTextColor(if (label in listOf("⇧", "⌫", "?123", "ABC", "↵", "✓", "➤", "⌕", "Go", "→", "🌐")) accent else fg)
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
            setTextColor(fg)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(85, 190, 220, 255), Color.argb(28, 100, 143, 215))
            ).apply {
                cornerRadius = dp(17).toFloat()
                setStroke(dp(1), Color.argb(90, 220, 236, 255))
            }
            setOnClickListener { click() }
        }

    private fun glassDrawable(label: String): StateListDrawable {
        fun surface(top: Int, bottom: Int, stroke: Int) = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom)
        ).apply {
            cornerRadius = dp(if (label == "English" || label == "हिंदी") 18 else 15).toFloat()
            setStroke(dp(1), stroke)
        }
        val special = label in listOf("⇧", "⌫", "?123", "ABC", "↵", "✓", "➤", "⌕", "Go", "→", "🌐")
        val normal = if (special) {
            surface(Color.argb(205, 112, 157, 225), Color.argb(145, 35, 56, 99), Color.argb(190, 211, 231, 255))
        } else {
            surface(Color.argb(150, 194, 218, 250), Color.argb(78, 76, 103, 151), Color.argb(135, 235, 245, 255))
        }
        val pressed = surface(Color.argb(230, 132, 190, 255), Color.argb(175, 63, 117, 199), Color.argb(235, 242, 249, 255))
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun weight(w: Float = 1f) = LinearLayout.LayoutParams(0, -1, w)
    private fun rowParams(h: Int) = LinearLayout.LayoutParams(-1, dp(h))
}
