package com.trcalled.linknotes.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.data.NoteMode

/**
 * Delicate 1.5dp corner architectural line-art watermarks authorized under
 * Tactile Sanctuary Craft (DESIGN.md v2.1). Drawn quietly in low-opacity ink
 * so surfaces feel like letterpress stationery without cluttering readability.
 */
@Composable
fun ModeCornerWatermark(
    mode: NoteMode,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (mode) {
            NoteMode.SERMON -> {
                // Architectural sanctuary roof & wide lectern silhouette
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.44f)
                }
                drawPath(roof, tint, style = stroke)
                // Cross beam centered softly above roof
                drawLine(tint, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.34f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.15f), Offset(w * 0.58f, h * 0.15f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                // Lectern desk & stepped pillar
                drawLine(tint, Offset(w * 0.24f, h * 0.58f), Offset(w * 0.76f, h * 0.58f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.43f, h * 0.58f), Offset(w * 0.39f, h * 0.88f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.57f, h * 0.58f), Offset(w * 0.61f, h * 0.88f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.28f, h * 0.88f), Offset(w * 0.72f, h * 0.88f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            NoteMode.CONFERENCE -> {
                // Layered notebook folios & quiet session arcs
                val front = Path().apply {
                    moveTo(w * 0.18f, h * 0.28f)
                    lineTo(w * 0.68f, h * 0.28f)
                    lineTo(w * 0.68f, h * 0.90f)
                    lineTo(w * 0.18f, h * 0.90f)
                    close()
                }
                drawPath(front, tint, style = stroke)
                val back = Path().apply {
                    moveTo(w * 0.34f, h * 0.28f)
                    lineTo(w * 0.34f, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.74f)
                    lineTo(w * 0.68f, h * 0.74f)
                }
                drawPath(back, tint, style = stroke)
                drawLine(tint, Offset(w * 0.30f, h * 0.48f), Offset(w * 0.56f, h * 0.48f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.30f, h * 0.64f), Offset(w * 0.52f, h * 0.64f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            NoteMode.BIBLE_STUDY -> {
                // Ribboned open Scripture wings
                val left = Path().apply {
                    moveTo(w * 0.10f, h * 0.30f)
                    cubicTo(w * 0.26f, h * 0.22f, w * 0.40f, h * 0.26f, w * 0.50f, h * 0.36f)
                    lineTo(w * 0.50f, h * 0.84f)
                    cubicTo(w * 0.38f, h * 0.75f, w * 0.24f, h * 0.72f, w * 0.10f, h * 0.78f)
                    close()
                }
                val right = Path().apply {
                    moveTo(w * 0.90f, h * 0.30f)
                    cubicTo(w * 0.74f, h * 0.22f, w * 0.60f, h * 0.26f, w * 0.50f, h * 0.36f)
                    lineTo(w * 0.50f, h * 0.84f)
                    cubicTo(w * 0.62f, h * 0.75f, w * 0.76f, h * 0.72f, w * 0.90f, h * 0.78f)
                    close()
                }
                drawPath(left, tint, style = stroke)
                drawPath(right, tint, style = stroke)
                // Bookmark ribbon
                val ribbon = Path().apply {
                    moveTo(w * 0.68f, h * 0.28f)
                    lineTo(w * 0.68f, h * 0.58f)
                    lineTo(w * 0.74f, h * 0.51f)
                    lineTo(w * 0.80f, h * 0.58f)
                    lineTo(w * 0.80f, h * 0.27f)
                }
                drawPath(ribbon, tint, style = stroke)
            }
            NoteMode.OUTLINE -> {
                // Balanced architectural outline hierarchy rules
                drawLine(tint, Offset(w * 0.14f, h * 0.24f), Offset(w * 0.24f, h * 0.24f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.24f), Offset(w * 0.88f, h * 0.24f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.28f, h * 0.46f), Offset(w * 0.34f, h * 0.46f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.44f, h * 0.46f), Offset(w * 0.88f, h * 0.46f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.28f, h * 0.66f), Offset(w * 0.34f, h * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.44f, h * 0.66f), Offset(w * 0.76f, h * 0.66f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.86f), Offset(w * 0.24f, h * 0.86f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.86f), Offset(w * 0.82f, h * 0.86f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            NoteMode.DEVOTION -> {
                // Quiet dawn horizon arc
                drawLine(tint, Offset(w * 0.12f, h * 0.76f), Offset(w * 0.88f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.48f),
                    size = Size(w * 0.52f, h * 0.52f),
                    style = stroke
                )
            }
        }
    }
}

/**
 * Subtle living sun/moon horizon arc for the Home time-of-day sanctuary header.
 */
@Composable
fun HorizonTimeGlyph(
    isEvening: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val horizonY = h * 0.72f

        // Quiet horizon rule
        drawLine(
            color = tint.copy(alpha = 0.55f),
            start = Offset(w * 0.08f, horizonY),
            end = Offset(w * 0.92f, horizonY),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )

        if (isEvening) {
            // Delicate crescent moon resting quietly above horizon
            val moon = Path().apply {
                moveTo(w * 0.58f, h * 0.18f)
                cubicTo(w * 0.40f, h * 0.20f, w * 0.34f, h * 0.42f, w * 0.46f, h * 0.56f)
                cubicTo(w * 0.56f, h * 0.64f, w * 0.70f, h * 0.58f, w * 0.74f, h * 0.46f)
                cubicTo(w * 0.60f, h * 0.50f, w * 0.48f, h * 0.38f, w * 0.58f, h * 0.18f)
                close()
            }
            drawPath(moon, color = tint, style = stroke)
        } else {
            // Warm sun dome rising smoothly above horizon
            drawArc(
                color = tint,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.28f, h * 0.36f),
                size = Size(w * 0.44f, h * 0.70f),
                style = stroke
            )
            // Three gentle minimal rays
            drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.24f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(tint.copy(alpha = 0.55f), Offset(w * 0.20f, h * 0.30f), Offset(w * 0.27f, h * 0.38f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(tint.copy(alpha = 0.55f), Offset(w * 0.80f, h * 0.30f), Offset(w * 0.73f, h * 0.38f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        }
    }
}
