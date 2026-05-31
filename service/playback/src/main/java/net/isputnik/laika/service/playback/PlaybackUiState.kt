package net.isputnik.laika.service.playback

/** Snapshot of the shared player, observed by the mini-player and full player. */
data class PlaybackUiState(
    /** True once a book is loaded into the player (drives mini-player visibility). */
    val isActive: Boolean = false,
    val bookId: String? = null,
    /** mediaId of the currently playing track (used when creating bookmarks). */
    val currentFileId: String? = null,
    val bookTitle: String = "",
    val author: String = "",
    val coverUrl: String? = null,
    val chapterTitle: String = "",
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1f,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
)
