package com.falcontechnix.freemeolink

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GalleryPickerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FRAME_ID   = "frame_id"
        const val RESULT_URIS      = "uris"
        private const val COL_COUNT = 3

        fun intent(context: Context, frameId: String) =
            Intent(context, GalleryPickerActivity::class.java)
                .putExtra(EXTRA_FRAME_ID, frameId)
    }

    internal data class GalleryItem(
        val uri: Uri,
        val displayName: String,
        val size: Long,
        val fingerprint: String?,
        val onFrame: Boolean,
        var selected: Boolean = false,
    )

    private lateinit var frameId: String
    private lateinit var frameHost: String
    private lateinit var adapter: GalleryAdapter
    private lateinit var btnSend: Button
    private lateinit var selectionCount: TextView
    private lateinit var onFrameCount: TextView
    private lateinit var chkHideSent: CheckBox

    private val allItems   = mutableListOf<GalleryItem>()
    private val shownItems = mutableListOf<GalleryItem>()
    private var framePhotoCount = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery_picker)

        frameId      = intent.getStringExtra(EXTRA_FRAME_ID) ?: run { finish(); return }
        val frameProfile = FrameStore.load(this).frames.firstOrNull { it.id == frameId }
        frameHost    = frameProfile?.let { "${it.host}:${it.port}" } ?: ""
        btnSend      = findViewById(R.id.btn_send)
        selectionCount = findViewById(R.id.selection_count)
        onFrameCount = findViewById(R.id.on_frame_count)
        chkHideSent  = findViewById(R.id.chk_hide_sent)

        // Edge-to-edge insets — pad top bar below status bar + camera cutout,
        // and grid above the navigation bar so nothing hides behind system chrome.
        val topBar = findViewById<LinearLayout>(R.id.top_bar)
        val topBarPad = dp(12)
        ViewCompat.setOnApplyWindowInsetsListener(topBar) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(topBarPad, bars.top + topBarPad, topBarPad, topBarPad)
            insets
        }

        val grid = findViewById<RecyclerView>(R.id.grid)
        val cellSize = (resources.displayMetrics.widthPixels - dp(4 * (COL_COUNT + 1))) / COL_COUNT
        adapter = GalleryAdapter(shownItems, cellSize) { item ->
            item.selected = !item.selected
            updateHeader()
        }
        grid.layoutManager = GridLayoutManager(this, COL_COUNT)
        grid.adapter = adapter
        grid.clipToPadding = false
        ViewCompat.setOnApplyWindowInsetsListener(grid) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(bottom = bars.bottom + dp(2))
            insets
        }

        chkHideSent.setOnCheckedChangeListener { _, _ -> rebuildShown() }
        btnSend.setOnClickListener { returnSelection() }

        Thread { loadPhotos() }.start()
    }

    private fun loadPhotos() {
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED,
        )
        val cursor: Cursor? = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection, null, null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC",
        )
        cursor?.use {
            val idCol   = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val sizeCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            while (it.moveToNext()) {
                val id   = it.getLong(idCol)
                val name = it.getString(nameCol) ?: continue
                val size = it.getLong(sizeCol)
                val uri  = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString()
                )
                val fp      = "$name|$size"
                val onFrame = UploadHistory.alreadySent(this, frameId, fp)
                allItems.add(GalleryItem(uri, name, size, fp, onFrame))
            }
        }
        val onFrameTotal = allItems.count { it.onFrame }

        // Fetch the frame's actual photo count to detect stale/empty history
        if (frameHost.isNotBlank()) {
            try {
                val conn = (java.net.URL("http://$frameHost/api/photos/list").openConnection()
                    as java.net.HttpURLConnection).apply {
                    connectTimeout = 3_000; readTimeout = 4_000
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                framePhotoCount = org.json.JSONObject(body).optJSONArray("photos")?.length() ?: -1
            } catch (_: Exception) { }
        }

        runOnUiThread {
            val label = when {
                framePhotoCount > 0 && onFrameTotal == 0 ->
                    "$framePhotoCount on frame (resync needed)"
                framePhotoCount > onFrameTotal && onFrameTotal >= 0 ->
                    "$onFrameTotal tracked · $framePhotoCount on frame"
                else ->
                    "$onFrameTotal on frame"
            }
            onFrameCount.text = label
            // If frame has photos but local history is empty, auto-check the filter
            // so the user at least sees accurate filtering when history is valid
            if (framePhotoCount > 0 && onFrameTotal == 0) {
                chkHideSent.isChecked = false
            }
            rebuildShown()
        }
    }

    private fun rebuildShown() {
        shownItems.clear()
        val hide = chkHideSent.isChecked
        shownItems.addAll(if (hide) allItems.filter { !it.onFrame } else allItems)
        adapter.notifyDataSetChanged()
        updateHeader()
    }

    private fun updateHeader() {
        val n = shownItems.count { it.selected }
        selectionCount.text = if (n == 0) "Select Photos" else "$n selected"
        btnSend.text = "Send $n"
        btnSend.isEnabled = n > 0
    }

    private fun returnSelection() {
        val uris = ArrayList(shownItems.filter { it.selected }.map { it.uri.toString() })
        setResult(Activity.RESULT_OK, Intent().putStringArrayListExtra(RESULT_URIS, uris))
        finish()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()

    // ── Adapter ──────────────────────────────────────────────────────────────

    internal inner class GalleryAdapter(
        private val items: List<GalleryItem>,
        private val cellSize: Int,
        private val onToggle: (GalleryItem) -> Unit,
    ) : RecyclerView.Adapter<GalleryAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val image: ImageView   = view.findViewById(R.id.cell_image)
            val check: View        = view.findViewById(R.id.cell_check)
            val badge: TextView    = view.findViewById(R.id.cell_badge)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val cell = android.widget.FrameLayout(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(cellSize, cellSize)
            }

            val img = ImageView(parent.context).apply {
                id = R.id.cell_image
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(0xFF0D1B2A.toInt())
            }
            cell.addView(img)

            // Selection overlay
            val overlay = View(parent.context).apply {
                id = R.id.cell_check
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setBackgroundColor(0x00000000)
            }
            cell.addView(overlay)

            // Checkmark / badge label
            val badge = TextView(parent.context).apply {
                id = R.id.cell_badge
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                ).also { lp ->
                    lp.gravity = android.view.Gravity.TOP or android.view.Gravity.END
                    lp.setMargins(0, dp(4), dp(4), 0)
                }
                textSize = 18f
                visibility = View.GONE
            }
            cell.addView(badge)

            val margin = android.widget.FrameLayout.LayoutParams(cellSize, cellSize).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            cell.layoutParams = margin

            return VH(cell)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]

            // Load thumbnail
            holder.image.setImageDrawable(null)
            holder.image.tag = item.uri
            Thread {
                try {
                    val bmp = if (android.os.Build.VERSION.SDK_INT >= 29) {
                        contentResolver.loadThumbnail(
                            item.uri,
                            android.util.Size(cellSize, cellSize),
                            null,
                        )
                    } else {
                        contentResolver.openInputStream(item.uri)?.use {
                            android.graphics.BitmapFactory.decodeStream(it, null,
                                android.graphics.BitmapFactory.Options().apply {
                                    inSampleSize = 4
                                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                                })
                        }
                    }
                    if (bmp != null && holder.image.tag == item.uri) {
                        runOnUiThread { holder.image.setImageBitmap(bmp) }
                    }
                } catch (_: Exception) {}
            }.start()

            // Selection state
            if (item.selected) {
                holder.check.setBackgroundColor(0x6600AAFF)
                holder.badge.text = "✓"
                holder.badge.setTextColor(Color.WHITE)
                holder.badge.visibility = View.VISIBLE
            } else {
                holder.check.setBackgroundColor(0x00000000)
                holder.badge.visibility = View.GONE
            }

            holder.itemView.setOnClickListener {
                onToggle(item)
                notifyItemChanged(position)
            }
        }
    }
}
