package com.glasskeyboard

import android.app.Activity
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val ink = Color.rgb(238, 243, 255)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(14, 18, 29)
        window.navigationBarColor = Color.rgb(14, 18, 29)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 48, 24, 32)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(16, 22, 38), Color.rgb(38, 48, 72))
            )
        }
        page.addView(TextView(this).apply {
            text = "Glass Keyboard"
            textSize = 30f; setTextColor(ink); typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, lp(-1, -2))
        page.addView(TextView(this).apply {
            text = "iOS-inspired glass • Hindi + English\nPrivate by design. Typing stays on your device."
            textSize = 15f; setTextColor(Color.rgb(190, 204, 228))
            gravity = Gravity.CENTER; setPadding(0, 18, 0, 34)
        }, lp(-1, -2))
        page.addView(action("1  Enable Glass Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, lp(-1, 54))
        page.addView(action("2  Choose Glass Keyboard") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .showInputMethodPicker()
        }, lp(-1, 54).apply { topMargin = 14 })
        page.addView(TextView(this).apply {
            text = "Setup: enable the keyboard in Android Settings, then select it from the input method picker.\n\nHindi mode currently uses a direct Devanagari key layout. Phonetic transliteration and predictive suggestions are planned for a later build."
            textSize = 13f; setTextColor(Color.rgb(184, 196, 218)); setPadding(4, 28, 4, 0)
        }, lp(-1, -2))
        setContentView(page)
    }
    private fun action(label: String, run: () -> Unit) = Button(this).apply {
        text = label; textSize = 15f; isAllCaps = false; setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            cornerRadius = 28f
            setColor(Color.argb(68, 210, 226, 255))
            setStroke(1, Color.argb(115, 220, 235, 255))
        }
        setOnClickListener { run() }
    }
    private fun lp(w: Int, h: Int) = LinearLayout.LayoutParams(w, h)
}
