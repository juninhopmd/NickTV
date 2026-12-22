package com.nicktv.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.nicktv.launcher.data.AppEntry
import com.nicktv.launcher.data.AppRepository
import com.nicktv.launcher.data.LauncherPrefs
import com.nicktv.launcher.logic.StreamingCatalog
import com.nicktv.launcher.logic.StreamingService
import com.nicktv.launcher.ui.HomeScreen
import java.util.concurrent.Executors

class HomeActivity : Activity(), HomeScreen.Listener {
    private lateinit var home: HomeScreen
    private lateinit var prefs: LauncherPrefs
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var apps: List<AppEntry> = emptyList()
    private var generation = 0
    private var loaded = false
    private var lastYouTubeWeb = false

    private val packages = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) { reload() }
    }
    private val time = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) { home.updateClock() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = LauncherPrefs(this)
        home = HomeScreen(this).also { it.listener = this }
        setContentView(home)
        window.setBackgroundDrawable(null)
        home.applyPreferences(prefs.blackWallpaper, prefs.clock24)
        bindCatalog()
        val packageEvents = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        val timeEvents = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(packages, packageEvents, Context.RECEIVER_NOT_EXPORTED)
            registerReceiver(time, timeEvents, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(packages, packageEvents)
            registerReceiver(time, timeEvents)
        }
        reload()
    }

    override fun onResume() {
        super.onResume()
        home.applyPreferences(prefs.blackWallpaper, prefs.clock24)
        if (lastYouTubeWeb != prefs.youtubeWeb) bindCatalog()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        home.homeFocus()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { home.homeFocus() }

    override fun onDestroy() {
        unregisterReceiver(packages)
        unregisterReceiver(time)
        executor.shutdownNow()
        main.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun reload() {
        val token = ++generation
        executor.execute {
            val list = runCatching { AppRepository(this).load() }.getOrNull()
            main.post {
                if (isFinishing || isDestroyed || token != generation) return@post
                if (list != null) {
                    apps = list
                    loaded = true
                    bindCatalog()
                } else {
                    Toast.makeText(this, "Não foi possível atualizar os aplicativos.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun bindCatalog() {
        lastYouTubeWeb = prefs.youtubeWeb
        home.bind(apps, loaded, lastYouTubeWeb)
    }

    override fun onYouTubeWeb() {
        startSafely(Intent(Intent.ACTION_VIEW, Uri.parse(StreamingCatalog.YOUTUBE_WEB))
            .setPackage(StreamingCatalog.CHROME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), "YouTube pelo Chrome")
    }

    override fun onLaunch(app: AppEntry) {
        startSafely(Intent(Intent.ACTION_MAIN)
            .addCategory(app.launchCategory)
            .setComponent(app.component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED), app.label)
    }

    override fun onStore() {
        val store = apps.firstOrNull { it.packageName == StreamingCatalog.PLAY_STORE }
        if (store != null) onLaunch(store)
        else Toast.makeText(this, "Google Play não está disponível.", Toast.LENGTH_SHORT).show()
    }

    override fun onInstall(service: StreamingService) {
        // Escolha explícita do usuário; nunca instala silenciosamente ou recorre a sites de APK.
        startSafely(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${service.tvPackage}"))
            .setPackage(StreamingCatalog.PLAY_STORE), "Google Play — ${service.label}")
    }

    override fun onSettings() { startActivity(Intent(this, SettingsActivity::class.java)) }

    private fun startSafely(intent: Intent, label: String) {
        try { startActivity(intent) }
        catch (_: Exception) { Toast.makeText(this, getString(R.string.cannot_open, label), Toast.LENGTH_SHORT).show() }
    }
}
