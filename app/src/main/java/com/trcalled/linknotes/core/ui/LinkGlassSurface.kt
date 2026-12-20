package com.trcalled.linknotes.core.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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

/**
 * Tactile spring scale press feedback evaluated purely in the graphicsLayer Draw phase.
 */
@Composable
fun Modifier.tactileScaleClick(
    pressedScale: Float = 0.965f,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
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
 * Calm ambient gradient backdrop shown behind Liquid Glass screens.
 * Uses pure radial/linear gradients (no RenderEffect blur) so surfaces stay luminous and crisp on all API 26–35 devices.
 */
@Composable
fun AmbientSanctuaryBackdrop(
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    if (!colors.isGlass || colors.resolvedMode == ResolvedReadingMode.AMOLED) {
        return
    }
    val topAccentAlpha = if (colors.isDark) 0.22f else 0.16f
    val warmOrbAlpha = if (colors.isDark) 0.15f else 0.20f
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
                        warmTint.copy(alpha = warmOrbAlpha * 0.35f)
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
                    colors = listOf(coolTint.copy(alpha = topAccentAlpha * 0.65f), Color.Transparent),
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
 * Primary card container supporting calm Soft Paper and luminous Liquid Glass.
 * Liquid Glass intentionally avoids blur/shadowElevation/tonalElevation so translucent
 * cards never render a muddy "damp box" behind rounded edges.
 */
@Composable
fun LinkSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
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

    val borderStroke = when {
        borderColorOverride != null -> BorderStroke(if (isGlass) 0.8.dp else 1.dp, borderColorOverride)
        isGlass -> BorderStroke(
            width = 0.8.dp,
            brush = Brush.verticalGradient(
                colors = if (colors.isDark) {
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.03f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.56f),
                        colors.outlineSoft.copy(alpha = 0.36f)
                    )
                }
            )
        )
        else -> BorderStroke(1.dp, colors.outlineSoft)
    }

    val sheenModifier = if (isGlass) {
        Modifier.drawWithCache {
            val topSheen = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (colors.isDark) 0.09f else 0.44f),
                    Color.White.copy(alpha = if (colors.isDark) 0.02f else 0.08f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = size.height * 0.55f
            )
            val rimTint = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    colors.accent.copy(alpha = if (colors.isDark) 0.04f else 0.025f)
                )
            )
            onDrawBehind {
                drawRect(brush = topSheen)
                drawRect(brush = rimTint)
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
        shadowElevation = if (isGlass) 0.dp else shadowElevation,
        tonalElevation = 0.dp
    ) {
        Box(modifier = sheenModifier) {
            content()
        }
    }
}
