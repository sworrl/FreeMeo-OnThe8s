package com.falcontechnix.freemeolink

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.google.android.material.button.MaterialButton
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream

/**
 * Generates and shares a QR code + link setup kit for family/friends:
 * - Pair Frame QR (freemeo://pair?id=...&code=...&ip=...&port=8088&fid=...)
 * - Download App QR (https://github.com/sworrl/frameo-mod/releases/latest)
 * - Rendered PNG invite card shared via FileProvider + text link set
 */
object ShareKitDialog {
    private const val COLOR_BG = 0xFF0A1420.toInt()
    private const val COLOR_PANEL = 0xFF0F1D2E.toInt()
    private const val COLOR_BORDER = 0xFF28405C.toInt()
    private const val COLOR_GOLD = 0xFFE8C14E.toInt()
    private const val COLOR_GREEN = 0xFF70D58A.toInt()
    private const val COLOR_RED = 0xFFFF8A80.toInt()
    private const val COLOR_TEXT = 0xFFE8F0F8.toInt()
    private const val COLOR_MUTED = 0xFF8AA1B8.toInt()

    fun buildPairUri(link: FramePairLink): String {
        return "freemeo://pair?id=${link.pairingId}&code=${link.pairingCode}&ip=${link.host}&port=${link.port}&fid=${link.frameId}"
    }

    fun buildInviteText(
        frameName: String,
        host: String,
        port: Int,
        pairLink: FramePairLink?,
        githubUrl: String = FrameoConverter.GITHUB_RELEASES_URL,
    ): String {
        val sb = StringBuilder()
        sb.append("Your $frameName frame is ready for FreeMeo: OnThe8s.\n\n")
        sb.append("Step 1 - Download the FreeMeo phone app:\n")
        sb.append(githubUrl).append("\n\n")
        if (pairLink != null) {
            sb.append("Step 2 - Tap to link your phone to this frame:\n")
            sb.append(buildPairUri(pairLink)).append("\n\n")
            sb.append("Manual Link (if needed):\n")
            sb.append("Frame IP: ").append(pairLink.host).append(':').append(pairLink.port).append('\n')
            sb.append("Pair Code: ").append(pairLink.pairingCode)
        } else {
            sb.append("Step 2 - Open FreeMeo and connect to:\n")
            sb.append("Frame IP: ").append(host).append(':').append(port)
        }
        return sb.toString()
    }

