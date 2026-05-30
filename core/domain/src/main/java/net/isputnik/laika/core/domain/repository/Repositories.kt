package net.isputnik.laika.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.isputnik.laika.core.domain.model.*

// ── Library ───────────────────────────────────────────────────────────────────

interface BookRepository {
    fun observeAll(): Flow<List<Book>>
    fun observeById(bookId: String): Flow<Book?>
    suspend fun upsert(book: Book)
    suspend fun delete(bookId: String)
}

interface AudioFileRepository {
    fun observeByBook(bookId: String): Flow<List<AudioFile>>
    suspend fun getByBook(bookId: String): List<AudioFile>
    suspend fun getById(fileId: String): AudioFile?
    suspend fun upsertAll(files: List<AudioFile>)
}

// ── Playback state ────────────────────────────────────────────────────────────

interface PlaybackStateRepository {
    suspend fun getForBook(bookId: String): PlaybackState?
    suspend fun save(state: PlaybackState)
}

// ── Bookmarks ─────────────────────────────────────────────────────────────────

interface BookmarkRepository {
    fun observeAll(): Flow<List<Bookmark>>
    fun observeByBook(bookId: String): Flow<List<Bookmark>>
    suspend fun insert(bookmark: Bookmark)
    suspend fun update(bookmark: Bookmark)
    suspend fun delete(bookmarkId: String)
}

// ── Downloads ─────────────────────────────────────────────────────────────────

interface DownloadRepository {
    fun observeAll(): Flow<List<Download>>
    fun observeByBook(bookId: String): Flow<List<Download>>
    suspend fun enqueue(download: Download)
    suspend fun updateStatus(downloadId: String, status: DownloadStatus)
    suspend fun updateProgress(downloadId: String, bytesDownloaded: Long, bytesTotal: Long)
    suspend fun setLocalPath(downloadId: String, localPath: String)
}

// ── Server / Remote library ───────────────────────────────────────────────────

interface ServerConfigRepository {
    fun observe(): Flow<ServerConfig?>
    suspend fun save(config: ServerConfig)
    suspend fun clear()
}

interface RemoteLibraryRepository {
    suspend fun fetchBooks(page: Int, pageSize: Int): Result<List<Book>>
    suspend fun fetchBookDetail(bookId: String): Result<Book>
    suspend fun fetchAudioFiles(bookId: String): Result<List<AudioFile>>
    suspend fun pushProgress(state: PlaybackState): Result<Unit>
    suspend fun fetchProgress(bookId: String): Result<PlaybackState?>
    suspend fun pushBookmarks(bookmarks: List<Bookmark>): Result<Unit>
}
