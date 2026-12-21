package com.trcalled.linknotes.core.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion

/** Primary calm exponential ease-out per DESIGN.md: CubicBezier(0.22, 1.0, 0.36, 1.0). */
val LinkEaseOutQuart = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Calm, natural press feedback (zero rubbery rebound) evaluated in the graphicsLayer Draw phase.
 */
@Composable
fun Modifier.tactileScaleClick(
    pressedScale: Float = 0.98f,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) pressedScale else 1f,
        animationSpec = tween(
            durationMillis = if (isPressed) 140 else 200,
            easing = LinkEaseOutQuart
        ),
        label = "tactile_scale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Quiet 0.8dp hairline divider sitting directly on the paper/vellum canvas.
 */
@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    val colors = LocalLinkColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.8.dp)
            .background(
                if (alpha >= 0.99f) colors.outlineSoft
                else colors.outlineSoft.copy(alpha = colors.outlineSoft.alpha * alpha)
            )
    )
}

/**
 * Whisper-soft twilight ambient depth authorized under Tactile Sanctuary Craft (DESIGN.md v2.1).
 * Renders a delicate top sanctuary warmth gradient strictly tinted from the active reading mode
 * and muted accent — calm, literary, zero neon glow blobs.
 */
@Composable
fun AmbientSanctuaryBackdrop(
    modifier: Modifier = Modifier,
    warmthAlpha: Float = 1f
) {
    val colors = LocalLinkColors.current
    val topWashColor = when {
        colors.resolvedMode == com.trcalled.linknotes.core.theme.ResolvedReadingMode.AMOLED ->
            colors.accent.copy(alpha = 0.045f * warmthAlpha)
        colors.isDark ->
            colors.accent.copy(alpha = 0.095f * warmthAlpha)
        else ->
            Color(0xFFDCCCB2).copy(alpha = 0.22f * warmthAlpha)
    }
    val secondaryWash = when {
        colors.resolvedMode == com.trcalled.linknotes.core.theme.ResolvedReadingMode.AMOLED ->
            Color.Transparent
        colors.isDark ->
            Color(0xFFC9A87C).copy(alpha = 0.032f * warmthAlpha)
        else ->
            colors.accent.copy(alpha = 0.055f * warmthAlpha)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to topWashColor,
                        0.26f to secondaryWash,
                        0.52f to Color.Transparent
                    )
                )
            )
    )
}

/**
 * Tier 1 tonal card supporting calm flat surfaces and optional translucent glass fill.
 * Zero hue gradients, zero colored glows, crisp 0.8dp 8% hairline border.
 */
@Composable
fun LinkSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    strong: Boolean = true,
    tintOverride: Color? = null,
    borderColorOverride: Color? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val colors = LocalLinkColors.current
    val isGlass = colors.isGlass

    val fillColor = when {
        tintOverride != null -> tintOverride
        isGlass && strong -> colors.glassSurfaceStrong
        isGlass -> colors.glassSurface
        strong -> colors.surfaceElevated
        else -> colors.surface
    }

    val borderStroke = BorderStroke(
        width = 0.8.dp,
        color = borderColorOverride ?: colors.outlineSoft
    )

    Surface(
        modifier = modifier.clip(shape),
        shape = shape,
        color = fillColor,
        border = borderStroke,
        shadowElevation = shadowElevation,
        tonalElevation = 0.dp
    ) {
        Box {
            content()
        }
    }
}
