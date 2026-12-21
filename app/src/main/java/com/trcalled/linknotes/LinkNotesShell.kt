package com.trcalled.linknotes

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.trcalled.linknotes.core.bible.RandomBibleVerse
import com.trcalled.linknotes.core.bible.RandomBibleVerseRepository
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.TidinessStyle
import com.trcalled.linknotes.core.ui.AmbientSanctuaryBackdrop
import com.trcalled.linknotes.core.ui.AnimatedNavHomeIcon
import com.trcalled.linknotes.core.ui.AnimatedNavLibraryIcon
import com.trcalled.linknotes.core.ui.AnimatedNavPrayersIcon
import com.trcalled.linknotes.core.ui.AnimatedNavSettingsIcon
import com.trcalled.linknotes.core.ui.CalmVerseBottomSheet
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIntegralMark
import com.trcalled.linknotes.core.ui.icon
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
    val label: String
) {
    HOME(route = "home", label = "Home"),
    LIBRARY(route = "library", label = "Library"),
    PRAYERS(route = "prayers", label = "Prayers"),
    SETTINGS(route = "settings", label = "Settings")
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
    isInitialLoading: Boolean,
    repository: LinkNotesRepository,
    randomVerseRepository: RandomBibleVerseRepository,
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
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var globalSelectedVerse by remember { mutableStateOf<DetectedVerse?>(null) }
    var globalPrayerFromVerse by remember { mutableStateOf<String?>(null) }
    var focusLibrarySearchToken by remember { mutableStateOf(0) }
    var cachedLiveVerses by remember { mutableStateOf(randomVerseRepository.loadCachedVerses()) }

    // Scroll-minimize state for the floating Sanctuary Glass nav pill
    var isNavMinimized by remember { mutableStateOf(false) }
    var scrollAccumulator by remember { mutableFloatStateOf(0f) }

    val navMinimizeConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed.y < -1f) {
                    scrollAccumulator = (scrollAccumulator + consumed.y).coerceAtMost(0f)
                    if (scrollAccumulator < -28f) {
                        isNavMinimized = true
                    }
                } else if (consumed.y > 1f) {
                    scrollAccumulator = (scrollAccumulator + consumed.y).coerceAtLeast(0f)
                    if (scrollAccumulator > 18f) {
                        isNavMinimized = false
                    }
                }
                return Offset.Zero
            }
        }
    }

    val isEditorRoute = currentDestination?.route?.startsWith("editor") == true
    val selectedTabIndex = TopLevelDestination.entries.indexOfFirst { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }.coerceAtLeast(0)
    val selectedDestination = TopLevelDestination.entries[selectedTabIndex]

    // Reset floating nav back to expanded when switching tabs
    LaunchedEffect(selectedDestination) {
        isNavMinimized = false
        scrollAccumulator = 0f
    }

    // Background live random BSB verse fetch (zero cold-start blocking!)
    LaunchedEffect(Unit) {
        val fresh = randomVerseRepository.fetchLiveRandomVerse()
        if (fresh != null) {
            cachedLiveVerses = randomVerseRepository.loadCachedVerses()
        }
    }

    fun navigateToTab(dest: TopLevelDestination) {
        isNavMinimized = false
        scrollAccumulator = 0f
        if (dest != selectedDestination) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showUndoSnackbar(message: String, onUndo: suspend () -> Unit) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onUndo()
            }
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
                    onSelect = ::navigateToTab,
                    onCreateNoteInMode = { mode ->
                        navController.navigate(editorRoute(noteId = null, mode = mode))
                    }
                )
            }

            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .nestedScroll(navMinimizeConnection),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.statusBars,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(
                                bottom = if (!useRail && !isEditorRoute) 84.dp else 16.dp,
                                start = 16.dp,
                                end = 16.dp
                            )
                    )
                }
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
                            else fadeIn(tween(220, easing = LinkEaseOutQuart))
                        },
                        exitTransition = {
                            if (reduceMotion) ExitTransition.None
                            else fadeOut(tween(160, easing = LinkEaseOutQuart))
                        },
                        popEnterTransition = {
                            if (reduceMotion) EnterTransition.None
                            else fadeIn(tween(220, easing = LinkEaseOutQuart))
                        },
                        popExitTransition = {
                            if (reduceMotion) ExitTransition.None
                            else fadeOut(tween(160, easing = LinkEaseOutQuart))
                        }
                    ) {
                        composable(TopLevelDestination.HOME.route) {
                            HomeScreen(
                                contentPadding = screenContentPadding,
                                preferences = preferences,
                                activeStreakDays = activeStreakDays,
                                notes = notes,
                                prayers = prayers,
                                isInitialLoading = isInitialLoading,
                                cachedLiveVerses = cachedLiveVerses,
                                lastShownReflectId = randomVerseRepository.lastShownVerseId(),
                                onRecordShownReflectId = { id -> randomVerseRepository.recordLastShownVerseId(id) },
                                onFetchFreshLiveVerse = {
                                    scope.launch {
                                        val fresh = randomVerseRepository.fetchLiveRandomVerse()
                                        if (fresh != null) {
                                            cachedLiveVerses = randomVerseRepository.loadCachedVerses()
                                        }
                                    }
                                },
                                onSaveVerseToReflect = { ref, quote ->
                                    scope.launch {
                                        repository.saveNote(
                                            NoteEntity(
                                                mode = NoteMode.DEVOTION,
                                                title = ref,
                                                body = ">> $quote",
                                                keyVerse = ref,
                                                passage = ref,
                                                isPinnedToReflect = true
                                            )
                                        )
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        snackbarHostState.showSnackbar("Saved $ref to A quiet pause")
                                    }
                                },
                                onOpenSearch = {
                                    focusLibrarySearchToken++
                                    navigateToTab(TopLevelDestination.LIBRARY)
                                },
                                onOpenSettings = {
                                    navigateToTab(TopLevelDestination.SETTINGS)
                                },
                                onCreateNoteInMode = { mode ->
                                    navController.navigate(editorRoute(noteId = null, mode = mode))
                                },
                                onOpenNote = { id ->
                                    navController.navigate(editorRoute(noteId = id))
                                },
                                onOpenPrayersTab = {
                                    navigateToTab(TopLevelDestination.PRAYERS)
                                },
                                onVerseClick = { verse -> globalSelectedVerse = verse },
                                onAtTopChange = { atTop -> if (atTop) isNavMinimized = false }
                            )
                        }
                        composable(TopLevelDestination.LIBRARY.route) {
                            LibraryScreen(
                                contentPadding = screenContentPadding,
                                notes = notes,
                                isInitialLoading = isInitialLoading,
                                autoFocusSearchToken = focusLibrarySearchToken,
                                onOpenNote = { id ->
                                    navController.navigate(editorRoute(noteId = id))
                                },
                                onCreateNoteInMode = { mode ->
                                    navController.navigate(editorRoute(noteId = null, mode = mode))
                                },
                                onVerseClick = { verse -> globalSelectedVerse = verse },
                                onAtTopChange = { atTop -> if (atTop) isNavMinimized = false }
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
                                    val snapshot = prayers.firstOrNull { it.id == id }
                                    scope.launch { repository.deletePrayer(id) }
                                    if (snapshot != null) {
                                        showUndoSnackbar("Prayer removed") {
                                            repository.savePrayer(snapshot)
                                        }
                                    }
                                },
                                onOpenNote = { id ->
                                    navController.navigate(editorRoute(noteId = id))
                                },
                                onVerseClick = { verse -> globalSelectedVerse = verse },
                                onAtTopChange = { atTop -> if (atTop) isNavMinimized = false }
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
                            ),
                            enterTransition = {
                                if (reduceMotion) EnterTransition.None
                                else fadeIn(tween(280, easing = LinkEaseOutQuart)) +
                                    scaleIn(
                                        initialScale = 0.94f,
                                        transformOrigin = TransformOrigin(0.5f, 0.52f),
                                        animationSpec = tween(280, easing = LinkEaseOutQuart)
                                    ) +
                                    slideInVertically(
                                        initialOffsetY = { it / 14 },
                                        animationSpec = tween(280, easing = LinkEaseOutQuart)
                                    )
                            },
                            exitTransition = {
                                if (reduceMotion) ExitTransition.None
                                else fadeOut(tween(180, easing = LinkEaseOutQuart))
                            },
                            popEnterTransition = {
                                if (reduceMotion) EnterTransition.None
                                else fadeIn(tween(220, easing = LinkEaseOutQuart))
                            },
                            popExitTransition = {
                                if (reduceMotion) ExitTransition.None
                                else fadeOut(tween(240, easing = LinkEaseOutQuart)) +
                                    scaleOut(
                                        targetScale = 0.95f,
                                        transformOrigin = TransformOrigin(0.5f, 0.52f),
                                        animationSpec = tween(240, easing = LinkEaseOutQuart)
                                    ) +
                                    slideOutVertically(
                                        targetOffsetY = { it / 14 },
                                        animationSpec = tween(240, easing = LinkEaseOutQuart)
                                    )
                            }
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
                                onDeleteNote = { id ->
                                    val snapshot = notes.firstOrNull { it.id == id }
                                    repository.deleteNote(id)
                                    if (snapshot != null) {
                                        showUndoSnackbar("Note deleted") {
                                            repository.saveNote(snapshot)
                                        }
                                    }
                                },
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
                            minimized = isNavMinimized,
                            showSettingsDot = hasUpdateBadge,
                            onSelect = ::navigateToTab,
                            onExpandFromPill = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isNavMinimized = false
                                scrollAccumulator = 0f
                            },
                            onQuickCreateMode = { mode ->
                                navController.navigate(editorRoute(noteId = null, mode = mode))
                            },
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
private fun LivingNavIcon(
    destination: TopLevelDestination,
    selected: Boolean,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    when (destination) {
        TopLevelDestination.HOME -> AnimatedNavHomeIcon(
            selected = selected,
            tint = tint,
            contentDescription = contentDescription,
            modifier = modifier
        )
        TopLevelDestination.LIBRARY -> AnimatedNavLibraryIcon(
            selected = selected,
            tint = tint,
            contentDescription = contentDescription,
            modifier = modifier
        )
        TopLevelDestination.PRAYERS -> AnimatedNavPrayersIcon(
            selected = selected,
            tint = tint,
            contentDescription = contentDescription,
            modifier = modifier
        )
        TopLevelDestination.SETTINGS -> AnimatedNavSettingsIcon(
            selected = selected,
            tint = tint,
            contentDescription = contentDescription,
            modifier = modifier
        )
    }
}

