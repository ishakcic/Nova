package com.novatv.launcher.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novatv.launcher.Graph
import com.novatv.launcher.data.AppEntry
import com.novatv.launcher.data.LauncherPrefs
import com.novatv.launcher.data.MediaWatcher
import com.novatv.launcher.data.NowPlaying
import com.novatv.launcher.data.NotificationStore
import com.novatv.launcher.data.SystemSnapshot
import com.novatv.launcher.data.TvInput
import com.novatv.launcher.data.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Graph.apps

    val allApps: StateFlow<List<AppEntry>> =
        repo.appsFlow().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val savedIds = MutableStateFlow(repo.savedFavorites())

    val favorites: StateFlow<List<AppEntry>> =
        combine(allApps, savedIds) { apps, ids ->
            val effective = ids ?: repo.defaultFavorites(apps)
            val byPkg = apps.associateBy { it.packageName }
            effective.mapNotNull { byPkg[it] }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val snapshot: StateFlow<SystemSnapshot> =
        Graph.system.snapshots().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SystemSnapshot())

    val notificationCount: StateFlow<Int> =
        NotificationStore.items.map { it.size }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val rows = MutableStateFlow(LauncherPrefs.rows())
    val sizes = MutableStateFlow(LauncherPrefs.defaultRows.associateWith { LauncherPrefs.size(it) })
    val widgets = MutableStateFlow(LauncherPrefs.widgets())
    val nowPlaying = MutableStateFlow<NowPlaying?>(null)

    val weather = MutableStateFlow<WeatherInfo?>(null)
    val inputs = MutableStateFlow<List<TvInput>>(emptyList())

    init {
        viewModelScope.launch {
            while (true) {
                val w = Graph.weather.get()
                if (w != null) weather.value = w
                delay(if (w == null) 60_000L else 30 * 60_000L)
            }
        }
        refreshInputs()
        viewModelScope.launch {
            while (true) {
                nowPlaying.value = withContext(Dispatchers.IO) { MediaWatcher.poll(getApplication<Application>()) }
                delay(2_000L)
            }
        }
    }

    fun moveRow(id: String, delta: Int) {
        val list = rows.value.toMutableList()
        val from = list.indexOf(id)
        val to = from + delta
        if (from < 0 || to < 0 || to >= list.size) return
        list.removeAt(from)
        list.add(to, id)
        rows.value = list
        LauncherPrefs.saveRows(list)
    }

    fun cycleSize(id: String) {
        val next = ((sizes.value[id] ?: 1) + 1) % 3
        sizes.value = sizes.value + (id to next)
        LauncherPrefs.saveSize(id, next)
    }

    fun toggleWidget(id: String) {
        val list = widgets.value.toMutableList()
        if (!list.remove(id)) list.add(id)
        widgets.value = list
        LauncherPrefs.saveWidgets(list)
    }

    fun refreshInputs() {
        viewModelScope.launch { inputs.value = withContext(Dispatchers.IO) { Graph.tv.inputs() } }
    }

    private fun currentIds(): List<String> = favorites.value.map { it.packageName }

    fun isFavorite(pkg: String): Boolean = currentIds().contains(pkg)

    fun toggleFavorite(pkg: String) {
        val ids = currentIds().toMutableList()
        if (!ids.remove(pkg)) ids.add(pkg)
        persist(ids)
    }

    fun moveFavorite(pkg: String, delta: Int) {
        val ids = currentIds().toMutableList()
        val from = ids.indexOf(pkg)
        val to = from + delta
        if (from < 0 || to < 0 || to >= ids.size) return
        ids.removeAt(from)
        ids.add(to, pkg)
        persist(ids)
    }

    private fun persist(ids: List<String>) {
        repo.saveFavorites(ids)
        savedIds.value = ids
    }
}
