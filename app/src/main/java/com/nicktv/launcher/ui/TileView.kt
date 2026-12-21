package com.nicktv.launcher.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView

/** Cartão leve, com foco azul visível para controle remoto. */
class TileView(context: Context, private val s: Scale, private val focusScale: Float, private val animateFocus: Boolean = true) : FrameLayout(context) {
    private val image = ImageView(context)
    private val radius = s.f(20)
    private var hasFocusLook = false
    private val focusBorder = GradientDrawable().apply {
        setColor(Color.TRANSPARENT)
        cornerRadius = radius
        setStroke(s.px(5).coerceAtLeast(2), 0xFF60A5FA.toInt())
    }
    var onFocus: ((Boolean) -> Unit)? = null
    var glow: FocusGlow? = null
    var glowColor: Int = white(0.6f)

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        isClickable = true
        isLongClickable = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, radius)
            }
        }
        clipToOutline = true
        image.scaleType = ImageView.ScaleType.CENTER_CROP
        addView(image, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        setOnFocusChangeListener { _, focused ->
            setFocusedLook(focused, animate = true)
            if (focused) glow?.show(this, animate = Motion.enabled()) else glow?.hide()
            onFocus?.invoke(focused)
        }
    }

    fun setArt(drawable: Drawable?) { image.setImageDrawable(drawable) }

    fun setFocusedLook(focused: Boolean, animate: Boolean) {
        hasFocusLook = focused
        foreground = if (focused) focusBorder else null
        translationZ = if (focused) 1f else 0f
        val target = if (focused) focusScale else 1f
        if (animate && animateFocus && Motion.enabled()) {
            animate().scaleX(target).scaleY(target).setDuration(Motion.FOCUS_MS).start()
        } else {
            animate().cancel()
            scaleX = target
            scaleY = target
        }
    }

    override fun setPressed(pressed: Boolean) {
        super.setPressed(pressed)
        if (!hasFocusLook) return
        val target = if (pressed) 1f else focusScale
        if (animateFocus && Motion.enabled()) animate().scaleX(target).scaleY(target).setDuration(90L).start()
        else { scaleX = target; scaleY = target }
    }
}
