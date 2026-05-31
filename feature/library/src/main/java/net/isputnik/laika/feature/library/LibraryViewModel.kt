package net.isputnik.laika.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.isputnik.laika.core.domain.model.Book
import net.isputnik.laika.core.domain.repository.LibraryFolderRepository
import net.isputnik.laika.core.domain.repository.LibraryRepository
import net.isputnik.laika.core.domain.scanner.LibraryScanner
import net.isputnik.laika.core.ui.model.UiBook
import net.isputnik.laika.service.playback.PlaybackController
import javax.inject.Inject

/** State of the scanned-book area of the Library screen. */
sealed interface LibraryContent {
    data object NoFolders : LibraryContent
    data object Scanning : LibraryContent
    data class Books(val books: List<UiBook>) : LibraryContent
}

/** One-shot UI events (e.g. a confirmation snackbar) surfaced to the manage screen. */
sealed interface LibraryEvent {
    data class FolderAdded(val bookCount: Int) : LibraryEvent
}

/**
 * Browsing-side ViewModel for the Library tab: shows the persisted books and
 * lets the user filter by which added folder ("library") to view. Folder
 * add/remove lives in [LibraryManageViewModel].
 */
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val libraryFolderRepository: LibraryFolderRepository,
    private val libraryRepository: LibraryRepository,
    private val libraryScanner: LibraryScanner,
    private val playbackController: PlaybackController,
) : ViewModel() {

    val folders: StateFlow<List<String>> = libraryFolderRepository.folders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    /** Selected library to view; null = "All". */
    private val selected = MutableStateFlow<String?>(null)
    val selectedLibrary: StateFlow<String?> = selected.asStateFlow()

    private val scanning = MutableStateFlow(false)

    val content: StateFlow<LibraryContent> = combine(
        libraryFolderRepository.folders,
        libraryRepository.observeBooks(),
        scanning,
        selected,
    ) { folderUris, books, isScanning, sel ->
        val effective = sel?.takeIf { it in folderUris }
        val visible = if (effective == null) books else books.filter { it.belongsTo(effective) }
        when {
            books.isNotEmpty() -> LibraryContent.Books(visible.map { it.toUiBook() })
            isScanning -> LibraryContent.Scanning
            folderUris.isEmpty() -> LibraryContent.NoFolders
            else -> LibraryContent.Books(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryContent.NoFolders,
    )

    fun selectLibrary(treeUri: String?) {
        selected.value = treeUri
    }

    /** Start playing a book without leaving the Library (mini-player appears). */
    fun play(bookId: String) {
        playbackController.playBook(bookId)
    }

    init {
        // Reconcile the stored library with the saved folders on startup.
        viewModelScope.launch {
            if (libraryFolderRepository.folders.first().isNotEmpty()) {
                scanning.value = true
                try {
                    val scanned = libraryScanner.scan(libraryFolderRepository.folders.first())
                    libraryRepository.replaceScanned(scanned)
                } finally {
                    scanning.value = false
                }
            }
        }
    }
}

/** True when [this] book's folder lives under the given library tree URI. */
private fun Book.belongsTo(libraryUri: String): Boolean {
    val uri = folderUri ?: return false
    return uri == libraryUri || uri.startsWith("$libraryUri/")
}

private fun Book.toUiBook(): UiBook = UiBook(
    id = id,
    title = title,
    author = author,
    narrator = narrator,
    coverUrl = coverPath,
    durationLabel = formatDuration(totalDurationMs),
    progress = null,
)

internal fun formatDuration(ms: Long): String? {
    if (ms <= 0L) return null
    val totalMinutes = ms / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}
