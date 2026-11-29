package com.luma.clockwidgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

private object LumaStyle {
    const val BACKGROUND = 0xFF090B0F.toInt()
    const val SURFACE = 0xFF14171D.toInt()
    const val SURFACE_ALT = 0xFF1B1F27.toInt()
    const val TEXT = 0xFFF4F5F7.toInt()
    const val MUTED = 0xFF9AA2AE.toInt()
    const val ACCENT = 0xFFC8D2E2.toInt()
}

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(LumaStyle.BACKGROUND)
            isFillViewport = true
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(32))
        }
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
        scroll.addView(root)

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(text("L U M A", 14f, LumaStyle.TEXT, true).apply { letterSpacing = .22f })
        val count = text("CLOCKS  /  02", 10f, LumaStyle.MUTED, true).apply {
            gravity = Gravity.END
        }
        top.addView(count, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(top, LinearLayout.LayoutParams(-1, -2))

        root.addView(text("Time, with a little more depth.", 31f, LumaStyle.TEXT, true).apply {
            setPadding(0, dp(30), 0, dp(8))
            letterSpacing = -.035f
        })
        root.addView(text("Two carefully drawn clocks for your home screen.", 15f, LumaStyle.MUTED, false).apply {
            setPadding(0, 0, 0, dp(24))
        })

        addWidgetCard(root, "01  /  LIQUID DIGITAL", "Softly raised numerals. Dark glass, subtle light.",
            false, 178)
        addWidgetCard(root, "02  /  PIXEL MATRIX", "A crisp 5 × 7 dot display with a quiet glow.",
            true, 178)

        val section = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(LumaStyle.SURFACE, 22)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }
        section.addView(text("MAKE IT YOURS", 11f, LumaStyle.ACCENT, true).apply { letterSpacing = .12f })
        section.addView(text("Add Luma to your home screen", 20f, LumaStyle.TEXT, true).apply {
            setPadding(0, dp(9), 0, dp(8))
        })
        section.addView(text("1. Long-press an empty area on your home screen.\n2. Choose Widgets, then find Luma.\n3. Drag either clock onto your screen and resize it with the handles.\n4. Tap a clock to change its 12/24-hour format.",
            14f, LumaStyle.MUTED, false).apply { setLineSpacing(dp(5).toFloat(), 1f) })
        val sectionParams = LinearLayout.LayoutParams(-1, -2)
        sectionParams.topMargin = dp(22)
        root.addView(section, sectionParams)

        root.addView(text("Designed to stay simple. No account. No background service.",
            12f, 0xFF737C89.toInt(), false).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(22), dp(12), 0)
        })
        setContentView(scroll)
    }

    private fun addWidgetCard(parent: LinearLayout, title: String, description: String, pixel: Boolean, height: Int) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(LumaStyle.SURFACE, 22)
            setPadding(dp(14), dp(14), dp(14), dp(16))
        }
        val preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_XY
            contentDescription = if (pixel) "Pixel Matrix clock preview" else "Liquid Digital clock preview"
            setImageBitmap(ClockArtwork.previewBitmap(dp(320), dp(height), pixel, false))
            background = rounded(LumaStyle.SURFACE_ALT, 16)
        }
        card.addView(preview, LinearLayout.LayoutParams(-1, dp(height)))
        card.addView(text(title, 11f, LumaStyle.ACCENT, true).apply {
            letterSpacing = .08f
            setPadding(dp(3), dp(15), dp(3), dp(5))
        })
        card.addView(text(description, 14f, LumaStyle.MUTED, false).apply {
            setPadding(dp(3), 0, dp(3), 0)
        })
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(14)
        parent.addView(card, params)
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

    private fun rounded(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

class WidgetConfigActivity : Activity() {
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val prefs = getSharedPreferences("widget_preferences", MODE_PRIVATE)
        val use24 = prefs.getBoolean("24h_" + widgetId, false)
        val manager = AppWidgetManager.getInstance(this)
        val info = manager.getAppWidgetInfo(widgetId)
        val pixel = info?.provider?.className == PixelMatrixWidgetProvider::class.java.name

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(LumaStyle.BACKGROUND)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(dp(24), bars.top + dp(28), dp(24), bars.bottom + dp(24))
            insets
        }
        root.addView(TextView(this).apply {
            text = "CLOCK SETTINGS"
            textSize = 11f
            letterSpacing = .14f
            setTextColor(LumaStyle.ACCENT)
        })
        root.addView(TextView(this).apply {
            text = if (pixel) "Pixel Matrix" else "Liquid Digital"
            textSize = 27f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(LumaStyle.TEXT)
            setPadding(0, dp(9), 0, dp(5))
        })
        root.addView(TextView(this).apply {
            text = "Choose the time format for this widget."
            textSize = 14f
            setTextColor(LumaStyle.MUTED)
            setPadding(0, 0, 0, dp(18))
        })
        val preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_XY
            setImageBitmap(ClockArtwork.previewBitmap(dp(320), dp(142), pixel, use24))
        }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(142)))
        val group = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, dp(18), 0, dp(18))
        }
        group.addView(RadioButton(this).apply {
            id = 12
            text = "12-hour   ·   7:24 PM"
            textSize = 15f
            setTextColor(LumaStyle.TEXT)
            isChecked = !use24
        })
        group.addView(RadioButton(this).apply {
            id = 24
            text = "24-hour   ·   19:24"
            textSize = 15f
            setTextColor(LumaStyle.TEXT)
            isChecked = use24
        })
        root.addView(group)
        group.setOnCheckedChangeListener { _, checkedId ->
            preview.setImageBitmap(ClockArtwork.previewBitmap(dp(320), dp(142), pixel, checkedId == 24))
        }
        root.addView(android.widget.Button(this).apply {
            text = "Save clock settings"
            isAllCaps = false
            setOnClickListener {
                val selected = group.checkedRadioButtonId == 24
                prefs.edit().putBoolean("24h_" + widgetId, selected).apply()
                ClockArtwork.updateOne(this@WidgetConfigActivity, manager, widgetId)
                setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
                finish()
            }
        })
        setContentView(root)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
