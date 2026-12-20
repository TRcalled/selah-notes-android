package com.trcalled.linknotes.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.RevealSpeed

@Immutable
private data class RevealToken(
    val text: String,
    val startProgress: Float
)

private val whitespaceSplitRegex = Regex("(?<=\\s)")

/**
 * Calm word-by-word Gentle Reading Reveal text.
 * Tokens and stagger intervals are pre-split outside frame loops so idle and active
 * frames avoid regex work and redundant allocations. Tap anywhere to reveal immediately.
 */
@Composable
fun GentleRevealText(
    text: String,
    style: TextStyle,
    color: Color,
    enabled: Boolean,
    speed: RevealSpeed,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    onRevealCompleteClick: (() -> Unit)? = null
) {
    val reduceMotion = LocalReduceMotion.current

    // Pre-split tokens and pre-compute reveal start intervals once per text change
    val (tokenList, revealWindow) = remember(text) {
        val rawTokens = text.split(whitespaceSplitRegex)
        val count = rawTokens.size.coerceAtLeast(1).toFloat()
        val window = (2.8f / count).coerceAtLeast(0.18f)
        val maxStart = 1f - window
        val precomputed = rawTokens.mapIndexed { index, token ->
            RevealToken(
                text = token,
                startProgress = (index / count) * maxStart
            )
        }
        precomputed to window
    }

    val skipAnimation = !enabled || reduceMotion || speed == RevealSpeed.INSTANT || tokenList.size <= 1
    var forceComplete by remember(text, enabled, speed, reduceMotion) { mutableStateOf(skipAnimation) }
    val progress = remember(text, enabled, speed, reduceMotion) { Animatable(if (skipAnimation) 1f else 0f) }

    LaunchedEffect(text, enabled, speed, reduceMotion, forceComplete) {
        if (forceComplete || skipAnimation) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        val totalDurationMs = (tokenList.size * speed.wordDelayMs + speed.fadeDurationMs)
            .coerceIn(320L, 2600L)
            .toInt()
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = totalDurationMs, easing = LinkEaseOutQuart)
        )
    }

    val isComplete by remember {
        derivedStateOf { forceComplete || progress.value >= 0.995f }
    }

    // Quantize animation step cleanly during fade to reduce AnnotatedString churn on idle/high-Hz frames
    val quantizedStep by remember {
        derivedStateOf { (progress.value * 40f).toInt() }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val annotated = remember(tokenList, revealWindow, quantizedStep, isComplete, color) {
        if (isComplete) {
            null
        } else {
            val current = quantizedStep / 40f
            buildAnnotatedString {
                for (i in tokenList.indices) {
                    val token = tokenList[i]
                    val tokenAlpha = ((current - token.startProgress) / revealWindow).coerceIn(0.08f, 1f)
                    withStyle(SpanStyle(color = color.copy(alpha = color.alpha * tokenAlpha))) {
                        append(token.text)
                    }
                }
            }
        }
    }

    val clickModifier = Modifier.clickable(
        interactionSource = interactionSource,
        indication = null
    ) {
        if (!isComplete) {
            forceComplete = true
        } else {
            onRevealCompleteClick?.invoke()
        }
    }

    if (annotated == null) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier.then(if (onRevealCompleteClick != null) clickModifier else Modifier)
        )
    } else {
        Text(
            text = annotated,
            style = style,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier.then(clickModifier)
        )
    }
}
