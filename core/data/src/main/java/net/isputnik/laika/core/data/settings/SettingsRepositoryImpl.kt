package net.isputnik.laika.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.isputnik.laika.core.domain.model.UserSettings
import net.isputnik.laika.core.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [SettingsRepository] backed by Preferences DataStore.
 *
 * The [DataStore] instance is provided by [SettingsModule] and scoped to the
 * application; this class only maps between [Preferences] and [UserSettings].
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        val SKIP_INTERVAL_SECONDS = intPreferencesKey("skip_interval_seconds")
    }

    override val settings: Flow<UserSettings> = dataStore.data.map { prefs ->
        val defaults = UserSettings()
        UserSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: defaults.darkTheme,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: defaults.playbackSpeed,
            sleepTimerMinutes = prefs[Keys.SLEEP_TIMER_MINUTES] ?: defaults.sleepTimerMinutes,
            skipIntervalSeconds = prefs[Keys.SKIP_INTERVAL_SECONDS] ?: defaults.skipIntervalSeconds,
        )
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    override suspend fun setPlaybackSpeed(speed: Float) {
        dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    override suspend fun setSleepTimerMinutes(minutes: Int) {
        dataStore.edit { it[Keys.SLEEP_TIMER_MINUTES] = minutes }
    }

    override suspend fun setSkipIntervalSeconds(seconds: Int) {
        dataStore.edit { it[Keys.SKIP_INTERVAL_SECONDS] = seconds }
    }
}
