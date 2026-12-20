package com.trcalled.linknotes.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.theme.LocalLinkColors

@Composable
fun SettingsProfileCard(
    preferences: AppPreferences,
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = colors.accent,
        unfocusedIndicatorColor = colors.outlineSoft.copy(alpha = 0.72f),
        focusedTextColor = colors.inkPrimary,
        unfocusedTextColor = colors.inkPrimary,
        focusedLabelColor = colors.accentText,
        unfocusedLabelColor = colors.inkMuted,
        cursorColor = colors.accent
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "My Profile & Mentor / Partner",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            Text(
                text = "Saved only on your phone — no account or server needed. Used when sharing Personal Devotions.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )
        }

        TextField(
            value = preferences.userName,
            onValueChange = { value -> onUpdatePreferences { it.copy(userName = value) } },
            label = { Text("Your Name") },
            placeholder = { Text("Optional") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = preferences.churchOrGroup,
            onValueChange = { value -> onUpdatePreferences { it.copy(churchOrGroup = value) } },
            label = { Text("Church / Small Group") },
            placeholder = { Text("Optional") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = preferences.mentorName,
            onValueChange = { value -> onUpdatePreferences { it.copy(mentorName = value) } },
            label = { Text("Mentor / Accountability Partner") },
            placeholder = { Text("e.g., Pastor Mark or Ate Joy") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
