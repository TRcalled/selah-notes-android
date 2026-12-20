package com.trcalled.linknotes.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.BuildConfig
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.theme.AccentPreset
import com.trcalled.linknotes.core.theme.AppFontChoice
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.ThemeSettings
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    themeSettings: ThemeSettings,
    onUpdateReadingMode: (ReadingMode) -> Unit,
    onSelectAccentPreset: (AccentPreset) -> Unit,
    onUpdateCustomHue: (Float) -> Unit,
    onSelectNoteFont: (AppFontChoice) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onReplayBootAnimation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "title", contentType = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Reading modes, contrast-safe hues & typography",
                    style = styles.subtleLabel,
                    color = colors.inkMuted
                )
            }
        }

        item(key = "reading_mode", contentType = "card") {
            SettingsCard(title = "Reading Mode") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReadingMode.entries.forEach { mode ->
                        val selected = themeSettings.readingMode == mode
                        SelectablePill(
                            label = mode.label,
                            selected = selected,
                            onClick = { onUpdateReadingMode(mode) }
                        )
                    }
                }
            }
        }

        item(key = "accent_color", contentType = "card") {
            SettingsCard(title = "Calm Accent Color") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val selected = themeSettings.accentPreset == preset
                        SelectablePill(
                            label = preset.label,
                            selected = selected,
                            onClick = { onSelectAccentPreset(preset) }
                        )
                    }
                }

                if (themeSettings.accentPreset == AccentPreset.CUSTOM) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Custom Hue (${themeSettings.customHue.roundToInt()}°)",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colors.accent)
                        )
                    }
                    Slider(
                        value = themeSettings.customHue,
                        onValueChange = onUpdateCustomHue,
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accent,
                            activeTrackColor = colors.accent
                        )
                    )
                    Text(
                        text = "Luminance & saturation are automatically clamped for readable contrast.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted
                    )
                }
            }
        }

        item(key = "fonts", contentType = "card") {
            SettingsCard(title = "Note Body Font") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFontChoice.entries.forEach { choice ->
                        SelectablePill(
                            label = choice.label,
                            selected = themeSettings.noteFont == choice,
                            onClick = { onSelectNoteFont(choice) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = themeSettings.noteFont.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }
        }

        item(key = "motion", contentType = "card") {
            SettingsCard(title = "Motion & Cold Launch") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reduce Motion",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Skips boot flourish and simplifies animations",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkMuted
                        )
                    }
                    Switch(
                        checked = themeSettings.reduceMotionOverride,
                        onCheckedChange = onToggleReduceMotion
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onReplayBootAnimation) {
                    Text(
                        text = "Preview Cold-Boot Flourish",
                        color = colors.accentText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item(key = "about", contentType = "card") {
            SettingsCard(title = "About") {
                Text(
                    text = "${stringResource(id = R.string.app_name)} — ${stringResource(id = R.string.app_tagline)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} · TRcalled/selah-notes-android",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.outlineSoft)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = LocalLinkTextStyles.current.cardTitle,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.accentContainer else colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colors.accent else colors.outlineSoft
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colors.onAccentContainer else colors.inkSecondary,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}
