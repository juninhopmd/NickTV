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
}
