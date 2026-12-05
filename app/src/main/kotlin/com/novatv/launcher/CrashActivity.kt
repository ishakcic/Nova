package com.novatv.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Ayrı süreçte çalışır; ana uygulama çökünce hatayı anında gösterir. Yalnızca düz View kullanır. */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        java.io.File(filesDir, "crash.txt").delete()
        val trace = intent.getStringExtra("trace") ?: "(rapor yok)"
        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            "?"
        }
        val title = TextView(this).apply {
            text = "NovaTV çöktü — bu ekranın fotoğrafını gönderin\nSürüm $version • ${Build.MANUFACTURER} ${Build.MODEL} • Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(48, 28, 48, 12)
        }
        val body = TextView(this).apply {
            text = trace
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(0xFFFCA5A5.toInt())
            setPadding(48, 8, 48, 8)
        }
        val scroll = ScrollView(this).apply {
            isFocusable = true
            addView(body)
        }
        val restart = Button(this).apply {
            text = "Yeniden başlat"
            setOnClickListener {
                startActivity(Intent(this@CrashActivity, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                finish()
            }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF05070D.toInt())
            addView(title)
            addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(restart)
        }
        setContentView(root)
        scroll.requestFocus()
    }
}
