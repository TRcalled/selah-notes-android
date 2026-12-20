package com.trcalled.linknotes.feature.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.mentor.MentorCheckInPolicy
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.ui.FriendlyDateFormatter
import com.trcalled.linknotes.core.ui.LinkSurfaceCard

@Composable
fun MentorCheckInBar(
    gate: MentorCheckInPolicy.GateState,
    mentorName: String,
    sentToPartnerAt: Long?,
    sentPartnerName: String,
    onAttachPhotoClick: () -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val partnerLabel = mentorName.trim().ifBlank { "Mentor / Partner" }

    LinkSurfaceCard(
        shape = RoundedCornerShape(20.dp),
        strong = false,
        borderColorOverride = if (gate.canSend) colors.accent.copy(alpha = 0.42f) else null,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (gate.canSend) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = if (gate.canSend) colors.accent else colors.inkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Send Devotion to $partnerLabel",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.inkPrimary
                    )
                }

                if (sentToPartnerAt != null && sentToPartnerAt > 0L) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.accentContainer
                    ) {
                        Text(
                            text = "Sent ${FriendlyDateFormatter.formatRelativeDate(sentToPartnerAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onAccentContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = gate.promptMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )

            if (sentToPartnerAt != null && sentPartnerName.isNotBlank()) {
                Text(
                    text = "Last shared with $sentPartnerName on ${FriendlyDateFormatter.formatFullDate(sentToPartnerAt)}.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accentText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!gate.canSend) {
                    TextButton(onClick = onAttachPhotoClick) {
                        Icon(
                            imageVector = Icons.Outlined.AddAPhoto,
                            contentDescription = null,
                            tint = colors.accentText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Add photo proof", color = colors.accentText, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onSendClick,
                    enabled = gate.canSend,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                        disabledContainerColor = colors.surfaceSubtle,
                        disabledContentColor = colors.inkMuted
                    )
                ) {
                    Icon(
                        imageVector = if (gate.canSend) Icons.AutoMirrored.Outlined.Send else Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Send",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
