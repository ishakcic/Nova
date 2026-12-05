package com.novatv.launcher.data

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** Uygulama banner/ikonlarını yükler; bellek kullanımını LruCache ile sınırlar. */
class IconLoader(context: Context) {
    private val pm = context.packageManager
    private val cache = LruCache<String, ImageBitmap>(96)
    private val missing = HashSet<String>()
    private val tints = HashMap<String, Color>()

    fun banner(app: AppEntry): ImageBitmap? {
        val key = "b:${app.packageName}"
        cache.get(key)?.let { return it }
        synchronized(missing) { if (key in missing) return null }
        val drawable = try {
            pm.getActivityBanner(ComponentName(app.packageName, app.activityName))
                ?: pm.getApplicationBanner(app.packageName)
        } catch (e: Exception) {
            null
        }
        if (drawable == null) {
            synchronized(missing) { missing.add(key) }
            return null
        }
        val bmp = try {
            drawable.toBitmap(320, 180).asImageBitmap()
        } catch (e: Throwable) {
            synchronized(missing) { missing.add(key) }
            return null
        }
        cache.put(key, bmp)
        return bmp
    }

    fun icon(app: AppEntry): ImageBitmap {
        val key = "i:${app.packageName}"
        cache.get(key)?.let { return it }
        val drawable = try {
            pm.getActivityIcon(ComponentName(app.packageName, app.activityName))
        } catch (e: Exception) {
            pm.defaultActivityIcon
        }
        val bmp = try {
            drawable.toBitmap(160, 160).asImageBitmap()
        } catch (e: Throwable) {
            Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
        cache.put(key, bmp)
        return bmp
    }

    /** İkonun baskın rengi: ana ekran arka plan ışımasında kullanılır. */
    fun tint(app: AppEntry): Color {
        synchronized(tints) { tints[app.packageName]?.let { return it } }
        val small = try {
            Bitmap.createScaledBitmap(icon(app).asAndroidBitmap(), 16, 16, true)
        } catch (e: Throwable) {
            return Color(0xFF38BDF8)
        }
        var r = 0.0
        var g = 0.0
        var b = 0.0
        var total = 0.0
        val hsv = FloatArray(3)
        for (x in 0 until 16) for (y in 0 until 16) {
            val p = small.getPixel(x, y)
            val a = android.graphics.Color.alpha(p) / 255.0
            if (a < 0.5) continue
            android.graphics.Color.colorToHSV(p, hsv)
            val w = a * (0.15 + hsv[1])
            r += android.graphics.Color.red(p) * w
            g += android.graphics.Color.green(p) * w
            b += android.graphics.Color.blue(p) * w
            total += w
        }
        val result = if (total < 0.5) {
            Color(0xFF38BDF8)
        } else {
            val avg = android.graphics.Color.rgb((r / total).toInt(), (g / total).toInt(), (b / total).toInt())
            android.graphics.Color.colorToHSV(avg, hsv)
            hsv[1] = hsv[1].coerceAtLeast(0.45f)
            hsv[2] = hsv[2].coerceAtLeast(0.7f)
            Color(android.graphics.Color.HSVToColor(hsv))
        }
        synchronized(tints) { tints[app.packageName] = result }
        return result
    }
}
