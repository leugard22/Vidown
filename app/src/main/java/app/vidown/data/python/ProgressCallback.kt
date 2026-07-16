package app.vidown.data.python

interface ProgressCallback {
    fun onProgress(
        percent: Int,
        status: String,
        downloadedBytes: Long,
        totalBytes: Long,
        speedBytesPerSec: Long,
        etaSeconds: Long
    )
}
