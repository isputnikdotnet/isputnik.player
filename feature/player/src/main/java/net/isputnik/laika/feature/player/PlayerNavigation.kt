package net.isputnik.laika.feature.player

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val PlayerRoute = "player"

/** Registers the Player destination, keyed by book id with optional jump target. */
fun NavGraphBuilder.playerScreen(onBack: () -> Unit = {}) {
    composable(
        route = "$PlayerRoute/{${PlayerViewModel.ARG_BOOK_ID}}" +
            "?${PlayerViewModel.ARG_START_FILE_ID}={${PlayerViewModel.ARG_START_FILE_ID}}" +
            "&${PlayerViewModel.ARG_START_POSITION}={${PlayerViewModel.ARG_START_POSITION}}",
        arguments = listOf(
            navArgument(PlayerViewModel.ARG_BOOK_ID) { type = NavType.StringType },
            navArgument(PlayerViewModel.ARG_START_FILE_ID) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument(PlayerViewModel.ARG_START_POSITION) {
                type = NavType.LongType
                defaultValue = -1L
            },
        ),
    ) {
        PlayerScreen(onBack = onBack)
    }
}

/** Navigate to the player for [bookId], resuming from the saved position. */
fun NavController.navigateToPlayer(bookId: String) {
    navigate("$PlayerRoute/${Uri.encode(bookId)}")
}

/** Navigate to the player and jump to a specific track/position (e.g. a bookmark). */
fun NavController.navigateToPlayer(bookId: String, fileId: String, positionMs: Long) {
    navigate(
        "$PlayerRoute/${Uri.encode(bookId)}" +
            "?${PlayerViewModel.ARG_START_FILE_ID}=${Uri.encode(fileId)}" +
            "&${PlayerViewModel.ARG_START_POSITION}=$positionMs",
    )
}
