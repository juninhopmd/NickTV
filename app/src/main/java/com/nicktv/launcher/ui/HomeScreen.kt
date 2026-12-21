package com.nicktv.launcher.ui

import android.content.Context
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView
import com.nicktv.launcher.R
import com.nicktv.launcher.data.AppEntry
import com.nicktv.launcher.logic.DockConfig

data class HomeState(
    val apps: List<AppEntry>,
    val dock: List<AppEntry>,
    val theme: LauncherTheme,
    val blackWallpaper: Boolean,
    val glow: Boolean,
    val columns: Int,
    val clock24: Boolean,
    val greeting: String?,
    val loading: Boolean = false,
    val cinematic: Boolean = false,
    val motion: Boolean = false,
    val performanceMode: Boolean = true,
    /** Apps abertos recentemente que não estão nos favoritos. */
    val recent: List<AppEntry> = emptyList(),
)

enum class Shortcut(val icon: LineIcon.Kind, val label: Int, val hint: Int) {
    INPUTS(LineIcon.Kind.INPUT, R.string.shortcut_inputs, R.string.shortcut_inputs_hint),
    HDMI(LineIcon.Kind.HDMI, R.string.shortcut_hdmi, R.string.shortcut_hdmi_hint),
    LIVE_TV(LineIcon.Kind.LIVE_TV, R.string.shortcut_live_tv, R.string.shortcut_live_tv_hint),
    NETWORK(LineIcon.Kind.NETWORK, R.string.shortcut_network, R.string.shortcut_network_hint),
    SETTINGS(LineIcon.Kind.SETTINGS, R.string.shortcut_settings, R.string.shortcut_settings_hint),
    CUSTOMIZE(LineIcon.Kind.CUSTOMIZE, R.string.shortcut_customize, R.string.shortcut_customize_hint),
}

/** Tela inicial compacta: favoritos e primeiros apps visíveis na mesma página. */
class HomeScreen(context: Context) : FrameLayout(context) {
    interface Listener {
        fun onLaunch(app: AppEntry)
        fun onOptions(app: AppEntry, inDock: Boolean)
        fun onAddToDock()
        fun onShortcut(shortcut: Shortcut)
    }

    private enum class Section { DOCK, RECENT, ALL }
    private data class TileTag(val pkg: String?, val section: Section)

    var listener: Listener? = null
    private val s = Scale.of(context)
    private val ambient = AmbientView(context)
    private val scroll = FocusScroll(context)
    private val column = LinearLayout(context)
    private val header = LinearLayout(context)
    private val dockPanel = FrameLayout(context)
    private val dockRow = LinearLayout(context)
    private val gridPage = LinearLayout(context)
    private val greetingView = TextView(context)
    private val dateView = TextClock(context)
    private val clockView = TextClock(context)
    private val focusLabel = TextView(context)
    private var state: HomeState? = null
    private var dockGlow: FocusGlow? = null
    private var backgroundKey: Pair<Int, Int>? = null

