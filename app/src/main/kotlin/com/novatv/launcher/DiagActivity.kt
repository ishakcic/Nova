package com.novatv.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.novatv.launcher.data.LauncherPrefs
import com.novatv.launcher.ui.theme.ThemeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File

/**
 * Tanı ekranı: Compose kullanmaz. Açılış için gereken her parçayı tek tek dener,
 * hangisinin hata verdiğini ekrana yazar.
 */
class DiagActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val out = TextView(this).apply {
            text = "Tanı çalışıyor…"
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(48, 16, 48, 16)
        }
        val scroll = ScrollView(this).apply {
            isFocusable = true
            addView(out)
        }
        val start = Button(this).apply {
            text = "NovaTV'yi başlat"
            setOnClickListener {
                try {
                    startActivity(Intent(this@DiagActivity, MainActivity::class.java))
                } catch (e: Throwable) {
                    Toast.makeText(this@DiagActivity, "Başlatılamadı: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF05070D.toInt())
            addView(
                TextView(this@DiagActivity).apply {
                    text = "NovaTV Tanı — bu ekranın fotoğrafını gönderin"
                    textSize = 18f
                    setTextColor(0xFFFFFFFF.toInt())
                    setPadding(48, 24, 48, 8)
                }
            )
            addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(start)
        }
        setContentView(root)
        scroll.requestFocus()

        Thread {
            val sb = StringBuilder()
            fun step(name: String, block: () -> String) {
                try {
                    sb.append("OK   $name: ${block()}\n")
                } catch (e: Throwable) {
                    val lines = Log.getStackTraceString(e).lines().take(9).joinToString("\n")
                    sb.append("HATA $name:\n$lines\n")
                }
            }
            step("Cihaz") { "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})" }
            step("Surum") { packageManager.getPackageInfo(packageName, 0).versionName ?: "?" }
            step("Tercihler") { "${LauncherPrefs.rows()} ${LauncherPrefs.widgets()} ${LauncherPrefs.theme()}" }
            step("Tema") { ThemeState.current.label }
            step("Uygulama listesi") { "${Graph.apps.loadApps().size} uygulama" }
            step("Ikon yukleme") {
                val first = Graph.apps.loadApps().firstOrNull()
                if (first == null) "uygulama yok" else {
                    Graph.icons.icon(first)
                    "tamam (${first.label})"
                }
            }
            step("Sistem verileri") {
                val s = runBlocking { Graph.system.snapshots().first() }
                "ag=${s.transport} ssid=${s.ssid} depolama=${s.storageTotal / 1_000_000_000}GB"
            }
            step("TV girisleri") { "${Graph.tv.inputs().size} giris" }
            step("TV kanallari") {
                val r = Graph.tv.channels(true)
                "${r.channels.size} kanal ${r.error ?: ""}"
            }
            step("Hotspot") { Graph.hotspot.state.value.toString() }
            step("Son cokme") {
                val f = File(filesDir, "crash_last.txt")
                if (f.exists()) "\n" + f.readText().take(3500) else "kayit yok"
            }
            runOnUiThread { out.text = sb.toString() }
        }.start()
    }
}
