package net.isputnik.laika.core.data.playback

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.isputnik.laika.core.domain.repository.PlaybackStateRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PlaybackModule {

    @Binds
    abstract fun bindPlaybackStateRepository(
        impl: PlaybackStateRepositoryImpl,
    ): PlaybackStateRepository
}
