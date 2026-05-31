package net.isputnik.laika.core.data.db

import net.isputnik.laika.core.domain.model.AudioFile
import net.isputnik.laika.core.domain.model.Book
import net.isputnik.laika.core.domain.model.BookSource
import net.isputnik.laika.core.domain.model.Bookmark
import net.isputnik.laika.core.domain.model.Chapter
import net.isputnik.laika.core.domain.model.PlaybackState
import org.json.JSONArray
import org.json.JSONObject

// ── Bookmark ─────────────────────────────────────────────────────────────────

fun BookmarkEntity.toDomain(): Bookmark = Bookmark(
    id = id,
    bookId = bookId,
    fileId = fileId,
    positionMs = positionMs,
    label = label,
    note = note,
    createdAt = createdAt,
)

fun Bookmark.toEntity(): BookmarkEntity = BookmarkEntity(
    id = id,
    bookId = bookId,
    fileId = fileId,
    positionMs = positionMs,
    label = label,
    note = note,
    createdAt = createdAt,
)

// ── PlaybackState ────────────────────────────────────────────────────────────

fun PlaybackStateEntity.toDomain(): PlaybackState = PlaybackState(
    bookId = bookId,
    fileId = fileId,
    positionMs = positionMs,
    playbackSpeed = playbackSpeed,
    updatedAt = updatedAt,
)

fun PlaybackState.toEntity(): PlaybackStateEntity = PlaybackStateEntity(
    bookId = bookId,
    fileId = fileId,
    positionMs = positionMs,
    playbackSpeed = playbackSpeed,
    updatedAt = updatedAt,
)

// ── Book ───────────────────────────────────────────────────────────────────

fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    author = author,
    narrator = narrator,
    description = description,
    coverPath = coverPath,
    folderUri = folderUri,
    source = runCatching { BookSource.valueOf(source) }.getOrDefault(BookSource.LOCAL),
    totalDurationMs = totalDurationMs,
    addedAt = addedAt,
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    narrator = narrator,
    description = description,
    coverPath = coverPath,
    folderUri = folderUri,
    source = source.name,
    totalDurationMs = totalDurationMs,
    addedAt = addedAt,
)

// ── AudioFile ──────────────────────────────────────────────────────────────

fun AudioFileEntity.toDomain(): AudioFile = AudioFile(
    id = id,
    bookId = bookId,
    filePath = filePath,
    trackNumber = trackNumber,
    title = title,
    durationMs = durationMs,
    chapters = chaptersJson.toChapters(),
)

fun AudioFile.toEntity(): AudioFileEntity = AudioFileEntity(
    id = id,
    bookId = bookId,
    filePath = filePath,
    trackNumber = trackNumber,
    title = title,
    durationMs = durationMs,
    chaptersJson = chapters.toJson(),
)

// ── Chapters (JSON via org.json, no extra dependency) ────────────────────────

private fun List<Chapter>.toJson(): String {
    val array = JSONArray()
    for (chapter in this) {
        array.put(
            JSONObject()
                .put("index", chapter.index)
                .put("title", chapter.title)
                .put("startMs", chapter.startMs)
                .put("endMs", chapter.endMs),
        )
    }
    return array.toString()
}

private fun String.toChapters(): List<Chapter> {
    if (isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(this)
        (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            Chapter(
                index = obj.getInt("index"),
                title = obj.getString("title"),
                startMs = obj.getLong("startMs"),
                endMs = obj.getLong("endMs"),
            )
        }
    }.getOrDefault(emptyList())
}
