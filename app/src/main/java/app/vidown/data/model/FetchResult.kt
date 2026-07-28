package app.vidown.data.model

sealed interface FetchResult {
    data class Video(val info: VideoInfo) : FetchResult
    data class Playlist(val info: PlaylistInfo) : FetchResult
}

data class PlaylistInfo(
    val url: String,
    val title: String,
    val platform: String,
    val entries: List<PlaylistEntry>
)

data class PlaylistEntry(
    val title: String,
    val url: String,
    val durationSeconds: Long,
    val thumbnailUrl: String
)
