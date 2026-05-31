package net.isputnik.laika.service.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import net.isputnik.laika.core.domain.model.PlaybackState
import net.isputnik.laika.core.domain.repository.LibraryRepository
import net.isputnik.laika.core.domain.repository.PlaybackStateRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * App-scoped façade over a single Media3 [MediaController] connected to
 * [LaikaPlaybackService]. One instance backs the Library "play" button, the
 * mini-player, and the full player, so they all reflect the same playback.
 */
@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val libraryRepository: LibraryRepository,
    private val playbackStateRepository: PlaybackStateRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var pollJob: Job? = null
    private var currentBookId: String? = null

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (!isPlaying) saveProgress()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = refresh()

        override fun onPlaybackParametersChanged(params: PlaybackParameters) {
            _state.update { it.copy(speed = params.speed) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.update { it.copy(isLoading = playbackState == Player.STATE_BUFFERING) }
            refresh()
        }
    }

    /**
     * Loads and plays [bookId]. When [startFileId]/[startPositionMs] are given
     * (e.g. jumping to a bookmark), playback starts there; otherwise it resumes
     * from the saved position.
     */
    fun playBook(
        bookId: String,
        startFileId: String? = null,
        startPositionMs: Long? = null,
    ) = scope.launch {
        val ctrl = ensureConnected()
        val files = libraryRepository.observeFiles(bookId).first()
        if (files.isEmpty()) return@launch

        val hasTarget = startFileId != null && (startPositionMs ?: -1L) >= 0L
        val sameBookLoaded = currentBookId == bookId &&
            ctrl.currentMediaItem?.mediaId?.let { id -> files.any { it.id == id } } == true
        if (sameBookLoaded) {
            if (hasTarget) {
                val idx = files.indexOfFirst { it.id == startFileId }
                if (idx >= 0) ctrl.seekTo(idx, startPositionMs!!)
            }
            ctrl.play()
            return@launch
        }

        val book = libraryRepository.observeBook(bookId).first()
        val saved = playbackStateRepository.getForBook(bookId)
        val items = files.map { file ->
            MediaItem.Builder()
                .setMediaId(file.id)
                .setUri(file.filePath)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(file.title)
                        .setArtist(book?.author)
                        .setAlbumTitle(book?.title)
                        .setArtworkUri(book?.coverPath?.let(Uri::parse))
                        .build(),
                )
                .build()
        }
        val startIndex = when {
            hasTarget -> files.indexOfFirst { it.id == startFileId }.takeIf { it >= 0 } ?: 0
            else -> saved?.let { s -> files.indexOfFirst { it.id == s.fileId } }?.takeIf { it >= 0 } ?: 0
        }
        val startPosition = if (hasTarget) startPositionMs!! else saved?.positionMs ?: 0L
        ctrl.setMediaItems(items, startIndex, startPosition)
        ctrl.setPlaybackSpeed(saved?.playbackSpeed ?: 1f)
        ctrl.prepare()
        ctrl.play()
        currentBookId = bookId
        _state.update {
            it.copy(
                isActive = true,
                bookId = bookId,
                bookTitle = book?.title.orEmpty(),
                author = book?.author.orEmpty(),
                coverUrl = book?.coverPath,
            )
        }
        refresh()
    }

    fun playPause() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun seekTo(ms: Long) {
        controller?.seekTo(ms.coerceAtLeast(0L))
    }

    fun skipForward() {
        val c = controller ?: return
        val target = c.currentPosition + SKIP_MS
        c.seekTo(if (c.duration > 0) target.coerceAtMost(c.duration) else target)
    }

    fun skipBack() {
        controller?.let { it.seekTo((it.currentPosition - SKIP_MS).coerceAtLeast(0L)) }
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        controller?.seekToPreviousMediaItem()
    }

    fun setSpeed(speed: Float) {
        controller?.setPlaybackSpeed(speed)
    }

    private suspend fun ensureConnected(): MediaController {
        controller?.let { return it }
        val token = SessionToken(context, ComponentName(context, LaikaPlaybackService::class.java))
        val future = MediaController.Builder(context, token)
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    // Service stopped (e.g. app swiped away) — clear shared state.
                    pollJob?.cancel()
                    this@PlaybackController.controller = null
                    currentBookId = null
                    _state.value = PlaybackUiState()
                }
            })
            .buildAsync()
        controllerFuture = future
        val c = suspendCancellableCoroutine { cont ->
            future.addListener({ cont.resume(future.get()) }, ContextCompat.getMainExecutor(context))
        }
        controller = c
        c.addListener(listener)
        startPolling()
        return c
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            var tick = 0
            while (true) {
                controller?.let { c ->
                    _state.update {
                        it.copy(
                            isActive = c.mediaItemCount > 0,
                            positionMs = c.currentPosition.coerceAtLeast(0L),
                            durationMs = c.duration.coerceAtLeast(0L),
                        )
                    }
                    if (c.isPlaying && (++tick % 30 == 0)) saveProgress() // ~every 15s
                }
                delay(500)
            }
        }
    }

    private fun refresh() {
        val c = controller ?: return
        _state.update {
            it.copy(
                isActive = c.mediaItemCount > 0,
                currentFileId = c.currentMediaItem?.mediaId,
                chapterTitle = c.currentMediaItem?.mediaMetadata?.title?.toString().orEmpty(),
                isPlaying = c.isPlaying,
                speed = c.playbackParameters.speed,
                hasNext = c.hasNextMediaItem(),
                hasPrevious = c.hasPreviousMediaItem(),
                durationMs = c.duration.coerceAtLeast(0L),
            )
        }
    }

    private fun saveProgress() {
        val c = controller ?: return
        val bookId = currentBookId ?: return
        val fileId = c.currentMediaItem?.mediaId ?: return
        val position = c.currentPosition.coerceAtLeast(0L)
        val speed = c.playbackParameters.speed
        scope.launch {
            playbackStateRepository.save(
                PlaybackState(
                    bookId = bookId,
                    fileId = fileId,
                    positionMs = position,
                    playbackSpeed = speed,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    private companion object {
        const val SKIP_MS = 30_000L
    }
}
