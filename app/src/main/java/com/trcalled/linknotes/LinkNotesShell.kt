package com.trcalled.linknotes

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.trcalled.linknotes.core.theme.AccentPreset
import com.trcalled.linknotes.core.theme.AppFontChoice
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.ThemeSettings
import com.trcalled.linknotes.feature.home.HomeScreen
import com.trcalled.linknotes.feature.library.LibraryScreen
import com.trcalled.linknotes.feature.prayers.PrayersScreen
import com.trcalled.linknotes.feature.settings.SettingsScreen

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    LIBRARY(
        route = "library",
        label = "Library",
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    PRAYERS(
        route = "prayers",
        label = "Prayers",
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    SETTINGS(
        route = "settings",
        label = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

@Composable
fun LinkNotesShell(
    themeSettings: ThemeSettings,
    onToggleAmoled: () -> Unit,
    onUpdateReadingMode: (ReadingMode) -> Unit,
    onSelectAccentPreset: (AccentPreset) -> Unit,
    onUpdateCustomHue: (Float) -> Unit,
    onSelectNoteFont: (AppFontChoice) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onReplayBootAnimation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            FloatingBottomBar(
                isSelected = { dest ->
                    currentDestination?.hierarchy?.any { it.route == dest.route } == true
                },
                onSelect = { dest ->
                    navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            enterTransition = {
                if (reduceMotion) EnterTransition.None else fadeIn(tween(180))
            },
            exitTransition = {
                if (reduceMotion) ExitTransition.None else fadeOut(tween(140))
            },
            popEnterTransition = {
                if (reduceMotion) EnterTransition.None else fadeIn(tween(180))
            },
            popExitTransition = {
                if (reduceMotion) ExitTransition.None else fadeOut(tween(140))
            }
        ) {
            composable(TopLevelDestination.HOME.route) {
                HomeScreen(
                    contentPadding = innerPadding,
                    onToggleAmoled = onToggleAmoled
                )
            }
            composable(TopLevelDestination.LIBRARY.route) {
                LibraryScreen(contentPadding = innerPadding)
            }
            composable(TopLevelDestination.PRAYERS.route) {
                PrayersScreen(contentPadding = innerPadding)
            }
            composable(TopLevelDestination.SETTINGS.route) {
                SettingsScreen(
                    contentPadding = innerPadding,
                    themeSettings = themeSettings,
                    onUpdateReadingMode = onUpdateReadingMode,
                    onSelectAccentPreset = onSelectAccentPreset,
                    onUpdateCustomHue = onUpdateCustomHue,
                    onSelectNoteFont = onSelectNoteFont,
                    onToggleReduceMotion = onToggleReduceMotion,
                    onReplayBootAnimation = onReplayBootAnimation
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    isSelected: (TopLevelDestination) -> Boolean,
    onSelect: (TopLevelDestination) -> Unit
) {
    val colors = LocalLinkColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colors.floatingBarBackground,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, colors.floatingBarBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = isSelected(destination)
                    FloatingTabItem(
                        destination = destination,
                        selected = selected,
                        onClick = { onSelect(destination) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingTabItem(
    destination: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) colors.accentContainer else androidx.compose.ui.graphics.Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                contentDescription = destination.label,
                tint = if (selected) colors.onAccentContainer else colors.inkMuted,
                modifier = Modifier.size(21.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colors.onAccentContainer else colors.inkMuted
            )
        }
    }
}
