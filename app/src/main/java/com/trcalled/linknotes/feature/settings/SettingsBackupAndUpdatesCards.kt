package com.trcalled.linknotes.feature.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.BuildConfig
import com.trcalled.linknotes.core.backup.BackupOutcome
import com.trcalled.linknotes.core.backup.BackupRepository
import com.trcalled.linknotes.core.backup.RestoreMode
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
import com.trcalled.linknotes.core.updates.GitHubUpdateChecker
import com.trcalled.linknotes.core.updates.UpdateCheckResult
import com.trcalled.linknotes.core.updates.VersionComparator
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun SettingsBackupCard(
    repository: LinkNotesRepository,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var statusText by remember { mutableStateOf<String?>(null) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var working by remember { mutableStateOf(false) }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        working = true
        scope.launch {
            val result = BackupRepository.exportFullZip(context, uri, repository)
            working = false
            statusText = when (result) {
                is BackupOutcome.ExportSuccess ->
                    "Saved ${result.notesCount} notes, ${result.prayersCount} prayers, and ${result.imagesCount} photos."
                is BackupOutcome.Error -> result.message
                else -> null
            }
        }
    }

    val exportMarkdownLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        working = true
        scope.launch {
            val result = BackupRepository.exportReadableMarkdown(context, uri, repository)
            working = false
            statusText = when (result) {
                is BackupOutcome.MarkdownSuccess -> "Exported ${result.notesCount} readable notes."
                is BackupOutcome.Error -> result.message
                else -> null
            }
        }
    }

    val importZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
        }
    }

    LinkSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Backup & Export",
                    style = LocalLinkTextStyles.current.cardTitle,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Works with Phone Storage or Google Drive — your files stay completely under your control.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }

            BackupActionRow(
                icon = Icons.Outlined.FolderZip,
                title = "Back Up Everything (.zip)",
                subtitle = "Saves all notes, prayers, testimonies, settings, and photos",
                enabled = !working,
                onClick = { exportZipLauncher.launch("LINK-Backup-${LocalDate.now()}.zip") }
            )

            BackupActionRow(
                icon = Icons.Outlined.Restore,
                title = "Restore Backup (.zip)",
                subtitle = "Merge with current notes or replace everything cleanly",
                enabled = !working,
                onClick = { importZipLauncher.launch(arrayOf("application/zip", "application/octet-stream")) }
            )

            BackupActionRow(
                icon = Icons.Outlined.Description,
                title = "Export Readable Notes (.md)",
                subtitle = "Plain Markdown file you can open anywhere or print",
                enabled = !working,
                onClick = { exportMarkdownLauncher.launch("LINK-Notes-${LocalDate.now()}.md") }
            )

            statusText?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentText
                )
            }
        }
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            containerColor = colors.surfaceElevated,
            title = { Text("How would you like to restore?", color = colors.inkPrimary) },
            text = {
                Text(
                    text = "Merge keeps your current notes and adds new ones from the backup. Replace swaps everything on this phone with the backup.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRestoreUri = null
                        working = true
                        scope.launch {
                            val res = BackupRepository.restoreFromZip(context, uri, repository, RestoreMode.MERGE)
                            working = false
                            statusText = when (res) {
                                is BackupOutcome.RestoreSuccess ->
                                    "Merged ${res.notesCount} notes, ${res.prayersCount} prayers, and ${res.imagesCount} photos."
                                is BackupOutcome.Error -> res.message
                                else -> null
                            }
                        }
                    }
                ) {
                    Text("Merge", color = colors.accentText, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            pendingRestoreUri = null
                            working = true
                            scope.launch {
                                val res = BackupRepository.restoreFromZip(context, uri, repository, RestoreMode.REPLACE)
                                working = false
                                statusText = when (res) {
                                    is BackupOutcome.RestoreSuccess ->
                                        "Restored ${res.notesCount} notes, ${res.prayersCount} prayers, and ${res.imagesCount} photos."
                                    is BackupOutcome.Error -> res.message
                                    else -> null
                                }
                            }
                        }
                    ) {
                        Text("Replace All", color = colors.inkPrimary)
                    }
                    TextButton(onClick = { pendingRestoreUri = null }) {
                        Text("Cancel", color = colors.inkMuted)
                    }
                }
            }
        )
    }
}

