package app.vidown.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vidown.ui.settings.components.SettingItemDivider
import app.vidown.ui.settings.components.SettingSectionCard
import app.vidown.ui.util.formatFileSize

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val defaultQuality by viewModel.defaultQuality.collectAsStateWithLifecycle()
    val appTheme by viewModel.appTheme.collectAsStateWithLifecycle()
    val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()
    val colorAccent by viewModel.colorAccent.collectAsStateWithLifecycle()
    val maxConcurrentDownloads by viewModel.maxConcurrentDownloads.collectAsStateWithLifecycle()
    val downloadSpeedLimit by viewModel.downloadSpeedLimit.collectAsStateWithLifecycle()
    val customDownloadDir by viewModel.customDownloadDir.collectAsStateWithLifecycle()
    val embedSubtitles by viewModel.embedSubtitles.collectAsStateWithLifecycle()
    val subtitleLangs by viewModel.subtitleLangs.collectAsStateWithLifecycle()
    val wifiOnlyDownloads by viewModel.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val autoResumeReconnect by viewModel.autoResumeReconnect.collectAsStateWithLifecycle()
    val autoResumeBoot by viewModel.autoResumeBoot.collectAsStateWithLifecycle()
    val preferredVideoCodec by viewModel.preferredVideoCodec.collectAsStateWithLifecycle()
    val preferredAudioFormat by viewModel.preferredAudioFormat.collectAsStateWithLifecycle()
    val preferredAudioBitrate by viewModel.preferredAudioBitrate.collectAsStateWithLifecycle()
    val filenameTemplate by viewModel.filenameTemplate.collectAsStateWithLifecycle()
    val pythonVersion by viewModel.pythonVersion.collectAsStateWithLifecycle()
    val ytdlVersion by viewModel.ytdlVersion.collectAsStateWithLifecycle()
    val updateStatus by viewModel.updateStatus.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()

    val youtubeLoggedIn by viewModel.youtubeLoggedIn.collectAsStateWithLifecycle()
    val instagramLoggedIn by viewModel.instagramLoggedIn.collectAsStateWithLifecycle()
    val twitterLoggedIn by viewModel.twitterLoggedIn.collectAsStateWithLifecycle()
    val tiktokLoggedIn by viewModel.tiktokLoggedIn.collectAsStateWithLifecycle()
    val totalCookieCount by viewModel.totalCookieCount.collectAsStateWithLifecycle()
    val customCookieCount by viewModel.customCookieCount.collectAsStateWithLifecycle()

    var showSubLangsDialog by remember { mutableStateOf(false) }
    var showPasteCookieDialog by remember { mutableStateOf(false) }
    var showClearCookiesDialog by remember { mutableStateOf(false) }
    var pasteCookieText by remember { mutableStateOf("") }
    var showFilenameDialog by remember { mutableStateOf(false) }

    var isQualityExpanded by remember { mutableStateOf(false) }
    var isThemeExpanded by remember { mutableStateOf(false) }
    var isConcurrentExpanded by remember { mutableStateOf(false) }
    var isSpeedLimitExpanded by remember { mutableStateOf(false) }
    var isCodecExpanded by remember { mutableStateOf(false) }
    var isAudioFormatExpanded by remember { mutableStateOf(false) }
    var isAudioBitrateExpanded by remember { mutableStateOf(false) }

    val qualityOptions = mapOf(
        "best" to "Best quality (auto)",
        "1080p" to "1080p Full HD",
        "720p" to "720p HD",
        "480p" to "480p SD",
        "audio" to "Audio only (MP3)"
    )

    val themeOptions = mapOf(
        "system" to "System default",
        "light" to "Light",
        "dark" to "Dark",
        "oled" to "Pure black (OLED)"
    )

    val speedLimitOptions = mapOf(
        "none" to "Unlimited",
        "100k" to "100 KB/s",
        "500k" to "500 KB/s",
        "1m" to "1 MB/s",
        "2m" to "2 MB/s",
        "5m" to "5 MB/s"
    )

    val codecOptions = mapOf(
        "any" to "Any (best available)",
        "h264" to "H.264 (broad compatibility)",
        "vp9" to "VP9 (balanced)",
        "av1" to "AV1 (high compression)"
    )

    val audioFormatOptions = mapOf(
        "mp3" to "MP3",
        "m4a" to "M4A",
        "aac" to "AAC",
        "opus" to "OPUS",
        "flac" to "FLAC"
    )

    val audioBitrateOptions = mapOf(
        "320" to "320 kbps (highest)",
        "256" to "256 kbps",
        "192" to "192 kbps (standard)",
        "128" to "128 kbps"
    )

    val dirPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
                viewModel.updateCustomDownloadDir(uri.toString())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val cookieFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomCookiesUri(uri)
        }
    }

    val loginLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.checkLoginStatus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Configure appearance, storage, audio/video codecs, and engine updates",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(24.dp))

        SettingSectionCard(title = "Appearance") {
            ExpandableSettingItem(
                icon = Icons.Default.Palette,
                title = "App theme",
                subtitle = themeOptions[appTheme] ?: "System default",
                isExpanded = isThemeExpanded,
                onToggle = { isThemeExpanded = !isThemeExpanded }
            ) {
                themeOptions.forEach { (key, label) ->
                    val isSelected = key == appTheme
                    RadioOptionRow(
                        label = label,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateAppTheme(key)
                            isThemeExpanded = false
                        }
                    )
                }
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                SettingItemDivider()
                SwitchSettingRow(
                    icon = Icons.Default.Palette,
                    title = "Dynamic color",
                    subtitle = "Use wallpaper accent colors (Material You)",
                    checked = useDynamicColor,
                    onCheckedChange = { viewModel.updateUseDynamicColor(it) }
                )
            }

            if (!useDynamicColor) {
                SettingItemDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Accent color preset",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val accents = listOf(
                        "default" to ("Indigo" to app.vidown.ui.theme.BrandPrimary),
                        "ocean_blue" to ("Ocean" to app.vidown.ui.theme.OceanBluePrimary),
                        "emerald_green" to ("Emerald" to app.vidown.ui.theme.EmeraldGreenPrimary),
                        "sunset_orange" to ("Sunset" to app.vidown.ui.theme.SunsetOrangePrimary),
                        "crimson_red" to ("Crimson" to app.vidown.ui.theme.CrimsonRedPrimary)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        accents.forEach { (key, pair) ->
                            val (label, accentColor) = pair
                            val isSelected = colorAccent == key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateColorAccent(key)
                                    }
                                    .padding(6.dp)
                            ) {
                                Surface(
                                    color = accentColor,
                                    shape = CircleShape,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    if (isSelected) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Surface(
                                                color = Color.White,
                                                shape = CircleShape,
                                                modifier = Modifier.size(10.dp)
                                            ) {}
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }

        SettingSectionCard(title = "Downloads & storage") {
            val dirName = if (!customDownloadDir.isNullOrEmpty()) {
                app.vidown.data.storage.CustomStorageHelper.getDirectoryName(context, customDownloadDir!!) ?: "Custom folder"
            } else {
                "Default (Movies & Music folders)"
            }

            ListItem(
                headlineContent = { Text("Download location", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                supportingContent = { Text(dirName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                leadingContent = { Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(24.dp)) },
                trailingContent = {
                    if (!customDownloadDir.isNullOrEmpty()) {
                        IconButton(onClick = { viewModel.updateCustomDownloadDir(null) }) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset location", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { dirPickerLauncher.launch(null) }
            )

            SettingItemDivider()

            ExpandableSettingItem(
                icon = Icons.Default.Download,
                title = "Concurrent downloads",
                subtitle = "$maxConcurrentDownloads active downloads",
                isExpanded = isConcurrentExpanded,
                onToggle = { isConcurrentExpanded = !isConcurrentExpanded }
            ) {
                listOf(1, 2, 3, 4, 5).forEach { limit ->
                    val isSelected = limit == maxConcurrentDownloads
                    RadioOptionRow(
                        label = "$limit concurrent download${if (limit > 1) "s" else ""}",
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateMaxConcurrentDownloads(limit)
                            isConcurrentExpanded = false
                        }
                    )
                }
            }

            SettingItemDivider()

            ExpandableSettingItem(
                icon = Icons.Default.Speed,
                title = "Download speed limit",
                subtitle = speedLimitOptions[downloadSpeedLimit] ?: "Unlimited",
                isExpanded = isSpeedLimitExpanded,
                onToggle = { isSpeedLimitExpanded = !isSpeedLimitExpanded }
            ) {
                speedLimitOptions.forEach { (key, label) ->
                    val isSelected = key == downloadSpeedLimit
                    RadioOptionRow(
                        label = label,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateDownloadSpeedLimit(key)
                            isSpeedLimitExpanded = false
                        }
                    )
                }
            }

            SettingItemDivider()

            SwitchSettingRow(
                icon = Icons.Default.Wifi,
                title = "Download on Wi-Fi only",
                subtitle = "Pause downloads when connected to mobile data",
                checked = wifiOnlyDownloads,
                onCheckedChange = { viewModel.updateWifiOnlyDownloads(it) }
            )

            SettingItemDivider()

            SwitchSettingRow(
                icon = Icons.Default.Sync,
                title = "Auto-resume on network reconnect",
                subtitle = "Resume interrupted downloads when connection restores",
                checked = autoResumeReconnect,
                onCheckedChange = { viewModel.updateAutoResumeReconnect(it) }
            )

            SettingItemDivider()

            SwitchSettingRow(
                icon = Icons.Default.RestartAlt,
                title = "Auto-resume on system boot",
                subtitle = "Resume queued downloads after device restarts",
                checked = autoResumeBoot,
                onCheckedChange = { viewModel.updateAutoResumeBoot(it) }
            )
        }

        SettingSectionCard(title = "Media & formats") {
            ExpandableSettingItem(
                icon = Icons.Default.VideoSettings,
                title = "Default quality",
                subtitle = qualityOptions[defaultQuality] ?: "Best quality (auto)",
                isExpanded = isQualityExpanded,
                onToggle = { isQualityExpanded = !isQualityExpanded }
            ) {
                qualityOptions.forEach { (key, label) ->
                    val isSelected = key == defaultQuality
                    RadioOptionRow(
                        label = label,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateDefaultQuality(key)
                            isQualityExpanded = false
                        }
                    )
                }
            }

            SettingItemDivider()

            ExpandableSettingItem(
                icon = Icons.Default.Code,
                title = "Preferred video codec",
                subtitle = codecOptions[preferredVideoCodec] ?: "Any (best available)",
                isExpanded = isCodecExpanded,
                onToggle = { isCodecExpanded = !isCodecExpanded }
            ) {
                codecOptions.forEach { (key, label) ->
                    val isSelected = key == preferredVideoCodec
                    RadioOptionRow(
                        label = label,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updatePreferredVideoCodec(key)
                            isCodecExpanded = false
                        }
                    )
                }
            }

            SettingItemDivider()

            ExpandableSettingItem(
                icon = Icons.Default.MusicNote,
                title = "Preferred audio format",
                subtitle = audioFormatOptions[preferredAudioFormat] ?: "MP3",
                isExpanded = isAudioFormatExpanded,
                onToggle = { isAudioFormatExpanded = !isAudioFormatExpanded }
            ) {
                audioFormatOptions.forEach { (key, label) ->
                    val isSelected = key == preferredAudioFormat
                    RadioOptionRow(
                        label = label,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updatePreferredAudioFormat(key)
                            isAudioFormatExpanded = false
                        }
                    )
                }
            }

            SettingItemDivider()

            ExpandableSettingItem(
                icon = Icons.Default.Speed,
                title = "Audio bitrate",
                subtitle = audioBitrateOptions[preferredAudioBitrate] ?: "320 kbps (highest)",
                isExpanded = isAudioBitrateExpanded,
                onToggle = { isAudioBitrateExpanded = !isAudioBitrateExpanded }
            ) {
                audioBitrateOptions.forEach { (key, label) ->
                    val isSelected = key == preferredAudioBitrate
                    RadioOptionRow(
                        label = label,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updatePreferredAudioBitrate(key)
                            isAudioBitrateExpanded = false
                        }
                    )
                }
            }

            SettingItemDivider()

            SwitchSettingRow(
                icon = Icons.Default.Subtitles,
                title = "Embed subtitles",
                subtitle = "Download and mux subtitles directly into video containers",
                checked = embedSubtitles,
                onCheckedChange = { viewModel.updateEmbedSubtitles(it) }
            )

            if (embedSubtitles) {
                SettingItemDivider()
                ListItem(
                    headlineContent = { Text("Subtitle languages", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                    supportingContent = { Text("Selected: $subtitleLangs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                    leadingContent = { Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(24.dp)) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { showSubLangsDialog = true }
                )
            }

            SettingItemDivider()

            ListItem(
                headlineContent = { Text("Filename template", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                supportingContent = { Text(filenameTemplate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                leadingContent = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(24.dp)) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { showFilenameDialog = true }
            )
        }

        SettingSectionCard(title = "Account logins") {
            val platforms = listOf(
                Triple("YouTube", youtubeLoggedIn, app.vidown.ui.theme.PlatformYoutube),
                Triple("Instagram", instagramLoggedIn, app.vidown.ui.theme.PlatformInstagram),
                Triple("Twitter", twitterLoggedIn, app.vidown.ui.theme.PlatformTwitter),
                Triple("TikTok", tiktokLoggedIn, app.vidown.ui.theme.PlatformTiktok)
            )

            platforms.forEachIndexed { index, (name, isLoggedIn, brandColor) ->
                ListItem(
                    headlineContent = { Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                    supportingContent = {
                        Text(
                            text = if (isLoggedIn) "Logged in (active session)" else "Logged out",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLoggedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = if (isLoggedIn) brandColor else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isLoggedIn) {
                                TextButton(onClick = { viewModel.logoutSite(name) }) {
                                    Text("Logout", color = MaterialTheme.colorScheme.error)
                                }
                            }
                            TextButton(onClick = {
                                val intent = Intent(context, LoginActivity::class.java).apply {
                                    putExtra("site_name", name)
                                }
                                loginLauncher.launch(intent)
                            }) {
                                Text(if (isLoggedIn) "Re-login" else "Login")
                            }
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )

                if (index < platforms.lastIndex) {
                    SettingItemDivider()
                }
            }
        }

        SettingSectionCard(title = "Cookies & authentication") {
            ListItem(
                headlineContent = { Text("Active cookies", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                supportingContent = {
                    Text(
                        text = if (totalCookieCount > 0) "$totalCookieCount active cookie rules ($customCookieCount custom)" else "No custom cookies loaded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = { Icon(Icons.Default.Cookie, contentDescription = null, modifier = Modifier.size(24.dp)) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            SettingItemDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { cookieFilePickerLauncher.launch("*/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Import file")
                }

                Button(
                    onClick = { showPasteCookieDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Paste text")
                }
            }

            if (totalCookieCount > 0) {
                SettingItemDivider()
                ListItem(
                    headlineContent = { Text("Clear all cookies", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) },
                    supportingContent = { Text("Remove stored cookies and log out of all sites", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                    leadingContent = { Icon(Icons.Default.RestartAlt, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(24.dp)) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { showClearCookiesDialog = true }
                )
            }
        }

        SettingSectionCard(title = "System & engine") {
            ListItem(
                headlineContent = { Text("yt-dlp core engine", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                supportingContent = { Text("Version: $ytdlVersion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                leadingContent = { Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(24.dp)) },
                trailingContent = {
                    when (updateStatus) {
                        is UpdateStatus.Checking, is UpdateStatus.Downloading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        is UpdateStatus.UpdateAvailable -> {
                            Button(
                                onClick = { viewModel.downloadUpdate() },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Install update")
                            }
                        }
                        else -> {
                            TextButton(onClick = { viewModel.checkForUpdates() }) {
                                Text("Check update")
                            }
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )

            SettingItemDivider()

            ListItem(
                headlineContent = { Text("Chaquopy Python runtime", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                supportingContent = { Text("Version: $pythonVersion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                leadingContent = { Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(24.dp)) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showSubLangsDialog) {
        SubtitleLangsDialog(
            currentLangs = subtitleLangs,
            onDismiss = { showSubLangsDialog = false },
            onSave = { viewModel.updateSubtitleLangs(it) }
        )
    }

    if (showFilenameDialog) {
        FilenameTemplateDialog(
            currentTemplate = filenameTemplate,
            onDismiss = { showFilenameDialog = false },
            onSave = { viewModel.updateFilenameTemplate(it) }
        )
    }

    if (showPasteCookieDialog) {
        AlertDialog(
            onDismissRequest = { showPasteCookieDialog = false },
            title = { Text("Paste Netscape cookies", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = pasteCookieText,
                    onValueChange = { pasteCookieText = it },
                    placeholder = { Text("Paste raw cookies.txt content here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.importCustomCookiesText(pasteCookieText)
                    pasteCookieText = ""
                    showPasteCookieDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteCookieDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showClearCookiesDialog) {
        AlertDialog(
            onDismissRequest = { showClearCookiesDialog = false },
            title = { Text("Clear all cookies?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = { Text("This will remove all session cookies and log you out of YouTube, Instagram, TikTok, and X.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllCookies()
                        showClearCookiesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCookiesDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val currentUpdateState = appUpdateState
    if (currentUpdateState is AppUpdateState.UpdateAvailable) {
        AppUpdateDialog(
            state = currentUpdateState,
            onConfirm = { viewModel.downloadAppUpdate(currentUpdateState.downloadUrl) },
            onDismiss = { viewModel.resetAppUpdateState() }
        )
    }
}

@Composable
private fun ExpandableSettingItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "ArrowRotation"
    )

    Column(modifier = Modifier.animateContentSize()) {
        ListItem(
            headlineContent = { Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
            supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
            leadingContent = { Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp)) },
            trailingContent = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotationAngle)
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable(onClick = onToggle)
        )

        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                content()
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
        leadingContent = { Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp)) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
private fun RadioOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        leadingContent = {
            RadioButton(
                selected = isSelected,
                onClick = onClick
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
fun FilenameTemplateDialog(
    currentTemplate: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var templateText by remember { mutableStateOf(currentTemplate) }
    val tags = listOf(
        "%(title)s" to "Title",
        "%(uploader)s" to "Uploader",
        "%(upload_date)s" to "Date",
        "%(id)s" to "ID",
        "%(ext)s" to "Extension"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filename template", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Configure how downloaded files are named on disk:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = templateText,
                    onValueChange = { templateText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Click to insert variable tags:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { (tag, label) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { templateText += tag }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(templateText)
                onDismiss()
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SubtitleLangsDialog(
    currentLangs: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val commonLangs = listOf(
        "en" to "English",
        "es" to "Spanish",
        "fr" to "French",
        "zh" to "Chinese",
        "ja" to "Japanese",
        "de" to "German",
        "ru" to "Russian",
        "pt" to "Portuguese",
        "ar" to "Arabic"
    )
    val commonCodes = commonLangs.map { it.first }

    val initialSelected = remember(currentLangs) {
        currentLangs.split(",")
            .map { it.trim() }
            .filter { it in commonCodes }
    }
    val selectedCodes = remember { mutableStateListOf<String>().apply { addAll(initialSelected) } }

    val initialCustom = remember(currentLangs) {
        currentLangs.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() && it !in commonCodes }
            .joinToString(", ")
    }
    var customCodesText by remember { mutableStateOf(initialCustom) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Subtitle languages",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select preferred subtitle languages to embed:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                commonLangs.forEach { (code, name) ->
                    val isChecked = selectedCodes.contains(code)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isChecked) {
                                    selectedCodes.remove(code)
                                } else {
                                    selectedCodes.add(code)
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    selectedCodes.add(code)
                                } else {
                                    selectedCodes.remove(code)
                                }
                            }
                        )
                        Text(text = name, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = customCodesText,
                    onValueChange = { customCodesText = it },
                    label = { Text("Custom codes") },
                    placeholder = { Text("e.g. all, zh-Hant, es-orig") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val customList = customCodesText.split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    val finalLangs = (selectedCodes + customList).distinct().joinToString(",")
                    onSave(if (finalLangs.isEmpty()) "en" else finalLangs)
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AppUpdateDialog(
    state: AppUpdateState.UpdateAvailable,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New update available: v${state.latestVersionName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (state.sizeBytes > 0L) {
                    Text(
                        text = "Download size: ${state.sizeBytes.formatFileSize()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = "Changelog:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = state.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Update now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
}
