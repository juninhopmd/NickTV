package com.nicktv.launcher.control

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.nicktv.launcher.data.LauncherPrefs
import com.nicktv.launcher.logic.CursorPolicy

/**
 * Cursor local e opt-in: apenas eventos de mudança de janela são usados para limitar
 * o escopo. Sem root, INTERNET, leitura de nós, registro de teclas ou cliques automáticos.
 */
class SmartControlService : AccessibilityService() {
    private lateinit var prefs: LauncherPrefs
    private lateinit var windows: WindowManager
    private var foreground: String? = null
    private var cursor: CursorView? = null
    // Apenas teclas que o serviço consumiu enquanto pressionadas; nunca persistidas.
    private val consumed = mutableSetOf<Int>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = LauncherPrefs(this)
        windows = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val change = event ?: return
        if (change.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = change.packageName?.toString()
        if (pkg == packageName && change.className?.toString() == CursorView::class.java.name) return
        // Mudanças de atividade dentro do mesmo app preservam a escolha do usuário.
        if (pkg == foreground) return
        foreground = pkg
        hideCursor()
        if (::prefs.isInitialized && prefs.autoCursor && CursorPolicy.supports(pkg)) showCursor()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val key = event.keyCode
        if (event.action == KeyEvent.ACTION_UP) return consumed.remove(key)
        if (event.action != KeyEvent.ACTION_DOWN) return false
        if (event.repeatCount > 0 && key !in consumed) return false
        if (event.repeatCount > 0 && key in consumed && cursor == null) return true
        if (!::prefs.isInitialized || !CursorPolicy.supports(foreground)) return false

        if (key == KeyEvent.KEYCODE_MENU || key == KeyEvent.KEYCODE_F2) {
            if (event.repeatCount == 0) {
                if (cursor == null) showCursor() else hideCursor()
            }
            consumed.add(key)
            return true
        }

        val view = cursor ?: return false
        if (view.width <= 0 || view.height <= 0) return false
        val step = CursorPolicy.step(view.width, prefs.cursorSpeed, event.repeatCount)
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> view.move(0f, -step)
            KeyEvent.KEYCODE_DPAD_DOWN -> view.move(0f, step)
            KeyEvent.KEYCODE_DPAD_LEFT -> view.move(-step, 0f)
            KeyEvent.KEYCODE_DPAD_RIGHT -> view.move(step, 0f)
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                if (event.repeatCount == 0) gesture(view, 0f)
            }
            KeyEvent.KEYCODE_PAGE_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                if (event.repeatCount == 0) gesture(view, -view.height * .33f)
            }
            KeyEvent.KEYCODE_PAGE_UP, KeyEvent.KEYCODE_CHANNEL_UP -> {
                if (event.repeatCount == 0) gesture(view, view.height * .33f)
            }
            KeyEvent.KEYCODE_BACK -> {
                if (event.repeatCount == 0) hideCursor()
            }
            else -> return false
        }
        consumed.add(key)
        return true
    }

    private fun showCursor() {
        if (cursor != null || !CursorPolicy.supports(foreground) || !::windows.isInitialized) return
        val view = CursorView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        // Se o firmware não permitir o overlay, deixa os controles nativos intactos.
        runCatching { windows.addView(view, params) }.onSuccess { cursor = view }
    }

    private fun hideCursor() {
        val view = cursor ?: return
        cursor = null
        if (::windows.isInitialized) runCatching { windows.removeViewImmediate(view) }
    }

    private fun gesture(view: CursorView, dy: Float) {
        if (cursor !== view || !CursorPolicy.supports(foreground)) return
        val xy = IntArray(2)
        view.getLocationOnScreen(xy)
        val x = CursorPolicy.clamp(view.xPos, view.width) + xy[0]
        // Desloca o ponto inicial para dar espaço à rolagem, se necessário.
        val startY = if (dy < 0) view.yPos.coerceAtLeast(-dy) else
            if (dy > 0) view.yPos.coerceAtMost((view.height - 1).coerceAtLeast(0) - dy) else view.yPos
        val y = CursorPolicy.clamp(startY, view.height) + xy[1]
        val end = CursorPolicy.clamp(startY + dy, view.height) + xy[1]
        val path = Path().apply {
            moveTo(x, y)
            if (dy != 0f) lineTo(x, end)
        }
        val duration = if (dy == 0f) 55L else 280L
        val description = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, duration))
            .build()
        runCatching { dispatchGesture(description, null, null) }
    }

    override fun onInterrupt() {
        hideCursor()
        foreground = null
    }

    override fun onDestroy() {
        hideCursor()
        consumed.clear()
        foreground = null
        super.onDestroy()
    }

    private class CursorView(context: Context) : View(context) {
        var xPos = 0f
            private set
        var yPos = 0f
            private set
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeWidth = 2.3f
        }
        private val shape = Path().apply {
            moveTo(0f, 0f); lineTo(0f, 32f); lineTo(8f, 24f); lineTo(13f, 35f)
            lineTo(19f, 32f); lineTo(13f, 21f); lineTo(25f, 21f); close()
        }
        init {
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            isFocusable = false
            isClickable = false
        }
        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            xPos = if (oldw == 0) w / 2f else CursorPolicy.clamp(xPos, w)
            yPos = if (oldh == 0) h / 2f else CursorPolicy.clamp(yPos, h)
        }
        fun move(dx: Float, dy: Float) {
            xPos = CursorPolicy.clamp(xPos + dx, width)
            yPos = CursorPolicy.clamp(yPos + dy, height)
            invalidate()
        }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val scale = (width / 1280f).coerceIn(.8f, 2f)
            canvas.save()
            canvas.translate(xPos, yPos)
            canvas.scale(scale, scale)
            canvas.drawPath(shape, fill)
            canvas.drawPath(shape, outline)
            canvas.restore()
        }
    }
}