    init {
        addView(ambient, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        scroll.isVerticalScrollBarEnabled = false
        scroll.overScrollMode = View.OVER_SCROLL_NEVER
        column.orientation = LinearLayout.VERTICAL
        column.setPadding(s.px(PAD), s.px(44), s.px(PAD), s.px(60))
        column.addView(buildHeader(), LinearLayout.LayoutParams(-1, -2))
        column.addView(buildFavorites(), LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(28) })
        gridPage.orientation = LinearLayout.VERTICAL
        column.addView(gridPage, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(32) })
        scroll.addView(column, LayoutParams(-1, -2))
        addView(scroll, LayoutParams(-1, -1))
    }

    private fun buildHeader(): View = header.apply {
        orientation = LinearLayout.VERTICAL
        val top = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val left = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        left.addView(TextView(context).apply {
            textStyle(s, 46, 0xFF60A5FA.toInt(), Weight.SEMIBOLD)
            text = context.getString(R.string.brand_name)
        })
        greetingView.textStyle(s, 25, white(0.92f), Weight.MEDIUM)
        dateView.textStyle(s, 23, white(0.65f))
        dateView.format12Hour = "EEEE, d 'de' MMMM"
        dateView.format24Hour = "EEEE, d 'de' MMMM"
        left.addView(greetingView)
        left.addView(dateView)
        top.addView(left, LinearLayout.LayoutParams(0, -2, 1f))
        clockView.textStyle(s, 48, white(0.98f), Weight.MEDIUM)
        clockView.fontFeatureSettings = "tnum"
        top.addView(clockView)
        addView(top, LinearLayout.LayoutParams(-1, -2))

        val shortcuts = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        // Ações mais usadas aparecem primeiro; as entradas da TV permanecem disponíveis.
        val order = listOf(Shortcut.NETWORK, Shortcut.SETTINGS, Shortcut.CUSTOMIZE, Shortcut.INPUTS, Shortcut.HDMI, Shortcut.LIVE_TV)
        order.forEachIndexed { index, shortcut ->
            val button = TextView(context).apply {
                textStyle(s, 25, white(0.95f), Weight.MEDIUM)
                gravity = Gravity.CENTER
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
                text = context.getString(shortcut.label)
                contentDescription = text
                isFocusable = true
                isFocusableInTouchMode = true
                isClickable = true
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), shape(0xFF183D67.toInt(), 0xFF60A5FA.toInt()))
                    addState(intArrayOf(), shape(0xFF19283C.toInt(), 0xFF2B425F.toInt()))
                }
                setOnClickListener { listener?.onShortcut(shortcut) }
                setOnFocusChangeListener { v, focused ->
                    if (focused) {
                        reveal(v)
                        showFocus(context.getString(shortcut.label), context.getString(shortcut.hint))
                    }
                }
            }
            shortcuts.addView(button, LinearLayout.LayoutParams(0, s.px(60), 1f).apply {
                if (index > 0) marginStart = s.px(12)
            })
        }
        addView(shortcuts, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(22) })
    }

    private fun shape(fill: Int, stroke: Int): GradientDrawable = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = s.f(14)
        setStroke(s.px(2).coerceAtLeast(1), stroke)
    }

    private fun buildFavorites(): View = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val titleRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(TextView(context).apply {
            textStyle(s, 34, white(0.98f), Weight.SEMIBOLD)
            text = context.getString(R.string.favorites)
        })
        focusLabel.textStyle(s, 24, white(0.72f), Weight.MEDIUM)
        focusLabel.gravity = Gravity.END
        focusLabel.isSingleLine = true
        focusLabel.ellipsize = TextUtils.TruncateAt.END
        titleRow.addView(focusLabel, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = s.px(28) })
        addView(titleRow, LinearLayout.LayoutParams(-1, -2))
        dockPanel.clipChildren = false
        dockRow.orientation = LinearLayout.HORIZONTAL
        dockRow.clipChildren = false
        dockPanel.addView(dockRow, LayoutParams(-1, -2))
        addView(dockPanel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(14) })
    }

    fun bind(newState: HomeState) {
        val focused = findFocus()?.tag as? TileTag
        state = newState
        val colors = if (newState.blackWallpaper) Pair(0xFF000000.toInt(), 0xFF000000.toInt())
            else Pair(newState.theme.top, newState.theme.bottom)
        val effects = !newState.performanceMode && (newState.glow || newState.cinematic)
        ambient.setGlowEnabled(effects && newState.glow)
        ambient.setArtEnabled(effects && newState.cinematic)
        ambient.setMotionEnabled(effects && newState.cinematic && newState.motion)
        ambient.visibility = if (effects) View.VISIBLE else View.GONE
        if (effects) {
            background = null
            backgroundKey = null
            ambient.setColors(colors.first, colors.second)
        } else if (backgroundKey != colors) {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(colors.first, colors.second))
            backgroundKey = colors
        }
        scroll.isSmoothScrollingEnabled = !newState.performanceMode
        val clockFormat = if (newState.clock24) "HH:mm" else "h:mm a"
        clockView.format24Hour = clockFormat
        clockView.format12Hour = clockFormat
        setGreeting(newState.greeting)
        buildDock(newState)
        buildSections(newState)

        val restored = focused?.let { findTile(it) }
        if (restored != null) restored.requestFocus() else focusDock()
        if (findFocus()?.tag !is TileTag) {
            showFocus(context.getString(if (newState.loading) R.string.hero_empty else R.string.app_name))
        }
    }

    fun setGreeting(text: String?) {
        val value = text.orEmpty()
        val visibility = if (text == null) View.GONE else View.VISIBLE
        if (greetingView.visibility != visibility) greetingView.visibility = visibility
        if (greetingView.text.toString() != value) greetingView.text = value
    }

    private fun findTile(tag: TileTag): View? = findViewWithTag(tag)

    fun focusDock() {
        val current = state ?: return
        val first = current.dock.firstOrNull()?.let { findTile(TileTag(it.packageName, Section.DOCK)) }
            ?: findTile(TileTag(null, Section.DOCK))
            ?: current.apps.firstOrNull()?.let { findTile(TileTag(it.packageName, Section.ALL)) }
        first?.requestFocus()
    }

    fun resetToTop() {
        if (scroll.scrollY != 0) scroll.scrollTo(0, 0)
        focusDock()
    }

    fun scrollToTop(): Boolean {
        val wasScrolled = scroll.scrollY > 0
        resetToTop()
        return wasScrolled
    }

    private fun showFocus(title: String, hint: String = "") {
        val text = if (hint.isBlank()) title else "$title · $hint"
        if (focusLabel.text.toString() != text) focusLabel.text = text
        if (ambient.visibility == View.VISIBLE) {
            ambient.show(null, state?.theme?.accent, animate = false)
        }
    }

    private fun showApp(app: AppEntry) {
        if (focusLabel.text.toString() != app.label) focusLabel.text = app.label
        if (ambient.visibility == View.VISIBLE) {
            ambient.show(if (state?.cinematic == true) app.backdrop else null, app.artColor, animate = false)
        }
    }

    /** O foco já visível não aciona rolagem; em modo econômico o salto ocorre uma única vez. */
    private fun reveal(view: View) {
        if (view.width == 0 || view.height == 0 || scroll.height == 0) {
            view.post { if (view.hasFocus() && view.width > 0 && view.height > 0 && scroll.height > 0) reveal(view) }
            return
        }
        val rect = Rect(0, 0, view.width, view.height)
        column.offsetDescendantRectToMyCoords(view, rect)
        val margin = s.px(20)
        val start = scroll.scrollY
        val end = start + scroll.height
        val target = when {
            rect.top - margin < start -> (rect.top - margin).coerceAtLeast(0)
            rect.bottom + margin > end -> (rect.bottom + margin - scroll.height).coerceAtLeast(0)
            else -> start
        }
        if (target == start) return
        if (state?.performanceMode != false || !Motion.enabled()) scroll.scrollTo(0, target)
        else scroll.smoothScrollTo(0, target)
    }

    private fun tileScale(state: HomeState) = if (state.performanceMode) 1f else 1.03f

    private fun labelFor(text: String): TextView = TextView(context).apply {
        textStyle(s, 25, white(0.82f), Weight.MEDIUM)
        this.text = text
        isSingleLine = true
        ellipsize = TextUtils.TruncateAt.END
    }

    private fun appCell(app: AppEntry, section: Section, state: HomeState, width: Int, height: Int, glow: FocusGlow?): View {
        val cell = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
        }
        val tile = TileView(context, s, tileScale(state), !state.performanceMode)
        tile.setArt(app.banner)
        tile.glow = glow
        tile.glowColor = app.artColor
        tile.contentDescription = app.label
        tile.tag = TileTag(app.packageName, section)
        tile.setOnClickListener { listener?.onLaunch(app) }
        tile.setOnLongClickListener { listener?.onOptions(app, section == Section.DOCK); true }
        val label = labelFor(app.label)
        tile.onFocus = { focused ->
            label.setTextColor(if (focused) white(1f) else white(0.82f))
            if (focused) { reveal(cell); showApp(app) }
        }
        cell.addView(tile, LinearLayout.LayoutParams(width, height))
        cell.addView(label, LinearLayout.LayoutParams(width, -2).apply { topMargin = s.px(8) })
        return cell
    }

    private fun buildDock(state: HomeState) {
        dockRow.removeAllViews()
        dockGlow?.detach()
        dockGlow = null
        val gap = s.px(GAP)
        val usable = (s.px(1920) - 2 * s.px(PAD))
        val w = (usable - gap * (DockConfig.SIZE - 1)) / DockConfig.SIZE
        val h = w * 9 / 16
        if (!state.performanceMode && state.glow) {
            dockGlow = FocusGlow(context, s, w, h, tileScale(state)).also { it.attachTo(dockPanel) }
        }
        state.dock.forEachIndexed { i, app ->
            dockRow.addView(appCell(app, Section.DOCK, state, w, h, dockGlow), LinearLayout.LayoutParams(w, -2).apply {
                if (i > 0) marginStart = gap
            })
        }
        if (state.dock.size < DockConfig.SIZE && !state.loading) {
            val cell = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; clipChildren = false }
            val add = TileView(context, s, tileScale(state), !state.performanceMode)
            val icon = LineIcon(LineIcon.Kind.ADD, white(0.85f))
            val iconSize = s.px(64).coerceAtMost(h)
            add.setArt(LayerDrawable(arrayOf(shape(0xFF19283C.toInt(), 0xFF2B425F.toInt()), icon)).apply {
                val insetX = (w - iconSize) / 2
                val insetY = (h - iconSize) / 2
                setLayerInset(1, insetX, insetY, insetX, insetY)
            })
            add.glow = dockGlow
            add.glowColor = state.theme.accent
            add.tag = TileTag(null, Section.DOCK)
            add.contentDescription = context.getString(R.string.dock_add_slot)
            add.setOnClickListener { listener?.onAddToDock() }
            add.onFocus = { focused ->
                if (focused) { reveal(cell); showFocus(context.getString(R.string.dock_add_slot)) }
            }
            cell.addView(add, LinearLayout.LayoutParams(w, h))
            cell.addView(labelFor(context.getString(R.string.dock_add_slot)), LinearLayout.LayoutParams(w, -2).apply { topMargin = s.px(8) })
            dockRow.addView(cell, LinearLayout.LayoutParams(w, -2).apply { if (state.dock.isNotEmpty()) marginStart = gap })
        }
    }

    private fun buildSections(state: HomeState) {
        gridPage.removeAllViews()
        val columns = state.columns.coerceIn(4, 6)
        addSection(context.getString(R.string.all_apps), state.apps, Section.ALL, columns, state)
        if (state.apps.isEmpty()) {
            gridPage.addView(labelFor(context.getString(if (state.loading) R.string.hero_empty else R.string.no_apps)))
        }
        if (state.recent.isNotEmpty()) {
            addSection(context.getString(R.string.recent_apps), state.recent.take(columns), Section.RECENT, columns, state)
        }
    }

    private fun addSection(title: String, apps: List<AppEntry>, section: Section, columns: Int, state: HomeState) {
        gridPage.addView(TextView(context).apply {
            textStyle(s, 34, white(0.98f), Weight.SEMIBOLD)
            text = title
        }, LinearLayout.LayoutParams(-1, -2).apply {
            if (section == Section.RECENT) topMargin = s.px(22)
            bottomMargin = s.px(14)
        })
        val gap = s.px(GAP)
        val usable = s.px(1920) - 2 * s.px(PAD)
        val w = (usable - gap * (columns - 1)) / columns
        val h = w * 9 / 16
        apps.chunked(columns).forEach { rowApps ->
            val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; clipChildren = false }
            val holder = FrameLayout(context).apply { clipChildren = false; addView(row, LayoutParams(-1, -2)) }
            val glow = if (!state.performanceMode && state.glow) {
                FocusGlow(context, s, w, h, tileScale(state)).also { it.attachTo(holder) }
            } else null
            rowApps.forEachIndexed { i, app ->
                row.addView(appCell(app, section, state, w, h, glow), LinearLayout.LayoutParams(w, -2).apply {
                    if (i > 0) marginStart = gap
                })
            }
            gridPage.addView(holder, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = s.px(24) })
        }
    }

    private companion object {
        const val PAD = 72
        const val GAP = 22
    }
}

/** Impede que o ScrollView dispute a rolagem com a lógica de foco. */
private class FocusScroll(context: Context) : ScrollView(context) {
    override fun computeScrollDeltaToGetChildRectOnScreen(rect: Rect): Int = 0
}
