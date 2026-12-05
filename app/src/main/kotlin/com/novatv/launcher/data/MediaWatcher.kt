package com.novatv.launcher.data

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState

data class NowPlaying(val title: String, val artist: String, val playing: Boolean)

/** Çalan medya: bildirim erişimi verilmişse etkin medya oturumlarını okur. */
object MediaWatcher {
    private var controller: MediaController? = null

    fun poll(context: Context): NowPlaying? {
        return try {
            val manager = context.getSystemService(MediaSessionManager::class.java) ?: return null
            val sessions = manager.getActiveSessions(ComponentName(context, NovaNotificationListener::class.java))
            val chosen = sessions.firstOrNull { it.metadata != null } ?: sessions.firstOrNull()
            controller = chosen
            if (chosen == null) return null
            val meta = chosen.metadata
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
            NowPlaying(
                title = title.ifEmpty { "Bilinmeyen parça" },
                artist = artist,
                playing = chosen.playbackState?.state == PlaybackState.STATE_PLAYING
            )
        } catch (e: SecurityException) {
            controller = null
            null
        } catch (e: Exception) {
            null
        }
    }

    fun toggle(playing: Boolean) {
        val controls = controller?.transportControls ?: return
        if (playing) controls.pause() else controls.play()
    }
}
