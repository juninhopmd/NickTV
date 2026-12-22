package com.nicktv.launcher.data

import android.content.ComponentName
import android.graphics.drawable.Drawable

data class AppEntry(
    val packageName: String,
    val component: ComponentName,
    val label: String,
    val icon: Drawable?,
    val launchCategory: String,
)
