package com.trcalled.linknotes.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.ui.LinkSurfaceCard

@Composable
fun SettingsProfileCard(
    preferences: AppPreferences,
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.outlineSoft,
        focusedTextColor = colors.inkPrimary,
        unfocusedTextColor = colors.inkPrimary,
        focusedLabelColor = colors.accentText,
        unfocusedLabelColor = colors.inkMuted,
        cursorColor = colors.accent
    )

    LinkSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "My Profile & Mentor / Partner",
                    style = LocalLinkTextStyles.current.cardTitle,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Saved only on your phone — no account or server needed. Used when sharing Personal Devotions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }

            OutlinedTextField(
                value = preferences.userName,
                onValueChange = { value -> onUpdatePreferences { it.copy(userName = value) } },
                label = { Text("Your Name") },
                placeholder = { Text("Optional") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = preferences.churchOrGroup,
                onValueChange = { value -> onUpdatePreferences { it.copy(churchOrGroup = value) } },
                label = { Text("Church / Small Group") },
                placeholder = { Text("Optional") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = preferences.mentorName,
                onValueChange = { value -> onUpdatePreferences { it.copy(mentorName = value) } },
                label = { Text("Mentor / Accountability Partner") },
                placeholder = { Text("e.g., Pastor Mark or Ate Joy") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
