package com.trcalled.linknotes.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Cohesive bespoke 1.5dp-stroke 24×24 vector icon set for L∫NK.
 * Replaces generic Material/AI cliché glyphs (Spa lotus, AutoAwesome sparkles,
 * AutoFixHigh magic wand, LocalFireDepartment flame).
 */
object LinkIcons {

    private fun strokeVector(
        name: String,
        builder: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(builder).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.5f,
        pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData
        )
    }

    private fun ImageVector.Builder.filledStrokePath(
        strokeWidth: Float = 1.5f,
        pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData
        )
    }

    /** Open book with a quiet dawn arc above — replaces Icons.Outlined.Spa. */
    val DevotionDawn: ImageVector by lazy {
        strokeVector("DevotionDawn") {
            strokePath {
                // Quiet dawn horizon arc
                moveTo(8f, 9f)
                curveTo(8.8f, 6.6f, 10.3f, 5.5f, 12f, 5.5f)
                curveTo(13.7f, 5.5f, 15.2f, 6.6f, 16f, 9f)
                // Gentle vertical ray
                moveTo(12f, 3f)
                lineTo(12f, 3.6f)
                // Open book left page
                moveTo(3.5f, 12f)
                curveTo(6.2f, 11.4f, 9.6f, 11.8f, 12f, 13.5f)
                lineTo(12f, 19.5f)
                curveTo(9.4f, 18f, 6.2f, 17.7f, 3.5f, 18.2f)
                close()
                // Open book right page
                moveTo(20.5f, 12f)
                curveTo(17.8f, 11.4f, 14.4f, 11.8f, 12f, 13.5f)
                lineTo(12f, 19.5f)
                curveTo(14.6f, 18f, 17.8f, 17.7f, 20.5f, 18.2f)
                close()
            }
        }
    }

    /** Minimalist wide lectern with open Scripture resting on top — replaces tombstone-like arch. */
    val SermonPulpit: ImageVector by lazy {
        strokeVector("SermonPulpit") {
            strokePath {
                // Open Scripture book resting on the lectern
                moveTo(5.5f, 5.2f)
                curveTo(7.8f, 4.7f, 10.2f, 5.1f, 12f, 6.4f)
                curveTo(13.8f, 5.1f, 16.2f, 4.7f, 18.5f, 5.2f)
                lineTo(18.5f, 10.4f)
                lineTo(5.5f, 10.4f)
                close()
                // Center book spine
                moveTo(12f, 6.4f)
                lineTo(12f, 10.4f)
                // Wide slanted lectern desk lip
                moveTo(3.5f, 10.4f)
                lineTo(20.5f, 10.4f)
                lineTo(19.2f, 12.6f)
                lineTo(4.8f, 12.6f)
                close()
                // Narrow central lectern pillar
                moveTo(10.2f, 12.6f)
                lineTo(9.4f, 19.8f)
                moveTo(13.8f, 12.6f)
                lineTo(14.6f, 19.8f)
                // Stepped wide base
                moveTo(6.5f, 19.8f)
                lineTo(17.5f, 19.8f)
            }
        }
    }

    /** Overlapping notebook pages / gathering — replaces Icons.Outlined.Groups. */
    val Conference: ImageVector by lazy {
        strokeVector("Conference") {
            strokePath {
                // Front notebook sheet
                moveTo(5f, 6f)
                lineTo(14.5f, 6f)
                curveTo(15.3f, 6f, 16f, 6.7f, 16f, 7.5f)
                lineTo(16f, 19f)
                curveTo(16f, 19.8f, 15.3f, 20.5f, 14.5f, 20.5f)
                lineTo(5f, 20.5f)
                curveTo(4.2f, 20.5f, 3.5f, 19.8f, 3.5f, 19f)
                lineTo(3.5f, 7.5f)
                curveTo(3.5f, 6.7f, 4.2f, 6f, 5f, 6f)
                close()
                // Back gathering sheet offset
                moveTo(8.5f, 3.5f)
                lineTo(18.5f, 3.5f)
                curveTo(19.6f, 3.5f, 20.5f, 4.4f, 20.5f, 5.5f)
                lineTo(20.5f, 16.5f)
                // Subtle text rules inside front sheet
                moveTo(6.8f, 10.5f)
                lineTo(12.7f, 10.5f)
                moveTo(6.8f, 14f)
                lineTo(12.7f, 14f)
            }
        }
    }

    /** Ribboned open Scripture — replaces Icons.Outlined.AutoStories. */
    val BibleStudy: ImageVector by lazy {
        strokeVector("BibleStudy") {
            strokePath {
                moveTo(3.5f, 6.2f)
                curveTo(6.6f, 5.5f, 9.7f, 6f, 12f, 7.6f)
                lineTo(12f, 19.2f)
                curveTo(9.6f, 17.7f, 6.5f, 17.3f, 3.5f, 17.9f)
                close()
                moveTo(20.5f, 6.2f)
                curveTo(17.4f, 5.5f, 14.3f, 6f, 12f, 7.6f)
                lineTo(12f, 19.2f)
                curveTo(14.4f, 17.7f, 17.5f, 17.3f, 20.5f, 17.9f)
                close()
                // Quiet bookmark ribbon descending right page
                moveTo(15.6f, 6.3f)
                lineTo(15.6f, 12.6f)
                lineTo(16.9f, 11.4f)
                lineTo(18.2f, 12.6f)
                lineTo(18.2f, 5.9f)
            }
        }
    }

    /** Indented editorial outline rules — replaces Icons.Outlined.FormatListNumbered. */
    val OutlineRules: ImageVector by lazy {
        strokeVector("OutlineRules") {
            strokePath {
                // Top-level rules
                moveTo(4f, 6.5f)
                lineTo(5.6f, 6.5f)
                moveTo(8.5f, 6.5f)
                lineTo(20f, 6.5f)
                // Sub-point indented
                moveTo(11f, 12f)
                lineTo(20f, 12f)
                moveTo(7.8f, 12f)
                lineTo(8.4f, 12f)
                // Second top-level rule
                moveTo(4f, 17.5f)
                lineTo(5.6f, 17.5f)
                moveTo(8.5f, 17.5f)
                lineTo(18f, 17.5f)
            }
        }
    }

    /** Quiet oil lamp & gentle flame — replaces Icons.Outlined.AutoAwesome AI sparkles. */
    val TestimonyLamp: ImageVector by lazy {
        strokeVector("TestimonyLamp") {
            strokePath {
                // Quiet flame teardrop
                moveTo(12f, 3.8f)
                curveTo(13.6f, 6.1f, 14.3f, 7.6f, 13.7f, 9f)
                curveTo(13.2f, 10f, 12.6f, 10.4f, 12f, 10.4f)
                curveTo(11.4f, 10.4f, 10.8f, 10f, 10.3f, 9f)
                curveTo(9.7f, 7.6f, 10.4f, 6.1f, 12f, 3.8f)
                close()
                // Oil lamp vessel
                moveTo(5.5f, 13.5f)
                lineTo(18.5f, 13.5f)
                curveTo(18.1f, 16.8f, 15.6f, 18.8f, 12f, 18.8f)
                curveTo(8.4f, 18.8f, 5.9f, 16.8f, 5.5f, 13.5f)
                close()
                // Subtle spout handle & base
                moveTo(18.4f, 13.5f)
                lineTo(20.5f, 12.2f)
                moveTo(9f, 20.5f)
                lineTo(15f, 20.5f)
            }
        }
    }

    /** Editorial alignment & pen rule — replaces Icons.Outlined.AutoFixHigh magic wand. */
    val TidyFormat: ImageVector by lazy {
        strokeVector("TidyFormat") {
            strokePath {
                // Clean aligned text lines
                moveTo(4f, 6.5f)
                lineTo(15f, 6.5f)
                moveTo(4f, 11.5f)
                lineTo(12.5f, 11.5f)
                moveTo(4f, 16.5f)
                lineTo(10f, 16.5f)
                // Quiet fountain pen diagonal on right
                moveTo(14.2f, 18.8f)
                lineTo(19.6f, 10.2f)
                lineTo(20.5f, 11f)
                lineTo(15.2f, 19.6f)
                lineTo(13.2f, 20.4f)
                close()
            }
        }
    }

    /** Quiet day-arc seal ring — replaces Icons.Outlined.LocalFireDepartment flame. */
    val StreakArc: ImageVector by lazy {
        strokeVector("StreakArc") {
            strokePath {
                moveTo(12f, 3.8f)
                curveTo(16.5f, 3.8f, 20.2f, 7.5f, 20.2f, 12f)
                curveTo(20.2f, 16.5f, 16.5f, 20.2f, 12f, 20.2f)
                curveTo(7.5f, 20.2f, 3.8f, 16.5f, 3.8f, 12f)
                curveTo(3.8f, 9.6f, 4.9f, 7.4f, 6.6f, 5.9f)
                // Quiet center dot mark
                moveTo(12f, 11.6f)
                lineTo(12f, 12.4f)
            }
        }
    }

    /** Minimalist sanctuary home icon for bottom bar / rail. */
    val NavHome: ImageVector by lazy {
        strokeVector("NavHome") {
            strokePath {
                moveTo(4f, 10.6f)
                lineTo(12f, 4.2f)
                lineTo(20f, 10.6f)
                moveTo(6.2f, 9.5f)
                lineTo(6.2f, 19.5f)
                lineTo(17.8f, 19.5f)
                lineTo(17.8f, 9.5f)
                moveTo(10f, 19.5f)
                lineTo(10f, 14.5f)
                curveTo(10f, 13.4f, 10.9f, 12.8f, 12f, 12.8f)
                curveTo(13.1f, 12.8f, 14f, 13.4f, 14f, 14.5f)
                lineTo(14f, 19.5f)
            }
        }
    }

    /** Minimalist open notebook library icon. */
    val NavLibrary: ImageVector by lazy {
        strokeVector("NavLibrary") {
            strokePath {
                moveTo(4.2f, 5.8f)
                curveTo(7f, 5.2f, 9.8f, 5.7f, 12f, 7.2f)
                lineTo(12f, 19f)
                curveTo(9.8f, 17.6f, 7f, 17.2f, 4.2f, 17.8f)
                close()
                moveTo(19.8f, 5.8f)
                curveTo(17f, 5.2f, 14.2f, 5.7f, 12f, 7.2f)
                lineTo(12f, 19f)
                curveTo(14.2f, 17.6f, 17f, 17.2f, 19.8f, 17.8f)
                close()
            }
        }
    }

    /** Minimalist open notebook library icon (filled active state). */
    val NavLibraryFilled: ImageVector by lazy {
        strokeVector("NavLibraryFilled") {
            filledStrokePath {
                moveTo(4.2f, 5.8f)
                curveTo(7f, 5.2f, 9.8f, 5.7f, 12f, 7.2f)
                lineTo(12f, 19f)
                curveTo(9.8f, 17.6f, 7f, 17.2f, 4.2f, 17.8f)
                close()
                moveTo(19.8f, 5.8f)
                curveTo(17f, 5.2f, 14.2f, 5.7f, 12f, 7.2f)
                lineTo(12f, 19f)
                curveTo(14.2f, 17.6f, 17f, 17.2f, 19.8f, 17.8f)
                close()
            }
        }
    }

    /** Minimalist folded hands / quiet heart-vessel prayer icon. */
    val NavPrayers: ImageVector by lazy {
        strokeVector("NavPrayers") {
            strokePath {
                moveTo(12f, 19.6f)
                curveTo(12f, 19.6f, 4.5f, 14.8f, 4.5f, 9.5f)
                curveTo(4.5f, 6.8f, 6.6f, 4.8f, 9.1f, 4.8f)
                curveTo(10.5f, 4.8f, 11.4f, 5.6f, 12f, 6.7f)
                curveTo(12.6f, 5.6f, 13.5f, 4.8f, 14.9f, 4.8f)
                curveTo(17.4f, 4.8f, 19.5f, 6.8f, 19.5f, 9.5f)
                curveTo(19.5f, 14.8f, 12f, 19.6f, 12f, 19.6f)
                close()
            }
        }
    }

    /** Minimalist heart-vessel prayer icon (filled active state). */
    val NavPrayersFilled: ImageVector by lazy {
        strokeVector("NavPrayersFilled") {
            filledStrokePath {
                moveTo(12f, 19.6f)
                curveTo(12f, 19.6f, 4.5f, 14.8f, 4.5f, 9.5f)
                curveTo(4.5f, 6.8f, 6.6f, 4.8f, 9.1f, 4.8f)
                curveTo(10.5f, 4.8f, 11.4f, 5.6f, 12f, 6.7f)
                curveTo(12.6f, 5.6f, 13.5f, 4.8f, 14.9f, 4.8f)
                curveTo(17.4f, 4.8f, 19.5f, 6.8f, 19.5f, 9.5f)
                curveTo(19.5f, 14.8f, 12f, 19.6f, 12f, 19.6f)
                close()
            }
        }
    }

    /** Minimalist editorial sliders icon for settings. */
    val NavSettings: ImageVector by lazy {
        strokeVector("NavSettings") {
            strokePath {
                moveTo(4f, 7.5f)
                lineTo(14f, 7.5f)
                moveTo(18f, 7.5f)
                lineTo(20f, 7.5f)
                moveTo(16f, 5.5f)
                curveTo(17.1f, 5.5f, 18f, 6.4f, 18f, 7.5f)
                curveTo(18f, 8.6f, 17.1f, 9.5f, 16f, 9.5f)
                curveTo(14.9f, 9.5f, 14f, 8.6f, 14f, 7.5f)
                curveTo(14f, 6.4f, 14.9f, 5.5f, 16f, 5.5f)
                close()

                moveTo(4f, 16.5f)
                lineTo(6.5f, 16.5f)
                moveTo(10.5f, 16.5f)
                lineTo(20f, 16.5f)
                moveTo(8.5f, 14.5f)
                curveTo(9.6f, 14.5f, 10.5f, 15.4f, 10.5f, 16.5f)
                curveTo(10.5f, 17.6f, 9.6f, 18.5f, 8.5f, 18.5f)
                curveTo(7.4f, 18.5f, 6.5f, 17.6f, 6.5f, 16.5f)
                curveTo(6.5f, 15.4f, 7.4f, 14.5f, 8.5f, 14.5f)
                close()
            }
        }
    }
}
