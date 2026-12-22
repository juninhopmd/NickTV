package com.nicktv.launcher.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.util.TypedValue
import android.widget.TextView
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class Scale(widthPx: Int, heightPx: Int) {
    val factor: Float = min(widthPx / 1920f, heightPx / 1080f)
    fun px(design: Int): Int = (design * factor).roundToInt()
    fun f(design: Int): Float = design * factor
    companion object {
        fun of(context: Context): Scale {
            val m = context.resources.displayMetrics
            return Scale(max(m.widthPixels, m.heightPixels), min(m.widthPixels, m.heightPixels))
        }
    }
}

enum class Weight(val font: String) {
    REGULAR("sans-serif"), MEDIUM("sans-serif-medium"), SEMIBOLD("sans-serif-medium")
}

fun white(alpha: Float): Int = Color.argb((alpha * 255).roundToInt(), 255, 255, 255)
fun TextView.textStyle(s: Scale, size: Int, color: Int, weight: Weight = Weight.REGULAR) {
    setTextSize(TypedValue.COMPLEX_UNIT_PX, s.f(size))
    setTextColor(color)
    typeface = Typeface.create(weight.font, Typeface.NORMAL)
    includeFontPadding = false
}

object CleanStyle {
    val accent = 0xFF7DD3FC.toInt()
    fun wallpaper(black: Boolean) = if (black) GradientDrawable().apply { setColor(Color.BLACK) }
        else GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(0xFF080C13.toInt(), 0xFF152335.toInt()))
    fun focus(s: Scale): StateListDrawable {
        fun tile(color: Int, border: Int) = GradientDrawable().apply {
            setColor(color)
            cornerRadius = s.f(16)
            setStroke(s.px(3).coerceAtLeast(1), border)
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused), tile(0xFF263B4F.toInt(), accent))
            addState(intArrayOf(), tile(0xFF1A2533.toInt(), 0xFF2A394A.toInt()))
        }
    }
}
