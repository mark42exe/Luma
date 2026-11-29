package com.luma.clockwidgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private const val ACTION_TICK = "com.luma.clockwidgets.MINUTE_TICK"
private const val PREFS = "widget_preferences"

class LiquidClockWidgetProvider : BaseClockWidget()
class PixelMatrixWidgetProvider : BaseClockWidget()

abstract class BaseClockWidget : AppWidgetProvider() {
    private val pixel get() = this is PixelMatrixWidgetProvider
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { ClockArtwork.updateOne(context, manager, it) }
        scheduleMinuteTick(context)
    }
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: android.os.Bundle) {
        ClockArtwork.updateOne(context, manager, id)
    }
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("24h_$it").apply() }
    }
    override fun onDisabled(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val a = manager.getAppWidgetIds(ComponentName(context, LiquidClockWidgetProvider::class.java))
        val b = manager.getAppWidgetIds(ComponentName(context, PixelMatrixWidgetProvider::class.java))
        if (a.isEmpty() && b.isEmpty()) cancelMinuteTick(context)
    }
}

class ClockTickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        updateAll(context)
        scheduleMinuteTick(context)
    }
}

private fun tickPendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
    context, 701, Intent(context, ClockTickReceiver::class.java).setAction(ACTION_TICK),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

private fun scheduleMinuteTick(context: Context) {
    val mgr = AppWidgetManager.getInstance(context)
    val hasWidgets = mgr.getAppWidgetIds(ComponentName(context, LiquidClockWidgetProvider::class.java)).isNotEmpty() ||
        mgr.getAppWidgetIds(ComponentName(context, PixelMatrixWidgetProvider::class.java)).isNotEmpty()
    if (!hasWidgets) return
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarm.setInexactRepeating(AlarmManager.RTC, (System.currentTimeMillis() / 60000L + 1) * 60000L, 60000L, tickPendingIntent(context))
}
private fun cancelMinuteTick(context: Context) {
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pending = tickPendingIntent(context)
    alarm.cancel(pending); pending.cancel()
}
private fun updateAll(context: Context) {
    val mgr = AppWidgetManager.getInstance(context)
    listOf(LiquidClockWidgetProvider::class.java, PixelMatrixWidgetProvider::class.java).forEach { clazz ->
        mgr.getAppWidgetIds(ComponentName(context, clazz)).forEach { ClockArtwork.updateOne(context, mgr, it) }
    }
}

