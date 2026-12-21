package com.trcalled.linknotes.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom living 1.5dp-stroke navigation icons for L∫NK's floating Sanctuary Glass bar
 * and tablet NavigationRail. Every transition uses calm LinkEaseOut (CubicBezier(0.22, 1, 0.36, 1))
 * over 240–300ms with zero bouncy springs.
 */
@Composable
fun AnimatedNavHomeIcon(
    selected: Boolean,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    val reduceMotion = LocalReduceMotion.current
    val duration = if (reduceMotion) 0 else 280
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_home_tint"
    )
    val strokePulse = remember { Animatable(if (selected) 1f else 0.88f) }
    val scalePulse = remember { Animatable(1f) }
    val dotProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_home_dot"
    )

    LaunchedEffect(selected, reduceMotion) {
        if (selected && !reduceMotion) {
            strokePulse.snapTo(0.32f)
            strokePulse.animateTo(1f, tween(300, easing = LinkEaseOutQuart))
        } else {
            strokePulse.snapTo(1f)
        }
    }
    LaunchedEffect(selected, reduceMotion) {
        if (selected && !reduceMotion) {
            scalePulse.animateTo(1.09f, tween(130, easing = LinkEaseOutQuart))
            scalePulse.animateTo(1f, tween(170, easing = LinkEaseOutQuart))
        } else {
            scalePulse.snapTo(1f)
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scalePulse.value
                scaleY = scalePulse.value
            }
            .then(
                if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
                else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 1.65.dp.toPx()

        // Clean calligraphic ∫ S-curve (zero crossbar inside stem!)
        val spine = Path().apply {
            moveTo(w * 0.72f, h * 0.22f)
            cubicTo(
                w * 0.60f, h * 0.12f,
                w * 0.51f, h * 0.18f,
                w * 0.50f, h * 0.37f
            )
            cubicTo(
                w * 0.495f, h * 0.52f,
                w * 0.49f, h * 0.66f,
                w * 0.47f, h * 0.78f
            )
            cubicTo(
                w * 0.44f, h * 0.90f,
                w * 0.35f, h * 0.94f,
                w * 0.25f, h * 0.85f
            )
        }

        // Faint resting ghost trace when animating draw-in
        if (strokePulse.value < 0.99f) {
            drawPath(
                path = spine,
                color = animatedTint.copy(alpha = 0.22f),
                style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val pm = PathMeasure().apply { setPath(spine, false) }
        val seg = Path()
        pm.getSegment(0f, pm.length * strokePulse.value.coerceIn(0f, 1f), seg, true)
        drawPath(
            path = seg,
            color = animatedTint,
            style = Stroke(
                width = if (selected) strokeW * 1.15f else strokeW,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Subtle detached accent dot cleanly above curve on active state
        if (dotProgress > 0.01f) {
            drawCircle(
                color = animatedTint.copy(alpha = dotProgress * 0.92f),
                radius = 1.4.dp.toPx() * dotProgress,
                center = Offset(w * 0.57f, h * 0.10f)
            )
        }
    }
}

@Composable
fun AnimatedNavLibraryIcon(
    selected: Boolean,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    val reduceMotion = LocalReduceMotion.current
    val duration = if (reduceMotion) 0 else 280
    val openProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_library_open"
    )
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_library_tint"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
                else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 1.5.dp.toPx()

        // Smoothly opens the book wings wider & curves the pages gently when selected
        val spread = 0.24f + 0.12f * openProgress
        val archLift = 0.06f + 0.07f * openProgress
        val spineTopY = h * (0.31f + 0.03f * openProgress)
        val spineBottomY = h * 0.80f
        val leftX = w * (0.50f - spread)
        val rightX = w * (0.50f + spread)
        val outerTopY = h * (0.28f - 0.06f * openProgress)
        val outerBottomY = h * (0.76f - 0.03f * openProgress)

        val leftPage = Path().apply {
            moveTo(leftX, outerTopY)
            cubicTo(
                w * 0.34f, outerTopY - h * archLift,
                w * 0.43f, spineTopY - h * archLift * 0.6f,
                w * 0.50f, spineTopY
            )
            lineTo(w * 0.50f, spineBottomY)
            cubicTo(
                w * 0.42f, spineBottomY - h * 0.07f,
                w * 0.33f, outerBottomY - h * 0.03f,
                leftX, outerBottomY
            )
            close()
        }

        val rightPage = Path().apply {
            moveTo(rightX, outerTopY)
            cubicTo(
                w * 0.66f, outerTopY - h * archLift,
                w * 0.57f, spineTopY - h * archLift * 0.6f,
                w * 0.50f, spineTopY
            )
            lineTo(w * 0.50f, spineBottomY)
            cubicTo(
                w * 0.58f, spineBottomY - h * 0.07f,
                w * 0.67f, outerBottomY - h * 0.03f,
                rightX, outerBottomY
            )
            close()
        }

        // Soft inner wash when opened
        if (openProgress > 0.02f) {
            drawPath(leftPage, color = animatedTint.copy(alpha = 0.14f * openProgress))
            drawPath(rightPage, color = animatedTint.copy(alpha = 0.14f * openProgress))
        }

        drawPath(
            path = leftPage,
            color = animatedTint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = rightPage,
            color = animatedTint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Subtle printed lines fanning visible as the book opens
        if (openProgress > 0.15f) {
            val lineAlpha = ((openProgress - 0.15f) / 0.85f).coerceIn(0f, 1f) * 0.85f
            val lineStroke = 1.1.dp.toPx()
            drawLine(
                color = animatedTint.copy(alpha = lineAlpha),
                start = Offset(leftX + w * 0.07f, h * 0.44f),
                end = Offset(w * 0.44f, h * 0.46f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = animatedTint.copy(alpha = lineAlpha),
                start = Offset(leftX + w * 0.07f, h * 0.58f),
                end = Offset(w * 0.43f, h * 0.60f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = animatedTint.copy(alpha = lineAlpha),
                start = Offset(w * 0.56f, h * 0.46f),
                end = Offset(rightX - w * 0.07f, h * 0.44f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = animatedTint.copy(alpha = lineAlpha),
                start = Offset(w * 0.57f, h * 0.60f),
                end = Offset(rightX - w * 0.07f, h * 0.58f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun AnimatedNavPrayersIcon(
    selected: Boolean,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    val reduceMotion = LocalReduceMotion.current
    val duration = if (reduceMotion) 0 else 280
    val fillProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_prayers_fill"
    )
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_prayers_tint"
    )
    val calmPulse = remember { Animatable(1f) }
    LaunchedEffect(selected, reduceMotion) {
        if (selected && !reduceMotion) {
            calmPulse.animateTo(1.11f, tween(140, easing = LinkEaseOutQuart))
            calmPulse.animateTo(1f, tween(180, easing = LinkEaseOutQuart))
        } else {
            calmPulse.snapTo(1f)
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = calmPulse.value
                scaleY = calmPulse.value
            }
            .then(
                if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
                else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 1.5.dp.toPx()

        val heart = Path().apply {
            moveTo(w * 0.50f, h * 0.82f)
            cubicTo(w * 0.50f, h * 0.82f, w * 0.17f, h * 0.62f, w * 0.17f, h * 0.39f)
            cubicTo(w * 0.17f, h * 0.27f, w * 0.27f, h * 0.19f, w * 0.38f, h * 0.19f)
            cubicTo(w * 0.44f, h * 0.19f, w * 0.48f, h * 0.23f, w * 0.50f, h * 0.28f)
            cubicTo(w * 0.52f, h * 0.23f, w * 0.56f, h * 0.19f, w * 0.62f, h * 0.19f)
            cubicTo(w * 0.73f, h * 0.19f, w * 0.83f, h * 0.27f, w * 0.83f, h * 0.39f)
            cubicTo(w * 0.83f, h * 0.62f, w * 0.50f, h * 0.82f, w * 0.50f, h * 0.82f)
            close()
        }

        if (fillProgress > 0.01f) {
            drawPath(
                path = heart,
                color = animatedTint.copy(alpha = 0.28f + 0.62f * fillProgress)
            )
        }
        drawPath(
            path = heart,
            color = animatedTint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun AnimatedNavSettingsIcon(
    selected: Boolean,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    val reduceMotion = LocalReduceMotion.current
    val duration = if (reduceMotion) 0 else 300
    val dialAngle by animateFloatAsState(
        targetValue = if (selected) 45f else 0f,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_settings_angle"
    )
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(duration, easing = LinkEaseOutQuart),
        label = "nav_settings_tint"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
                else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val strokeW = 1.5.dp.toPx()
        val ringRadius = w * 0.22f
        val innerTick = w * 0.31f
        val outerTick = w * 0.40f

        rotate(degrees = dialAngle, pivot = Offset(cx, cy)) {
            drawCircle(
                color = animatedTint,
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = strokeW)
            )
            // Six balanced sanctuary dial ticks
            for (i in 0 until 6) {
                val rad = (i * 60.0) * PI / 180.0
                val sx = cx + (cos(rad) * innerTick).toFloat()
                val sy = cy + (sin(rad) * innerTick).toFloat()
                val ex = cx + (cos(rad) * outerTick).toFloat()
                val ey = cy + (sin(rad) * outerTick).toFloat()
                drawLine(
                    color = animatedTint,
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }

        // Subtle center jewel dot when active
        if (selected) {
            drawCircle(
                color = animatedTint.copy(alpha = 0.85f),
                radius = 1.5.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}
