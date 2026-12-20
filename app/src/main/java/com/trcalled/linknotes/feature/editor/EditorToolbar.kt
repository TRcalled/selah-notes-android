package com.trcalled.linknotes.feature.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.MenuBook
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
        border = BorderStroke(1.dp, colors.floatingBarBorder),
        shadowElevation = 6.dp
    ) {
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
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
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
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.accentContainer.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onTakeawayTap(item.text) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.BookmarkAdd,
                                            contentDescription = null,
                                            tint = colors.onAccentContainer,
                                            modifier = Modifier.size(13.dp)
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
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.surfaceSubtle,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOutlinePointTap(item.text) }
                                ) {
                                    Text(
                                        text = item.text.take(26),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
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
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolbarPill(Icons.Outlined.MenuBook, "+ Verse", onInsertVerseClick)
                ToolbarPill(Icons.Outlined.FormatQuote, ">> Takeaway", onInsertTakeawayClick)
                ToolbarPill(Icons.Outlined.FormatListBulleted, "• Bullet", onInsertBulletClick)
                ToolbarPill(Icons.Outlined.FormatListNumbered, "1. Point", onInsertNumberClick)
                ToolbarPill(Icons.Outlined.FavoriteBorder, "+ Prayer", onAddPrayerClick)
                ToolbarPill(Icons.Outlined.AddPhotoAlternate, "Photo", onAttachImageClick)
                ToolbarPill(Icons.Outlined.AutoFixHigh, "Tidy Up", onTidyUpClick, highlight = true)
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
        color = if (highlight) colors.accentContainer else colors.surface,
        border = BorderStroke(1.dp, if (highlight) colors.accent.copy(alpha = 0.45f) else colors.outlineSoft),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlight) colors.onAccentContainer else colors.inkSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Medium,
                color = if (highlight) colors.onAccentContainer else colors.inkPrimary
            )
        }
    }
}
