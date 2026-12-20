package com.trcalled.linknotes.feature.boot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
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
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.theme.PlusJakartaSansFontFamily
import com.trcalled.linknotes.core.theme.ResolvedReadingMode
import com.trcalled.linknotes.core.ui.LinkIntegralMark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EaseOutQuart = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Reverent ~1.3s Christ-centered cold-launch ink reveal:
 * 1. (0–380ms) Calligraphic `∫` ink draw + quiet sanctuary halo + whisper crossbar
 * 2. (240–520ms) `L` and `NK` glide inward/upward to lock up `L∫NK`
 * 3. (440–760ms) "Life Is Nothing without the King" soft word opacity wave
 * 4. (680–1020ms) Center-outward ink rule unveils spaced small-caps `JESUS CHRIST` + Colossians 1:17
 * 5. (1060–1300ms) Smooth crossfade + subtle upward settle of wordmark into Home
 *
 * Tap anywhere to skip in 120ms. Respects Reduce Motion with a gentle 100ms fade.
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

    val glowProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val integralDraw = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val crossDraw = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val beadDraw = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val lettersProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val taglineProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val ruleProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val christProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val wordmarkLift = remember { Animatable(0f) }

    val tagline = stringResource(id = R.string.app_tagline)
    val taglineWords = remember(tagline) { tagline.split(" ") }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            overlayAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 100, easing = EaseOutQuart)
            )
            onFinished()
            return@LaunchedEffect
        }

        // Phase 1: Sanctuary halo + calligraphic ∫ ink stroke (0–380ms)
        launch {
            glowProgress.animateTo(1f, tween(durationMillis = 380, easing = FastOutSlowInEasing))
        }
        launch {
            integralDraw.animateTo(1f, tween(durationMillis = 360, easing = EaseOutQuart))
        }
        launch {
            delay(240L)
            crossDraw.animateTo(1f, tween(durationMillis = 160, easing = EaseOutQuart))
        }
        launch {
            delay(280L)
            beadDraw.animateTo(1f, tween(durationMillis = 140, easing = EaseOutQuart))
        }

        // Phase 2: Wordmark lockup `L∫NK` (240–520ms)
        launch {
            delay(240L)
            lettersProgress.animateTo(1f, tween(durationMillis = 280, easing = EaseOutQuart))
        }

        // Phase 3: Acronym reveal (440–760ms)
        launch {
            delay(440L)
            taglineProgress.animateTo(1f, tween(durationMillis = 320, easing = EaseOutQuart))
        }

        // Phase 4: Center-outward ink rule + JESUS CHRIST centerpiece (680–1020ms)
        launch {
            delay(680L)
            ruleProgress.animateTo(1f, tween(durationMillis = 220, easing = EaseOutQuart))
        }
        launch {
            delay(760L)
            christProgress.animateTo(1f, tween(durationMillis = 260, easing = EaseOutQuart))
        }

        // Phase 5: Smooth morph into Home (1060–1300ms)
        delay(1060L)
        if (!skipping) {
            launch {
                wordmarkLift.animateTo(1f, tween(durationMillis = 240, easing = EaseOutQuart))
            }
            overlayAlpha.animateTo(0f, tween(durationMillis = 240, easing = EaseOutQuart))
            onFinished()
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val warmGold = if (colors.isDark) Color(0xFFE0C28C) else Color(0xFFD9B277)
    val haloFactor = if (colors.resolvedMode == ResolvedReadingMode.AMOLED) 0.5f else 1f

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(colors.background)
            .safeDrawingPadding()
            .semantics { contentDescription = "Skip welcome flourish" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                if (!skipping) {
                    skipping = true
                    scope.launch {
                        overlayAlpha.animateTo(0f, tween(durationMillis = 120, easing = EaseOutQuart))
                        onFinished()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Restrained sanctuary halo (accent 12% + warm gold 14%, halved on AMOLED)
        Box(
            modifier = Modifier
                .size(280.dp)
                .drawWithCache {
                    val center = Offset(size.width / 2f, size.height * 0.45f)
                    val maxRadius = size.minDimension * 0.54f
                    val halo = Brush.radialGradient(
                        colors = listOf(
                            warmGold.copy(alpha = 0.14f * haloFactor),
                            colors.accent.copy(alpha = 0.12f * haloFactor),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxRadius
                    )
                    onDrawBehind {
                        val p = glowProgress.value
                        if (p > 0f) {
                            drawCircle(
                                brush = halo,
                                radius = maxRadius * (0.55f + 0.45f * p),
                                center = center,
                                alpha = p
                            )
                        }
                    }
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    val lift = wordmarkLift.value
                    translationY = -12.dp.toPx() * lift
                    val s = 1f - 0.04f * lift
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
                    fontSize = 38.sp,
                    letterSpacing = 1.8.sp,
                    color = colors.inkPrimary,
                    modifier = Modifier.graphicsLayer {
                        val p = lettersProgress.value
                        alpha = p
                        translationY = (1f - p) * 6.dp.toPx()
                        translationX = (1f - p) * 5.dp.toPx()
                    }
                )
                LinkIntegralMark(
                    color = colors.accent,
                    beadColor = warmGold,
                    showCrossbar = true,
                    showBead = true,
                    drawProgress = integralDraw.value,
                    crossProgress = crossDraw.value,
                    beadProgress = beadDraw.value,
                    glowColor = warmGold.copy(alpha = 0.18f * haloFactor),
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(width = 24.dp, height = 52.dp)
                )
                Text(
                    text = "NK",
                    fontFamily = NewsreaderFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 38.sp,
                    letterSpacing = 1.8.sp,
                    color = colors.inkPrimary,
                    modifier = Modifier.graphicsLayer {
                        val p = lettersProgress.value
                        alpha = p
                        translationY = (1f - p) * 6.dp.toPx()
                        translationX = -(1f - p) * 5.dp.toPx()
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
                    val wordStart = (index / count) * 0.56f
                    val wordWindow = 0.44f
                    Text(
                        text = if (index < taglineWords.lastIndex) "$word " else word,
                        fontFamily = NewsreaderFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = if (word.equals("King", ignoreCase = true)) FontWeight.Medium else FontWeight.Normal,
                        fontSize = 15.sp,
                        letterSpacing = 0.2.sp,
                        color = if (isFocal) colors.inkPrimary else colors.inkMuted,
                        modifier = Modifier.graphicsLayer {
                            val local = ((taglineProgress.value - wordStart) / wordWindow).coerceIn(0f, 1f)
                            alpha = local
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Center-outward delicate 112dp × 0.8dp ink rule
            Box(
                modifier = Modifier
                    .width(112.dp)
                    .height(0.8.dp)
                    .graphicsLayer {
                        scaleX = ruleProgress.value
                        alpha = ruleProgress.value * 0.72f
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

            Spacer(modifier = Modifier.height(14.dp))

            // Christ centerpiece + Colossians 1:17 whisper
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    val p = christProgress.value
                    alpha = p
                    translationY = (1f - p) * 4.dp.toPx()
                }
            ) {
                Text(
                    text = "JESUS CHRIST",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 3.4.sp,
                    color = colors.accentText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Colossians 1:17",
                    fontFamily = NewsreaderFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.2.sp,
                    color = colors.inkMuted.copy(alpha = 0.74f)
                )
            }
        }
    }
}
