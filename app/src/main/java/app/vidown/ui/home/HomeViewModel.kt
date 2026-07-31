package app.vidown.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.vidown.data.model.VideoFormat
import app.vidown.data.repository.DownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    private val _url = MutableStateFlow("")
    val url: StateFlow<String> = _url.asStateFlow()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onUrlChange(newUrl: String) {
        _url.value = newUrl
        if (newUrl.isBlank()) {
            _uiState.value = HomeUiState.Idle
        }
    }

    fun analyzeUrl() {
        val targetUrl = _url.value.trim()
        if (targetUrl.isBlank()) return

        _uiState.value = HomeUiState.Analyzing

        viewModelScope.launch {
            val defaultQualityPreset = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("default_quality")] ?: "best"
            }.first()

            downloadRepository.fetchVideoInfo(targetUrl)
                .onSuccess { result ->
                    when (result) {
                        is app.vidown.data.model.FetchResult.Video -> {
                            val info = result.info
                            val defaultFormat = info.formats.firstOrNull { it.formatId == defaultQualityPreset }
                                ?: info.formats.firstOrNull()
                                ?: VideoFormat("best", "Best", "mp4", false)
                            _uiState.value = HomeUiState.Success(info, defaultFormat)
                        }
                        is app.vidown.data.model.FetchResult.Playlist -> {
                            val info = result.info
                            val allUrls = info.entries.map { it.url }.toSet()
                            _uiState.value = HomeUiState.PlaylistSuccess(
                                playlistInfo = info,
                                selectedPreset = defaultQualityPreset,
                                selectedEntries = allUrls
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState.Error(error.message ?: "Failed to retrieve media details")
                }
        }
    }

    fun selectFormat(format: VideoFormat) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            _uiState.value = currentState.copy(selectedFormat = format)
        }
    }

    fun selectPlaylistPreset(preset: String) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            _uiState.value = currentState.copy(selectedPreset = preset)
        }
    }

    fun togglePlaylistEntry(url: String) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            val updated = currentState.selectedEntries.toMutableSet()
            if (updated.contains(url)) {
                updated.remove(url)
            } else {
                updated.add(url)
            }
            _uiState.value = currentState.copy(selectedEntries = updated)
        }
    }

    fun toggleAllPlaylistEntries(selectAll: Boolean) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            val updated = if (selectAll) {
                currentState.playlistInfo.entries.map { it.url }.toSet()
            } else {
                emptySet()
            }
            _uiState.value = currentState.copy(selectedEntries = updated)
        }
    }

    fun updatePlaylistSearchQuery(query: String) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            _uiState.value = currentState.copy(searchQuery = query)
        }
    }

    fun applyPlaylistRange(fromIndex: Int, toIndex: Int) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            val entries = currentState.playlistInfo.entries
            val total = entries.size
            if (total == 0) return
            val start = (fromIndex - 1).coerceIn(0, total - 1)
            val end = (toIndex - 1).coerceIn(start, total - 1)

            val rangeUrls = entries.subList(start, end + 1).map { it.url }.toSet()
            _uiState.value = currentState.copy(selectedEntries = rangeUrls)
        }
    }

    fun updateSubfolderSettings(enabled: Boolean, name: String) {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            _uiState.value = currentState.copy(subfolderEnabled = enabled, customSubfolderName = name)
        }
    }

    fun startDownload() {
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            viewModelScope.launch {
                downloadRepository.enqueueDownload(
                    url = currentState.info.url,
                    format = currentState.selectedFormat,
                    info = currentState.info
                )
                _url.value = ""
                _uiState.value = HomeUiState.Idle
            }
        }
    }

    fun startPlaylistDownload() {
        val currentState = _uiState.value
        if (currentState is HomeUiState.PlaylistSuccess) {
            viewModelScope.launch {
                val preset = currentState.selectedPreset
                val note = when (preset) {
                    "audio" -> "Audio Only"
                    "1080p" -> "1080p Video"
                    "720p" -> "720p Video"
                    "480p" -> "480p Video"
                    else -> "Best Quality"
                }
                val format = VideoFormat(
                    formatId = preset,
                    note = note,
                    ext = if (preset == "audio") "mp3" else "mp4",
                    isAudioOnly = preset == "audio",
                    fileSizeBytes = 0L
                )

                currentState.playlistInfo.entries.forEach { entry ->
                    if (currentState.selectedEntries.contains(entry.url)) {
                        val videoInfo = app.vidown.data.model.VideoInfo(
                            url = entry.url,
                            title = entry.title,
                            thumbnailUrl = entry.thumbnailUrl,
                            platform = currentState.playlistInfo.platform,
                            durationSeconds = entry.durationSeconds,
                            formats = listOf(format),
                            uploader = "Playlist"
                        )
                        downloadRepository.enqueueDownload(
                            url = entry.url,
                            format = format,
                            info = videoInfo
                        )
                    }
                }

                _url.value = ""
                _uiState.value = HomeUiState.Idle
            }
        }
    }
}
