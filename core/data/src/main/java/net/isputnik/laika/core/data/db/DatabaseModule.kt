package net.isputnik.laika.core.data.db

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LaikaDatabase =
        Room.databaseBuilder(context, LaikaDatabase::class.java, "laika.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideBookDao(db: LaikaDatabase): BookDao = db.bookDao()

    @Provides
    fun provideAudioFileDao(db: LaikaDatabase): AudioFileDao = db.audioFileDao()

    @Provides
    fun providePlaybackStateDao(db: LaikaDatabase): PlaybackStateDao = db.playbackStateDao()

    @Provides
    fun provideBookmarkDao(db: LaikaDatabase): BookmarkDao = db.bookmarkDao()
}
