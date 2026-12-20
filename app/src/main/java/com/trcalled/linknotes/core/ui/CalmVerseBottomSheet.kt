package com.trcalled.linknotes.core.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.BlbUrlMapper
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.theme.BlbTranslation
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalmVerseBottomSheet(
    verse: DetectedVerse,
    preferredTranslation: BlbTranslation,
    onDismiss: () -> Unit,
    onPinKeyVerse: ((String) -> Unit)? = null,
    onSaveToReflect: ((String) -> Unit)? = null,
    onAddToPrayers: ((String) -> Unit)? = null
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        contentColor = colors.inkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.accentContainer
                ) {
                    Text(
                        text = if (verse.isTagalog) "Tagalog" else "English",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onAccentContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceSubtle
                ) {
                    Text(
                        text = "BLB · ${preferredTranslation.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = verse.normalizedText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = if (verse.isTagalog && !verse.normalizedText.startsWith(verse.book.canonicalEnglish, ignoreCase = true)) {
                        "Also known as ${verse.canonicalDisplay} · ready to read or save"
                    } else {
                        "Open to read the passage, pin it, or lift it up in prayer"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Primary Open in BLB action
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        val opened = BlbUrlMapper.openInBlb(context, verse, preferredTranslation)
                        if (!opened) {
                            Toast.makeText(
                                context,
                                "Couldn't find a browser or Blue Letter Bible app to open this verse.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        onDismiss()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = colors.onAccent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Open in Blue Letter Bible (${preferredTranslation.label})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onAccent
                    )
                }
            }

            if (onPinKeyVerse != null) {
                VerseActionRow(
                    icon = Icons.Outlined.PushPin,
                    title = "Pin as Key Verse",
                    subtitle = "Highlight this reference at the top of your note",
                    onClick = {
                        onPinKeyVerse(verse.normalizedText)
                        onDismiss()
                    }
                )
            }

            if (onSaveToReflect != null) {
                VerseActionRow(
                    icon = Icons.Outlined.BookmarkAdd,
                    title = "Save to Remember & Reflect",
                    subtitle = "Let this verse gently return on your Home screen",
                    onClick = {
                        onSaveToReflect(verse.normalizedText)
                        onDismiss()
                    }
                )
            }

            VerseActionRow(
                icon = Icons.Outlined.ContentCopy,
                title = "Copy Reference",
                subtitle = verse.normalizedText,
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Verse Reference", verse.normalizedText))
                    Toast.makeText(context, "Copied ${verse.normalizedText}", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
            )

            if (onAddToPrayers != null) {
                VerseActionRow(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "Add to Prayers",
                    subtitle = "Turn this passage into a prayer item",
                    onClick = {
                        onAddToPrayers(verse.normalizedText)
                        onDismiss()
                    }
                )
            }

            Text(
                text = "“${verse.normalizedText}” — offline Bible reading arrives in a future update.",
                style = styles.subtleLabel,
                color = colors.inkMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun VerseActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineSoft),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colors.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onAccentContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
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
        }
    }
}
