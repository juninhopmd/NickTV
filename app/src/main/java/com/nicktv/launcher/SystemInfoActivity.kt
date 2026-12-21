package com.nicktv.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.nicktv.launcher.ui.Scale
import com.nicktv.launcher.ui.Weight
import com.nicktv.launcher.ui.textStyle
import com.nicktv.launcher.ui.white
import java.util.Locale

/** Informações fornecidas pelo próprio Android. Nenhuma permissão extra ou coleta externa. */
class SystemInfoActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val s = Scale.of(this)
        val memory = ActivityManager.MemoryInfo().also {
            (getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(it)
        }
        val data = StatFs(Environment.getDataDirectory().path)
        fun gib(bytes: Long): String = String.format(Locale("pt", "BR"), "%.2f GiB", bytes / 1073741824.0)
        val rows = listOf(
            "Modelo informado pelo sistema" to Build.MODEL,
            "Android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Arquiteturas do Android" to Build.SUPPORTED_ABIS.joinToString(", "),
            "RAM disponível / total" to "${gib(memory.availMem)} / ${gib(memory.totalMem)}",
            "Armazenamento disponível / total (/data)" to "${gib(data.availableBytes)} / ${gib(data.totalBytes)}",
            "Patch de segurança informado" to Build.VERSION.SECURITY_PATCH
        )
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(s.px(128), s.px(72), s.px(128), s.px(72))
            setBackgroundColor(0xFF0A101D.toInt())
        }
        layout.addView(TextView(this).apply {
            textStyle(s, 48, 0xFF60A5FA.toInt(), Weight.SEMIBOLD)
            text = getString(R.string.settings_system)
        })
        for ((label, value) in rows) {
            layout.addView(TextView(this).apply {
                textStyle(s, 26, white(0.6f), Weight.MEDIUM)
                text = label
                setPadding(0, s.px(26), 0, 0)
            })
            layout.addView(TextView(this).apply {
                textStyle(s, 34, white(0.95f))
                text = value
            })
        }
        val back = Button(this).apply {
            text = getString(R.string.close)
            isFocusable = true
            setOnClickListener { finish() }
        }
        layout.addView(back, LinearLayout.LayoutParams(-2, -2).apply {
            gravity = Gravity.END
            topMargin = s.px(28)
        })
        setContentView(ScrollView(this).apply { addView(layout) })
        back.requestFocus()
    }
}
