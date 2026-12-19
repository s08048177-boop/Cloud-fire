package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.CloudPortal
import com.example.data.MemoryMonitor
import com.example.data.MemorySnapshot
import com.example.data.NetworkState
import com.example.data.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class MainUiState(
    val preferences: AppPreferences = AppPreferences(),
    val memory: MemorySnapshot = MemorySnapshot(),
    val networkState: NetworkState = NetworkState.OFFLINE,
    val customPortals: List<CloudPortal> = emptyList(),
    val activeBrowserUrl: String? = null,
    val activeBrowserTitle: String? = null,
    val lastCacheMessageBytes: Long? = null,
    val cacheEventCounter: Int = 0,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PreferencesRepository(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            preferences = repository.loadPreferences(),
            customPortals = repository.loadCustomPortals(),
            networkState = MemoryMonitor.getNetworkState(application),
        ),
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        refreshTelemetry()
    }

    fun refreshTelemetry() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val snapshot = withContext(Dispatchers.IO) {
                MemoryMonitor.enforceCacheLimit(app, _uiState.value.preferences.cacheCapMb)
                MemoryMonitor.captureSnapshot(app)
            }
            val network = MemoryMonitor.getNetworkState(app)
            _uiState.update { it.copy(memory = snapshot, networkState = network) }
        }
    }

    fun clearCacheNow() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val freed = withContext(Dispatchers.IO) {
                MemoryMonitor.clearAppCache(app)
            }
            val snapshot = withContext(Dispatchers.IO) {
                MemoryMonitor.captureSnapshot(app)
            }
            _uiState.update {
                it.copy(
                    memory = snapshot,
                    lastCacheMessageBytes = freed,
                    cacheEventCounter = it.cacheEventCounter + 1,
                )
            }
        }
    }

    fun clearCacheSilentlyIfEnabled() {
        val prefs = _uiState.value.preferences
        viewModelScope.launch {
            val app = getApplication<Application>()
            withContext(Dispatchers.IO) {
                if (prefs.autoClearOnExit) {
                    MemoryMonitor.clearAppCache(app)
                } else {
                    MemoryMonitor.enforceCacheLimit(app, prefs.cacheCapMb)
                }
            }
            refreshTelemetry()
        }
    }

    fun setLanguage(language: AppLanguage) {
        repository.saveLanguage(language)
        _uiState.update { it.copy(preferences = it.preferences.copy(language = language)) }
    }

    fun setCacheCapMb(capMb: Int) {
        repository.saveCacheCapMb(capMb)
        _uiState.update { it.copy(preferences = it.preferences.copy(cacheCapMb = capMb)) }
        refreshTelemetry()
    }

    fun setAutoClearOnExit(enabled: Boolean) {
        repository.saveAutoClearOnExit(enabled)
        _uiState.update { it.copy(preferences = it.preferences.copy(autoClearOnExit = enabled)) }
    }

    fun setDesktopModeDefault(enabled: Boolean) {
        repository.saveDesktopModeDefault(enabled)
        _uiState.update { it.copy(preferences = it.preferences.copy(desktopModeDefault = enabled)) }
    }

    fun setLandscapeDefault(enabled: Boolean) {
        repository.saveLandscapeDefault(enabled)
        _uiState.update { it.copy(preferences = it.preferences.copy(landscapeDefault = enabled)) }
    }

    fun addCustomPortal(name: String, url: String): Boolean {
        if (!PreferencesRepository.isValidHttpsUrl(url)) return false
        val updated = repository.addCustomPortal(name, url)
        _uiState.update { it.copy(customPortals = updated) }
        return true
    }

    fun removeCustomPortal(id: String) {
        val updated = repository.removeCustomPortal(id)
        _uiState.update { it.copy(customPortals = updated) }
    }

    fun openBrowserPortal(title: String, url: String) {
        if (PreferencesRepository.isValidHttpsUrl(url)) {
            _uiState.update { it.copy(activeBrowserTitle = title, activeBrowserUrl = url) }
        }
    }
}
