package com.novatv.launcher.ui.livetv

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novatv.launcher.Graph
import com.novatv.launcher.data.InputKind
import com.novatv.launcher.data.TvChannel
import com.novatv.launcher.data.TvInput
import com.novatv.launcher.data.TvProgram
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LiveTvViewModel(app: Application) : AndroidViewModel(app) {
    private val tv = Graph.tv
    private val prefs = app.getSharedPreferences("nova", Context.MODE_PRIVATE)

    val inputs = MutableStateFlow<List<TvInput>>(emptyList())
    val channels = MutableStateFlow<List<TvChannel>>(emptyList())
    val error = MutableStateFlow<String?>(null)
    val loading = MutableStateFlow(true)
    val current = MutableStateFlow<TvChannel?>(null)
    val passthrough = MutableStateFlow<TvInput?>(null)
    val programs = MutableStateFlow<List<TvProgram>>(emptyList())

    fun load(initialInputId: String?) {
        viewModelScope.launch {
            loading.value = true
            val ins = withContext(Dispatchers.IO) { tv.inputs() }
            val res = withContext(Dispatchers.IO) { tv.channels(forceRefresh = true) }
            inputs.value = ins
            channels.value = res.channels
            error.value = res.error

            val direct = ins.firstOrNull { it.id == initialInputId && it.kind != InputKind.TUNER }
            if (direct != null) {
                selectInput(direct)
            } else {
                val last = prefs.getLong("last_channel", -1L)
                val start = res.channels.firstOrNull { it.id == last && (initialInputId == null || it.inputId == initialInputId) }
                    ?: res.channels.firstOrNull { initialInputId == null || it.inputId == initialInputId }
                    ?: res.channels.firstOrNull()
                if (start != null) select(start) else {
                    current.value = null
                    passthrough.value = null
                }
            }
            loading.value = false
        }
    }

    fun select(channel: TvChannel) {
        passthrough.value = null
        current.value = channel
        prefs.edit().putLong("last_channel", channel.id).apply()
        viewModelScope.launch {
            programs.value = withContext(Dispatchers.IO) { tv.programs(channel.id) }
        }
    }

    fun selectInput(input: TvInput) {
        if (input.kind == InputKind.TUNER) {
            channels.value.firstOrNull { it.inputId == input.id }?.let { select(it) }
        } else {
            current.value = null
            programs.value = emptyList()
            passthrough.value = input
        }
    }

    /** +1 sonraki, -1 önceki kanal (listenin sonunda başa sarar). */
    fun step(delta: Int) {
        val list = channels.value
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == current.value?.id }
        val next = ((if (idx < 0) -1 else idx) + delta + list.size) % list.size
        select(list[next])
    }

    fun jumpToNumber(number: String): Boolean {
        val wanted = number.toIntOrNull()
        val hit = channels.value.firstOrNull { it.number == number }
            ?: channels.value.firstOrNull { wanted != null && it.number.toIntOrNull() == wanted }
        if (hit != null) select(hit)
        return hit != null
    }
}
