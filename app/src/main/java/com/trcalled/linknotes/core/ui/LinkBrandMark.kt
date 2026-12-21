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
 * Rendered strictly as a clean, balanced calligraphic S-curve with zero
 * intersecting crossbar inside the stem so `L∫NK` always reads unambiguously
 * as LINK (never `LfNK`). An optional detached accent dot may float cleanly
 * above the upper curve without ever touching or crossing the stem.
 */
@Composable
fun LinkIntegralMark(
    modifier: Modifier = Modifier,
    color: Color = LocalLinkColors.current.accent,
    beadColor: Color = color,
    showBead: Boolean = false,
    strokeScale: Float = 1f,
    drawProgress: Float = 1f,
    beadProgress: Float = 1f
) {
    Canvas(modifier = modifier) {
        drawCalligraphicIntegral(
            color = color,
            beadColor = beadColor,
            showBead = showBead,
            strokeScale = strokeScale,
            drawProgress = drawProgress.coerceIn(0f, 1f),
            beadProgress = beadProgress.coerceIn(0f, 1f)
        )
    }
}

internal fun DrawScope.drawCalligraphicIntegral(
    color: Color,
    beadColor: Color = color,
    showBead: Boolean = false,
    strokeScale: Float = 1f,
    drawProgress: Float = 1f,
    beadProgress: Float = 1f
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Balanced broad-nib calligraphic S-curve: clean upper curl, slender spine,
    // symmetrical lower counter-curl. Never intersects any horizontal bar.
    val spinePath = Path().apply {
        moveTo(w * 0.78f, h * 0.16f)
        cubicTo(
            w * 0.64f, h * 0.06f,
            w * 0.52f, h * 0.14f,
            w * 0.51f, h * 0.34f
        )
        cubicTo(
            w * 0.50f, h * 0.50f,
            w * 0.49f, h * 0.64f,
            w * 0.47f, h * 0.76f
        )
        cubicTo(
            w * 0.44f, h * 0.90f,
            w * 0.33f, h * 0.95f,
            w * 0.20f, h * 0.85f
        )
    }

    val baseStroke = (w * 0.12f).coerceAtLeast(1.1.dp.toPx()) * strokeScale

    if (drawProgress > 0f) {
        if (drawProgress >= 0.999f) {
            drawPath(
                path = spinePath,
                color = color,
                style = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Subtle calligraphic thickening along the middle downstroke (nib swell)
            val swellPath = Path().apply {
                moveTo(w * 0.525f, h * 0.24f)
                cubicTo(
                    w * 0.505f, h * 0.38f,
                    w * 0.495f, h * 0.56f,
                    w * 0.472f, h * 0.72f
                )
            }
            drawPath(
                path = swellPath,
                color = color,
                style = Stroke(width = baseStroke * 1.32f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            val pm = PathMeasure().apply { setPath(spinePath, false) }
            val segment = Path()
            pm.getSegment(0f, pm.length * drawProgress, segment, true)
            drawPath(
                path = segment,
                color = color,
                style = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }

    // Subtle detached accent dot floating cleanly above the curve (never touching the stem)
    if (showBead && beadProgress > 0f) {
        val beadRadius = (w * 0.068f).coerceIn(1.2.dp.toPx(), 2.4.dp.toPx()) * beadProgress
        drawCircle(
            color = beadColor.copy(alpha = beadColor.alpha * beadProgress),
            radius = beadRadius,
            center = Offset(w * 0.57f, h * 0.045f)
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
    val markWidth: Dp = with(density) { (fontSize * 0.54f).toDp() }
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
            beadColor = markColor,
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
    val hairlineColor = colors.outlineSoft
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
