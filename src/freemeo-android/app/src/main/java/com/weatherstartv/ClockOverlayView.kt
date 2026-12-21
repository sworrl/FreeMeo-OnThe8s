package com.weatherstartv

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.text.TextPaint
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.LinkedHashMap
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hardware-accelerated native Photo Mode weather clock matching v9.5.3 / display.html.
 * Bypasses Bromite 95 WebView repaint stalls on RK312x Android 6.0.1 by ticking directly
 * on the Android Canvas at 20 FPS (50 ms) while caching the static background per minute.
 */
class ClockOverlayView(context: Context) : View(context) {

    private companion object {
        const val CARD_W = 260f
        const val CARD_PAD = 14f
        const val INNER_W = CARD_W - CARD_PAD * 2f
        const val GLOW_PAD = 16f
        const val CORNER_R = 14f
        const val TICK_MS = 50L
        const val MAX_ICON_CACHE = 24
        const val MAX_HOURLY = 8
        const val SYNODIC_DAYS = 29.53058867
        const val MOON_EPOCH_MS = 947182440000L // 2000-01-06T18:14:00Z
        const val TWO_PI = (PI * 2.0)

        val DAY_NAMES = arrayOf("SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")
        val MONTH_NAMES = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        // Exact 7x24 dayThemes RGB table from MainActivity.java:234 / display.html:648
        val DAY_THEMES = arrayOf(
            intArrayOf(-1526600, -743776, -539233, -336219, -3664, -6240, -10082, -13915, -18523, -24930, -30070, -33668, -27500, -21080, -15692, -11068, -16976, -24946, -1536358, -2585944, -3895112, -4942136, -3104564, -1789752),
            intArrayOf(-4925209, -5712657, -6762505, -7812360, -8731398, -9519372, -8598808, -7678228, -6757648, -8202000, -9646360, -10697504, -11748648, -10698528, -9647896, -8597264, -7547660, -6498064, -5448470, -4398876, -4400408, -4401940, -4403472, -4665112),
            intArrayOf(-7008, -9072, -11136, -13200, -15264, -17328, -14232, -11136, -8040, -10104, -12168, -14232, -16296, -13716, -11136, -8556, -10104, -12680, -736136, -1525128, -2314116, -2839932, -2049908, -997224),
            intArrayOf(-4659512, -5709636, -6759760, -7809884, -8860008, -8334176, -7283024, -6231872, -5444408, -6494020, -7543632, -8593244, -9642856, -8593244, -7543632, -6494020, -5445440, -4660032, -3874624, -3089216, -4137788, -5186360, -5972788, -5185332),
            intArrayOf(-2836248, -3363100, -3889952, -4416804, -4943656, -4417316, -3890976, -3364636, -2838296, -3102492, -3366688, -3630884, -3895080, -3368740, -2842400, -2316060, -2051868, -2050852, -2049836, -2048820, -2311984, -2575148, -2838312, -3099424),
            intArrayOf(-17244, -19816, -22388, -24960, -27532, -25476, -23420, -21364, -19308, -21364, -23420, -25476, -27532, -24448, -21364, -18280, -15196, -16224, -18276, -741220, -1529696, -2317148, -1790808, -1002332),
            intArrayOf(-5183260, -6232864, -7282468, -8332072, -9381676, -8856360, -8331044, -7805728, -7280412, -7805728, -8331044, -8856360, -9381676, -8594216, -7806756, -7019296, -6232864, -5709604, -5186344, -4663084, -4924198, -5185314, -5446430, -5184288)
        )
    }

    private data class HourlyPt(val label: String, val tempF: Int, val precipProb: Int)
    private data class ForecastDay(val day: String, val condition: String, val highF: Int, val lowF: Int)
    private data class WeatherState(
        val city: String = "",
        val state: String = "",
        val hasTemp: Boolean = false,
        val tempF: Int = 0,
        val condition: String = "",
        val humidityPct: Int = 0,
        val windMph: Int = 0,
        val windDir: String = "",
        val feelsLikeF: Int = 0,
        val uvIndex: Float = 0f,
        val windGustMph: Int = 0,
        val sunriseMin: Int = 360,
        val sunsetMin: Int = 1080,
        val hasSolar: Boolean = false,
        val aqi: Int = 0,
        val aqiCategory: String = "",
        val alertEvent: String = "",
        val precipAlert: String = "",
        val hourly: List<HourlyPt> = emptyList(),
        val today: ForecastDay? = null,
        val tomorrow: ForecastDay? = null,
    )

    private data class PerimSeg(
        val isLine: Boolean,
        val x0: Float = 0f,
        val y0: Float = 0f,
        val x1: Float = 0f,
        val y1: Float = 0f,
        val cx: Float = 0f,
        val cy: Float = 0f,
        val r: Float = 0f,
        val a0: Float = 0f,
        val a1: Float = 0f,
        val len: Float = 0f,
        var s0: Float = 0f,
        var s1: Float = 0f,
    )

    private class Perimeter(val segs: Array<PerimSeg>, val total: Float)

    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var assetsDir: File? = null

    @Volatile private var weather = WeatherState()
    @Volatile private var clockOpacity = 220
    @Volatile private var clockPosition = "Top-Right"
    @Volatile private var duckingEnabled = true
    @Volatile private var targetOverlap = 0f
    private var duckSmoothed = 0f
    private var tickCount = 0

    private var lastAnimMs = System.currentTimeMillis()
    private var pulsePhase = 0.0
    private var huePhase = 0.0
    private var shimmerPhase = 0.0

    private var cardH = 380f
    private var staticBmp: Bitmap? = null
    private var staticKey = ""
    private var perim: Perimeter? = null
    private var perimH = -1f
    private val ptBuf = FloatArray(2)
    private val rectBuf = RectF()
    private val pathBuf = Path()
    private val cal = Calendar.getInstance()

