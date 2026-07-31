package app.vidown.data.python

import app.vidown.data.model.FetchResult
import app.vidown.data.model.PlaylistEntry
import app.vidown.data.model.PlaylistInfo
import app.vidown.data.model.VideoFormat
import app.vidown.data.model.VideoInfo
import com.chaquo.python.PyException
import com.chaquo.python.PyObject
import com.chaquo.python.Python

class PythonBridge {

    fun fetchInfo(url: String, cookiesPath: String?): FetchResult {
        val py = Python.getInstance()
        val module = py.getModule("bridge")
        try {
            val result = module.callAttr("fetch_info", url, cookiesPath)
            val isPlaylist = result.asBooleanOrDefault("is_playlist", false)
            val extractor = result.asStringOrNull("extractor") ?: "Unknown"

            val platform = when {
                extractor.contains("youtube", ignoreCase = true) -> "YouTube"
                extractor.contains("twitter", ignoreCase = true) || extractor.contains("x", ignoreCase = true) -> "X / Twitter"
                extractor.contains("instagram", ignoreCase = true) -> "Instagram"
                extractor.contains("tiktok", ignoreCase = true) -> "TikTok"
                else -> extractor.lowercase().replaceFirstChar { it.uppercase() }
            }

            if (isPlaylist) {
                val title = result.asStringOrNull("title") ?: "Playlist"
                val entriesObj = result.callAttr("get", "entries")
                val entries = if (entriesObj != null && entriesObj.toString() != "None") {
                    entriesObj.asList().map { entryObj ->
                        val eTitle = entryObj.asStringOrNull("title") ?: "Unknown Title"
                        val eUrl = entryObj.asStringOrNull("url") ?: ""
                        val eThumb = entryObj.asStringOrNull("thumbnail") ?: ""
                        val eDuration = entryObj.asLongOrDefault("duration", 0L)
                        PlaylistEntry(
                            title = eTitle,
                            url = eUrl,
                            durationSeconds = eDuration,
                            thumbnailUrl = eThumb
                        )
                    }
                } else {
                    emptyList()
                }
                return FetchResult.Playlist(
                    PlaylistInfo(
                        url = url,
                        title = title,
                        platform = platform,
                        entries = entries
                    )
                )
            } else {
                val title = result.asStringOrNull("title") ?: "Unknown Title"
                val thumbnail = result.asStringOrNull("thumbnail") ?: ""
                val uploader = result.asStringOrNull("uploader") ?: "Unknown Uploader"
                val durationSeconds = result.asLongOrDefault("duration", 0L)

                val formatsListObj = result.callAttr("get", "formats")
                val formats = if (formatsListObj != null && formatsListObj.toString() != "None") {
                    formatsListObj.asList().map { formatObj ->
                        val formatId = formatObj.asStringOrNull("id") ?: "best"
                        val note = formatObj.asStringOrNull("note") ?: "Best"
                        val ext = formatObj.asStringOrNull("ext") ?: "mp4"
                        val isAudio = formatObj.asBooleanOrDefault("is_audio", false)
                        val isVideoOnly = formatObj.asBooleanOrDefault("is_video_only", false)
                        val fileSizeBytes = formatObj.asLongOrDefault("filesize", 0L)

                        val targetFormatId = if (isVideoOnly) "$formatId+bestaudio" else formatId
                        VideoFormat(targetFormatId, note, ext, isAudio, fileSizeBytes)
                    }
                } else {
                    listOf(VideoFormat("best", "Best Quality (Auto)", "mp4", false, 0L))
                }

                return FetchResult.Video(
                    VideoInfo(
                        url = url,
                        title = title,
                        thumbnailUrl = thumbnail,
                        platform = platform,
                        durationSeconds = durationSeconds,
                        formats = formats,
                        uploader = uploader
                    )
                )
            }
        } catch (e: PyException) {
            throw Exception(e.message ?: "Failed to extract video information")
        }
    }

    private fun PyObject.asStringOrNull(key: String): String? {
        val valObj = this.callAttr("get", key)
        return if (valObj == null || valObj.toString() == "None") null else valObj.toString()
    }

    private fun PyObject.asLongOrDefault(key: String, default: Long): Long {
        val valObj = this.callAttr("get", key)
        if (valObj == null || valObj.toString() == "None") return default
        return try {
            valObj.toLong()
        } catch (e: Exception) {
            try {
                valObj.toDouble().toLong()
            } catch (ex: Exception) {
                default
            }
        }
    }

    private fun PyObject.asBooleanOrDefault(key: String, default: Boolean): Boolean {
        val valObj = this.callAttr("get", key)
        return if (valObj == null || valObj.toString() == "None") default else valObj.toBoolean()
    }

    fun startDownload(
        url: String,
        formatPreset: String,
        outputPath: String,
        ffmpegDir: String,
        callback: ProgressCallback,
        cookiesPath: String?,
        embedSubtitles: Boolean,
        subLangs: String,
        ratelimit: Long?,
        videoCodec: String = "any",
        audioFormat: String = "mp3",
        audioBitrate: String = "192",
        filenameTemplate: String? = null
    ) {
        val py = Python.getInstance()
        val module = py.getModule("bridge")
        try {
            module.callAttr(
                "download",
                url,
                formatPreset,
                outputPath,
                ffmpegDir,
                callback,
                cookiesPath,
                embedSubtitles,
                subLangs,
                ratelimit,
                videoCodec,
                audioFormat,
                audioBitrate,
                filenameTemplate
            )
        } catch (e: PyException) {
            throw Exception(e.message ?: "Python execution error during download")
        }
    }
}
