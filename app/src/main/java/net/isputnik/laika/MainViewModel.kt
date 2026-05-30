package net.isputnik.laika

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import net.isputnik.laika.core.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * Holds app-global state needed before any screen renders — currently just the
 * persisted theme preference, so [MainActivity] can pick light/dark up front.
 *
 * Emits `null` until the first value loads from DataStore; the activity falls
 * back to the system setting during that brief window to avoid a theme flash.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val darkTheme: StateFlow<Boolean?> = settingsRepository.settings
        .map { it.darkTheme }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )
}