    private val iconCache = object : LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean {
            return size > MAX_ICON_CACHE
        }
    }

    // Typefaces (built-in Android Roboto Condensed)
    private val tfBold = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    private val tfNormal = Typeface.create("sans-serif-condensed", Typeface.NORMAL)

    // Reusable paints
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        isSubpixelText = true
    }

    // Cached shaders for sparkline/solar/dividers
    private var lastDividerW = -1f
    private var dividerShader: LinearGradient? = null
    private var lastSolarW = -1f
    private var solarShader: LinearGradient? = null

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            if (visibility == VISIBLE && isAttachedToWindow) {
                tickCount++
                if (duckingEnabled) {
                    duckSmoothed = duckSmoothed * 0.88f + targetOverlap * 0.12f
                    alpha = (1.0f - duckSmoothed * 0.8f).coerceIn(0.2f, 1.0f)
                } else {
                    duckSmoothed = 0f
                    alpha = 1.0f
                }
                invalidate()
            }
            handler.postDelayed(this, TICK_MS)
        }
    }

    init {
        setWillNotDraw(false)
        setLayerType(LAYER_TYPE_NONE, null)
        isClickable = false
        isFocusable = false
    }

    fun setAssetsDir(dir: File) {
        assetsDir = dir
        postInvalidate()
    }

    fun setTargetOverlap(frac: Float) {
        targetOverlap = frac.coerceIn(0f, 1f)
    }

    fun startLoop() {
        if (running) return
        running = true
        lastAnimMs = System.currentTimeMillis()
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    fun stopLoop() {
        running = false
        handler.removeCallbacks(tickRunnable)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (visibility == VISIBLE) {
            startLoop()
        }
    }

    override fun onDetachedFromWindow() {
        stopLoop()
        staticBmp?.recycle()
        staticBmp = null
        staticKey = ""
        super.onDetachedFromWindow()
    }

    override fun setVisibility(visibility: Int) {
        val changed = this.visibility != visibility
        super.setVisibility(visibility)
        if (visibility == VISIBLE) {
            if (isAttachedToWindow) startLoop()
            if (changed) invalidate()
        } else {
            stopLoop()
        }
    }

    fun updateFromSettingsJson(json: String) {
        try {
            val root = JSONObject(json)
            val s = root.optJSONObject("settings") ?: return
            var op = s.optString("clock_opacity", "220").toIntOrNull() ?: 220
            if (op <= 100) op = (op * 2.55f).roundToInt()
            clockOpacity = op.coerceIn(128, 255)

            val newPos = s.optString("clock_position", "Top-Right")
            val posChanged = !newPos.equals(clockPosition, ignoreCase = true)
            clockPosition = newPos
            duckingEnabled = !s.optString("clock_ducking_enabled", "true").equals("false", ignoreCase = true)

            handler.post {
                if (posChanged) applyLayoutPosition(clockPosition)
                staticKey = ""
                invalidate()
            }
        } catch (_: Exception) {
            // Keep prior settings on parse error.
        }
    }

    fun applyLayoutPosition(pos: String) {
        val lp = layoutParams as? FrameLayout.LayoutParams ?: return
        val g = when (pos.lowercase(Locale.US)) {
            "top-left" -> Gravity.TOP or Gravity.START
            "bottom-left" -> Gravity.BOTTOM or Gravity.START
            "bottom-right" -> Gravity.BOTTOM or Gravity.END
            else -> Gravity.TOP or Gravity.END
        }
        if (lp.gravity != g) {
            lp.gravity = g
            layoutParams = lp
        }
    }

    fun updateFromWeatherJson(json: String) {
        try {
            val w = JSONObject(json)
            val city = w.optString("city", "")
            val state = w.optString("state", "")
            val tempRaw = w.opt("temp")
            val hasTemp = tempRaw != null && tempRaw != JSONObject.NULL && tempRaw.toString().isNotEmpty()
            val tempF = if (hasTemp) {
                val parsed = w.optDouble("temp_f", Double.NaN)
                if (!parsed.isNaN()) parsed.roundToInt()
                else (tempRaw.toString().toFloatOrNull() ?: 0f).roundToInt()
            } else 0
            val cond = w.optString("condition", "")
            val humidity = w.optInt("humidity_pct", 0)
            val windMph = w.optInt("wind_mph", 0)
            val windDir = w.optString("wind_dir", "").uppercase(Locale.US)
            val feelsLike = w.optInt("feels_like_f", tempF)
            val uv = w.optDouble("uv_index", 0.0).toFloat()
            val gust = w.optInt("wind_gust_mph", 0)
            val srRaw = w.optInt("sunrise_min", 0)
            val ssRaw = w.optInt("sunset_min", 0)
            val hasSolar = srRaw > 0 || ssRaw > 0
            val srMin = if (srRaw > 0) srRaw else 360
            val ssMin = if (ssRaw > 0) ssRaw else 1080

            val aqObj = w.optJSONObject("air_quality")
            val aqi = aqObj?.optInt("us_aqi", 0) ?: 0
            val aqiCat = aqObj?.optString("category", "") ?: ""

            val alerts = w.optJSONArray("alerts")
            val alertEvent = if (alerts != null && alerts.length() > 0) {
                alerts.optJSONObject(0)?.optString("event", "WEATHER ALERT")?.uppercase(Locale.US) ?: "WEATHER ALERT"
            } else ""

            val hourlyArr = w.optJSONArray("hourly") ?: JSONArray()
            val hourly = ArrayList<HourlyPt>(min(hourlyArr.length(), MAX_HOURLY))
            var precipAlert = ""
            for (i in 0 until min(hourlyArr.length(), MAX_HOURLY)) {
                val h = hourlyArr.optJSONObject(i) ?: continue
                val pt = HourlyPt(
                    label = h.optString("label", ""),
                    tempF = h.optDouble("temp_f", 0.0).roundToInt(),
                    precipProb = h.optInt("precip_prob", 0),
                )
                hourly.add(pt)
                if (precipAlert.isEmpty() && pt.precipProb >= 30) {
                    precipAlert = "${pt.precipProb}% PRECIP ${pt.label.uppercase(Locale.US)}"
                }
            }

            val extArr = w.optJSONArray("extended")
            val tomorrowObj = w.optJSONObject("tomorrow")
            val todayDay = if (tomorrowObj == null && extArr != null && extArr.length() > 0) {
                parseForecastDay(extArr.optJSONObject(0))
            } else null
            val tomorrowDay = if (tomorrowObj != null) {
                parseForecastDay(tomorrowObj)
            } else if (extArr != null && extArr.length() > 1) {
                parseForecastDay(extArr.optJSONObject(1))
            } else null

            weather = WeatherState(
                city = city,
                state = state,
                hasTemp = hasTemp,
                tempF = tempF,
                condition = cond,
                humidityPct = humidity,
                windMph = windMph,
                windDir = windDir,
                feelsLikeF = feelsLike,
                uvIndex = uv,
                windGustMph = gust,
                sunriseMin = srMin,
                sunsetMin = ssMin,
                hasSolar = hasSolar,
                aqi = aqi,
                aqiCategory = aqiCat,
                alertEvent = alertEvent,
                precipAlert = precipAlert,
                hourly = hourly,
                today = todayDay,
                tomorrow = tomorrowDay,
            )

            handler.post {
                staticKey = ""
                requestLayout()
                invalidate()
            }
        } catch (_: Exception) {
            // Keep prior weather state on parse error.
        }
    }

    private fun parseForecastDay(o: JSONObject?): ForecastDay? {
        if (o == null) return null
        return ForecastDay(
            day = o.optString("day", "").uppercase(Locale.US).take(3),
            condition = o.optString("condition", "").uppercase(Locale.US),
            highF = o.optDouble("high_f", 0.0).roundToInt(),
            lowF = o.optDouble("low_f", 0.0).roundToInt(),
        )
    }

    private fun computeCardHeight(w: WeatherState): Float {
        var y = CARD_PAD
        y += 54f // HH:MM:SS
        y += 28f // DAY
        y += 19f // Date
        if (w.city.isNotEmpty()) y += 14f
        y += 14f // gold divider (6 + 2 + 6)
        y += 66f // weather row (64 + 2)
        if (w.hourly.size >= 2) y += 54f // sparkline (2 + 52)
        y += 11f // thin divider (5 + 1 + 5)
        if (w.today != null) y += 32f
        if (w.tomorrow != null) y += 28f
        y += 13f // thin divider (6 + 1 + 6)
        y += 34f // moon row
        y += 20f // stats row 1
        if (showStatsRow2(w)) y += 16f
        if (w.hasSolar) y += 34f
        if (w.aqi > 0) y += 17f
        if (w.precipAlert.isNotEmpty()) y += 17f
        if (w.alertEvent.isNotEmpty()) y += 29f
        y += CARD_PAD
        return y
    }

    private fun showStatsRow2(w: WeatherState): Boolean {
        val feelsDiff = w.hasTemp && abs(w.feelsLikeF - w.tempF) >= 3
        val showUv = w.uvIndex >= 3.0f
        val showGust = w.windGustMph >= 15 && w.windGustMph > (w.windMph + 5)
        return feelsDiff || showUv || showGust
    }

    private fun computeScale(): Float {
        val dm = resources.displayMetrics
        val sx = dm.widthPixels / 1280f
        val sy = dm.heightPixels / 800f
        val s = min(sx, sy)
        return if (s > 0.1f) s else 1f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val s = computeScale()
        cardH = computeCardHeight(weather)
        val totalW = ceil(((CARD_W + GLOW_PAD * 2f) * s).toDouble()).toInt()
        val totalH = ceil(((cardH + GLOW_PAD * 2f) * s).toDouble()).toInt()
        setMeasuredDimension(totalW, totalH)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = computeScale()
        val w = weather
        val nowMs = System.currentTimeMillis()
        cal.timeInMillis = nowMs

        val dt = ((nowMs - lastAnimMs) / 1000.0).coerceIn(0.0, 0.25)
        lastAnimMs = nowMs
        pulsePhase = (pulsePhase + 0.8 * dt) % TWO_PI
        huePhase = (huePhase + 0.105 * dt) % TWO_PI
        shimmerPhase = (shimmerPhase + 0.524 * dt) % TWO_PI

        val pulse = sin(pulsePhase) * 0.15 + 1.0
        val hueSin = sin(huePhase)
        val pSin = sin(pulsePhase)
        val dow = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday..6=Saturday
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)
        val curMin = hour * 60 + minute
        val srMin = w.sunriseMin
        val ssMin = w.sunsetMin
        val isDay = curMin in srMin..ssMin

        val accent = getThemeColor(dow, hour, minute, second, 14)

        canvas.save()
        if (abs(s - 1f) > 0.002f) {
            canvas.scale(s, s)
        }

        val cw = (CARD_W + GLOW_PAD * 2f).toInt()
        val ch = ceil((cardH + GLOW_PAD * 2f).toDouble()).toInt()
        if (perim == null || abs(perimH - cardH) > 0.5f) {
            perim = buildPerimeter(GLOW_PAD + 2.5f, GLOW_PAD + 2.5f, CARD_W - 5f, cardH - 5f, 11.5f)
            perimH = cardH
        }
        val p = perim ?: run {
            canvas.restore()
            return
        }

        // Static layer cached once per minute (matches display.html clockStaticCanvas)
        val key = "${cw}x${ch}:$dow:$curMin:$srMin:$ssMin:$clockOpacity"
        if (key != staticKey || staticBmp == null || staticBmp?.width != cw || staticBmp?.height != ch) {
            staticKey = key
            rebuildStaticBitmap(cw, ch, dow, curMin, srMin, ssMin, accent, hueSin, pulse, p)
        }

        staticBmp?.let { bmp ->
            canvas.drawBitmap(bmp, 0f, 0f, bitmapPaint)
        }

        // Pulsing inner border
        val innerR = (Color.red(accent) * 0.7f + 40.8f).roundToInt().coerceIn(0, 255)
        val innerG = (Color.green(accent) * 0.5f + 51.0f).roundToInt().coerceIn(0, 255)
        val innerB = (Color.blue(accent) * 0.3f).roundToInt().coerceIn(0, 255)
        val innerA = (195.0 + 50.0 * pSin).roundToInt().coerceIn(130, 245)
        strokePaint.color = Color.argb(innerA, innerR, innerG, innerB)
        strokePaint.strokeWidth = 5f
        rectBuf.set(GLOW_PAD + 2.5f, GLOW_PAD + 2.5f, GLOW_PAD + CARD_W - 2.5f, GLOW_PAD + cardH - 2.5f)
        canvas.drawRoundRect(rectBuf, 11.5f, 11.5f, strokePaint)

        // Moving perimeter shimmer arc
        val shStart = ((shimmerPhase / TWO_PI) * p.total).toFloat()
        val shLen = p.total * 0.10f
        strokePerimSegment(canvas, p, shStart, shStart + shLen, withAlpha(accent, 50), 14f)
        val shBright = Color.rgb(
            min(Color.red(accent) + 70, 255),
            min(Color.green(accent) + 40, 255),
            min(Color.blue(accent) + 10, 255),
        )
        val shA = (170.0 + 40.0 * pSin).roundToInt().coerceIn(120, 210)
        strokePerimSegment(canvas, p, shStart, shStart + shLen, withAlpha(shBright, shA), 7f)

        // Orbiting sun/moon glow + proportional sprite (max side 32px)
        val dCur = (curMin / 1440.0f) * p.total
        perimeterPoint(p, dCur, ptBuf)
        val headRgb = if (isDay) Color.rgb(255, 195, 50) else Color.rgb(90, 120, 220)
        fillPaint.color = withAlpha(headRgb, 31)
        canvas.drawCircle(ptBuf[0], ptBuf[1], 30f, fillPaint)
        fillPaint.color = withAlpha(headRgb, 61)
        canvas.drawCircle(ptBuf[0], ptBuf[1], 22f, fillPaint)
        val orbitIcon = loadIcon(if (isDay) "Sunny.gif" else "Clear.gif")
        if (orbitIcon != null) {
            drawProportionalBitmap(canvas, orbitIcon, ptBuf[0], ptBuf[1], 32f)
        }

        // Foreground content
        drawContent(canvas, w, nowMs, dow, hour, minute, second, curMin, srMin, ssMin, !isDay, accent)

        canvas.restore()
    }

    private fun rebuildStaticBitmap(
        cw: Int,
        ch: Int,
        dow: Int,
        curMin: Int,
        srMin: Int,
        ssMin: Int,
        accent: Int,
        hueSin: Double,
        pulse: Double,
        p: Perimeter,
    ) {
        val old = staticBmp
        val bmp = if (old != null && old.width == cw && old.height == ch) {
            old.eraseColor(Color.TRANSPARENT)
            old
        } else {
            old?.recycle()
            Bitmap.createBitmap(cw, ch, Bitmap.Config.ARGB_8888)
        }
        staticBmp = bmp
        val sctx = Canvas(bmp)

        val fr = (((8.0 + 4.0 * hueSin).coerceIn(2.0, 16.0)) * pulse).roundToInt().coerceIn(0, 255)
        val fg = (((16.0 - 6.0 * hueSin).coerceIn(6.0, 28.0)) * pulse).roundToInt().coerceIn(0, 255)
        val fb = (((64.0 + 12.0 * hueSin).coerceIn(40.0, 80.0)) * pulse).roundToInt().coerceIn(0, 255)
        rectBuf.set(GLOW_PAD, GLOW_PAD, GLOW_PAD + CARD_W, GLOW_PAD + cardH)
        fillPaint.color = Color.argb(clockOpacity, fr, fg, fb)
        sctx.drawRoundRect(rectBuf, CORNER_R, CORNER_R, fillPaint)

        // Clipped day-of-week geometric pattern
        sctx.save()
        pathBuf.reset()
        pathBuf.addRoundRect(rectBuf, CORNER_R, CORNER_R, Path.Direction.CW)
        sctx.clipPath(pathBuf)
        sctx.translate(GLOW_PAD, GLOW_PAD)
        drawDayPattern(sctx, dow, CARD_W, cardH, accent, 20)
        sctx.restore()

        // Subtle outer glow
        strokePaint.color = withAlpha(accent, 45)
        strokePaint.strokeWidth = 14f
        rectBuf.set(GLOW_PAD + 7f, GLOW_PAD + 7f, GLOW_PAD + CARD_W - 7f, GLOW_PAD + cardH - 7f)
        sctx.drawRoundRect(rectBuf, 7f, 7f, strokePaint)

        // Background track ring
        strokePaint.color = Color.argb(28, 180, 180, 180)
        strokePaint.strokeWidth = 3f
        rectBuf.set(GLOW_PAD + 2.5f, GLOW_PAD + 2.5f, GLOW_PAD + CARD_W - 2.5f, GLOW_PAD + cardH - 2.5f)
        sctx.drawRoundRect(rectBuf, 11.5f, 11.5f, strokePaint)

        // 24-hour morning / day / night progress trail
        val minToLen = { m: Int -> (m / 1440.0f) * p.total }
        val dCurStatic = minToLen(curMin)
        if (curMin > 0) {
            val dMorningEnd = min(minToLen(srMin), dCurStatic)
            strokePerimSegment(sctx, p, 0f, dMorningEnd, Color.argb(41, 90, 120, 220), 16f)
            strokePerimSegment(sctx, p, 0f, dMorningEnd, Color.argb(179, 90, 120, 220), 7f)
        }
        if (curMin > srMin) {
            val dDayStart = minToLen(srMin)
            val dDayEnd = min(minToLen(ssMin), dCurStatic)
            strokePerimSegment(sctx, p, dDayStart, dDayEnd, Color.argb(51, 255, 195, 50), 16f)
            strokePerimSegment(sctx, p, dDayStart, dDayEnd, Color.argb(199, 255, 195, 50), 7f)
        }
        if (curMin > ssMin) {
            val dNightStart = minToLen(ssMin)
            strokePerimSegment(sctx, p, dNightStart, dCurStatic, Color.argb(41, 90, 120, 220), 16f)
            strokePerimSegment(sctx, p, dNightStart, dCurStatic, Color.argb(179, 90, 120, 220), 7f)
        }
    }

    private fun drawContent(
        canvas: Canvas,
        w: WeatherState,
        nowMs: Long,
        dow: Int,
        hour: Int,
        minute: Int,
        second: Int,
        curMin: Int,
        srMin: Int,
        ssMin: Int,
        isNight: Boolean,
        accent: Int,
    ) {
        val left = GLOW_PAD + CARD_PAD
        val right = GLOW_PAD + CARD_W - CARD_PAD
        val centerX = GLOW_PAD + CARD_W / 2f
        var y = GLOW_PAD + CARD_PAD

        // HH:MM:SS (shimmer-tinted)
        val timeStr = String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second)
        textPaint.typeface = tfBold
        textPaint.textSize = 54f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = applyShimmer(getThemeColor(dow, hour, minute, second, 0), nowMs)
        textPaint.setShadowLayer(6f, 0f, 2f, Color.argb(140, 0, 0, 0))
        canvas.drawText(timeStr, centerX, y + 46f, textPaint)
        y += 54f

        // DAY
        textPaint.textSize = 24f
        textPaint.color = brighten(getThemeColor(dow, hour, minute, second, 4), 1.1f)
        textPaint.setShadowLayer(4f, 0f, 1f, Color.argb(128, 0, 0, 0))
        canvas.drawText(DAY_NAMES[dow.coerceIn(0, 6)], centerX, y + 22f, textPaint)
        y += 28f

        // Date
        textPaint.typeface = tfNormal
        textPaint.textSize = 16f
        textPaint.clearShadowLayer()
        textPaint.color = getThemeColor(dow, hour, minute, second, 8)
        val dateStr = "${MONTH_NAMES[cal.get(Calendar.MONTH).coerceIn(0, 11)]} ${cal.get(Calendar.DAY_OF_MONTH)}, ${cal.get(Calendar.YEAR)}"
        canvas.drawText(dateStr, centerX, y + 14f, textPaint)
        y += 19f

        // Location
        if (w.city.isNotEmpty()) {
            val locStr = if (w.state.isNotEmpty()) "${w.city}, ${w.state}" else w.city
            textPaint.textSize = 11f
            textPaint.color = brighten(getThemeColor(dow, hour, minute, second, 12), 0.7f)
            canvas.drawText(locStr, centerX, y + 10f, textPaint)
            y += 14f
        }

        // Gold divider
        y += 6f
        drawGoldDivider(canvas, left, y, INNER_W, 2f)
        y += 8f

        // Weather icon + temp + condition
        val condIcon = loadIcon(conditionToIconName(w.condition, isNight))
        val tempStr = if (w.hasTemp) "${w.tempF}\u00b0" else "--\u00b0"
        val tempClr = if (w.hasTemp) tempToColor(w.tempF) else Color.WHITE
        val condStr = w.condition.uppercase(Locale.US)
        val iconSlot = 64f
        val gap = 10f
        textPaint.typeface = tfBold
        textPaint.textSize = 48f
        val tempW = textPaint.measureText(tempStr)
        textPaint.textSize = 14f
        val condMaxW = 148f
        val condEll = if (condStr.isNotEmpty()) {
            TextUtils.ellipsize(condStr, textPaint, condMaxW, TextUtils.TruncateAt.END).toString()
        } else ""
        val condW = if (condEll.isNotEmpty()) textPaint.measureText(condEll) else 0f
        val blockW = max(tempW, condW)
        val rowTotalW = iconSlot + gap + blockW
        val rowStartX = centerX - rowTotalW / 2f
        val rowCenterY = y + 32f
        if (condIcon != null) {
            drawProportionalBitmap(canvas, condIcon, rowStartX + iconSlot / 2f, rowCenterY, 64f)
        }
        val blockCenterX = rowStartX + iconSlot + gap + blockW / 2f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 48f
        textPaint.color = tempClr
        textPaint.setShadowLayer(6f, 0f, 2f, Color.argb(128, 0, 0, 0))
        canvas.drawText(tempStr, blockCenterX, y + 40f, textPaint)
        textPaint.clearShadowLayer()
        if (condEll.isNotEmpty()) {
            textPaint.textSize = 14f
            textPaint.color = getThemeColor(dow, hour, minute, second, 6)
            canvas.drawText(condEll, blockCenterX, y + 57f, textPaint)
        }
        y += 66f

        // Sparkline
        if (w.hourly.size >= 2) {
            y += 2f
            drawSparkline(canvas, left, y, INNER_W, 52f, w.hourly, accent)
            y += 52f
        }

        // Thin divider
        y += 5f
        drawGoldDivider(canvas, left, y, INNER_W, 1f)
        y += 6f

        // Today / Tomorrow forecast rows
        val c16 = getThemeColor(dow, hour, minute, second, 16)
        val c20 = getThemeColor(dow, hour, minute, second, 20)
        w.today?.let { d ->
            drawForecastRow(canvas, left, right, y, 28f, d, 13f, 28f, 12f, 14f, c20, c16, true)
            y += 32f
        }
        w.tomorrow?.let { d ->
            drawForecastRow(canvas, left, right, y, 24f, d, 12f, 24f, 11f, 12f, brighten(c20, 0.85f), brighten(c16, 0.85f), false)
            y += 28f
        }

        // Thin divider
        y += 6f
        drawGoldDivider(canvas, left, y, INNER_W, 1f)
        y += 7f

        // Moon row
        val moonName = moonPhaseName(nowMs)
        textPaint.typeface = tfNormal
        textPaint.textSize = 14f
        val moonTextW = textPaint.measureText(moonName)
        val moonGroupW = 28f + 6f + moonTextW
        val moonStartX = centerX - moonGroupW / 2f
        val moonIcon = loadIcon("Clear.gif")
        if (moonIcon != null) {
            drawProportionalBitmap(canvas, moonIcon, moonStartX + 14f, y + 16f, 28f)
        }
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = brighten(c16, 0.9f)
        canvas.drawText(moonName, moonStartX + 34f, y + 21f, textPaint)
        y += 34f

        // Stats row 1 (HUM / WIND)
        val c10 = getThemeColor(dow, hour, minute, second, 10)
        textPaint.typeface = tfNormal
        textPaint.textSize = 13f
        textPaint.color = c10
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("HUM ${w.humidityPct}%", left, y + 14f, textPaint)
        val windTxt = if (w.windDir.isNotEmpty()) "WIND ${w.windMph} MPH ${w.windDir}" else "WIND ${w.windMph} MPH"
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(windTxt, right, y + 14f, textPaint)
        y += 20f

        // Stats row 2 (FEELS / UV / GUST)
        if (showStatsRow2(w)) {
            val feelsDiff = w.hasTemp && abs(w.feelsLikeF - w.tempF) >= 3
            val showUv = w.uvIndex >= 3.0f
            val showGust = w.windGustMph >= 15 && w.windGustMph > (w.windMph + 5)
            textPaint.textSize = 12f
            if (feelsDiff) {
                textPaint.textAlign = Paint.Align.LEFT
                textPaint.color = tempToColor(w.feelsLikeF)
                canvas.drawText("FEELS ${w.feelsLikeF}\u00b0", left, y + 12f, textPaint)
            }
            if (showUv) {
                textPaint.textAlign = Paint.Align.CENTER
                textPaint.color = uvColor(w.uvIndex)
                canvas.drawText("UV ${floor(w.uvIndex).toInt()} ${uvLabel(w.uvIndex)}", centerX, y + 12f, textPaint)
            }
            if (showGust) {
                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.color = c10
                canvas.drawText("GUST ${w.windGustMph} MPH", right, y + 12f, textPaint)
            }
            y += 16f
        }

        // Solar arc
        if (w.hasSolar) {
            y += 2f
            drawSolarArc(canvas, left, y, INNER_W, 32f, srMin, ssMin, curMin)
            y += 32f
        }

        // AQI
        if (w.aqi > 0) {
            val (cat, clr) = aqiMeta(w.aqi)
            textPaint.typeface = tfNormal
            textPaint.textSize = 13f
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = clr
            val label = if (w.aqiCategory.isNotEmpty()) w.aqiCategory else cat
            canvas.drawText("AQI ${w.aqi} $label", centerX, y + 13f, textPaint)
            y += 17f
        }

        // Precip alert
        if (w.precipAlert.isNotEmpty()) {
            textPaint.typeface = tfBold
            textPaint.textSize = 13f
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = Color.rgb(118, 213, 255)
            canvas.drawText(w.precipAlert, centerX, y + 13f, textPaint)
            y += 17f
        }

        // Pulsing NWS alert badge
        if (w.alertEvent.isNotEmpty()) {
            y += 6f
            val pulseA = (0.65 + 0.35 * sin((nowMs / 1600.0) * TWO_PI)).toFloat()
            val badgeA = (pulseA * 255f).roundToInt().coerceIn(76, 255)
            rectBuf.set(left, y, right, y + 23f)
            fillPaint.color = Color.argb(badgeA, 204, 0, 0)
            canvas.drawRoundRect(rectBuf, 4f, 4f, fillPaint)
            textPaint.typeface = tfBold
            textPaint.textSize = 12f
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = Color.argb(badgeA, 255, 255, 255)
            val ell = TextUtils.ellipsize(w.alertEvent, textPaint, INNER_W - 12f, TextUtils.TruncateAt.END).toString()
            canvas.drawText(ell, centerX, y + 16f, textPaint)
        }
    }

    private fun drawForecastRow(
        canvas: Canvas,
        left: Float,
        right: Float,
        y: Float,
        h: Float,
        d: ForecastDay,
        labelSp: Float,
        iconMax: Float,
        condSp: Float,
        tempSp: Float,
        labelClr: Int,
        condClr: Int,
        boldTemps: Boolean,
    ) {
        val cy = y + h / 2f
        val baseline = cy + (condSp * 0.36f)

        textPaint.typeface = tfBold
        textPaint.textSize = labelSp
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = labelClr
        canvas.drawText(d.day, left, cy + labelSp * 0.36f, textPaint)

        val iconX = left + 44f
        val ic = loadIcon(conditionToIconName(d.condition, false))
        if (ic != null) {
            drawProportionalBitmap(canvas, ic, iconX + iconMax / 2f, cy, iconMax)
        }

        val tempsStr = "${d.highF}\u00b0 ${d.lowF}\u00b0"
        textPaint.typeface = if (boldTemps) tfBold else tfNormal
        textPaint.textSize = tempSp
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = tempToColor(d.highF)
        val tempsW = textPaint.measureText(tempsStr)
        canvas.drawText(tempsStr, right, cy + tempSp * 0.36f, textPaint)

        val condLeft = iconX + iconMax + 6f
        val condMaxW = (right - tempsW - 6f - condLeft).coerceAtLeast(10f)
        textPaint.typeface = tfNormal
        textPaint.textSize = condSp
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = condClr
        val condEll = TextUtils.ellipsize(d.condition, textPaint, condMaxW, TextUtils.TruncateAt.END).toString()
        canvas.drawText(condEll, condLeft, baseline, textPaint)
    }

    private fun drawGoldDivider(canvas: Canvas, x: Float, y: Float, w: Float, h: Float) {
        if (abs(lastDividerW - w) > 0.5f || dividerShader == null) {
            lastDividerW = w
            dividerShader = LinearGradient(
                0f, 0f, w, 0f,
                intArrayOf(
                    Color.argb(31, 255, 213, 79),
                    Color.argb(199, 255, 213, 79),
                    Color.argb(31, 255, 213, 79),
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.save()
        canvas.translate(x, y)
        fillPaint.shader = dividerShader
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null
        canvas.restore()
    }

    private fun drawSparkline(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        pts: List<HourlyPt>,
        accent: Int,
    ) {
        val n = pts.size
        if (n < 2) return
        var minT = Int.MAX_VALUE
        var maxT = Int.MIN_VALUE
        for (i in 0 until n) {
            val t = pts[i].tempF
            if (t < minT) minT = t
            if (t > maxT) maxT = t
        }
        val span = max(maxT - minT, 1).toFloat()
        val padX = 0.07f * w
        val topLabelsH = 0.24f * h
        val topY = topLabelsH + 0.08f * h
        val plotH = (h - topY) - 0.30f * h
        val stepX = (w - 2f * padX) / (n - 1).toFloat()
        val ix = { i: Int -> x + padX + i * stepX }
        val iy = { t: Int -> y + topY + (1f - (t - minT) / span) * plotH }

        // Precip bars (>=10%)
        val barW = 0.42f * stepX
        for (i in 0 until n) {
            val pr = pts[i].precipProb.coerceIn(0, 100)
            if (pr >= 10) {
                val bh = (pr * (plotH + 0.06f * h)) / 100f
                val bx = ix(i) - barW / 2f
                val by = y + topY + plotH - bh
                fillPaint.color = Color.argb((pr + 40).coerceIn(0, 255), 118, 213, 255)
                rectBuf.set(bx, by, bx + barW, by + bh + 0.02f * h)
                canvas.drawRoundRect(rectBuf, barW * 0.3f, barW * 0.3f, fillPaint)
            }
        }

        // Gradient temperature line
        pathBuf.reset()
        pathBuf.moveTo(ix(0), iy(pts[0].tempF))
        for (i in 1 until n) {
            pathBuf.lineTo(ix(i), iy(pts[i].tempF))
        }
        strokePaint.shader = LinearGradient(
            x + padX, 0f, x + w - padX, 0f,
            intArrayOf(withAlpha(accent, 70), withAlpha(accent, 200), withAlpha(accent, 70)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
        )
        strokePaint.strokeWidth = max(2f, 0.07f * h)
        canvas.drawPath(pathBuf, strokePaint)
        strokePaint.shader = null

        // Dots + temp labels + hour labels
        val dotR = 0.065f * h
        textPaint.textAlign = Paint.Align.CENTER
        for (i in 0 until n) {
            val px = ix(i)
            val py = iy(pts[i].tempF)
            fillPaint.color = withAlpha(accent, 200)
            canvas.drawCircle(px, py, dotR, fillPaint)

            textPaint.typeface = tfBold
            textPaint.textSize = h * 0.24f
            textPaint.color = Color.argb(173, 255, 255, 255)
            canvas.drawText("${pts[i].tempF}\u00b0", px, y + h - 0.04f * h, textPaint)

            var lbl = pts[i].label.replace(":00", "").replace(" ", "").uppercase(Locale.US)
            lbl = lbl.replace("AM", "A").replace("PM", "P")
            val pp = pts[i].precipProb
            textPaint.typeface = tfNormal
            textPaint.textSize = h * 0.19f
            textPaint.color = if (pp >= 30) Color.argb(217, 118, 213, 255) else Color.argb(133, 255, 255, 255)
            canvas.drawText(if (pp >= 30) "$lbl $pp%" else lbl, px, y + 0.85f * topLabelsH, textPaint)
        }
    }

    private fun drawSolarArc(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        srMin: Int,
        ssMin: Int,
        curMin: Int,
    ) {
        val pad = w * 0.02f
        val x1 = x + pad
        val x2 = x + w - pad
        val cy = y + h * 0.42f
        val trackW = h * 0.12f
        val frac = ((curMin - srMin).toFloat() / max(ssMin - srMin, 60).toFloat()).coerceIn(0f, 1f)
        val dotX = x1 + frac * (x2 - x1)
        val isDay = curMin in srMin..ssMin

        strokePaint.strokeWidth = trackW
        strokePaint.color = Color.argb(56, 100, 130, 200)
        canvas.drawLine(x1, cy, x2, cy, strokePaint)

        if (abs(lastSolarW - w) > 0.5f || solarShader == null) {
            lastSolarW = w
            solarShader = LinearGradient(
                0f, 0f, x2 - x1, 0f,
                intArrayOf(
                    Color.argb(77, 255, 130, 0),
                    Color.argb(115, 255, 220, 60),
                    Color.argb(140, 255, 245, 140),
                    Color.argb(115, 255, 220, 60),
                    Color.argb(77, 255, 100, 0),
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.save()
        canvas.translate(x1, 0f)
        strokePaint.shader = solarShader
        canvas.drawLine(0f, cy, x2 - x1, cy, strokePaint)
        strokePaint.shader = null
        canvas.restore()

        val r = 0.24f * h
        val dotRgb = if (isDay) Color.rgb(255, 228, 80) else Color.rgb(210, 230, 255)
        fillPaint.color = withAlpha(dotRgb, 31)
        canvas.drawCircle(dotX, cy, r * 2.4f, fillPaint)
        fillPaint.color = withAlpha(dotRgb, 64)
        canvas.drawCircle(dotX, cy, r * 1.55f, fillPaint)
        fillPaint.color = withAlpha(dotRgb, 235)
        canvas.drawCircle(dotX, cy, r, fillPaint)

        textPaint.typeface = tfNormal
        textPaint.textSize = h * 0.34f
        textPaint.color = Color.argb(173, 255, 200, 80)
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(formatShortMin(srMin), x1 + 2f, y + h - 1f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatShortMin(ssMin), x2 - 2f, y + h - 1f, textPaint)
    }

    private fun drawDayPattern(canvas: Canvas, dow: Int, w: Float, h: Float, rgb: Int, alpha: Int) {
        val color = withAlpha(rgb, alpha)
        strokePaint.color = color
        strokePaint.strokeWidth = 1.2f
        fillPaint.color = color
        pathBuf.reset()
        when (dow) {
            0 -> {
                var y = 0f
                while (y < h + 24f) {
                    val off = if (((y / 24f).toInt() % 2) == 0) 0f else 12f
                    var x = 0f
                    while (x < w + 24f) {
                        val cx = x + off
                        pathBuf.moveTo(cx, y - 12f)
                        pathBuf.lineTo(cx + 12f, y)
                        pathBuf.lineTo(cx, y + 12f)
                        pathBuf.lineTo(cx - 12f, y)
                        pathBuf.close()
                        x += 24f
                    }
                    y += 24f
                }
                canvas.drawPath(pathBuf, strokePaint)
            }
            1 -> {
                var y = 0f
                while (y < h + 32f) {
                    val i = (y / 16f).toInt()
                    val dy = if (i % 2 == 0) -8f else 8f
                    var x = 0f
                    while (x < w + 32f) {
                        pathBuf.moveTo(x, y); pathBuf.lineTo(x + 16f, y + dy)
                        pathBuf.moveTo(x, y); pathBuf.lineTo(x + 16f, y - dy)
                        x += 32f
                    }
                    y += 16f
                }
                canvas.drawPath(pathBuf, strokePaint)
            }
            2 -> {
                var d = 0f
                while (d < w + h) {
                    pathBuf.moveTo(d, 0f); pathBuf.lineTo(0f, d)
                    pathBuf.moveTo(w - d, 0f); pathBuf.lineTo(w, d)
                    d += 18f
                }
                canvas.drawPath(pathBuf, strokePaint)
            }
            3 -> {
                var i = 0
                var y = 0f
                while (y < h + 10f) {
                    val x0 = if (i % 2 == 0) 0f else 9f
                    var x = x0
                    while (x < w + 10f) {
                        pathBuf.addCircle(x, y, 6f, Path.Direction.CW)
                        x += 18f
                    }
                    i++
                    y += 16f
                }
                canvas.drawPath(pathBuf, strokePaint)
            }
            4 -> {
                var y = 0f
                while (y < h + 14f) {
                    var x = 0f
                    while (x < w + 14f) {
                        val m = (((x / 14f).toInt() + (y / 14f).toInt()) % 3)
                        if (m == 0) {
                            pathBuf.addRect(x, y, x + 7f, y + 7f, Path.Direction.CW)
                        } else if (m == 1) {
                            pathBuf.moveTo(x + 7f, y)
                            pathBuf.lineTo(x + 14f, y + 7f)
                            pathBuf.lineTo(x + 7f, y + 7f)
                            pathBuf.close()
                        }
                        x += 14f
                    }
                    y += 14f
                }
                canvas.drawPath(pathBuf, fillPaint)
            }
            5 -> {
                var y = 0f
                while (y < h + 20f) {
                    val i = (y / 20f).toInt()
                    var x = 0f
                    while (x < w + 20f) {
                        if (i % 2 == 0) {
                            pathBuf.moveTo(x, y + 5f); pathBuf.lineTo(x + 20f, y + 5f)
                            pathBuf.moveTo(x, y + 15f); pathBuf.lineTo(x + 20f, y + 15f)
                        } else {
                            pathBuf.moveTo(x + 5f, y); pathBuf.lineTo(x + 5f, y + 20f)
                            pathBuf.moveTo(x + 15f, y); pathBuf.lineTo(x + 15f, y + 20f)
                        }
                        x += 20f
                    }
                    y += 20f
                }
                canvas.drawPath(pathBuf, strokePaint)
            }
            else -> {
                var x = -h
                while (x < w + h) {
                    pathBuf.moveTo(x, 0f); pathBuf.lineTo(x + h, h)
                    x += 12f
                }
                canvas.drawPath(pathBuf, strokePaint)
            }
        }
    }

    private fun drawProportionalBitmap(canvas: Canvas, bmp: Bitmap, cx: Float, cy: Float, maxSize: Float) {
        val bw = bmp.width.toFloat()
        val bh = bmp.height.toFloat()
        if (bw <= 0f || bh <= 0f) return
        val sc = maxSize / max(bw, bh)
        val dw = bw * sc
        val dh = bh * sc
        rectBuf.set(cx - dw / 2f, cy - dh / 2f, cx + dw / 2f, cy + dh / 2f)
        canvas.drawBitmap(bmp, null, rectBuf, bitmapPaint)
    }

    private fun loadIcon(name: String): Bitmap? {
        iconCache[name]?.let { return it }
        val rel = "onthe8s/images/icons/current-conditions/$name"
        var bmp: Bitmap? = null
        val dir = assetsDir
        if (dir != null) {
            val f = File(dir, rel)
            if (f.isFile && f.canRead()) {
                bmp = try {
                    BitmapFactory.decodeFile(f.absolutePath)
                } catch (_: Exception) {
                    null
                }
            }
        }
        if (bmp == null) {
            bmp = try {
                context.assets.open(rel).use { BitmapFactory.decodeStream(it) }
            } catch (_: Exception) {
                null
            }
        }
        if (bmp != null) {
            iconCache[name] = bmp
        }
        return bmp
    }

    private fun buildPerimeter(x: Float, y: Float, w: Float, h: Float, rawR: Float): Perimeter {
        val r = rawR.coerceIn(2f, min(w / 2f, h / 2f))
        val arcLen = (PI * r / 2.0).toFloat()
        val segs = arrayOf(
            PerimSeg(true, x0 = x + w / 2f, y0 = y, x1 = x + w - r, y1 = y, len = w / 2f - r),
            PerimSeg(false, cx = x + w - r, cy = y + r, r = r, a0 = (-PI / 2.0).toFloat(), a1 = 0f, len = arcLen),
            PerimSeg(true, x0 = x + w, y0 = y + r, x1 = x + w, y1 = y + h - r, len = h - 2f * r),
            PerimSeg(false, cx = x + w - r, cy = y + h - r, r = r, a0 = 0f, a1 = (PI / 2.0).toFloat(), len = arcLen),
            PerimSeg(true, x0 = x + w - r, y0 = y + h, x1 = x + r, y1 = y + h, len = w - 2f * r),
            PerimSeg(false, cx = x + r, cy = y + h - r, r = r, a0 = (PI / 2.0).toFloat(), a1 = PI.toFloat(), len = arcLen),
            PerimSeg(true, x0 = x, y0 = y + h - r, x1 = x, y1 = y + r, len = h - 2f * r),
            PerimSeg(false, cx = x + r, cy = y + r, r = r, a0 = PI.toFloat(), a1 = (PI * 1.5).toFloat(), len = arcLen),
            PerimSeg(true, x0 = x + r, y0 = y, x1 = x + w / 2f, y1 = y, len = w / 2f - r),
        )
        var total = 0f
        for (sg in segs) {
            sg.s0 = total
            total += sg.len
            sg.s1 = total
        }
        return Perimeter(segs, total)
    }

    private fun perimeterPoint(perim: Perimeter, rawD: Float, out: FloatArray) {
        val total = perim.total
        val d = ((rawD % total) + total) % total
        val segs = perim.segs
        for (i in segs.indices) {
            val sg = segs[i]
            if (d <= sg.s1 || i == segs.lastIndex) {
                val t = if (sg.len > 0f) ((d - sg.s0) / sg.len).coerceIn(0f, 1f) else 0f
                if (sg.isLine) {
                    out[0] = sg.x0 + (sg.x1 - sg.x0) * t
                    out[1] = sg.y0 + (sg.y1 - sg.y0) * t
                } else {
                    val ang = sg.a0 + (sg.a1 - sg.a0) * t
                    out[0] = sg.cx + cos(ang) * sg.r
                    out[1] = sg.cy + sin(ang) * sg.r
                }
                return
            }
        }
        out[0] = 0f
        out[1] = 0f
    }

    private fun strokePerimSegment(canvas: Canvas, perim: Perimeter, d0: Float, d1: Float, color: Int, width: Float) {
        if (d1 <= d0) return
        val step = 6f
        pathBuf.reset()
        perimeterPoint(perim, d0, ptBuf)
        pathBuf.moveTo(ptBuf[0], ptBuf[1])
        var d = d0 + step
        while (d < d1) {
            perimeterPoint(perim, d, ptBuf)
            pathBuf.lineTo(ptBuf[0], ptBuf[1])
            d += step
        }
        perimeterPoint(perim, d1, ptBuf)
        pathBuf.lineTo(ptBuf[0], ptBuf[1])
        strokePaint.color = color
        strokePaint.strokeWidth = width
        canvas.drawPath(pathBuf, strokePaint)
    }

    private fun getThemeColor(dow: Int, hour: Int, minute: Int, second: Int, offsetHours: Int): Int {
        val arr = DAY_THEMES[dow.coerceIn(0, 6)]
        val h = (hour + offsetHours) % 24
        val c1 = arr[h]
        val c2 = arr[(h + 1) % 24]
        val f = (minute * 60 + second) / 3600f
        val r = (Color.red(c1) + (Color.red(c2) - Color.red(c1)) * f).roundToInt().coerceIn(0, 255)
        val g = (Color.green(c1) + (Color.green(c2) - Color.green(c1)) * f).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * f).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun applyShimmer(rgb: Int, timeMs: Long): Int {
        val s = (sin((timeMs / 500.0) * PI) * 0.03 + 1.0).toFloat()
        return brighten(rgb, s)
    }

    private fun brighten(rgb: Int, f: Float): Int {
        return Color.rgb(
            (Color.red(rgb) * f).roundToInt().coerceIn(0, 255),
            (Color.green(rgb) * f).roundToInt().coerceIn(0, 255),
            (Color.blue(rgb) * f).roundToInt().coerceIn(0, 255),
        )
    }

    private fun withAlpha(rgb: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(rgb), Color.green(rgb), Color.blue(rgb))
    }

    private fun tempToColor(t: Int): Int = when {
        t <= 0 -> Color.parseColor("#B0C4DE")
        t <= 10 -> Color.parseColor("#87CEEB")
        t <= 20 -> Color.parseColor("#ADD8E6")
        t <= 32 -> Color.parseColor("#B0E0E6")
        t <= 40 -> Color.parseColor("#AFEEEE")
        t <= 50 -> Color.parseColor("#7FDBCA")
        t <= 55 -> Color.parseColor("#90EE90")
        t <= 60 -> Color.parseColor("#98FB98")
        t <= 65 -> Color.parseColor("#C8E68C")
        t <= 70 -> Color.parseColor("#F0E68C")
        t <= 75 -> Color.parseColor("#FFE57F")
        t <= 80 -> Color.parseColor("#FFD54F")
        t <= 85 -> Color.parseColor("#FFBC40")
        t <= 90 -> Color.parseColor("#FFA040")
        t <= 95 -> Color.parseColor("#FF7043")
        t <= 100 -> Color.parseColor("#FF5252")
        t <= 110 -> Color.parseColor("#FF1744")
        else -> Color.parseColor("#D50000")
    }

    private fun uvLabel(u: Float): String = when {
        u < 3f -> "LOW"
        u < 6f -> "MOD"
        u < 8f -> "HIGH"
        u < 11f -> "V.HIGH"
        else -> "EXTREME"
    }

    private fun uvColor(u: Float): Int = when {
        u < 3f -> Color.parseColor("#66bb6a")
        u < 6f -> Color.parseColor("#ffee58")
        u < 8f -> Color.parseColor("#ffa726")
        u < 11f -> Color.parseColor("#ef5350")
        else -> Color.parseColor("#ab47bc")
    }

    private fun aqiMeta(v: Int): Pair<String, Int> = when {
        v <= 50 -> "Good" to Color.parseColor("#00E400")
        v <= 100 -> "Moderate" to Color.parseColor("#FFFF00")
        v <= 150 -> "USG" to Color.parseColor("#FF7E00")
        v <= 200 -> "Unhealthy" to Color.parseColor("#FF0000")
        v <= 300 -> "Very Unhealthy" to Color.parseColor("#8F3F97")
        else -> "Hazardous" to Color.parseColor("#7E0023")
    }

    private fun moonPhaseName(timeMs: Long): String {
        val days = (timeMs - MOON_EPOCH_MS) / 86400000.0
        val p = (((days % SYNODIC_DAYS) + SYNODIC_DAYS) % SYNODIC_DAYS) / SYNODIC_DAYS
        return when {
            p < 0.0335 || p >= 0.9665 -> "New Moon"
            p < 0.215 -> "Waxing Crescent"
            p < 0.285 -> "First Quarter"
            p < 0.465 -> "Waxing Gibbous"
            p < 0.535 -> "Full Moon"
            p < 0.715 -> "Waning Gibbous"
            p < 0.785 -> "Last Quarter"
            else -> "Waning Crescent"
        }
    }

    private fun formatShortMin(minutes: Int): String {
        val m = ((minutes % 1440) + 1440) % 1440
        val h24 = m / 60
        val mm = m % 60
        val h12 = if (h24 == 0) 12 else if (h24 > 12) h24 - 12 else h24
        val ap = if (h24 < 12) "A" else "P"
        return if (mm == 0) "$h12$ap" else String.format(Locale.US, "%d:%02d%s", h12, mm, ap)
    }

    private fun conditionToIconName(cond: String, isNight: Boolean): String {
        val s = cond.lowercase(Locale.US).trim()
        return when {
            s == "clear" || s == "fair" || s.contains("mainly clear") -> if (isNight) "Clear.gif" else "Sunny.gif"
            s.contains("mostly clear") || s.contains("mostly sunny") -> if (isNight) "Mostly-Clear.gif" else "Sunny.gif"
            s.contains("partly clear") || s.contains("partly sunny") -> if (isNight) "Partly-Clear.gif" else "Partly-Cloudy.gif"
            s.contains("thunder") && s.contains("snow") -> "ThunderSnow.gif"
            s.contains("scattered thunder") -> if (isNight) "Scattered-Thunderstorms-Night.gif" else "Scattered-Thunderstorms-Day.gif"
            s.contains("thunder") -> "Thunder.gif"
            s.contains("heavy snow") -> "Heavy-Snow.gif"
            s.contains("light snow") -> "Light-Snow.gif"
            s.contains("blowing snow") -> "Blowing-Snow.gif"
            s.contains("snow") && s.contains("sleet") -> "Snow-Sleet.gif"
            s.contains("snow") && s.contains("rain") -> "Rain-Snow.gif"
            s.contains("snow") -> "Light-Snow.gif"
            s.contains("freezing") && s.contains("sleet") -> "Freezing-Rain-Sleet.gif"
            s.contains("freezing") && s.contains("snow") -> "Freezing-Rain-Snow.gif"
            s.contains("freezing rain") -> "Freezing-Rain.gif"
            s.contains("wintry mix") -> "Wintry-Mix.gif"
            s.contains("ice") -> "Ice-Snow.gif"
            s.contains("sleet") -> "Sleet.gif"
            s.contains("rain") && s.contains("sleet") -> "Rain-Sleet.gif"
            s.contains("shower") -> "Shower.gif"
            s.contains("rain") -> "Rain.gif"
            s.contains("fog") || s.contains("mist") || s.contains("haze") -> "Fog.gif"
            s.contains("smoke") -> "Smoke.gif"
            s.contains("wind") -> "Windy.gif"
            s.contains("mostly cloudy") -> "Mostly-Cloudy.gif"
            s.contains("partly cloudy") -> "Partly-Cloudy.gif"
            s.contains("cloudy") || s.contains("overcast") -> "Cloudy.gif"
            else -> if (isNight) "Clear.gif" else "Sunny.gif"
        }
    }
}
