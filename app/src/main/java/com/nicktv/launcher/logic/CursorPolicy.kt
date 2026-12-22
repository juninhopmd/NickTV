package com.nicktv.launcher.logic

/** Escopo intencionalmente pequeno. Não captura conteúdo nem texto das telas. */
object CursorPolicy {
    private val supported = setOf(
        "com.android.chrome",
        "com.android.vending",
        "com.google.android.youtube.tv",
        "com.google.android.youtube"
    )

    fun supports(packageName: String?): Boolean = packageName != null && packageName in supported

    fun clamp(position: Float, size: Int): Float =
        if (size <= 1) 0f else position.coerceIn(0f, (size - 1).toFloat())

    fun step(width: Int, speed: Int, repeats: Int): Float {
        val scale = width.coerceAtLeast(1) / 1280f
        val base = when (speed.coerceIn(0, 2)) { 0 -> 12f; 2 -> 36f; else -> 22f }
        return base * scale * (1f + repeats.coerceIn(0, 12) / 12f)
    }
}
