package net.isputnik.laika.core.ui.sample

import net.isputnik.laika.core.ui.model.UiBook

/**
 * Placeholder content used while the library scanner and iSputnik Home client
 * are not yet wired up. Lets the screens render a realistic layout during
 * early development. Replace these with real data sources in later phases.
 */
object SampleBooks {

    val continueListening: List<UiBook> = listOf(
        UiBook(
            id = "s1",
            title = "Project Hail Mary",
            author = "Andy Weir",
            narrator = "Ray Porter",
            durationLabel = "16h 10m",
            progress = 0.42f,
        ),
        UiBook(
            id = "s2",
            title = "The Three-Body Problem",
            author = "Liu Cixin",
            narrator = "Luke Daniels",
            durationLabel = "13h 26m",
            progress = 0.71f,
        ),
    )

    val recentlyAdded: List<UiBook> = listOf(
        UiBook(id = "r1", title = "Dune", author = "Frank Herbert", durationLabel = "21h 02m"),
        UiBook(id = "r2", title = "Foundation", author = "Isaac Asimov", durationLabel = "8h 35m"),
        UiBook(id = "r3", title = "Neuromancer", author = "William Gibson", durationLabel = "10h 17m"),
        UiBook(id = "r4", title = "Snow Crash", author = "Neal Stephenson", durationLabel = "17h 40m"),
        UiBook(id = "r5", title = "Hyperion", author = "Dan Simmons", durationLabel = "20h 44m"),
    )

    /** Flat list used by the Library screen. */
    val library: List<UiBook> = listOf(
        UiBook(id = "l1", title = "Project Hail Mary", author = "Andy Weir", durationLabel = "16h 10m", progress = 0.42f),
        UiBook(id = "l2", title = "The Three-Body Problem", author = "Liu Cixin", durationLabel = "13h 26m", progress = 0.71f),
        UiBook(id = "l3", title = "Dune", author = "Frank Herbert", durationLabel = "21h 02m"),
        UiBook(id = "l4", title = "Foundation", author = "Isaac Asimov", durationLabel = "8h 35m", progress = 1f),
        UiBook(id = "l5", title = "Neuromancer", author = "William Gibson", durationLabel = "10h 17m"),
        UiBook(id = "l6", title = "Snow Crash", author = "Neal Stephenson", durationLabel = "17h 40m", progress = 0.18f),
        UiBook(id = "l7", title = "Hyperion", author = "Dan Simmons", durationLabel = "20h 44m"),
    )
}
