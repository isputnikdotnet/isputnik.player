package net.isputnik.laika.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import net.isputnik.laika.core.domain.scanner.LibraryScanner
import net.isputnik.laika.core.domain.repository.LibraryFolderRepository
import net.isputnik.laika.core.ui.model.UiBook
import javax.inject.Inject

/** State of the scanned-book area of the Library screen. */
sealed interface LibraryContent {
    data object NoFolders : LibraryContent
    data object Scanning : LibraryContent
    data class Books(val books: List<UiBook>) : LibraryContent
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val libraryFolderRepository: LibraryFolderRepository,
    private val libraryScanner: LibraryScanner,
) : ViewModel() {

    val folders: StateFlow<List<String>> = libraryFolderRepository.folders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val content: StateFlow<LibraryContent> = libraryFolderRepository.folders
        .transformLatest { folderUris ->
            if (folderUris.isEmpty()) {
                emit(LibraryContent.NoFolders)
            } else {
                emit(LibraryContent.Scanning)
                val books = libraryScanner.scan(folderUris).map { it.toUiBook() }
                emit(LibraryContent.Books(books))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryContent.Scanning,
        )

    fun addFolder(treeUri: String) = viewModelScope.launch {
        libraryFolderRepository.addFolder(treeUri)
    }

    fun removeFolder(treeUri: String) = viewModelScope.launch {
        libraryFolderRepository.removeFolder(treeUri)
    }
}

private fun net.isputnik.laika.core.domain.scanner.ScannedBook.toUiBook(): UiBook = UiBook(
    id = book.id,
    title = book.title,
    author = book.author,
    narrator = book.narrator,
    coverUrl = book.coverPath,
    durationLabel = formatDuration(book.totalDurationMs),
    progress = null,
)

private fun formatDuration(ms: Long): String? {
    if (ms <= 0L) return null
    val totalMinutes = ms / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}
