package com.trcalled.linknotes.feature.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Subject
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.export.DocumentExportTheme
import com.trcalled.linknotes.core.export.DocxNoteExporter
import com.trcalled.linknotes.core.export.ExportFileHelper
import com.trcalled.linknotes.core.export.ExportNotePayload
import com.trcalled.linknotes.core.export.PdfNoteExporter
import com.trcalled.linknotes.core.export.QuotePosterExporter
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.ui.HairlineDivider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileOutputStream

enum class ExportFormatOption(
    val title: String,
    val subtitle: String,
    val extension: String,
    val mimeType: String
) {
    PDF(
        title = "Formatted PDF",
        subtitle = "Print-ready pages with bundled typography & photos",
        extension = "pdf",
        mimeType = "application/pdf"
    ),
    DOCX(
        title = "Google Doc / Word (.docx)",
        subtitle = "Editable headings, lists, highlights & images",
        extension = "docx",
        mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    ),
    POSTER(
        title = "Editorial Quote Poster",
        subtitle = "Shareable 4:5 Scripture or takeaway image (.png)",
        extension = "png",
        mimeType = "image/png"
    ),
    CLEAN_TEXT(
        title = "Clean Text",
        subtitle = "Copy or send quickly via Messenger, Viber, or SMS",
        extension = "txt",
        mimeType = "text/plain"
    )
}

