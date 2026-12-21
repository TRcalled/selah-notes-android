package com.trcalled.linknotes.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.BuildConfig
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.theme.AccentColorResolver
import com.trcalled.linknotes.core.theme.AccentPreset
import com.trcalled.linknotes.core.theme.AppFontChoice
import com.trcalled.linknotes.core.theme.BlbTranslation
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.READING_MEASURE_MAX_WIDTH
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.RevealSpeed
import com.trcalled.linknotes.core.theme.SurfaceLook
import com.trcalled.linknotes.core.theme.TidinessStyle
import com.trcalled.linknotes.core.theme.toComposeFontFamily
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.IntegralChapterDivider
import com.trcalled.linknotes.core.ui.LinkWordmark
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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                .fillMaxSize()
                .consumeWindowInsets(contentPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item(key = "header", contentType = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Make L∫NK feel peaceful and easy on your eyes",
                        style = styles.subtleLabel,
                        color = colors.inkMuted
                    )
                }
            }

            // Chapter I: Appearance (Reading mode, Surface style, Accent color, Typography)
            item(key = "chapter_appearance", contentType = "chapter_kicker") {
                Text(
                    text = "Appearance",
                    style = styles.editorialKicker,
                    color = colors.accentText
                )
            }

            item(key = "reading_look", contentType = "section") {
                SettingsSection(
                    title = "Reading mode",
                    description = "Choose how bright the page feels and how surfaces rest on canvas"
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReadingMode.entries.forEach { mode ->
                            PaperSwatchPill(
                                mode = mode,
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
                        text = "Surface style",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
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

            item(key = "accent_color", contentType = "section") {
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))
                SettingsSection(
                    title = "Accent color",
                    description = "Soft, calm tones tuned to stay gentle and easy to read"
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccentPreset.entries.forEach { preset ->
                            val dotColor = if (preset == AccentPreset.CUSTOM) {
                                AccentColorResolver.resolve(preset, preferences.customHue, colors.resolvedMode, colors.background).accent
                            } else {
                                AccentColorResolver.resolve(preset, preset.hue, colors.resolvedMode, colors.background).accent
                            }
                            SelectablePill(
                                label = preset.label,
                                selected = preferences.accentPreset == preset,
                                swatchColor = dotColor,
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
                                    .size(20.dp)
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

            item(key = "fonts", contentType = "section") {
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))
                SettingsSection(
                    title = "Writing & Scripture fonts",
                    description = "All four open-source typefaces are bundled offline inside the app"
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
                                labelFontFamily = choice.toComposeFontFamily(),
                                onClick = { onUpdatePreferences { it.copy(noteFont = choice) } }
                            )
                        }
                    }
                    Text(
                        text = preferences.noteFont.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Scripture quotes",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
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
                                labelFontFamily = choice.toComposeFontFamily(),
                                onClick = { onUpdatePreferences { it.copy(scriptureFont = choice) } }
                            )
                        }
                    }
                }
            }

            item(key = "divider_writing", contentType = "divider") {
                IntegralChapterDivider(modifier = Modifier.padding(vertical = 4.dp))
            }

            // Chapter II: Writing & motion
            item(key = "chapter_writing", contentType = "chapter_kicker") {
                Text(
                    text = "Writing & motion",
                    style = styles.editorialKicker,
                    color = colors.accentText
                )
            }

            item(key = "motion", contentType = "section") {
                SettingsSection(
                    title = "Gentle reveal & motion",
                    description = "Soft word-by-word fade for reflection cards"
                ) {
                    SettingsToggleRow(
                        title = "Gentle reading reveal",
                        subtitle = "Tap any reflection card anytime to show the whole line at once",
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
                        title = "Reduce motion",
                        subtitle = "Turns off the opening flourish and keeps transitions extra still",
                        checked = preferences.reduceMotionOverride,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences { it.copy(reduceMotionOverride = enabled) }
                        }
                    )
                    TextButton(
                        onClick = onReplayBootAnimation,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = "Replay welcome flourish",
                            color = colors.accentText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item(key = "tidiness", contentType = "section") {
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))
                SettingsSection(
                    title = "Note tidiness style",
                    description = "Choose how structured your notes feel while you write live"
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
                        subtitle = "Remember preference for expanding metadata inside notes.",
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

            item(key = "bible_links", contentType = "section") {
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))
                SettingsSection(
                    title = "Bible translation",
                    description = "Used whenever you tap Open in BLB on any English or Tagalog verse"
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

            item(key = "profile", contentType = "section") {
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))
                SettingsProfileCard(
                    preferences = preferences,
                    onUpdatePreferences = onUpdatePreferences
                )
            }

            item(key = "divider_data", contentType = "divider") {
                IntegralChapterDivider(modifier = Modifier.padding(vertical = 4.dp))
            }

            // Chapter III: Data & updates
            item(key = "chapter_data", contentType = "chapter_kicker") {
                Text(
                    text = "Data & updates",
                    style = styles.editorialKicker,
                    color = colors.accentText
                )
            }

            item(key = "backup", contentType = "section") {
                SettingsBackupCard(repository = repository)
            }

            item(key = "updates", contentType = "section") {
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))
                SettingsUpdatesCard(
                    preferences = preferences,
                    onUpdatePreferences = onUpdatePreferences
                )
            }

            item(key = "divider_about", contentType = "divider") {
                IntegralChapterDivider(modifier = Modifier.padding(vertical = 4.dp))
            }

            // Chapter IV: About
            item(key = "about", contentType = "section") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinkWordmark(fontSize = 24.sp, showBead = true)
                    Text(
                        text = stringResource(id = R.string.app_tagline),
                        style = styles.scriptureQuote.copy(fontSize = 15.sp, lineHeight = 22.sp),
                        color = colors.inkSecondary
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}  ·  TRcalled/selah-notes-android",
                        style = styles.monoMeta,
                        color = colors.inkMuted
                    )
                    TextButton(
                        onClick = onReplayWalkthrough,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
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
}

