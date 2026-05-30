package net.isputnik.laika.service.playback

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class LaikaPlaybackService : MediaSessionService() {

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        Timber.d("onGetSession — playback service stub, Phase 2 pending")
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("LaikaPlaybackService destroyed")
    }
}