package net.isputnik.laika.core.data.scanner

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.isputnik.laika.core.domain.scanner.LibraryScanner

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ScannerModule {

    @Binds
    abstract fun bindLibraryScanner(impl: LibraryScannerImpl): LibraryScanner
}
