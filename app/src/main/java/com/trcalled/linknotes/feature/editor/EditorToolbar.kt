package com.trcalled.linknotes.feature.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.outlined.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichBlockType
import com.trcalled.linknotes.core.richtext.SpanStyleKind
import com.trcalled.linknotes.core.richtext.TypingStyleState
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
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
 * Progressive, beginner-friendly IME toolbar:
 * - Default calm 5-item primary bar: `Aa` (Format drawer), Checklist, + Verse, + Photo, Tidy.
 * - Expanding `Aa` smoothly reveals the full Google Docs formatting ribbon with active states.
 */
@Composable
fun EditorQuickToolbar(
    contextItems: List<SmartContextItem>,
    formatDrawerOpen: Boolean,
    activeBlockType: RichBlockType,
    activeStyles: TypingStyleState,
    canUndo: Boolean,
    canRedo: Boolean,
    onToggleFormatDrawer: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onToggleInlineStyle: (SpanStyleKind, HighlightTone?) -> Unit,
    onToggleBlockType: (RichBlockType) -> Unit,
    onIndentClick: () -> Unit,
    onOutdentClick: () -> Unit,
    onInsertDividerClick: () -> Unit,
    onVerseChipTap: (DetectedVerse) -> Unit,
    onTakeawayTap: (String) -> Unit,
    onOutlinePointTap: (String) -> Unit,
    onInsertVerseClick: () -> Unit,
    onAttachImageClick: () -> Unit,
    onTidyUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    var showHighlightPicker by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.floatingBarBackground,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HairlineDivider()

            // Expandable Google Docs formatting ribbon
            AnimatedVisibility(
                visible = formatDrawerOpen,
                enter = expandVertically(tween(200, easing = LinkEaseOutQuart)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(160, easing = LinkEaseOutQuart)) + fadeOut(tween(120))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Optional highlight tone swatch strip
                    AnimatedVisibility(
                        visible = showHighlightPicker,
                        enter = expandVertically(tween(160, easing = LinkEaseOutQuart)) + fadeIn(tween(120)),
                        exit = shrinkVertically(tween(130, easing = LinkEaseOutQuart)) + fadeOut(tween(100))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Highlight",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkMuted
                            )
                            Surface(
                                shape = CircleShape,
                                color = colors.surfaceSubtle,
                                border = BorderStroke(
                                    1.dp,
                                    if (activeStyles.highlight == null) colors.accent else colors.outlineSoft
                                ),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onToggleInlineStyle(SpanStyleKind.HIGHLIGHT, null)
                                        showHighlightPicker = false
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "×",
                                        color = colors.inkMuted,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                            HighlightTone.entries.forEach { tone ->
                                val selected = activeStyles.highlight == tone
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(tone.resolveSwatchColor(colors.isDark))
                                        .clickable {
                                            onToggleInlineStyle(SpanStyleKind.HIGHLIGHT, tone)
                                            showHighlightPicker = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(colors.inkPrimary)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RibbonIconButton(
                            icon = Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = "Undo",
                            enabled = canUndo,
                            active = false,
                            onClick = onUndoClick
                        )
                        RibbonIconButton(
                            icon = Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = "Redo",
                            enabled = canRedo,
                            active = false,
                            onClick = onRedoClick
                        )

                        RibbonDivider()

                        RibbonTextButton(
                            label = "B",
                            active = activeStyles.bold,
                            fontWeight = FontWeight.Bold,
                            onClick = { onToggleInlineStyle(SpanStyleKind.BOLD, null) }
                        )
                        RibbonTextButton(
                            label = "I",
                            active = activeStyles.italic,
                            fontStyle = FontStyle.Italic,
                            fontSerif = true,
                            onClick = { onToggleInlineStyle(SpanStyleKind.ITALIC, null) }
                        )
                        RibbonTextButton(
                            label = "U",
                            active = activeStyles.underline,
                            textDecoration = TextDecoration.Underline,
                            onClick = { onToggleInlineStyle(SpanStyleKind.UNDERLINE, null) }
                        )
                        RibbonTextButton(
                            label = "S",
                            active = activeStyles.strikethrough,
                            textDecoration = TextDecoration.LineThrough,
                            onClick = { onToggleInlineStyle(SpanStyleKind.STRIKETHROUGH, null) }
                        )

                        // Highlight swatch toggle button
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (activeStyles.highlight != null || showHighlightPicker) {
                                colors.accentContainer
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showHighlightPicker = !showHighlightPicker }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(
                                            activeStyles.highlight?.resolveSwatchColor(colors.isDark)
                                                ?: HighlightTone.WARM_AMBER.resolveSwatchColor(colors.isDark)
                                        )
                                )
                            }
                        }

                        RibbonDivider()

                        RibbonTextButton(
                            label = "H1",
                            active = activeBlockType == RichBlockType.HEADING_1,
                            fontSerif = true,
                            fontWeight = FontWeight.SemiBold,
                            onClick = { onToggleBlockType(RichBlockType.HEADING_1) }
                        )
                        RibbonTextButton(
                            label = "H2",
                            active = activeBlockType == RichBlockType.HEADING_2,
                            fontSerif = true,
                            fontWeight = FontWeight.Medium,
                            onClick = { onToggleBlockType(RichBlockType.HEADING_2) }
                        )
                        RibbonIconButton(
                            icon = Icons.Outlined.FormatListBulleted,
                            contentDescription = "Bullet list",
                            enabled = true,
                            active = activeBlockType == RichBlockType.BULLET,
                            onClick = { onToggleBlockType(RichBlockType.BULLET) }
                        )
                        RibbonIconButton(
                            icon = LinkIcons.OutlineRules,
                            contentDescription = "Numbered list",
                            enabled = true,
                            active = activeBlockType == RichBlockType.NUMBERED,
                            onClick = { onToggleBlockType(RichBlockType.NUMBERED) }
                        )
                        RibbonIconButton(
                            icon = Icons.Outlined.FormatQuote,
                            contentDescription = "Takeaway callout",
                            enabled = true,
                            active = activeBlockType == RichBlockType.CALLOUT,
                            onClick = { onToggleBlockType(RichBlockType.CALLOUT) }
                        )
                        RibbonTextButton(
                            label = "∫",
                            active = false,
                            fontSerif = true,
                            onClick = onInsertDividerClick
                        )

                        RibbonDivider()

                        RibbonIconButton(
                            icon = Icons.AutoMirrored.Outlined.FormatIndentDecrease,
                            contentDescription = "Outdent",
                            enabled = true,
                            active = false,
                            onClick = onOutdentClick
                        )
                        RibbonIconButton(
                            icon = Icons.AutoMirrored.Outlined.FormatIndentIncrease,
                            contentDescription = "Indent",
                            enabled = true,
                            active = false,
                            onClick = onIndentClick
                        )
                    }
                    HairlineDivider(alpha = 0.7f)
                }
            }

            // Quiet context suggestion chips (detected verses & takeaways)
            if (contextItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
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
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onTakeawayTap(item.text) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOutlinePointTap(item.text) }
                                ) {
                                    Text(
                                        text = item.text.take(26),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Calm 5-item primary IME bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryAaButton(
                    active = formatDrawerOpen || activeStyles.hasAnyActive(),
                    onClick = onToggleFormatDrawer,
                    modifier = Modifier.weight(1f)
                )
                PrimaryBarItem(
                    icon = Icons.Outlined.CheckBox,
                    label = "List",
                    active = activeBlockType == RichBlockType.CHECKBOX,
                    onClick = { onToggleBlockType(RichBlockType.CHECKBOX) },
                    modifier = Modifier.weight(1f)
                )
                PrimaryBarItem(
                    icon = LinkIcons.BibleStudy,
                    label = "Verse",
                    active = false,
                    onClick = onInsertVerseClick,
                    modifier = Modifier.weight(1f)
                )
                PrimaryBarItem(
                    icon = Icons.Outlined.AddPhotoAlternate,
                    label = "Photo",
                    active = false,
                    onClick = onAttachImageClick,
                    modifier = Modifier.weight(1f)
                )
                PrimaryBarItem(
                    icon = LinkIcons.TidyFormat,
                    label = "Tidy",
                    active = false,
                    emphasize = true,
                    onClick = onTidyUpClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PrimaryAaButton(
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) colors.accentContainer else Color.Transparent,
        border = if (active) BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.4f)) else null,
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Aa",
                fontFamily = NewsreaderFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                lineHeight = 18.sp,
                color = if (active) colors.onAccentContainer else colors.inkPrimary
            )
            Text(
                text = "Format",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = if (active) colors.onAccentContainer else colors.inkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PrimaryBarItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false
) {
    val colors = LocalLinkColors.current
    val tint = when {
        active -> colors.onAccentContainer
        emphasize -> colors.accentText
        else -> colors.inkSecondary
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) colors.accentContainer else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                fontWeight = if (active || emphasize) FontWeight.SemiBold else FontWeight.Normal,
                color = if (active) colors.onAccentContainer else if (emphasize) colors.accentText else colors.inkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RibbonIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    val tint = when {
        !enabled -> colors.inkMuted.copy(alpha = 0.35f)
        active -> colors.onAccentContainer
        else -> colors.inkPrimary
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) colors.accentContainer else Color.Transparent,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun RibbonTextButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    fontWeight: FontWeight = FontWeight.Medium,
    fontStyle: FontStyle = FontStyle.Normal,
    fontSerif: Boolean = false,
    textDecoration: TextDecoration? = null
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) colors.accentContainer else Color.Transparent,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = if (fontSerif) NewsreaderFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                fontSize = if (label.length > 1) 14.sp else 16.sp,
                textDecoration = textDecoration,
                color = if (active) colors.onAccentContainer else colors.inkPrimary
            )
        }
    }
}

@Composable
private fun RibbonDivider() {
    val colors = LocalLinkColors.current
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .width(1.dp)
            .height(20.dp)
            .background(colors.outlineSoft)
    )
}
