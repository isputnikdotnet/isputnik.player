package net.isputnik.laika.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.isputnik.laika.core.domain.repository.BookmarkRepository
import net.isputnik.laika.core.domain.repository.LibraryRepository
import javax.inject.Inject

/** A bookmark prepared for display. */
data class BookmarkUi(
    val id: String,
    val bookId: String,
    val fileId: String,
    val label: String,
    val positionMs: Long,
    val positionLabel: String,
)

/** Bookmarks for one book, shown under a header. */
data class BookmarkGroup(
    val bookTitle: String,
    val items: List<BookmarkUi>,
)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val bookmarkRepository: BookmarkRepository,
    libraryRepository: LibraryRepository,
) : ViewModel() {

    val groups: StateFlow<List<BookmarkGroup>> = combine(
        bookmarkRepository.observeAll(),
        libraryRepository.observeBooks(),
    ) { bookmarks, books ->
        val titleByBook = books.associate { it.id to it.title }
        bookmarks
            .groupBy { it.bookId }
            .map { (bookId, list) ->
                BookmarkGroup(
                    bookTitle = titleByBook[bookId] ?: "Unknown book",
                    items = list.sortedBy { it.positionMs }.map { bookmark ->
                        BookmarkUi(
                            id = bookmark.id,
                            bookId = bookmark.bookId,
                            fileId = bookmark.fileId,
                            label = bookmark.label,
                            positionMs = bookmark.positionMs,
                            positionLabel = formatTime(bookmark.positionMs),
                        )
                    },
                )
            }
            .sortedBy { it.bookTitle.lowercase() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun delete(bookmarkId: String) {
        viewModelScope.launch { bookmarkRepository.delete(bookmarkId) }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}
