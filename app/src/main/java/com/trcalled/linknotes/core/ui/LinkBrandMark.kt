package com.trcalled.linknotes.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily

/**
 * Custom calligraphic `∫` (integral) mark representing Colossians 1:17:
 * "He is before all things, and in Him all things hold together."
 *
 * Replaces raw Unicode U+222B across all visual brand surfaces with asymmetric
 * broad-nib cubic curves, a whisper crossbar (~32% from top), and an optional
 * crown/star ink bead at larger sizes (> 18dp).
 */
@Composable
fun LinkIntegralMark(
    modifier: Modifier = Modifier,
    color: Color = LocalLinkColors.current.accent,
    beadColor: Color = color,
    showCrossbar: Boolean = true,
    showBead: Boolean = false,
    strokeScale: Float = 1f,
    drawProgress: Float = 1f,
    crossProgress: Float = 1f,
    beadProgress: Float = 1f,
    glowColor: Color? = null
) {
    Canvas(modifier = modifier) {
        drawCalligraphicIntegral(
            color = color,
            beadColor = beadColor,
            showCrossbar = showCrossbar,
            showBead = showBead,
            strokeScale = strokeScale,
            drawProgress = drawProgress.coerceIn(0f, 1f),
            crossProgress = crossProgress.coerceIn(0f, 1f),
            beadProgress = beadProgress.coerceIn(0f, 1f),
            glowColor = glowColor
        )
    }
}

internal fun DrawScope.drawCalligraphicIntegral(
    color: Color,
    beadColor: Color = color,
    showCrossbar: Boolean = true,
    showBead: Boolean = false,
    strokeScale: Float = 1f,
    drawProgress: Float = 1f,
    crossProgress: Float = 1f,
    beadProgress: Float = 1f,
    glowColor: Color? = null
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Asymmetric broad-nib path: right-leaning upper finial curl, slender spine,
    // balanced lower counter-curl (~32° pen cant feel).
    val spinePath = Path().apply {
        moveTo(w * 0.80f, h * 0.13f)
        cubicTo(
            w * 0.62f, h * 0.03f,
            w * 0.50f, h * 0.13f,
            w * 0.51f, h * 0.34f
        )
        cubicTo(
            w * 0.52f, h * 0.50f,
            w * 0.49f, h * 0.63f,
            w * 0.47f, h * 0.74f
        )
        cubicTo(
            w * 0.45f, h * 0.90f,
            w * 0.33f, h * 0.97f,
            w * 0.18f, h * 0.87f
        )
    }

    val baseStroke = (w * 0.115f).coerceAtLeast(1.1.dp.toPx()) * strokeScale

    if (drawProgress > 0f) {
        if (drawProgress >= 0.999f) {
            if (glowColor != null) {
                drawPath(
                    path = spinePath,
                    color = glowColor,
                    style = Stroke(width = baseStroke * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            drawPath(
                path = spinePath,
                color = color,
                style = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Subtle calligraphic thickening along the middle downstroke (nib swell)
            val swellPath = Path().apply {
                moveTo(w * 0.54f, h * 0.22f)
                cubicTo(
                    w * 0.51f, h * 0.36f,
                    w * 0.50f, h * 0.55f,
                    w * 0.47f, h * 0.72f
                )
            }
            drawPath(
                path = swellPath,
                color = color,
                style = Stroke(width = baseStroke * 1.38f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            val pm = PathMeasure().apply { setPath(spinePath, false) }
            val segment = Path()
            pm.getSegment(0f, pm.length * drawProgress, segment, true)
            if (glowColor != null) {
                drawPath(
                    path = segment,
                    color = glowColor.copy(alpha = glowColor.alpha * drawProgress),
                    style = Stroke(width = baseStroke * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            drawPath(
                path = segment,
                color = color,
                style = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }

    // Whisper crossbar at ~32% from top — ~38% of mark width, rounded ink terminals
    if (showCrossbar && crossProgress > 0f) {
        val crossY = h * 0.33f
        val crossHalfW = w * 0.19f * crossProgress
        val crossCenterX = w * 0.515f
        val crossWidth = (baseStroke * 0.52f).coerceIn(0.85.dp.toPx(), 1.4.dp.toPx())
        drawLine(
            color = color.copy(alpha = color.alpha * 0.88f * crossProgress),
            start = Offset(crossCenterX - crossHalfW, crossY),
            end = Offset(crossCenterX + crossHalfW, crossY),
            strokeWidth = crossWidth,
            cap = StrokeCap.Round
        )
    }

    // Subtle crown/star ink bead at upper finial tip (omitted on micro marks <= 18dp)
    if (showBead && beadProgress > 0f) {
        val beadRadius = (w * 0.068f).coerceIn(1.2.dp.toPx(), 2.4.dp.toPx()) * beadProgress
        drawCircle(
            color = beadColor.copy(alpha = beadColor.alpha * beadProgress),
            radius = beadRadius,
            center = Offset(w * 0.84f, h * 0.11f)
        )
    }
}

/**
 * Unified optical wordmark locking Newsreader SemiBold `L` + custom calligraphic
 * `LinkIntegralMark` + `NK` to consistent cap height and baseline everywhere.
 */
@Composable
fun LinkWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 25.sp,
    letterSpacing: TextUnit = 1.4.sp,
    color: Color = LocalLinkColors.current.inkPrimary,
    markColor: Color = LocalLinkColors.current.accent,
    showBead: Boolean = false
) {
    val density = LocalDensity.current
    val markHeight: Dp = with(density) { (fontSize * 1.18f).toDp() }
    val markWidth: Dp = with(density) { (fontSize * 0.56f).toDp() }
    val isLarge = markHeight > 18.dp

    Row(
        modifier = modifier.semantics { contentDescription = "L∫NK" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "L",
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            lineHeight = fontSize,
            letterSpacing = letterSpacing,
            color = color
        )
        LinkIntegralMark(
            color = markColor,
            beadColor = if (LocalLinkColors.current.isDark) Color(0xFFE0C28C) else Color(0xFFD9B277),
            showCrossbar = true,
            showBead = showBead && isLarge,
            modifier = Modifier
                .padding(horizontal = 0.5.dp)
                .offset(y = (-0.5).dp)
                .size(width = markWidth, height = markHeight)
        )
        Text(
            text = "NK",
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            lineHeight = fontSize,
            letterSpacing = letterSpacing,
            color = color
        )
    }
}

/**
 * Artisanal chapter transition divider: centered 12dp calligraphic `∫` (42% muted,
 * zero crossbar clutter) flanked by two fading 0.8dp hairlines with 12dp gaps.
 * Use sparingly (1–2 per screen for major chapter breaks only).
 */
@Composable
fun IntegralChapterDivider(
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val hairlineColor = colors.outlineSoft.copy(alpha = 0.65f)
    val glyphColor = colors.inkMuted.copy(alpha = 0.42f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.8.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, hairlineColor)
                    )
                )
        )
        Spacer(modifier = Modifier.width(12.dp))
        LinkIntegralMark(
            color = glyphColor,
            showCrossbar = false,
            showBead = false,
            strokeScale = 1.08f,
            modifier = Modifier.size(width = 7.dp, height = 12.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.8.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(hairlineColor, Color.Transparent)
                    )
                )
        )
    }
}
