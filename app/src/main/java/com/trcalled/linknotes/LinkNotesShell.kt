package com.trcalled.linknotes

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.TidinessStyle
import com.trcalled.linknotes.core.ui.AmbientSanctuaryBackdrop
import com.trcalled.linknotes.core.ui.CalmVerseBottomSheet
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.LinkIntegralMark
import com.trcalled.linknotes.core.updates.VersionComparator
import com.trcalled.linknotes.feature.editor.NoteEditorScreen
import com.trcalled.linknotes.feature.home.HomeScreen
import com.trcalled.linknotes.feature.library.LibraryScreen
import com.trcalled.linknotes.feature.prayers.PrayerEditorBottomSheet
import com.trcalled.linknotes.feature.prayers.PrayersScreen
import com.trcalled.linknotes.feature.settings.SettingsScreen
import kotlinx.coroutines.launch

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
) {
    HOME(
        route = "home",
        label = "Home",
        icon = LinkIcons.NavHome
    ),
    LIBRARY(
        route = "library",
        label = "Library",
        icon = LinkIcons.NavLibrary,
        selectedIcon = LinkIcons.NavLibraryFilled
    ),
    PRAYERS(
        route = "prayers",
        label = "Prayers",
        icon = LinkIcons.NavPrayers,
        selectedIcon = LinkIcons.NavPrayersFilled
    ),
    SETTINGS(
        route = "settings",
        label = "Settings",
        icon = LinkIcons.NavSettings
    )
}

private const val EDITOR_ROUTE_PATTERN = "editor?noteId={noteId}&mode={mode}"

private fun editorRoute(noteId: Long? = null, mode: NoteMode = NoteMode.SERMON): String {
    val idValue = noteId ?: -1L
    return "editor?noteId=$idValue&mode=${mode.name}"
}

