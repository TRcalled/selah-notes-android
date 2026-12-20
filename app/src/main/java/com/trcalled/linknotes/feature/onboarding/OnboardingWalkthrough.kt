package com.trcalled.linknotes.feature.onboarding

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.theme.READING_MEASURE_MAX_WIDTH
import com.trcalled.linknotes.core.ui.AmbientSanctuaryBackdrop
import com.trcalled.linknotes.core.ui.IntegralChapterDivider
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.LinkWordmark
import kotlinx.coroutines.launch

const val LINK_GITHUB_REPO_URL = "https://github.com/TRcalled/selah-notes-android"

private data class OnboardingPage(
    val icon: ImageVector,
    val kicker: String,
    val title: String,
    val body: String,
    val footnote: String,
    val showDimPreview: Boolean = false,
    val showGitHubLink: Boolean = false
)

private val onboardingPages = listOf(
    OnboardingPage(
        icon = LinkIcons.DevotionDawn,
        kicker = "SANCTUARY NOTEBOOK",
        title = "Life Is Nothing without the King",
        body = "A calm, offline-first notebook built so you can listen deeply in church, reflect peacefully, and stay focused on Christ — with no ads or accounts.",
        footnote = "Warm Paper  ·  Night Vellum  ·  Dim Sanctuary",
        showDimPreview = true
    ),
    OnboardingPage(
        icon = LinkIcons.BibleStudy,
        kicker = "FIVE NOTE STYLES",
        title = "A quiet home for every gathering",
        body = "Start a Personal Devotion with a photo-proof mentor check-in, take live Church Sermon notes, or structure Bible Study and teaching outlines in one tap.",
        footnote = "Devotion  ·  Sermon  ·  Conference  ·  Study  ·  Outline"
    ),
    OnboardingPage(
        icon = LinkIcons.TidyFormat,
        kicker = "ZERO-FRICTION EDITOR",
        title = "Write fast. Stay in the moment.",
        body = "Type \"jn 3 16\" or \"awit 23 1\" and tap Tidy Up to format everything cleanly offline. Tap any English or Tagalog verse to open it right in Blue Letter Bible.",
        footnote = "English & Tagalog  ·  Takeaways  ·  Offline Photos"
    ),
    OnboardingPage(
        icon = LinkIcons.TestimonyLamp,
        kicker = "ALWAYS YOURS",
        title = "Private & Open Source",
        body = "Back up everything to a portable .zip archive or readable Markdown notes using your phone storage or Google Drive — and follow releases transparently on GitHub.",
        footnote = "100% Offline  ·  .zip Backup  ·  Markdown Export",
        showGitHubLink = true
    )
)

@Composable
fun OnboardingWalkthroughOverlay(
    onToggleDimSanctuary: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        AmbientSanctuaryBackdrop()

        Column(
            modifier = Modifier
                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: custom calligraphic LinkWordmark + 48dp Skip target
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinkWordmark(fontSize = 23.sp)
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkMuted
                    )
                }
            }

            // Full-bleed open canvas pages (no giant card wrapper or icon boxes)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                val page = onboardingPages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = page.icon,
                        contentDescription = null,
                        tint = colors.accentText,
                        modifier = Modifier.size(30.dp)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = page.kicker,
                        style = styles.editorialKicker,
                        color = colors.accentText
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = page.title,
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontStyle = if (pageIndex == 0) FontStyle.Italic else FontStyle.Normal,
                        fontSize = 27.sp,
                        lineHeight = 34.sp,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = page.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    IntegralChapterDivider(
                        modifier = Modifier.width(148.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = page.footnote,
                        style = styles.subtleLabel,
                        color = colors.inkMuted,
                        textAlign = TextAlign.Center
                    )

                    if (page.showDimPreview) {
                        Spacer(modifier = Modifier.height(22.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.accentContainer.copy(alpha = 0.65f),
                            border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onToggleDimSanctuary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DarkMode,
                                    contentDescription = null,
                                    tint = colors.onAccentContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Try Dim Sanctuary Mode",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onAccentContainer
                                )
                            }
                        }
                    }

                    if (page.showGitHubLink) {
                        Spacer(modifier = Modifier.height(22.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.accentContainer.copy(alpha = 0.65f),
                            border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(LINK_GITHUB_REPO_URL))
                                        )
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    tint = colors.onAccentContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "TRcalled/selah-notes-android",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onAccentContainer
                                )
                            }
                        }
                    }
                }
            }

            // Bottom indicator + refined pill CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingPages.size) { idx ->
                        val active = idx == pagerState.currentPage
                        val width by animateDpAsState(
                            targetValue = if (active) 24.dp else 7.dp,
                            animationSpec = tween(220, easing = LinkEaseOutQuart),
                            label = "dot_width"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) colors.accent else colors.outlineSoft,
                            animationSpec = tween(200, easing = LinkEaseOutQuart),
                            label = "dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (isLastPage) "Begin quiet notes" else "Continue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isLastPage) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
