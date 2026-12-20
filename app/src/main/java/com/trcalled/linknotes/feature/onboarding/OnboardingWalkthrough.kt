package com.trcalled.linknotes.feature.onboarding

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.ArrowForward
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
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.ui.AmbientSanctuaryBackdrop
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
import kotlinx.coroutines.launch

const val LINK_GITHUB_REPO_URL = "https://github.com/TRcalled/selah-notes-android"

private data class OnboardingPage(
    val icon: ImageVector,
    val kicker: String,
    val title: String,
    val body: String,
    val chips: List<String>,
    val showDimPreview: Boolean = false,
    val showGitHubLink: Boolean = false
)

private val onboardingPages = listOf(
    OnboardingPage(
        icon = Icons.Outlined.FavoriteBorder,
        kicker = "WELCOME TO L∫NK",
        title = "Life Is Nothing without the King",
        body = "A calm, offline-first notebook built so you can listen deeply in church, reflect peacefully, and stay focused on Christ — with no ads or accounts.",
        chips = listOf("Warm Paper", "Night Vellum", "Dim Sanctuary"),
        showDimPreview = true
    ),
    OnboardingPage(
        icon = Icons.Outlined.AutoStories,
        kicker = "FIVE NOTE STYLES",
        title = "A gentle home for every gathering",
        body = "Start a Personal Devotion with a photo-proof mentor check-in, take live Church Sermon notes, or structure Bible Study and teaching outlines in one tap.",
        chips = NoteMode.entries.map { it.shortLabel }
    ),
    OnboardingPage(
        icon = Icons.Outlined.EditNote,
        kicker = "ZERO-FRICTION EDITOR",
        title = "Write fast. Stay in the moment.",
        body = "Type \"jn 3 16\" or \"awit 23 1\" and tap Tidy Up to clean everything cleanly offline. Tap any English or Tagalog verse to open it right in Blue Letter Bible.",
        chips = listOf("English + Tagalog", ">> Takeaways", "1-Tap BLB", "Offline Photos")
    ),
    OnboardingPage(
        icon = Icons.Outlined.Code,
        kicker = "YOUR NOTES, ALWAYS YOURS",
        title = "Private & Open Source on GitHub",
        body = "Back up everything to a portable .zip file or readable Markdown notes using your phone storage or Google Drive — and follow updates transparently on GitHub.",
        chips = listOf("100% Offline", ".zip Backup", "Markdown Export", "MIT / Open Source"),
        showGitHubLink = true
    )
)

@OptIn(ExperimentalLayoutApi::class)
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
            .background(colors.background)
    ) {
        AmbientSanctuaryBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Wordmark + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "L∫NK",
                    style = styles.wordmark,
                    color = colors.inkPrimary
                )
                TextButton(onClick = onFinish) {
                    Text("Skip", color = colors.inkMuted)
                }
            }

            // 4-Card Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                val page = onboardingPages[pageIndex]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LinkSurfaceCard(
                        shape = RoundedCornerShape(30.dp),
                        strong = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.accentContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = null,
                                    tint = colors.onAccentContainer,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Text(
                                text = page.kicker,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentText
                            )

                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontStyle = if (pageIndex == 0) FontStyle.Italic else FontStyle.Normal,
                                color = colors.inkPrimary,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = page.body,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.inkSecondary,
                                textAlign = TextAlign.Center
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                page.chips.forEach { chip ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.surfaceSubtle
                                    ) {
                                        Text(
                                            text = chip,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.inkPrimary,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            if (page.showDimPreview) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.accentContainer,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onToggleDimSanctuary)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.accentContainer,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(LINK_GITHUB_REPO_URL))
                                                )
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                }
            }

            // Bottom indicator + Next / Get Started button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingPages.size) { idx ->
                        val active = idx == pagerState.currentPage
                        val width by animateDpAsState(if (active) 24.dp else 8.dp, label = "dot_width")
                        val dotColor by animateColorAsState(
                            if (active) colors.accent else colors.outlineSoft,
                            label = "dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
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
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (isLastPage) "Begin with L∫NK" else "Next",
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
