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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trcalled.linknotes.core.theme.LinkNotesTheme
import com.trcalled.linknotes.feature.boot.BootSplashOverlay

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
    val notes by remember(repository) { repository.observeAllNotes() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val prayers by remember(repository) { repository.observeAllPrayers() }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val activeStreak = remember(preferences.devotionStreakCount, preferences.lastDevotionDateIso) {
        prefsRepo.activeStreak(preferences)
    }

    var showBootSplash by rememberSaveable { mutableStateOf(true) }
    val themeSettings = remember(preferences) { preferences.toThemeSettings() }
    val effectiveReduceMotion = systemReduceMotion || preferences.reduceMotionOverride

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
                repository = repository,
                onToggleDimSanctuary = { prefsRepo.toggleDimSanctuary() },
                onUpdatePreferences = { transform -> prefsRepo.update(transform) },
                onApplyTidinessStyle = { style -> prefsRepo.applyTidinessPreset(style) },
                onReplayBootAnimation = { showBootSplash = true }
            )

            if (showBootSplash) {
                BootSplashOverlay(
                    onFinished = { showBootSplash = false }
                )
            }
        }
    }
}
