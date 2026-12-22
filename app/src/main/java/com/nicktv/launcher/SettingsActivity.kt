package com.nicktv.launcher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.nicktv.launcher.data.LauncherPrefs
import com.nicktv.launcher.ui.*

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = LauncherPrefs(this)
        val s = Scale.of(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(s.px(180), s.px(84), s.px(180), s.px(72))
            background = CleanStyle.wallpaper(prefs.blackWallpaper)
        }
        list.addView(TextView(this).apply {
            textStyle(s, 56, CleanStyle.accent, Weight.SEMIBOLD)
            text = "Ajustes"
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = s.px(36) })

        fun row(label: String, value: String, click: (TextView) -> Unit) {
            val line = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = CleanStyle.focus(s)
                isFocusable = true
                isClickable = true
                setPadding(s.px(30), s.px(24), s.px(30), s.px(24))
            }
            line.addView(TextView(this).apply {
                textStyle(s, 32, white(.95f)); text = label
            }, LinearLayout.LayoutParams(0, -2, 1f))
            val detail = TextView(this).apply { textStyle(s, 27, CleanStyle.accent); text = value }
            line.addView(detail)
            line.setOnClickListener { click(detail) }
            list.addView(line, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = s.px(12) })
        }

        fun open(action: String) {
            runCatching { startActivity(Intent(action)) }.onFailure {
                Toast.makeText(this, "Configuração indisponível.", Toast.LENGTH_SHORT).show()
            }
        }

        row("Configurações do Android", "Abrir") { open(Settings.ACTION_SETTINGS) }
        row("Rede Wi-Fi", "Abrir") { open(Settings.ACTION_WIFI_SETTINGS) }
        row("Aplicativos", "Gerenciar") { open(Settings.ACTION_APPLICATION_SETTINGS) }
        row("Armazenamento", "Gerenciar") { open(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }
        row("Papel de parede", if (prefs.blackWallpaper) "Preto" else "Nick Azul") {
            prefs.blackWallpaper = !prefs.blackWallpaper
            it.text = if (prefs.blackWallpaper) "Preto" else "Nick Azul"
            list.background = CleanStyle.wallpaper(prefs.blackWallpaper)
        }
        row("Relógio", if (prefs.clock24) "24 horas" else "12 horas") {
            prefs.clock24 = !prefs.clock24
            it.text = if (prefs.clock24) "24 horas" else "12 horas"
        }
        
        row("YouTube pelo navegador", "Abrir") {
            runCatching {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
                    .setPackage("com.android.chrome"))
            }.onFailure {
                Toast.makeText(this, "Chrome indisponível.", Toast.LENGTH_SHORT).show()
            }
        }
        row("Smart Control — ativar serviço", "Acessibilidade") { open(Settings.ACTION_ACCESSIBILITY_SETTINGS) }
        row("Cursor automático em apps Google", if (prefs.autoCursor) "Ligado" else "Desligado") {
            prefs.autoCursor = !prefs.autoCursor
            it.text = if (prefs.autoCursor) "Ligado" else "Desligado"
        }
        val speeds = listOf("Lenta", "Média", "Rápida")
        row("Velocidade do cursor", speeds[prefs.cursorSpeed]) {
            prefs.cursorSpeed = (prefs.cursorSpeed + 1) % speeds.size
            it.text = speeds[prefs.cursorSpeed]
        }
        row("Informações do dispositivo", "Abrir") { startActivity(Intent(this, SystemInfoActivity::class.java)) }
        list.addView(TextView(this).apply {
            textStyle(s, 24, white(.65f))
            val version = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()
            text = "NickTV ${version ?: ""}"
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = s.px(20) })
        setContentView(ScrollView(this).apply { isVerticalScrollBarEnabled = false; addView(list) })
        list.getChildAt(1)?.requestFocus()
    }
}
