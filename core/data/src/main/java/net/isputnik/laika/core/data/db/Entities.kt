package net.isputnik.laika.core.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room schema mirroring the entities defined in the architecture plan (§4.3).
 * All six tables are declared so the schema is complete; DAOs/repositories are
 * added per feature as they come online (Book/AudioFile are wired today).
 */

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val narrator: String?,
    val description: String?,
    val coverPath: String?,
    val folderUri: String?,
    val source: String,
    val totalDurationMs: Long,
    val addedAt: Long,
)

@Entity(tableName = "audio_files", indices = [Index("bookId")])
data class AudioFileEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val filePath: String,
    val trackNumber: Int,
    val title: String,
    val durationMs: Long,
    /** JSON-encoded list of chapters; empty array when none. */
    val chaptersJson: String,
)

@Entity(tableName = "playback_state")
data class PlaybackStateEntity(
    @PrimaryKey val bookId: String,
    val fileId: String,
    val positionMs: Long,
    val playbackSpeed: Float,
    val updatedAt: Long,
)

@Entity(tableName = "bookmarks", indices = [Index("bookId")])
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val fileId: String,
    val positionMs: Long,
    val label: String,
    val note: String?,
    val createdAt: Long,
)

@Entity(tableName = "downloads", indices = [Index("bookId")])
data class DownloadEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val remoteUrl: String,
    val localPath: String?,
    val status: String,
    val bytesTotal: Long,
    val bytesDownloaded: Long,
    val createdAt: Long,
)

@Entity(tableName = "server_config")
data class ServerConfigEntity(
    @PrimaryKey val id: String,
    val name: String,
    val baseUrl: String,
    val authToken: String?,
    val userId: String?,
    val lastSyncAt: Long?,
)
