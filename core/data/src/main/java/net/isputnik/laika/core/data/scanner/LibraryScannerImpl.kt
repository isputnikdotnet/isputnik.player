package net.isputnik.laika.core.data.scanner

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.isputnik.laika.core.domain.model.AudioFile
import net.isputnik.laika.core.domain.model.Book
import net.isputnik.laika.core.domain.model.BookSource
import net.isputnik.laika.core.domain.scanner.LibraryScanner
import net.isputnik.laika.core.domain.scanner.ScannedBook
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Walks SAF tree URIs and extracts audiobook metadata with
 * [MediaMetadataRetriever]. Follows the iSputnik Home scanner conventions:
 * each leaf folder is one book, `cd1`/`disc 2` subfolders roll up into the
 * parent, and metadata falls back through tags → folder names.
 */
@Singleton
class LibraryScannerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : LibraryScanner {

    override suspend fun scan(treeUris: List<String>): List<ScannedBook> =
        withContext(Dispatchers.IO) {
            val groups = LinkedHashMap<String, BookGroup>()
            for (uriString in treeUris) {
                val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: continue
                val root = runCatching { DocumentFile.fromTreeUri(context, uri) }.getOrNull() ?: continue
                if (root.isDirectory) collectInto(root, groups)
            }
            groups.values
                .mapNotNull { group -> runCatching { prepareBook(group) }.getOrNull() }
                .sortedBy { it.book.title.lowercase() }
        }

    // ── Tree traversal ──────────────────────────────────────────────────────

    private class FileEntry(val doc: DocumentFile, val discHint: Int?)
    private class BookGroup(
        val folder: DocumentFile,
        val authorHint: String?,
        val files: MutableList<FileEntry> = mutableListOf(),
    )

    private fun collectInto(dir: DocumentFile, groups: LinkedHashMap<String, BookGroup>) {
        for (child in dir.listFiles()) {
            if (child.isDirectory) {
                collectInto(child, groups)
                continue
            }
            val name = child.name ?: continue
            if (!name.isAudioFile()) continue

            val discHint = discNumberFromFolderName(dir.name)
            val bookFolder = if (discHint != null) (dir.parentFile ?: dir) else dir
            val group = groups.getOrPut(bookFolder.uri.toString()) {
                BookGroup(folder = bookFolder, authorHint = bookFolder.parentFile?.name)
            }
            group.files.add(FileEntry(child, discHint))
        }
    }

    // ── Per-book preparation ──────────────────────────────────────────────────

    private fun prepareBook(group: BookGroup): ScannedBook {
        val folder = group.folder
        // Stable order for a deterministic "first file" used for book-level tags.
        val preSorted = group.files.sortedWith(
            compareBy({ it.discHint ?: 0 }, { naturalKey(it.doc.name.orEmpty()) }),
        )
        val parsed = preSorted.map { entry -> entry to readTags(entry.doc.uri) }
        val first = parsed.firstOrNull()?.second ?: TrackTags()

        val folderName = folder.name.orEmpty()
        val title = first.album ?: first.title ?: folderName.ifBlank { "Untitled" }
        val authors = splitNames(listOf(first.albumArtist, first.artist))
            .ifEmpty { listOfNotNull(group.authorHint?.takeIf { it.isNotBlank() }) }
        val narrators = splitNames(listOf(first.composer))
        val coverUri = findFolderCover(folder)

        val orderedFiles = parsed
            .sortedWith(
                compareBy(
                    { it.second.discNumber ?: it.first.discHint ?: 0 },
                    { it.second.trackNumber ?: trackNumberFromFileName(it.first.doc.name.orEmpty()) ?: Int.MAX_VALUE },
                    { naturalKey(it.first.doc.name.orEmpty()) },
                ),
            )
            .mapIndexed { index, (entry, tags) ->
                val fileName = entry.doc.name.orEmpty()
                AudioFile(
                    id = entry.doc.uri.toString(),
                    bookId = folder.uri.toString(),
                    filePath = entry.doc.uri.toString(),
                    trackNumber = index + 1,
                    title = tags.title ?: fileName.substringBeforeLast('.').ifBlank { fileName },
                    durationMs = tags.durationMs ?: 0L,
                )
            }

        val book = Book(
            id = folder.uri.toString(),
            title = title,
            author = authors.joinToString(", ").ifBlank { "Unknown author" },
            narrator = narrators.joinToString(", ").ifBlank { null },
            description = null,
            coverPath = coverUri?.toString(),
            folderUri = folder.uri.toString(),
            source = BookSource.LOCAL,
            totalDurationMs = orderedFiles.sumOf { it.durationMs },
            addedAt = System.currentTimeMillis(),
        )
        return ScannedBook(book = book, files = orderedFiles)
    }

