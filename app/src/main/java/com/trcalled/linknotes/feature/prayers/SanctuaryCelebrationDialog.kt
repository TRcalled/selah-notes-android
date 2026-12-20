package com.trcalled.linknotes.feature.prayers

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIcons
import kotlinx.coroutines.launch

/**
 * Calm Sanctuary Celebration when marking a prayer Answered:
 * Oil lamp icon + quiet ring pulse + gentle haptic tap + Newsreader heading.
 */
@Composable
fun SanctuaryCelebrationDialog(
    prayer: PrayerEntity,
    onConfirmAnswered: (testimonyNote: String, saveAsTestimony: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current

    var testimonyText by remember(prayer.id) { mutableStateOf(prayer.testimonyNote) }

    val ringPulse = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val lampFade = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (reduceMotion) return@LaunchedEffect
        launch {
            ringPulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = LinkEaseOutQuart)
            )
        }
        lampFade.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = LinkEaseOutQuart)
        )
    }

    val warmGold = if (colors.isDark) Color(0xFFE0C28C) else Color(0xFFD9AE6A)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceElevated,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quiet olive/lamp ring pulse
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .drawWithCache {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension * 0.48f
                            val halo = Brush.radialGradient(
                                colors = listOf(
                                    warmGold.copy(alpha = 0.24f),
                                    colors.accent.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = radius * 1.15f
                            )
                            val ringStroke = Stroke(width = 1.2.dp.toPx())

                            onDrawBehind {
                                val p = ringPulse.value
                                drawCircle(
                                    brush = halo,
                                    radius = radius * (0.65f + 0.45f * p),
                                    center = center,
                                    alpha = p
                                )
                                drawCircle(
                                    color = warmGold.copy(alpha = (1f - p * 0.4f) * 0.65f),
                                    radius = radius * (0.64f + 0.22f * p),
                                    center = center,
                                    style = ringStroke
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LinkIcons.TestimonyLamp,
                        contentDescription = null,
                        tint = colors.accentText,
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                val p = lampFade.value
                                alpha = p
                                val s = 0.90f + 0.10f * p
                                scaleX = s
                                scaleY = s
                            }
                    )
                }

                Text(
                    text = "Prayer answered",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "“${prayer.title}”",
                    fontFamily = NewsreaderFontFamily,
                    fontStyle = FontStyle.Italic,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.accentText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Want to record your testimony? Saving it helps you remember God's faithfulness later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = testimonyText,
                    onValueChange = { testimonyText = it },
                    label = { Text("Your testimony (optional)") },
                    placeholder = { Text("Write a few grateful words…") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.outlineSoft,
                        focusedTextColor = colors.inkPrimary,
                        unfocusedTextColor = colors.inkPrimary,
                        focusedLabelColor = colors.accentText,
                        unfocusedLabelColor = colors.inkMuted,
                        cursorColor = colors.accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onConfirmAnswered("", false) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Skip note", color = colors.inkSecondary)
                    }
                    Button(
                        onClick = {
                            onConfirmAnswered(testimonyText.trim(), testimonyText.isNotBlank())
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Save testimony", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
