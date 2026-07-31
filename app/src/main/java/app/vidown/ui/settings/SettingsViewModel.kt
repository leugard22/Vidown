package app.vidown.ui.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chaquo.python.Python
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import androidx.datastore.preferences.core.booleanPreferencesKey
import app.vidown.data.python.CookieHelper

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    private val defaultQualityKey = stringPreferencesKey("default_quality")
    private val appThemeKey = stringPreferencesKey("app_theme")
    private val useDynamicColorKey = booleanPreferencesKey("use_dynamic_color")
    private val colorAccentKey = stringPreferencesKey("color_accent")
    private val embedSubtitlesKey = booleanPreferencesKey("embed_subtitles")
    private val maxConcurrentKey = androidx.datastore.preferences.core.intPreferencesKey("max_concurrent_downloads")
    private val customDownloadDirKey = stringPreferencesKey("custom_download_dir")
    private val subtitleLangsKey = stringPreferencesKey("subtitle_langs")
    private val downloadSpeedLimitKey = stringPreferencesKey("download_speed_limit")
    private val wifiOnlyKey = booleanPreferencesKey("wifi_only_downloads")
    private val autoResumeReconnectKey = booleanPreferencesKey("auto_resume_reconnect")
    private val autoResumeBootKey = booleanPreferencesKey("auto_resume_boot")
    private val preferredVideoCodecKey = stringPreferencesKey("preferred_video_codec")
    private val preferredAudioFormatKey = stringPreferencesKey("preferred_audio_format")
    private val preferredAudioBitrateKey = stringPreferencesKey("preferred_audio_bitrate")
    private val filenameTemplateKey = stringPreferencesKey("filename_template")

    val defaultQuality: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[defaultQualityKey] ?: "best"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "best"
    )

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

    val embedSubtitles: StateFlow<Boolean> = dataStore.data.map { preferences ->
        preferences[embedSubtitlesKey] ?: false
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val subtitleLangs: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[subtitleLangsKey] ?: "en"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "en"
    )

    val maxConcurrentDownloads: StateFlow<Int> = dataStore.data.map { preferences ->
        preferences[maxConcurrentKey] ?: 3
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 3
    )

    val downloadSpeedLimit: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[downloadSpeedLimitKey] ?: "none"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "none"
    )

    val customDownloadDir: StateFlow<String?> = dataStore.data.map { preferences ->
        preferences[customDownloadDirKey]
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val wifiOnlyDownloads: StateFlow<Boolean> = dataStore.data.map { preferences ->
        preferences[wifiOnlyKey] ?: false
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val autoResumeReconnect: StateFlow<Boolean> = dataStore.data.map { preferences ->
        preferences[autoResumeReconnectKey] ?: true
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val autoResumeBoot: StateFlow<Boolean> = dataStore.data.map { preferences ->
        preferences[autoResumeBootKey] ?: true
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val preferredVideoCodec: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[preferredVideoCodecKey] ?: "any"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "any"
    )

    val preferredAudioFormat: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[preferredAudioFormatKey] ?: "mp3"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "mp3"
    )

    val preferredAudioBitrate: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[preferredAudioBitrateKey] ?: "192"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "192"
    )

    val filenameTemplate: StateFlow<String> = dataStore.data.map { preferences ->
        preferences[filenameTemplateKey] ?: "%(title)s.%(ext)s"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "%(title)s.%(ext)s"
    )

    private val _youtubeLoggedIn = MutableStateFlow(false)
    val youtubeLoggedIn = _youtubeLoggedIn.asStateFlow()

    private val _instagramLoggedIn = MutableStateFlow(false)
    val instagramLoggedIn = _instagramLoggedIn.asStateFlow()

    private val _twitterLoggedIn = MutableStateFlow(false)
    val twitterLoggedIn = _twitterLoggedIn.asStateFlow()

    private val _tiktokLoggedIn = MutableStateFlow(false)
    val tiktokLoggedIn = _tiktokLoggedIn.asStateFlow()

    private val _totalCookieCount = MutableStateFlow(0)
    val totalCookieCount = _totalCookieCount.asStateFlow()

    private val _customCookieCount = MutableStateFlow(0)
    val customCookieCount = _customCookieCount.asStateFlow()

    private val _pythonVersion = MutableStateFlow("...")
    val pythonVersion = _pythonVersion.asStateFlow()

    private val _ytdlVersion = MutableStateFlow("...")
    val ytdlVersion = _ytdlVersion.asStateFlow()

    private val _updateStatus = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val updateStatus = _updateStatus.asStateFlow()

    init {
        checkLoginStatus()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val py = Python.getInstance()
                val sysVersion = py.getModule("sys").get("version")?.toString()?.split(" ")?.firstOrNull() ?: "3.x"
                val ytdlVer = py.getModule("yt_dlp.version").get("__version__")?.toString() ?: "Latest"
                _pythonVersion.value = sysVersion
                _ytdlVersion.value = ytdlVer
            } catch (e: Exception) {
                _pythonVersion.value = "3.x"
                _ytdlVersion.value = "Unknown"
            }
        }
    }

    fun updateDefaultQuality(quality: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[defaultQualityKey] = quality
            }
        }
    }

    fun updateAppTheme(theme: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[appThemeKey] = theme
            }
        }
    }

    fun updateUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[useDynamicColorKey] = enabled
            }
        }
    }

    fun updateColorAccent(accent: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[colorAccentKey] = accent
            }
        }
    }

    fun updateWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[wifiOnlyKey] = enabled
            }
        }
    }

    fun updateAutoResumeReconnect(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[autoResumeReconnectKey] = enabled
            }
        }
    }

    fun updateAutoResumeBoot(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[autoResumeBootKey] = enabled
            }
        }
    }

    fun updatePreferredVideoCodec(codec: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[preferredVideoCodecKey] = codec
            }
        }
    }

    fun updatePreferredAudioFormat(format: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[preferredAudioFormatKey] = format
            }
        }
    }

    fun updatePreferredAudioBitrate(bitrate: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[preferredAudioBitrateKey] = bitrate
            }
        }
    }

    fun updateFilenameTemplate(template: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[filenameTemplateKey] = template
            }
        }
    }

    fun checkLoginStatus() {
        _youtubeLoggedIn.value = CookieHelper.hasCookies(context, "youtube")
        _instagramLoggedIn.value = CookieHelper.hasCookies(context, "instagram")
        _twitterLoggedIn.value = CookieHelper.hasCookies(context, "twitter")
        _tiktokLoggedIn.value = CookieHelper.hasCookies(context, "tiktok")
        _totalCookieCount.value = CookieHelper.getTotalCookieCount(context)
        _customCookieCount.value = CookieHelper.getCustomCookieCount(context)
    }

    fun importCustomCookiesText(rawText: String): Int {
        val count = CookieHelper.importCustomNetscapeCookies(context, rawText)
        checkLoginStatus()
        return count
    }

    fun importCustomCookiesUri(uri: android.net.Uri): Int {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val rawText = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
            importCustomCookiesText(rawText)
        } catch (e: Exception) {
            0
        }
    }

    fun clearAllCookies() {
        CookieHelper.clearAllCookies(context)
        checkLoginStatus()
    }

    fun logoutSite(siteName: String) {
        CookieHelper.deleteCookies(context, siteName)
        checkLoginStatus()
    }

    fun updateEmbedSubtitles(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[embedSubtitlesKey] = enabled
            }
        }
    }

    fun updateSubtitleLangs(langs: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[subtitleLangsKey] = langs
            }
        }
    }

    fun updateMaxConcurrentDownloads(limit: Int) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[maxConcurrentKey] = limit
            }
        }
    }

    fun updateDownloadSpeedLimit(limit: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[downloadSpeedLimitKey] = limit
            }
        }
    }

    fun updateCustomDownloadDir(uri: String?) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                if (uri != null) {
                    preferences[customDownloadDirKey] = uri
                } else {
                    preferences.remove(customDownloadDirKey)
                }
            }
        }
    }

    fun checkForUpdates() {
        _updateStatus.value = UpdateStatus.Checking
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = URL("https://api.github.com/repos/yt-dlp/yt-dlp/releases/latest")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", "Vidown-App")
                connection.connectTimeout = 8000
                connection.readTimeout = 8000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val latestTag = json.getString("tag_name")
                    val current = _ytdlVersion.value

                    if (latestTag != current) {
                        _updateStatus.value = UpdateStatus.UpdateAvailable(latestTag)
                    } else {
                        _updateStatus.value = UpdateStatus.UpToDate
                    }
                } else {
                    _updateStatus.value = UpdateStatus.Error("HTTP ${connection.responseCode}")
                }
            } catch (e: Exception) {
                _updateStatus.value = UpdateStatus.Error(e.message ?: "Failed to check update")
            }
        }
    }

    fun downloadUpdate() {
        _updateStatus.value = UpdateStatus.Downloading
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val downloadUrl = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp"
                val url = URL(downloadUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.instanceFollowRedirects = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                var responseCode = connection.responseCode
                var conn = connection
                var redirectCount = 0
                while ((responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307 || responseCode == 308) && redirectCount < 5) {
                    val newUrl = conn.getHeaderField("Location")
                    conn = URL(newUrl).openConnection() as HttpURLConnection
                    conn.connectTimeout = 15000
                    conn.readTimeout = 15000
                    responseCode = conn.responseCode
                    redirectCount++
                }

                if (responseCode == 200) {
                    val tempFile = File(context.filesDir, "yt-dlp.tmp")
                    val destFile = File(context.filesDir, "yt-dlp.zip")

                    BufferedInputStream(conn.inputStream).use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(8192)
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                  output.write(buffer, 0, bytesRead)
                            }
                        }
                    }

                    if (tempFile.exists() && tempFile.length() > 1000) {
                        if (destFile.exists()) destFile.delete()
                        tempFile.renameTo(destFile)

                        withContext(Dispatchers.Main) {
                            try {
                                val py = Python.getInstance()
                                val module = py.getModule("bridge")
                                module.callAttr("init_update_path", destFile.absolutePath)

                                val ytdlVer = py.getModule("yt_dlp.version").get("__version__")?.toString() ?: "Latest"
                                _ytdlVersion.value = ytdlVer
                            } catch (e: Exception) {
                            }
                        }
                        _updateStatus.value = UpdateStatus.UpToDate
                    } else {
                        _updateStatus.value = UpdateStatus.Error("Empty download")
                    }
                } else {
                    _updateStatus.value = UpdateStatus.Error("HTTP $responseCode")
                }
            } catch (e: Exception) {
                _updateStatus.value = UpdateStatus.Error(e.message ?: "Failed to download")
            }
        }
    }

    private val _appUpdateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val appUpdateState = _appUpdateState.asStateFlow()

    fun resetAppUpdateState() {
        _appUpdateState.value = AppUpdateState.Idle
    }

    fun checkAppUpdates(manual: Boolean = true) {
        _appUpdateState.value = AppUpdateState.Checking
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = URL("https://api.github.com/repos/leugard22/vidown/releases/latest")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", "Vidown-App")
                connection.connectTimeout = 8000
                connection.readTimeout = 8000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val latestTagName = json.optString("tag_name", "").removePrefix("v").trim()
                    val body = json.optString("body", "No release notes provided.")
                    val assetsArray = json.optJSONArray("assets")

                    val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                    val currentVersionName = (pInfo.versionName ?: "1.0.0").removePrefix("v").trim()

                    if (latestTagName.isNotEmpty() && isNewerVersion(latestTagName, currentVersionName)) {
                        var chosenUrl = ""
                        var chosenSize = 0L

                        if (assetsArray != null && assetsArray.length() > 0) {
                            val apkAssets = mutableListOf<JSONObject>()
                            for (i in 0 until assetsArray.length()) {
                                val asset = assetsArray.getJSONObject(i)
                                val name = asset.optString("name", "")
                                if (name.endsWith(".apk", ignoreCase = true)) {
                                    apkAssets.add(asset)
                                }
                            }

                            val supportedAbis = android.os.Build.SUPPORTED_ABIS.toList()
                            var selectedAsset: JSONObject? = null
                            for (abi in supportedAbis) {
                                val match = apkAssets.firstOrNull { it.optString("name").contains(abi, ignoreCase = true) }
                                if (match != null) {
                                    selectedAsset = match
                                    break
                                }
                            }

                            if (selectedAsset == null) {
                                selectedAsset = apkAssets.firstOrNull { it.optString("name").contains("universal", ignoreCase = true) }
                                    ?: apkAssets.firstOrNull()
                            }

                            if (selectedAsset != null) {
                                chosenUrl = selectedAsset.optString("browser_download_url", "")
                                chosenSize = selectedAsset.optLong("size", 0L)
                            }
                        }

                        if (chosenUrl.isNotEmpty()) {
                            _appUpdateState.value = AppUpdateState.UpdateAvailable(
                                latestVersionName = latestTagName,
                                latestVersionCode = 0L,
                                releaseNotes = body,
                                downloadUrl = chosenUrl,
                                sizeBytes = chosenSize
                            )
                        } else {
                            if (manual) {
                                _appUpdateState.value = AppUpdateState.UpToDate
                            } else {
                                _appUpdateState.value = AppUpdateState.Idle
                            }
                        }
                    } else {
                        if (manual) {
                            _appUpdateState.value = AppUpdateState.UpToDate
                        } else {
                            _appUpdateState.value = AppUpdateState.Idle
                        }
                    }
                } else {
                    if (manual) {
                        _appUpdateState.value = AppUpdateState.Error("HTTP ${connection.responseCode}")
                    } else {
                        _appUpdateState.value = AppUpdateState.Idle
                    }
                }
            } catch (e: Exception) {
                if (manual) {
                    _appUpdateState.value = AppUpdateState.Error(e.message ?: "Failed to check app updates")
                } else {
                    _appUpdateState.value = AppUpdateState.Idle
                }
            }
        }
    }

    fun downloadAppUpdate(downloadUrl: String) {
        _appUpdateState.value = AppUpdateState.Downloading(0f)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var conn = URL(downloadUrl).openConnection() as HttpURLConnection
                conn.setRequestProperty("User-Agent", "Vidown-App")
                conn.instanceFollowRedirects = true
                conn.connectTimeout = 15000
                conn.readTimeout = 15000

                var responseCode = conn.responseCode
                var redirectCount = 0
                while ((responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307 || responseCode == 308) && redirectCount < 5) {
                    val newUrl = conn.getHeaderField("Location")
                    conn = URL(newUrl).openConnection() as HttpURLConnection
                    conn.setRequestProperty("User-Agent", "Vidown-App")
                    conn.connectTimeout = 15000
                    conn.readTimeout = 15000
                    responseCode = conn.responseCode
                    redirectCount++
                }

                if (responseCode == 200) {
                    val totalSize = conn.contentLengthLong
                    val destFile = File(context.externalCacheDir ?: context.cacheDir, "vidown_update.apk")
                    if (destFile.exists()) destFile.delete()

                    BufferedInputStream(conn.inputStream).use { input ->
                        FileOutputStream(destFile).use { output ->
                            val buffer = ByteArray(8192)
                            var bytesRead: Int
                            var downloaded = 0L
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                downloaded += bytesRead
                                if (totalSize > 0) {
                                    val progress = downloaded.toFloat() / totalSize.toFloat()
                                    _appUpdateState.value = AppUpdateState.Downloading(progress)
                                }
                            }
                        }
                    }

                    if (destFile.exists() && destFile.length() > 0) {
                        _appUpdateState.value = AppUpdateState.ReadyToInstall(destFile)
                        installApk(destFile)
                    } else {
                        _appUpdateState.value = AppUpdateState.Error("Downloaded file is empty")
                    }
                } else {
                    _appUpdateState.value = AppUpdateState.Error("HTTP $responseCode")
                }
            } catch (e: Exception) {
                _appUpdateState.value = AppUpdateState.Error(e.message ?: "Download failed")
            }
        }
    }

    fun installApk(file: File) {
        try {
            val apkUri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            _appUpdateState.value = AppUpdateState.Error(e.message ?: "Failed to launch installer")
        }
    }
}

