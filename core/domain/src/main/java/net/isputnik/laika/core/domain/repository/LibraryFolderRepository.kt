package net.isputnik.laika.core.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Persists the set of on-device folders the user has added as library sources.
 *
 * Each entry is a SAF tree URI (from `ACTION_OPEN_DOCUMENT_TREE`) for which the
 * app holds a persistable read permission. The Phase 3 library scanner reads
 * audio files from these folders.
 */
interface LibraryFolderRepository {
    /** Currently configured library folder URIs, newest last. */
    val folders: Flow<List<String>>

    suspend fun addFolder(treeUri: String)
    suspend fun removeFolder(treeUri: String)
}
