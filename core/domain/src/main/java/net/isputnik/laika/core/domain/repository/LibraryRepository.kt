package net.isputnik.laika.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.isputnik.laika.core.domain.model.AudioFile
import net.isputnik.laika.core.domain.model.Book
import net.isputnik.laika.core.domain.scanner.ScannedBook

/**
 * The persisted local audiobook library (Room-backed).
 *
 * Reads are reactive so the UI shows the cached library instantly on launch
 * without re-scanning. [replaceScanned] atomically swaps in a fresh scan result.
 */
interface LibraryRepository {
    fun observeBooks(): Flow<List<Book>>
    fun observeBook(bookId: String): Flow<Book?>
    fun observeFiles(bookId: String): Flow<List<AudioFile>>

    /** Replaces the entire stored library with the given scan result, in one transaction. */
    suspend fun replaceScanned(books: List<ScannedBook>)
}
