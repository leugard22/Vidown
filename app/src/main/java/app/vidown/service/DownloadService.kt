package app.vidown.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import app.vidown.data.db.DownloadDao
import app.vidown.data.db.DownloadEntity
import app.vidown.data.ffmpeg.FfmpegExtractor
import app.vidown.data.model.DownloadStatus
import app.vidown.data.python.ProgressCallback
import app.vidown.data.python.PythonBridge
import app.vidown.data.storage.MediaStoreManager
import app.vidown.data.storage.StorageHelper
import app.vidown.ui.MainActivity
import app.vidown.ui.util.formatDuration
import app.vidown.ui.util.formatFileSize
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import app.vidown.data.python.CookieHelper
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.vidown.data.storage.CustomStorageHelper
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AndroidEntryPoint
class DownloadService : Service() {

    @Inject
    lateinit var downloadDao: DownloadDao

    @Inject
    lateinit var pythonBridge: PythonBridge

    @Inject
    lateinit var dataStore: DataStore<Preferences>

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    private var isRunning = false
    private lateinit var storageHelper: StorageHelper
    private lateinit var ffmpegExtractor: FfmpegExtractor
    private lateinit var networkMonitor: NetworkMonitor

    private val activeJobs = ConcurrentHashMap<Long, Job>()
    private val activeProgress = ConcurrentHashMap<Long, TaskProgressInfo>()

    private data class TaskProgressInfo(
        val id: Long,
        val title: String,
        val percent: Int,
        val status: DownloadStatus,
        val downloadedBytes: Long = 0L,
        val totalBytes: Long = 0L,
        val speedBytesPerSec: Long = 0L,
        val etaSeconds: Long = 0L
    )

    private data class ProgressEvent(
        val taskId: Long,
        val percent: Int,
        val status: DownloadStatus,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long,
        val etaSeconds: Long
    )

    private val progressChannel = Channel<ProgressEvent>(Channel.UNLIMITED)
    private val activeTaskStates = ConcurrentHashMap<Long, DownloadStatus>()

    override fun onCreate() {
        super.onCreate()
        storageHelper = StorageHelper(this)
        ffmpegExtractor = FfmpegExtractor(this)
        networkMonitor = NetworkMonitor(this).apply { startMonitoring() }
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification("Starting downloader...", 0))

