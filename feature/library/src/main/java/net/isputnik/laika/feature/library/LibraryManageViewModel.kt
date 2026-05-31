package net.isputnik.laika.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.isputnik.laika.core.domain.repository.LibraryFolderRepository
import net.isputnik.laika.core.domain.repository.LibraryRepository
import net.isputnik.laika.core.domain.scanner.LibraryScanner
import javax.inject.Inject

/**
 * Management-side ViewModel: add and remove library folders. Each change
 * re-scans and atomically replaces the stored library, so the browse screen
 * (observing Room) updates automatically.
 */
@HiltViewModel
class LibraryManageViewModel @Inject constructor(
    private val libraryFolderRepository: LibraryFolderRepository,
    private val libraryRepository: LibraryRepository,
    private val libraryScanner: LibraryScanner,
) : ViewModel() {

    val folders: StateFlow<List<String>> = libraryFolderRepository.folders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val scanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = scanning.asStateFlow()

    private val eventChannel = Channel<LibraryEvent>(Channel.BUFFERED)
    val events: Flow<LibraryEvent> = eventChannel.receiveAsFlow()

    fun addFolder(treeUri: String) = viewModelScope.launch {
        libraryFolderRepository.addFolder(treeUri)
        val count = refresh()
        eventChannel.send(LibraryEvent.FolderAdded(count))
    }

    fun removeFolder(treeUri: String) = viewModelScope.launch {
        libraryFolderRepository.removeFolder(treeUri)
        refresh()
    }

    private suspend fun refresh(): Int {
        scanning.value = true
        return try {
            val scanned = libraryScanner.scan(libraryFolderRepository.folders.first())
            libraryRepository.replaceScanned(scanned)
            scanned.size
        } finally {
            scanning.value = false
        }
    }
}
