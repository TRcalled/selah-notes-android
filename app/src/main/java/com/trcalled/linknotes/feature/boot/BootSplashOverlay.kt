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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Cold-launch Soft Fade + Drawn ∫ Flourish (~1s).
 * Tap anywhere to skip immediately; auto-skipped when Reduce Motion is enabled.
 */
@Composable
fun BootSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val reduceMotion = LocalReduceMotion.current

    val lettersAlpha = remember { Animatable(0f) }
    val flourishProgress = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            onFinished()
            return@LaunchedEffect
        }

        // Step 1: L, N, K fade in gently
        launch {
            lettersAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = LinearOutSlowInEasing)
            )
        }
        // Step 2: Drawn ∫ flourish strokes vertically like ink on paper
        launch {
            delay(130L)
            flourishProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
        // Step 3: Tagline fades in quietly beneath the wordmark
        launch {
            delay(460L)
            taglineAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = LinearOutSlowInEasing)
            )
        }

        delay(960L)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing)
        )
        onFinished()
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(colors.background)
            .safeDrawingPadding()
            .semantics { contentDescription = "Skip intro animation" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                WordmarkLetter(
                    text = "L",
                    alphaProvider = { lettersAlpha.value }
                )
                DrawnIntegralFlourish(
                    progressProvider = { flourishProgress.value },
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(width = 24.dp, height = 52.dp)
                )
                WordmarkLetter(
                    text = "NK",
                    alphaProvider = { lettersAlpha.value }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(id = R.string.app_tagline),
                color = colors.inkMuted,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 14.sp,
                letterSpacing = 0.3.sp,
                modifier = Modifier.graphicsLayer { alpha = taglineAlpha.value }
            )
        }
    }
}

@Composable
private fun WordmarkLetter(
    text: String,
    alphaProvider: () -> Float
) {
    val colors = LocalLinkColors.current
    Text(
        text = text,
        color = colors.inkPrimary,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        letterSpacing = 2.sp,
        modifier = Modifier.graphicsLayer { alpha = alphaProvider() }
    )
}

@Composable
private fun DrawnIntegralFlourish(
    progressProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val accentColor = LocalLinkColors.current.accent

    Box(
        modifier = modifier.drawWithCache {
            val fullPath = Path().apply {
                val w = size.width
                val h = size.height
                moveTo(w * 0.78f, h * 0.12f)
                cubicTo(
                    w * 0.56f, h * 0.04f,
                    w * 0.50f, h * 0.20f,
                    w * 0.50f, h * 0.42f
                )
                lineTo(w * 0.50f, h * 0.58f)
                cubicTo(
                    w * 0.50f, h * 0.80f,
                    w * 0.44f, h * 0.96f,
                    w * 0.22f, h * 0.88f
                )
            }
            val pathMeasure = PathMeasure().apply { setPath(fullPath, false) }
            val drawnPath = Path()
            val strokeStyle = Stroke(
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
                    drawPath(
                        path = drawnPath,
                        color = accentColor,
                        style = strokeStyle
                    )
                }
            }
        }
    )
}