@Composable
fun SettingsUpdatesCard(
    preferences: AppPreferences,
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var checking by remember { mutableStateOf(false) }
    var checkMessage by remember { mutableStateOf<String?>(null) }

    val hasVisibleUpdate = preferences.latestAvailableVersion.isNotBlank() &&
        VersionComparator.isNewer(BuildConfig.VERSION_NAME, preferences.latestAvailableVersion) &&
        preferences.dismissedUpdateVersion != preferences.latestAvailableVersion

    LinkSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        strong = true,
        borderColorOverride = if (hasVisibleUpdate) colors.accent.copy(alpha = 0.45f) else null
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "App Updates",
                    style = LocalLinkTextStyles.current.cardTitle,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Optional Wi-Fi check against GitHub Releases — never interrupts offline writing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Check daily on Wi-Fi",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Quietly lets you know when a newer L∫NK release is ready.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted
                    )
                }
                Switch(
                    checked = preferences.updateCheckEnabled,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences { it.copy(updateCheckEnabled = enabled) }
                    }
                )
            }

            if (hasVisibleUpdate) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.accentContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SystemUpdateAlt,
                                contentDescription = null,
                                tint = colors.onAccentContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Update ready: ${preferences.latestAvailableVersion}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onAccentContainer
                            )
                        }
                        if (preferences.latestReleaseNotes.isNotBlank()) {
                            Text(
                                text = preferences.latestReleaseNotes.take(360),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onAccentContainer
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val url = preferences.latestApkUrl.ifBlank { preferences.latestReleaseUrl }
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        Toast.makeText(context, "Could not open link.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = colors.onAccent
                                )
                            ) {
                                Icon(Icons.Outlined.CloudDownload, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Get APK", fontWeight = FontWeight.SemiBold)
                            }
                            TextButton(
                                onClick = {
                                    onUpdatePreferences {
                                        it.copy(dismissedUpdateVersion = preferences.latestAvailableVersion)
                                    }
                                }
                            ) {
                                Text("Dismiss", color = colors.onAccentContainer)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = !checking,
                    onClick = {
                        checking = true
                        checkMessage = "Checking GitHub…"
                        scope.launch {
                            val result = GitHubUpdateChecker.checkForUpdates(
                                context = context,
                                lastCheckEpochMs = preferences.lastUpdateCheckEpochMs,
                                forceManual = true
                            )
                            checking = false
                            val now = System.currentTimeMillis()
                            when (result) {
                                is UpdateCheckResult.UpdateAvailable -> {
                                    onUpdatePreferences {
                                        it.copy(
                                            lastUpdateCheckEpochMs = now,
                                            latestAvailableVersion = result.version,
                                            latestReleaseNotes = result.notes,
                                            latestReleaseUrl = result.releaseUrl,
                                            latestApkUrl = result.apkUrl,
                                            dismissedUpdateVersion = ""
                                        )
                                    }
                                    checkMessage = "New version ${result.version} is available!"
                                }
                                UpdateCheckResult.UpToDate -> {
                                    onUpdatePreferences { it.copy(lastUpdateCheckEpochMs = now) }
                                    checkMessage = "You're up to date (v${BuildConfig.VERSION_NAME})."
                                }
                                is UpdateCheckResult.Error -> {
                                    checkMessage = result.message
                                }
                                else -> Unit
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (checking) "Checking…" else "Check for updates now",
                        color = colors.accentText,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = "Open GitHub Releases",
                    tint = colors.inkMuted,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/TRcalled/selah-notes-android/releases")
                                    )
                                )
                            }
                        }
                )
            }

            checkMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun BackupActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = colors.surface.copy(alpha = if (colors.isGlass) 0.72f else 1f),
        border = BorderStroke(1.dp, colors.outlineSoft),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accentText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
            }
        }
    }
}