@Composable
private fun SettingsSection(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    val colors = LocalLinkColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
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

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLinkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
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
private fun PaperSwatchPill(
    mode: ReadingMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.accentContainer else colors.surface.copy(alpha = 0.55f),
            border = BorderStroke(
                width = 0.8.dp,
                color = if (selected) colors.accent.copy(alpha = 0.48f) else colors.outlineSoft
            ),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val swatchModifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .border(0.8.dp, colors.outlineSoft, CircleShape)
            when (mode) {
                ReadingMode.FOLLOW_SYSTEM -> Row(modifier = swatchModifier) {
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(0xFFFAF7F2)))
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(0xFF0C101B)))
                }
                ReadingMode.WARM_PAPER -> Box(modifier = swatchModifier.background(Color(0xFFFAF7F2)))
                ReadingMode.NIGHT_VELLUM -> Box(modifier = swatchModifier.background(Color(0xFF0C101B)))
                ReadingMode.AMOLED -> Box(modifier = swatchModifier.background(Color(0xFF000000)))
            }
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colors.onAccentContainer else colors.inkSecondary
            )
        }
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    swatchColor: Color? = null,
    labelFontFamily: FontFamily? = null
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.accentContainer else colors.surface.copy(alpha = 0.55f),
            border = BorderStroke(
                width = 0.8.dp,
                color = if (selected) colors.accent.copy(alpha = 0.48f) else colors.outlineSoft
            ),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (swatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                )
            }
            Text(
                text = label,
                style = if (labelFontFamily != null) {
                    MaterialTheme.typography.labelLarge.copy(
                        fontFamily = labelFontFamily,
                        fontSize = 13.5.sp
                    )
                } else {
                    MaterialTheme.typography.labelLarge
                },
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colors.onAccentContainer else colors.inkSecondary
            )
        }
    }
}
