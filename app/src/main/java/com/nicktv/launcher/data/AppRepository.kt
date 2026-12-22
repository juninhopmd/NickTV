package com.nicktv.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.nicktv.launcher.logic.StreamingCatalog

/** Carrega somente ícones de serviços básicos e apps adicionais instalados pela Play. */
class AppRepository(private val context: Context) {
    fun load(): List<AppEntry> {
        val pm = context.packageManager
        val apps = LinkedHashMap<String, AppEntry>()
        val homes = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
            .mapNotNull { it.activityInfo?.packageName }.toSet()
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            for (info in pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category), 0)) {
                val activity = info.activityInfo ?: continue
                val pkg = activity.packageName
                if (pkg == context.packageName || pkg in apps || !activity.exported || !activity.enabled) continue
                if (pkg !in StreamingCatalog.packages && pkg != StreamingCatalog.PLAY_STORE) {
                    @Suppress("DEPRECATION")
                    val installer = runCatching {
                        if (Build.VERSION.SDK_INT >= 30) pm.getInstallSourceInfo(pkg).installingPackageName
                        else pm.getInstallerPackageName(pkg)
                    }.getOrNull()
                    if (!StreamingCatalog.showExtra(pkg, installer, homes)) continue
                }
                val label = runCatching { info.loadLabel(pm)?.toString()?.trim() }.getOrNull()
                    .takeUnless { it.isNullOrEmpty() } ?: pkg
                apps[pkg] = AppEntry(
                    pkg, ComponentName(pkg, activity.name), label,
                    runCatching { info.loadIcon(pm) }.getOrNull(), category
                )
            }
        }
        return apps.values.toList()
    }
}
