package net.isputnik.laika.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.isputnik.laika.core.domain.model.UserSettings
import net.isputnik.laika.core.domain.repository.SettingsRepository
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<UserSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings(),
    )

    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch {
        repository.setDarkTheme(enabled)
    }

    /** Cycles through the common playback speeds on each tap. */
    fun cyclePlaybackSpeed() = viewModelScope.launch {
        val next = SPEEDS.cycledAfter(uiState.value.playbackSpeed)
        repository.setPlaybackSpeed(next)
    }

    /** Cycles the sleep-timer duration; 0 == off. */
    fun cycleSleepTimer() = viewModelScope.launch {
        val next = SLEEP_MINUTES.cycledAfter(uiState.value.sleepTimerMinutes)
        repository.setSleepTimerMinutes(next)
    }

    /** Cycles the skip interval used by the player's seek buttons. */
    fun cycleSkipInterval() = viewModelScope.launch {
        val next = SKIP_SECONDS.cycledAfter(uiState.value.skipIntervalSeconds)
        repository.setSkipIntervalSeconds(next)
    }

    private companion object {
        val SPEEDS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
        val SLEEP_MINUTES = listOf(0, 15, 30, 45, 60)
        val SKIP_SECONDS = listOf(10, 15, 30, 60)
    }
}

/** Returns the element after [current], wrapping to the first. Falls back to the first if absent. */
private fun <T> List<T>.cycledAfter(current: T): T {
    val idx = indexOf(current)
    return if (idx == -1) first() else this[(idx + 1) % size]
}