@Composable
fun LinkNotesShell(
    preferences: AppPreferences,
    activeStreakDays: Int,
    notes: List<NoteEntity>,
    prayers: List<PrayerEntity>,
    repository: LinkNotesRepository,
    onToggleDimSanctuary: () -> Unit,
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit,
    onApplyTidinessStyle: (TidinessStyle) -> Unit,
    onReplayBootAnimation: () -> Unit,
    onReplayWalkthrough: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()

    var globalSelectedVerse by remember { mutableStateOf<DetectedVerse?>(null) }
    var globalPrayerFromVerse by remember { mutableStateOf<String?>(null) }

    val isEditorRoute = currentDestination?.route?.startsWith("editor") == true
    val selectedTabIndex = TopLevelDestination.entries.indexOfFirst { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }.coerceAtLeast(0)

    fun navigateToTab(dest: TopLevelDestination) {
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val hasUpdateBadge = preferences.latestAvailableVersion.isNotBlank() &&
        VersionComparator.isNewer(BuildConfig.VERSION_NAME, preferences.latestAvailableVersion) &&
        preferences.dismissedUpdateVersion != preferences.latestAvailableVersion

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val useRail = maxWidth >= 600.dp

        AmbientSanctuaryBackdrop()

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && !isEditorRoute) {
                LinkNavigationRail(
                    selectedIndex = selectedTabIndex,
                    showSettingsDot = hasUpdateBadge,
                    onSelect = ::navigateToTab
                )
            }

            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.statusBars
            ) { innerPadding ->
                val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val screenContentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = if (!useRail && !isEditorRoute) navBarBottomPadding else innerPadding.calculateBottomPadding()
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = TopLevelDestination.HOME.route,
                        enterTransition = {
                            if (reduceMotion) EnterTransition.None
                            else fadeIn(tween(180, easing = LinkEaseOutQuart))
                        },
                        exitTransition = {
                            if (reduceMotion) ExitTransition.None
                            else fadeOut(tween(140, easing = LinkEaseOutQuart))
                        },
                        popEnterTransition = {
                            if (reduceMotion) EnterTransition.None
                            else fadeIn(tween(180, easing = LinkEaseOutQuart))
                        },
                        popExitTransition = {
                            if (reduceMotion) ExitTransition.None
                            else fadeOut(tween(140, easing = LinkEaseOutQuart))
                        }
                    ) {
                        composable(TopLevelDestination.HOME.route) {
                            HomeScreen(
                                contentPadding = screenContentPadding,
                                preferences = preferences,
                                activeStreakDays = activeStreakDays,
                                notes = notes,
                                prayers = prayers,
                                onToggleDimSanctuary = onToggleDimSanctuary,
                                onCreateNoteInMode = { mode ->
                                    navController.navigate(editorRoute(noteId = null, mode = mode))
                                },
                                onOpenNote = { id ->
                                    navController.navigate(editorRoute(noteId = id))
                                },
                                onOpenPrayersTab = {
                                    navigateToTab(TopLevelDestination.PRAYERS)
                                },
                                onVerseClick = { verse -> globalSelectedVerse = verse }
                            )
                        }
                        composable(TopLevelDestination.LIBRARY.route) {
                            LibraryScreen(
                                contentPadding = screenContentPadding,
                                notes = notes,
                                onOpenNote = { id ->
                                    navController.navigate(editorRoute(noteId = id))
                                },
                                onCreateNoteInMode = { mode ->
                                    navController.navigate(editorRoute(noteId = null, mode = mode))
                                },
                                onVerseClick = { verse -> globalSelectedVerse = verse }
                            )
                        }
                        composable(TopLevelDestination.PRAYERS.route) {
                            PrayersScreen(
                                contentPadding = screenContentPadding,
                                prayers = prayers,
                                notes = notes,
                                onSavePrayer = { prayer ->
                                    scope.launch { repository.savePrayer(prayer) }
                                },
                                onMarkAnswered = { id, testimony, saveAsTestimony ->
                                    scope.launch {
                                        repository.markPrayerAnswered(id, testimony, saveAsTestimony)
                                    }
                                },
                                onReopenPrayer = { id ->
                                    scope.launch { repository.reopenPrayer(id) }
                                },
                                onDeletePrayer = { id ->
                                    scope.launch { repository.deletePrayer(id) }
                                },
                                onOpenNote = { id ->
                                    navController.navigate(editorRoute(noteId = id))
                                },
                                onVerseClick = { verse -> globalSelectedVerse = verse }
                            )
                        }
                        composable(TopLevelDestination.SETTINGS.route) {
                            SettingsScreen(
                                contentPadding = screenContentPadding,
                                preferences = preferences,
                                repository = repository,
                                onUpdatePreferences = onUpdatePreferences,
                                onApplyTidinessStyle = onApplyTidinessStyle,
                                onReplayBootAnimation = onReplayBootAnimation,
                                onReplayWalkthrough = onReplayWalkthrough
                            )
                        }
                        composable(
                            route = EDITOR_ROUTE_PATTERN,
                            arguments = listOf(
                                navArgument("noteId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                },
                                navArgument("mode") {
                                    type = NavType.StringType
                                    defaultValue = NoteMode.SERMON.name
                                }
                            )
                        ) { backStackEntry ->
                            val rawId = backStackEntry.arguments?.getLong("noteId") ?: -1L
                            val rawMode = backStackEntry.arguments?.getString("mode") ?: NoteMode.SERMON.name
                            val mode = NoteMode.entries.firstOrNull { it.name == rawMode } ?: NoteMode.SERMON

                            NoteEditorScreen(
                                initialNoteId = rawId.takeIf { it > 0L },
                                initialMode = mode,
                                preferences = preferences,
                                allNotes = notes,
                                onLoadNote = { id -> repository.getNoteById(id) },
                                onDecodeSections = repository::decodeSections,
                                onEncodeSections = repository::encodeSections,
                                onSaveNote = { entity -> repository.saveNote(entity) },
                                onDeleteNote = { id -> repository.deleteNote(id) },
                                onSavePrayer = { prayer ->
                                    scope.launch { repository.savePrayer(prayer) }
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }

                    if (!useRail && !isEditorRoute) {
                        FloatingBottomBar(
                            selectedIndex = selectedTabIndex,
                            showSettingsDot = hasUpdateBadge,
                            onSelect = ::navigateToTab,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    globalSelectedVerse?.let { verse ->
        CalmVerseBottomSheet(
            verse = verse,
            preferredTranslation = preferences.preferredBlbTranslation,
            onDismiss = { globalSelectedVerse = null },
            onSaveToReflect = { ref ->
                scope.launch {
                    repository.saveNote(
                        NoteEntity(
                            mode = NoteMode.DEVOTION,
                            title = "Saved Verse · $ref",
                            keyVerse = ref,
                            passage = ref,
                            isPinnedToReflect = true
                        )
                    )
                }
            },
            onAddToPrayers = { ref ->
                globalPrayerFromVerse = ref
            }
        )
    }

    globalPrayerFromVerse?.let { ref ->
        PrayerEditorBottomSheet(
            initialTitle = "Praying over $ref",
            initialVerseRef = ref,
            availableNotes = notes,
            onSave = { prayer ->
                scope.launch { repository.savePrayer(prayer) }
            },
            onDismiss = { globalPrayerFromVerse = null }
        )
    }
}

@Composable
private fun LinkNavigationRail(
    selectedIndex: Int,
    showSettingsDot: Boolean,
    onSelect: (TopLevelDestination) -> Unit
) {
    val colors = LocalLinkColors.current
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(80.dp)
                .fillMaxHeight()
                .background(colors.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinkIntegralMark(
                color = colors.accent,
                showBead = false,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .size(width = 16.dp, height = 32.dp)
            )
            TopLevelDestination.entries.forEachIndexed { index, destination ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) colors.accentContainer else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingTabItem(
                        destination = destination,
                        selected = selected,
                        showDot = showSettingsDot && destination == TopLevelDestination.SETTINGS,
                        onClick = { onSelect(destination) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .width(0.8.dp)
                .fillMaxHeight()
                .background(colors.outlineSoft)
        )
    }
}

@Composable
private fun FloatingBottomBar(
    selectedIndex: Int,
    showSettingsDot: Boolean,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    val tabCount = TopLevelDestination.entries.size

    val barBorder = BorderStroke(0.8.dp, colors.floatingBarBorder)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    shadowElevation = 12.dp.toPx()
                    shape = RoundedCornerShape(999.dp)
                    clip = false
                    ambientShadowColor = colors.glassEdgeShadow
                    spotShadowColor = colors.glassEdgeShadow
                },
            shape = RoundedCornerShape(999.dp),
            color = colors.floatingBarBackground,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = barBorder
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                val tabWidth = maxWidth / tabCount
                val targetOffsetX = tabWidth * selectedIndex
                val animatedOffsetX by animateDpAsState(
                    targetValue = targetOffsetX,
                    animationSpec = tween(
                        durationMillis = if (reduceMotion) 0 else 200,
                        easing = LinkEaseOutQuart
                    ),
                    label = "floating_bar_pill_offset"
                )

                // Sliding active pill indicator (calm ease-out, zero rubber bounce)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = with(density) { animatedOffsetX.roundToPx() },
                                y = 0
                            )
                        }
                        .width(tabWidth)
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.accentContainer)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopLevelDestination.entries.forEachIndexed { index, destination ->
                        val selected = index == selectedIndex
                        FloatingTabItem(
                            destination = destination,
                            selected = selected,
                            showDot = showSettingsDot && destination == TopLevelDestination.SETTINGS,
                            onClick = { onSelect(destination) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingTabItem(
    destination: TopLevelDestination,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.94f else 1f,
        animationSpec = tween(durationMillis = if (isPressed) 110 else 180, easing = LinkEaseOutQuart),
        label = "tab_press_scale"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.72f else 1f,
        animationSpec = tween(durationMillis = 120, easing = LinkEaseOutQuart),
        label = "tab_press_alpha"
    )

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = pressAlpha
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.icon,
                contentDescription = destination.label,
                tint = if (selected) colors.onAccentContainer else colors.inkMuted,
                modifier = Modifier.size(22.dp)
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-1).dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) colors.onAccentContainer else colors.inkMuted
        )
    }
}
