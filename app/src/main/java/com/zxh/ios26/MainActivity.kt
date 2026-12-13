package com.zxh.ios26

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var drawerOpen = false
    private val white = Color.WHITE
    private val appNames = listOf("Phone", "Messages", "Camera", "Photos", "Settings", "Clock", "Calendar", "Music", "Chrome", "Play Store", "Files", "YouTube")
    private val appEmoji = listOf("☎️", "💬", "📷", "🌄", "⚙️", "⏰", "🗓️", "🎵", "🌐", "▶️", "📁", "▶")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        showHome()
    }

    private fun bg(colors: IntArray, radius: Float, stroke: Int = Color.TRANSPARENT): GradientDrawable = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply {
        cornerRadius = radius
        if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float, color: Int = white, bold: Boolean = false): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
        if (bold) setTypeface(null, Typeface.BOLD)
        setShadowLayer(8f, 0f, 2f, 0x55000000)
    }
    private fun glass(view: View, radius: Int = 28) { view.background = bg(intArrayOf(0x44FFFFFF, 0x20FFFFFF), dp(radius).toFloat(), 0x66FFFFFF) }

    private fun showHome() {
        drawerOpen = false
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(54), dp(22), dp(18)); background = bg(intArrayOf(0xFF527DA5.toInt(), 0xFF263F62.toInt(), 0xFF172B48.toInt()), 0f) }
        val clock = text(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()), 58f, white, true)
        root.addView(clock, LinearLayout.LayoutParams(-1, dp(76)))
        root.addView(text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()), 16f), LinearLayout.LayoutParams(-1, dp(30)))
        val island = TextView(this).apply { text = "●   ZXH  •  iOS 26"; textSize = 12f; setTextColor(white); gravity = Gravity.CENTER; background = bg(intArrayOf(0xDD101820.toInt(), 0xDD101820.toInt()), dp(30).toFloat()) }
        val islandParams = LinearLayout.LayoutParams(dp(190), dp(42)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(14); bottomMargin = dp(22) }
        root.addView(island, islandParams)
        val weather = TextView(this).apply { text = "☀️   Your day, beautifully simple"; textSize = 14f; setTextColor(white); gravity = Gravity.CENTER; glass(this, 24) }
        root.addView(weather, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(24) })
        val grid = GridLayout(this).apply { columnCount = 4; rowCount = 3 }
        for (i in appNames.indices) grid.addView(appTile(i), GridLayout.LayoutParams().apply { width = 0; height = dp(98); columnSpec = GridLayout.spec(i % 4, 1f); rowSpec = GridLayout.spec(i / 4); setMargins(dp(2), dp(3), dp(2), dp(3)) })
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
        val dock = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; background = bg(intArrayOf(0x55FFFFFF, 0x33FFFFFF), dp(32).toFloat(), 0x66FFFFFF); setPadding(dp(8), dp(9), dp(8), dp(9)) }
        listOf(0, 1, 2, 8).forEach { dock.addView(appTile(it, true), LinearLayout.LayoutParams(0, dp(64), 1f)) }
        root.addView(dock, LinearLayout.LayoutParams(-1, dp(82)).apply { bottomMargin = dp(10) })
        val hint = text("Swipe up for apps   •   Long-press for options", 11f, 0xFFE6F1FF.toInt())
        root.addView(hint, LinearLayout.LayoutParams(-1, dp(24)))
        root.setOnTouchListener(object : View.OnTouchListener {
            var y = 0f
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_DOWN) { y = e.y; return true }
                if (e.action == MotionEvent.ACTION_UP) { if (y - e.y > dp(65)) showDrawer(); return true }
                return true
            }
        })
        setContentView(root)
    }

    private fun appTile(index: Int, dock: Boolean = false): View {
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; isClickable = true; isFocusable = true }
        val icon = TextView(this).apply { text = appEmoji[index]; textSize = if (dock) 27f else 29f; gravity = Gravity.CENTER; background = bg(intArrayOf(0xF2FFFFFF.toInt(), 0xBBDDEBFF.toInt()), dp(20).toFloat(), 0x88FFFFFF.toInt()) }
        wrap.addView(icon, LinearLayout.LayoutParams(dp(if (dock) 52 else 58), dp(if (dock) 52 else 58)))
        if (!dock) wrap.addView(text(appNames[index], 11f), LinearLayout.LayoutParams(-1, dp(24)))
        wrap.setOnClickListener { launchApp(appNames[index]) }
        wrap.setOnLongClickListener { showOptions(); true }
        return wrap
    }

    private fun showDrawer() {
        drawerOpen = true
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(55), dp(20), dp(20)); background = bg(intArrayOf(0xFF42698E.toInt(), 0xFF172B48.toInt()), 0f) }
        page.addView(text("App Library", 30f, white, true), LinearLayout.LayoutParams(-1, dp(55)))
        val search = EditText(this).apply { hint = "Search apps"; setSingleLine(); setTextColor(white); setHintTextColor(0xFFDFEAF6.toInt()); background = bg(intArrayOf(0x44FFFFFF, 0x22FFFFFF), dp(24).toFloat(), 0x66FFFFFF); setPadding(dp(18), 0, dp(18), 0) }
        page.addView(search, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(18) })
        val list = GridLayout(this).apply { columnCount = 4 }
        appNames.forEachIndexed { i, name -> list.addView(appTile(i), GridLayout.LayoutParams().apply { width = 0; height = dp(98); columnSpec = GridLayout.spec(i % 4, 1f); rowSpec = GridLayout.spec(i / 4); setMargins(dp(2), dp(3), dp(2), dp(3)) }) }
        page.addView(list)
        page.addView(Button(this).apply { text = "Back to Home"; setOnClickListener { showHome() } })
        search.addTextChangedListener(SimpleWatcher { q -> for (i in 0 until list.childCount) list.getChildAt(i).visibility = if (appNames[i].contains(q, true)) View.VISIBLE else View.INVISIBLE })
        page.setOnTouchListener { _, e -> if (e.action == MotionEvent.ACTION_DOWN && e.y > resources.displayMetrics.heightPixels * .82f) { showHome(); true } else false }
        setContentView(page)
    }

    private fun launchApp(label: String) {
        val intent = when (label) {
            "Settings" -> Intent(Settings.ACTION_SETTINGS)
            "Camera" -> Intent("android.media.action.IMAGE_CAPTURE")
            "Phone" -> Intent(Intent.ACTION_DIAL)
            "Messages" -> Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_MESSAGING")
            "Chrome" -> packageManager.getLaunchIntentForPackage("com.android.chrome")
            "Play Store" -> packageManager.getLaunchIntentForPackage("com.android.vending")
            "YouTube" -> packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            else -> null
        }
        try { if (intent != null) startActivity(intent) else Toast.makeText(this, "$label app shortcut — customize in next update", Toast.LENGTH_SHORT).show() }
        catch (_: Exception) { Toast.makeText(this, "$label is not available on this device", Toast.LENGTH_SHORT).show() }
    }
    private fun showOptions() { AlertDialog.Builder(this).setTitle("ZXH iOS 26").setItems(arrayOf("Wallpaper settings", "Android settings", "About ZXH iOS")) { _, which -> when (which) { 0 -> startActivity(Intent(Intent.ACTION_SET_WALLPAPER)); 1 -> startActivity(Intent(Settings.ACTION_SETTINGS)); 2 -> AlertDialog.Builder(this).setMessage("ZXH iOS 26\nPowered By ZULQARNAIN X HAIDER\nAn iOS-inspired Android launcher.").setPositiveButton("OK", null).show() } }.show() }
    override fun onBackPressed() { if (drawerOpen) showHome() else super.onBackPressed() }
}

class SimpleWatcher(private val changed: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s?.toString() ?: "") }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
