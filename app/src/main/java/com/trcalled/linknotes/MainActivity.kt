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
import com.trcalled.linknotes.core.theme.LinkNotesTheme
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.ThemeSettings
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

    var themeSettings by remember { mutableStateOf(ThemeSettings()) }
    var preAmoledMode by remember { mutableStateOf(ReadingMode.FOLLOW_SYSTEM) }
    var showBootSplash by rememberSaveable { mutableStateOf(true) }

    val effectiveReduceMotion = systemReduceMotion || themeSettings.reduceMotionOverride

    LinkNotesTheme(
        settings = themeSettings,
        reduceMotion = effectiveReduceMotion
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LinkNotesShell(
                themeSettings = themeSettings,
                onToggleAmoled = {
                    if (themeSettings.readingMode == ReadingMode.AMOLED) {
                        themeSettings = themeSettings.copy(readingMode = preAmoledMode)
                    } else {
                        preAmoledMode = themeSettings.readingMode
                        themeSettings = themeSettings.copy(readingMode = ReadingMode.AMOLED)
                    }
                },
                onUpdateReadingMode = { mode ->
                    if (mode != ReadingMode.AMOLED) {
                        preAmoledMode = mode
                    }
                    themeSettings = themeSettings.copy(readingMode = mode)
                },
                onSelectAccentPreset = { preset ->
                    themeSettings = themeSettings.copy(accentPreset = preset)
                },
                onUpdateCustomHue = { hue ->
                    themeSettings = themeSettings.copy(
                        accentPreset = com.trcalled.linknotes.core.theme.AccentPreset.CUSTOM,
                        customHue = hue
                    )
                },
                onSelectNoteFont = { font ->
                    themeSettings = themeSettings.copy(noteFont = font)
                },
                onToggleReduceMotion = { enabled ->
                    themeSettings = themeSettings.copy(reduceMotionOverride = enabled)
                },
                onReplayBootAnimation = {
                    showBootSplash = true
                }
            )

            if (showBootSplash) {
                BootSplashOverlay(
                    onFinished = { showBootSplash = false }
                )
            }
        }
    }
}
