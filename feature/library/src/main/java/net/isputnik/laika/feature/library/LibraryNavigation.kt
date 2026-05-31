package net.isputnik.laika.feature.library

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val LibraryRoute = "library"
const val LibraryManageRoute = "library/manage"

/** Registers the Library (browse) destination on the app-level nav graph. */
fun NavGraphBuilder.libraryScreen(
    onBookClick: (String) -> Unit = {},
    onManageClick: () -> Unit = {},
) {
    composable(LibraryRoute) {
        LibraryScreen(onBookClick = onBookClick, onManageClick = onManageClick)
    }
}

/** Registers the Library management (add/remove folders) destination. */
fun NavGraphBuilder.libraryManageScreen(
    onBack: () -> Unit = {},
    onAddRemote: () -> Unit = {},
) {
    composable(LibraryManageRoute) {
        LibraryManageScreen(onBack = onBack, onAddRemote = onAddRemote)
    }
}
