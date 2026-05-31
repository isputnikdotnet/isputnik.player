package net.isputnik.laika.core.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaybackStateDao {
    @Query("SELECT * FROM playback_state WHERE bookId = :bookId")
    suspend fun getForBook(bookId: String): PlaybackStateEntity?

    @Upsert
    suspend fun upsert(state: PlaybackStateEntity)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY positionMs")
    fun observeByBook(bookId: String): Flow<List<BookmarkEntity>>

    @Upsert
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun delete(bookmarkId: String)
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY title COLLATE NOCASE")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun observeById(bookId: String): Flow<BookEntity?>

    @Upsert
    suspend fun upsertAll(books: List<BookEntity>)

    @Query("DELETE FROM books")
    suspend fun clear()
}

@Dao
interface AudioFileDao {
    @Query("SELECT * FROM audio_files WHERE bookId = :bookId ORDER BY trackNumber")
    fun observeByBook(bookId: String): Flow<List<AudioFileEntity>>

    @Upsert
    suspend fun upsertAll(files: List<AudioFileEntity>)

    @Query("DELETE FROM audio_files")
    suspend fun clear()
}
