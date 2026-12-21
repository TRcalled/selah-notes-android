package com.trcalled.linknotes.feature.prayers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus
import com.trcalled.linknotes.core.theme.LocalLinkColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerEditorBottomSheet(
    existing: PrayerEntity? = null,
    initialNoteId: Long? = null,
    initialVerseRef: String = "",
    initialTitle: String = "",
    availableNotes: List<NoteEntity> = emptyList(),
    onSave: (PrayerEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = LocalLinkColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existing, initialTitle) { mutableStateOf(existing?.title ?: initialTitle) }
    var details by remember(existing) { mutableStateOf(existing?.details.orEmpty()) }
    var verseRef by remember(existing, initialVerseRef) {
        mutableStateOf(existing?.linkedVerseRef ?: initialVerseRef)
    }
    var selectedNoteId by remember(existing, initialNoteId) {
        mutableStateOf(existing?.noteId ?: initialNoteId)
    }
    var status by remember(existing) { mutableStateOf(existing?.status ?: PrayerStatus.PRAYING) }
    var testimonyNote by remember(existing) { mutableStateOf(existing?.testimonyNote.orEmpty()) }
    var isTestimony by remember(existing) { mutableStateOf(existing?.isTestimony ?: false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.outlineSoft,
        focusedTextColor = colors.inkPrimary,
        unfocusedTextColor = colors.inkPrimary,
        focusedLabelColor = colors.accentText,
        unfocusedLabelColor = colors.inkMuted,
        cursorColor = colors.accent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "Add a prayer" else "Edit prayer",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Text(
                text = "Bring it honestly before God — you can record His answer anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("What are you praying for?") },
                placeholder = { Text("e.g., Wisdom for our family") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text("Notes or heart thoughts (optional)") },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = verseRef,
                onValueChange = { verseRef = it },
                label = { Text("Linked verse (optional)") },
                placeholder = { Text("e.g., Philippians 4:6-7 or Awit 23:1") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            if (availableNotes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Link to a note (optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinkNoteChip(
                            label = "None",
                            selected = selectedNoteId == null,
                            onClick = { selectedNoteId = null }
                        )
                        availableNotes.take(12).forEach { note ->
                            LinkNoteChip(
                                label = note.title.ifBlank { note.mode.shortLabel },
                                selected = selectedNoteId == note.id,
                                onClick = { selectedNoteId = note.id }
                            )
                        }
                    }
                }
            }

            if (existing != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerStatus.entries.forEach { option ->
                        LinkNoteChip(
                            label = option.label,
                            selected = status == option,
                            onClick = { status = option }
                        )
                    }
                }
            }

            if (status == PrayerStatus.ANSWERED) {
                OutlinedTextField(
                    value = testimonyNote,
                    onValueChange = { testimonyNote = it },
                    label = { Text("Testimony note") },
                    placeholder = { Text("How did God answer or give peace?") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Share on A quiet pause",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Let this testimony encourage you on the Home screen",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkMuted
                        )
                    }
                    Switch(
                        checked = isTestimony,
                        onCheckedChange = { isTestimony = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (existing != null && onDelete != null) {
                    TextButton(onClick = {
                        onDelete(existing.id)
                        onDismiss()
                    }) {
                        Text("Delete", color = colors.inkMuted)
                    }
                } else {
                    Spacer(modifier = Modifier.height(1.dp))
                }

                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        if (trimmedTitle.isEmpty()) return@Button
                        val updated = (existing ?: PrayerEntity()).copy(
                            noteId = selectedNoteId,
                            title = trimmedTitle,
                            details = details.trim(),
                            linkedVerseRef = verseRef.trim(),
                            status = status,
                            testimonyNote = testimonyNote.trim(),
                            isTestimony = isTestimony || testimonyNote.isNotBlank()
                        )
                        onSave(updated)
                        onDismiss()
                    },
                    enabled = title.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    Text(
                        text = if (existing == null) "Save prayer" else "Save changes",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkNoteChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.accentContainer else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.outlineSoft),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) colors.onAccentContainer else colors.inkSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            maxLines = 1
        )
    }
}
