package com.novatv.launcher.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager

/**
 * Canlı TV: Android TV Input Framework (TIF) üzerinden.
 * Uydu/anten tuner'ı TV'nin kendi TvInputService'i sağlar; biz kanalları okur ve TvView ile oynatırız.
 */
class TvRepository(private val context: Context) {
    private var channelCache: ChannelsResult? = null

    fun inputs(): List<TvInput> {
        val manager = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager ?: return emptyList()
        return try {
            manager.tvInputList.map { info ->
                val label = (info.loadCustomLabel(context) ?: info.loadLabel(context))?.toString() ?: info.id
                val kind = when (info.type) {
                    TvInputInfo.TYPE_TUNER -> InputKind.TUNER
                    TvInputInfo.TYPE_HDMI -> InputKind.HDMI
                    else -> InputKind.OTHER
                }
                TvInput(info.id, label, kind, info.createSetupIntent())
            }.sortedWith(compareBy({ it.kind.ordinal }, { it.label }))
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun channels(forceRefresh: Boolean = false): ChannelsResult {
        if (!forceRefresh) channelCache?.let { return it }
        val projection = arrayOf(
            TvContract.Channels._ID,
            TvContract.Channels.COLUMN_INPUT_ID,
            TvContract.Channels.COLUMN_DISPLAY_NUMBER,
            TvContract.Channels.COLUMN_DISPLAY_NAME,
            TvContract.Channels.COLUMN_TYPE
        )
        val result = try {
            val list = ArrayList<TvChannel>()
            context.contentResolver.query(TvContract.Channels.CONTENT_URI, projection, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(3)?.trim().orEmpty()
                    if (name.isEmpty()) continue
                    list.add(
                        TvChannel(
                            id = c.getLong(0),
                            inputId = c.getString(1).orEmpty(),
                            number = c.getString(2).orEmpty(),
                            name = name,
                            typeLabel = typeLabel(c.getString(4))
                        )
                    )
                }
            }
            list.sortWith(compareBy({ numberKey(it.number) }, { it.name.lowercase() }))
            ChannelsResult(list, null)
        } catch (e: SecurityException) {
            ChannelsResult(emptyList(), "Kanal listesi okunamadı: READ_EPG_DATA izni bu cihazda verilmedi.")
        } catch (e: Exception) {
            ChannelsResult(emptyList(), "Kanal listesi okunamadı: ${e.message}")
        }
        channelCache = result
        return result
    }

    /** Şu an ve sıradaki programlar (EPG). */
    fun programs(channelId: Long): List<TvProgram> {
        val now = System.currentTimeMillis()
        val uri = TvContract.buildProgramsUriForChannel(channelId, now, now + 6 * 3_600_000L)
        val projection = arrayOf(
            TvContract.Programs.COLUMN_TITLE,
            TvContract.Programs.COLUMN_SHORT_DESCRIPTION,
            TvContract.Programs.COLUMN_START_TIME_UTC_MILLIS,
            TvContract.Programs.COLUMN_END_TIME_UTC_MILLIS
        )
        return try {
            val list = ArrayList<TvProgram>()
            context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    list.add(TvProgram(c.getString(0).orEmpty(), c.getString(1), c.getLong(2), c.getLong(3)))
                }
            }
            list.sortedBy { it.startMs }.take(3)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun logo(channelId: Long): Bitmap? = try {
        context.contentResolver.openInputStream(TvContract.buildChannelLogoUri(channelId))?.use {
            BitmapFactory.decodeStream(it)
        }
    } catch (e: Exception) {
        null
    }

    private fun numberKey(number: String): Int =
        number.takeWhile { it.isDigit() }.toIntOrNull() ?: Int.MAX_VALUE

    private fun typeLabel(type: String?): String = when {
        type == null -> "Canlı"
        type.startsWith("TYPE_DVB_S") -> "Uydu"
        type.startsWith("TYPE_DVB_T") -> "Karasal"
        type.startsWith("TYPE_DVB_C") -> "Kablo"
        type.startsWith("TYPE_ATSC") || type.startsWith("TYPE_ISDB") -> "Anten"
        else -> "Canlı"
    }
}
