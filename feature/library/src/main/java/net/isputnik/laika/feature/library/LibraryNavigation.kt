package net.isputnik.laika.feature.library

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val LibraryRoute = "library"

/** Registers the Library destination on the app-level nav graph. */
fun NavGraphBuilder.libraryScreen(
    onBookClick: (String) -> Unit = {},
) {
    composable(LibraryRoute) {
        LibraryScreen(onBookClick = onBookClick)
    }
}