internal object ClockArtwork {
    fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
        val info = manager.getAppWidgetInfo(id) ?: return
        val pixel = info.provider.className == PixelMatrixWidgetProvider::class.java.name
        val opts = manager.getAppWidgetOptions(id)
        val density = context.resources.displayMetrics.density
        val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, if (pixel) 250 else 180)
        val maxW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW)
        val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, if (pixel) 110 else 72)
        val maxH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH)
        val w = (max(minW, maxW) * density).toInt().coerceIn(240, 1600)
        val h = (max(minH, maxH) * density).toInt().coerceIn(120, 900)
        val use24 = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("24h_$id", false)
        val views = RemoteViews(context.packageName, R.layout.widget_clock)
        views.setImageViewBitmap(R.id.widget_art, render(w, h, pixel, use24))
        val configure = Intent(context, WidgetConfigActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        val launch = PendingIntent.getActivity(context, id, configure,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        views.setOnClickPendingIntent(R.id.widget_root, launch)
        manager.updateAppWidget(id, views)
    }
    fun previewBitmap(context: Context, width: Int, height: Int, pixel: Boolean, use24: Boolean): Bitmap =
        render(width.coerceAtLeast(1), height.coerceAtLeast(1), pixel, use24)

    private fun render(w: Int, h: Int, pixel: Boolean, use24: Boolean): Bitmap {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        if (pixel) drawPixel(c, w.toFloat(), h.toFloat(), use24) else drawLiquid(c, w.toFloat(), h.toFloat(), use24)
        return b
    }
    private fun time(use24: Boolean): Pair<String, String> {
        val now = Date()
        return SimpleDateFormat(if (use24) "HH:mm" else "h:mm", Locale.getDefault()).format(now) to
            if (use24) "" else SimpleDateFormat("a", Locale.getDefault()).format(now)
    }
    private fun drawLiquid(c: Canvas, w: Float, h: Float, use24: Boolean) {
        val (txt, suffix) = time(use24)
        val p = min(w, h) * .055f
        val r = RectF(p, p, w-p, h-p)
        val radius = min(h*.22f, 30f)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, r.top, 0f, r.bottom,
                intArrayOf(0xFF383A40.toInt(),0xFF24262B.toInt(),0xFF15171B.toInt()), null, Shader.TileMode.CLAMP)
        }
        c.drawRoundRect(r, radius, radius, bg)
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = max(1.5f,h*.012f)
            shader = LinearGradient(0f,r.top,0f,r.bottom,intArrayOf(0xFFD0D2D7.toInt(),0x557A7D84,0xFF555860.toInt()),null,Shader.TileMode.CLAMP)
        }
        c.drawRoundRect(r,radius,radius,edge)
        val size = min(h*.77f, r.width()*.84f/(txt.length*.57f))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER; textSize = size
            typeface = Typeface.create("sans-serif-rounded",Typeface.NORMAL)
            setShadowLayer(h*.025f,0f,h*.018f,0xAA000000.toInt())
            shader = LinearGradient(0f,h*.18f,0f,h*.78f,intArrayOf(0xFFE9EAED.toInt(),0xFF9A9CA2.toInt(),0xFF62656D.toInt()),null,Shader.TileMode.CLAMP)
        }
        val baseline = h/2f-(paint.ascent()+paint.descent())/2f
        c.drawText(txt,w/2f,baseline,paint)
        if (suffix.isNotEmpty() && h>80f) {
            val small=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=0xFFB7BAC1.toInt();textSize=h*.105f;textAlign=Paint.Align.RIGHT;typeface=Typeface.DEFAULT_BOLD }
            c.drawText(suffix,r.right-h*.12f,r.top+h*.22f,small)
        }
        val shine=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=0x55FFFFFF;strokeWidth=max(1f,h*.004f) }
        c.drawLine(r.left+radius,r.top+2,r.right-radius,r.top+2,shine)
    }
    private val glyphs = mapOf(
        "0" to listOf("11111","10001","10011","10101","11001","10001","11111"),
        "1" to listOf("00100","01100","00100","00100","00100","00100","01110"),
        "2" to listOf("11111","00001","00001","11111","10000","10000","11111"),
        "3" to listOf("11111","00001","00001","01111","00001","00001","11111"),
        "4" to listOf("10010","10010","10010","11111","00010","00010","00010"),
        "5" to listOf("11111","10000","10000","11111","00001","00001","11111"),
        "6" to listOf("11111","10000","10000","11111","10001","10001","11111"),
        "7" to listOf("11111","00001","00010","00100","01000","01000","01000"),
        "8" to listOf("11111","10001","10001","11111","10001","10001","11111"),
        "9" to listOf("11111","10001","10001","11111","00001","00001","11111")
    )
    private fun drawPixel(c: Canvas,w:Float,h:Float,use24:Boolean) {
        val (txt,suffix)=time(use24); val pad=min(w,h)*.07f
        val frame=RectF(pad,pad,w-pad,h-pad)
        c.drawRoundRect(frame,h*.045f,h*.045f,Paint(Paint.ANTI_ALIAS_FLAG).apply { color=0xFF030405.toInt() })
        val chars=txt.toList()
        val units=chars.sumOf { if(it==':') 1.45 else 6.25 }.toFloat()
        val cell=min(frame.width()*.82f/units,frame.height()*.68f/7f)
        val step=cell*1.16f; val total=units*step
        var x=(w-total)/2f; val y=h/2f-3.5f*step
        val off=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=0xFF17191D.toInt() }
        val on=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=Color.WHITE;setShadowLayer(cell*.7f,0f,0f,0xCCFFFFFF.toInt()) }
        val rad=cell*.13f
        chars.forEach { ch ->
            if(ch==':') {
                listOf(1,5).forEach { row -> val cy=y+row*step+cell/2; c.drawRoundRect(x,cy-cell/2,x+cell,cy+cell/2,rad,rad,on) }
                x+=1.45f*step
            } else {
                val rows=glyphs[ch.toString()] ?: glyphs["0"]!!
                for(row in 0..6) for(col in 0..4) {
                    val l=x+col*step; val t=y+row*step; val paint=if(rows[row][col]=='1') on else off
                    c.drawRoundRect(l,t,l+cell,t+cell,rad,rad,paint)
                }
                x+=6.25f*step
            }
        }
        if(suffix.isNotEmpty()) {
            val label=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=0xFFE6E8EB.toInt();textSize=h*.10f;typeface=Typeface.DEFAULT_BOLD }
            c.drawText(suffix,frame.left+h*.10f,frame.top+h*.27f,label)
        }
    }
}
