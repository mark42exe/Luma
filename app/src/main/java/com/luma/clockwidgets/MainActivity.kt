package com.luma.clockwidgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(Color.rgb(8, 9, 12))
        }
        root.addView(TextView(this).apply {
            text = "L U M A"
            textSize = 13f
            letterSpacing = 0.22f
            setTextColor(0xFFB9C0CB.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Time, with a little more depth."
            textSize = 28f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            setPadding(0, dp(18), 0, dp(12))
        })
        root.addView(TextView(this).apply {
            text = "Two clock designs made for your home screen."
            textSize = 15f
            setTextColor(0xFF9DA4AE.toInt())
        })
        root.addView(TextView(this).apply {
            text = "\nLIQUID DIGITAL\nRaised glass-style numerals with soft highlights.\n\nPIXEL MATRIX\nBright 5×7 LED-style digits with inactive pixels and AM/PM.\n\nADD A WIDGET\nLong-press your home screen, open Widgets → Luma, then add either clock. Resize it with the launcher's handles."
            textSize = 15f
            setTextColor(0xFFE0E3E8.toInt())
            setLineSpacing(dp(5).toFloat(), 1f)
            setPadding(0, dp(24), 0, 0)
        })
        setContentView(root)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}

class WidgetConfigActivity : Activity() {
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        val prefs = getSharedPreferences("widget_preferences", MODE_PRIVATE)
        val use24 = prefs.getBoolean("24h_$widgetId", false)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(0xFF0A0B0E.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Clock format"; textSize = 24f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Choose how this clock displays time."
            textSize = 14f; setTextColor(0xFF9DA3AD.toInt())
            setPadding(0, dp(8), 0, dp(16))
        })
        val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        group.addView(RadioButton(this).apply { id = 12; text = "12-hour (7:24 PM)"; setTextColor(Color.WHITE); isChecked = !use24 })
        group.addView(RadioButton(this).apply { id = 24; text = "24-hour (19:24)"; setTextColor(Color.WHITE); isChecked = use24 })
        root.addView(group)
        root.addView(Button(this).apply {
            text = "Add widget"
            setOnClickListener {
                val selected = group.checkedRadioButtonId == 24
                prefs.edit().putBoolean("24h_$widgetId", selected).apply()
                val manager = AppWidgetManager.getInstance(this@WidgetConfigActivity)
                ClockArtwork.updateOne(this@WidgetConfigActivity, manager, widgetId)
                setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
                finish()
            }
        })
        setContentView(root)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
