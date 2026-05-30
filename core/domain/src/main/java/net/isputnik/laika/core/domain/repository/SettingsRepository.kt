package net.isputnik.laika.core.domain.repository

import kotlinx.coroutines.flow.Flow
import net.isputnik.laika.core.domain.model.UserSettings

/**
 * Read/write access to [UserSettings]. Backed by Preferences DataStore in the
 * data layer. Reads are reactive so UI (theme, player) updates immediately when
 * a preference changes; writes are suspending and persisted atomically.
 */
interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setDarkTheme(enabled: Boolean)
    suspend fun setPlaybackSpeed(speed: Float)
    suspend fun setSleepTimerMinutes(minutes: Int)
    suspend fun setSkipIntervalSeconds(seconds: Int)
}
