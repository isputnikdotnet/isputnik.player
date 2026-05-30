package net.isputnik.laika.core.data.library

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.isputnik.laika.core.domain.repository.LibraryFolderRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class LibraryModule {

    @Binds
    abstract fun bindLibraryFolderRepository(
        impl: LibraryFolderRepositoryImpl,
    ): LibraryFolderRepository
}
