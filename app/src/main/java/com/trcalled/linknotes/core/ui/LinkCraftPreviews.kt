package com.trcalled.linknotes.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.theme.LinkNotesTheme
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.SurfaceLook
import com.trcalled.linknotes.core.theme.ThemeSettings

@Composable
private fun BrandSystemPreviewBody() {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinkWordmark(fontSize = 30.sp, showBead = true)
        Text(
            text = "JESUS CHRIST  ·  COLOSSIANS 1:17",
            style = styles.editorialKicker,
            color = colors.accentText
        )
        Text(
            text = "“He is before all things, and in Him all things hold together.”",
            style = styles.scriptureQuote,
            color = colors.inkPrimary
        )
        IntegralChapterDivider()
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(LinkIcons.DevotionDawn, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.SermonPulpit, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.Conference, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.BibleStudy, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.OutlineRules, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.TestimonyLamp, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.TidyFormat, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Icon(LinkIcons.StreakArc, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
        }
        Text(
            text = "100% offline-first · Newsreader / Literata / Plus Jakarta Sans / JetBrains Mono",
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkMuted
        )
    }
}

@Preview(name = "Warm Paper — Human Craft", showBackground = true)
@Composable
private fun PreviewWarmPaperBrandSystem() {
    LinkNotesTheme(
        settings = ThemeSettings(readingMode = ReadingMode.WARM_PAPER, surfaceLook = SurfaceLook.LIQUID_GLASS),
        reduceMotion = false
    ) {
        BrandSystemPreviewBody()
    }
}

@Preview(name = "Night Vellum — Human Craft", showBackground = true)
@Composable
private fun PreviewNightVellumBrandSystem() {
    LinkNotesTheme(
        settings = ThemeSettings(readingMode = ReadingMode.NIGHT_VELLUM, surfaceLook = SurfaceLook.LIQUID_GLASS),
        reduceMotion = false
    ) {
        BrandSystemPreviewBody()
    }
}

@Preview(name = "AMOLED Sanctuary — Human Craft", showBackground = true)
@Composable
private fun PreviewAmoledBrandSystem() {
    LinkNotesTheme(
        settings = ThemeSettings(readingMode = ReadingMode.AMOLED, surfaceLook = SurfaceLook.LIQUID_GLASS),
        reduceMotion = false
    ) {
        BrandSystemPreviewBody()
    }
}
