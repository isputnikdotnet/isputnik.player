package net.isputnik.laika.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import net.isputnik.laika.feature.bookmarks.BookmarksRoute
import net.isputnik.laika.feature.bookmarks.bookmarksScreen
import net.isputnik.laika.feature.home.HomeRoute
import net.isputnik.laika.feature.home.homeScreen
import net.isputnik.laika.feature.library.LibraryManageRoute
import net.isputnik.laika.feature.library.LibraryRoute
import net.isputnik.laika.feature.library.libraryManageScreen
import net.isputnik.laika.feature.library.libraryScreen
import net.isputnik.laika.feature.player.PlayerRoute
import net.isputnik.laika.feature.player.navigateToPlayer
import net.isputnik.laika.feature.player.playerScreen
import net.isputnik.laika.playback.MiniPlayer
import net.isputnik.laika.playback.PlaybackViewModel
import net.isputnik.laika.feature.settings.SettingsRoute
import net.isputnik.laika.feature.settings.settingsScreen

/**
 * Bottom-navigation destinations. Each maps to a route contributed by a feature
 * module. Player and Downloads remain non-bottom destinations reached from
 * within these screens.
 */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(
        route = HomeRoute,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    LIBRARY(
        route = LibraryRoute,
        label = "Library",
        selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
        unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks,
    ),
    BOOKMARKS(
        route = BookmarksRoute,
        label = "Bookmarks",
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
    ),
    SETTINGS(
        route = SettingsRoute,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
    ),
}

@Composable
fun LaikaNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = TopLevelDestination.HOME.route,
) {
    Scaffold(
        bottomBar = { LaikaBottomBar(navController) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            homeScreen()
            libraryScreen(
                onBookClick = { bookId -> navController.navigateToPlayer(bookId) },
                onManageClick = { navController.navigate(LibraryManageRoute) },
            )
            libraryManageScreen(
                onBack = { navController.popBackStack() },
            )
            playerScreen(
                onBack = { navController.popBackStack() },
            )
            bookmarksScreen(
                onOpenPlayer = { bookId, fileId, positionMs ->
                    navController.navigateToPlayer(bookId, fileId, positionMs)
                },
            )
            settingsScreen()
        }
    }
}

@Composable
private fun LaikaBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Full-screen player: no mini-player and no bottom navigation.
    if (currentDestination?.route?.startsWith(PlayerRoute) == true) return

    Column {
        val playbackViewModel: PlaybackViewModel = hiltViewModel()
        val playback by playbackViewModel.state.collectAsStateWithLifecycle()
        if (playback.isActive) {
            MiniPlayer(
                state = playback,
                onPlayPause = playbackViewModel::playPause,
                onClick = { playback.bookId?.let { navController.navigateToPlayer(it) } },
            )
        }
        LaikaNavigationBar(navController, currentDestination)
    }
}

@Composable
private fun LaikaNavigationBar(
    navController: NavHostController,
    currentDestination: androidx.navigation.NavDestination?,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentDestination
                ?.hierarchy
                ?.any {
                    it.route == destination.route ||
                        it.route?.startsWith("${destination.route}/") == true
                } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        // Pop up to the start destination to avoid a growing back stack.
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = destination.label,
                    )
                },
                label = { Text(destination.label) },
            )
        }
    }
}
