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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import app.vidown.ui.util.formatFileSize
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val defaultQuality by viewModel.defaultQuality.collectAsStateWithLifecycle()
    val appTheme by viewModel.appTheme.collectAsStateWithLifecycle()
    val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()
    val colorAccent by viewModel.colorAccent.collectAsStateWithLifecycle()
    val maxConcurrentDownloads by viewModel.maxConcurrentDownloads.collectAsStateWithLifecycle()
    val downloadSpeedLimit by viewModel.downloadSpeedLimit.collectAsStateWithLifecycle()
    val customDownloadDir by viewModel.customDownloadDir.collectAsStateWithLifecycle()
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

    var showSubLangsDialog by remember { mutableStateOf(false) }

    val youtubeLoggedIn by viewModel.youtubeLoggedIn.collectAsStateWithLifecycle()
    val instagramLoggedIn by viewModel.instagramLoggedIn.collectAsStateWithLifecycle()
    val twitterLoggedIn by viewModel.twitterLoggedIn.collectAsStateWithLifecycle()
    val tiktokLoggedIn by viewModel.tiktokLoggedIn.collectAsStateWithLifecycle()
    val totalCookieCount by viewModel.totalCookieCount.collectAsStateWithLifecycle()
    val customCookieCount by viewModel.customCookieCount.collectAsStateWithLifecycle()

    var showPasteCookieDialog by remember { mutableStateOf(false) }
    var showClearCookiesDialog by remember { mutableStateOf(false) }
    var pasteCookieText by remember { mutableStateOf("") }

    val cookieFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomCookiesUri(uri)
        }
    }

    var isQualityExpanded by remember { mutableStateOf(false) }
    var isThemeExpanded by remember { mutableStateOf(false) }
    var isConcurrentExpanded by remember { mutableStateOf(false) }
    var isSpeedLimitExpanded by remember { mutableStateOf(false) }
    var isCodecExpanded by remember { mutableStateOf(false) }
    var isAudioFormatExpanded by remember { mutableStateOf(false) }
    var isAudioBitrateExpanded by remember { mutableStateOf(false) }
    var isTemplateExpanded by remember { mutableStateOf(false) }

    val codecRotationAngle by animateFloatAsState(
        targetValue = if (isCodecExpanded) 180f else 0f,
        label = "CodecArrowRotation"
    )
    val audioFormatRotationAngle by animateFloatAsState(
        targetValue = if (isAudioFormatExpanded) 180f else 0f,
        label = "AudioFormatArrowRotation"
    )
    val audioBitrateRotationAngle by animateFloatAsState(
        targetValue = if (isAudioBitrateExpanded) 180f else 0f,
        label = "AudioBitrateArrowRotation"
    )
    val templateRotationAngle by animateFloatAsState(
        targetValue = if (isTemplateExpanded) 180f else 0f,
        label = "TemplateArrowRotation"
    )

    val codecOptions = mapOf(
        "any" to "Any (Best Quality)",
        "h264" to "H.264 (Maximum Compatibility)",
        "vp9" to "VP9 (Balanced)",
        "av1" to "AV1 (Highest Compression)"
    )

    val audioFormatOptions = mapOf(
        "mp3" to "MP3",
        "m4a" to "M4A",
        "aac" to "AAC",
        "opus" to "OPUS",
        "flac" to "FLAC"
    )

    val audioBitrateOptions = mapOf(
        "320" to "320 kbps",
        "256" to "256 kbps",
        "192" to "192 kbps",
        "128" to "128 kbps"
    )

    val templateOptions = mapOf(
        "%(title)s.%(ext)s" to "Title Only",
        "%(uploader)s - %(title)s.%(ext)s" to "Title + Channel / Uploader",
        "%(upload_date)s - %(title)s.%(ext)s" to "Upload Date + Title",
        "%(title)s [%(id)s].%(ext)s" to "Title + Video ID"
    )

    val qualityRotationAngle by animateFloatAsState(
        targetValue = if (isQualityExpanded) 180f else 0f,
        label = "QualityArrowRotation"
    )
    val themeRotationAngle by animateFloatAsState(
        targetValue = if (isThemeExpanded) 180f else 0f,
        label = "ThemeArrowRotation"
    )
    val concurrentRotationAngle by animateFloatAsState(
        targetValue = if (isConcurrentExpanded) 180f else 0f,
        label = "ConcurrentArrowRotation"
    )
    val speedLimitRotationAngle by animateFloatAsState(
        targetValue = if (isSpeedLimitExpanded) 180f else 0f,
        label = "SpeedLimitArrowRotation"
    )

    val qualityOptions = mapOf(
        "best" to "Best",
        "1080p" to "1080p Video",
        "720p" to "720p Video",
        "480p" to "480p Video",
        "audio" to "Audio"
    )

    val themeOptions = mapOf(
        "system" to "System Default",
        "light" to "Light",
        "dark" to "Dark",
        "oled" to "Pure Black (OLED)"
    )

    val speedLimitOptions = mapOf(
        "none" to "Unlimited",
        "100k" to "100 KB/s",
        "500k" to "500 KB/s",
        "1m" to "1 MB/s",
        "2m" to "2 MB/s",
        "5m" to "5 MB/s"
    )

    val context = LocalContext.current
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

    val loginLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.checkLoginStatus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(28.dp))

        SectionLabel("General Preferences")
        Spacer(modifier = Modifier.height(10.dp))

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        text = "Default Quality",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = qualityOptions[defaultQuality] ?: "Best",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(qualityRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isQualityExpanded = !isQualityExpanded }
            )

            if (isQualityExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                qualityOptions.forEach { (key, label) ->
                    val isSelected = key == defaultQuality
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
                                onClick = {
                                    viewModel.updateDefaultQuality(key)
                                    isQualityExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updateDefaultQuality(key)
                            isQualityExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "App Theme",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = themeOptions[appTheme] ?: "System Default",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(themeRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isThemeExpanded = !isThemeExpanded }
            )

            if (isThemeExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                themeOptions.forEach { (key, label) ->
                    val isSelected = key == appTheme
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
                                onClick = {
                                    viewModel.updateAppTheme(key)
                                    isThemeExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updateAppTheme(key)
                            isThemeExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                ListItem(
                    headlineContent = {
                        Text(
                            text = "Dynamic Color",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    supportingContent = {
                        Text(
                            text = "Use system wallpaper colors (Material You)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = useDynamicColor,
                            onCheckedChange = { viewModel.updateUseDynamicColor(it) }
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        headlineColor = MaterialTheme.colorScheme.onSurface,
                        leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            if (!useDynamicColor) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Accent Color Preset",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val accents = listOf(
                        "default" to ("Purple" to app.vidown.ui.theme.BrandPrimary),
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
                                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.updateColorAccent(key) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(accentColor),
                                    contentAlignment = androidx.compose.ui.Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(androidx.compose.foundation.shape.CircleShape)
                                                .background(Color.White)
                                        )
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

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Max Concurrent Downloads",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = "$maxConcurrentDownloads active downloads",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(concurrentRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isConcurrentExpanded = !isConcurrentExpanded }
            )

            if (isConcurrentExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                listOf(1, 2, 3, 4, 5).forEach { limit ->
                    val isSelected = limit == maxConcurrentDownloads
                    ListItem(
                        headlineContent = {
                            Text(
                                text = "$limit Active Download${if (limit > 1) "s" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        leadingContent = {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    viewModel.updateMaxConcurrentDownloads(limit)
                                    isConcurrentExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updateMaxConcurrentDownloads(limit)
                            isConcurrentExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Download Speed Limit",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = speedLimitOptions[downloadSpeedLimit] ?: "Unlimited",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(speedLimitRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isSpeedLimitExpanded = !isSpeedLimitExpanded }
            )

            if (isSpeedLimitExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                speedLimitOptions.forEach { (key, label) ->
                    val isSelected = key == downloadSpeedLimit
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
                                onClick = {
                                    viewModel.updateDownloadSpeedLimit(key)
                                    isSpeedLimitExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updateDownloadSpeedLimit(key)
                            isSpeedLimitExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            val dirName = if (!customDownloadDir.isNullOrEmpty()) {
                app.vidown.data.storage.CustomStorageHelper.getDirectoryName(context, customDownloadDir!!) ?: "Custom Folder"
            } else {
                "Default (Movies / Music)"
            }

            ListItem(
                headlineContent = {
                    Text(
                        text = "Download Location",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = dirName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    if (!customDownloadDir.isNullOrEmpty()) {
                        IconButton(onClick = { viewModel.updateCustomDownloadDir(null) }) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Reset Location",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.clickable { dirPickerLauncher.launch(null) }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            val embedSubtitles by viewModel.embedSubtitles.collectAsStateWithLifecycle()
            ListItem(
                headlineContent = {
                    Text(
                        text = "Embed Subtitles",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = "Download and mux subtitles into video files",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Switch(
                        checked = embedSubtitles,
                        onCheckedChange = { viewModel.updateEmbedSubtitles(it) }
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            if (embedSubtitles) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                ListItem(
                    headlineContent = {
                        Text(
                            text = "Subtitle Languages",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    supportingContent = {
                        Text(
                            text = subtitleLangs.split(",").joinToString(", ") { it.trim() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        headlineColor = MaterialTheme.colorScheme.onSurface,
                        leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.clickable { showSubLangsDialog = true }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionLabel("Network & Background Reliability")
        Spacer(modifier = Modifier.height(10.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        text = "Download over Wi-Fi Only",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = "Pause active downloads when connected to cellular data",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Switch(
                        checked = wifiOnlyDownloads,
                        onCheckedChange = { viewModel.updateWifiOnlyDownloads(it) }
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Auto-Resume on Reconnect",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = "Automatically resume downloads when network connection is restored",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Switch(
                        checked = autoResumeReconnect,
                        onCheckedChange = { viewModel.updateAutoResumeReconnect(it) }
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Auto-Resume on Device Startup",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = "Resume pending download queue after device reboots",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Switch(
                        checked = autoResumeBoot,
                        onCheckedChange = { viewModel.updateAutoResumeBoot(it) }
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionLabel("Media & Format Options")
        Spacer(modifier = Modifier.height(10.dp))

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        text = "Preferred Video Codec",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = codecOptions[preferredVideoCodec] ?: "Any (Best Quality)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(codecRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isCodecExpanded = !isCodecExpanded }
            )

            if (isCodecExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                codecOptions.forEach { (key, label) ->
                    val isSelected = key == preferredVideoCodec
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
                                onClick = {
                                    viewModel.updatePreferredVideoCodec(key)
                                    isCodecExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updatePreferredVideoCodec(key)
                            isCodecExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Preferred Audio Format",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = audioFormatOptions[preferredAudioFormat] ?: "MP3",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(audioFormatRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isAudioFormatExpanded = !isAudioFormatExpanded }
            )

            if (isAudioFormatExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                audioFormatOptions.forEach { (key, label) ->
                    val isSelected = key == preferredAudioFormat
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
                                onClick = {
                                    viewModel.updatePreferredAudioFormat(key)
                                    isAudioFormatExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updatePreferredAudioFormat(key)
                            isAudioFormatExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Preferred Audio Bitrate",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = audioBitrateOptions[preferredAudioBitrate] ?: "192 kbps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SettingsSuggest,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(audioBitrateRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isAudioBitrateExpanded = !isAudioBitrateExpanded }
            )

            if (isAudioBitrateExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                audioBitrateOptions.forEach { (key, label) ->
                    val isSelected = key == preferredAudioBitrate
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
                                onClick = {
                                    viewModel.updatePreferredAudioBitrate(key)
                                    isAudioBitrateExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updatePreferredAudioBitrate(key)
                            isAudioBitrateExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Filename Template",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = templateOptions[filenameTemplate] ?: filenameTemplate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier
                            .rotate(templateRotationAngle)
                            .size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    trailingIconColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.clickable { isTemplateExpanded = !isTemplateExpanded }
            )

            if (isTemplateExpanded) {
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                templateOptions.forEach { (key, label) ->
                    val isSelected = key == filenameTemplate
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
                                onClick = {
                                    viewModel.updateFilenameTemplate(key)
                                    isTemplateExpanded = false
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            viewModel.updateFilenameTemplate(key)
                            isTemplateExpanded = false
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionLabel("Site Accounts")
        Spacer(modifier = Modifier.height(10.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            val platforms = listOf(
                "YouTube" to youtubeLoggedIn,
                "Instagram" to instagramLoggedIn,
                "Twitter" to twitterLoggedIn,
                "TikTok" to tiktokLoggedIn
            )

            platforms.forEachIndexed { index, (name, isLoggedIn) ->
                ListItem(
                    headlineContent = {
                        Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    },
                    supportingContent = {
                        Text(
                            text = if (isLoggedIn) "Logged In" else "Logged Out",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLoggedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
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
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        headlineColor = MaterialTheme.colorScheme.onSurface,
                        leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                if (index < platforms.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionLabel("Cookie Management")
        Spacer(modifier = Modifier.height(10.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        text = "Active Netscape Cookies",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = if (totalCookieCount > 0) "$totalCookieCount active cookie rules ($customCookieCount custom)" else "No custom cookies loaded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    Text(
                        text = if (totalCookieCount > 0) "Active" else "Inactive",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (totalCookieCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { cookieFilePickerLauncher.launch("*/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Import File", maxLines = 1)
                }

                Button(
                    onClick = { showPasteCookieDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Paste Text", maxLines = 1)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = {
                        val cookieText = app.vidown.data.python.CookieHelper.exportCookiesText(context)
                        if (!cookieText.isNullOrBlank()) {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, cookieText)
                                putExtra(Intent.EXTRA_TITLE, "cookies.txt")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export cookies.txt"))
                        }
                    },
                    enabled = totalCookieCount > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Export", maxLines = 1)
                }

                TextButton(
                    onClick = { showClearCookiesDialog = true },
                    enabled = totalCookieCount > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear All", maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionLabel("System")
        Spacer(modifier = Modifier.height(10.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            val currentAppVersion = remember(context) {
                try {
                    val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                    pInfo.versionName ?: "1.0.0"
                } catch (e: Exception) {
                    "1.0.0"
                }
            }

            ListItem(
                headlineContent = {
                    Text(
                        text = "Vidown Application",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    val statusText = when (val state = appUpdateState) {
                        AppUpdateState.Idle -> "v$currentAppVersion"
                        AppUpdateState.Checking -> "Checking for updates..."
                        is AppUpdateState.UpdateAvailable -> "v${state.latestVersionName} available"
                        is AppUpdateState.Downloading -> "Downloading: ${(state.progress * 100).toInt()}%"
                        is AppUpdateState.ReadyToInstall -> "Ready to install"
                        AppUpdateState.UpToDate -> "v$currentAppVersion (Up to date)"
                        is AppUpdateState.Error -> "Update failed: ${state.message}"
                    }
                    val statusColor = when (appUpdateState) {
                        is AppUpdateState.Error -> MaterialTheme.colorScheme.error
                        is AppUpdateState.UpdateAvailable, is AppUpdateState.ReadyToInstall -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outline
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    when (val state = appUpdateState) {
                        AppUpdateState.Checking, is AppUpdateState.Downloading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is AppUpdateState.UpdateAvailable -> {
                            TextButton(
                                onClick = { viewModel.downloadAppUpdate(state.downloadUrl) }
                            ) {
                                Text("Update", fontWeight = FontWeight.Bold)
                            }
                        }
                        is AppUpdateState.ReadyToInstall -> {
                            TextButton(
                                onClick = { viewModel.installApk(state.apkFile) }
                            ) {
                                Text("Install", fontWeight = FontWeight.Bold)
                            }
                        }
                        else -> {
                            TextButton(
                                onClick = { viewModel.checkAppUpdates(manual = true) }
                            ) {
                                Text("Check")
                            }
                        }
                    }
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "Python Engine (Chaquopy)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    Text(
                        text = if (pythonVersion == "...") "Loading..." else "v$pythonVersion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = "yt-dlp Engine",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                supportingContent = {
                    val statusText = when (val status = updateStatus) {
                        UpdateStatus.Idle -> if (ytdlVersion == "...") "Loading..." else "v$ytdlVersion"
                        UpdateStatus.Checking -> "Checking for updates..."
                        is UpdateStatus.UpdateAvailable -> "Update available (v${status.latestVersion})"
                        UpdateStatus.Downloading -> "Downloading update..."
                        UpdateStatus.UpToDate -> "Engine is up to date (v$ytdlVersion)"
                        is UpdateStatus.Error -> "Update failed: ${status.message}"
                    }
                    val statusColor = when (updateStatus) {
                        is UpdateStatus.Error -> MaterialTheme.colorScheme.error
                        is UpdateStatus.UpdateAvailable -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outline
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                trailingContent = {
                    when (updateStatus) {
                        UpdateStatus.Checking, UpdateStatus.Downloading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is UpdateStatus.UpdateAvailable -> {
                            TextButton(
                                onClick = { viewModel.downloadUpdate() }
                            ) {
                                Text("Update", fontWeight = FontWeight.Bold)
                            }
                        }
                        else -> {
                            TextButton(
                                onClick = { viewModel.checkForUpdates() }
                            ) {
                                Text("Check")
                            }
                        }
                    }
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    headlineColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.height(36.dp))
    }

    if (showSubLangsDialog) {
        SubtitleLangsDialog(
            currentLangs = subtitleLangs,
            onDismiss = { showSubLangsDialog = false },
            onSave = { viewModel.updateSubtitleLangs(it) }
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

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Subtitle Languages",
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
                    label = { Text("Custom Codes") },
                    placeholder = { Text("e.g. all, zh-Hant, es-orig") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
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
fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(horizontal = 4.dp)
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
                text = "New Update: v${state.latestVersionName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (state.sizeBytes > 0L) {
                    Text(
                        text = "Download Size: ${state.sizeBytes.formatFileSize()}",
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
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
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
                Text("Update Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
}
