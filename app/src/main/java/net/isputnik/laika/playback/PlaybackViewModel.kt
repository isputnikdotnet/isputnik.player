package net.isputnik.laika.playback

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import net.isputnik.laika.service.playback.PlaybackController
import net.isputnik.laika.service.playback.PlaybackUiState
import javax.inject.Inject

/** App-level handle on the shared playback state, used by the mini-player. */
@HiltViewModel
class PlaybackViewModel @Inject constructor(
    private val playbackController: PlaybackController,
) : ViewModel() {

    val state: StateFlow<PlaybackUiState> = playbackController.state

    fun playPause() = playbackController.playPause()
}
