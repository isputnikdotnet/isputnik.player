package net.isputnik.laika.service.playback

import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Foreground service that hosts the ExoPlayer instance and MediaSession.
 *
 * This stub satisfies the AndroidManifest declaration while Phase 2 is in progress.
 * Full implementation is in the Phase 2 milestone.
 */
@AndroidEntryPoint
class LaikaPlaybackService : MediaSessionService() {

    override fun onGetSession(
        controllerInfo: MediaSessionService.MediaSession.ControllerInfo
    ): MediaSessionService.MediaSession? {
        Timber.d("onGetSession — playback service not yet implemented")
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("LaikaPlaybackService destroyed")
    }
}