/**
 * Unified calm bottom sheet for exporting and sharing notes as themed .pdf, .docx,
 * editorial .png quote poster, or clean readable text via SAF or FileProvider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareExportBottomSheet(
    payload: ExportNotePayload,
    cleanSummaryText: String,
    onDismiss: () -> Unit
) {
    val colors = LocalLinkColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFormat by remember { mutableStateOf(ExportFormatOption.PDF) }
    var selectedTheme by remember { mutableStateOf(DocumentExportTheme.WARM_PARCHMENT) }
    var isExporting by remember { mutableStateOf(false) }

    val baseFileName = remember(payload.title, payload.mode) {
        ExportFileHelper.sanitizedBaseName(payload.title, payload.mode)
    }

    fun writeToUri(uri: Uri, format: ExportFormatOption, theme: DocumentExportTheme) {
        isExporting = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        when (format) {
                            ExportFormatOption.PDF -> PdfNoteExporter.exportToStream(context, payload, theme, out)
                            ExportFormatOption.DOCX -> DocxNoteExporter.exportToStream(payload, theme, out)
                            ExportFormatOption.POSTER -> QuotePosterExporter.exportToStream(context, payload, theme, out)
                            ExportFormatOption.CLEAN_TEXT -> out.write(cleanSummaryText.toByteArray(Charsets.UTF_8))
                        }
                    } ?: error("Could not open destination file.")
                }
            }
            isExporting = false
            result.onSuccess {
                Toast.makeText(context, "Saved ${format.title}", Toast.LENGTH_SHORT).show()
                onDismiss()
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    "Export failed: ${err.localizedMessage ?: "unknown error"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val pdfSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) writeToUri(uri, ExportFormatOption.PDF, selectedTheme) }

    val docxSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        )
    ) { uri -> if (uri != null) writeToUri(uri, ExportFormatOption.DOCX, selectedTheme) }

    val posterSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri -> if (uri != null) writeToUri(uri, ExportFormatOption.POSTER, selectedTheme) }

    fun shareFileViaApp(format: ExportFormatOption, theme: DocumentExportTheme) {
        isExporting = true
        scope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                runCatching {
                    val file = ExportFileHelper.createTempExportFile(context, baseFileName, format.extension)
                    FileOutputStream(file).use { out ->
                        when (format) {
                            ExportFormatOption.PDF -> PdfNoteExporter.exportToStream(context, payload, theme, out)
                            ExportFormatOption.DOCX -> DocxNoteExporter.exportToStream(payload, theme, out)
                            ExportFormatOption.POSTER -> QuotePosterExporter.exportToStream(context, payload, theme, out)
                            ExportFormatOption.CLEAN_TEXT -> out.write(cleanSummaryText.toByteArray(Charsets.UTF_8))
                        }
                    }
                    file
                }
            }
            isExporting = false
            fileResult.onSuccess { file ->
                val uri = ExportFileHelper.fileProviderUri(context, file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = format.mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, payload.title.ifBlank { payload.mode.displayName })
                    clipData = ClipData.newUri(context.contentResolver, format.title, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching {
                    context.startActivity(Intent.createChooser(intent, "Share ${format.title}"))
                }.onFailure {
                    Toast.makeText(context, "No app found to open this share request.", Toast.LENGTH_SHORT).show()
                }
                onDismiss()
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    "Could not prepare file: ${err.localizedMessage ?: "unknown error"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isExporting) onDismiss() },
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Share & Export",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )

            // Format selector rows
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FormatOptionRow(
                    icon = Icons.Outlined.PictureAsPdf,
                    option = ExportFormatOption.PDF,
                    selected = selectedFormat == ExportFormatOption.PDF,
                    onClick = { selectedFormat = ExportFormatOption.PDF }
                )
                FormatOptionRow(
                    icon = Icons.Outlined.Description,
                    option = ExportFormatOption.DOCX,
                    selected = selectedFormat == ExportFormatOption.DOCX,
                    onClick = { selectedFormat = ExportFormatOption.DOCX }
                )
                FormatOptionRow(
                    icon = Icons.Outlined.Image,
                    option = ExportFormatOption.POSTER,
                    selected = selectedFormat == ExportFormatOption.POSTER,
                    onClick = { selectedFormat = ExportFormatOption.POSTER }
                )
                FormatOptionRow(
                    icon = Icons.Outlined.Subject,
                    option = ExportFormatOption.CLEAN_TEXT,
                    selected = selectedFormat == ExportFormatOption.CLEAN_TEXT,
                    onClick = { selectedFormat = ExportFormatOption.CLEAN_TEXT }
                )
            }

            // Document theme selector (shown for PDF, DOCX, and Poster)
            if (selectedFormat != ExportFormatOption.CLEAN_TEXT) {
                HairlineDivider()
                Text(
                    text = "Document theme",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DocumentExportTheme.entries.forEach { theme ->
                        val active = selectedTheme == theme
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.accentContainer else colors.surface.copy(alpha = 0.72f),
                            border = BorderStroke(
                                width = if (active) 1.2.dp else 0.8.dp,
                                color = if (active) colors.accent else colors.outlineSoft
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isExporting) { selectedTheme = theme }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(theme.pageColorInt())),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(theme.accentInt()))
                                    )
                                }
                                Text(
                                    text = when (theme) {
                                        DocumentExportTheme.WARM_PARCHMENT -> "Parchment"
                                        DocumentExportTheme.CLASSIC_PRINT -> "Classic"
                                        DocumentExportTheme.NIGHT_VELLUM -> "Vellum"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (active) colors.onAccentContainer else colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surface,
                    border = BorderStroke(0.8.dp, colors.outlineSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = cleanSummaryText.take(420) + if (cleanSummaryText.length > 420) "…" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Primary action buttons
            if (isExporting) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Preparing ${selectedFormat.title}…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }
            } else if (selectedFormat == ExportFormatOption.CLEAN_TEXT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExportActionButton(
                        icon = Icons.Outlined.ContentCopy,
                        label = "Copy text",
                        primary = false,
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("L∫NK Note", cleanSummaryText))
                            Toast.makeText(context, "Copied clean text", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ExportActionButton(
                        icon = Icons.Outlined.Share,
                        label = "Share text",
                        primary = true,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, payload.title.ifBlank { payload.mode.displayName })
                                putExtra(Intent.EXTRA_TEXT, cleanSummaryText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Share note"))
                            }
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExportActionButton(
                        icon = Icons.Outlined.Download,
                        label = "Save file",
                        primary = false,
                        onClick = {
                            val fileName = "$baseFileName.${selectedFormat.extension}"
                            when (selectedFormat) {
                                ExportFormatOption.PDF -> pdfSaver.launch(fileName)
                                ExportFormatOption.DOCX -> docxSaver.launch(fileName)
                                ExportFormatOption.POSTER -> posterSaver.launch(fileName)
                                ExportFormatOption.CLEAN_TEXT -> Unit
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ExportActionButton(
                        icon = Icons.Outlined.Share,
                        label = "Share",
                        primary = true,
                        onClick = { shareFileViaApp(selectedFormat, selectedTheme) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatOptionRow(
    icon: ImageVector,
    option: ExportFormatOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.accentContainer.copy(alpha = 0.72f) else colors.surface.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (selected) 1.dp else 0.7.dp,
            color = if (selected) colors.accent.copy(alpha = 0.5f) else colors.outlineSoft
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.onAccentContainer else colors.accentText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) colors.onAccentContainer else colors.inkPrimary
                )
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) colors.onAccentContainer.copy(alpha = 0.8f) else colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun ExportActionButton(
    icon: ImageVector,
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (primary) colors.accent else colors.surfaceSubtle,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (primary) colors.onAccent else colors.inkPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (primary) colors.onAccent else colors.inkPrimary,
                maxLines = 1
            )
        }
    }
}
