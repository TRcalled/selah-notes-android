package com.trcalled.linknotes.core.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.ui.graphics.vector.ImageVector
import com.trcalled.linknotes.core.data.NoteMode

fun NoteMode.icon(): ImageVector = when (this) {
    NoteMode.DEVOTION -> Icons.Outlined.Spa
    NoteMode.SERMON -> Icons.Outlined.Church
    NoteMode.CONFERENCE -> Icons.Outlined.Groups
    NoteMode.BIBLE_STUDY -> Icons.Outlined.AutoStories
    NoteMode.OUTLINE -> Icons.Outlined.FormatListNumbered
}
