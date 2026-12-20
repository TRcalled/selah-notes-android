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
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.theme.AccentPreset
import com.trcalled.linknotes.core.theme.AppFontChoice
import com.trcalled.linknotes.core.theme.BlbTranslation
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.RevealSpeed
import com.trcalled.linknotes.core.theme.SurfaceLook
import com.trcalled.linknotes.core.theme.TidinessStyle
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    preferences: AppPreferences,
    repository: LinkNotesRepository,
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit,
    onApplyTidinessStyle: (TidinessStyle) -> Unit,
    onReplayBootAnimation: () -> Unit,
    onReplayWalkthrough: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 26.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header", contentType = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Make L∫NK feel peaceful and easy on your eyes",
                    style = styles.subtleLabel,
                    color = colors.inkMuted
                )
            }
        }

        // Reading Look + Surface Look (Soft Paper vs Liquid Glass)
        item(key = "reading_look", contentType = "card") {
            SettingsCard(
                title = "Reading Look",
                description = "Choose how bright the page feels and how cards sit on screen."
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReadingMode.entries.forEach { mode ->
                        SelectablePill(
                            label = mode.label,
                            selected = preferences.readingMode == mode,
                            onClick = {
                                onUpdatePreferences { current ->
                                    current.copy(
                                        readingMode = mode,
                                        preDimMode = if (mode != ReadingMode.AMOLED) mode else current.preDimMode
                                    )
                                }
                            }
                        )
                    }
                }
                Text(
                    text = preferences.readingMode.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Surface Look",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SurfaceLook.entries.forEach { look ->
                        SelectablePill(
                            label = look.label,
                            selected = preferences.surfaceLook == look,
                            onClick = {
                                onUpdatePreferences { it.copy(surfaceLook = look) }
                            }
                        )
                    }
                }
                Text(
                    text = preferences.surfaceLook.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }
        }

        // Accent Color
        item(key = "accent_color", contentType = "card") {
            SettingsCard(
                title = "Accent Color",
                description = "Soft, calm tones tuned to stay gentle and easy to read."
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentPreset.entries.forEach { preset ->
                        SelectablePill(
                            label = preset.label,
                            selected = preferences.accentPreset == preset,
                            onClick = {
                                onUpdatePreferences { it.copy(accentPreset = preset) }
                            }
                        )
                    }
                }

                if (preferences.accentPreset == AccentPreset.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Color Shade (${preferences.customHue.roundToInt()}°)",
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
                        value = preferences.customHue,
                        onValueChange = { hue ->
                            onUpdatePreferences {
                                it.copy(accentPreset = AccentPreset.CUSTOM, customHue = hue)
                            }
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accent,
                            activeTrackColor = colors.accent
                        )
                    )
                    Text(
                        text = "Colors gently soften automatically so words always stay readable.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted
                    )
                }
            }
        }

        // Typography
        item(key = "fonts", contentType = "card") {
            SettingsCard(
                title = "Writing & Scripture Fonts",
                description = "Pick the lettering style that feels most comfortable to read."
            ) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFontChoice.entries.forEach { choice ->
                        SelectablePill(
                            label = choice.label,
                            selected = preferences.noteFont == choice,
                            onClick = { onUpdatePreferences { it.copy(noteFont = choice) } }
                        )
                    }
                }
                Text(
                    text = preferences.noteFont.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Scripture Quotes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFontChoice.entries.forEach { choice ->
                        SelectablePill(
                            label = choice.label,
                            selected = preferences.scriptureFont == choice,
                            onClick = { onUpdatePreferences { it.copy(scriptureFont = choice) } }
                        )
                    }
                }
            }
        }

        // Gentle Reading Reveal & Motion
        item(key = "motion", contentType = "card") {
            SettingsCard(
                title = "Gentle Reading Reveal & Motion",
                description = "Soft word-by-word fade for Remember & Reflect cards."
            ) {
                SettingsToggleRow(
                    title = "Gentle Reading Reveal",
                    subtitle = "Tap any reflection card anytime to show the whole line at once.",
                    checked = preferences.gentleRevealEnabled,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences { it.copy(gentleRevealEnabled = enabled) }
                    }
                )
                if (preferences.gentleRevealEnabled) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RevealSpeed.entries.forEach { speed ->
                            SelectablePill(
                                label = speed.label,
                                selected = preferences.revealSpeed == speed,
                                onClick = { onUpdatePreferences { it.copy(revealSpeed = speed) } }
                            )
                        }
                    }
                }
                SettingsToggleRow(
                    title = "Reduce Motion",
                    subtitle = "Turns off the opening flourish and keeps transitions extra still.",
                    checked = preferences.reduceMotionOverride,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences { it.copy(reduceMotionOverride = enabled) }
                    }
                )
                TextButton(onClick = onReplayBootAnimation) {
                    Text(
                        text = "Replay welcome flourish",
                        color = colors.accentText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Note Tidiness Style
        item(key = "tidiness", contentType = "card") {
            SettingsCard(
                title = "Note Tidiness Style",
                description = "Choose how structured your notes feel while you write live."
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TidinessStyle.entries.forEach { style ->
                        SelectablePill(
                            label = style.label,
                            selected = preferences.tidinessStyle == style,
                            onClick = { onApplyTidinessStyle(style) }
                        )
                    }
                }
                Text(
                    text = preferences.tidinessStyle.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )

                SettingsToggleRow(
                    title = "Show note details open",
                    subtitle = "Start new notes with speaker, passage, and tags visible.",
                    checked = preferences.showMetadataByDefault,
                    onCheckedChange = { on -> onUpdatePreferences { it.copy(showMetadataByDefault = on) } }
                )
                SettingsToggleRow(
                    title = "Keep bullets neat while typing",
                    subtitle = "Continues bullets and numbers automatically on each new line.",
                    checked = preferences.autoFormatLive,
                    onCheckedChange = { on -> onUpdatePreferences { it.copy(autoFormatLive = on) } }
                )
                SettingsToggleRow(
                    title = "Clean shorthand verses",
                    subtitle = "Turns \"jn 3 16\" into \"John 3:16\" and \"awit 23 1\" into \"Awit 23:1\".",
                    checked = preferences.autoNormalizeRefs,
                    onCheckedChange = { on -> onUpdatePreferences { it.copy(autoNormalizeRefs = on) } }
                )
                SettingsToggleRow(
                    title = "Tidy >> takeaways",
                    subtitle = "Formats takeaway lines cleanly when you tap Tidy Up.",
                    checked = preferences.autoCallouts,
                    onCheckedChange = { on -> onUpdatePreferences { it.copy(autoCallouts = on) } }
                )
            }
        }

        // Bible / Blue Letter Bible Translation
        item(key = "bible_links", contentType = "card") {
            SettingsCard(
                title = "Blue Letter Bible Translation",
                description = "Used whenever you tap Open in BLB on any English or Tagalog verse."
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BlbTranslation.entries.forEach { translation ->
                        SelectablePill(
                            label = translation.label,
                            selected = preferences.preferredBlbTranslation == translation,
                            onClick = {
                                onUpdatePreferences { it.copy(preferredBlbTranslation = translation) }
                            }
                        )
                    }
                }
            }
        }

        // My Profile & Mentor / Accountability Partner
        item(key = "profile", contentType = "card") {
            SettingsProfileCard(
                preferences = preferences,
                onUpdatePreferences = onUpdatePreferences
            )
        }

        // Dual SAF Backup & Restore
        item(key = "backup", contentType = "card") {
            SettingsBackupCard(repository = repository)
        }

        // GitHub Releases Update Checker
        item(key = "updates", contentType = "card") {
            SettingsUpdatesCard(
                preferences = preferences,
                onUpdatePreferences = onUpdatePreferences
            )
        }

        // About
        item(key = "about", contentType = "card") {
            SettingsCard(
                title = "About L∫NK",
                description = "100% offline-first notes built to keep you focused in church."
            ) {
                Text(
                    text = "${stringResource(id = R.string.app_name)} — ${stringResource(id = R.string.app_tagline)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} · TRcalled/selah-notes-android",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
                TextButton(onClick = onReplayWalkthrough) {
                    Text(
                        text = "Replay welcome walkthrough",
                        color = colors.accentText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    val colors = LocalLinkColors.current
    LinkSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = LocalLinkTextStyles.current.cardTitle,
                    color = colors.inkPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLinkColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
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
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) colors.onAccentContainer else colors.inkSecondary,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}
