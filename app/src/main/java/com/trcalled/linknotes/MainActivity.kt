package com.trcalled.linknotes

import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trcalled.linknotes.core.theme.LinkNotesTheme
import com.trcalled.linknotes.core.updates.GitHubUpdateChecker
import com.trcalled.linknotes.core.updates.UpdateCheckResult
import com.trcalled.linknotes.feature.boot.BootSplashOverlay
import com.trcalled.linknotes.feature.onboarding.OnboardingWalkthroughOverlay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            LinkNotesRoot()
        }
    }
}

@Composable
private fun LinkNotesRoot() {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as LinkNotesApp }
    val repository = app.repository
    val prefsRepo = app.preferencesRepository
    val randomVerseRepo = app.randomVerseRepository

    val systemReduceMotion = remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }

    val preferences by prefsRepo.preferences.collectAsStateWithLifecycle()
    val notesState by remember(repository) { repository.observeAllNotes() }
        .collectAsStateWithLifecycle(initialValue = null)
    val prayersState by remember(repository) { repository.observeAllPrayers() }
        .collectAsStateWithLifecycle(initialValue = null)
    val isInitialLoading = notesState == null || prayersState == null
    val notes = notesState.orEmpty()
    val prayers = prayersState.orEmpty()

    val activeStreak = remember(preferences.devotionStreakCount, preferences.lastDevotionDateIso) {
        prefsRepo.activeStreak(preferences)
    }

    var showBootSplash by rememberSaveable { mutableStateOf(true) }
    var forceShowWalkthrough by rememberSaveable { mutableStateOf(false) }

    // Opt-in Wi-Fi daily update check (never runs unless enabled in Settings)
    LaunchedEffect(preferences.updateCheckEnabled) {
        if (!preferences.updateCheckEnabled) return@LaunchedEffect
        val result = GitHubUpdateChecker.checkForUpdates(
            context = context,
            lastCheckEpochMs = preferences.lastUpdateCheckEpochMs,
            forceManual = false
        )
        if (result is UpdateCheckResult.UpdateAvailable) {
            val now = System.currentTimeMillis()
            prefsRepo.update {
                it.copy(
                    lastUpdateCheckEpochMs = now,
                    latestAvailableVersion = result.version,
                    latestReleaseNotes = result.notes,
                    latestReleaseUrl = result.releaseUrl,
                    latestApkUrl = result.apkUrl
                )
            }
        } else if (result is UpdateCheckResult.UpToDate) {
            prefsRepo.update { it.copy(lastUpdateCheckEpochMs = System.currentTimeMillis()) }
        }
    }

    val themeSettings = remember(preferences) { preferences.toThemeSettings() }
    val effectiveReduceMotion = systemReduceMotion || preferences.reduceMotionOverride
    val shouldShowOnboarding = !showBootSplash && (!preferences.onboardingCompleted || forceShowWalkthrough)

    LinkNotesTheme(
        settings = themeSettings,
        reduceMotion = effectiveReduceMotion
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LinkNotesShell(
                preferences = preferences,
                activeStreakDays = activeStreak,
                notes = notes,
                prayers = prayers,
                isInitialLoading = isInitialLoading,
                repository = repository,
                randomVerseRepository = randomVerseRepo,
                onUpdatePreferences = { transform -> prefsRepo.update(transform) },
                onApplyTidinessStyle = { style -> prefsRepo.applyTidinessPreset(style) },
                onReplayBootAnimation = { showBootSplash = true },
                onReplayWalkthrough = { forceShowWalkthrough = true }
            )

            if (shouldShowOnboarding) {
                OnboardingWalkthroughOverlay(
                    onToggleDimSanctuary = { prefsRepo.toggleDimSanctuary() },
                    onFinish = {
                        forceShowWalkthrough = false
                        prefsRepo.update { it.copy(onboardingCompleted = true) }
                    }
                )
            }

            if (showBootSplash) {
                BootSplashOverlay(
                    onFinished = { showBootSplash = false }
                )
            }
        }
    }
}
