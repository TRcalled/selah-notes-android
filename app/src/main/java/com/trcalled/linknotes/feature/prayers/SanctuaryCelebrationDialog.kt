package com.trcalled.linknotes.feature.prayers

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import kotlinx.coroutines.launch

/**
 * Calm Sanctuary Celebration when marking a prayer Answered:
 * Checkmark path draw + warm glow ring pulse + gentle haptic tap +
 * "Want to record your testimony?" prompt.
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
    val checkProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (reduceMotion) return@LaunchedEffect
        launch {
            ringPulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
        )
    }

    val warmGold = if (colors.isDark) Color(0xFFE0C28C) else Color(0xFFD9AE6A)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceElevated,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Warm glow ring pulse + drawn checkmark
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .drawWithCache {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension * 0.48f
                            val halo = Brush.radialGradient(
                                colors = listOf(
                                    warmGold.copy(alpha = 0.36f),
                                    colors.accent.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = radius * 1.15f
                            )
                            val checkPath = Path().apply {
                                moveTo(size.width * 0.30f, size.height * 0.52f)
                                lineTo(size.width * 0.44f, size.height * 0.66f)
                                lineTo(size.width * 0.72f, size.height * 0.36f)
                            }
                            val pm = PathMeasure().apply { setPath(checkPath, false) }
                            val drawn = Path()
                            val stroke = Stroke(
                                width = 4.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                            val ringStroke = Stroke(width = 2.dp.toPx())

                            onDrawBehind {
                                val p = ringPulse.value
                                drawCircle(
                                    brush = halo,
                                    radius = radius * (0.65f + 0.50f * p),
                                    center = center,
                                    alpha = p
                                )
                                drawCircle(
                                    color = colors.accentContainer,
                                    radius = radius * 0.66f,
                                    center = center
                                )
                                drawCircle(
                                    color = warmGold.copy(alpha = (1f - p * 0.55f) * 0.7f),
                                    radius = radius * (0.66f + 0.28f * p),
                                    center = center,
                                    style = ringStroke
                                )
                                val cp = checkProgress.value
                                if (cp > 0f) {
                                    drawn.rewind()
                                    pm.getSegment(0f, pm.length * cp, drawn, true)
                                    drawPath(
                                        path = drawn,
                                        color = colors.accent,
                                        style = stroke
                                    )
                                }
                            }
                        }
                )

                Text(
                    text = "Prayer answered",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "“${prayer.title}”",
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

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onConfirmAnswered("", false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Just mark answered", color = colors.inkSecondary)
                    }
                    Button(
                        onClick = {
                            onConfirmAnswered(testimonyText.trim(), testimonyText.isNotBlank())
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save testimony", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
