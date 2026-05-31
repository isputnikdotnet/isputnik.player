package net.isputnik.laika.core.data.library

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.isputnik.laika.core.data.db.AudioFileDao
import net.isputnik.laika.core.data.db.BookDao
import net.isputnik.laika.core.data.db.LaikaDatabase
import net.isputnik.laika.core.data.db.toDomain
import net.isputnik.laika.core.data.db.toEntity
import net.isputnik.laika.core.domain.model.AudioFile
import net.isputnik.laika.core.domain.model.Book
import net.isputnik.laika.core.domain.repository.LibraryRepository
import net.isputnik.laika.core.domain.scanner.ScannedBook
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepositoryImpl @Inject constructor(
    private val db: LaikaDatabase,
    private val bookDao: BookDao,
    private val audioFileDao: AudioFileDao,
) : LibraryRepository {

    override fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeBook(bookId: String): Flow<Book?> =
        bookDao.observeById(bookId).map { it?.toDomain() }

    override fun observeFiles(bookId: String): Flow<List<AudioFile>> =
        audioFileDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun replaceScanned(books: List<ScannedBook>) {
        db.withTransaction {
            bookDao.clear()
            audioFileDao.clear()
            bookDao.upsertAll(books.map { it.book.toEntity() })
            audioFileDao.upsertAll(books.flatMap { scanned -> scanned.files.map { it.toEntity() } })
        }
    }
}
