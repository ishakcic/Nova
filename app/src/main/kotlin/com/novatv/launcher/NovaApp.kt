package com.novatv.launcher

import android.app.Application
import android.content.Intent
import android.os.Process
import kotlin.system.exitProcess
import android.util.Log
import java.io.File
import com.novatv.launcher.data.AppsRepository
import com.novatv.launcher.data.HotspotController
import com.novatv.launcher.data.IconLoader
import com.novatv.launcher.data.SystemRepository
import com.novatv.launcher.data.TvRepository
import com.novatv.launcher.data.WeatherRepository

class NovaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        Thread.setDefaultUncaughtExceptionHandler { _, error ->
            val trace = Log.getStackTraceString(error).take(20_000)
            try {
                val prefs = getSharedPreferences("nova", MODE_PRIVATE)
                prefs.edit().putInt("crash_count", prefs.getInt("crash_count", 0) + 1).commit()
            } catch (e: Exception) {
                // sayaç yazılamadı
            }
            try {
                File(filesDir, "crash.txt").writeText(trace)
                File(filesDir, "crash_last.txt").writeText(trace)
            } catch (e: Exception) {
                // yazılamadıysa devam
            }
            try {
                startActivity(
                    Intent(this, CrashActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        .putExtra("trace", trace)
                )
            } catch (e: Exception) {
                // ekran açılamadıysa süreç yine de kapanır
            }
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }
    }
}

/** Basit elle bağımlılık sağlayıcı: tek ekranlı launcher için Hilt gereksiz yük olurdu. */
object Graph {
    lateinit var app: Application
        private set

    fun init(application: Application) {
        app = application
    }

    val apps by lazy { AppsRepository(app) }
    val icons by lazy { IconLoader(app) }
    val system by lazy { SystemRepository(app) }
    val hotspot by lazy { HotspotController(app) }
    val tv by lazy { TvRepository(app) }
    val weather by lazy { WeatherRepository() }
}
