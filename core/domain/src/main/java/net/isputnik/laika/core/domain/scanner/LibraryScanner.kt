package net.isputnik.laika.core.domain.scanner

import net.isputnik.laika.core.domain.model.AudioFile
import net.isputnik.laika.core.domain.model.Book

/** A book discovered by a scan, together with its ordered audio files. */
data class ScannedBook(
    val book: Book,
    val files: List<AudioFile>,
)

/**
 * Scans on-device folders for audiobooks.
 *
 * Implementations walk each SAF tree URI, group audio files by their containing
 * book folder (disc subfolders roll up into the parent), extract tag metadata,
 * and return one [ScannedBook] per folder. Mirrors the folder-as-book model and
 * metadata resolution rules used by the iSputnik Home server scanner.
 */
interface LibraryScanner {
    /**
     * @param treeUris persisted SAF tree URIs to scan.
     * @return discovered books, ordered by title.
     */
    suspend fun scan(treeUris: List<String>): List<ScannedBook>
}
