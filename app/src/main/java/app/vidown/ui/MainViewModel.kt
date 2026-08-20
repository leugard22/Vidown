package app.vidown.ui

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.vidown.data.repository.DownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    downloadRepository: DownloadRepository
) : ViewModel() {

    private val appThemeKey = stringPreferencesKey("app_theme")
    private val useDynamicColorKey = booleanPreferencesKey("use_dynamic_color")
    private val colorAccentKey = stringPreferencesKey("color_accent")

    val appTheme: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[appThemeKey] ?: "system"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "system"
    )

    val useDynamicColor: StateFlow<Boolean> = dataStore.data.map { preferences ->
        preferences[useDynamicColorKey] ?: false
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val colorAccent: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[colorAccentKey] ?: "default"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "default"
    )

    val activeDownloadCount: StateFlow<Int> = downloadRepository.observeActiveDownloads()
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
}