    fun encodeQrBitmap(content: String, sizePx: Int = 720): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w) {
                pixels[rowOff + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
            }
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp
    }

    fun renderInviteCardPng(
        context: Context,
        frameName: String,
        modeLabel: String,
        qrContent: String,
        subtitle: String,
        code: String?,
        host: String,
        port: Int,
        githubUrl: String = FrameoConverter.GITHUB_RELEASES_URL,
    ): File {
        val width = 1080
        val height = 1360
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(COLOR_BG)

        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PANEL }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val cardRect = RectF(48f, 48f, width - 48f, height - 48f)
        canvas.drawRoundRect(cardRect, 36f, 36f, panelPaint)
        canvas.drawRoundRect(cardRect, 36f, 36f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GOLD
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 27f
            textAlign = Paint.Align.CENTER
        }
        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GOLD
            textSize = 62f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("FreeMeo: OnThe8s", width / 2f, 140f, titlePaint)
        canvas.drawText(frameName.take(30), width / 2f, 198f, subPaint)
        canvas.drawText(modeLabel, width / 2f, 248f, mutedPaint)

        val qrSize = 680
        val qrLeft = (width - qrSize) / 2f
        val qrTop = 290f
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(qrLeft - 24f, qrTop - 24f, qrLeft + qrSize + 24f, qrTop + qrSize + 24f), 24f, 24f, whitePaint)
        val qrBmp = encodeQrBitmap(qrContent, qrSize)
        canvas.drawBitmap(qrBmp, qrLeft, qrTop, null)
        qrBmp.recycle()

        var textY = qrTop + qrSize + 92f
        if (!code.isNullOrBlank()) {
            canvas.drawText("CODE: $code", width / 2f, textY, codePaint)
            textY += 54f
        }
        canvas.drawText(subtitle, width / 2f, textY, subPaint)
        textY += 46f
        canvas.drawText("Frame: $host:$port", width / 2f, textY, mutedPaint)
        textY += 44f
        canvas.drawText(githubUrl, width / 2f, textY, mutedPaint)

        val dir = File(context.cacheDir, "share_kit").apply { mkdirs() }
        val outFile = File(dir, "freemeo_invite.png")
        FileOutputStream(outFile).use { fos ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
        }
        bmp.recycle()
        return outFile
    }

    fun show(
        activity: AppCompatActivity,
        host: String,
        port: Int,
        frameName: String,
        initialLink: FramePairLink? = null,
        onStatus: ((String, Int) -> Unit)? = null,
    ) {
        fun dp(v: Int): Int = (v * activity.resources.displayMetrics.density).toInt()

        var activeLink: FramePairLink? = initialLink
        var showAppQr = false

        val scroll = ScrollView(activity).apply {
            setBackgroundColor(COLOR_BG)
        }
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(18), dp(20), dp(16))
        }
        scroll.addView(root)

        val modeText = TextView(activity).apply {
            setTextColor(COLOR_MUTED)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(10))
        }
        root.addView(modeText)

        val qrImage = ImageView(activity).apply {
            val side = dp(240)
            layoutParams = LinearLayout.LayoutParams(side, side)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(14).toFloat()
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        root.addView(qrImage)

        val codeChip = TextView(activity).apply {
            setTextColor(COLOR_GOLD)
            textSize = 24f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(10), dp(16), dp(4))
        }
        root.addView(codeChip)

        val detailText = TextView(activity).apply {
            setTextColor(COLOR_TEXT)
            textSize = 12f
            gravity = Gravity.CENTER
            ellipsize = TextUtils.TruncateAt.MIDDLE
            setPadding(0, dp(4), 0, dp(10))
        }
        root.addView(detailText)

        val toggleRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(8) }
        }
        val pairTabBtn = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Pair Frame QR"
            isAllCaps = false
            cornerRadius = dp(10)
            strokeColor = ColorStateList.valueOf(COLOR_BORDER)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(4) }
        }
        val appTabBtn = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Download App QR"
            isAllCaps = false
            cornerRadius = dp(10)
            strokeColor = ColorStateList.valueOf(COLOR_BORDER)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(4) }
        }
        toggleRow.addView(pairTabBtn)
        toggleRow.addView(appTabBtn)
        root.addView(toggleRow)

        val shareBtn = MaterialButton(activity).apply {
            text = "Share QR + Links"
            isAllCaps = false
            setTextColor(0xFF08111D.toInt())
            backgroundTintList = ColorStateList.valueOf(COLOR_GOLD)
            cornerRadius = dp(12)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46),
            ).apply { bottomMargin = dp(6) }
        }
        root.addView(shareBtn)

        val bottomRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
        }
        val copyBtn = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Copy Link Set"
            isAllCaps = false
            setTextColor(COLOR_TEXT)
            strokeColor = ColorStateList.valueOf(COLOR_BORDER)
            cornerRadius = dp(10)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(4) }
        }
        val refreshBtn = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Refresh Code"
            isAllCaps = false
            setTextColor(COLOR_TEXT)
            strokeColor = ColorStateList.valueOf(COLOR_BORDER)
            cornerRadius = dp(10)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(4) }
        }
        bottomRow.addView(copyBtn)
        bottomRow.addView(refreshBtn)
        root.addView(bottomRow)

        fun renderCurrent() {
            val effectiveHost = activeLink?.host ?: host
            val effectivePort = activeLink?.port ?: port
            pairTabBtn.setTextColor(if (!showAppQr) COLOR_GOLD else COLOR_MUTED)
            appTabBtn.setTextColor(if (showAppQr) COLOR_GOLD else COLOR_MUTED)

            val qrContent = if (showAppQr || activeLink == null) {
                FrameoConverter.GITHUB_RELEASES_URL
            } else {
                buildPairUri(activeLink!!)
            }

            if (showAppQr) {
                modeText.text = "Scan to download the FreeMeo phone app from GitHub"
                codeChip.text = "GitHub Release"
                codeChip.setTextColor(COLOR_GREEN)
                detailText.text = FrameoConverter.GITHUB_RELEASES_URL
            } else if (activeLink != null) {
                modeText.text = "Scan in FreeMeo (or Android camera) to link this frame"
                codeChip.text = activeLink!!.pairingCode
                codeChip.setTextColor(COLOR_GOLD)
                detailText.text = "$effectiveHost:$effectivePort\n${FrameoConverter.GITHUB_RELEASES_URL}"
            } else {
                modeText.text = "Waiting for live pairing code (showing GitHub app download QR)"
                codeChip.text = "------"
                codeChip.setTextColor(COLOR_MUTED)
                detailText.text = "$effectiveHost:$effectivePort\n${FrameoConverter.GITHUB_RELEASES_URL}"
            }

            runCatching {
                qrImage.setImageBitmap(encodeQrBitmap(qrContent, 640))
            }
        }

        fun fetchFreshCode() {
            modeText.text = "Requesting fresh pairing code from $host:$port..."
            Thread {
                val res = runCatching { PairingClient.requestPairing(host, port) }
                activity.runOnUiThread {
                    val link = res.getOrNull()
                    if (link != null) {
                        activeLink = link
                        showAppQr = false
                        onStatus?.invoke("Ready to share QR + links for $frameName.", COLOR_GREEN)
                    } else {
                        onStatus?.invoke("Could not start pairing on $host:$port: ${res.exceptionOrNull()?.message}", COLOR_RED)
                    }
                    renderCurrent()
                }
            }.start()
        }

        pairTabBtn.setOnClickListener {
            showAppQr = false
            renderCurrent()
        }
        appTabBtn.setOnClickListener {
            showAppQr = true
            renderCurrent()
        }
        refreshBtn.setOnClickListener {
            fetchFreshCode()
        }
        copyBtn.setOnClickListener {
            val invite = buildInviteText(frameName, host, port, activeLink)
            val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("FreeMeo Setup Links", invite))
            onStatus?.invoke("Setup links copied to clipboard.", COLOR_GREEN)
        }
        shareBtn.setOnClickListener {
            val linkSnapshot = activeLink
            val appMode = showAppQr
            val qrContent = if (appMode || linkSnapshot == null) {
                FrameoConverter.GITHUB_RELEASES_URL
            } else {
                buildPairUri(linkSnapshot)
            }
            val modeLabel = if (appMode || linkSnapshot == null) {
                "Scan to download the FreeMeo phone app"
            } else {
                "Scan to pair your phone with this frame"
            }
            val subtitle = if (appMode || linkSnapshot == null) {
                "Step 1: Install FreeMeo from GitHub"
            } else {
                "Step 2: Link your phone to $frameName"
            }
            Thread {
                try {
                    val cardFile = renderInviteCardPng(
                        context = activity,
                        frameName = frameName,
                        modeLabel = modeLabel,
                        qrContent = qrContent,
                        subtitle = subtitle,
                        code = if (appMode) null else linkSnapshot?.pairingCode,
                        host = linkSnapshot?.host ?: host,
                        port = linkSnapshot?.port ?: port,
                    )
                    val uri = FileProvider.getUriForFile(
                        activity,
                        "${activity.packageName}.fileprovider",
                        cardFile,
                    )
                    val invite = buildInviteText(frameName, host, port, linkSnapshot)
                    activity.runOnUiThread {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_TEXT, invite)
                            putExtra(Intent.EXTRA_SUBJECT, "FreeMeo Setup for $frameName")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        activity.startActivity(Intent.createChooser(intent, "Share FreeMeo Setup Kit"))
                    }
                } catch (e: Exception) {
                    activity.runOnUiThread {
                        onStatus?.invoke("Share failed: ${e.message}", COLOR_RED)
                    }
                }
            }.start()
        }

        val dialog = AlertDialog.Builder(activity)
            .setTitle("Share $frameName")
            .setView(scroll)
            .setNegativeButton("Close", null)
            .create()

        dialog.show()
        renderCurrent()
        if (activeLink == null) {
            fetchFreshCode()
        }
    }
}
