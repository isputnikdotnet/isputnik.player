package net.isputnik.laika.core.data.library

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.isputnik.laika.core.domain.repository.LibraryFolderRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores library folder tree-URIs in the shared preferences DataStore.
 *
 * Order matters (newest last), and `Preferences` sets are unordered, so the
 * list is persisted as a newline-delimited string. Tree URIs never contain a
 * newline, so it is a safe delimiter.
 */
@Singleton
class LibraryFolderRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : LibraryFolderRepository {

    private val key = stringPreferencesKey("library_folders")

    override val folders: Flow<List<String>> = dataStore.data.map { prefs ->
        prefs[key].orEmpty().toFolderList()
    }

    override suspend fun addFolder(treeUri: String) {
        dataStore.edit { prefs ->
            val current = prefs[key].orEmpty().toFolderList()
            if (treeUri !in current) {
                prefs[key] = (current + treeUri).toStoredString()
            }
        }
    }

    override suspend fun removeFolder(treeUri: String) {
        dataStore.edit { prefs ->
            val updated = prefs[key].orEmpty().toFolderList() - treeUri
            prefs[key] = updated.toStoredString()
        }
    }

    private fun String.toFolderList(): List<String> =
        if (isEmpty()) emptyList() else split("\n").filter { it.isNotBlank() }

    private fun List<String>.toStoredString(): String = joinToString("\n")
}
