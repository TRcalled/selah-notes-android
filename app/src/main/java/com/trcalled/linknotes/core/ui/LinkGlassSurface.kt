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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.ResolvedReadingMode

val LinkEaseOutQuart = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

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
    alpha: Float = 0.55f
) {
    val colors = LocalLinkColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.8.dp)
            .background(colors.outlineSoft.copy(alpha = alpha))
    )
}

/**
 * Restrained ambient sanctuary gradient backdrop behind Liquid Glass screens.
 * Uses pure radial/linear gradients (no RenderEffect blur) tuned for calm legibility.
 */
@Composable
fun AmbientSanctuaryBackdrop(
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    if (!colors.isGlass || colors.resolvedMode == ResolvedReadingMode.AMOLED) {
        return
    }
    val topAccentAlpha = if (colors.isDark) 0.12f else 0.10f
    val warmOrbAlpha = if (colors.isDark) 0.10f else 0.13f
    val warmTint = if (colors.isDark) Color(0xFFD6B586) else Color(0xFFEBD6B2)
    val coolTint = colors.accent

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val baseWash = Brush.verticalGradient(
                    colors = listOf(
                        coolTint.copy(alpha = topAccentAlpha * 0.45f),
                        Color.Transparent,
                        warmTint.copy(alpha = warmOrbAlpha * 0.30f)
                    )
                )
                val topLeftOrb = Brush.radialGradient(
                    colors = listOf(coolTint.copy(alpha = topAccentAlpha), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.width * 0.85f
                )
                val rightMidOrb = Brush.radialGradient(
                    colors = listOf(warmTint.copy(alpha = warmOrbAlpha), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.34f),
                    radius = size.width * 0.78f
                )
                val bottomLeftOrb = Brush.radialGradient(
                    colors = listOf(coolTint.copy(alpha = topAccentAlpha * 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.22f, size.height * 0.88f),
                    radius = size.width * 0.80f
                )
                onDrawBehind {
                    drawRect(brush = baseWash)
                    drawRect(brush = topLeftOrb)
                    drawRect(brush = rightMidOrb)
                    drawRect(brush = bottomLeftOrb)
                }
            }
    )
}

/**
 * Tier 1 tonal sheet supporting calm Soft Paper and restrained Liquid Glass.
 * Liquid Glass uses 0.5–0.6dp hair-fine specular rims and soft sheen (zero harsh plastic glare).
 * Soft Paper always uses shadowElevation = 0.dp and a crisp 0.8dp hairline.
 */
@Composable
fun LinkSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    strong: Boolean = true,
    tintOverride: Color? = null,
    borderColorOverride: Color? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val colors = LocalLinkColors.current
    val isGlass = colors.isGlass
    val isAmoled = colors.resolvedMode == ResolvedReadingMode.AMOLED

    val fillColor = when {
        tintOverride != null -> tintOverride
        isGlass && strong -> colors.glassSurfaceStrong
        isGlass -> colors.glassSurface
        strong -> colors.surfaceElevated
        else -> colors.surface
    }

    val borderStroke = when {
        borderColorOverride != null -> BorderStroke(if (isGlass) 0.6.dp else 0.8.dp, borderColorOverride)
        isGlass && isAmoled -> BorderStroke(
            width = 0.5.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.09f),
                    Color.White.copy(alpha = 0.045f),
                    Color.White.copy(alpha = 0.025f)
                )
            )
        )
        isGlass && colors.isDark -> BorderStroke(
            width = 0.6.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.07f),
                    Color.White.copy(alpha = 0.03f)
                )
            )
        )
        isGlass -> BorderStroke(
            width = 0.6.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.56f),
                    colors.outlineSoft.copy(alpha = 0.35f),
                    colors.outlineSoft.copy(alpha = 0.25f)
                )
            )
        )
        else -> BorderStroke(0.8.dp, colors.outlineSoft.copy(alpha = 0.82f))
    }

    val sheenModifier = if (isGlass) {
        val topAlpha = when {
            isAmoled -> 0.04f
            colors.isDark -> 0.07f
            else -> 0.18f
        }
        Modifier.drawWithCache {
            val topSheen = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = topAlpha),
                    Color.White.copy(alpha = topAlpha * 0.18f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = (size.height * 0.40f).coerceAtLeast(1f)
            )
            onDrawBehind {
                drawRect(brush = topSheen)
            }
        }
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.clip(shape),
        shape = shape,
        color = fillColor,
        border = borderStroke,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(modifier = sheenModifier) {
            content()
        }
    }
}
