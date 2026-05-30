package net.isputnik.laika.feature.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val HomeRoute = "home"

/** Registers the Home destination on the app-level nav graph. */
fun NavGraphBuilder.homeScreen(
    onBookClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    composable(HomeRoute) {
        HomeScreen(onBookClick = onBookClick, onSearchClick = onSearchClick)
    }
}
