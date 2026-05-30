package net.isputnik.laika.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController

/**
 * Top-level navigation destinations.
 * Each feature module registers its own graph via extension functions below.
 */
sealed class TopLevelDestination(val route: String) {
    data object Library   : TopLevelDestination("library")
    data object Player    : TopLevelDestination("player")
    data object Bookmarks : TopLevelDestination("bookmarks")
    data object Downloads : TopLevelDestination("downloads")
    data object Settings  : TopLevelDestination("settings")
}

@Composable
fun LaikaNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = TopLevelDestination.Library.route,
) {
    NavHost(
        navController    = navController,
        startDestination = startDestination,
    ) {
        // Feature graphs registered here as the feature modules are built out.
        // Each feature module will contribute:
        //   fun NavGraphBuilder.libraryGraph(navController: NavHostController) { ... }
        //
        // Example (uncomment as features are implemented):
        // libraryGraph(navController)
        // playerGraph(navController)
        // bookmarksGraph(navController)
        // downloadsGraph(navController)
        // settingsGraph(navController)
    }
}