@Composable
private fun LinkNavigationRail(
    selectedIndex: Int,
    showSettingsDot: Boolean,
    onSelect: (TopLevelDestination) -> Unit,
    onCreateNoteInMode: (NoteMode) -> Unit
) {
    val colors = LocalLinkColors.current
    val haptic = LocalHapticFeedback.current
    var showHomeMenu by remember { mutableStateOf(false) }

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
                        onLongClick = if (destination == TopLevelDestination.HOME) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showHomeMenu = true
                            }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    if (destination == TopLevelDestination.HOME) {
                        HomeShortcutMenu(
                            expanded = showHomeMenu,
                            onDismiss = { showHomeMenu = false },
                            onSelectMode = { mode ->
                                showHomeMenu = false
                                onCreateNoteInMode(mode)
                            }
                        )
                    }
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

/**
 * Sleek frosted Sanctuary Glass floating bottom bar with creative Scroll-Minimize Morph:
 * scrolling down gracefully folds non-active tabs inward toward center while contracting
 * into a jewel-like floating Sanctuary Anchor Pill (active living icon + subtle `∫` mark).
 * Tapping the compact pill (or scrolling up / reaching top) blooms it back open.
 */
@Composable
private fun FloatingBottomBar(
    selectedIndex: Int,
    minimized: Boolean,
    showSettingsDot: Boolean,
    onSelect: (TopLevelDestination) -> Unit,
    onExpandFromPill: () -> Unit,
    onQuickCreateMode: (NoteMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabCount = TopLevelDestination.entries.size
    val activeDestination = TopLevelDestination.entries[selectedIndex.coerceIn(0, tabCount - 1)]

    var showHomeShortcutMenu by remember { mutableStateOf(false) }

    val animDuration = if (reduceMotion) 0 else 280
    val morphFraction by animateFloatAsState(
        targetValue = if (minimized) 1f else 0f,
        animationSpec = tween(durationMillis = animDuration, easing = LinkEaseOutQuart),
        label = "nav_morph_fraction"
    )
    val barHeight by animateDpAsState(
        targetValue = if (minimized) 52.dp else 60.dp,
        animationSpec = tween(durationMillis = animDuration, easing = LinkEaseOutQuart),
        label = "nav_bar_height"
    )

    // Sleek frosted glass top specular rim + bottom whisper border
    val rimBrush = remember(colors.isDark, colors.inkPrimary, colors.floatingBarBorder) {
        Brush.verticalGradient(
            colors = if (colors.isDark) {
                listOf(
                    colors.inkPrimary.copy(alpha = 0.16f),
                    colors.floatingBarBorder,
                    colors.floatingBarBorder.copy(alpha = 0.05f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.65f),
                    colors.floatingBarBorder,
                    colors.floatingBarBorder
                )
            }
        )
    }
    val barBorder = remember(rimBrush) { BorderStroke(0.9.dp, rimBrush) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val fullWidth = minOf(maxWidth, 420.dp)
        val compactWidth = 96.dp
        val animatedWidth by animateDpAsState(
            targetValue = if (minimized) compactWidth else fullWidth,
            animationSpec = tween(durationMillis = animDuration, easing = LinkEaseOutQuart),
            label = "nav_bar_width"
        )

        Surface(
            modifier = Modifier
                .width(animatedWidth)
                .height(barHeight)
                .graphicsLayer {
                    shadowElevation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        (14.dp - 2.dp * morphFraction).toPx()
                    } else {
                        10.dp.toPx()
                    }
                    shape = RoundedCornerShape(999.dp)
                    clip = false
                    ambientShadowColor = colors.glassEdgeShadow
                    spotShadowColor = colors.glassEdgeShadow
                },
            shape = RoundedCornerShape(999.dp),
            color = colors.floatingBarBackground.copy(
                alpha = (colors.floatingBarBackground.alpha + 0.06f * morphFraction).coerceAtMost(0.96f)
            ),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = barBorder
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Full 4-tab layout — folds & dissolves gracefully toward center when minimized
                if (morphFraction < 0.99f) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .graphicsLayer {
                                val expandAlpha = (1f - morphFraction * 1.45f).coerceIn(0f, 1f)
                                alpha = expandAlpha
                                scaleX = 1f - 0.14f * morphFraction
                                scaleY = 1f - 0.08f * morphFraction
                            }
                    ) {
                        val tabWidth = maxWidth / tabCount
                        val targetOffsetX = tabWidth * selectedIndex
                        val animatedOffsetX by animateDpAsState(
                            targetValue = targetOffsetX,
                            animationSpec = tween(
                                durationMillis = if (reduceMotion) 0 else 260,
                                easing = LinkEaseOutQuart
                            ),
                            label = "floating_bar_pill_offset"
                        )

                        // Gliding active capsule
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = with(density) { animatedOffsetX.roundToPx() },
                                        y = 0
                                    )
                                }
                                .width(tabWidth)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.accentContainer)
                        ) {
                            // Subtle lit accent dot/underline centered along the bottom edge of the capsule
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 3.dp)
                                    .width(14.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.accent.copy(alpha = 0.78f))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TopLevelDestination.entries.forEachIndexed { index, destination ->
                                val selected = index == selectedIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FloatingTabItem(
                                        destination = destination,
                                        selected = selected,
                                        showDot = showSettingsDot && destination == TopLevelDestination.SETTINGS,
                                        onClick = { onSelect(destination) },
                                        onLongClick = if (destination == TopLevelDestination.HOME) {
                                            {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                showHomeShortcutMenu = true
                                            }
                                        } else null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (destination == TopLevelDestination.HOME) {
                                        HomeShortcutMenu(
                                            expanded = showHomeShortcutMenu,
                                            onDismiss = { showHomeShortcutMenu = false },
                                            onSelectMode = { mode ->
                                                showHomeShortcutMenu = false
                                                onQuickCreateMode(mode)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact jewel-like Sanctuary Anchor Pill (shown as morph finishes)
                if (morphFraction > 0.15f) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onExpandFromPill)
                            .graphicsLayer {
                                val pillAlpha = ((morphFraction - 0.25f) / 0.75f).coerceIn(0f, 1f)
                                alpha = pillAlpha
                                val s = 0.88f + 0.12f * pillAlpha
                                scaleX = s
                                scaleY = s
                            }
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LivingNavIcon(
                            destination = activeDestination,
                            selected = true,
                            tint = colors.accentText,
                            contentDescription = "Expand navigation from ${activeDestination.label}"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(16.dp)
                                .background(colors.outlineSoft)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LinkIntegralMark(
                            color = colors.inkMuted.copy(alpha = 0.78f),
                            showBead = false,
                            strokeScale = 1.08f,
                            modifier = Modifier.size(width = 9.dp, height = 18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeShortcutMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelectMode: (NoteMode) -> Unit
) {
    val colors = LocalLinkColors.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = colors.surfaceElevated,
        border = BorderStroke(0.8.dp, colors.outlineSoft)
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    text = "New devotion",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = NoteMode.DEVOTION.icon(),
                    contentDescription = null,
                    tint = colors.accentText,
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = { onSelectMode(NoteMode.DEVOTION) }
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = "New sermon",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = NoteMode.SERMON.icon(),
                    contentDescription = null,
                    tint = colors.accentText,
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = { onSelectMode(NoteMode.SERMON) }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FloatingTabItem(
    destination: TopLevelDestination,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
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
            .clip(RoundedCornerShape(999.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            LivingNavIcon(
                destination = destination,
                selected = selected,
                tint = if (selected) colors.onAccentContainer else colors.inkMuted,
                contentDescription = destination.label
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
            color = if (selected) colors.onAccentContainer else colors.inkMuted,
            maxLines = 1
        )
    }
}
