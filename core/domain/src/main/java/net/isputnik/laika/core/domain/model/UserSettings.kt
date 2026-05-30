package net.isputnik.laika.core.domain.model

/**
 * User-configurable application preferences.
 *
 * These are simple scalar values (not relational data), so they are persisted
 * via Preferences DataStore rather than Room. Secrets such as the iSputnik Home
 * auth token are intentionally NOT stored here — they live in encrypted storage.
 */
data class UserSettings(
    val darkTheme: Boolean = false,
    /** Default playback speed multiplier, e.g. 1.0 = normal. */
    val playbackSpeed: Float = 1.0f,
    /** Sleep-timer duration in minutes; 0 means the timer is off. */
    val sleepTimerMinutes: Int = 0,
    /** Seek interval for the skip-forward / skip-back controls, in seconds. */
    val skipIntervalSeconds: Int = 30,
)
