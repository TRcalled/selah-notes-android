package com.trcalled.linknotes.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

/**
 * Calm word-by-word Gentle Reading Reveal text.
 * Tap anywhere on the text to reveal the full line immediately.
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
    val tokens = remember(text) {
        text.split(Regex("(?<=\\s)"))
    }

    val skipAnimation = !enabled || reduceMotion || speed == RevealSpeed.INSTANT || tokens.size <= 1
    var forceComplete by remember(text, enabled, speed, reduceMotion) { mutableStateOf(skipAnimation) }
    val progress = remember(text, enabled, speed, reduceMotion) { Animatable(if (skipAnimation) 1f else 0f) }

    LaunchedEffect(text, enabled, speed, reduceMotion, forceComplete) {
        if (forceComplete || skipAnimation) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        val totalDurationMs = (tokens.size * speed.wordDelayMs + speed.fadeDurationMs)
            .coerceIn(320L, 2600L)
            .toInt()
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = totalDurationMs, easing = LinearOutSlowInEasing)
        )
    }

    val interactionSource = remember { MutableInteractionSource() }
    val annotated = remember(tokens, progress.value, color) {
        val current = progress.value
        if (current >= 0.995f) {
            null
        } else {
            val count = tokens.size.toFloat()
            val window = (2.8f / count).coerceAtLeast(0.18f)
            buildAnnotatedString {
                tokens.forEachIndexed { index, token ->
                    val start = (index / count) * (1f - window)
                    val tokenAlpha = ((current - start) / window).coerceIn(0.08f, 1f)
                    withStyle(SpanStyle(color = color.copy(alpha = color.alpha * tokenAlpha))) {
                        append(token)
                    }
                }
            }
        }
    }

    val clickModifier = Modifier.clickable(
        interactionSource = interactionSource,
        indication = null
    ) {
        if (progress.value < 0.99f && !forceComplete) {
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
