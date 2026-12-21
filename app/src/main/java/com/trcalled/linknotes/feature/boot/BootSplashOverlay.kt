package com.trcalled.linknotes.feature.boot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.theme.JetBrainsMonoFontFamily
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.theme.PlusJakartaSansFontFamily
import com.trcalled.linknotes.core.ui.AmbientSanctuaryBackdrop
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIntegralMark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Intentional ~3.05s Christ-centered cold-launch loading sanctuary:
 * 1. (0–780ms) Unhurried calligraphic `∫` S-curve ink draw + detached accent dot above curve
 * 2. (560–1120ms) `L` and `NK` glide inward to lock up `L∫NK`
 * 3. (960–1600ms) "Life Is Nothing without the King" gentle word opacity wave
 * 4. (1460–2180ms) Center-outward ink rule unveils `J E S U S   C H R I S T` + `Colossians 1:17`
 * 5. (1820–2720ms) Slim hairline progress track + "Preparing your sanctuary..." whisper settles cleanly
 * 6. (2720–3050ms) Graceful upward lift + crossfade morph into Home
 *
 * Discreet tap-to-skip anywhere in 140ms. Full Reduce Motion bypass preserved.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BootSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()

    var skipping by remember { mutableStateOf(false) }

    val integralDraw = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val beadDraw = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val lettersProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val taglineProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val ruleProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val christProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val whisperAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val progressTrack = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val wordmarkLift = remember { Animatable(0f) }

    val tagline = stringResource(id = R.string.app_tagline)
    val taglineWords = remember(tagline) { tagline.split(" ") }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            overlayAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 120, easing = LinkEaseOutQuart)
            )
            onFinished()
            return@LaunchedEffect
        }

        // Phase 1: Unhurried calligraphic ∫ ink stroke + detached accent dot (0–780ms)
        launch {
            integralDraw.animateTo(1f, tween(durationMillis = 720, easing = LinkEaseOutQuart))
        }
        launch {
            delay(500L)
            beadDraw.animateTo(1f, tween(durationMillis = 280, easing = LinkEaseOutQuart))
        }

        // Phase 2: Wordmark lockup `L∫NK` (560–1120ms)
        launch {
            delay(560L)
            lettersProgress.animateTo(1f, tween(durationMillis = 560, easing = LinkEaseOutQuart))
        }

        // Phase 3: Acronym reveal (960–1600ms)
        launch {
            delay(960L)
            taglineProgress.animateTo(1f, tween(durationMillis = 640, easing = LinkEaseOutQuart))
        }

        // Phase 4: Center-outward ink rule + J E S U S  C H R I S T centerpiece (1460–2180ms)
        launch {
            delay(1460L)
            ruleProgress.animateTo(1f, tween(durationMillis = 440, easing = LinkEaseOutQuart))
        }
        launch {
            delay(1640L)
            christProgress.animateTo(1f, tween(durationMillis = 540, easing = LinkEaseOutQuart))
        }

        // Phase 5: Subtle slim hairline progress track & "Preparing your sanctuary..." whisper (1820–2720ms)
        launch {
            delay(1820L)
            whisperAlpha.animateTo(1f, tween(durationMillis = 420, easing = LinkEaseOutQuart))
        }
        launch {
            delay(1820L)
            progressTrack.animateTo(1f, tween(durationMillis = 880, easing = LinkEaseOutQuart))
        }

        // Phase 6: Smooth settle morph into Home (2720–3050ms)
        delay(2720L)
        if (!skipping) {
            launch {
                wordmarkLift.animateTo(1f, tween(durationMillis = 330, easing = LinkEaseOutQuart))
            }
            overlayAlpha.animateTo(0f, tween(durationMillis = 330, easing = LinkEaseOutQuart))
            onFinished()
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(colors.background)
            .semantics { contentDescription = "Skip sanctuary boot" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                if (!skipping) {
                    skipping = true
                    scope.launch {
                        overlayAlpha.animateTo(0f, tween(durationMillis = 140, easing = LinkEaseOutQuart))
                        onFinished()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AmbientSanctuaryBackdrop(warmthAlpha = 1.15f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp)
                    .graphicsLayer {
                        val lift = wordmarkLift.value
                        translationY = -14.dp.toPx() * lift
                        val s = 1f - 0.035f * lift
                        scaleX = s
                        scaleY = s
                    }
            ) {
                // L∫NK Editorial Lockup with drawn calligraphic ∫
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "L",
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 40.sp,
                        letterSpacing = 2.0.sp,
                        color = colors.inkPrimary,
                        modifier = Modifier.graphicsLayer {
                            val p = lettersProgress.value
                            alpha = p
                            translationY = (1f - p) * 6.dp.toPx()
                            translationX = (1f - p) * 6.dp.toPx()
                        }
                    )
                    LinkIntegralMark(
                        color = colors.accent,
                        beadColor = colors.accent,
                        showBead = true,
                        drawProgress = integralDraw.value,
                        beadProgress = beadDraw.value,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(width = 25.dp, height = 54.dp)
                    )
                    Text(
                        text = "NK",
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 40.sp,
                        letterSpacing = 2.0.sp,
                        color = colors.inkPrimary,
                        modifier = Modifier.graphicsLayer {
                            val p = lettersProgress.value
                            alpha = p
                            translationY = (1f - p) * 6.dp.toPx()
                            translationX = -(1f - p) * 6.dp.toPx()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Acronym Reveal: "Life Is Nothing without the King"
                FlowRow(
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    val count = taglineWords.size.toFloat()
                    taglineWords.forEachIndexed { index, word ->
                        val isFocal = word.equals("Life", ignoreCase = true) ||
                            word.equals("King", ignoreCase = true)
                        val wordStart = (index / count) * 0.54f
                        val wordWindow = 0.46f
                        Text(
                            text = if (index < taglineWords.lastIndex) "$word " else word,
                            fontFamily = NewsreaderFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = if (word.equals("King", ignoreCase = true)) FontWeight.Medium else FontWeight.Normal,
                            fontSize = 15.5.sp,
                            letterSpacing = 0.2.sp,
                            color = if (isFocal) colors.inkPrimary else colors.inkMuted,
                            modifier = Modifier.graphicsLayer {
                                val local = ((taglineProgress.value - wordStart) / wordWindow).coerceIn(0f, 1f)
                                alpha = local
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Center-outward delicate 124dp × 0.8dp ink rule
                Box(
                    modifier = Modifier
                        .width(124.dp)
                        .height(0.8.dp)
                        .graphicsLayer {
                            scaleX = ruleProgress.value
                            alpha = ruleProgress.value * 0.78f
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    colors.accent,
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Christ centerpiece + Colossians 1:17
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        val p = christProgress.value
                        alpha = p
                        translationY = (1f - p) * 5.dp.toPx()
                    }
                ) {
                    Text(
                        text = "J E S U S   C H R I S T",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.6.sp,
                        color = colors.accentText
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Colossians 1:17",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        letterSpacing = 0.sp,
                        color = colors.inkMuted.copy(alpha = 0.82f)
                    )
                }
            }

            // Bottom subtle slim hairline progress track + calm whisper
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 36.dp)
                    .graphicsLayer {
                        alpha = whisperAlpha.value * (1f - wordmarkLift.value * 0.8f)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(1.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.outlineSoft)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressTrack.value.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.accent.copy(alpha = 0.82f))
                    )
                }
                Text(
                    text = "Preparing your sanctuary…",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = colors.inkMuted.copy(alpha = 0.72f)
                )
            }
        }
    }
}
