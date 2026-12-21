package com.trcalled.linknotes.feature.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.VersePillChip

data class SmartContextItem(
    val kind: Kind,
    val text: String,
    val verse: DetectedVerse? = null
) {
    enum class Kind { VERSE, TAKEAWAY, OUTLINE_POINT }
}

/**
 * Keyboard-attached quick action strip + tappable Smart Context Suggestions.
 * Uses a calm 0.8dp hairline divider, bespoke 1.5dp stroke icons, and 44–48dp comfortable hit heights.
 */
@Composable
fun EditorQuickToolbar(
    contextItems: List<SmartContextItem>,
    onVerseChipTap: (DetectedVerse) -> Unit,
    onTakeawayTap: (String) -> Unit,
    onOutlinePointTap: (String) -> Unit,
    onInsertVerseClick: () -> Unit,
    onInsertTakeawayClick: () -> Unit,
    onInsertBulletClick: () -> Unit,
    onInsertNumberClick: () -> Unit,
    onAddPrayerClick: () -> Unit,
    onAttachImageClick: () -> Unit,
    onTidyUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.floatingBarBackground,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HairlineDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (contextItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        contextItems.forEach { item ->
                            when (item.kind) {
                                SmartContextItem.Kind.VERSE -> item.verse?.let { verse ->
                                    VersePillChip(
                                        text = verse.normalizedText,
                                        onClick = { onVerseChipTap(verse) }
                                    )
                                }
                                SmartContextItem.Kind.TAKEAWAY -> {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.accentContainer.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onTakeawayTap(item.text) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.BookmarkAdd,
                                                contentDescription = null,
                                                tint = colors.onAccentContainer,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = item.text.take(28),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.onAccentContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                SmartContextItem.Kind.OUTLINE_POINT -> {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.surfaceSubtle,
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onOutlinePointTap(item.text) }
                                    ) {
                                        Text(
                                            text = item.text.take(26),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.inkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolbarPill(LinkIcons.BibleStudy, "+ Verse", onInsertVerseClick)
                    ToolbarPill(Icons.Outlined.FormatQuote, ">> Takeaway", onInsertTakeawayClick)
                    ToolbarPill(Icons.Outlined.FormatListBulleted, "• Bullet", onInsertBulletClick)
                    ToolbarPill(LinkIcons.OutlineRules, "1. Point", onInsertNumberClick)
                    ToolbarPill(LinkIcons.NavPrayers, "+ Prayer", onAddPrayerClick)
                    ToolbarPill(Icons.Outlined.AddPhotoAlternate, "Photo", onAttachImageClick)
                    ToolbarPill(LinkIcons.TidyFormat, "Tidy", onTidyUpClick, highlight = true)
                }
            }
        }
    }
}

@Composable
private fun ToolbarPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    highlight: Boolean = false
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) colors.accentContainer else colors.surface.copy(alpha = 0.72f),
        border = BorderStroke(0.8.dp, if (highlight) colors.accent.copy(alpha = 0.35f) else colors.outlineSoft),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlight) colors.onAccentContainer else colors.inkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Medium,
                color = if (highlight) colors.onAccentContainer else colors.inkPrimary
            )
        }
    }
}
