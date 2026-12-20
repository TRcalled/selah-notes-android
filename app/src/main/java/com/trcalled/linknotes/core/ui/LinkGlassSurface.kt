package com.trcalled.linknotes.core.ui

import android.os.Build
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
import androidx.compose.ui.draw.blur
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
 * Subtle warm sanctuary radial wash rendered strictly on a background layer.
 * Uses Android 12+ RenderEffect blur only on this background orb layer so foreground text stays crisp.
 */
@Composable
fun AmbientSanctuaryBackdrop(
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    if (!colors.isGlass || colors.resolvedMode == ResolvedReadingMode.AMOLED) {
        return
    }
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val orbAlpha = if (colors.isDark) 0.24f else 0.30f
    val warmTint = if (colors.isDark) Color(0xFFD8B888) else Color(0xFFEBD7B8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (supportsBlur) Modifier.blur(48.dp) else Modifier)
            .drawWithCache {
                val topLeftBrush = Brush.radialGradient(
                    colors = listOf(colors.accent.copy(alpha = orbAlpha), Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.10f),
                    radius = size.width * 0.72f
                )
                val rightMidBrush = Brush.radialGradient(
                    colors = listOf(warmTint.copy(alpha = orbAlpha * 0.85f), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.32f),
                    radius = size.width * 0.65f
                )
                val bottomBrush = Brush.radialGradient(
                    colors = listOf(colors.accent.copy(alpha = orbAlpha * 0.65f), Color.Transparent),
                    center = Offset(size.width * 0.36f, size.height * 0.86f),
                    radius = size.width * 0.70f
                )
                onDrawBehind {
                    drawRect(brush = topLeftBrush)
                    drawRect(brush = rightMidBrush)
                    drawRect(brush = bottomBrush)
                }
            }
    )
}

/**
 * Primary surface card supporting both calm Soft Paper and frosted Liquid Glass aesthetics.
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
        borderColorOverride != null -> BorderStroke(1.dp, borderColorOverride)
        isGlass -> BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.glassHighlight,
                    colors.outlineSoft.copy(alpha = if (colors.isDark) 0.55f else 0.70f),
                    colors.glassHighlight.copy(alpha = if (colors.isDark) 0.14f else 0.45f)
                )
            )
        )
        else -> BorderStroke(1.dp, colors.outlineSoft)
    }

    val sheenModifier = if (isGlass) {
        Modifier.drawWithCache {
            val sheen = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (colors.isDark) 0.07f else 0.34f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = size.height * 0.42f
            )
            onDrawBehind {
                drawRect(brush = sheen)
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
        shadowElevation = if (isGlass && colors.resolvedMode != ResolvedReadingMode.AMOLED) {
            maxOf(shadowElevation, 2.dp)
        } else {
            shadowElevation
        }
    ) {
        Box(modifier = sheenModifier) {
            content()
        }
    }
}