    // ── Tag extraction ────────────────────────────────────────────────────────

    private class TrackTags(
        val title: String? = null,
        val album: String? = null,
        val artist: String? = null,
        val albumArtist: String? = null,
        val composer: String? = null,
        val durationMs: Long? = null,
        val trackNumber: Int? = null,
        val discNumber: Int? = null,
    )

    private fun readTags(uri: Uri): TrackTags {
        val mmr = MediaMetadataRetriever()
        return try {
            mmr.setDataSource(context, uri)
            TrackTags(
                title = mmr.value(MediaMetadataRetriever.METADATA_KEY_TITLE),
                album = mmr.value(MediaMetadataRetriever.METADATA_KEY_ALBUM),
                artist = mmr.value(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                albumArtist = mmr.value(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST),
                composer = mmr.value(MediaMetadataRetriever.METADATA_KEY_COMPOSER),
                durationMs = mmr.value(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull(),
                trackNumber = mmr.value(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER).leadingInt(),
                discNumber = mmr.value(MediaMetadataRetriever.METADATA_KEY_DISC_NUMBER).leadingInt(),
            )
        } catch (_: Exception) {
            TrackTags()
        } finally {
            runCatching { mmr.release() }
        }
    }

    private fun MediaMetadataRetriever.value(key: Int): String? =
        extractMetadata(key)?.trim()?.takeIf { it.isNotEmpty() }

    private fun findFolderCover(folder: DocumentFile): Uri? {
        var fallback: Pair<Uri, Long>? = null
        for (child in folder.listFiles()) {
            if (!child.isFile) continue
            val name = child.name ?: continue
            val ext = name.substringAfterLast('.', "").lowercase()
            if (ext !in IMAGE_EXTENSIONS) continue
            val base = name.substringBeforeLast('.').lowercase()
            if (base in COVER_NAMES) return child.uri
            val size = child.length()
            if (fallback == null || size > fallback.second) fallback = child.uri to size
        }
        return fallback?.first
    }

    private companion object {
        val AUDIO_EXTENSIONS = setOf("m4b", "m4a", "mp3", "flac", "ogg", "opus", "aac", "wav", "wave")
        val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")
        val COVER_NAMES = setOf("cover", "folder", "artwork")
        val DISC_FOLDER = Regex("^(?:cd|disc|disk)\\s*(\\d+)$", RegexOption.IGNORE_CASE)
        val LEADING_TRACK = Regex("^(\\d{1,4})(?:\\D|$)")
        val NAME_SPLIT = Regex("\\s*(?:,|;|\\s+&\\s+)\\s*")

        fun String.isAudioFile(): Boolean =
            substringAfterLast('.', "").lowercase() in AUDIO_EXTENSIONS

        fun discNumberFromFolderName(name: String?): Int? =
            name?.trim()?.let { DISC_FOLDER.find(it)?.groupValues?.get(1)?.toIntOrNull() }

        fun trackNumberFromFileName(name: String): Int? =
            LEADING_TRACK.find(name)?.groupValues?.get(1)?.toIntOrNull()

        fun String?.leadingInt(): Int? =
            this?.let { Regex("\\d+").find(it)?.value?.toIntOrNull() }

        fun splitNames(values: List<String?>): List<String> =
            values
                .filterNotNull()
                .flatMap { it.split(NAME_SPLIT) }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()

        /** Zero-pads digit runs so string ordering matches numeric ordering. */
        fun naturalKey(name: String): String =
            Regex("\\d+").replace(name.lowercase()) { it.value.padStart(8, '0') }
    }
}
