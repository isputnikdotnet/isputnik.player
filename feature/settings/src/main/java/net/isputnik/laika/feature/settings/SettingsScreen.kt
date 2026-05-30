package net.isputnik.laika.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.isputnik.laika.core.domain.model.UserSettings

@Composable
fun SettingsScreen(
    onServerSetupClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        settings = settings,
        onServerSetupClick = onServerSetupClick,
        onAboutClick = onAboutClick,
        onToggleDarkTheme = viewModel::setDarkTheme,
        onCycleSpeed = { viewModel.cyclePlaybackSpeed() },
        onCycleSleepTimer = { viewModel.cycleSleepTimer() },
        onCycleSkipInterval = { viewModel.cycleSkipInterval() },
    )
}

@Composable
private fun SettingsContent(
    settings: UserSettings,
    onServerSetupClick: () -> Unit,
    onAboutClick: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onCycleSkipInterval: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
            )
        }

        item { SettingsGroupHeader("iSputnik Home") }
        item {
            SettingsRow(
                icon = Icons.Filled.Cloud,
                title = "Server connection",
                subtitle = "Not connected",
                onClick = onServerSetupClick,
            )
        }
        item {
            SettingsRow(
                icon = Icons.Filled.Download,
                title = "Downloads & storage",
                subtitle = "Manage offline books",
                onClick = {},
            )
        }

        item { SettingsGroupHeader("Playback") }
        item {
            SettingsRow(
                icon = Icons.Filled.Speed,
                title = "Default playback speed",
                subtitle = formatSpeed(settings.playbackSpeed),
                onClick = onCycleSpeed,
            )
        }
        item {
            SettingsRow(
                icon = Icons.Filled.Timer,
                title = "Sleep timer",
                subtitle = formatSleepTimer(settings.sleepTimerMinutes),
                onClick = onCycleSleepTimer,
            )
        }
        item {
            SettingsRow(
                icon = Icons.Filled.GraphicEq,
                title = "Skip interval",
                subtitle = "${settings.skipIntervalSeconds} seconds",
                onClick = onCycleSkipInterval,
            )
        }

        item { SettingsGroupHeader("Appearance") }
        item {
            SettingsToggleRow(
                icon = Icons.Filled.DarkMode,
                title = "Dark theme",
                checked = settings.darkTheme,
                onCheckedChange = onToggleDarkTheme,
            )
        }

        item { SettingsGroupHeader("About") }
        item {
            SettingsRow(
                icon = Icons.Filled.Info,
                title = "About iSputnik Player",
                subtitle = "Version 1.0",
                onClick = onAboutClick,
            )
        }
    }
}

private fun formatSpeed(speed: Float): String = "${speed}×"

private fun formatSleepTimer(minutes: Int): String =
    if (minutes <= 0) "Off" else "$minutes min"

@Composable
private fun SettingsGroupHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
