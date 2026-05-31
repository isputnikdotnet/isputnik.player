package net.isputnik.laika.core.data.bookmarks

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.isputnik.laika.core.domain.repository.BookmarkRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class BookmarkModule {

    @Binds
    abstract fun bindBookmarkRepository(impl: BookmarkRepositoryImpl): BookmarkRepository
}
