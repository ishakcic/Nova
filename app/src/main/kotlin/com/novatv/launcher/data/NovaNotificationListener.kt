package com.novatv.launcher.data

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow

object NotificationStore {
    val items = MutableStateFlow<List<NotifItem>>(emptyList())
    var service: NovaNotificationListener? = null
}

/** Gerçek bildirimler. Kullanıcının "Bildirim erişimi" izni vermesi gerekir. */
class NovaNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        NotificationStore.service = this
        refresh()
    }

    override fun onListenerDisconnected() {
        if (NotificationStore.service === this) NotificationStore.service = null
        NotificationStore.items.value = emptyList()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = refresh()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refresh()

    private fun refresh() {
        val active = try {
            activeNotifications.orEmpty().toList()
        } catch (e: Exception) {
            emptyList()
        }
        NotificationStore.items.value = active
            .filter { (it.notification.flags and Notification.FLAG_ONGOING_EVENT) == 0 }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                if (title.isEmpty() && text.isEmpty()) return@mapNotNull null
                NotifItem(sbn.key, appLabel(sbn.packageName), title, text, sbn.postTime)
            }
            .sortedByDescending { it.time }
    }

    private fun appLabel(pkg: String): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
    } catch (e: Exception) {
        pkg
    }
}
