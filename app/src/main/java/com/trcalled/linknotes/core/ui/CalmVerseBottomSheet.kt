package com.trcalled.linknotes.core.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.BlbUrlMapper
import com.trcalled.linknotes.core.bible.BsbOfflineVerseBank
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
    onInsertText: ((String) -> Unit)? = null,
    onPinKeyVerse: ((String) -> Unit)? = null,
    onSaveToReflect: ((String) -> Unit)? = null,
    onAddToPrayers: ((String) -> Unit)? = null
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val offlineVerse = remember(verse.canonicalDisplay) {
        BsbOfflineVerseBank.findByReference(verse.canonicalDisplay)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        contentColor = colors.inkPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${if (verse.isTagalog) "Tagalog" else "English"} · BLB ${preferredTranslation.label}",
                style = styles.editorialKicker,
                color = colors.inkMuted
            )

            Text(
                text = verse.normalizedText,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            if (offlineVerse != null) {
                Text(
                    text = "“${offlineVerse.text}”",
                    style = styles.scriptureQuote.copy(fontStyle = FontStyle.Italic),
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "BSB (Public Domain CC0)",
                    style = styles.subtleLabel,
                    color = colors.inkMuted
                )
            } else {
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

            Spacer(modifier = Modifier.height(6.dp))

            // Primary Open in BLB action
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .tactileScaleClick {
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
                        modifier = Modifier.size(18.dp)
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

            Spacer(modifier = Modifier.height(4.dp))

            // Flat hairline-divided action rows (no nested boxed cards or icon squares)
            Column(modifier = Modifier.fillMaxWidth()) {
                if (onInsertText != null) {
                    val snippet = if (offlineVerse != null) {
                        "“${offlineVerse.text}” — ${offlineVerse.reference} (BSB)"
                    } else {
                        "${verse.normalizedText} "
                    }
                    VerseActionRow(
                        icon = Icons.Outlined.PostAdd,
                        title = if (offlineVerse != null) "Insert verse quote" else "Insert reference",
                        subtitle = if (offlineVerse != null) "Add the full BSB text right into your note" else verse.normalizedText,
                        onClick = {
                            onInsertText(snippet)
                            onDismiss()
                        }
                    )
                    HairlineDivider()
                }

                if (onPinKeyVerse != null) {
                    VerseActionRow(
                        icon = Icons.Outlined.PushPin,
                        title = "Pin as key verse",
                        subtitle = "Highlight this reference at the top of your note",
                        onClick = {
                            onPinKeyVerse(verse.normalizedText)
                            onDismiss()
                        }
                    )
                    HairlineDivider()
                }

                if (onSaveToReflect != null) {
                    VerseActionRow(
                        icon = Icons.Outlined.BookmarkAdd,
                        title = "Save to A quiet pause",
                        subtitle = "Let this verse gently return on your Home screen",
                        onClick = {
                            onSaveToReflect(verse.normalizedText)
                            onDismiss()
                        }
                    )
                    HairlineDivider()
                }

                VerseActionRow(
                    icon = Icons.Outlined.ContentCopy,
                    title = "Copy reference",
                    subtitle = verse.normalizedText,
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Verse Reference", verse.normalizedText))
                        Toast.makeText(context, "Copied ${verse.normalizedText}", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                )

                if (onAddToPrayers != null) {
                    HairlineDivider()
                    VerseActionRow(
                        icon = LinkIcons.NavPrayers,
                        title = "Add to prayers",
                        subtitle = "Turn this passage into a prayer item",
                        onClick = {
                            onAddToPrayers(verse.normalizedText)
                            onDismiss()
                        }
                    )
                }
            }

            Text(
                text = "“${verse.normalizedText}” — offline Bible reading arrives in a future update.",
                style = styles.subtleLabel,
                color = colors.inkMuted,
                modifier = Modifier.padding(top = 6.dp)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accentText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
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