        startProgressConsumer()
        observeNetworkChanges()
    }

    private fun startProgressConsumer() {
        serviceScope.launch {
            val lastWriteTimes = HashMap<Long, Long>()
            for (event in progressChannel) {
                val now = System.currentTimeMillis()
                val lastWrite = lastWriteTimes[event.taskId] ?: 0L
                val isImmediate = event.status == DownloadStatus.MERGING || event.percent == 100
                if (isImmediate || (now - lastWrite >= 250L)) {
                    lastWriteTimes[event.taskId] = now
                    val dbTask = downloadDao.getDownloadById(event.taskId)
                    if (dbTask != null && dbTask.status != DownloadStatus.CANCELLED && dbTask.status != DownloadStatus.PAUSED) {
                        downloadDao.updateDownload(
                            dbTask.copy(
                                status = event.status,
                                progressPercent = event.percent,
                                downloadedBytes = event.downloadedBytes,
                                totalBytes = event.totalBytes,
                                downloadSpeed = event.speedBytesPerSec,
                                downloadEta = event.etaSeconds
                            )
                        )
                    }
                }
            }
        }
    }

    private fun observeNetworkChanges() {
        serviceScope.launch {
            networkMonitor.networkState.collect { state ->
                launch {
                    val wifiOnly = dataStore.data.map { preferences ->
                        preferences[booleanPreferencesKey("wifi_only_downloads")] ?: false
                    }.first()

                    val isNetworkSuitable = when (state) {
                        is NetworkState.Disconnected -> false
                        is NetworkState.Connected -> if (wifiOnly) !state.isMetered else true
                    }

                    if (!isNetworkSuitable) {
                        downloadDao.pauseOrphanedDownloads()
                    } else {
                        val autoResumeReconnect = dataStore.data.map { preferences ->
                            preferences[booleanPreferencesKey("auto_resume_reconnect")] ?: true
                        }.first()

                        if (autoResumeReconnect) {
                            val activeList = downloadDao.getActiveDownloads().first()
                            val pausedTasks = activeList.filter { it.status == DownloadStatus.PAUSED }

                            pausedTasks.forEach { task ->
                                downloadDao.updateDownload(task.copy(status = DownloadStatus.QUEUED))
                            }

                            if (pausedTasks.isNotEmpty()) {
                                processQueue()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        serviceScope.launch {
            downloadDao.pauseOrphanedDownloads()
            val autoResumeBoot = dataStore.data.map { preferences ->
                preferences[booleanPreferencesKey("auto_resume_boot")] ?: true
            }.first()
            if (autoResumeBoot) {
                downloadDao.resumePausedDownloads()
            }
            processQueue()
        }
        return START_STICKY
    }

    private fun processQueue() {
        synchronized(this) {
            if (isRunning) return
            isRunning = true
        }

        serviceScope.launch {
            try {
                while (true) {
                    val maxConcurrent = dataStore.data.map { preferences ->
                        preferences[intPreferencesKey("max_concurrent_downloads")] ?: 3
                    }.first()

                    if (activeJobs.size < maxConcurrent) {
                        val task = downloadDao.getNextQueuedDownload()
                        if (task != null) {
                            val taskId = task.id
                            if (!activeJobs.containsKey(taskId)) {
                                val job = launch {
                                    runDownload(task)
                                }
                                activeJobs[taskId] = job
                            }
                            continue
                        }
                    }

                    if (activeJobs.isEmpty()) {
                        val nextQueued = downloadDao.getNextQueuedDownload()
                        if (nextQueued == null) {
                            break
                        }
                    }

                    delay(500)
                }
            } finally {
                synchronized(this@DownloadService) {
                    isRunning = false
                }
                stopSelf()
            }
        }
    }

    private suspend fun runDownload(task: DownloadEntity) {
        val id = task.id
        activeTaskStates[id] = DownloadStatus.DOWNLOADING
        val statusObserverJob = serviceScope.launch {
            downloadDao.observeDownloadById(id).collect { entity ->
                if (entity != null) {
                    activeTaskStates[id] = entity.status
                }
            }
        }

        try {
            val currentTask = downloadDao.getDownloadById(id) ?: return
            if (currentTask.status == DownloadStatus.CANCELLED) return
            downloadDao.updateDownload(currentTask.copy(status = DownloadStatus.DOWNLOADING, progressPercent = 0))

            updateActiveProgress(id, currentTask.title, 0, DownloadStatus.DOWNLOADING, 0L, 0L, 0L, 0L)

            val ffmpegDir = ffmpegExtractor.getFfmpegPath()
            if (ffmpegDir == null) {
                updateTaskError(id, "FFmpeg binary unavailable for this device architecture")
                return
            }

            val outFolder = File(cacheDir, "vidown_temp_$id").apply { if (!exists()) mkdirs() }
            val templatePath = File(outFolder, "%(title)s.%(ext)s").absolutePath

            val callback = object : ProgressCallback {
                override fun onProgress(
                    percent: Int,
                    status: String,
                    downloadedBytes: Long,
                    totalBytes: Long,
                    speedBytesPerSec: Long,
                    etaSeconds: Long
                ) {
                    val currentStatus = activeTaskStates[id] ?: DownloadStatus.DOWNLOADING
                    if (currentStatus == DownloadStatus.CANCELLED) {
                        throw RuntimeException("CANCELLED")
                    }
                    if (currentStatus == DownloadStatus.PAUSED) {
                        throw RuntimeException("PAUSED")
                    }

                    val resolvedStatus = when (status) {
                        "DOWNLOADING" -> DownloadStatus.DOWNLOADING
                        "MERGING" -> DownloadStatus.MERGING
                        else -> currentStatus
                    }

                    progressChannel.trySend(
                        ProgressEvent(
                            taskId = id,
                            percent = percent,
                            status = resolvedStatus,
                            downloadedBytes = downloadedBytes,
                            totalBytes = totalBytes,
                            speedBytesPerSec = speedBytesPerSec,
                            etaSeconds = etaSeconds
                        )
                    )

                    updateActiveProgress(
                        id = id,
                        title = currentTask.title,
                        percent = percent,
                        status = resolvedStatus,
                        downloaded = downloadedBytes,
                        total = totalBytes,
                        speed = speedBytesPerSec,
                        eta = etaSeconds
                    )
                }
            }

            val embedSubtitles = dataStore.data.map { preferences ->
                preferences[booleanPreferencesKey("embed_subtitles")] ?: false
            }.first()
            val subLangs = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("subtitle_langs")] ?: "en"
            }.first()
            val speedLimitStr = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("download_speed_limit")] ?: "none"
            }.first()
            val ratelimit = when (speedLimitStr) {
                "100k" -> 102400L
                "500k" -> 512000L
                "1m" -> 1048576L
                "2m" -> 2097152L
                "5m" -> 5242880L
                else -> null
            }
            val videoCodec = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("preferred_video_codec")] ?: "any"
            }.first()
            val audioFormat = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("preferred_audio_format")] ?: "mp3"
            }.first()
            val audioBitrate = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("preferred_audio_bitrate")] ?: "192"
            }.first()
            val filenameTemplate = dataStore.data.map { preferences ->
                preferences[stringPreferencesKey("filename_template")] ?: "%(title)s.%(ext)s"
            }.first()
            val cookiesPath = CookieHelper.getCombinedCookiesPath(this)

            try {
                withContext(Dispatchers.IO) {
                    pythonBridge.startDownload(
                        url = currentTask.url,
                        formatPreset = currentTask.selectedQuality,
                        outputPath = templatePath,
                        ffmpegDir = ffmpegDir,
                        callback = callback,
                        cookiesPath = cookiesPath,
                        embedSubtitles = embedSubtitles,
                        subLangs = subLangs,
                        ratelimit = ratelimit,
                        videoCodec = videoCodec,
                        audioFormat = audioFormat,
                        audioBitrate = audioBitrate,
                        filenameTemplate = filenameTemplate
                    )
                }

                val updatedTask = downloadDao.getDownloadById(id)
                if (updatedTask != null && updatedTask.status != DownloadStatus.CANCELLED) {
                    val matchFile = findDownloadedFile(outFolder)
                    if (matchFile != null) {
                        val ext = matchFile.extension.lowercase()
                        val isVideo = ext in listOf("mp4", "mkv", "webm")
                        val mimeType = when (ext) {
                            "mp3" -> "audio/mpeg"
                            "m4a" -> "audio/mp4"
                            "webm" -> if (isVideo) "video/webm" else "audio/webm"
                            "mkv" -> "video/x-matroska"
                            else -> "video/mp4"
                        }

                        val fileLength = matchFile.length()
                        val customDir = dataStore.data.map { preferences ->
                            preferences[stringPreferencesKey("custom_download_dir")]
                        }.first()

                        var savedPath: String? = null
                        if (!customDir.isNullOrEmpty()) {
                            val savedUri = CustomStorageHelper.saveFileToUri(
                                context = this@DownloadService,
                                treeUriStr = customDir,
                                tempFile = matchFile,
                                mimeType = mimeType
                            )
                            if (savedUri != null) {
                                savedPath = savedUri.toString()
                            } else {
                                showStatusWarningNotification("Folder unavailable. Saving to default library folder.")
                            }
                        }

                        if (savedPath == null) {
                            savedPath = MediaStoreManager.saveFile(
                                context = this@DownloadService,
                                tempFile = matchFile,
                                title = updatedTask.title,
                                mimeType = mimeType,
                                isVideo = isVideo
                            )
                        }

                        if (matchFile.exists()) {
                            matchFile.delete()
                        }
                        try {
                            outFolder.delete()
                        } catch (ignored: Exception) {}

                        if (savedPath != null) {
                            downloadDao.updateDownload(
                                updatedTask.copy(
                                    status = DownloadStatus.DONE,
                                    progressPercent = 100,
                                    filePath = savedPath,
                                    fileSizeBytes = fileLength
                                )
                            )
                            showCompletionNotification(updatedTask.title, savedPath)
                        } else {
                            updateTaskError(id, "Failed to save downloaded file")
                        }
                    } else {
                        updateTaskError(id, "Finished download but failed to locate output file")
                    }
                }
            } catch (e: Exception) {
                val causeMessage = e.cause?.message ?: e.message ?: ""
                if (causeMessage.contains("PAUSED") || e.message?.contains("PAUSED") == true) {
                    val pausedTask = downloadDao.getDownloadById(id)
                    if (pausedTask != null) {
                        downloadDao.updateDownload(pausedTask.copy(status = DownloadStatus.PAUSED))
                    }
                } else if (causeMessage.contains("CANCELLED") || e.message?.contains("CANCELLED") == true) {
                    val cancelledTask = downloadDao.getDownloadById(id)
                    if (cancelledTask != null) {
                        downloadDao.updateDownload(cancelledTask.copy(status = DownloadStatus.CANCELLED))
                    }
                    try {
                        outFolder.deleteRecursively()
                    } catch (ignored: Exception) {}
                } else {
                    updateTaskError(id, e.message ?: "Unknown download error")
                }
            }
        } finally {
            statusObserverJob.cancel()
            activeTaskStates.remove(id)
            activeProgress.remove(id)
            activeJobs.remove(id)
        }
    }

    private fun updateActiveProgress(
        id: Long,
        title: String,
        percent: Int,
        status: DownloadStatus,
        downloaded: Long = 0L,
        total: Long = 0L,
        speed: Long = 0L,
        eta: Long = 0L
    ) {
        activeProgress[id] = TaskProgressInfo(
            id = id,
            title = title,
            percent = percent,
            status = status,
            downloadedBytes = downloaded,
            totalBytes = total,
            speedBytesPerSec = speed,
            etaSeconds = eta
        )

        val activeCount = activeJobs.size
        if (activeCount <= 1) {
            val singleTask = activeProgress.values.firstOrNull()
            if (singleTask != null) {
                val label = when (singleTask.status) {
                    DownloadStatus.MERGING -> "Merging video and audio..."
                    else -> {
                        val speedStr = if (singleTask.speedBytesPerSec > 0L) {
                            " @ " + singleTask.speedBytesPerSec.formatFileSize() + "/s"
                        } else {
                            ""
                        }
                        val etaStr = if (singleTask.etaSeconds > 0L) {
                            " · ETA: ${singleTask.etaSeconds.formatDuration()}"
                        } else {
                            ""
                        }
                        val sizeStr = if (singleTask.totalBytes > 0L) {
                            " (${singleTask.downloadedBytes.formatFileSize()} / ${singleTask.totalBytes.formatFileSize()})"
                        } else {
                            ""
                        }
                        "Downloading: ${singleTask.percent}%$sizeStr$speedStr$etaStr"
                    }
                }
                updateNotification(
                    content = "${singleTask.title}\n$label",
                    progress = singleTask.percent,
                    singleTaskId = singleTask.id,
                    isSinglePaused = (singleTask.status == DownloadStatus.PAUSED)
                )
            } else {
                updateNotification("Downloading...", 0)
            }
        } else {
            val totalPercent = activeProgress.values.sumOf { it.percent }
            val avgPercent = if (activeProgress.isNotEmpty()) totalPercent / activeProgress.size else 0
            val summary = activeProgress.values.joinToString(" | ") {
                if (it.status == DownloadStatus.MERGING) {
                    "${it.title.take(12)}...: Merging"
                } else {
                    val speedStr = if (it.speedBytesPerSec > 0L) {
                        " @ " + it.speedBytesPerSec.formatFileSize() + "/s"
                    } else {
                        ""
                    }
                    "${it.title.take(12)}...: ${it.percent}%$speedStr"
                }
            }
            updateNotification(
                content = "Downloading $activeCount items ($avgPercent%)\n$summary",
                progress = avgPercent,
                isMulti = true
            )
        }
    }

    private fun findDownloadedFile(directory: File): File? {
        val files = directory.listFiles() ?: return null
        return files.firstOrNull { file ->
            val ext = file.extension.lowercase()
            file.isFile && ext in listOf("mp4", "mkv", "webm", "mp3", "m4a", "ogg", "flac")
        }
    }

    private suspend fun updateTaskError(id: Long, error: String) {
        val dbTask = downloadDao.getDownloadById(id)
        if (dbTask != null && dbTask.status != DownloadStatus.CANCELLED) {
            downloadDao.updateDownload(
                dbTask.copy(
                    status = DownloadStatus.FAILED,
                    errorMessage = error
                )
            )
            showFailureNotification(id, dbTask.title)
        }
    }

    private fun updateNotification(
        content: String,
        progress: Int,
        singleTaskId: Long? = null,
        isSinglePaused: Boolean = false,
        isMulti: Boolean = false
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification(content, progress, singleTaskId, isSinglePaused, isMulti))
    }

    private fun createNotification(
        content: String,
        progress: Int,
        singleTaskId: Long? = null,
        isSinglePaused: Boolean = false,
        isMulti: Boolean = false
    ): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (isMulti) CONTROL_CHANNEL_ID else CHANNEL_ID
        val builder = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Vidown Downloader")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(100, progress, progress == 0 && isRunning)
            .setOngoing(true)

        if (singleTaskId != null) {
            if (isSinglePaused) {
                val resumeIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                    action = "app.vidown.action.RESUME"
                    putExtra("task_id", singleTaskId)
                }
                val resumePendingIntent = PendingIntent.getBroadcast(
                    this, (singleTaskId * 10 + 1).toInt(), resumeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_play, "Resume", resumePendingIntent)
            } else {
                val pauseIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                    action = "app.vidown.action.PAUSE"
                    putExtra("task_id", singleTaskId)
                }
                val pausePendingIntent = PendingIntent.getBroadcast(
                    this, (singleTaskId * 10 + 2).toInt(), pauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_pause, "Pause", pausePendingIntent)
            }

            val cancelIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                action = "app.vidown.action.CANCEL"
                putExtra("task_id", singleTaskId)
            }
            val cancelPendingIntent = PendingIntent.getBroadcast(
                this, (singleTaskId * 10 + 3).toInt(), cancelIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelPendingIntent)
        } else if (isMulti) {
            val pauseAllIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                action = "app.vidown.action.PAUSE_ALL"
            }
            val pauseAllPendingIntent = PendingIntent.getBroadcast(
                this, 901, pauseAllIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_media_pause, "Pause All", pauseAllPendingIntent)

            val cancelAllIntent = Intent(this, NotificationActionReceiver::class.java).apply {
                action = "app.vidown.action.CANCEL_ALL"
            }
            val cancelAllPendingIntent = PendingIntent.getBroadcast(
                this, 902, cancelAllIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel All", cancelAllPendingIntent)
        }

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID, "Download queue notifications",
                NotificationManager.IMPORTANCE_LOW
            )
            val controlChannel = NotificationChannel(
                CONTROL_CHANNEL_ID, "Download batch control notifications",
                NotificationManager.IMPORTANCE_LOW
            )
            val statusChannel = NotificationChannel(
                STATUS_CHANNEL_ID, "Download completion alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Shows notifications when a download completes or fails"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(controlChannel)
            manager.createNotificationChannel(statusChannel)
        }
    }

    private fun showCompletionNotification(title: String, filePath: String) {
        val playIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = "app.vidown.action.PLAY"
            putExtra("file_path", filePath)
        }
        val playPendingIntent = PendingIntent.getBroadcast(
            this, filePath.hashCode(), playIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val shareIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = "app.vidown.action.SHARE"
            putExtra("file_path", filePath)
        }
        val sharePendingIntent = PendingIntent.getBroadcast(
            this, filePath.hashCode() + 1, shareIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val appIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, STATUS_CHANNEL_ID)
            .setContentTitle("Download Completed")
            .setContentText(title)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentIntent(appIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_media_play, "Play", playPendingIntent)
            .addAction(android.R.drawable.ic_menu_share, "Share", sharePendingIntent)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(filePath.hashCode(), notification)
    }

    private fun showFailureNotification(id: Long, title: String) {
        val retryIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = "app.vidown.action.RETRY"
            putExtra("task_id", id)
        }
        val retryPendingIntent = PendingIntent.getBroadcast(
            this, id.toInt(), retryIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val appIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, STATUS_CHANNEL_ID)
            .setContentTitle("Download Failed")
            .setContentText(title)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentIntent(appIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_menu_rotate, "Retry", retryPendingIntent)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(id.toInt(), notification)
    }

    private fun showStatusWarningNotification(message: String) {
        val notification = NotificationCompat.Builder(this, STATUS_CHANNEL_ID)
            .setContentTitle("Vidown Storage Warning")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(202, notification)
    }

    override fun onDestroy() {
        try {
            networkMonitor.stopMonitoring()
        } catch (ignored: Exception) {}
        try {
            kotlinx.coroutines.runBlocking {
                downloadDao.pauseOrphanedDownloads()
            }
        } catch (ignored: Exception) {}
        serviceJob.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "download_channel"
        private const val CONTROL_CHANNEL_ID = "download_control"
        private const val STATUS_CHANNEL_ID = "download_status"
        private const val NOTIFICATION_ID = 101
    }
}
