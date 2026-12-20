package com.trcalled.linknotes.core.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.trcalled.linknotes.core.data.NoteMode

fun NoteMode.icon(): ImageVector = when (this) {
    NoteMode.DEVOTION -> LinkIcons.DevotionDawn
    NoteMode.SERMON -> LinkIcons.SermonPulpit
    NoteMode.CONFERENCE -> LinkIcons.Conference
    NoteMode.BIBLE_STUDY -> LinkIcons.BibleStudy
    NoteMode.OUTLINE -> LinkIcons.OutlineRules
}
