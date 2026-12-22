package com.nicktv.launcher.data

import android.content.Context

class LauncherPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("launcher", Context.MODE_PRIVATE)
    var blackWallpaper: Boolean
        get() = prefs.getBoolean("black_wallpaper", false)
        set(value) = prefs.edit().putBoolean("black_wallpaper", value).apply()
    var clock24: Boolean
        get() = prefs.getBoolean("clock24", true)
        set(value) = prefs.edit().putBoolean("clock24", value).apply()
    var autoCursor: Boolean
        get() = prefs.getBoolean("auto_cursor", false)
        set(value) = prefs.edit().putBoolean("auto_cursor", value).apply()
    /** 0: lento, 1: médio, 2: rápido */
    var cursorSpeed: Int
        get() = prefs.getInt("cursor_speed", 1).coerceIn(0, 2)
        set(value) = prefs.edit().putInt("cursor_speed", value.coerceIn(0, 2)).apply()
    var youtubeWeb: Boolean
        get() = prefs.getBoolean("youtube_web", true)
        set(value) = prefs.edit().putBoolean("youtube_web", value).apply()
}

