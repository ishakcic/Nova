package com.novatv.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class AppsRepository(private val context: Context) {
    private val pm = context.packageManager
    private val prefs = context.getSharedPreferences("nova", Context.MODE_PRIVATE)

    private val preferredFavorites = listOf(
        "com.google.android.youtube.tv",
        "com.netflix.ninja",
        "com.amazon.amazonvideo.livingroom",
        "com.disney.disneyplus",
        "com.spotify.tv.android",
        "tv.twitch.android.app",
        "com.google.android.youtube.tvmusic",
        "com.android.vending"
    )

    fun loadApps(): List<AppEntry> {
        val map = LinkedHashMap<String, AppEntry>()
        fun collect(category: String, leanback: Boolean) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (ri in pm.queryIntentActivities(intent, 0)) {
                val ai = ri.activityInfo ?: continue
                if (ai.packageName == context.packageName) continue
                if (map.containsKey(ai.packageName)) continue
                map[ai.packageName] = AppEntry(
                    packageName = ai.packageName,
                    activityName = ai.name,
                    label = ri.loadLabel(pm).toString(),
                    leanback = leanback
                )
            }
        }
        collect(Intent.CATEGORY_LEANBACK_LAUNCHER, true)
        collect(Intent.CATEGORY_LAUNCHER, false)
        return map.values.sortedBy { it.label.lowercase() }
    }

    /** Uygulama kurulunca / silinince listeyi yeniler. */
    fun appsFlow(): Flow<List<AppEntry>> = callbackFlow<Unit> {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        trySend(Unit)
        awaitClose { context.unregisterReceiver(receiver) }
    }.conflate().map { loadApps() }.flowOn(Dispatchers.IO)

    fun savedFavorites(): List<String>? =
        prefs.getString("favorites", null)?.split(",")?.filter { it.isNotBlank() }

    fun saveFavorites(list: List<String>) {
        prefs.edit().putString("favorites", list.joinToString(",")).apply()
    }

    fun defaultFavorites(all: List<AppEntry>): List<String> {
        val installed = all.map { it.packageName }.toSet()
        val picks = preferredFavorites.filter { it in installed }
        return if (picks.isNotEmpty()) picks else all.filter { it.leanback }.take(6).map { it.packageName }
    }

    fun launch(app: AppEntry): Boolean {
        val intent = pm.getLeanbackLaunchIntentForPackage(app.packageName)
            ?: pm.getLaunchIntentForPackage(app.packageName)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openAppInfo(pkg: String): Boolean = startSafely(
        Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:$pkg"))
    )

    fun uninstall(pkg: String): Boolean = startSafely(Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")))

    private fun startSafely(intent: Intent): Boolean = try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }
}
