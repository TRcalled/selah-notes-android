package com.trcalled.linknotes.feature.boot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.ResolvedReadingMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Cold-launch sanctuary flourish (~1.4s):
 * Warm sanctuary glow behind the drawn ∫ ink stroke, crisp staggered reveal of
 * "Life Is Nothing without the King", and a gentle fade/scale transition into Home.
 * Tap anywhere to skip immediately; auto-skipped when Reduce Motion is enabled.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BootSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current

    val glowProgress = remember { Animatable(0f) }
    val lettersAlpha = remember { Animatable(0f) }
    val lettersRise = remember { Animatable(10f) }
    val flourishProgress = remember { Animatable(0f) }
    val ruleProgress = remember { Animatable(0f) }
    val taglineProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val overlayScale = remember { Animatable(1f) }

    val tagline = stringResource(id = R.string.app_tagline)
    val taglineWords = remember(tagline) { tagline.split(" ") }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            onFinished()
            return@LaunchedEffect
        }

        // 1. Warm sanctuary glow gently blooms behind the mark
        launch {
            glowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
            )
        }
        // 2. L, N, K glide in softly
        launch {
            delay(80L)
            lettersAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = LinearOutSlowInEasing)
            )
        }
        launch {
            delay(80L)
            lettersRise.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
        // 3. Ink ∫ stroke draws vertically like a quiet fountain pen
        launch {
            delay(170L)
            flourishProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
        // 4. Delicate divider rule spreads outward
        launch {
            delay(500L)
            ruleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)
            )
        }
        // 5. Staggered reveal of "Life Is Nothing without the King"
        launch {
            delay(540L)
            taglineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = LinearOutSlowInEasing)
            )
        }

        delay(1280L)
        launch {
            overlayScale.animateTo(
                targetValue = 1.035f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing)
        )
        onFinished()
    }

    val interactionSource = remember { MutableInteractionSource() }
    val warmGold = if (colors.isDark) Color(0xFFE0C28C) else Color(0xFFD9B277)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = overlayAlpha.value
                scaleX = overlayScale.value
                scaleY = overlayScale.value
            }
            .background(colors.background)
            .safeDrawingPadding()
            .semantics { contentDescription = "Skip welcome flourish" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient warm sanctuary glow anchored behind the ∫ wordmark
        Box(
            modifier = Modifier
                .size(300.dp)
                .drawWithCache {
                    val center = Offset(size.width / 2f, size.height * 0.48f)
                    val maxRadius = size.minDimension * 0.56f
                    val innerAlpha = when (colors.resolvedMode) {
                        ResolvedReadingMode.WARM_PAPER -> 0.34f
                        ResolvedReadingMode.NIGHT_VELLUM -> 0.30f
                        ResolvedReadingMode.AMOLED -> 0.24f
                    }
                    val accentHalo = Brush.radialGradient(
                        colors = listOf(
                            warmGold.copy(alpha = innerAlpha * 0.65f),
                            colors.accent.copy(alpha = innerAlpha * 0.55f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxRadius
                    )
                    onDrawBehind {
                        val p = glowProgress.value
                        if (p > 0f) {
                            drawCircle(
                                brush = accentHalo,
                                radius = maxRadius * (0.45f + 0.55f * p),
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
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                WordmarkLetter(
                    text = "L",
                    alphaProvider = { lettersAlpha.value },
                    riseProvider = { lettersRise.value }
                )
                DrawnIntegralFlourish(
                    progressProvider = { flourishProgress.value },
                    glowColor = warmGold,
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = 28.dp, height = 60.dp)
                )
                WordmarkLetter(
                    text = "NK",
                    alphaProvider = { lettersAlpha.value },
                    riseProvider = { lettersRise.value }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Delicate horizontal ink rule expanding from center
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(1.5.dp)
                    .graphicsLayer {
                        scaleX = ruleProgress.value
                        alpha = ruleProgress.value * 0.65f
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

            // Staggered per-word reveal for "Life Is Nothing without the King"
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                val count = taglineWords.size.toFloat()
                taglineWords.forEachIndexed { index, word ->
                    val isKing = word.equals("King", ignoreCase = true) || word.equals("Life", ignoreCase = true)
                    val wordStart = (index / count) * 0.62f
                    val wordWindow = 0.42f
                    Text(
                        text = if (index < taglineWords.lastIndex) "$word " else word,
                        color = if (isKing) colors.inkPrimary else colors.inkMuted,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = if (word.equals("King", ignoreCase = true)) FontWeight.Medium else FontWeight.Normal,
                        fontSize = 14.sp,
                        letterSpacing = 0.25.sp,
                        modifier = Modifier.graphicsLayer {
                            val local = ((taglineProgress.value - wordStart) / wordWindow).coerceIn(0f, 1f)
                            alpha = local
                            translationY = (1f - local) * 14f
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WordmarkLetter(
    text: String,
    alphaProvider: () -> Float,
    riseProvider: () -> Float
) {
    val colors = LocalLinkColors.current
    Text(
        text = text,
        color = colors.inkPrimary,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp,
        letterSpacing = 2.4.sp,
        modifier = Modifier.graphicsLayer {
            alpha = alphaProvider()
            translationY = riseProvider()
        }
    )
}

@Composable
private fun DrawnIntegralFlourish(
    progressProvider: () -> Float,
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    val accentColor = LocalLinkColors.current.accent

    Box(
        modifier = modifier.drawWithCache {
            val fullPath = Path().apply {
                val w = size.width
                val h = size.height
                moveTo(w * 0.78f, h * 0.11f)
                cubicTo(
                    w * 0.56f, h * 0.03f,
                    w * 0.50f, h * 0.20f,
                    w * 0.50f, h * 0.42f
                )
                lineTo(w * 0.50f, h * 0.58f)
                cubicTo(
                    w * 0.50f, h * 0.80f,
                    w * 0.44f, h * 0.97f,
                    w * 0.22f, h * 0.89f
                )
            }
            val pathMeasure = PathMeasure().apply { setPath(fullPath, false) }
            val drawnPath = Path()
            val outerGlowStroke = Stroke(
                width = 8.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val mainStroke = Stroke(
                width = 3.2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            onDrawBehind {
                val progress = progressProvider().coerceIn(0f, 1f)
                if (progress > 0f) {
                    drawnPath.rewind()
                    pathMeasure.getSegment(
                        startDistance = 0f,
                        stopDistance = pathMeasure.length * progress,
                        destination = drawnPath,
                        startWithMoveTo = true
                    )
                    // Soft sanctuary halo behind the ink stroke
                    drawPath(
                        path = drawnPath,
                        color = glowColor.copy(alpha = 0.26f * progress),
                        style = outerGlowStroke
                    )
                    drawPath(
                        path = drawnPath,
                        color = accentColor,
                        style = mainStroke
                    )
                }
            }
        }
    )
}
