package app.vidown.ui.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.vidown.data.model.DownloadItem
import app.vidown.data.model.DownloadStatus
import app.vidown.data.repository.DownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DownloadFilter {
    ALL, DOWNLOADING, COMPLETED, FAILED
}

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    val downloads: StateFlow<List<DownloadItem>> = downloadRepository.observeAllDownloads()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchQuery = MutableStateFlow("")
    val selectedFilter = MutableStateFlow(DownloadFilter.ALL)

    val filteredDownloads: StateFlow<List<DownloadItem>> = combine(
        downloads,
        searchQuery,
        selectedFilter
    ) { list, query, filter ->
        list.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.platform.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                DownloadFilter.ALL -> true
                DownloadFilter.DOWNLOADING -> item.status in listOf(DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING, DownloadStatus.MERGING, DownloadStatus.PAUSED)
                DownloadFilter.COMPLETED -> item.status == DownloadStatus.DONE
                DownloadFilter.FAILED -> item.status in listOf(DownloadStatus.FAILED, DownloadStatus.CANCELLED)
            }

            matchesQuery && matchesFilter
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onFilterSelect(filter: DownloadFilter) {
        selectedFilter.value = filter
    }

    fun cancel(id: Long) {
        viewModelScope.launch {
            downloadRepository.cancelDownload(id)
        }
    }

    fun pause(id: Long) {
        viewModelScope.launch {
            downloadRepository.pauseDownload(id)
        }
    }

    fun resume(id: Long) {
        viewModelScope.launch {
            downloadRepository.resumeDownload(id)
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            downloadRepository.deleteDownload(id)
        }
    }

    fun restoreItem(item: DownloadItem) {
        viewModelScope.launch {
            downloadRepository.enqueueDownload(
                url = item.url,
                format = app.vidown.data.model.VideoFormat(
                    formatId = item.selectedQuality,
                    note = item.selectedQuality,
                    ext = if (item.selectedQuality == "audio") "mp3" else "mp4",
                    isAudioOnly = item.selectedQuality == "audio"
                ),
                info = app.vidown.data.model.VideoInfo(
                    url = item.url,
                    title = item.title,
                    thumbnailUrl = item.thumbnailUrl,
                    platform = item.platform,
                    durationSeconds = item.durationSeconds,
                    formats = emptyList(),
                    uploader = ""
                )
            )
        }
    }

    fun retry(id: Long) {
        viewModelScope.launch {
            downloadRepository.retryDownload(id)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            downloadRepository.clearCompletedDownloads()
        }
    }

    fun cancelAllActive() {
        viewModelScope.launch {
            downloadRepository.cancelAllActiveDownloads()
        }
    }

    fun pauseAllActive() {
        viewModelScope.launch {
            downloadRepository.pauseAllActiveDownloads()
        }
    }
}
