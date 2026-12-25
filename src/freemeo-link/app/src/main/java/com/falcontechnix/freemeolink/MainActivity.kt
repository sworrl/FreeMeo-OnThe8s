package com.falcontechnix.freemeolink

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONObject
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class MainActivity : AppCompatActivity() {

    companion object {
        private const val DEFAULT_PORT = 8088
        private const val CHIP_BG_IDLE = 0xFF1C2735.toInt()
        private const val CHIP_BG_OK = 0xFF214532.toInt()
        private const val CHIP_BG_WARN = 0xFF5A4215.toInt()
        private const val CHIP_BG_ERROR = 0xFF5A2020.toInt()
        private const val CHIP_TEXT = 0xFFE7EEF7.toInt()
        private const val CARD_BG = 0xFF122033.toInt()
        private const val CARD_BG_MUTED = 0xFF0F1A29.toInt()
        private const val CARD_BORDER = 0xFF2E4460.toInt()
        private const val CARD_BORDER_ACTIVE = 0xFFE8C14E.toInt()
        private const val ACTION_ROW_GAP_DP = 10
    }

    private lateinit var rootView: View
    private lateinit var topBar: View
    private lateinit var scrollContent: View
    private lateinit var viewFlipper: android.widget.ViewFlipper
    private lateinit var bottomNav: com.google.android.material.bottomnavigation.BottomNavigationView
    private lateinit var falconChip: TextView
    private lateinit var activeFrameChip: TextView
    private lateinit var falconStatusText: TextView
    private lateinit var networkStatusText: TextView
    private lateinit var identityStatusText: TextView
    private lateinit var selectedFrameSummary: TextView
    private lateinit var pairingStatusText: TextView
    private lateinit var manualHintText: TextView
    private lateinit var savedFramesHint: TextView
    private lateinit var discoveryStatusText: TextView
    private lateinit var statusText: TextView
    private lateinit var inputFrameNameLayout: TextInputLayout
    private lateinit var inputFrameHostLayout: TextInputLayout
    private lateinit var inputFramePortLayout: TextInputLayout
    private lateinit var inputFrameName: TextInputEditText
    private lateinit var inputFrameHost: TextInputEditText
    private lateinit var inputFramePort: TextInputEditText
    private lateinit var buttonPickPhotos: MaterialButton
    private lateinit var buttonActiveControls: MaterialButton
    private lateinit var buttonRefreshFrames: MaterialButton
    private lateinit var buttonPairFrame: MaterialButton
    private lateinit var buttonPairCode: MaterialButton
    private lateinit var buttonPairClipboard: MaterialButton
    private lateinit var buttonCheckFalcon: MaterialButton
    private lateinit var buttonScanNetwork: MaterialButton
    private lateinit var buttonSaveFrame: MaterialButton
    private lateinit var buttonCancelEdit: MaterialButton
    private lateinit var buttonShowIdentity: MaterialButton
    private lateinit var buttonShowHelp: MaterialButton
    private lateinit var buttonPhotoGallery: MaterialButton
    private lateinit var buttonFrameSettings: MaterialButton
    private lateinit var buttonLiveView: MaterialButton
    private lateinit var buttonSystemControls: MaterialButton
    private lateinit var savedFramesContainer: LinearLayout
    private lateinit var discoveredFramesContainer: LinearLayout
    private lateinit var transferCard: com.google.android.material.card.MaterialCardView
    private lateinit var transferTitle: TextView
    private lateinit var transferElapsed: TextView
    private lateinit var transferBar: com.google.android.material.progressindicator.LinearProgressIndicator
    private lateinit var transferFraction: TextView
    private lateinit var transferSentTv: TextView
    private lateinit var transferFailedTv: TextView
    private lateinit var transferSkippedTv: TextView
    private lateinit var transferEta: TextView
    private lateinit var transferCurrent: TextView
    private lateinit var transferCancelBtn: MaterialButton
    private lateinit var dashboardScroll: ScrollView

    private var transferStartMs = 0L
    private var transferLastCurrent = 0
    private var transferLastTotal = 0
    private val tickHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val tickRunnable = object : Runnable {
        override fun run() {
            if (sending) {
                updateTransferTick()
                tickHandler.postDelayed(this, 1000)
            }
        }
    }
    // Dashboard views
    private lateinit var dashFrameName: TextView
    private lateinit var dashFrameSubtitle: TextView
    private lateinit var dashWeatherRow: View
    private lateinit var dashTemp: TextView
    private lateinit var dashCondition: TextView
    private lateinit var dashLocation: TextView
    private lateinit var dashStatusRow: LinearLayout
    private lateinit var dashHwCard: View
    private lateinit var dashHwGrid: LinearLayout
    private lateinit var dashQuickSettingsCard: View
    private lateinit var dashQuickSettingsGrid: LinearLayout

    private lateinit var frameLibrary: FrameLibrary
    private lateinit var falconRegistrationManager: FalconRegistrationManager

    private var pendingShareUris: List<Uri> = emptyList()
    private var editingFrameId: String? = null
    private lateinit var deployContainer: LinearLayout
    private lateinit var deployTab: DeployTabController
    private lateinit var libraryContainer: LinearLayout
    private lateinit var libraryTab: FrameLibraryController

    @Volatile private var sending = false
    @Volatile private var scanning = false
    @Volatile private var pairingInProgress = false

    private val transferReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context, intent: Intent) {
            val sent      = intent.getIntExtra(PhotoTransferService.EXTRA_SENT, 0)
            val failed    = intent.getIntExtra(PhotoTransferService.EXTRA_FAILED, 0)
            val skipped   = intent.getIntExtra(PhotoTransferService.EXTRA_SKIPPED, 0)
            val total     = intent.getIntExtra(PhotoTransferService.EXTRA_TOTAL, 0)
            val current   = intent.getIntExtra(PhotoTransferService.EXTRA_CURRENT, 0)
            val startMs   = intent.getLongExtra(PhotoTransferService.EXTRA_START_TIME_MS, 0L)
            val photoName = intent.getStringExtra(PhotoTransferService.EXTRA_CURRENT_NAME) ?: ""
            val bytesSent  = intent.getLongExtra(PhotoTransferService.EXTRA_BYTES_SENT, 0L)
            val bytesTotal = intent.getLongExtra(PhotoTransferService.EXTRA_BYTES_TOTAL, 0L)
            when (intent.action) {
                PhotoTransferService.BROADCAST_PROGRESS -> {
                    if (transferStartMs == 0L && startMs > 0) {
                        transferStartMs = startMs
                        tickHandler.post(tickRunnable)
                    }
                    transferLastCurrent = current + 1
                    transferLastTotal   = total
                    // `current` photos are done; add the in-flight photo's byte fraction on top
                    // so the bar advances smoothly instead of jumping once per file.
                    val fileFraction = if (bytesTotal > 0) bytesSent.toDouble() / bytesTotal else 0.0
                    val pct = if (total > 0) {
                        (((current + fileFraction) / total) * 100).toInt().coerceIn(0, 100)
                    } else 0
                    transferBar.max      = 100
                    transferBar.progress = pct
                    transferFraction.text = "${current + 1} / $total  ($pct%)"
                    transferSentTv.text    = "✓ $sent sent"
                    transferFailedTv.text  = "✗ $failed failed"
                    transferFailedTv.setTextColor(if (failed > 0) 0xFFCF6679.toInt() else 0xFF4A6580.toInt())
                    transferSkippedTv.text = "↩ $skipped skipped"
                    transferCurrent.text = when {
                        photoName.isBlank() -> ""
                        bytesTotal > 0 -> "→ $photoName   ${fmtBytes(bytesSent)} / ${fmtBytes(bytesTotal)}"
                        else -> "→ $photoName"
                    }
                    transferCard.visibility = View.VISIBLE
                    transferCancelBtn.text = "Cancel"
                    transferCancelBtn.setTextColor(0xFFCF6679.toInt())
                    transferCancelBtn.visibility = View.VISIBLE
                    transferCancelBtn.setOnClickListener {
                        val svcIntent = Intent(this@MainActivity, PhotoTransferService::class.java)
                            .apply { action = PhotoTransferService.ACTION_CANCEL }
                        startService(svcIntent)
                        transferCancelBtn.isEnabled = false
                        transferCancelBtn.text = "Cancelling…"
                    }
                }
                PhotoTransferService.BROADCAST_DONE -> {
                    sending = false
                    buttonPickPhotos.isEnabled = true
                    tickHandler.removeCallbacks(tickRunnable)
                    val elapsed = if (startMs > 0) System.currentTimeMillis() - startMs else 0L
                    val elapsedSec = elapsed / 1000
                    transferTitle.text = if (failed == 0) "✓ Transfer Complete" else "⚠ Transfer Done"
                    transferTitle.setTextColor(if (failed == 0) 0xFF4CAF8A.toInt() else 0xFFE8C14E.toInt())
                    transferBar.progress = 100
                    transferFraction.text = "$sent / ${sent + failed}  (100%)"
                    transferSentTv.text    = "✓ $sent sent"
                    transferFailedTv.text  = "✗ $failed failed"
                    transferFailedTv.setTextColor(if (failed > 0) 0xFFCF6679.toInt() else 0xFF4A6580.toInt())
                    transferSkippedTv.text = "↩ $skipped skipped"
                    transferEta.text       = "Total time: ${fmtDuration(elapsedSec)}"
                    transferCurrent.text   = ""
                    transferElapsed.text   = fmtElapsed(elapsedSec)
                    val tone = if (failed == 0) StatusTone.Success else StatusTone.Error
                    setStatus(buildString {
                        append("$sent of ${sent + failed} sent")
                        if (failed > 0) append(" · $failed failed")
                        if (skipped > 0) append(" · $skipped already on frame")
                    }, tone)
                    transferCancelBtn.isEnabled = true
                    transferCancelBtn.text = "Dismiss"
                    transferCancelBtn.setTextColor(0xFF4A6580.toInt())
                    transferCancelBtn.setOnClickListener {
                        transferCard.visibility = View.GONE
                        transferTitle.text = "Transferring Photos"
                        transferTitle.setTextColor(0xFFE8C14E.toInt())
                        transferCancelBtn.visibility = View.GONE
                    }
                    refreshDashboard()
                }
            }
        }
    }

    private val pickApkFile = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) deployTab.onApkFilePicked(uri) }

    private val pickBootAnimFile = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) deployTab.onBootAnimFilePicked(uri) }

    private val pickPhotos = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // GalleryPickerActivity returns a string list; system picker returns clipData/data
            val gallerUris = result.data?.getStringArrayListExtra(GalleryPickerActivity.RESULT_URIS)
            val uris: List<Uri> = if (gallerUris != null) {
                gallerUris.map { Uri.parse(it) }
            } else {
                val out = mutableListOf<Uri>()
                val clip = result.data?.clipData
                if (clip != null) for (i in 0 until clip.itemCount) out.add(clip.getItemAt(i).uri)
                else result.data?.data?.let { out.add(it) }
                out
            }
            if (uris.isNotEmpty()) showTransferReview(uris, historyChecked = true)
        }
    }

    private val pickPhotosFromIntent = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = collectReturnedUris(result.data)
        if (uris.isNotEmpty()) showTransferReview(uris)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        falconRegistrationManager = FalconRegistrationManager(this)
        frameLibrary = FrameStore.load(this)

        bindViews()
        deployTab = DeployTabController(
            activity = this,
            getActiveFrame = { activeFrame() },
            setStatus = { text, color -> statusText.text = text; statusText.setTextColor(color) },
            pickApkLauncher = pickApkFile,
            pickBootAnimLauncher = pickBootAnimFile,
            onFrameConverted = { result ->
                if (result.ownership.autoSaveOnDeploy) {
                    val existing = frameLibrary.frames.firstOrNull {
                        (!result.frameId.isNullOrBlank() && it.frameId == result.frameId) ||
                            (it.host.equals(result.host, ignoreCase = true) && it.port == result.port)
                    }
                    val profile = existing ?: FrameProfile(
                        name = result.frameName.ifBlank { "Frame ${frameLibrary.frames.size + 1}" },
                        host = result.host,
                        port = result.port,
                        ownership = result.ownership,
                    ).also { frameLibrary.frames += it }
                    profile.name = result.frameName.ifBlank { profile.name }
                    profile.host = result.host
                    profile.port = result.port
                    profile.ownership = result.ownership
                    profile.frameId = result.frameId ?: profile.frameId
                    profile.deviceId = result.frameId ?: profile.deviceId
                    profile.lastSeenAt = System.currentTimeMillis()
                    profile.lastError = null
                    frameLibrary.activeFrameId = profile.id
                    FrameStore.save(this, frameLibrary)
                    renderSavedFrames()
                    refreshDashboard()
                }
            },
            onShareFrame = { frame ->
                ShareKitDialog.show(
                    activity = this,
                    host = frame.host,
                    port = frame.port,
                    frameName = frame.name,
                    onStatus = { msg, color -> statusText.text = msg; statusText.setTextColor(color) },
                )
            },
        )
        deployTab.bind(deployContainer)
        libraryTab = FrameLibraryController(
            activity = this,
            getActiveFrame = { activeFrame() },
        )
        libraryTab.bind(libraryContainer)
        updateManualEditorState()
        applyEdgeToEdge()
        setupActions()
        updateNetworkSummary()
        updateFalconStatus(falconRegistrationManager.getCachedStatus())
        updateIdentitySummary()
        renderSavedFrames()
        renderDiscoveredFrames(emptyList())
        updatePairingSummary()
        handlePairingIntent(intent)
        handleIncomingShare(intent)
        refreshFalconStatus()
        refreshSavedFramesHealth()
        refreshDashboard()
        if (intent.getStringExtra("action") == "sync_all") {
            val target = activeFrame()
            if (target != null) android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed({ syncAllPhotos(target) }, 500)
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = android.content.IntentFilter().apply {
            addAction(PhotoTransferService.BROADCAST_PROGRESS)
            addAction(PhotoTransferService.BROADCAST_DONE)
        }
        androidx.core.content.ContextCompat.registerReceiver(
            this, transferReceiver, filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        if (PhotoTransferService.isRunning) {
            sending = true
            buttonPickPhotos.isEnabled = false
            transferCard.visibility = View.VISIBLE
            if (transferStartMs > 0 && !tickHandler.hasCallbacks(tickRunnable)) {
                tickHandler.post(tickRunnable)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        runCatching { unregisterReceiver(transferReceiver) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePairingIntent(intent)
        handleIncomingShare(intent)
        if (intent.getStringExtra("action") == "sync_all") {
            val target = activeFrame()
            if (target != null) syncAllPhotos(target)
        }
    }

    private fun bindViews() {
        rootView = findViewById(R.id.root)
        topBar = findViewById(R.id.top_bar)
        scrollContent = findViewById(R.id.scroll_content)
        viewFlipper = findViewById(R.id.view_flipper)
        bottomNav = findViewById(R.id.bottom_nav)
        falconChip = findViewById(R.id.falcon_chip)
        activeFrameChip = findViewById(R.id.active_frame_chip)
        falconStatusText = findViewById(R.id.falcon_status_text)
        networkStatusText = findViewById(R.id.network_status_text)
        identityStatusText = findViewById(R.id.identity_status_text)
        selectedFrameSummary = findViewById(R.id.selected_frame_summary)
        pairingStatusText = findViewById(R.id.pairing_status_text)
        manualHintText = findViewById(R.id.manual_hint_text)
        savedFramesHint = findViewById(R.id.saved_frames_hint)
        discoveryStatusText = findViewById(R.id.discovery_status_text)
        statusText = findViewById(R.id.status_text)
        inputFrameNameLayout = findViewById(R.id.layout_frame_name)
        inputFrameHostLayout = findViewById(R.id.layout_frame_host)
        inputFramePortLayout = findViewById(R.id.layout_frame_port)
        inputFrameName = findViewById(R.id.input_frame_name)
        inputFrameHost = findViewById(R.id.input_frame_host)
        inputFramePort = findViewById(R.id.input_frame_port)
        buttonPickPhotos = findViewById(R.id.button_pick_photos)
        buttonActiveControls = findViewById(R.id.button_active_controls)
        buttonRefreshFrames = findViewById(R.id.button_refresh_frames)
        buttonPairFrame = findViewById(R.id.button_pair_frame)
        buttonPairCode = findViewById(R.id.button_pair_code)
        buttonPairClipboard = findViewById(R.id.button_pair_clipboard)
        buttonCheckFalcon = findViewById(R.id.button_check_falcon)
        buttonScanNetwork = findViewById(R.id.button_scan_network)
        buttonSaveFrame = findViewById(R.id.button_save_frame)
        buttonCancelEdit = findViewById(R.id.button_cancel_edit)
        buttonShowIdentity = findViewById(R.id.button_show_identity)
        buttonShowHelp = findViewById(R.id.button_show_help)
        buttonPhotoGallery = findViewById(R.id.button_photo_gallery)
        buttonFrameSettings = findViewById(R.id.button_frame_settings)
        buttonLiveView = findViewById(R.id.button_live_view)
        buttonSystemControls = findViewById(R.id.button_system_controls)
        savedFramesContainer = findViewById(R.id.saved_frames_container)
        discoveredFramesContainer = findViewById(R.id.discovered_frames_container)
        transferCard      = findViewById(R.id.transfer_card)
        transferTitle     = findViewById(R.id.transfer_title)
        transferElapsed   = findViewById(R.id.transfer_elapsed)
        transferBar       = findViewById(R.id.transfer_bar)
        transferFraction  = findViewById(R.id.transfer_fraction)
        transferSentTv    = findViewById(R.id.transfer_sent_tv)
        transferFailedTv  = findViewById(R.id.transfer_failed_tv)
        transferSkippedTv = findViewById(R.id.transfer_skipped_tv)
        transferEta       = findViewById(R.id.transfer_eta)
        transferCurrent   = findViewById(R.id.transfer_current)
        transferCancelBtn = findViewById(R.id.transfer_cancel_btn)
        dashboardScroll   = findViewById(R.id.dashboard_scroll)
        // Dashboard
        dashFrameName = findViewById(R.id.dash_frame_name)
        dashFrameSubtitle = findViewById(R.id.dash_frame_subtitle)
        dashWeatherRow = findViewById(R.id.dash_weather_row)
        dashTemp = findViewById(R.id.dash_temp)
        dashCondition = findViewById(R.id.dash_condition)
        dashLocation = findViewById(R.id.dash_location)
        dashStatusRow = findViewById(R.id.dash_status_row)
        dashHwCard = findViewById(R.id.dash_hw_card)
        dashHwGrid = findViewById(R.id.dash_hw_grid)
        dashQuickSettingsCard = findViewById(R.id.dash_quick_settings_card)
        dashQuickSettingsGrid = findViewById(R.id.dash_quick_settings_grid)

        deployContainer = findViewById(R.id.deploy_container)
        libraryContainer = findViewById(R.id.library_container)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> { viewFlipper.displayedChild = 0; true }
                R.id.nav_frames -> { viewFlipper.displayedChild = 1; true }
                R.id.nav_settings -> { viewFlipper.displayedChild = 2; true }
                R.id.nav_deploy -> { viewFlipper.displayedChild = 3; deployTab.refresh(); true }
                R.id.nav_library -> { viewFlipper.displayedChild = 4; libraryTab.refresh(); true }
                else -> false
            }
        }
    }

    private fun applyEdgeToEdge() {
        val topBarBaseTop = topBar.paddingTop
        val scrollBaseBottom = scrollContent.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            topBar.updatePadding(top = topBarBaseTop + bars.top)
            scrollContent.updatePadding(bottom = scrollBaseBottom + bars.bottom)
            insets
        }
    }

    private fun setupActions() {
        buttonPickPhotos.setOnClickListener {
            val active = activeFrame()
            if (active == null) {
                setStatus(
                    "Pick blocked until a frame is selected. Save or choose a frame first.",
                    StatusTone.Warning
                )
                return@setOnClickListener
            }
            if (!active.ownership.allowSendPhotos) {
                setStatus(
                    "${active.name} is set to ${active.ownership.label}. Switch ownership to Family or My Frame to send photos.",
                    StatusTone.Warning,
                )
                return@setOnClickListener
            }
            openPhotoSourcePicker()
        }
        buttonActiveControls.setOnClickListener { showActiveFrameControls() }
        buttonRefreshFrames.setOnClickListener { refreshSavedFramesHealth() }
        buttonPairFrame.setOnClickListener { pairActiveOrManualFrame() }
        buttonPairCode.setOnClickListener { showPairCodeDialog() }
        buttonPairClipboard.setOnClickListener { pairFromClipboard() }
        buttonCheckFalcon.setOnClickListener { refreshFalconStatus() }
        falconChip.setOnClickListener { showFalconAccessDialog() }
        buttonScanNetwork.setOnClickListener { scanLocalNetwork() }
        buttonSaveFrame.setOnClickListener { saveOrUpdateFrame() }
        buttonCancelEdit.setOnClickListener { resetManualEditor() }
        buttonShowIdentity.setOnClickListener { showIdentityDialog() }
        buttonShowHelp.setOnClickListener { showHelpDialog() }
        buttonPhotoGallery.setOnClickListener {
            val f = activeFrame()
            if (f != null) showPhotoGallery(f)
            else setStatus("Select a frame first.", StatusTone.Warning)
        }
        buttonFrameSettings.setOnClickListener {
            val f = activeFrame()
            if (f != null) showFrameSettingsEditor(f)
            else setStatus("Select a frame first.", StatusTone.Warning)
        }
        buttonLiveView.setOnClickListener {
            val f = activeFrame()
            if (f != null) showLiveView(f)
            else setStatus("Select a frame first.", StatusTone.Warning)
        }
        buttonSystemControls.setOnClickListener {
            val f = activeFrame()
            if (f != null) showSystemControls(f)
            else setStatus("Select a frame first.", StatusTone.Warning)
        }
    }

    private fun handleIncomingShare(intent: Intent?) {
        if (intent == null) return
        val incoming = when (intent.action) {
            Intent.ACTION_SEND -> extractSingleSharedUri(intent)?.let { listOf(it) }
            Intent.ACTION_SEND_MULTIPLE -> extractSharedUris(intent)
            else -> null
        } ?: return

        if (incoming.isEmpty()) return
        showTransferReview(incoming)
    }

    private fun extractSingleSharedUri(intent: Intent): Uri? {
        return if (android.os.Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }
    }

    private fun extractSharedUris(intent: Intent): List<Uri>? {
        return if (android.os.Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
        }?.filterIsInstance<Uri>()
    }

    private fun handlePairingIntent(intent: Intent?) {
        val link = PairingClient.parseLink(intent?.data) ?: return
        setIntent(Intent(intent).apply { data = null })
        performPairing(link, preferredName = matchingFrameForLink(link)?.name)
    }

    private fun resolvePairTarget(): Triple<String, Int, String?>? {
        val active = activeFrame()
        val host = when {
            active != null -> active.host
            !inputFrameHost.text.isNullOrBlank() -> sanitizeHost(inputFrameHost.text?.toString().orEmpty())
            else -> ""
        }
        if (host.isBlank()) return null

        val port = active?.port
            ?: inputFramePort.text?.toString()?.trim()?.toIntOrNull()
            ?: DEFAULT_PORT
        val preferredName = active?.name ?: inputFrameName.text?.toString()?.trim().orEmpty().ifBlank { null }
        return Triple(host, port, preferredName)
    }

    private fun pairActiveOrManualFrame() {
        if (pairingInProgress) return
        val active = activeFrame()
        if (active != null && !active.ownership.allowLink) {
            setStatus(
                "${active.name} is set to ${active.ownership.label} (linking blocked).",
                StatusTone.Warning,
            )
            return
        }

        val target = resolvePairTarget()
        if (target == null) {
            setStatus("Select a saved frame or enter a host before pairing.", StatusTone.Warning)
            return
        }
        val (host, port, preferredName) = target
        performLanPairing(host, port, preferredName)
    }

    private fun showPairCodeDialog() {
        if (pairingInProgress) return
        val target = resolvePairTarget()
        val defaultHost = target?.first ?: sanitizeHost(inputFrameHost.text?.toString().orEmpty())
        val defaultPort = target?.second
            ?: inputFramePort.text?.toString()?.trim()?.toIntOrNull()
            ?: DEFAULT_PORT
        val preferredName = target?.third ?: inputFrameName.text?.toString()?.trim().orEmpty().ifBlank { null }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(4), dp(8), 0)
        }
        val hostInput = EditText(this).apply {
            hint = "Frame IP or host"
            setText(defaultHost)
            setSingleLine()
        }
        val codeInput = EditText(this).apply {
            hint = "6-digit link code"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setSingleLine()
        }
        container.addView(hostInput)
        container.addView(codeInput.apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.topMargin = dp(10)
            layoutParams = params
        })

        AlertDialog.Builder(this)
            .setTitle("Enter Frame Link Code")
            .setMessage("Use the code shown on the frame. Port uses the current form value or 8088.")
            .setView(container)
            .setPositiveButton("Pair") { _, _ ->
                val host = sanitizeHost(hostInput.text?.toString().orEmpty())
                val code = codeInput.text?.toString()?.trim().orEmpty()
                if (host.isBlank() || code.isBlank()) {
                    setStatus("Host and pair code are both required.", StatusTone.Warning)
                    return@setPositiveButton
                }
                pairFrameByCode(host, defaultPort, preferredName, code)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun pairFrameByCode(host: String, port: Int, preferredName: String?, code: String) {
        if (pairingInProgress) return
        setPairingBusy(true, "Checking frame link mode on $host:$port...")
        Thread {
            try {
                val link = PairingClient.requestActivePairing(host, port, expectedCode = code)
                    ?: throw IllegalStateException("That frame is not in link mode right now.")
                val completion = PairingClient.completePairing(this, link)
                runOnUiThread {
                    applyPairingResult(link, completion, preferredName)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    handlePairingFailure(e.message ?: "Pairing failed")
                }
            }
        }.start()
    }

    private fun performLanPairing(host: String, port: Int, preferredName: String?) {
        setPairingBusy(true, "Checking frame link mode on $host:$port...")
        Thread {
            try {
                val link = PairingClient.requestActivePairing(host, port)
                    ?: PairingClient.requestPairing(host, port)
                val completion = PairingClient.completePairing(this, link)
                runOnUiThread {
                    applyPairingResult(link, completion, preferredName)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    handlePairingFailure(e.message ?: "Pairing failed")
                }
            }
        }.start()
    }

    private fun pairFromClipboard() {
        if (pairingInProgress) return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val raw = clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        val link = PairingClient.parseLink(raw)
        if (link == null) {
            setStatus("Clipboard does not contain a freemeo pairing link.", StatusTone.Warning)
            return
        }
        performPairing(link, preferredName = matchingFrameForLink(link)?.name)
    }

    private fun performPairing(link: FramePairLink, preferredName: String? = null) {
        if (pairingInProgress) return
        setPairingBusy(true, "Completing secure pairing with ${link.host}:${link.port}...")
        Thread {
            try {
                val completion = PairingClient.completePairing(this, link)
                runOnUiThread {
                    applyPairingResult(link, completion, preferredName)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    handlePairingFailure(e.message ?: "Pairing failed")
                }
            }
        }.start()
    }

    private fun applyPairingResult(
        link: FramePairLink,
        completion: PairingCompletion,
        preferredName: String?,
    ) {
        setPairingBusy(false)

        val profile = matchingFrameForLink(link)
            ?: FrameProfile(
                name = preferredName ?: completion.frameName ?: "Frame ${frameLibrary.frames.size + 1}",
                host = link.host,
                port = link.port,
            ).also {
                frameLibrary.frames += it
            }

        profile.host = link.host
        profile.port = link.port
        profile.frameId = completion.frameId.ifBlank { link.frameId }
        profile.deviceId = profile.frameId ?: profile.deviceId
        if (!completion.frameName.isNullOrBlank()) {
            profile.name = completion.frameName
        } else if (profile.name.isBlank()) {
            profile.name = preferredName ?: "Frame ${frameLibrary.frames.size}"
        }
        profile.pairedAt = System.currentTimeMillis()
        profile.lastPairVerifiedAt = System.currentTimeMillis()
        profile.lastPairingError = null
        profile.permissions = completion.permissions.toMutableList()
        frameLibrary.activeFrameId = profile.id
        PairingStore.storeSharedSecret(this, profile.id, completion.sharedSecret)
        FrameStore.save(this, frameLibrary)

        renderSavedFrames()
        updatePairingSummary()
        refreshDashboard()
        setStatus("Paired ${completion.identity.phoneName} with ${profile.name}.", StatusTone.Success)
        if (pendingShareUris.isNotEmpty()) {
            sendPendingPhotosIfPossible()
        }
        refreshSavedFramesHealth()
    }

    private fun handlePairingFailure(message: String) {
        setPairingBusy(false)
        setStatus(message, StatusTone.Error)
        updatePairingSummary(overrideMessage = message)
    }

    private fun matchingFrameForLink(link: FramePairLink): FrameProfile? {
        return frameLibrary.frames.firstOrNull { !it.frameId.isNullOrBlank() && it.frameId == link.frameId }
            ?: frameLibrary.frames.firstOrNull {
                it.host.equals(link.host, ignoreCase = true) && it.port == link.port
            }
    }

    private fun setPairingBusy(busy: Boolean, message: String? = null) {
        pairingInProgress = busy
        buttonPairFrame.isEnabled = !busy
        buttonPairCode.isEnabled = !busy
        buttonPairClipboard.isEnabled = !busy
        buttonActiveControls.isEnabled = !busy && activeFrame() != null
        message?.let { pairingStatusText.text = it }
    }

    private fun showTransferReview(uris: List<Uri>, historyChecked: Boolean = false) {
        val target = activeFrame()
        if (target == null) {
            pendingShareUris = uris
            setStatus("Received ${uris.size} photo(s). Select a frame first.", StatusTone.Warning)
            return
        }

        if (!historyChecked && UploadHistory.sentCount(this, target.id) > 0) {
            setStatus("Checking frame…", StatusTone.Neutral)
            Thread {
                val frameCount = try { FrameApiClient.fetchPhotoList(target).size } catch (_: Exception) { -1 }
                if (frameCount == 0) UploadHistory.clear(this, target.id)
                runOnUiThread { showTransferReview(uris, historyChecked = true) }
            }.start()
            return
        }

        val newUris = mutableListOf<Uri>()
        var skipped = 0
        for (uri in uris) {
            val fp = UploadHistory.fingerprint(contentResolver, uri)
            if (fp != null && UploadHistory.alreadySent(this, target.id, fp)) skipped++ else newUris.add(uri)
        }

        if (newUris.isEmpty()) {
            setStatus("All ${uris.size} photo(s) already on ${target.name}.", StatusTone.Neutral)
            return
        }

        val sheet = com.google.android.material.bottomsheet.BottomSheetDialog(this).apply {
            window?.setBackgroundDrawableResource(android.R.color.transparent)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val rad = dp(24).toFloat()
            background = android.graphics.drawable.GradientDrawable().also {
                it.setColor(0xFF0D1B2A.toInt())
                it.cornerRadii = floatArrayOf(rad,rad, rad,rad, 0f,0f, 0f,0f)
            }
        }

        // ── Handle bar ──
        root.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(4)).also {
                it.gravity = android.view.Gravity.CENTER_HORIZONTAL
                it.topMargin = dp(10)
                it.bottomMargin = dp(14)
            }
            setBackgroundColor(0xFF2A3F55.toInt())
            background = android.graphics.drawable.GradientDrawable().also {
                it.setColor(0xFF2A3F55.toInt())
                it.cornerRadius = dp(2).toFloat()
            }
        }.also {
            val lp = LinearLayout.LayoutParams(dp(40), dp(4))
            lp.gravity = android.view.Gravity.CENTER_HORIZONTAL
            lp.topMargin = dp(10)
            lp.bottomMargin = dp(14)
            it.layoutParams = lp
        })

        // ── Header ──
        val headerPad = dp(20)
        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(headerPad, 0, headerPad, dp(16))

            addView(TextView(this@MainActivity).apply {
                text = "Send to ${target.name}"
                setTextColor(0xFFF4F8FC.toInt())
                textSize = 18f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, 0, 0, dp(4))
            })

            val subParts = mutableListOf<String>()
            subParts += "${newUris.size} photo${if (newUris.size != 1) "s" else ""} to send"
            if (skipped > 0) subParts += "$skipped already on frame"
            val onFrame = UploadHistory.sentCount(this@MainActivity, target.id)
            if (onFrame > 0) subParts += "$onFrame total on frame"
            addView(TextView(this@MainActivity).apply {
                text = subParts.joinToString("  ·  ")
                setTextColor(0xFF5A7089.toInt())
                textSize = 12f
            })
        })

        // ── Thumbnail grid ──
        val cols = 3
        val gap = dp(3)
        val sidePad = dp(20)
        val thumbSize = (resources.displayMetrics.widthPixels - sidePad * 2 - gap * (cols - 1)) / cols
        val previewUris = newUris.take(30)
        val overflow = newUris.size - previewUris.size

        val gridOuter = android.widget.ScrollView(this).apply {
            isNestedScrollingEnabled = true
            val maxH = (resources.displayMetrics.heightPixels * 0.45).toInt()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, maxH
            )
            setPadding(sidePad, 0, sidePad, 0)
            clipToPadding = false
        }
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        gridOuter.addView(grid)
        root.addView(gridOuter)

        var row: LinearLayout? = null
        for ((i, uri) in previewUris.withIndex()) {
            if (i % cols == 0) {
                row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).also { it.bottomMargin = gap }
                }
                grid.addView(row)
            }
            val iv = android.widget.ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(thumbSize, thumbSize).also {
                    if (i % cols < cols - 1) it.marginEnd = gap
                }
                scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(0xFF0A1420.toInt())
                background = android.graphics.drawable.GradientDrawable().also {
                    it.setColor(0xFF0A1420.toInt())
                    it.cornerRadius = dp(6).toFloat()
                }
            }
            row?.addView(iv)
            val cr = contentResolver
            val alive = booleanArrayOf(true)
            sheet.setOnDismissListener { alive[0] = false }
            Thread {
                try {
                    val bmp = if (android.os.Build.VERSION.SDK_INT >= 29) {
                        cr.loadThumbnail(uri, android.util.Size(thumbSize, thumbSize), null)
                    } else {
                        cr.openInputStream(uri)?.use {
                            android.graphics.BitmapFactory.decodeStream(it, null,
                                android.graphics.BitmapFactory.Options().apply {
                                    inSampleSize = 4
                                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                                })
                        }
                    }
                    if (bmp != null && alive[0]) runOnUiThread { if (alive[0]) iv.setImageBitmap(bmp) }
                } catch (_: Exception) {}
            }.start()
        }

        if (overflow > 0) {
            grid.addView(TextView(this).apply {
                text = "+$overflow more"
                setTextColor(0xFF4A6580.toInt())
                textSize = 12f
                setPadding(0, dp(8), 0, 0)
            })
        }

        // ── Action row ──
        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(sidePad, dp(16), sidePad, dp(24))
            gravity = android.view.Gravity.CENTER_VERTICAL

            addView(com.google.android.material.button.MaterialButton(
                this@MainActivity,
                null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle,
            ).apply {
                text = "Cancel"
                isAllCaps = false
                setTextColor(0xFF5A7089.toInt())
                strokeColor = android.content.res.ColorStateList.valueOf(0xFF1E3147.toInt())
                cornerRadius = dp(14)
                layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f).also { it.marginEnd = dp(10) }
                setOnClickListener { sheet.dismiss() }
            })

            addView(com.google.android.material.button.MaterialButton(this@MainActivity).apply {
                text = "Send ${newUris.size}"
                isAllCaps = false
                textSize = 15f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFF060E18.toInt())
                backgroundTintList = android.content.res.ColorStateList.valueOf(0xFFE8C14E.toInt())
                cornerRadius = dp(14)
                layoutParams = LinearLayout.LayoutParams(0, dp(52), 2f)
                setOnClickListener {
                    sheet.dismiss()
                    pendingShareUris = newUris
                    sendPhotos(newUris, target)
                }
            })
        })

        sheet.setContentView(root)
        sheet.show()
    }

    private fun sendPendingPhotosIfPossible() {
        val target = activeFrame()
        if (target == null) {
            setStatus(
                "Received ${pendingShareUris.size} photo(s). Select a frame, then use Send Photos to deliver them.",
                StatusTone.Warning
            )
            return
        }
        sendPhotos(pendingShareUris, target)
    }

    private fun openPhotoSourcePicker() {
        val sheet = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = android.graphics.drawable.GradientDrawable().also {
                val rad = dp(24).toFloat()
                it.setColor(0xFF0D1B2A.toInt())
                it.cornerRadii = floatArrayOf(rad,rad, rad,rad, 0f,0f, 0f,0f)
            }
            setPadding(0, dp(10), 0, dp(16))
        }

        // Handle bar
        root.addView(View(this).apply {
            background = android.graphics.drawable.GradientDrawable().also {
                it.setColor(0xFF2A3F55.toInt()); it.cornerRadius = dp(2).toFloat()
            }
        }.also {
            val lp = LinearLayout.LayoutParams(dp(40), dp(4))
            lp.gravity = android.view.Gravity.CENTER_HORIZONTAL
            lp.bottomMargin = dp(12)
            it.layoutParams = lp
        })

        root.addView(TextView(this).apply {
            text = "Choose Photo Source"
            setTextColor(0xFFF4F8FC.toInt())
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dp(24), 0, dp(24), dp(14))
        })

        fun addOption(label: String, sub: String, onClick: () -> Unit) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(dp(24), dp(14), dp(24), dp(14))
                isClickable = true
                isFocusable = true
                setOnClickListener { sheet.dismiss(); onClick() }
                foreground = android.util.TypedValue().let { tv ->
                    theme.resolveAttribute(android.R.attr.selectableItemBackground, tv, true)
                    getDrawable(tv.resourceId)
                }
            }
            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            texts.addView(TextView(this).apply {
                text = label
                setTextColor(0xFFC9D8E8.toInt())
                textSize = 14f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            texts.addView(TextView(this).apply {
                this.text = sub
                setTextColor(0xFF4A6580.toInt())
                textSize = 12f
            })
            row.addView(texts)
            root.addView(row)
        }

        addOption("Quick Picker", "Select from recent photos") { launchSystemPhotoPicker() }
        addOption("Google Photos", "Search albums and memories") { launchGooglePhotosPicker() }
        addOption("Files / Albums", "Browse all photos and albums") { launchDocumentPhotoPicker() }

        sheet.setContentView(root)
        sheet.show()
    }

    private fun launchSystemPhotoPicker() {
        val target = activeFrame()
        if (target != null) {
            pickPhotos.launch(GalleryPickerActivity.intent(this, target.id))
        } else {
            val intent = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE, true)
                addCategory(android.content.Intent.CATEGORY_OPENABLE)
            }
            pickPhotos.launch(intent)
        }
    }

    private fun launchGooglePhotosPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            `package` = "com.google.android.apps.photos"
        }
        try {
            pickPhotosFromIntent.launch(intent)
        } catch (_: Exception) {
            // Google Photos not installed or package visibility blocked — fall back to generic
            setStatus("Google Photos not available. Using system picker.", StatusTone.Warning)
            launchDocumentPhotoPicker()
        }
    }

    private fun launchDocumentPhotoPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        pickPhotosFromIntent.launch(intent)
    }

    private fun collectReturnedUris(intent: Intent?): List<Uri> {
        if (intent == null) return emptyList()
        val uris = linkedSetOf<Uri>()
        intent.data?.let(uris::add)
        val clip = intent.clipData
        if (clip != null) {
            for (index in 0 until clip.itemCount) {
                clip.getItemAt(index)?.uri?.let(uris::add)
            }
        }
        val persistableFlags = intent.flags and
            (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        if (persistableFlags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION != 0) {
            uris.forEach { uri ->
                runCatching {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
        }
        return uris.toList()
    }

    private fun clearManualErrors() {
        inputFrameNameLayout.error = null
        inputFrameHostLayout.error = null
        inputFramePortLayout.error = null
    }

    private fun resetManualEditor(clearStatus: Boolean = false) {
        editingFrameId = null
        clearManualErrors()
        inputFrameName.setText("")
        inputFrameHost.setText("")
        inputFramePort.setText(DEFAULT_PORT.toString())
        updateManualEditorState()
        if (!clearStatus) {
            setStatus("Manual frame form reset.", StatusTone.Neutral)
        }
    }

    private fun fillManualEditor(name: String, host: String, port: Int, frameId: String? = null) {
        editingFrameId = frameId
        clearManualErrors()
        inputFrameName.setText(name)
        inputFrameHost.setText(host)
        inputFramePort.setText(port.toString())
        updateManualEditorState()
    }

    private fun updateManualEditorState() {
        val editing = editingFrameId != null
        buttonSaveFrame.text = if (editing) "Update Frame" else "Save Frame"
        buttonCancelEdit.text = if (editing) "Cancel Edit" else "Reset Form"
    }

    private fun updateIdentitySummary() {
        val identity = PairingClient.buildIdentity(this)
        identityStatusText.text = buildString {
            append(identity.phoneName)
            append(" · phone ")
            append(identity.phoneId.take(10))
            append("...")
            append(" · cert ")
            append(identity.appCertHash.take(10))
            append("...")
        }
    }

    private fun saveOrUpdateFrame() {
        clearManualErrors()

        val name = inputFrameName.text?.toString()?.trim().orEmpty()
        val rawHost = inputFrameHost.text?.toString()?.trim().orEmpty()
        val host = sanitizeHost(rawHost)
        val port = inputFramePort.text?.toString()?.trim()?.toIntOrNull()

        if (host.isBlank()) {
            inputFrameHostLayout.error = "Enter a frame IP or hostname."
            setStatus("Enter a host or IP for the frame first.", StatusTone.Error)
            return
        }
        if (port == null || port !in 1..65535) {
            inputFramePortLayout.error = "Use a port between 1 and 65535."
            setStatus("Port must be a valid number between 1 and 65535.", StatusTone.Error)
            return
        }

        val existing = frameLibrary.frames.firstOrNull { it.id == editingFrameId }
        if (existing != null) {
            existing.name = name.ifBlank { existing.name }
            existing.host = host
            existing.port = port
            existing.lastError = null
        } else {
            val profile = FrameProfile(
                name = name.ifBlank { "Frame ${frameLibrary.frames.size + 1}" },
                host = host,
                port = port,
            )
            val duplicate = frameLibrary.frames.firstOrNull {
                it.host.equals(profile.host, ignoreCase = true) && it.port == profile.port
            }
            if (duplicate != null) {
                duplicate.name = profile.name
                frameLibrary.activeFrameId = duplicate.id
            } else {
                frameLibrary.frames += profile
                frameLibrary.activeFrameId = profile.id
            }
        }

        resetManualEditor(clearStatus = true)
        FrameStore.save(this, frameLibrary)
        renderSavedFrames()
        refreshSavedFramesHealth()
        setStatus("Frame saved. Refreshing live status now.", StatusTone.Success)
    }

    private fun refreshFalconStatus() {
        falconStatusText.text = "Checking Falcon registration and relay readiness..."
        styleChip(falconChip, "Falcon API · Checking", CHIP_BG_WARN)

        Thread {
            val status = falconRegistrationManager.checkRegistration()
            runOnUiThread {
                updateFalconStatus(status)
            }
        }.start()
    }

    private fun updateFalconStatus(status: FalconRegistrationManager.Status) {
        val checkedLabel = if (status.checkedAt > 0L) {
            SimpleDateFormat("h:mm:ss a", Locale.US).format(Date(status.checkedAt))
        } else {
            "never"
        }
        falconStatusText.text = buildString {
            append(status.message)
            append("\nDevice ID: ")
            append(status.deviceId.take(12))
            append("...")
            if (status.rootKeyVersion != null) {
                append(" · root v")
                append(status.rootKeyVersion)
            }
            append(" · checked ")
            append(checkedLabel)
        }
        styleChip(
            falconChip,
            if (status.registered) "Falcon API · Ready" else "Falcon API · Error",
            if (status.registered) CHIP_BG_OK else CHIP_BG_ERROR,
        )
    }

    private fun showActiveFrameControls() {
        val frame = activeFrame()
        if (frame == null) {
            setStatus("Select a saved frame before opening active controls.", StatusTone.Warning)
            return
        }
        showFrameControlDialog(frame)
    }

    private fun showFrameControlDialog(frame: FrameProfile) {
        setStatus("Loading live controls for ${frame.name}...", StatusTone.Neutral)
        Thread {
            val status = FrameApiClient.fetchStatus(frame)
            val config = FrameApiClient.fetchConfig(frame)
            val screens = FrameApiClient.fetchScreens(frame)
            runOnUiThread {
                if (status == null) {
                    setStatus("Could not load live controls from ${frame.name}. Check connectivity first.", StatusTone.Error)
                    return@runOnUiThread
                }

                val items = mutableListOf(
                    "Switch to Weather Mode",
                    "Switch to Photo Mode",
                    "Reload Display",
                    "Night Mode On",
                    "Night Mode Off",
                )
                if (screens.isNotEmpty()) {
                    items += "Jump to Screen"
                }
                items += "Live View"
                items += "Share QR + Links"
                items += "Frame Settings"
                items += "System Controls"
                items += "View Diagnostics"

                val summary = buildString {
                    append(status.mode ?: "Unknown mode")
                    append(" · ")
                    append(if (status.running) "running" else "idle")
                    append(" · ")
                    append(if (status.nightMode) "night on" else "night off")
                    status.version?.let { append(" · v$it") }
                    if (!status.temp.isNullOrBlank() && !status.city.isNullOrBlank()) {
                        append("\n")
                        append(status.temp)
                        append("°")
                        status.condition?.let {
                            append(" · ")
                            append(it)
                        }
                        append(" · ")
                        append(status.city)
                    }
                    config?.optString("displaySpeed")?.takeIf { it.isNotBlank() }?.let {
                        append("\nDisplay speed ")
                        append(it)
                        append("x")
                    }
                }

                AlertDialog.Builder(this)
                    .setTitle("${frame.name} Controls")
                    .setMessage(summary)
                    .setItems(items.toTypedArray()) { _, which ->
                        when (items[which]) {
                            "Switch to Weather Mode" ->
                                performFrameAction(frame, "Switching ${frame.name} to weather mode", "/api/mode/weather")
                            "Switch to Photo Mode" ->
                                performFrameAction(frame, "Switching ${frame.name} to photo mode", "/api/mode/photos")
                            "Reload Display" ->
                                performFrameAction(frame, "Reloading ${frame.name}", "/api/display/reload")
                            "Night Mode On" ->
                                performFrameAction(frame, "Enabling night mode on ${frame.name}", "/api/night/on")
                            "Night Mode Off" ->
                                performFrameAction(frame, "Disabling night mode on ${frame.name}", "/api/night/off")
                            "Jump to Screen" ->
                                showScreenPicker(frame, screens)
                            "Live View" ->
                                showLiveView(frame)
                            "Share QR + Links" ->
                                ShareKitDialog.show(
                                    activity = this,
                                    host = frame.host,
                                    port = frame.port,
                                    frameName = frame.name,
                                    onStatus = { msg, color -> statusText.text = msg; statusText.setTextColor(color) },
                                )
                            "Frame Settings" ->
                                showFrameSettingsEditor(frame)
                            "System Controls" ->
                                showSystemControls(frame)
                            "View Diagnostics" ->
                                showFrameDiagnosticsDialog(frame, status, config, screens)
                        }
                    }
                    .setNegativeButton("Close", null)
                    .show()
            }
        }.start()
    }

    private fun showScreenPicker(frame: FrameProfile, screens: List<String>) {
        if (screens.isEmpty()) {
            setStatus("${frame.name} did not return any named screens.", StatusTone.Warning)
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Jump to Screen")
            .setItems(screens.toTypedArray()) { _, which ->
                val screen = screens[which]
                performFrameAction(
                    frame = frame,
                    inFlightMessage = "Opening $screen on ${frame.name}...",
                    path = "/api/screen/${Uri.encode(screen)}",
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showFrameDiagnosticsDialog(
        frame: FrameProfile,
        status: FrameStatusSnapshot?,
        config: JSONObject?,
        screens: List<String>,
    ) {
        val message = buildString {
            append("Host: ${frame.host}:${frame.port}")
            append("\nReachable: ")
            append(if (frame.lastError == null && frame.lastSeenAt > 0L) "Yes" else "Unknown")
            status?.mode?.let { append("\nMode: $it") }
            status?.version?.let { append("\nVersion: $it") }
            append("\nNight Mode: ")
            append(if (status?.nightMode == true) "On" else "Off")
            if (!status?.temp.isNullOrBlank() && !status?.city.isNullOrBlank()) {
                append("\nWeather: ${status?.temp}°")
                status?.condition?.let { append(" · $it") }
                append(" · ${status?.city}")
                status?.state?.let { append(", $it") }
            }
            frame.deviceId?.let { append("\nDevice ID: ${it.take(20)}...") }
            frame.frameId?.let { append("\nFrame ID: ${it.take(20)}...") }
            append("\nPaired: ")
            append(if (PairingStore.hasSharedSecret(this@MainActivity, frame.id)) "Yes" else "No")
            if (frame.permissions.isNotEmpty()) {
                append("\nPermissions: ${frame.permissions.joinToString(", ")}")
            }
            config?.optString("displaySpeed")?.takeIf { it.isNotBlank() }?.let {
                append("\nDisplay Speed: ${it}x")
            }
            config?.optString("photoDuration")?.takeIf { it.isNotBlank() }?.let {
                append("\nPhoto Duration: ${it}s")
            }
            if (screens.isNotEmpty()) {
                append("\nScreens: ${screens.joinToString(", ")}")
            }
            if (!frame.lastPairingError.isNullOrBlank()) {
                append("\nPairing Note: ${frame.lastPairingError}")
            } else if (!frame.lastError.isNullOrBlank()) {
                append("\nLast Error: ${frame.lastError}")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("${frame.name} Diagnostics")
            .setMessage(message)
            .setNeutralButton("Copy Host") { _, _ ->
                copyToClipboard("Frame host", "${frame.host}:${frame.port}")
            }
            .setPositiveButton("Close", null)
            .show()
    }

    private fun showPhotoGallery(frame: FrameProfile) {
        setStatus("Loading photos from ${frame.name}...", StatusTone.Neutral)
        Thread {
            val allPhotos = FrameApiClient.fetchPhotoList(frame)
            runOnUiThread {
                if (allPhotos.isEmpty()) {
                    setStatus("No photos on ${frame.name}.", StatusTone.Warning)
                    return@runOnUiThread
                }
                val photos = allPhotos.sortedByDescending { it.modified }.take(50)
                val sheet = com.google.android.material.bottomsheet.BottomSheetDialog(this).apply {
                    window?.navigationBarColor = 0xFF0A1420.toInt()
                }
                val sheetView = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setBackgroundColor(0xFF0A1420.toInt())
                    val corner = android.graphics.drawable.GradientDrawable().apply {
                        setColor(0xFF0A1420.toInt())
                        cornerRadii = floatArrayOf(dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat(), 0f, 0f, 0f, 0f)
                    }
                    background = corner
                }
                // Handle bar
                sheetView.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(40), dp(4)).apply { gravity = android.view.Gravity.CENTER_HORIZONTAL; topMargin = dp(10); bottomMargin = dp(4) }
                    background = android.graphics.drawable.GradientDrawable().apply { setColor(0xFF3B5068.toInt()); cornerRadius = dp(2).toFloat() }
                }.also { it.layoutParams = (it.layoutParams as LinearLayout.LayoutParams).also { lp -> lp.gravity = android.view.Gravity.CENTER_HORIZONTAL; lp.topMargin = dp(10); lp.bottomMargin = dp(4) } })
                // Header
                sheetView.addView(LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(dp(20), dp(8), dp(20), dp(8))
                    addView(TextView(this@MainActivity).apply {
                        text = "Photos on ${frame.name}"
                        setTextColor(0xFFF4F8FC.toInt())
                        textSize = 16f
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    addView(TextView(this@MainActivity).apply {
                        text = if (allPhotos.size > 50) "${photos.size} of ${allPhotos.size}" else "${photos.size}"
                        setTextColor(0xFF5A7089.toInt())
                        textSize = 12f
                    })
                })
                // Scrollable list
                val listContainer = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), 0, dp(12), dp(12))
                }
                for (photo in photos) {
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(dp(10), dp(8), dp(6), dp(8))
                        setBackgroundColor(0xFF0F1A29.toInt())
                        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(2) }
                        val rowBg = android.graphics.drawable.GradientDrawable().apply { setColor(0xFF0F1A29.toInt()); cornerRadius = dp(8).toFloat() }
                        background = rowBg
                    }
                    row.addView(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        addView(TextView(this@MainActivity).apply {
                            text = photo.name
                            setTextColor(0xFF8FA4BC.toInt())
                            textSize = 12f
                            setSingleLine()
                        })
                        addView(TextView(this@MainActivity).apply {
                            text = "${photo.size / 1024}KB · ${photo.source}"
                            setTextColor(0xFF4A6580.toInt())
                            textSize = 10f
                        })
                    })
                    row.addView(TextView(this).apply {
                        text = "DEL"
                        setTextColor(0xFFFF8A80.toInt())
                        textSize = 11f
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setPadding(dp(12), dp(4), dp(8), dp(4))
                        setOnClickListener {
                            AlertDialog.Builder(this@MainActivity)
                                .setTitle("Delete ${photo.name}?")
                                .setPositiveButton("Delete") { _, _ ->
                                    Thread {
                                        val r = FrameApiClient.deletePhoto(frame, photo.name)
                                        runOnUiThread {
                                            if (r.success) {
                                                listContainer.removeView(row)
                                                setStatus("Deleted ${photo.name}", StatusTone.Success)
                                            } else {
                                                setStatus("Delete failed: ${r.error}", StatusTone.Error)
                                            }
                                        }
                                    }.start()
                                }
                                .setNegativeButton("Cancel", null)
                                .show()
                        }
                    })
                    listContainer.addView(row)
                }
                val maxH = (resources.displayMetrics.heightPixels * 0.6f).toInt()
                val scroll = android.widget.ScrollView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, maxH)
                    addView(listContainer)
                }
                sheetView.addView(scroll)
                sheet.setContentView(sheetView)
                sheet.show()
                setStatus("${allPhotos.size} photos on ${frame.name}", StatusTone.Success)
            }
        }.start()
    }

    private fun showLiveView(frame: FrameProfile) {
        val imageView = android.widget.ImageView(this).apply {
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(0xFF000000.toInt())
            adjustViewBounds = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (resources.displayMetrics.heightPixels * 0.45f).toInt()
            )
        }
        val statusLabel = TextView(this).apply {
            text = "Connecting…"
            setTextColor(0xFF5A7089.toInt())
            textSize = 11f
            gravity = android.view.Gravity.CENTER
            setPadding(0, dp(6), 0, dp(4))
        }
        val sheet = com.google.android.material.bottomsheet.BottomSheetDialog(this).apply {
            window?.navigationBarColor = 0xFF0A1420.toInt()
        }
        val sheetView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val corner = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFF0A1420.toInt())
                cornerRadii = floatArrayOf(dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat(), 0f, 0f, 0f, 0f)
            }
            background = corner
            setPadding(0, dp(10), 0, dp(16))
        }
        // Handle bar
        sheetView.addView(View(this).apply {
            background = android.graphics.drawable.GradientDrawable().apply { setColor(0xFF3B5068.toInt()); cornerRadius = dp(2).toFloat() }
        }.also { v ->
            v.layoutParams = LinearLayout.LayoutParams(dp(40), dp(4)).apply {
                gravity = android.view.Gravity.CENTER_HORIZONTAL; bottomMargin = dp(10)
            }
        })
        sheetView.addView(TextView(this).apply {
            text = "${frame.name} — Live"
            setTextColor(0xFFF4F8FC.toInt())
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dp(20), 0, dp(20), dp(10))
        })
        sheetView.addView(imageView)
        sheetView.addView(statusLabel)
        sheet.setContentView(sheetView)

        val liveHandler = android.os.Handler(android.os.Looper.getMainLooper())
        val alive = booleanArrayOf(true)
        var frameCount = 0

        fun scheduleNext() {
            if (!alive[0]) return
            Thread {
                val start = System.currentTimeMillis()
                val bmp = FrameApiClient.fetchFrame(frame)
                val elapsed = System.currentTimeMillis() - start
                liveHandler.post {
                    if (!alive[0]) return@post
                    if (bmp != null) {
                        frameCount++
                        imageView.setImageBitmap(bmp)
                        statusLabel.text = "Frame $frameCount · ${elapsed}ms"
                    } else {
                        statusLabel.text = "Connection lost — retrying…"
                    }
                    liveHandler.postDelayed({ scheduleNext() }, 2000L)
                }
            }.start()
        }

        sheet.setOnDismissListener { alive[0] = false; liveHandler.removeCallbacksAndMessages(null) }
        sheet.show()
        scheduleNext()
    }

    private fun showFrameSettingsEditor(frame: FrameProfile) {
        setStatus("Loading settings from ${frame.name}...", StatusTone.Neutral)
        Thread {
            val appSettings = FrameApiClient.fetchSettings(frame)
            val androidSettings = FrameApiClient.fetchAndroidSettings(frame)
            runOnUiThread {
                if (appSettings == null) {
                    setStatus("Could not fetch settings from ${frame.name}.", StatusTone.Error)
                    return@runOnUiThread
                }

                // Build editable settings list — group by category
                data class SettingItem(val key: String, val value: String, val label: String, val category: String)
                val items = mutableListOf<SettingItem>()

                // Display settings
                appSettings.optString("display_speed").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("display_speed", it, "Display Speed", "Display")
                }
                appSettings.optString("background_format").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("background_format", it, "Background Format (png/svg)", "Display")
                }
                appSettings.optString("now_playing_modal").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("now_playing_modal", it, "Now Playing Modal", "Display")
                }

                // Photo settings
                appSettings.optString("photos_enabled").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photos_enabled", it, "Photos Enabled", "Photos")
                }
                appSettings.optString("photo_duration").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_duration", it, "Photo Duration (seconds)", "Photos")
                }
                appSettings.optString("photo_collage_enabled").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_collage_enabled", it, "Collage Enabled", "Photos")
                }
                appSettings.optString("photo_collage_frequency").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_collage_frequency", it, "Collage Every N Photos", "Photos")
                }
                appSettings.optString("photo_show_exif_location").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_show_exif_location", it, "Show EXIF Location", "Photos")
                }
                appSettings.optString("clock_position").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("clock_position", it, "Clock Position", "Photos")
                }
                appSettings.optString("clock_opacity").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("clock_opacity", it, "Clock Opacity (50-100)", "Photos")
                }

                // Audio
                appSettings.optString("music_enabled").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("music_enabled", it, "Music Enabled (1/0)", "Audio")
                }
                appSettings.optString("music_volume").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("music_volume", it, "Music Volume (0-100)", "Audio")
                }
                appSettings.optString("tts_enabled").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("tts_enabled", it, "TTS Enabled", "Audio")
                }

                // Night mode
                appSettings.optString("night_mode_enabled").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("night_mode_enabled", it, "Night Mode Enabled", "Night Mode")
                }
                appSettings.optString("night_mode_start").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("night_mode_start", it, "Night Start Hour (0-23)", "Night Mode")
                }
                appSettings.optString("night_mode_end").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("night_mode_end", it, "Night End Hour (0-23)", "Night Mode")
                }

                // Photo sources
                appSettings.optString("photo_source_local").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_source_local", it, "Local Photos Source", "Sources")
                }
                appSettings.optString("photo_source_frameo").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_source_frameo", it, "Frameo Photos Source", "Sources")
                }
                appSettings.optString("photo_source_google").takeIf { it.isNotBlank() }?.let {
                    items += SettingItem("photo_source_google", it, "Google Photos Source", "Sources")
                }

                // Also add any unrecognized keys the user may have set
                val knownKeys = items.map { it.key }.toSet()
                for (key in appSettings.keys()) {
                    if (key !in knownKeys) {
                        items += SettingItem(key, appSettings.optString(key), key, "Other")
                    }
                }

                // Boolean keys rendered as switches; all others as EditText
                val boolKeys = setOf(
                    "photos_enabled", "photo_collage_enabled", "music_enabled",
                    "tts_enabled", "night_mode_enabled", "now_playing_modal",
                    "photo_show_exif_location",
                )

                // Build the dialog with editable fields
                val container = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16), dp(8), dp(16), 0)
                }
                val editors = mutableMapOf<String, android.widget.EditText>()
                val switches = mutableMapOf<String, androidx.appcompat.widget.SwitchCompat>()
                var lastCategory = ""

                for (item in items) {
                    if (item.category != lastCategory) {
                        lastCategory = item.category
                        container.addView(TextView(this).apply {
                            text = item.category.uppercase()
                            setTextColor(0xFF4A6580.toInt())
                            textSize = 11f
                            setTypeface(typeface, android.graphics.Typeface.BOLD)
                            setPadding(0, dp(12), 0, dp(4))
                        })
                    }
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        setPadding(0, dp(2), 0, dp(2))
                    }
                    row.addView(TextView(this).apply {
                        text = item.label
                        setTextColor(0xFF8FA4BC.toInt())
                        textSize = 13f
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    if (item.key in boolKeys) {
                        val sw = androidx.appcompat.widget.SwitchCompat(this).apply {
                            isChecked = item.value == "true" || item.value == "1"
                        }
                        switches[item.key] = sw
                        row.addView(sw)
                    } else {
                        val editText = android.widget.EditText(this).apply {
                            setText(item.value)
                            setTextColor(0xFFE8C14E.toInt())
                            textSize = 13f
                            setSingleLine()
                            setBackgroundColor(0xFF0A1420.toInt())
                            setPadding(dp(8), dp(4), dp(8), dp(4))
                            layoutParams = LinearLayout.LayoutParams(dp(100), LinearLayout.LayoutParams.WRAP_CONTENT)
                        }
                        editors[item.key] = editText
                        row.addView(editText)
                    }
                    container.addView(row)
                }

                // Add Android settings as read-only info
                if (androidSettings != null) {
                    container.addView(TextView(this).apply {
                        text = "ANDROID SYSTEM (read-only)"
                        setTextColor(0xFF4A6580.toInt())
                        textSize = 11f
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setPadding(0, dp(16), 0, dp(4))
                    })
                    val sysItems = listOf(
                        "Brightness" to androidSettings.optInt("screen_brightness", -1).toString(),
                        "Volume" to androidSettings.optInt("volume_music", -1).toString(),
                        "WiFi ADB" to androidSettings.optBoolean("wifi_adb_enabled", false).toString(),
                        "Write Settings" to androidSettings.optBoolean("write_settings_granted", false).toString(),
                        "Photo Permission" to androidSettings.optBoolean("photo_permission_granted", false).toString(),
                    )
                    for ((label, value) in sysItems) {
                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            setPadding(0, dp(2), 0, dp(2))
                        }
                        row.addView(TextView(this).apply {
                            text = label
                            setTextColor(0xFF5A7089.toInt())
                            textSize = 12f
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        row.addView(TextView(this).apply {
                            text = value
                            setTextColor(0xFF7F92A9.toInt())
                            textSize = 12f
                        })
                        container.addView(row)
                    }
                }

                val scroll = android.widget.ScrollView(this).apply {
                    addView(container)
                }

                AlertDialog.Builder(this)
                    .setTitle("${frame.name} Settings")
                    .setView(scroll)
                    .setPositiveButton("Save Changes") { _, _ ->
                        val changed = mutableMapOf<String, String>()
                        for ((key, editor) in editors) {
                            val newVal = editor.text.toString()
                            val original = appSettings.optString(key)
                            if (newVal != original) changed[key] = newVal
                        }
                        for ((key, sw) in switches) {
                            val newVal = if (sw.isChecked) "true" else "false"
                            val original = appSettings.optString(key)
                            if (newVal != original) changed[key] = newVal
                        }
                        if (changed.isEmpty()) {
                            setStatus("No settings changed.", StatusTone.Neutral)
                            return@setPositiveButton
                        }
                        setStatus("Saving ${changed.size} setting(s) to ${frame.name}...", StatusTone.Warning)
                        Thread {
                            val ok = FrameApiClient.setSettings(frame, changed)
                            runOnUiThread {
                                if (ok) {
                                    setStatus("Saved: ${changed.keys.joinToString(", ")}", StatusTone.Success)
                                    refreshDashboard()
                                } else {
                                    setStatus("Failed to save settings to ${frame.name}.", StatusTone.Error)
                                }
                            }
                        }.start()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }.start()
    }

    private fun showSystemControls(frame: FrameProfile) {
        val items = arrayOf(
            "Reboot Frame",
            "Restart App",
            "Set Brightness",
            "Set Volume",
            "Toggle WiFi ADB",
        )
        AlertDialog.Builder(this)
            .setTitle("${frame.name} System")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> confirmAndExecute(frame, "Reboot ${frame.name}?", "/api/system/reboot")
                    1 -> performFrameAction(frame, "Restarting app on ${frame.name}...", "/api/system/restart-app")
                    2 -> showNumberInput(frame, "Set Brightness", "value", 0, 255, "/api/brightness")
                    3 -> showNumberInput(frame, "Set Volume", "value", 0, 100, "/api/volume")
                    4 -> {
                        Thread {
                            val info = FrameApiClient.fetchAndroidSettings(frame)
                            val adbOn = info?.optBoolean("wifi_adb_enabled", false) == true
                            val body = """{"enable":${!adbOn}}""".toByteArray(Charsets.UTF_8)
                            val result = FrameApiClient.postAction(frame, "/api/system/adb-wifi", body, "application/json")
                            runOnUiThread {
                                if (result.success) {
                                    setStatus("WiFi ADB ${if (!adbOn) "enabled" else "disabled"} on ${frame.name}.", StatusTone.Success)
                                } else {
                                    setStatus(result.error ?: "Failed", StatusTone.Error)
                                }
                            }
                        }.start()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmAndExecute(frame: FrameProfile, message: String, path: String) {
        AlertDialog.Builder(this)
            .setTitle("Confirm")
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ ->
                performFrameAction(frame, "Executing on ${frame.name}...", path)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showNumberInput(frame: FrameProfile, title: String, key: String, min: Int, max: Int, path: String) {
        val input = android.widget.EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            hint = "$min — $max"
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Set") { _, _ ->
                val value = input.text.toString().toIntOrNull()?.coerceIn(min, max) ?: return@setPositiveButton
                val body = """{"$key":$value}""".toByteArray(Charsets.UTF_8)
                Thread {
                    val result = FrameApiClient.postAction(frame, path, body, "application/json")
                    runOnUiThread {
                        if (result.success) {
                            setStatus("$title: $value on ${frame.name}", StatusTone.Success)
                        } else {
                            setStatus(result.error ?: "Failed", StatusTone.Error)
                        }
                    }
                }.start()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performFrameAction(frame: FrameProfile, inFlightMessage: String, path: String) {
        setStatus(inFlightMessage, StatusTone.Neutral)
        Thread {
            val result = FrameApiClient.postAction(frame, path)
            runOnUiThread {
                if (result.success) {
                    setStatus(result.message ?: "${frame.name} updated.", StatusTone.Success)
                    frame.lastSeenAt = System.currentTimeMillis()
                    frame.lastError = null
                    FrameStore.save(this, frameLibrary)
                    renderSavedFrames()
                    updateSelectedFrameSummary()
                } else {
                    setStatus(result.error ?: "The frame rejected that action.", StatusTone.Error)
                }
            }
        }.start()
    }

    private fun showIdentityDialog() {
        val identity = PairingClient.buildIdentity(this)
        val message = buildString {
            append("Phone Name: ${identity.phoneName}")
            append("\nPhone ID: ${identity.phoneId}")
            append("\nApp Cert Hash: ${identity.appCertHash}")
            append("\nManufacturer: ${identity.fingerprint.optString("manufacturer")}")
            append("\nModel: ${identity.fingerprint.optString("model")}")
            append("\nOS: ${identity.fingerprint.optString("os_version")}")
            append("\nSDK: ${identity.fingerprint.optInt("sdk_int")}")
        }
        AlertDialog.Builder(this)
            .setTitle("Phone Identity")
            .setMessage(message)
            .setNeutralButton("Copy Phone ID") { _, _ ->
                copyToClipboard("Phone ID", identity.phoneId)
            }
            .setPositiveButton("Close", null)
            .show()
    }

    /**
     * Falcon relay is the optional cloud path that delivers photos when the phone and frame
     * aren't on the same LAN. Devices self-register automatically, but relay *delivery* will
     * move to an approval model — this explains that and offers a request path (coming soon).
     */
    private fun showFalconAccessDialog() {
        val message = """
            The Falcon relay lets you send photos to your frame when your phone and the frame
            aren't on the same Wi-Fi network — the photo hops through falcontechnix.com instead
            of going direct.

            This device registers itself automatically; no key to copy or paste. Direct LAN
            transfers never touch the relay and always work without it.

            Relay delivery is moving to an approval model to keep the service healthy. Applying
            for relay access is coming soon — for now, local transfers are unaffected.
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle("Falcon Relay Access")
            .setMessage(message)
            .setPositiveButton("Request access (coming soon)") { _, _ ->
                setStatus("Falcon relay applications aren't open yet — check back soon.", StatusTone.Neutral)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showHelpDialog() {
        val message = """
            1. Save or discover a frame, then make it active.
            2. Use Pair Active Frame while the frame is in Link Mode to store secure credentials on this phone.
            3. Send Photos opens Android's pickers, including Google Photos when installed.
            4. Active Controls can switch weather/photo mode, reload the display, toggle night mode, and jump to named screens.
            5. Saved frame menus give you the full management surface: send, pair, inspect, edit, clear pairing, or remove.
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle("How Freemeo Link Works")
            .setMessage(message)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun refreshSavedFramesHealth() {
        if (frameLibrary.frames.isEmpty()) {
            renderSavedFrames()
            return
        }

        setStatus("Refreshing ${frameLibrary.frames.size} saved frame(s)...", StatusTone.Neutral)
        Thread {
            frameLibrary.frames.forEach { frame ->
                val result = FrameApiClient.probe(frame.host, frame.port)
                applyProbeToFrame(frame, result)
                if (result.reachable && PairingStore.hasSharedSecret(this, frame.id)) {
                    try {
                        if (PairingClient.verifyPairing(this, frame)) {
                            frame.lastPairVerifiedAt = System.currentTimeMillis()
                            frame.lastPairingError = null
                        } else {
                            frame.lastPairingError = "Frame no longer recognizes this pairing."
                        }
                    } catch (e: Exception) {
                        frame.lastPairingError = e.message ?: "Pair verification failed"
                    }
                }
            }
            FrameStore.save(this, frameLibrary)
            runOnUiThread {
                renderSavedFrames()
                updatePairingSummary()
                updateSelectedFrameSummary()
                if (frameLibrary.frames.none { it.lastError != null || it.lastPairingError != null }) {
                    setStatus("Saved frames refreshed.", StatusTone.Success)
                } else {
                    setStatus("Some saved frames are offline or have pairing issues.", StatusTone.Warning)
                }
            }
        }.start()
    }

    private fun scanLocalNetwork() {
        if (scanning) return
        val network = localIpv4Info()
        if (network == null) {
            discoveryStatusText.text = "Could not determine the active local IPv4 network for scanning."
            return
        }

        val targets = buildScanTargets(network)
        if (targets.isEmpty()) {
            discoveryStatusText.text = "No scan targets available for ${network.address}/${network.prefixLength}."
            return
        }

        scanning = true
        buttonScanNetwork.isEnabled = false
        discoveryStatusText.text = "Scanning ${targets.size} host(s) on ${network.address}/${network.prefixLength}..."
        renderDiscoveredFrames(emptyList())

        Thread {
            val found = Collections.synchronizedList(mutableListOf<FrameProbeResult>())
            val executor = Executors.newFixedThreadPool(24)
            val completed = AtomicInteger(0)

            targets.forEach { host ->
                executor.execute {
                    val result = FrameApiClient.probe(host, DEFAULT_PORT)
                    if (result.reachable) {
                        found += result
                    }
                    val done = completed.incrementAndGet()
                    if (done % 12 == 0 || done == targets.size) {
                        runOnUiThread {
                            discoveryStatusText.text =
                                "Scanning $done/${targets.size} hosts on ${network.address}/${network.prefixLength}..."
                        }
                    }
                }
            }

            executor.shutdown()
            if (!executor.awaitTermination(25, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }

            val unique = found
                .distinctBy { "${it.host}:${it.port}" }
                .sortedBy { it.host }

            runOnUiThread {
                scanning = false
                buttonScanNetwork.isEnabled = true
                discoveryStatusText.text = if (unique.isEmpty()) {
                    "Scan finished. No frames responded on ${network.address}/${network.prefixLength}."
                } else {
                    "Scan finished. Found ${unique.size} live frame(s)."
                }
                renderDiscoveredFrames(unique)
            }
        }.start()
    }

    private fun sendPhotos(uris: List<Uri>, target: FrameProfile) {
        if (!target.ownership.allowSendPhotos) {
            setStatus(
                "${target.name} is set to ${target.ownership.label}. Sending photos is blocked.",
                StatusTone.Warning,
            )
            return
        }
        if (sending || uris.isEmpty()) return
        sending = true
        buttonPickPhotos.isEnabled = false
        transferStartMs = 0L
        transferLastCurrent = 0
        transferLastTotal = uris.size
        transferCard.visibility = View.VISIBLE
        transferTitle.text = "Transferring Photos"
        transferTitle.setTextColor(0xFFE8C14E.toInt())
        transferBar.progress = 0
        transferFraction.text = "0 / ${uris.size}  (0%)"
        transferSentTv.text = "✓ 0 sent"
        transferFailedTv.text = "✗ 0 failed"
        transferFailedTv.setTextColor(0xFF4A6580.toInt())
        transferSkippedTv.text = "↩ 0 skipped"
        transferEta.text = ""
        transferCurrent.text = "Preparing…"
        transferElapsed.text = "00:00"
        pendingShareUris = emptyList()
        setStatus("Starting transfer of ${uris.size} photo(s) to ${target.name}…", StatusTone.Warning)

        // A transfer can start from any tab (share sheet, sync-all) and the card can sit
        // below the fold — surface the Dashboard and scroll the card into view.
        bottomNav.selectedItemId = R.id.nav_dashboard
        dashboardScroll.post { dashboardScroll.smoothScrollTo(0, transferCard.top) }

        // Persist URI read permissions so the foreground service can access them
        uris.forEach { uri ->
            runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }

        val svcIntent = Intent(this, PhotoTransferService::class.java).apply {
            action = PhotoTransferService.ACTION_START
            putStringArrayListExtra(PhotoTransferService.EXTRA_URIS, ArrayList(uris.map { it.toString() }))
            putExtra(PhotoTransferService.EXTRA_FRAME_ID, target.id)
        }
        // API 26+ requires startForegroundService() for services that become foreground;
        // using startService() would cause the OS to kill it before startForeground() is called.
        androidx.core.content.ContextCompat.startForegroundService(this, svcIntent)
    }

    private fun queryFileSize(uri: Uri): Long = try {
        contentResolver.query(uri,
            arrayOf(android.provider.MediaStore.MediaColumns.SIZE), null, null, null)
            ?.use { if (it.moveToFirst()) it.getLong(0) else 0L } ?: 0L
    } catch (_: Exception) { 0L }

    private fun fmtBytes(n: Long): String = when {
        n >= 1_048_576L -> "%.1f MB".format(n / 1_048_576.0)
        n >= 1_024L     -> "${n / 1024} KB"
        else            -> "$n B"
    }

    fun syncAllPhotos(target: FrameProfile) {
        if (sending) return
        val cols = arrayOf(
            android.provider.MediaStore.Images.Media._ID,
            android.provider.MediaStore.Images.Media.SIZE,
        )
        val cursor = contentResolver.query(
            android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            cols, null, null,
            "${android.provider.MediaStore.Images.Media.DATE_TAKEN} DESC",
        ) ?: return
        val uris = mutableListOf<Uri>()
        cursor.use {
            val idCol = it.getColumnIndexOrThrow(android.provider.MediaStore.Images.Media._ID)
            while (it.moveToNext()) {
                val id = it.getLong(idCol)
                uris += android.content.ContentUris.withAppendedId(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id
                )
            }
        }
        if (uris.isEmpty()) { setStatus("No photos found in gallery", StatusTone.Warning); return }
        sendPhotos(uris, target)
    }

    private fun renderSavedFrames() {
        savedFramesContainer.removeAllViews()
        if (frameLibrary.frames.isEmpty()) {
            savedFramesContainer.addView(buildEmptyState("No saved frames yet. Add one manually or scan the network."))
            updateSelectedFrameSummary()
            return
        }

        frameLibrary.frames.forEachIndexed { index, frame ->
            savedFramesContainer.addView(buildSavedFrameCard(frame))
            if (index < frameLibrary.frames.lastIndex) {
                savedFramesContainer.addView(buildSpacer())
            }
        }
        updateSelectedFrameSummary()
    }

    private fun renderDiscoveredFrames(results: List<FrameProbeResult>) {
        discoveredFramesContainer.removeAllViews()
        if (results.isEmpty()) {
            discoveredFramesContainer.addView(buildEmptyState("No discovered frames yet. Use Scan Network to probe the local subnet."))
            return
        }

        results.forEachIndexed { index, result ->
            discoveredFramesContainer.addView(buildDiscoveredFrameCard(result))
            if (index < results.lastIndex) {
                discoveredFramesContainer.addView(buildSpacer())
            }
        }
    }

    private fun activateFrame(frame: FrameProfile, announce: Boolean = false) {
        frameLibrary.activeFrameId = frame.id
        FrameStore.save(this, frameLibrary)
        renderSavedFrames()
        updatePairingSummary()
        refreshDashboard()
        if (pendingShareUris.isNotEmpty()) {
            sendPendingPhotosIfPossible()
        }
        if (announce) {
            setStatus("${frame.name} is now the active target.", StatusTone.Success)
        }
    }

    private fun startSendFlow(frame: FrameProfile) {
        if (!frame.ownership.allowSendPhotos) {
            setStatus(
                "${frame.name} is set to ${frame.ownership.label}. Switch ownership to Family or My Frame to send photos.",
                StatusTone.Warning,
            )
            return
        }
        activateFrame(frame)
        openPhotoSourcePicker()
    }

    private fun saveDiscoveredFrame(result: FrameProbeResult, makeActive: Boolean = true): FrameProfile {
        val existing = frameLibrary.frames.firstOrNull {
            it.host.equals(result.host, ignoreCase = true) && it.port == result.port
        }
        val profile = existing ?: FrameProfile(
            name = result.city?.let { "$it Frame" } ?: "Frame ${frameLibrary.frames.size + 1}",
            host = result.host,
            port = result.port,
        ).also {
            frameLibrary.frames += it
        }

        applyProbeToFrame(profile, result)
        if (makeActive) {
            frameLibrary.activeFrameId = profile.id
        }
        FrameStore.save(this, frameLibrary)
        renderSavedFrames()
        return profile
    }

    private fun loadFrameDiagnostics(frame: FrameProfile) {
        setStatus("Loading diagnostics for ${frame.name}...", StatusTone.Neutral)
        Thread {
            val status = FrameApiClient.fetchStatus(frame)
            val config = FrameApiClient.fetchConfig(frame)
            val screens = FrameApiClient.fetchScreens(frame)
            runOnUiThread {
                showFrameDiagnosticsDialog(frame, status, config, screens)
            }
        }.start()
    }

    private fun checkDiscoveredFrame(result: FrameProbeResult) {
        setStatus("Checking ${result.host}:${result.port}...", StatusTone.Neutral)
        Thread {
            val refreshed = FrameApiClient.probe(result.host, result.port)
            runOnUiThread {
                if (refreshed.reachable) {
                    setStatus("${refreshed.host}:${refreshed.port} is still responding.", StatusTone.Success)
                } else {
                    setStatus("${result.host}:${result.port} is no longer responding.", StatusTone.Warning)
                }
            }
        }.start()
    }

    private fun showSavedFrameMenu(anchor: View, frame: FrameProfile) {
        val popup = PopupMenu(this, anchor)
        val isActive = frame.id == frameLibrary.activeFrameId
        if (!isActive) {
            popup.menu.add(0, 1, 0, "Use as Active Target")
        }
        popup.menu.add(0, 2, 1, "Check Connection")
        popup.menu.add(0, 3, 2, if (PairingStore.hasSharedSecret(this, frame.id)) "Re-pair Frame" else "Pair Frame")
        popup.menu.add(0, 4, 3, "Open Controls")
        popup.menu.add(0, 5, 4, "View Diagnostics")
        popup.menu.add(0, 6, 5, "Edit Details")
        popup.menu.add(0, 10, 5, "Ownership (${frame.ownership.label})")
        if (PairingStore.hasSharedSecret(this, frame.id)) {
            popup.menu.add(0, 7, 6, "Clear Pairing")
        }
        val uploadCount = UploadHistory.sentCount(this, frame.id)
        if (uploadCount > 0) {
            popup.menu.add(0, 9, 7, "Clear Upload History ($uploadCount)")
        }
        popup.menu.add(0, 8, 8, "Remove Frame")

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> activateFrame(frame, announce = true)
                2 -> probeSingleFrame(frame)
                3 -> {
                    activateFrame(frame)
                    performLanPairing(frame.host, frame.port, frame.name)
                }
                4 -> showFrameControlDialog(frame)
                5 -> loadFrameDiagnostics(frame)
                6 -> {
                    fillManualEditor(frame.name, frame.host, frame.port, frame.id)
                    setStatus("Editing ${frame.name}. Update the fields, then save.", StatusTone.Neutral)
                }
                10 -> showOwnershipPickerDialog(frame)
                7 -> showClearPairingDialog(frame)
                8 -> showDeleteFrameDialog(frame)
                9 -> {
                    UploadHistory.clear(this, frame.id)
                    renderSavedFrames()
                    setStatus("Upload history cleared for ${frame.name}.", StatusTone.Neutral)
                }
            }
            true
        }
        popup.show()
    }

    private fun showDiscoveredFrameMenu(anchor: View, result: FrameProbeResult) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, 1, 0, "Save to Directory")
        popup.menu.add(0, 2, 1, "Pair This Frame")
        popup.menu.add(0, 3, 2, "Fill Manual Form")
        popup.menu.add(0, 4, 3, "Copy Host")
        popup.menu.add(0, 5, 4, "Check Again")

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> {
                    val profile = saveDiscoveredFrame(result, makeActive = true)
                    setStatus("${profile.name} saved from discovery.", StatusTone.Success)
                }
                2 -> performLanPairing(result.host, result.port, result.city?.let { "$it Frame" })
                3 -> {
                    fillManualEditor(
                        name = result.city?.let { "$it Frame" } ?: "",
                        host = result.host,
                        port = result.port,
                    )
                    setStatus("Discovery filled the manual frame form.", StatusTone.Neutral)
                }
                4 -> copyToClipboard("Frame host", "${result.host}:${result.port}")
                5 -> checkDiscoveredFrame(result)
            }
            true
        }
        popup.show()
    }

    private fun showClearPairingDialog(frame: FrameProfile) {
        AlertDialog.Builder(this)
            .setTitle("Clear Pairing")
            .setMessage("Remove the stored secure pairing for ${frame.name}? You can keep the frame entry and pair again later.")
            .setPositiveButton("Clear") { _, _ ->
                PairingStore.clearSharedSecret(this, frame.id)
                frame.permissions.clear()
                frame.lastPairVerifiedAt = 0L
                frame.lastPairingError = null
                FrameStore.save(this, frameLibrary)
                renderSavedFrames()
                updatePairingSummary()
                setStatus("Stored pairing cleared for ${frame.name}.", StatusTone.Neutral)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteFrameDialog(frame: FrameProfile) {
        AlertDialog.Builder(this)
            .setTitle("Remove Frame")
            .setMessage("Remove ${frame.name} from this phone? This deletes the saved target and any stored pairing secret for it.")
            .setPositiveButton("Remove") { _, _ ->
                PairingStore.clearSharedSecret(this, frame.id)
                frameLibrary.frames.removeAll { it.id == frame.id }
                if (frameLibrary.activeFrameId == frame.id) {
                    frameLibrary.activeFrameId = frameLibrary.frames.firstOrNull()?.id
                }
                FrameStore.save(this, frameLibrary)
                renderSavedFrames()
                updatePairingSummary()
                setStatus("${frame.name} removed.", StatusTone.Neutral)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun buildSavedFrameCard(frame: FrameProfile): View {
        val isActive = frame.id == frameLibrary.activeFrameId
        val card = MaterialCardView(this).apply {
            radius = dp(18).toFloat()
            strokeWidth = dp(1)
            strokeColor = if (isActive) CARD_BORDER_ACTIVE else CARD_BORDER
            setCardBackgroundColor(if (isActive) CARD_BG else CARD_BG_MUTED)
            cardElevation = 0f
            useCompatPadding = false
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        card.addView(content)

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        content.addView(headerRow)

        headerRow.addView(TextView(this).apply {
            text = frame.name
            setTextColor(0xFFF4F8FC.toInt())
            textSize = 17f
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })

        headerRow.addView(buildActionButton("Manage") {
        }.apply {
            setOnClickListener { showSavedFrameMenu(this, frame) }
        })

        content.addView(TextView(this).apply {
            text = "${frame.host}:${frame.port}"
            setTextColor(0xFFA5B8CF.toInt())
            textSize = 13f
            setPadding(0, dp(4), 0, 0)
        })
        content.addView(createChipRow(frame))
        content.addView(TextView(this).apply {
            text = frameDetailText(frame)
            setTextColor(0xFF91A4BA.toInt())
            textSize = 12f
            setPadding(0, dp(10), 0, 0)
        })

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(ACTION_ROW_GAP_DP), 0, 0)
        }
        content.addView(actions)

        actions.addView(buildActionButton(if (isActive) "Active" else "Use") {
            activateFrame(frame, announce = true)
        }.apply { isEnabled = !isActive })

        actions.addView(buildActionButton("Send") {
            startSendFlow(frame)
        }.apply {
            isEnabled = frame.ownership.allowSendPhotos
            alpha = if (frame.ownership.allowSendPhotos) 1f else 0.45f
            setMargins(start = dp(ACTION_ROW_GAP_DP))
        })

        actions.addView(buildActionButton("Check") {
            probeSingleFrame(frame)
        }.apply { setMargins(start = dp(ACTION_ROW_GAP_DP)) })

        return card
    }

    private fun buildDiscoveredFrameCard(result: FrameProbeResult): View {
        val card = MaterialCardView(this).apply {
            radius = dp(18).toFloat()
            strokeWidth = dp(1)
            strokeColor = CARD_BORDER
            setCardBackgroundColor(CARD_BG_MUTED)
            cardElevation = 0f
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        card.addView(content)

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        content.addView(headerRow)

        headerRow.addView(TextView(this).apply {
            text = result.city?.let { "$it Frame" } ?: "Discovered Frame"
            setTextColor(0xFFF4F8FC.toInt())
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })

        headerRow.addView(buildActionButton("Manage") {
        }.apply {
            setOnClickListener { showDiscoveredFrameMenu(this, result) }
        })

        content.addView(TextView(this).apply {
            text = "${result.host}:${result.port}"
            setTextColor(0xFFA5B8CF.toInt())
            textSize = 13f
            setPadding(0, dp(4), 0, 0)
        })
        content.addView(TextView(this).apply {
            text = buildString {
                append("Frame API responded")
                result.version?.let { append(" · v$it") }
                if (!result.temp.isNullOrBlank()) append(" · ${result.temp}°")
                if (!result.city.isNullOrBlank()) append(" · ${result.city}")
            }
            setTextColor(0xFF91A4BA.toInt())
            textSize = 12f
            setPadding(0, dp(10), 0, 0)
        })

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(ACTION_ROW_GAP_DP), 0, 0)
        }
        content.addView(actions)

        actions.addView(buildActionButton("Save") {
            val profile = saveDiscoveredFrame(result, makeActive = true)
            setStatus("${profile.name} saved from discovery.", StatusTone.Success)
        })

        actions.addView(buildActionButton("Pair") {
            performLanPairing(result.host, result.port, result.city?.let { "$it Frame" })
        }.apply { setMargins(start = dp(ACTION_ROW_GAP_DP)) })

        actions.addView(buildActionButton("Check") {
            checkDiscoveredFrame(result)
        }.apply { setMargins(start = dp(ACTION_ROW_GAP_DP)) })

        return card
    }

    private fun createChipRow(frame: FrameProfile): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), 0, 0)
        }

        val statusChip = createChip(
            text = if (frame.lastError == null && frame.lastSeenAt > 0L) "Reachable" else "Offline",
            bgColor = if (frame.lastError == null && frame.lastSeenAt > 0L) CHIP_BG_OK else CHIP_BG_ERROR,
        )
        row.addView(statusChip)

        val ownerBg = when (frame.ownership) {
            FrameOwnership.MINE -> CHIP_BG_OK
            FrameOwnership.FAMILY -> CHIP_BG_IDLE
            FrameOwnership.FRIEND -> CHIP_BG_WARN
        }
        val ownerLabel = when (frame.ownership) {
            FrameOwnership.MINE -> "Mine"
            FrameOwnership.FAMILY -> "Family"
            FrameOwnership.FRIEND -> "Friend · No Send"
        }
        row.addView(createChip(ownerLabel, ownerBg).apply { setMargins(start = dp(8)) })

        val pairingChip = when {
            PairingStore.hasSharedSecret(this, frame.id) && frame.lastPairingError.isNullOrBlank() ->
                createChip("Paired", CHIP_BG_OK)
            PairingStore.hasSharedSecret(this, frame.id) ->
                createChip("Pair Issue", CHIP_BG_WARN)
            else -> createChip("Unpaired", CHIP_BG_IDLE)
        }
        row.addView(pairingChip.apply { setMargins(start = dp(8)) })

        frame.lastVersion?.let { version ->
            row.addView(createChip("v$version", CHIP_BG_IDLE).apply { setMargins(start = dp(8)) })
        }
        frame.lastCity?.let { city ->
            row.addView(createChip(city, CHIP_BG_IDLE).apply { setMargins(start = dp(8)) })
        }
        return row
    }

    private fun buildActionButton(text: String, onClick: () -> Unit): MaterialButton {
        return MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            this.text = text
            isAllCaps = false
            setTextColor(0xFFD5E0EC.toInt())
            strokeColor = ColorStateList.valueOf(0xFF37506A.toInt())
            cornerRadius = dp(14)
            minimumHeight = dp(40)
            minimumWidth = 0
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { onClick() }
        }
    }

    private fun createChip(text: String, bgColor: Int): TextView {
        return TextView(this).apply {
            this.text = text
            setTextColor(CHIP_TEXT)
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 11f)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = dp(8).toFloat()
            }
        }
    }

    private fun buildEmptyState(text: String): View {
        return TextView(this).apply {
            this.text = text
            setTextColor(0xFF7F92A9.toInt())
            textSize = 13f
            setPadding(0, dp(4), 0, dp(4))
        }
    }

    private fun buildSpacer(): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(10),
            )
        }
    }

    private fun showOwnershipPickerDialog(frame: FrameProfile) {
        val options = FrameOwnership.entries.toTypedArray()
        val labels = options.map { it.label }.toTypedArray()
        val currentIdx = options.indexOf(frame.ownership).coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("Ownership for ${frame.name}")
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                val chosen = options[which]
                frame.ownership = chosen
                if (!chosen.allowLink && PairingStore.hasSharedSecret(this, frame.id)) {
                    PairingStore.clearSharedSecret(this, frame.id)
                    frame.pairedAt = 0L
                    frame.lastPairVerifiedAt = 0L
                }
                FrameStore.save(this, frameLibrary)
                renderSavedFrames()
                updatePairingSummary()
                setStatus("${frame.name} set to ${chosen.label}.", StatusTone.Success)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun probeSingleFrame(frame: FrameProfile) {
        setStatus("Checking ${frame.name}...", StatusTone.Neutral)
        Thread {
            val result = FrameApiClient.probe(frame.host, frame.port)
            applyProbeToFrame(frame, result)
            if (result.reachable && PairingStore.hasSharedSecret(this, frame.id)) {
                try {
                    if (PairingClient.verifyPairing(this, frame)) {
                        frame.lastPairVerifiedAt = System.currentTimeMillis()
                        frame.lastPairingError = null
                    } else {
                        frame.lastPairingError = "Frame no longer recognizes this pairing."
                    }
                } catch (e: Exception) {
                    frame.lastPairingError = e.message ?: "Pair verification failed"
                }
            }
            FrameStore.save(this, frameLibrary)
            runOnUiThread {
                renderSavedFrames()
                updatePairingSummary()
                updateSelectedFrameSummary()
                if (result.reachable) {
                    setStatus("${frame.name} responded on ${frame.host}:${frame.port}.", StatusTone.Success)
                } else {
                    setStatus("${frame.name} is unreachable: ${result.error}", StatusTone.Error)
                }
            }
        }.start()
    }

    private fun applyProbeToFrame(frame: FrameProfile, result: FrameProbeResult) {
        if (!PairingStore.hasSharedSecret(this, frame.id)) {
            frame.lastPairingError = null
        }
        if (result.reachable) {
            frame.lastVersion = result.version
            frame.lastTemp = result.temp
            frame.lastCity = result.city
            frame.deviceId = result.deviceId ?: frame.deviceId
            frame.lastSeenAt = System.currentTimeMillis()
            frame.lastError = null
        } else {
            frame.lastError = result.error
        }
    }

    private fun updateSelectedFrameSummary() {
        val active = activeFrame()
        if (active == null) {
            activeFrameChip.text = "No frame selected"
            selectedFrameSummary.text = if (pendingShareUris.isEmpty()) {
                "Choose one saved frame to receive photos, pairing commands, and remote controls."
            } else {
                "${pendingShareUris.size} pending photo(s) are waiting for a target frame."
            }
            manualHintText.text = "Add manual IPs, update an existing frame, or save one from discovery. Broadcast addresses like .255 are invalid."
            savedFramesHint.text = "Saved frames are your permanent targets. Use Manage for pairing, controls, diagnostics, and cleanup."
            buttonPickPhotos.isEnabled = false
            buttonActiveControls.isEnabled = false
            updatePairingSummary()
            return
        }

        activeFrameChip.text = "Active · ${active.name}"
        selectedFrameSummary.text = buildString {
            append(active.name)
            append(" · ")
            append(active.host)
            append(":")
            append(active.port)
            active.lastVersion?.let { append(" · v$it") }
            if (!active.lastTemp.isNullOrBlank() && !active.lastCity.isNullOrBlank()) {
                append(" · ${active.lastTemp}° in ${active.lastCity}")
            }
            if (active.lastError == null && active.lastSeenAt > 0L) {
                append(" · online")
            }
            if (PairingStore.hasSharedSecret(this@MainActivity, active.id)) {
                append(" · paired")
            }
            if (pendingShareUris.isNotEmpty()) {
                append(" · ${pendingShareUris.size} pending photo(s)")
            }
        }
        manualHintText.text = if (PairingStore.hasSharedSecret(this, active.id)) {
            "Editing is optional. ${active.name} already has a secure pairing stored on this phone."
        } else {
            "Editing is optional. ${active.name} is active, but it still needs secure pairing for authenticated actions."
        }
        savedFramesHint.text = "Use selects the target, Send opens the picker, and Manage exposes pairing, controls, diagnostics, editing, and removal."
        buttonPickPhotos.isEnabled = !sending
        buttonActiveControls.isEnabled = !pairingInProgress
        updatePairingSummary()
    }

    private fun updatePairingSummary(overrideMessage: String? = null) {
        buttonPairFrame.text = if (activeFrame()?.let { PairingStore.hasSharedSecret(this, it.id) } == true) {
            "Re-pair Active Frame"
        } else {
            "Pair Active Frame"
        }

        if (pairingInProgress && overrideMessage == null) {
            return
        }
        if (overrideMessage != null) {
            pairingStatusText.text = overrideMessage
            return
        }

        val active = activeFrame()
        if (active == null) {
            pairingStatusText.text =
                "Scan a freemeo QR code into this app, or select a frame and start pairing over LAN."
            return
        }

        val paired = PairingStore.hasSharedSecret(this, active.id)
        pairingStatusText.text = when {
            paired && active.lastPairingError.isNullOrBlank() -> buildString {
                append("Paired as ")
                append(PairingClient.buildIdentity(this@MainActivity).phoneName)
                append(" to ")
                append(active.name)
                if (active.permissions.isNotEmpty()) {
                    append(" · ")
                    append(active.permissions.joinToString("/"))
                }
                if (active.lastPairVerifiedAt > 0L) {
                    append(" · verified ")
                    append(SimpleDateFormat("h:mm a", Locale.US).format(Date(active.lastPairVerifiedAt)))
                }
            }
            paired -> buildString {
                append("Stored pairing exists for ")
                append(active.name)
                append(", but the last verification failed.")
                active.lastPairingError?.let {
                    append("\n")
                    append(it)
                }
            }
            else -> "No secure pairing stored for ${active.name}. Use its QR link or tap Pair Active Frame on the same LAN."
        }
    }

    private fun updateNetworkSummary() {
        val info = localIpv4Info()
        val summary = if (info == null) {
            "No active IPv4 network detected."
        } else {
            "Local network: ${info.address}/${info.prefixLength} · direct frame uploads use HTTP on port $DEFAULT_PORT."
        }
        networkStatusText.text = summary
    }

    private fun localIpv4Info(): LocalIpv4Info? {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        // Prefer the physical Wi-Fi LAN interface and ignore VPN tunnels (tun0/wg/tailscale).
        for (net in cm.allNetworks) {
            val caps = cm.getNetworkCapabilities(net) ?: continue
            if (!caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)) continue
            if (caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN)) continue
            val props = cm.getLinkProperties(net) ?: continue
            props.linkAddresses.forEach { link ->
                val address = link.address
                if (address is Inet4Address && !address.isLoopbackAddress && address.isSiteLocalAddress) {
                    return LocalIpv4Info(address.hostAddress.orEmpty(), link.prefixLength)
                }
            }
        }

        val activeNetwork = cm.activeNetwork
        val activeCaps = cm.getNetworkCapabilities(activeNetwork)
        if (activeCaps == null || !activeCaps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN)) {
            val props = cm.getLinkProperties(activeNetwork)
            props?.linkAddresses?.forEach { link ->
                val address = link.address
                if (address is Inet4Address && !address.isLoopbackAddress && address.isSiteLocalAddress) {
                    return LocalIpv4Info(address.hostAddress.orEmpty(), link.prefixLength)
                }
            }
        }

        val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .sortedByDescending { it.name.startsWith("wlan") }
        interfaces.forEach { iface ->
            val name = iface.name.lowercase()
            if (!iface.isUp || iface.isLoopback || iface.isPointToPoint) return@forEach
            if (name.startsWith("tun") || name.startsWith("tap") || name.startsWith("ppp") ||
                name.startsWith("wg") || name.startsWith("tailscale") || name.startsWith("rmnet") ||
                name.startsWith("v4-rmnet") || name.startsWith("ccmni")
            ) {
                return@forEach
            }
            iface.inetAddresses.toList().forEach { address ->
                if (address is Inet4Address && !address.isLoopbackAddress && address.isSiteLocalAddress) {
                    return LocalIpv4Info(address.hostAddress.orEmpty(), 24)
                }
            }
        }
        return null
    }

    private fun buildScanTargets(network: LocalIpv4Info): List<String> {
        val local = ipv4ToLong(network.address)
        val prefix = network.prefixLength.takeIf { it in 24..30 } ?: 24
        val effectivePrefix = if (prefix < 24) 24 else prefix
        val hostCount = (1L shl (32 - effectivePrefix)).coerceAtMost(256L)
        val mask = if (effectivePrefix == 0) 0L else ((-1L shl (32 - effectivePrefix)) and 0xFFFFFFFFL)
        val networkBase = local and mask
        val currentHost = longToIpv4(local)

        val hosts = mutableListOf<String>()
        for (offset in 1 until hostCount - 1) {
            val host = longToIpv4(networkBase + offset)
            if (host != currentHost) {
                hosts += host
            }
        }
        return hosts
    }

    private fun ipv4ToLong(ip: String): Long {
        return ip.split('.').fold(0L) { acc, part -> (acc shl 8) + part.toLongOrNull().orZero() }
    }

    private fun longToIpv4(value: Long): String {
        return listOf(
            (value shr 24) and 0xFF,
            (value shr 16) and 0xFF,
            (value shr 8) and 0xFF,
            value and 0xFF,
        ).joinToString(".")
    }

    private fun sanitizeHost(raw: String): String {
        return raw.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
    }

    private fun refreshDashboard() {
        val frame = activeFrame()
        if (frame == null) {
            dashFrameName.text = "No frame selected"
            dashFrameSubtitle.text = "Add a frame in the Frames tab to get started"
            dashWeatherRow.visibility = View.GONE
            dashStatusRow.visibility = View.GONE
            dashHwCard.visibility = View.GONE
            return
        }
        dashFrameName.text = frame.name
        dashFrameSubtitle.text = "${frame.host}:${frame.port}"
        val uploadCount = UploadHistory.sentCount(this, frame.id)
        if (uploadCount > 0) {
            dashFrameSubtitle.text = "${frame.host}:${frame.port} · $uploadCount photos sent"
        }

        Thread {
            val status = FrameApiClient.fetchStatus(frame)
            val sysInfo = FrameApiClient.fetchSystemInfo(frame)
            val appSettings = FrameApiClient.fetchSettings(frame)
            runOnUiThread {
                if (status != null) {
                    // Weather
                    if (!status.temp.isNullOrBlank()) {
                        dashWeatherRow.visibility = View.VISIBLE
                        dashTemp.text = status.temp
                        dashCondition.text = status.condition ?: ""
                        val loc = listOfNotNull(status.city, status.state).joinToString(", ")
                        dashLocation.text = loc
                    } else {
                        dashWeatherRow.visibility = View.GONE
                    }
                    // Status chips
                    dashStatusRow.removeAllViews()
                    dashStatusRow.visibility = View.VISIBLE
                    dashStatusRow.addView(createChip(status.mode ?: "Unknown", CHIP_BG_OK))
                    dashStatusRow.addView(createChip(
                        if (status.nightMode) "Night" else "Day",
                        if (status.nightMode) CHIP_BG_WARN else CHIP_BG_IDLE
                    ).apply { setMargins(start = dp(6)) })
                    status.version?.let { v ->
                        dashStatusRow.addView(createChip("v$v", CHIP_BG_IDLE).apply { setMargins(start = dp(6)) })
                    }
                    status.engine?.let { e ->
                        dashStatusRow.addView(createChip(e, CHIP_BG_IDLE).apply { setMargins(start = dp(6)) })
                    }
                    if (PairingStore.hasSharedSecret(this@MainActivity, frame.id)) {
                        dashStatusRow.addView(createChip("Paired", CHIP_BG_OK).apply { setMargins(start = dp(6)) })
                    }
                }
                if (sysInfo != null) {
                    dashHwCard.visibility = View.VISIBLE
                    dashHwGrid.removeAllViews()
                    val rows = mutableListOf<Pair<String, String>>()
                    sysInfo.optString("model").takeIf { it.isNotBlank() }?.let { rows += "Device" to it }
                    sysInfo.optString("androidVersion").takeIf { it.isNotBlank() }?.let { rows += "Android" to "Android $it (SDK ${sysInfo.optInt("sdkVersion")})" }
                    val memFree = sysInfo.optInt("memoryFree", -1)
                    val memTotal = sysInfo.optInt("memoryTotal", -1)
                    if (memFree >= 0 && memTotal > 0) {
                        val pct = (memFree * 100) / memTotal
                        rows += "Memory" to "${memFree}MB / ${memTotal}MB ($pct% free)"
                    }
                    val diskFree = sysInfo.optDouble("diskFreeGB", -1.0)
                    val diskTotal = sysInfo.optDouble("diskTotalGB", -1.0)
                    if (diskFree >= 0 && diskTotal > 0) {
                        rows += "Storage" to "%.1fGB / %.1fGB free".format(diskFree, diskTotal)
                    }
                    val uptime = sysInfo.optLong("uptime", -1)
                    if (uptime > 0) {
                        val hours = uptime / 3600
                        val mins = (uptime % 3600) / 60
                        rows += "Uptime" to "${hours}h ${mins}m"
                    }
                    sysInfo.optString("wifiSSID").takeIf { it.isNotBlank() }?.let { ssid ->
                        val signal = sysInfo.optInt("wifiSignal", 0)
                        rows += "WiFi" to "$ssid (${signal}dBm)"
                    }
                    sysInfo.optString("ipAddress").takeIf { it.isNotBlank() }?.let { rows += "IP" to it }
                    for ((label, value) in rows) {
                        dashHwGrid.addView(buildStatRow(label, value))
                    }
                } else {
                    dashHwCard.visibility = View.GONE
                }

                // Quick slideshow settings
                if (appSettings != null) {
                    dashQuickSettingsCard.visibility = View.VISIBLE
                    dashQuickSettingsGrid.removeAllViews()
                    val targetFrame = frame

                    fun addToggle(label: String, key: String, current: String) {
                        val isOn = current == "true" || current == "1"
                        val row = LinearLayout(this@MainActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = android.view.Gravity.CENTER_VERTICAL
                            setPadding(0, dp(2), 0, dp(2))
                        }
                        row.addView(TextView(this@MainActivity).apply {
                            text = label
                            setTextColor(0xFF8FA4BC.toInt())
                            textSize = 13f
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        row.addView(com.google.android.material.switchmaterial.SwitchMaterial(this@MainActivity).apply {
                            isChecked = isOn
                            thumbTintList = android.content.res.ColorStateList(
                                arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                                intArrayOf(0xFF70D58A.toInt(), 0xFF3B5068.toInt())
                            )
                            trackTintList = android.content.res.ColorStateList(
                                arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                                intArrayOf(0xFF143020.toInt(), 0xFF0D1B2A.toInt())
                            )
                            setOnCheckedChangeListener { _, checked ->
                                val newVal = if (checked) "true" else "false"
                                Thread {
                                    FrameApiClient.setSettings(targetFrame, mapOf(key to newVal))
                                }.start()
                            }
                        })
                        dashQuickSettingsGrid.addView(row)
                    }

                    fun addValue(label: String, key: String, current: String, suffix: String = "") {
                        val row = LinearLayout(this@MainActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = android.view.Gravity.CENTER_VERTICAL
                            setPadding(0, dp(3), 0, dp(3))
                        }
                        row.addView(TextView(this@MainActivity).apply {
                            text = label
                            setTextColor(0xFF8FA4BC.toInt())
                            textSize = 13f
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        row.addView(TextView(this@MainActivity).apply {
                            text = "$current$suffix"
                            setTextColor(0xFFE8C14E.toInt())
                            textSize = 13f
                            setTypeface(typeface, android.graphics.Typeface.BOLD)
                            setOnClickListener {
                                val input = android.widget.EditText(this@MainActivity).apply {
                                    setText(current)
                                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                                    setPadding(dp(16), dp(8), dp(16), dp(8))
                                }
                                AlertDialog.Builder(this@MainActivity)
                                    .setTitle(label)
                                    .setView(input)
                                    .setPositiveButton("Save") { _, _ ->
                                        val v = input.text.toString().trim()
                                        if (v.isNotEmpty()) {
                                            Thread {
                                                FrameApiClient.setSettings(targetFrame, mapOf(key to v))
                                                runOnUiThread { refreshDashboard() }
                                            }.start()
                                        }
                                    }
                                    .setNegativeButton("Cancel", null)
                                    .show()
                            }
                        })
                        dashQuickSettingsGrid.addView(row)
                    }

                    addToggle("Photos Enabled", "photos_enabled", appSettings.optString("photos_enabled", "false"))
                    addValue("Photo Duration", "photo_duration", appSettings.optString("photo_duration", "7"), "s")
                    addValue("Display Speed", "display_speed", appSettings.optString("display_speed", "1.25"), "x")
                    addToggle("Collage Enabled", "photo_collage_enabled", appSettings.optString("photo_collage_enabled", "true"))
                    addToggle("Music", "music_enabled", appSettings.optString("music_enabled", "1"))
                    addToggle("TTS", "tts_enabled", appSettings.optString("tts_enabled", "true"))
                    addToggle("Night Mode", "night_mode_enabled", appSettings.optString("night_mode_enabled", "true"))
                    addValue("Clock Opacity", "clock_opacity", appSettings.optString("clock_opacity", "85"), "%")
                } else {
                    dashQuickSettingsCard.visibility = View.GONE
                }
            }
        }.start()
    }

    private fun buildStatRow(label: String, value: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, dp(4))
            addView(TextView(this@MainActivity).apply {
                text = label
                setTextColor(0xFF7F92A9.toInt())
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(dp(70), LinearLayout.LayoutParams.WRAP_CONTENT)
            })
            addView(TextView(this@MainActivity).apply {
                text = value
                setTextColor(0xFFD5E0EC.toInt())
                textSize = 12f
            })
        }
    }

    private fun activeFrame(): FrameProfile? {
        return frameLibrary.frames.firstOrNull { it.id == frameLibrary.activeFrameId }
            ?: frameLibrary.frames.firstOrNull()
    }

    private fun frameDetailText(frame: FrameProfile): String {
        return when {
            !frame.lastPairingError.isNullOrBlank() -> frame.lastPairingError!!
            frame.lastError == null && frame.lastSeenAt > 0L -> {
                val seenAt = SimpleDateFormat("h:mm a", Locale.US).format(Date(frame.lastSeenAt))
                buildString {
                    append("Last seen $seenAt")
                    frame.deviceId?.let { append(" · device ${it.take(10)}...") }
                    if (PairingStore.hasSharedSecret(this@MainActivity, frame.id) && frame.lastPairVerifiedAt > 0L) {
                        append(" · pair ")
                        append(SimpleDateFormat("h:mm a", Locale.US).format(Date(frame.lastPairVerifiedAt)))
                    }
                    val uploadCount = UploadHistory.sentCount(this@MainActivity, frame.id)
                    if (uploadCount > 0) append(" · $uploadCount sent")
                }
            }
            !frame.lastError.isNullOrBlank() -> frame.lastError!!
            else -> "Not checked yet"
        }
    }

    private fun styleChip(chip: TextView, text: String, background: Int) {
        chip.text = text
        chip.setTextColor(CHIP_TEXT)
        chip.setBackgroundColor(background)
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        setStatus("$label copied to clipboard.", StatusTone.Success)
    }

    private fun updateTransferTick() {
        if (transferStartMs == 0L) return
        val elapsed = System.currentTimeMillis() - transferStartMs
        val elapsedSec = elapsed / 1000
        transferElapsed.text = fmtElapsed(elapsedSec)
        val done = transferLastCurrent
        val total = transferLastTotal
        if (done > 0 && total > 0 && done < total) {
            val msPerPhoto = elapsed.toDouble() / done
            val etaSec = (msPerPhoto * (total - done) / 1000).toLong()
            val rate = done.toDouble() / (elapsed / 60_000.0)
            transferEta.text = "ETA ~${fmtDuration(etaSec)} · %.1f photos/min".format(rate)
        }
    }

    private fun fmtElapsed(secs: Long): String {
        val h = secs / 3600
        val m = (secs % 3600) / 60
        val s = secs % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    private fun fmtDuration(secs: Long): String = when {
        secs >= 3600 -> "%dh %02dm".format(secs / 3600, (secs % 3600) / 60)
        secs >= 60   -> "%dm %02ds".format(secs / 60, secs % 60)
        else         -> "${secs}s"
    }

    private fun setStatus(text: String, tone: StatusTone) {
        statusText.text = text
        statusText.setTextColor(
            when (tone) {
                StatusTone.Success -> 0xFF70D58A.toInt()
                StatusTone.Warning -> 0xFFE8C14E.toInt()
                StatusTone.Error -> 0xFFFF8A80.toInt()
                StatusTone.Neutral -> 0xFF9FB2C8.toInt()
            }
        )
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun View.setMargins(start: Int = 0, top: Int = 0, end: Int = 0, bottom: Int = 0) {
        val params = layoutParams as? LinearLayout.LayoutParams ?: LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
        params.marginStart = start
        params.topMargin = top
        params.marginEnd = end
        params.bottomMargin = bottom
        layoutParams = params
    }

    private fun Long?.orZero(): Long = this ?: 0L

    private data class LocalIpv4Info(val address: String, val prefixLength: Int)

    private enum class StatusTone {
        Success,
        Warning,
        Error,
        Neutral,
    }
}
