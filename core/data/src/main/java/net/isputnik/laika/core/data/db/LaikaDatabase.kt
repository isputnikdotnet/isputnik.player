package net.isputnik.laika.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookEntity::class,
        AudioFileEntity::class,
        PlaybackStateEntity::class,
        BookmarkEntity::class,
        DownloadEntity::class,
        ServerConfigEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LaikaDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun audioFileDao(): AudioFileDao
    abstract fun playbackStateDao(): PlaybackStateDao
    abstract fun bookmarkDao(): BookmarkDao
}
