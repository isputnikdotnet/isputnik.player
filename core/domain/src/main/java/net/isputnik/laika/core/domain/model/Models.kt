package net.isputnik.laika.core.domain.model

/**
 * Represents a single audiobook in the library.
 * Can originate from local storage or a remote iSputnik Home server.
 */
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val narrator: String?,
    val description: String?,
    val coverPath: String?,           // local path or remote URL
    val folderUri: String?,           // local folder URI (SAF)
    val source: BookSource,
    val totalDurationMs: Long,
    val addedAt: Long,                // epoch millis
)

enum class BookSource {
    LOCAL,
    ISPUTNIK_HOME,
}

/**
 * A single audio file belonging to a book.
 * A book may contain one file (single MP3) or many (multi-part or M4B chapters).
 */
data class AudioFile(
    val id: String,
    val bookId: String,
    val filePath: String,
    val trackNumber: Int,
    val title: String,
    val durationMs: Long,
    val chapters: List<Chapter> = emptyList(),
)

/**
 * A chapter marker inside an audio file (common in M4B files).
 */
data class Chapter(
    val index: Int,
    val title: String,
    val startMs: Long,
    val endMs: Long,
)

/**
 * Saved playback state for a book — where the user left off.
 */
data class PlaybackState(
    val bookId: String,
    val fileId: String,
    val positionMs: Long,
    val playbackSpeed: Float = 1.0f,
    val updatedAt: Long,              // epoch millis
)

/**
 * A user-created bookmark inside a book.
 */
data class Bookmark(
    val id: String,
    val bookId: String,
    val fileId: String,
    val positionMs: Long,
    val label: String,
    val note: String?,
    val createdAt: Long,              // epoch millis
)

/**
 * Download record for a book file from a remote library.
 */
data class Download(
    val id: String,
    val bookId: String,
    val remoteUrl: String,
    val localPath: String?,
    val status: DownloadStatus,
    val bytesTotal: Long,
    val bytesDownloaded: Long,
    val createdAt: Long,
)

enum class DownloadStatus {
    QUEUED,
    IN_PROGRESS,
    PAUSED,
    COMPLETED,
    FAILED,
}

/** Progress as a 0.0–1.0 fraction, null if total is unknown. */
val Download.progressFraction: Float?
    get() = if (bytesTotal > 0) bytesDownloaded.toFloat() / bytesTotal.toFloat() else null

/**
 * Connection configuration for an iSputnik Home server.
 */
data class ServerConfig(
    val id: String,
    val name: String,
    val baseUrl: String,
    val authToken: String?,
    val userId: String?,
    val lastSyncAt: Long?,
)
