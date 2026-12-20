package com.falcontechnix.freemeolink

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.format.Formatter
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

class FrameLibraryController(
    private val activity: MainActivity,
    private val getActiveFrame: () -> FrameProfile?,
) {
    companion object {
        private const val COLOR_BG = 0xFF060E18.toInt()
        private const val COLOR_CARD = 0xFF0A1420.toInt()
        private const val COLOR_CARD_BORDER = 0xFF152233.toInt()
        private const val COLOR_GOLD = 0xFFE8C14E.toInt()
        private const val COLOR_TEXT = 0xFFC9D8E8.toInt()
        private const val COLOR_MUTED = 0xFF5A7089.toInt()
        private const val COLOR_LABEL = 0xFF8FA4BC.toInt()
        private const val COLOR_RED = 0xFFFF8A80.toInt()
        private const val COLOR_GREEN = 0xFF70D58A.toInt()
        private const val THUMB_SIZE_DP = 80
        private const val COLS = 3
    }

    data class FramePhoto(
        val name: String,
        val path: String,
        val sizeBytes: Long,
        val modifiedMs: Long,
        val source: String,
        var selected: Boolean = false,
    )

    private val executor = Executors.newFixedThreadPool(4)
    private val thumbCache = ConcurrentHashMap<String, Bitmap>()

    private lateinit var container: LinearLayout
    private var statusText: TextView? = null
    private var progressBar: LinearProgressIndicator? = null
    private var gridContainer: LinearLayout? = null
    private var actionBar: LinearLayout? = null
    private var deleteButton: MaterialButton? = null
    private var selectAllButton: MaterialButton? = null
    private var countText: TextView? = null

    private var photos = mutableListOf<FramePhoto>()
    private var loading = false

    fun bind(root: LinearLayout) {
        container = root
        buildUi()
    }

    fun refresh() {
        loadPhotos()
    }

    private fun dp(n: Int) = (n * activity.resources.displayMetrics.density).toInt()

    private fun buildUi() {
        container.removeAllViews()
        container.setBackgroundColor(COLOR_BG)

        // Header row
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(0xFF0A1420.toInt())
        }
        val titleView = TextView(activity).apply {
            text = "Frame Library"
            setTextColor(COLOR_GOLD)
            textSize = 17f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        countText = TextView(activity).apply {
            text = "–"
            setTextColor(COLOR_MUTED)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(12)
            }
        }
        val refreshBtn = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Refresh"
            setTextColor(COLOR_LABEL)
            textSize = 12f
            setPadding(dp(12), dp(4), dp(12), dp(4))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { loadPhotos() }
        }
        header.addView(titleView)
        header.addView(countText)
        header.addView(refreshBtn)
        container.addView(header)

        // Progress bar
        progressBar = LinearProgressIndicator(activity).apply {
            isIndeterminate = true
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        container.addView(progressBar)

        // Status text
        statusText = TextView(activity).apply {
            text = "Select a frame to view its photo library."
            setTextColor(COLOR_MUTED)
            textSize = 13f
            setPadding(dp(16), dp(16), dp(16), dp(16))
            visibility = View.VISIBLE
        }
        container.addView(statusText)

        // Action bar (hidden until items selected)
        actionBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(0xFF0D1E30.toInt())
            visibility = View.GONE
        }
        selectAllButton = MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Select All"
            setTextColor(COLOR_LABEL)
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { toggleSelectAll() }
        }
        deleteButton = MaterialButton(activity).apply {
            text = "Delete Selected"
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF8B2020.toInt())
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(10)
            }
            setOnClickListener { confirmDeleteSelected() }
        }
        actionBar!!.addView(selectAllButton)
        actionBar!!.addView(deleteButton)
        container.addView(actionBar)

        // Scrollable photo grid
        val scroll = ScrollView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        gridContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(80))
        }
        scroll.addView(gridContainer)
        container.addView(scroll)

        loadPhotos()
    }

    private fun loadPhotos() {
        val frame = getActiveFrame()
        if (frame == null) {
            showStatus("No active frame. Select a frame first.")
            return
        }
        if (loading) return
        loading = true
        photos.clear()
        showStatus(null)
        activity.runOnUiThread { progressBar?.visibility = View.VISIBLE }

        executor.submit {
            try {
                val url = URL("http://${frame.host}:${frame.port}/api/photos/list")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    showStatus("Frame returned HTTP $code")
                    return@submit
                }
                val body = conn.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
                conn.disconnect()
                val json = JSONObject(body)
                val arr = json.optJSONArray("photos")
                val list = mutableListOf<FramePhoto>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        list += FramePhoto(
                            name = o.optString("name"),
                            path = o.optString("path"),
                            sizeBytes = o.optLong("size"),
                            modifiedMs = o.optLong("modified"),
                            source = o.optString("source"),
                        )
                    }
                }
                // Sort by modified descending (newest first)
                list.sortByDescending { it.modifiedMs }
                photos = list
                activity.runOnUiThread { renderGrid() }
            } catch (e: Exception) {
                showStatus("Failed to load: ${e.message}")
            } finally {
                loading = false
                activity.runOnUiThread { progressBar?.visibility = View.GONE }
            }
        }
    }

    private fun renderGrid() {
        val grid = gridContainer ?: return
        grid.removeAllViews()
        actionBar?.visibility = View.GONE

        if (photos.isEmpty()) {
            showStatus("No photos on frame.")
            return
        }
        showStatus(null)
        updateCount()

        // Build rows of COLS items
        var row: LinearLayout? = null
        photos.forEachIndexed { index, photo ->
            if (index % COLS == 0) {
                row = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                }
                grid.addView(row)
            }
            row!!.addView(buildPhotoCell(photo))
        }
        // Fill last row if uneven
        val remainder = photos.size % COLS
        if (remainder != 0) {
            for (i in 0 until (COLS - remainder)) {
                row!!.addView(View(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(0, dp(THUMB_SIZE_DP + 60), 1f).apply {
                        setMargins(dp(3), dp(3), dp(3), dp(3))
                    }
                })
            }
        }

        actionBar?.visibility = View.VISIBLE
    }

    private fun buildPhotoCell(photo: FramePhoto): View {
        val cell = FrameLayout(activity).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(3), dp(3), dp(3), dp(3))
            }
            setBackgroundColor(COLOR_CARD)
        }

        val inner = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        // Thumbnail
        val thumb = ImageView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(THUMB_SIZE_DP))
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(0xFF0D1E30.toInt())
        }
        inner.addView(thumb)

        // Filename
        val nameView = TextView(activity).apply {
            text = photo.name.take(22)
            setTextColor(COLOR_TEXT)
            textSize = 10f
            maxLines = 1
            setPadding(0, dp(4), 0, 0)
        }
        inner.addView(nameView)

        // Size + date
        val meta = buildString {
            append(Formatter.formatShortFileSize(activity, photo.sizeBytes))
            if (photo.modifiedMs > 0) {
                append("  ")
                append(SimpleDateFormat("MM/dd/yy", Locale.US).format(Date(photo.modifiedMs)))
            }
        }
        val metaView = TextView(activity).apply {
            text = meta
            setTextColor(COLOR_MUTED)
            textSize = 9f
        }
        inner.addView(metaView)

        // Source badge
        val badgeView = TextView(activity).apply {
            text = photo.source.uppercase()
            setTextColor(when (photo.source) {
                "uploaded" -> COLOR_GREEN
                "frameo" -> 0xFF76D5FF.toInt()
                else -> COLOR_MUTED
            })
            textSize = 8f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        inner.addView(badgeView)

        cell.addView(inner)

        // Checkbox (top-right)
        val checkbox = CheckBox(activity).apply {
            isChecked = photo.selected
            buttonTintList = android.content.res.ColorStateList.valueOf(COLOR_GOLD)
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END)
            setOnCheckedChangeListener { _, checked ->
                photo.selected = checked
                updateCount()
            }
        }
        cell.addView(checkbox)

        cell.setOnClickListener { checkbox.isChecked = !checkbox.isChecked }

        // Load thumbnail async
        loadThumb(photo, thumb, getActiveFrame())

        return cell
    }

    private fun loadThumb(photo: FramePhoto, view: ImageView, frame: FrameProfile?) {
        frame ?: return
        val cached = thumbCache[photo.name]
        if (cached != null) {
            view.setImageBitmap(cached)
            return
        }
        executor.submit {
            try {
                val url = URL("http://${frame.host}:${frame.port}/api/photos/thumb?name=${java.net.URLEncoder.encode(photo.name, "UTF-8")}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                if (conn.responseCode in 200..299) {
                    val bytes = conn.inputStream.use { it.readBytes() }
                    conn.disconnect()
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bmp != null) {
                        thumbCache[photo.name] = bmp
                        activity.runOnUiThread { view.setImageBitmap(bmp) }
                    }
                } else {
                    conn.disconnect()
                }
            } catch (_: Exception) { }
        }
    }

    private fun toggleSelectAll() {
        val allSelected = photos.all { it.selected }
        photos.forEach { it.selected = !allSelected }
        selectAllButton?.text = if (allSelected) "Select All" else "Deselect All"
        renderGrid()
    }

    private fun updateCount() {
        val selected = photos.count { it.selected }
        val total = photos.size
        val totalSize = photos.sumOf { it.sizeBytes }
        countText?.text = "$total photos · ${Formatter.formatShortFileSize(activity, totalSize)}"
        deleteButton?.text = if (selected > 0) "Delete $selected Selected" else "Delete Selected"
        deleteButton?.isEnabled = selected > 0
    }

    private fun confirmDeleteSelected() {
        val toDelete = photos.filter { it.selected }
        if (toDelete.isEmpty()) return
        AlertDialog.Builder(activity)
            .setTitle("Delete ${toDelete.size} Photos?")
            .setMessage("Remove ${toDelete.size} photo(s) from the frame. This cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> deleteSelected(toDelete) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteSelected(toDelete: List<FramePhoto>) {
        val frame = getActiveFrame() ?: return
        activity.runOnUiThread { progressBar?.visibility = View.VISIBLE }
        executor.submit {
            var deleted = 0
            var failed = 0
            for (photo in toDelete) {
                try {
                    val url = URL("http://${frame.host}:${frame.port}/api/photos/delete")
                    val body = JSONObject().apply { put("filename", photo.name) }.toString().toByteArray()
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        connectTimeout = 6000
                        readTimeout = 6000
                    }
                    conn.outputStream.use { it.write(body) }
                    if (conn.responseCode in 200..299) { deleted++; thumbCache.remove(photo.name) }
                    else failed++
                    conn.disconnect()
                } catch (_: Exception) { failed++ }
            }
            activity.runOnUiThread {
                progressBar?.visibility = View.GONE
                val msg = "Deleted $deleted" + if (failed > 0) ", $failed failed" else ""
                showStatus(msg)
            }
            loadPhotos()
        }
    }

    private fun showStatus(msg: String?) {
        activity.runOnUiThread {
            if (msg == null) {
                statusText?.visibility = View.GONE
            } else {
                statusText?.text = msg
                statusText?.visibility = View.VISIBLE
            }
        }
    }
}
