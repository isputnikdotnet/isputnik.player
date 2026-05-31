package net.isputnik.laika.core.data.library

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.isputnik.laika.core.domain.repository.LibraryFolderRepository
import net.isputnik.laika.core.domain.repository.LibraryRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class LibraryModule {

    @Binds
    abstract fun bindLibraryFolderRepository(
        impl: LibraryFolderRepositoryImpl,
    ): LibraryFolderRepository

    @Binds
    abstract fun bindLibraryRepository(
        impl: LibraryRepositoryImpl,
    ): LibraryRepository
}
