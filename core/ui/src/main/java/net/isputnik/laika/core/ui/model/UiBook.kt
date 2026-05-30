package net.isputnik.laika.core.ui.model

/**
 * Lightweight, presentation-only representation of an audiobook used by the UI
 * layer for rendering lists, carousels and detail headers.
 *
 * This is intentionally decoupled from the domain `Book` model so that `core:ui`
 * stays free of a dependency on `core:domain`. Feature screens map their domain
 * models onto this type before rendering.
 */
data class UiBook(
    val id: String,
    val title: String,
    val author: String,
    val narrator: String? = null,
    /** Local path or remote URL of the cover art; null renders a placeholder. */
    val coverUrl: String? = null,
    /** Human-readable total duration, e.g. "8h 12m". */
    val durationLabel: String? = null,
    /** Listening progress as a 0f–1f fraction; null means "not started". */
    val progress: Float? = null,
)
