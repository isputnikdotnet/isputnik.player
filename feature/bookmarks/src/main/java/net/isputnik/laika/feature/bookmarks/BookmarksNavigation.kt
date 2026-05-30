package net.isputnik.laika.feature.bookmarks

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val BookmarksRoute = "bookmarks"

/** Registers the Bookmarks destination on the app-level nav graph. */
fun NavGraphBuilder.bookmarksScreen(
    onBookmarkClick: (String) -> Unit = {},
) {
    composable(BookmarksRoute) {
        BookmarksScreen(onBookmarkClick = onBookmarkClick)
    }
}
