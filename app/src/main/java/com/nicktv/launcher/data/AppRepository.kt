package com.nicktv.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent

/** Apps de TV e apps Android comuns; prioriza a atividade própria para TV. */
class AppRepository(private val context: Context) {
    fun load(): List<AppEntry> {
        val pm = context.packageManager
        val apps = LinkedHashMap<String, AppEntry>()
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (info in pm.queryIntentActivities(query, 0)) {
                val activity = info.activityInfo ?: continue
                val pkg = activity.packageName
                if (pkg == context.packageName || pkg in apps || !activity.exported || !activity.enabled) continue
                runCatching {
                    val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                    val banner = if (category == Intent.CATEGORY_LEANBACK_LAUNCHER) activity.loadBanner(pm) else null
                    val art = banner ?: Art.generatedBanner(context, info.loadIcon(pm), label)
                    apps[pkg] = AppEntry(
                        packageName = pkg,
                        component = ComponentName(pkg, activity.name),
                        label = label,
                        banner = art,
                        artColor = Art.colorOf(art),
                        backdrop = Art.thumbnail(art),
                        launchCategory = category
                    )
                }
            }
        }
        return apps.values.toList()
    }
}
