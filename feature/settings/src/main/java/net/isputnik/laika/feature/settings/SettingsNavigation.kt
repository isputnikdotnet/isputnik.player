package net.isputnik.laika.feature.settings

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val SettingsRoute = "settings"

/** Registers the Settings destination on the app-level nav graph. */
fun NavGraphBuilder.settingsScreen(
    onServerSetupClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
) {
    composable(SettingsRoute) {
        SettingsScreen(onServerSetupClick = onServerSetupClick, onAboutClick = onAboutClick)
    }
}
