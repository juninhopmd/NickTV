package com.nicktv.launcher.ui

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.nicktv.launcher.data.AppEntry
import com.nicktv.launcher.logic.StreamingCatalog
import com.nicktv.launcher.logic.StreamingService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Sem fundos por app, transparências, animações contínuas ou geração de bitmaps. */
class HomeScreen(context: Context) : ScrollView(context) {
    interface Listener {
        fun onLaunch(app: AppEntry)
        fun onInstall(service: StreamingService)
        fun onYouTubeWeb()
        fun onStore()
        fun onSettings()
    }

    var listener: Listener? = null
    private val s = Scale.of(context)
    private val column = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(s.px(86), s.px(72), s.px(86), s.px(64))
    }
    private val catalog = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    private val clock = TextView(context).apply { textStyle(s, 30, white(.88f), Weight.MEDIUM) }
    private val day = TextView(context).apply { textStyle(s, 25, white(.62f)) }
    private var clock24 = true
    private var firstFocus: View? = null

    init {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        isSmoothScrollingEnabled = false
        descendantFocusability = FOCUS_AFTER_DESCENDANTS
        addView(column, LayoutParams(-1, -2))

        val header = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        val brand = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(TextView(context).apply {
            textStyle(s, 64, CleanStyle.accent, Weight.SEMIBOLD)
            text = "NickTV"
        })
        brand.addView(day, LinearLayout.LayoutParams(-2, -2).apply { topMargin = s.px(10) })
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(clock, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = s.px(32) })
        header.addView(action("Google Play", "store") { listener?.onStore() }, LinearLayout.LayoutParams(s.px(230), s.px(76)).apply { marginEnd = s.px(12) })
        header.addView(action("Ajustes", "settings") { listener?.onSettings() }, LinearLayout.LayoutParams(s.px(160), s.px(76)))
        column.addView(header, LinearLayout.LayoutParams(-1, -2))
        column.addView(catalog, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(90) })
    }

    private fun action(label: String, key: String, click: () -> Unit) = TextView(context).apply {
        textStyle(s, 28, white(1f), Weight.MEDIUM)
        gravity = Gravity.CENTER
        text = label
        tag = key
        background = CleanStyle.focus(s)
        isFocusable = true
        isClickable = true
        setOnClickListener { click() }
    }

    fun applyPreferences(black: Boolean, use24: Boolean) {
        background = CleanStyle.wallpaper(black)
        clock24 = use24
        updateClock()
    }

    fun updateClock() {
        val now = Date()
        val locale = Locale("pt", "BR")
        val time = SimpleDateFormat(if (clock24) "HH:mm" else "hh:mm a", locale).format(now)
        val date = SimpleDateFormat("EEEE, d 'de' MMMM", locale).format(now)
        if (clock.text.toString() != time) clock.text = time
        if (day.text.toString() != date) day.text = date
    }

    private fun title(text: String) = TextView(context).apply {
        textStyle(s, 32, white(.92f), Weight.MEDIUM)
        this.text = text
    }

    private fun card(label: String, icon: Drawable?, status: String?, key: String, click: () -> Unit): View =
        LinearLayout(context).apply {
            tag = key
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = CleanStyle.focus(s)
            isFocusable = true
            isClickable = true
            contentDescription = if (status == null) label else "$label, $status"
            setPadding(s.px(12), s.px(20), s.px(12), s.px(20))
            if (icon != null) {
                addView(ImageView(context).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageDrawable(icon)
                    importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
                }, LinearLayout.LayoutParams(s.px(78), s.px(78)).apply { bottomMargin = s.px(18) })
            }
            addView(TextView(context).apply {
                textStyle(s, 29, white(1f), Weight.MEDIUM)
                text = label
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-1, -2))
            if (status != null) addView(TextView(context).apply {
                textStyle(s, 22, white(.64f))
                text = status
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(10) })
            setOnClickListener { click() }
        }

    private fun addRow(cards: List<View>, height: Int) {
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        // Seis colunas fixas, inclusive quando a última fileira está incompleta.
        for (i in 0 until 6) {
            val child = cards.getOrNull(i) ?: View(context)
            row.addView(child, LinearLayout.LayoutParams(0, s.px(height), 1f).apply {
                if (i != 0) marginStart = s.px(16)
            })
        }
        catalog.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(20) })
    }

    fun bind(apps: List<AppEntry>, loaded: Boolean, youtubeWeb: Boolean) {
        val oldTag = findFocus()?.tag
        catalog.removeAllViews()
        catalog.addView(title("Streaming"))
        val byPackage = apps.associateBy { it.packageName }
        val basic = StreamingCatalog.services.map { service ->
            val entry = service.installedPackage(byPackage.keys)?.let { byPackage[it] }
            val web = StreamingCatalog.usesWeb(service, youtubeWeb)
            val status = if (web) "Web" else if (loaded && entry == null) "Instalar" else null
            card(service.label, entry?.icon, status, service.tvPackage) {
                when {
                    web -> listener?.onYouTubeWeb()
                    entry != null -> listener?.onLaunch(entry)
                    loaded -> listener?.onInstall(service)
                }
            }
        }
        firstFocus = basic.firstOrNull()
        addRow(basic, 214)
        val extras = apps.filter { it.packageName !in StreamingCatalog.packages && it.packageName != StreamingCatalog.PLAY_STORE }
            .sortedBy { it.label.lowercase(Locale("pt", "BR")) }
        if (extras.isNotEmpty()) {
            catalog.addView(title("Meus aplicativos"), LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(66) })
            extras.chunked(6).forEach { group ->
                addRow(group.map { app ->
                    card(app.label, app.icon, null, app.packageName) { listener?.onLaunch(app) }
                }, 194)
            }
        }
        if (oldTag != null) {
            findViewWithTag<View>(oldTag)?.requestFocus() ?: firstFocus?.requestFocus()
        } else if (loaded) firstFocus?.requestFocus()
    }

    fun homeFocus() {
        scrollTo(0, 0)
        firstFocus?.requestFocus()
    }
}
