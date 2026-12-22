package com.falcontechnix.freemeolink

import android.content.ContentResolver
import android.graphics.Typeface
import android.net.Uri
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AlertDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator

/**
 * Deploy tab: one-tap WiFi ADB Frameo-to-FreeMeo converter, QR/Link Share Kit,
 * APK install, boot animation, WiFi ADB, Frameo sandbox, shell console, and guide.
 */
class DeployTabController(
    private val activity: MainActivity,
    private val getActiveFrame: () -> FrameProfile?,
    private val setStatus: (String, Int) -> Unit, // text, color
    private val pickApkLauncher: ActivityResultLauncher<Array<String>>,
    private val pickBootAnimLauncher: ActivityResultLauncher<Array<String>>,
    private val onFrameConverted: (ConversionResult) -> Unit = {},
    private val onShareFrame: (FrameProfile) -> Unit = {},
) {
    companion object {
        private const val COLOR_GOLD = 0xFFE8C14E.toInt()
        private const val COLOR_GREEN = 0xFF70D58A.toInt()
        private const val COLOR_RED = 0xFFFF8A80.toInt()
        private const val COLOR_MUTED = 0xFF5A7089.toInt()
        private const val COLOR_LABEL = 0xFF8FA4BC.toInt()
        private const val COLOR_TEXT = 0xFFC9D8E8.toInt()
        private const val COLOR_HEADER = 0xFF4A6580.toInt()
        private const val COLOR_CARD = 0xFF0A1420.toInt()
        private const val COLOR_CARD_BORDER = 0xFF152233.toInt()
        private const val COLOR_INPUT_BG = 0xFF070F1A.toInt()
        private const val COLOR_BG = 0xFF060E18.toInt()
    }

    private lateinit var container: LinearLayout

    // Shell console state
    private val shellHistory = mutableListOf<String>()
    private var shellOutput: TextView? = null
    private var shellInput: EditText? = null
    @Volatile private var shellBusy = false
    private var rootMode = true

    // APK install state
    private var pendingApkUri: Uri? = null
    private var apkFilenameText: TextView? = null
    private var apkProgressBar: LinearProgressIndicator? = null
    private var apkStatusText: TextView? = null

    // Boot animation state
    private var pendingBootAnimUri: Uri? = null
    private var bootAnimFilenameText: TextView? = null

    // Frameo WiFi ADB Converter state
    private var discoveredAdbDevices: List<DiscoveredAdbDevice> = emptyList()
    private var adbListContainer: LinearLayout? = null
    private var adbScanStatusText: TextView? = null
    private var adbManualIpInput: EditText? = null
    private var convertProgressCard: MaterialCardView? = null
    private var convertProgressBar: LinearProgressIndicator? = null
    private var convertStepText: TextView? = null
    private var convertLogText: TextView? = null
    private var payloadSource: ApkPayloadSource = ApkPayloadSource.BUNDLED
    private var blankCleanCheck: CheckBox? = null
    private var setLauncherCheck: CheckBox? = null
    @Volatile private var adbScanning = false
    @Volatile private var converting = false

    fun bind(container: LinearLayout) {
        this.container = container
        if (!FrameoConverter.hasBundledPayload(activity)) {
            payloadSource = ApkPayloadSource.GITHUB_LATEST
        }
        refresh()
    }

    fun refresh() {
        container.removeAllViews()
        // Converter is ALWAYS available at the top, even with zero saved frames.
        buildFrameoConverterSection()
        container.addView(spacer(12))

        val frame = getActiveFrame()
        if (frame == null) {
            container.addView(emptyState("Scan above to convert a Frameo frame, or select a saved frame in the Frames tab."))
            container.addView(spacer(10))
            buildJailbreakGuide()
            return
        }

        // Probe frame in background
        container.addView(sectionHeader("ACTIVE FRAME"))
        val statusText = mutableText("Checking ${frame.name}...")
        container.addView(statusText)

        Thread {
            val status = FrameApiClient.fetchStatus(frame)
            val sysInfo = FrameApiClient.fetchSystemInfo(frame)
            activity.runOnUiThread {
                if (status != null) {
                    statusText.text = buildString {
                        append("${frame.name} is online")
                        status.version?.let { append(" · OT8 v$it") }
                        sysInfo?.optString("model")?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                        sysInfo?.optString("androidVersion")?.takeIf { it.isNotBlank() }?.let { append(" · Android $it") }
                    }
                    statusText.setTextColor(COLOR_GREEN)
                    buildDeploySections(frame)
                } else {
                    statusText.text = "${frame.name} is offline. Cannot deploy."
                    statusText.setTextColor(COLOR_RED)
                    container.addView(spacer(20))
                    buildJailbreakGuide()
                }
            }
        }.start()
    }

    private fun buildFrameoConverterSection() {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("CONVERT FRAMEO FRAME (WIFI ADB)"))
        content.addView(
            mutableText(
                "Find beta/ADB-enabled Frameo frames on WiFi (port 5555), flash a clean " +
                    "FreeMeo: OnThe8s build, auto-play & convert their existing Frameo photos to WebP, " +
                    "and share a QR + GitHub link kit.",
            ),
        )

        val scanRow = buttonRow()
        scanRow.addView(goldButton("Scan WiFi for ADB Frames") { scanAdbFrames() })
        content.addView(scanRow)

        val manualRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(4))
        }
        adbManualIpInput = EditText(activity).apply {
            hint = "Frame IP (optional, e.g. 192.168.1.42)"
            setHintTextColor(COLOR_MUTED)
            setTextColor(COLOR_TEXT)
            textSize = 13f
            setBackgroundColor(COLOR_INPUT_BG)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            setSingleLine()
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f).apply {
                marginEnd = dp(6)
            }
        }
        manualRow.addView(adbManualIpInput)
        manualRow.addView(outlinedButton("Probe IP") { probeManualAdbIp() })
        content.addView(manualRow)

        // Payload selector row
        val hasBundled = FrameoConverter.hasBundledPayload(activity)
        val bundledSizeMb = if (hasBundled) FrameoConverter.bundledPayloadSizeBytes(activity) / 1024 / 1024 else 0L
        val payloadLabel = mutableText(describePayloadSource(hasBundled, bundledSizeMb))
        payloadLabel.setTextColor(COLOR_LABEL)
        content.addView(payloadLabel)

        val srcRow = buttonRow()
        if (hasBundled) {
            srcRow.addView(outlinedButton("Bundled") {
                payloadSource = ApkPayloadSource.BUNDLED
                payloadLabel.text = describePayloadSource(true, bundledSizeMb)
            })
        }
        srcRow.addView(outlinedButton("GitHub Latest") {
            payloadSource = ApkPayloadSource.GITHUB_LATEST
            payloadLabel.text = describePayloadSource(hasBundled, bundledSizeMb)
        })
        srcRow.addView(outlinedButton("Pick APK") {
            payloadSource = ApkPayloadSource.CUSTOM_URI
            pickApkLauncher.launch(arrayOf("application/vnd.android.package-archive"))
            payloadLabel.text = describePayloadSource(hasBundled, bundledSizeMb)
        })
        content.addView(srcRow)

        blankCleanCheck = CheckBox(activity).apply {
            text = "Blank clean setup (no personal keys/pairings; auto-detects city)"
            isChecked = true
            setTextColor(COLOR_TEXT)
            textSize = 12f
        }
        setLauncherCheck = CheckBox(activity).apply {
            text = "Make FreeMeo default launcher (keeps Frameo photos intact)"
            isChecked = true
            setTextColor(COLOR_TEXT)
            textSize = 12f
        }
        content.addView(blankCleanCheck)
        content.addView(setLauncherCheck)

        adbScanStatusText = mutableText("Ready to scan your WiFi subnet.").also { content.addView(it) }
        adbListContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(adbListContainer)
        renderDiscoveredAdbDevices()

        // Conversion progress card (hidden until active)
        convertProgressCard = MaterialCardView(activity).apply {
            radius = dp(12).toFloat()
            strokeWidth = dp(1)
            strokeColor = COLOR_GOLD
            setCardBackgroundColor(COLOR_INPUT_BG)
            cardElevation = 0f
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(8) }
        }
        val progInner = cardContent()
        convertStepText = TextView(activity).apply {
            setTextColor(COLOR_GOLD)
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
        }
        convertProgressBar = LinearProgressIndicator(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(6); bottomMargin = dp(6) }
            max = 100
            setIndicatorColor(COLOR_GOLD)
            trackColor = COLOR_CARD_BORDER
        }
        convertLogText = TextView(activity).apply {
            setTextColor(COLOR_LABEL)
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
        }
        progInner.addView(convertStepText)
        progInner.addView(convertProgressBar)
        progInner.addView(convertLogText)
        convertProgressCard?.addView(progInner)
        content.addView(convertProgressCard)

        container.addView(card)
    }

    private fun describePayloadSource(hasBundled: Boolean, bundledSizeMb: Long): String {
        return when (payloadSource) {
            ApkPayloadSource.BUNDLED ->
                if (hasBundled) "Payload: Bundled clean FreeMeo-OnThe8s APK (${bundledSizeMb}MB, works offline)"
                else "Payload: No bundled APK found - switch to GitHub Latest or Pick APK"
            ApkPayloadSource.GITHUB_LATEST ->
                "Payload: Download latest release APK from github.com/sworrl/FreeMeo-OnThe8s"
            ApkPayloadSource.CUSTOM_URI -> {
                val uri = pendingApkUri
                if (uri != null) "Payload: Custom APK (${resolveFilename(uri) ?: "selected"})"
                else "Payload: Custom APK (tap Pick APK to choose)"
            }
        }
    }

    private fun scanAdbFrames() {
        if (adbScanning || converting) return
        adbScanning = true
        adbScanStatusText?.text = "Scanning WiFi subnet for ADB frames (port 5555)..."
        adbScanStatusText?.setTextColor(COLOR_GOLD)

        val extra = adbManualIpInput?.text?.toString()?.trim()?.takeIf { it.isNotBlank() }?.let { listOf(it) } ?: emptyList()
        Thread {
            val found = FrameoAdbScanner.scanSubnet(activity, extraHosts = extra) { done, total ->
                activity.runOnUiThread {
                    adbScanStatusText?.text = "Scanning WiFi... $done / $total"
                }
            }
            activity.runOnUiThread {
                adbScanning = false
                discoveredAdbDevices = found
                adbScanStatusText?.text = if (found.isEmpty()) {
                    "No ADB-enabled frames found on port 5555. Confirm Frameo beta/ADB mode is enabled on the frame."
                } else {
                    "Found ${found.size} ADB device(s) on WiFi."
                }
                adbScanStatusText?.setTextColor(if (found.isEmpty()) COLOR_MUTED else COLOR_GREEN)
                renderDiscoveredAdbDevices()
            }
        }.start()
    }

    private fun probeManualAdbIp() {
        if (adbScanning || converting) return
        val raw = adbManualIpInput?.text?.toString()?.trim().orEmpty()
        val host = raw.removePrefix("http://").removePrefix("https://").substringBefore(":").trim()
        if (host.isBlank()) {
            adbScanStatusText?.text = "Enter a frame IP first."
            adbScanStatusText?.setTextColor(COLOR_RED)
            return
        }
        adbScanning = true
        adbScanStatusText?.text = "Probing $host:5555..."
        adbScanStatusText?.setTextColor(COLOR_GOLD)
        Thread {
            val dev = FrameoAdbScanner.probeHost(activity, host, 5555)
            activity.runOnUiThread {
                adbScanning = false
                discoveredAdbDevices = (listOf(dev) + discoveredAdbDevices.filterNot { it.host == dev.host })
                adbScanStatusText?.text = "Probed $host (${dev.model})."
                adbScanStatusText?.setTextColor(COLOR_GREEN)
                renderDiscoveredAdbDevices()
            }
        }.start()
    }

    private fun renderDiscoveredAdbDevices() {
        val list = adbListContainer ?: return
        list.removeAllViews()
        for (dev in discoveredAdbDevices) {
            val itemCard = MaterialCardView(activity).apply {
                radius = dp(12).toFloat()
                strokeWidth = dp(1)
                strokeColor = if (dev.alreadyFreemeo) COLOR_GREEN else COLOR_CARD_BORDER
                setCardBackgroundColor(COLOR_INPUT_BG)
                cardElevation = 0f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { topMargin = dp(6) }
            }
            val inner = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }
            val title = TextView(activity).apply {
                text = buildString {
                    append(dev.model)
                    if (dev.alreadyFreemeo) append(" · FreeMeo")
                    else if (dev.isFrameo) append(" · Frameo")
                }
                setTextColor(if (dev.alreadyFreemeo) COLOR_GREEN else COLOR_TEXT)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
            }
            val meta = TextView(activity).apply {
                text = buildString {
                    append("${dev.host}:${dev.port}")
                    if (dev.androidVersion.isNotBlank()) append(" · Android ${dev.androidVersion}")
                    if (dev.existingFrameoPhotos > 0) append(" · ${dev.existingFrameoPhotos} Frameo photos")
                    if (dev.requiresAuthPrompt) append(" · Tap Allow on frame")
                    dev.freemeoVersion?.let { append(" · v$it") }
                }
                setTextColor(COLOR_MUTED)
                textSize = 11f
            }
            inner.addView(title)
            inner.addView(meta)

            val row = buttonRow()
            if (dev.alreadyFreemeo) {
                row.addView(goldButton("Share QR + Links") {
                    ShareKitDialog.show(activity, dev.host, 8088, dev.model) { msg, color ->
                        setStatus(msg, color)
                    }
                })
                row.addView(outlinedButton("Re-Flash Clean") {
                    confirmAndConvert(dev)
                })
            } else {
                row.addView(goldButton("Convert to FreeMeo") {
                    confirmAndConvert(dev)
                })
            }
            inner.addView(row)
            itemCard.addView(inner)
            list.addView(itemCard)
        }
    }

    private fun confirmAndConvert(dev: DiscoveredAdbDevice) {
        if (converting) return
        val blank = blankCleanCheck?.isChecked != false
        val setHome = setLauncherCheck?.isChecked != false

        val dialogBody = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(4))
        }
        val nameLabel = TextView(activity).apply {
            text = "Frame Name"
            setTextColor(COLOR_LABEL)
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
        }
        val nameInput = EditText(activity).apply {
            hint = "e.g. Mom & Dad's Frame, Living Room"
            setText(dev.model.takeIf { it.isNotBlank() && !it.startsWith("ADB Device") } ?: "FreeMeo Frame")
            setHintTextColor(COLOR_MUTED)
            setTextColor(COLOR_TEXT)
            textSize = 14f
            setSingleLine()
            setBackgroundColor(COLOR_INPUT_BG)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(4); bottomMargin = dp(12) }
        }
        val ownerLabel = TextView(activity).apply {
            text = "Ownership & Permissions"
            setTextColor(COLOR_LABEL)
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
        }
        val ownerGroup = RadioGroup(activity).apply {
            orientation = RadioGroup.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(4); bottomMargin = dp(8) }
        }
        val rbMine = RadioButton(activity).apply {
            id = View.generateViewId()
            text = "My Frame (save to phone, link, send photos)"
            setTextColor(COLOR_TEXT)
            textSize = 13f
        }
        val rbFamily = RadioButton(activity).apply {
            id = View.generateViewId()
            text = "Family (save to phone, link, send photos)"
            setTextColor(COLOR_TEXT)
            textSize = 13f
        }
        val rbFriend = RadioButton(activity).apply {
            id = View.generateViewId()
            text = "Friend Handoff (flash + QR/link kit only; do NOT link or send my photos)"
            setTextColor(COLOR_GOLD)
            textSize = 13f
        }
        ownerGroup.addView(rbMine)
        ownerGroup.addView(rbFamily)
        ownerGroup.addView(rbFriend)
        ownerGroup.check(if (dev.alreadyFreemeo) rbMine.id else rbFamily.id)

        val summary = TextView(activity).apply {
            text = buildString {
                append("Target: ${dev.host}:${dev.port}\n")
                if (blank) append("- Blank setup (no personal API keys or pairings)\n")
                if (setHome) append("- Sets FreeMeo as default home launcher\n")
                append("- Keeps existing Frameo photos safe & converts to WebP\n")
                append("If the frame shows an Allow Debugging prompt, tap Allow.")
            }
            setTextColor(COLOR_MUTED)
            textSize = 11f
        }
        dialogBody.addView(nameLabel)
        dialogBody.addView(nameInput)
        dialogBody.addView(ownerLabel)
        dialogBody.addView(ownerGroup)
        dialogBody.addView(summary)

        AlertDialog.Builder(activity)
            .setTitle("Deploy to ${dev.host}")
            .setView(dialogBody)
            .setPositiveButton("Convert Now") { _, _ ->
                val chosenName = nameInput.text?.toString()?.trim().orEmpty().ifBlank { "FreeMeo Frame" }
                val ownership = when (ownerGroup.checkedRadioButtonId) {
                    rbFriend.id -> FrameOwnership.FRIEND
                    rbFamily.id -> FrameOwnership.FAMILY
                    else -> FrameOwnership.MINE
                }
                runConversion(dev, chosenName, ownership, blank, setHome)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun runConversion(
        dev: DiscoveredAdbDevice,
        desiredName: String,
        ownership: FrameOwnership,
        blankClean: Boolean,
        setHome: Boolean,
    ) {
        if (converting) return
        converting = true
        convertProgressCard?.visibility = View.VISIBLE
        convertProgressBar?.progress = 2
        convertStepText?.text = "Starting $desiredName (${ownership.label}) on ${dev.host}..."
        convertStepText?.setTextColor(COLOR_GOLD)
        convertLogText?.text = ""

        val src = payloadSource
        val customUri = pendingApkUri

        Thread {
            val result = FrameoConverter.convertFrame(
                context = activity,
                host = dev.host,
                adbPort = dev.port,
                payloadSource = src,
                customApkUri = customUri,
                desiredFrameName = desiredName,
                ownership = ownership,
                blankCleanSetup = blankClean,
                setDefaultLauncher = setHome,
            ) { pct, step, detail ->
                activity.runOnUiThread {
                    convertProgressBar?.progress = pct
                    convertStepText?.text = "$step ($pct%)"
                    convertLogText?.append("[$pct%] $step: $detail\n")
                }
            }
            activity.runOnUiThread {
                converting = false
                if (result.success) {
                    convertProgressBar?.progress = 100
                    convertStepText?.text = "Converted ${result.frameName}! ${result.photoCount} photo(s) ready."
                    convertStepText?.setTextColor(COLOR_GREEN)
                    val note = if (!result.ownership.autoSaveOnDeploy) {
                        "Converted ${result.frameName} (Friend Handoff - not saved to your phone)."
                    } else {
                        "Converted ${result.frameName} (${result.ownership.label})."
                    }
                    setStatus(note, COLOR_GREEN)
                    onFrameConverted(result)
                    ShareKitDialog.show(
                        activity = activity,
                        host = result.host,
                        port = result.port,
                        frameName = result.frameName,
                        initialLink = result.pairLink,
                        onStatus = setStatus,
                    )
                } else {
                    convertStepText?.text = "Conversion failed: ${result.error}"
                    convertStepText?.setTextColor(COLOR_RED)
                    setStatus("Convert failed: ${result.error}", COLOR_RED)
                }
            }
        }.start()
    }

    private fun buildDeploySections(frame: FrameProfile) {
        container.addView(spacer(12))
        buildShareKitSection(frame)
        container.addView(spacer(10))
        buildApkInstallSection(frame)
        container.addView(spacer(10))
        buildBootAnimSection(frame)
        container.addView(spacer(10))
        buildAdbWifiSection(frame)
        container.addView(spacer(10))
        buildFrameoSection(frame)
        container.addView(spacer(10))
        buildShellConsole(frame)
        container.addView(spacer(10))
        buildJailbreakGuide()
    }

    private fun buildShareKitSection(frame: FrameProfile) {
        val card = card()
        val content = cardContent()
        card.addView(content)
        content.addView(sectionHeader("SHARE FRAME SETUP"))
        content.addView(mutableText("Send a QR code + GitHub download link + pairing code to family/friends for ${frame.name}."))
        val btnRow = buttonRow()
        btnRow.addView(goldButton("Share QR + Links") { onShareFrame(frame) })
        content.addView(btnRow)
        container.addView(card)
    }

    // ── APK Install ────────────────────────────────────────────────

    private fun buildApkInstallSection(frame: FrameProfile) {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("INSTALL APK"))
        content.addView(mutableText("Push any APK to ${frame.name} over HTTP"))

        apkFilenameText = mutableText("No file selected").also { content.addView(it) }

        val btnRow = buttonRow()
        btnRow.addView(outlinedButton("Choose APK") { pickApkLauncher.launch(arrayOf("application/vnd.android.package-archive")) })
        btnRow.addView(goldButton("Upload & Install") { uploadApk(frame) })
        content.addView(btnRow)

        apkProgressBar = LinearProgressIndicator(activity).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            visibility = View.GONE
            setIndicatorColor(COLOR_GOLD)
            trackColor = COLOR_CARD_BORDER
        }
        content.addView(apkProgressBar)
        apkStatusText = mutableText("").also { it.visibility = View.GONE; content.addView(it) }

        container.addView(card)
    }

    fun onApkFilePicked(uri: Uri) {
        pendingApkUri = uri
        val name = resolveFilename(uri) ?: "Unknown APK"
        val size = resolveFileSize(uri)
        apkFilenameText?.text = if (size > 0) "$name (${size / 1024 / 1024}MB)" else name
        apkFilenameText?.setTextColor(COLOR_GOLD)
    }

    private fun uploadApk(frame: FrameProfile) {
        val uri = pendingApkUri ?: run {
            apkStatusText?.text = "Choose an APK first"
            apkStatusText?.setTextColor(COLOR_RED)
            apkStatusText?.visibility = View.VISIBLE
            return
        }
        apkProgressBar?.visibility = View.VISIBLE
        apkProgressBar?.max = 100
        apkProgressBar?.progress = 0
        apkStatusText?.text = "Uploading..."
        apkStatusText?.setTextColor(COLOR_LABEL)
        apkStatusText?.visibility = View.VISIBLE

        Thread {
            val result = FrameApiClient.uploadApk(
                contentResolver = activity.contentResolver,
                uri = uri,
                target = frame,
            ) { sent, total ->
                val pct = if (total > 0) (sent * 100 / total).toInt() else 0
                activity.runOnUiThread {
                    apkProgressBar?.progress = pct
                    apkStatusText?.text = "Uploading... ${sent / 1024 / 1024}MB / ${total / 1024 / 1024}MB"
                }
            }
            activity.runOnUiThread {
                apkProgressBar?.visibility = View.GONE
                if (result.success) {
                    apkStatusText?.text = "Installed: ${result.message}"
                    apkStatusText?.setTextColor(COLOR_GREEN)
                } else {
                    apkStatusText?.text = "Failed: ${result.error}"
                    apkStatusText?.setTextColor(COLOR_RED)
                }
            }
        }.start()
    }

    // ── Boot Animation ─────────────────────────────────────────────

    private fun buildBootAnimSection(frame: FrameProfile) {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("BOOT ANIMATION"))
        content.addView(mutableText("Replace the frame's boot animation"))

        bootAnimFilenameText = mutableText("No file selected").also { content.addView(it) }

        val btnRow = buttonRow()
        btnRow.addView(outlinedButton("Choose ZIP") { pickBootAnimLauncher.launch(arrayOf("application/zip", "application/octet-stream")) })
        btnRow.addView(goldButton("Push to Frame") { pushBootAnimation(frame) })
        content.addView(btnRow)

        container.addView(card)
    }

    fun onBootAnimFilePicked(uri: Uri) {
        pendingBootAnimUri = uri
        bootAnimFilenameText?.text = resolveFilename(uri) ?: "bootanimation.zip"
        bootAnimFilenameText?.setTextColor(COLOR_GOLD)
    }

    private fun pushBootAnimation(frame: FrameProfile) {
        val uri = pendingBootAnimUri ?: return
        setStatus("Pushing boot animation...", COLOR_GOLD)
        Thread {
            // Upload to temp via the photo upload endpoint (reuse existing infra)
            val tmpPath = "/data/local/tmp/bootanimation.zip"
            // Stream to frame via shell + base64 would be too slow for large files
            // Instead use the install endpoint concept but with shell commands
            val steps = listOf(
                "mount -o remount,rw /system" to "Remounting /system",
                "cp $tmpPath /system/media/bootanimation.zip" to "Copying animation",
                "chmod 644 /system/media/bootanimation.zip" to "Setting permissions",
                "mount -o remount,ro /system" to "Remounting read-only",
            )
            // First push the file
            val pushResult = FrameApiClient.upload(
                contentResolver = activity.contentResolver, uri = uri, target = frame,
            )
            if (!pushResult.success) {
                activity.runOnUiThread { setStatus("Upload failed: ${pushResult.error}", COLOR_RED) }
                return@Thread
            }
            // Rename the uploaded file to the tmp path
            FrameApiClient.executeShell(frame, "mv /sdcard/Android/data/com.onthe8s/files/photos/${pushResult.filename} $tmpPath")

            var allOk = true
            for ((cmd, desc) in steps) {
                activity.runOnUiThread { setStatus(desc, COLOR_GOLD) }
                val r = FrameApiClient.executeShell(frame, cmd)
                if (r.exitCode != 0) {
                    activity.runOnUiThread { setStatus("$desc failed: ${r.stderr}", COLOR_RED) }
                    allOk = false
                    break
                }
            }
            FrameApiClient.executeShell(frame, "rm -f $tmpPath")
            if (allOk) {
                activity.runOnUiThread { setStatus("Boot animation updated. Reboot to see it.", COLOR_GREEN) }
            }
        }.start()
    }

    // ── WiFi ADB ───────────────────────────────────────────────────

    private fun buildAdbWifiSection(frame: FrameProfile) {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("WIFI ADB"))
        val statusLabel = mutableText("Checking...")
        content.addView(statusLabel)

        val btnRow = buttonRow()
        val enableBtn = outlinedButton("Enable") {}
        val disableBtn = outlinedButton("Disable") {}
        btnRow.addView(enableBtn)
        btnRow.addView(disableBtn)
        content.addView(btnRow)

        // Fetch current state
        Thread {
            val info = FrameApiClient.fetchAndroidSettings(frame)
            val adbOn = info?.optBoolean("wifi_adb_enabled", false) == true
            activity.runOnUiThread {
                statusLabel.text = if (adbOn) "WiFi ADB: Enabled (port 5555)" else "WiFi ADB: Disabled"
                statusLabel.setTextColor(if (adbOn) COLOR_GREEN else COLOR_MUTED)
                enableBtn.setOnClickListener { toggleAdb(frame, true, statusLabel) }
                disableBtn.setOnClickListener { toggleAdb(frame, false, statusLabel) }
            }
        }.start()

        container.addView(card)
    }

    private fun toggleAdb(frame: FrameProfile, enable: Boolean, label: TextView) {
        Thread {
            val r = FrameApiClient.toggleAdbWifi(frame, enable)
            activity.runOnUiThread {
                if (r.success) {
                    label.text = if (enable) "WiFi ADB: Enabled (port 5555)" else "WiFi ADB: Disabled"
                    label.setTextColor(if (enable) COLOR_GREEN else COLOR_MUTED)
                } else {
                    label.text = "Failed: ${r.error}"
                    label.setTextColor(COLOR_RED)
                }
            }
        }.start()
    }

    // ── Frameo Sandbox ─────────────────────────────────────────────

    private fun buildFrameoSection(frame: FrameProfile) {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("FRAMEO APP"))
        val statusLabel = mutableText("Checking Frameo status...")
        content.addView(statusLabel)

        val btnRow = buttonRow()
        val enableBtn = outlinedButton("Enable") { frameoAction(frame, "enable", statusLabel) }
        val disableBtn = outlinedButton("Disable") { frameoAction(frame, "disable", statusLabel) }
        val sandboxBtn = outlinedButton("Sandbox") { frameoAction(frame, "sandbox", statusLabel) }
        btnRow.addView(enableBtn)
        btnRow.addView(disableBtn)
        btnRow.addView(sandboxBtn)
        content.addView(btnRow)

        Thread {
            val fs = FrameApiClient.fetchFrameoStatus(frame)
            activity.runOnUiThread {
                if (fs != null) {
                    statusLabel.text = buildString {
                        append(if (fs.installed) "Installed" else "Not installed")
                        fs.version?.let { append(" · v$it") }
                        append(if (fs.enabled) " · Enabled" else " · Disabled")
                        if (fs.sandboxActive) append(" · Sandbox active")
                        if (fs.photoCount > 0) append(" · ${fs.photoCount} photos")
                    }
                    statusLabel.setTextColor(if (fs.enabled) COLOR_GREEN else COLOR_MUTED)
                } else {
                    statusLabel.text = "Could not fetch Frameo status"
                    statusLabel.setTextColor(COLOR_RED)
                }
            }
        }.start()

        container.addView(card)
    }

    private fun frameoAction(frame: FrameProfile, action: String, label: TextView) {
        Thread {
            val r = when (action) {
                "enable" -> FrameApiClient.frameoEnable(frame)
                "disable" -> FrameApiClient.frameoDisable(frame)
                "sandbox" -> FrameApiClient.postAction(frame, "/api/frameo/open")
                else -> return@Thread
            }
            activity.runOnUiThread {
                label.text = if (r.success) r.message ?: "Done" else "Failed: ${r.error}"
                label.setTextColor(if (r.success) COLOR_GREEN else COLOR_RED)
            }
        }.start()
    }

    // ── Shell Console ──────────────────────────────────────────────

    private fun buildShellConsole(frame: FrameProfile) {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("SHELL CONSOLE"))

        shellInput = EditText(activity).apply {
            hint = "Enter command..."
            setHintTextColor(COLOR_MUTED)
            setTextColor(COLOR_TEXT)
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setBackgroundColor(COLOR_INPUT_BG)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setSingleLine()
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        }
        content.addView(shellInput)

        val ctrlRow = buttonRow()
        ctrlRow.addView(goldButton("Run") { runShellCommand(frame) })
        val rootBtn = outlinedButton(if (rootMode) "Root: ON" else "Root: OFF") {}
        rootBtn.setOnClickListener {
            rootMode = !rootMode
            rootBtn.text = if (rootMode) "Root: ON" else "Root: OFF"
        }
        ctrlRow.addView(rootBtn)
        ctrlRow.addView(outlinedButton("History") { showHistory() })
        ctrlRow.addView(outlinedButton("Clear") { shellOutput?.text = "" })
        content.addView(ctrlRow)

        // Output area — scrollable, monospace, dark
        val outputScroll = ScrollView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(250)
            )
            setBackgroundColor(COLOR_INPUT_BG)
        }
        shellOutput = TextView(activity).apply {
            setTextColor(COLOR_TEXT)
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setPadding(dp(10), dp(8), dp(10), dp(8))
            setTextIsSelectable(true)
        }
        outputScroll.addView(shellOutput)
        content.addView(outputScroll)

        container.addView(card)
    }

    private fun runShellCommand(frame: FrameProfile) {
        if (shellBusy) return
        val cmd = shellInput?.text?.toString()?.trim() ?: return
        if (cmd.isEmpty()) return
        shellBusy = true
        shellHistory.add(cmd)
        if (shellHistory.size > 30) shellHistory.removeAt(0)

        appendOutput("\$ $cmd\n")

        Thread {
            val result = FrameApiClient.executeShell(frame, cmd, rootMode)
            activity.runOnUiThread {
                shellBusy = false
                if (result.stdout.isNotEmpty()) appendOutput(result.stdout + "\n")
                if (result.stderr.isNotEmpty()) appendOutput("ERR: ${result.stderr}\n")
                if (result.exitCode != 0) appendOutput("[exit ${result.exitCode}]\n")
                shellInput?.setText("")
            }
        }.start()
    }

    private fun appendOutput(text: String) {
        shellOutput?.append(text)
        // Auto-scroll to bottom
        (shellOutput?.parent as? ScrollView)?.post {
            (shellOutput?.parent as? ScrollView)?.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun showHistory() {
        if (shellHistory.isEmpty()) return
        AlertDialog.Builder(activity)
            .setTitle("Command History")
            .setItems(shellHistory.reversed().toTypedArray()) { _, which ->
                shellInput?.setText(shellHistory.reversed()[which])
            }
            .setNegativeButton("Close", null)
            .show()
    }

    // ── Jailbreak Guide ────────────────────────────────────────────

    private fun buildJailbreakGuide() {
        val card = card()
        val content = cardContent()
        card.addView(content)

        content.addView(sectionHeader("FREEMEO JAILBREAK"))
        content.addView(mutableText("For frames NOT yet running On the 8's"))

        val guideText = TextView(activity).apply {
            text = """
Step 1: Connect the frame to your computer via USB

Step 2: Install ADB and platform-tools on your computer
  - Linux: sudo apt install android-tools-adb
  - Mac: brew install android-platform-tools
  - Windows: download from developer.android.com

Step 3: Enable USB debugging on the frame
  - Tap Settings > About > Build Number 7 times
  - Go to Developer Options > Enable USB Debugging

Step 4: Run the FreeMeo jailbreak script
  $ cd frameo_mod/jailbreak
  $ python3 frameo_jailbreak.py

  This will:
  - Back up the boot partition
  - Patch it to enable root ADB + WiFi ADB
  - Flash the patched boot image
  - Install the On the 8's app

Step 5: After reboot, the frame connects to WiFi ADB
  automatically. Use this app to manage it going forward.

For Mask ROM recovery (bricked frames):
  - Hold the reset button while plugging in USB
  - Use rkdeveloptool to flash boot_jailbroken.img
  $ rkdeveloptool db rk3126_loader.bin
  $ rkdeveloptool wl 0x8000 boot_jailbroken.img
  $ rkdeveloptool rd
            """.trimIndent()
            setTextColor(COLOR_MUTED)
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setPadding(0, dp(8), 0, dp(8))
            visibility = View.GONE
        }
        content.addView(guideText)

        content.addView(outlinedButton("Show Jailbreak Guide") {
            guideText.visibility = if (guideText.visibility == View.GONE) View.VISIBLE else View.GONE
            (it as? MaterialButton)?.text = if (guideText.visibility == View.VISIBLE) "Hide Guide" else "Show Jailbreak Guide"
        })

        container.addView(card)
    }

    // ── UI Helpers ─────────────────────────────────────────────────

    private fun sectionHeader(text: String): TextView {
        return TextView(activity).apply {
            this.text = text
            setTextColor(COLOR_HEADER)
            textSize = 11f
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.15f
            setPadding(0, 0, 0, dp(4))
        }
    }

    private fun mutableText(text: String): TextView {
        return TextView(activity).apply {
            this.text = text
            setTextColor(COLOR_MUTED)
            textSize = 12f
            setPadding(0, dp(2), 0, dp(6))
        }
    }

    private fun emptyState(text: String): TextView {
        return TextView(activity).apply {
            this.text = text
            setTextColor(COLOR_MUTED)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(40), dp(20), dp(40))
        }
    }

    private fun card(): MaterialCardView {
        return MaterialCardView(activity).apply {
            radius = dp(20).toFloat()
            strokeWidth = dp(1)
            strokeColor = COLOR_CARD_BORDER
            setCardBackgroundColor(COLOR_CARD)
            cardElevation = 0f
        }
    }

    private fun cardContent(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
    }

    private fun buttonRow(): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(4))
        }
    }

    private fun outlinedButton(text: String, onClick: (View) -> Unit): MaterialButton {
        return MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            this.text = text
            isAllCaps = false
            setTextColor(COLOR_LABEL)
            cornerRadius = dp(12)
            strokeWidth = dp(1)
            strokeColor = android.content.res.ColorStateList.valueOf(COLOR_CARD_BORDER)
            minimumHeight = dp(40)
            minimumWidth = 0
            setPadding(dp(10), 0, dp(10), 0)
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            lp.marginEnd = dp(4)
            layoutParams = lp
            setOnClickListener(onClick)
        }
    }

    private fun goldButton(text: String, onClick: (View) -> Unit): MaterialButton {
        return MaterialButton(activity).apply {
            this.text = text
            isAllCaps = false
            setTextColor(0xFF08111D.toInt())
            setBackgroundColor(COLOR_GOLD)
            cornerRadius = dp(12)
            minimumHeight = dp(40)
            minimumWidth = 0
            setPadding(dp(10), 0, dp(10), 0)
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            lp.marginEnd = dp(4)
            layoutParams = lp
            setOnClickListener(onClick)
        }
    }

    private fun spacer(heightDp: Int): View {
        return View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp))
        }
    }

    private fun resolveFilename(uri: Uri): String? {
        return try {
            activity.contentResolver.query(uri, arrayOf(android.provider.MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        } catch (_: Exception) { null }
    }

    private fun resolveFileSize(uri: Uri): Long {
        return try {
            activity.contentResolver.query(uri, arrayOf(android.provider.MediaStore.MediaColumns.SIZE), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getLong(0) else -1L } ?: -1L
        } catch (_: Exception) { -1L }
    }

    private fun dp(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()
}