sealed interface UpdateStatus {
    object Idle : UpdateStatus
    object Checking : UpdateStatus
    data class UpdateAvailable(val latestVersion: String) : UpdateStatus
    object Downloading : UpdateStatus
    object UpToDate : UpdateStatus
    data class Error(val message: String) : UpdateStatus
}

sealed interface AppUpdateState {
    object Idle : AppUpdateState
    object Checking : AppUpdateState
    data class UpdateAvailable(
        val latestVersionName: String,
        val latestVersionCode: Long,
        val releaseNotes: String,
        val downloadUrl: String,
        val sizeBytes: Long
    ) : AppUpdateState
    data class Downloading(val progress: Float) : AppUpdateState
    data class ReadyToInstall(val apkFile: File) : AppUpdateState
    object UpToDate : AppUpdateState
    data class Error(val message: String) : AppUpdateState
}

private fun isNewerVersion(latest: String, current: String): Boolean {
    val cleanLatest = latest.removePrefix("v").trim()
    val cleanCurrent = current.removePrefix("v").trim()
    if (cleanLatest == cleanCurrent) return false

    val latestParts = cleanLatest.split(".", "-", "_").mapNotNull { it.toIntOrNull() }
    val currentParts = cleanCurrent.split(".", "-", "_").mapNotNull { it.toIntOrNull() }

    val maxLength = maxOf(latestParts.size, currentParts.size)
    for (i in 0 until maxLength) {
        val latestVal = latestParts.getOrElse(i) { 0 }
        val currentVal = currentParts.getOrElse(i) { 0 }
        if (latestVal > currentVal) return true
        if (latestVal < currentVal) return false
    }
    return false
}
