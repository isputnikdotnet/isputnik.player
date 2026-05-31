package net.isputnik.laika.feature.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import net.isputnik.laika.core.domain.model.Bookmark
import net.isputnik.laika.core.domain.repository.BookmarkRepository
import net.isputnik.laika.service.playback.PlaybackController
import net.isputnik.laika.service.playback.PlaybackUiState
import java.util.UUID
import javax.inject.Inject

/**
 * Thin wrapper over the app-scoped [PlaybackController]. Opening this screen
 * ensures the requested book is playing (optionally jumping to a bookmark) and
 * mirrors the shared playback state. Also creates bookmarks at the live position.
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val bookmarkRepository: BookmarkRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val uiState: StateFlow<PlaybackUiState> = playbackController.state

    private val events = Channel<PlayerEvent>(Channel.BUFFERED)
    val eventFlow: Flow<PlayerEvent> = events.receiveAsFlow()

    init {
        val bookId = savedStateHandle.get<String>(ARG_BOOK_ID).orEmpty()
        val startFileId = savedStateHandle.get<String>(ARG_START_FILE_ID)?.takeIf { it.isNotEmpty() }
        val startPosition = savedStateHandle.get<Long>(ARG_START_POSITION)?.takeIf { it >= 0L }
        if (bookId.isNotEmpty()) {
            playbackController.playBook(bookId, startFileId, startPosition)
        }
    }

    fun playPause() = playbackController.playPause()
    fun seekTo(ms: Long) = playbackController.seekTo(ms)
    fun skipForward() = playbackController.skipForward()
    fun skipBack() = playbackController.skipBack()
    fun next() = playbackController.next()
    fun previous() = playbackController.previous()
    fun setSpeed(speed: Float) = playbackController.setSpeed(speed)

    fun addBookmark() {
        val state = uiState.value
        val bookId = state.bookId ?: return
        val fileId = state.currentFileId ?: return
        viewModelScope.launch {
            bookmarkRepository.insert(
                Bookmark(
                    id = UUID.randomUUID().toString(),
                    bookId = bookId,
                    fileId = fileId,
                    positionMs = state.positionMs,
                    label = state.chapterTitle.ifEmpty { "Bookmark" },
                    note = null,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            events.send(PlayerEvent.BookmarkAdded)
        }
    }

    companion object {
        const val ARG_BOOK_ID = "bookId"
        const val ARG_START_FILE_ID = "startFileId"
        const val ARG_START_POSITION = "startPositionMs"
    }
}

sealed interface PlayerEvent {
    data object BookmarkAdded : PlayerEvent
}
