package net.isputnik.laika.core.data.bookmarks

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.isputnik.laika.core.data.db.BookmarkDao
import net.isputnik.laika.core.data.db.toDomain
import net.isputnik.laika.core.data.db.toEntity
import net.isputnik.laika.core.domain.model.Bookmark
import net.isputnik.laika.core.domain.repository.BookmarkRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val dao: BookmarkDao,
) : BookmarkRepository {

    override fun observeAll(): Flow<List<Bookmark>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeByBook(bookId: String): Flow<List<Bookmark>> =
        dao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun insert(bookmark: Bookmark) = dao.upsert(bookmark.toEntity())

    override suspend fun update(bookmark: Bookmark) = dao.upsert(bookmark.toEntity())

    override suspend fun delete(bookmarkId: String) = dao.delete(bookmarkId)
}
