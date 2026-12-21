package com.trcalled.linknotes.feature.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.BsbOfflineVerseBank
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.export.ExportNotePayload
import com.trcalled.linknotes.core.media.LocalImageStorage
import com.trcalled.linknotes.core.mentor.MentorCheckInPolicy
import com.trcalled.linknotes.core.richtext.EditorSnapshot
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichBlockType
import com.trcalled.linknotes.core.richtext.RichDocument
import com.trcalled.linknotes.core.richtext.RichDocumentCodec
import com.trcalled.linknotes.core.richtext.RichDocumentSerializer
import com.trcalled.linknotes.core.richtext.RichHistory
import com.trcalled.linknotes.core.richtext.RichTextEditorEngine
import com.trcalled.linknotes.core.richtext.SpanStyleKind
import com.trcalled.linknotes.core.richtext.TypingStyleState
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.READING_MEASURE_MAX_WIDTH
import com.trcalled.linknotes.core.ui.AmbientSanctuaryBackdrop
import com.trcalled.linknotes.core.ui.CalmVerseBottomSheet
import com.trcalled.linknotes.core.ui.FriendlyDateFormatter
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.icon
import com.trcalled.linknotes.feature.prayers.PrayerEditorBottomSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    initialNoteId: Long?,
    initialMode: NoteMode,
    preferences: AppPreferences,
    allNotes: List<NoteEntity>,
    onLoadNote: suspend (Long) -> NoteEntity?,
    onDecodeSections: (String) -> Map<String, String>,
    onEncodeSections: (Map<String, String>) -> String,
    onSaveNote: suspend (NoteEntity) -> Long,
    onDeleteNote: suspend (Long) -> Unit,
    onSavePrayer: (PrayerEntity) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var loaded by remember(initialNoteId) { mutableStateOf(initialNoteId == null) }
    var noteId by remember(initialNoteId) { mutableLongStateOf(initialNoteId ?: 0L) }
    var createdAt by remember(initialNoteId) { mutableLongStateOf(0L) }
    var updatedAt by remember(initialNoteId) { mutableLongStateOf(0L) }

    var mode by remember(initialNoteId, initialMode) { mutableStateOf(initialMode) }
    var title by remember(initialNoteId) { mutableStateOf("") }
    var document by remember(initialNoteId) { mutableStateOf(RichDocument.empty()) }
    var focusedBlockId by remember(initialNoteId) { mutableStateOf(document.blocks.first().id) }
    var selectionByBlock by remember(initialNoteId) { mutableStateOf(mapOf(focusedBlockId to TextRange(0))) }
    var focusRequestToken by remember(initialNoteId) { mutableIntStateOf(0) }
    var history by remember(initialNoteId) { mutableStateOf(RichHistory()) }
    var typingStyle by remember(initialNoteId) { mutableStateOf(TypingStyleState.DEFAULT) }
    var lastHistoryPushMs by remember(initialNoteId) { mutableLongStateOf(0L) }

    var speaker by remember(initialNoteId) { mutableStateOf("") }
    var series by remember(initialNoteId) { mutableStateOf("") }
    var churchOrEvent by remember(initialNoteId) { mutableStateOf("") }
    var passage by remember(initialNoteId) { mutableStateOf("") }
    var keyVerse by remember(initialNoteId) { mutableStateOf("") }
    var tags by remember(initialNoteId) { mutableStateOf(emptyList<String>()) }
    var imagePaths by remember(initialNoteId) { mutableStateOf(emptyList<String>()) }
    var sections by remember(initialNoteId) { mutableStateOf(emptyMap<String, String>()) }
    var isPinnedToReflect by remember(initialNoteId) { mutableStateOf(false) }
    var sentToPartnerAt by remember(initialNoteId) { mutableStateOf<Long?>(null) }
    var sentPartnerName by remember(initialNoteId) { mutableStateOf("") }

    // Calm beginner-friendly defaults
    var headerExpanded by remember(initialNoteId) { mutableStateOf(false) }
    var formatDrawerOpen by remember(initialNoteId) { mutableStateOf(false) }
    var focusMode by remember(initialNoteId) { mutableStateOf(false) }

    var showModeMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showVerseInsertDialog by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }
    var showPhotoSourceSheet by remember { mutableStateOf(false) }
    var viewingImageName by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var selectedVerse by remember { mutableStateOf<DetectedVerse?>(null) }
    var pendingPrayerDraft by remember { mutableStateOf<Pair<String, String>?>(null) }
    var dirty by remember(initialNoteId) { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf("Saved") }

    val plainBodyText = remember(document) { RichDocumentCodec.toPlainText(document) }

    val focusedBlock = remember(document, focusedBlockId) {
        document.blocks.firstOrNull { it.id == focusedBlockId } ?: document.blocks.first()
    }
    val focusedSelection = selectionByBlock[focusedBlock.id] ?: TextRange(focusedBlock.text.length)
    val activeInlineStyles = remember(focusedBlock, focusedSelection, typingStyle) {
        RichTextEditorEngine.activeStylesAt(
            block = focusedBlock,
            selStart = focusedSelection.start,
            selEnd = focusedSelection.end,
            typingStyle = typingStyle
        )
    }

    fun currentSnapshot(): EditorSnapshot = EditorSnapshot(
        document = document,
        focusedBlockId = focusedBlock.id,
        cursorOffset = focusedSelection.end.coerceIn(0, focusedBlock.text.length)
    )

    fun pushUndoSnapshot(force: Boolean = true) {
        val now = System.currentTimeMillis()
        if (force || now - lastHistoryPushMs > 900L) {
            history = history.push(currentSnapshot())
            lastHistoryPushMs = now
        }
    }

    fun applyEngineResult(
        result: com.trcalled.linknotes.core.richtext.BlockEditResult,
        requestFocus: Boolean = true
    ) {
        document = result.document
        focusedBlockId = result.focusedBlockId
        selectionByBlock = selectionByBlock + (result.focusedBlockId to TextRange(result.cursorOffset))
        if (requestFocus) {
            focusRequestToken++
        }
        dirty = true
    }

    fun performUndo() {
        val undone = history.undo(currentSnapshot()) ?: return
        history = undone.first
        val snap = undone.second
        document = snap.document
        focusedBlockId = snap.focusedBlockId
        selectionByBlock = selectionByBlock + (snap.focusedBlockId to TextRange(snap.cursorOffset))
        focusRequestToken++
        dirty = true
    }

    fun performRedo() {
        val redone = history.redo(currentSnapshot()) ?: return
        history = redone.first
        val snap = redone.second
        document = snap.document
        focusedBlockId = snap.focusedBlockId
        selectionByBlock = selectionByBlock + (snap.focusedBlockId to TextRange(snap.cursorOffset))
        focusRequestToken++
        dirty = true
    }

    LaunchedEffect(initialNoteId) {
        if (initialNoteId != null && initialNoteId > 0L) {
            val existing = onLoadNote(initialNoteId)
            if (existing != null) {
                noteId = existing.id
                createdAt = existing.createdAtEpochMs
                updatedAt = existing.updatedAtEpochMs
                mode = existing.mode
                title = existing.title
                val decoded = RichDocumentSerializer.decodeOrParseLegacy(
                    richContentJson = existing.richContentJson,
                    legacyBody = existing.body
                )
                document = decoded
                val firstEditable = decoded.blocks.firstOrNull { it.type != RichBlockType.DIVIDER }
                    ?: decoded.blocks.first()
                focusedBlockId = firstEditable.id
                selectionByBlock = mapOf(firstEditable.id to TextRange(firstEditable.text.length))
                history = RichHistory()
                speaker = existing.speaker
                series = existing.series
                churchOrEvent = existing.churchOrEvent
                passage = existing.passage
                keyVerse = existing.keyVerse
                tags = existing.tagList()
                imagePaths = existing.imagePathList()
                sections = onDecodeSections(existing.structuredSectionsJson)
                isPinnedToReflect = existing.isPinnedToReflect
                sentToPartnerAt = existing.sentToPartnerAt
                sentPartnerName = existing.sentPartnerName
            }
            loaded = true
        }
    }

    suspend fun persistNow(): Long {
        val syncedPlainBody = RichDocumentCodec.toPlainText(document)
        val hasContent = title.isNotBlank() ||
            syncedPlainBody.isNotBlank() ||
            !document.isEffectivelyEmpty() ||
            speaker.isNotBlank() ||
            series.isNotBlank() ||
            churchOrEvent.isNotBlank() ||
            passage.isNotBlank() ||
            keyVerse.isNotBlank() ||
            tags.isNotEmpty() ||
            imagePaths.isNotEmpty() ||
            sections.values.any { it.isNotBlank() }

        if (!hasContent && noteId == 0L) {
            saveStatus = "Draft"
            return 0L
        }

        val entity = NoteEntity(
            id = noteId,
            mode = mode,
            title = title.trim(),
            body = syncedPlainBody,
            speaker = speaker.trim(),
            series = series.trim(),
            churchOrEvent = churchOrEvent.trim(),
            passage = passage.trim(),
            keyVerse = keyVerse.trim(),
            tags = tags.joinToString(", "),
            imagePaths = imagePaths.joinToString(", "),
            structuredSectionsJson = onEncodeSections(sections),
            richContentJson = RichDocumentSerializer.encode(document),
            isPinnedToReflect = isPinnedToReflect,
            sentToPartnerAt = sentToPartnerAt,
            sentPartnerName = sentPartnerName,
            createdAtEpochMs = createdAt,
            updatedAtEpochMs = System.currentTimeMillis()
        )
        val savedId = onSaveNote(entity)
        noteId = savedId
        updatedAt = entity.updatedAtEpochMs
        if (createdAt == 0L) createdAt = updatedAt
        dirty = false
        saveStatus = "Saved"
        return savedId
    }

    fun markDirty() {
        dirty = true
    }

    fun attachCompressedFromUri(uri: Uri, deleteSourceFile: File? = null) {
        scope.launch {
            val savedName = LocalImageStorage.importAndCompressUri(context, uri)
            deleteSourceFile?.let { runCatching { it.delete() } }
            if (savedName != null) {
                imagePaths = imagePaths + savedName
                markDirty()
                persistNow()
                snackbarHostState.showSnackbar("Photo attached")
            } else {
                snackbarHostState.showSnackbar("Could not attach that image.")
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachCompressedFromUri(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null && file.exists()) {
            val uri = LocalImageStorage.fileProviderUri(context, file)
            attachCompressedFromUri(uri, deleteSourceFile = file)
        } else {
            file?.let { runCatching { it.delete() } }
        }
    }

    fun removeAttachedImage(fileName: String) {
        imagePaths = imagePaths.filterNot { it == fileName }
        LocalImageStorage.deleteImage(context, fileName)
        markDirty()
        scope.launch { persistNow() }
    }

    fun launchCameraSnap() {
        runCatching {
            val tempFile = LocalImageStorage.createCameraCaptureFile(context)
            val uri = LocalImageStorage.fileProviderUri(context, tempFile)
            pendingCameraFile = tempFile
            cameraLauncher.launch(uri)
        }.onFailure {
            pendingCameraFile = null
            Toast.makeText(context, "Could not open camera on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    fun pasteClipboardImage() {
        scope.launch {
            val saved = LocalImageStorage.pasteImageFromClipboard(context)
            if (saved != null) {
                imagePaths = imagePaths + saved
                markDirty()
                persistNow()
                snackbarHostState.showSnackbar("Pasted image from clipboard")
            } else {
                snackbarHostState.showSnackbar("No image found in clipboard yet")
            }
        }
    }

    // Gentle debounced auto-save
    LaunchedEffect(
        loaded, dirty, mode, title, document, speaker, series,
        churchOrEvent, passage, keyVerse, tags, imagePaths, sections,
        isPinnedToReflect, sentToPartnerAt, sentPartnerName
    ) {
        if (!loaded || !dirty) return@LaunchedEffect
        saveStatus = "Saving…"
        delay(500L)
        persistNow()
    }

    DisposableEffect(Unit) {
        onDispose {
            if (dirty) {
                scope.launch { persistNow() }
            }
        }
    }

    val validImageFiles = remember(imagePaths) {
        imagePaths.mapNotNull { name ->
            LocalImageStorage.resolveImageFile(context, name)?.takeIf { it.exists() && it.length() > 0L }
        }
    }

    val mentorGate = remember(mode, validImageFiles.size, preferences.mentorName) {
        MentorCheckInPolicy.evaluate(
            mode = mode,
            validLocalImageCount = validImageFiles.size,
            mentorName = preferences.mentorName
        )
    }

    fun sendDevotionToMentor() {
        val proofFile = validImageFiles.firstOrNull() ?: return
        val formattedMessage = MentorCheckInPolicy.formatCheckInMessage(
            userName = preferences.userName,
            churchOrGroup = preferences.churchOrGroup,
            mentorName = preferences.mentorName,
            title = title,
            passage = passage,
            keyVerse = keyVerse,
            sections = sections,
            body = plainBodyText,
            dateLabel = FriendlyDateFormatter.formatFullDate(System.currentTimeMillis())
        )

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("L∫NK Devotion", formattedMessage))
        Toast.makeText(
            context,
            "Devotion copied. Paste it in Messenger or Viber if captions are removed",
            Toast.LENGTH_LONG
        ).show()

        val shareUri = LocalImageStorage.fileProviderUri(context, proofFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            putExtra(Intent.EXTRA_TEXT, formattedMessage)
            clipData = ClipData.newUri(context.contentResolver, "Devotion Proof", shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val partner = preferences.mentorName.trim().ifBlank { "Mentor / Partner" }
        sentToPartnerAt = System.currentTimeMillis()
        sentPartnerName = partner
        markDirty()
        scope.launch { persistNow() }

        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Send devotion to $partner"))
        }.onFailure {
            Toast.makeText(context, "Could not open share sheet.", Toast.LENGTH_SHORT).show()
        }
    }

    // Smart context suggestions extracted offline from the rich document & header
    val contextItems = remember(passage, keyVerse, document) {
        val items = mutableListOf<SmartContextItem>()
        RichTextEditorEngine.detectUniqueVerses(passage, keyVerse, document).take(6).forEach { verse ->
            items += SmartContextItem(SmartContextItem.Kind.VERSE, verse.normalizedText, verse)
        }
        RichTextEditorEngine.extractTakeaways(document).take(3).forEach { takeaway ->
            items += SmartContextItem(SmartContextItem.Kind.TAKEAWAY, takeaway)
        }
        document.blocks
            .filter { it.type == RichBlockType.NUMBERED && it.text.isNotBlank() }
            .take(2)
            .forEach { block ->
                items += SmartContextItem(SmartContextItem.Kind.OUTLINE_POINT, block.text)
            }
        items
    }

    fun insertAtActiveCursor(snippet: String) {
        pushUndoSnapshot(force = true)
        val result = RichTextEditorEngine.insertTextAtCursor(
            document = document,
            blockId = focusedBlock.id,
            cursorStart = focusedSelection.start,
            cursorEnd = focusedSelection.end,
            snippet = snippet,
            typingStyle = typingStyle
        )
        applyEngineResult(result, requestFocus = true)
    }

    fun handleToggleInlineStyle(kind: SpanStyleKind, tone: HighlightTone?) {
        val safeStart = minOf(focusedSelection.start, focusedSelection.end).coerceIn(0, focusedBlock.text.length)
        val safeEnd = maxOf(focusedSelection.start, focusedSelection.end).coerceIn(0, focusedBlock.text.length)
        if (safeStart == safeEnd) {
            typingStyle = typingStyle.toggle(kind, tone)
        } else {
            pushUndoSnapshot(force = true)
            document = RichTextEditorEngine.toggleInlineSpan(
                document = document,
                blockId = focusedBlock.id,
                selectionStart = safeStart,
                selectionEnd = safeEnd,
                kind = kind,
                highlightTone = tone
            )
            dirty = true
        }
    }

    fun runTidyUp() {
        val beforeDoc = document
        val (tidied, stats) = RichTextEditorEngine.tidyDocument(
            document = beforeDoc,
            normalizeRefs = preferences.autoNormalizeRefs
        )
        if (stats.changed) {
            pushUndoSnapshot(force = true)
            document = tidied
            val safeFocus = tidied.blocks.firstOrNull { it.id == focusedBlockId }
                ?: tidied.blocks.firstOrNull { it.type != RichBlockType.DIVIDER }
                ?: tidied.blocks.first()
            focusedBlockId = safeFocus.id
            selectionByBlock = selectionByBlock + (safeFocus.id to TextRange(safeFocus.text.length))
            focusRequestToken++
            dirty = true
        }
        scope.launch {
            val action = snackbarHostState.showSnackbar(
                message = stats.summaryMessage(),
                actionLabel = if (stats.changed) "Undo" else null,
                duration = SnackbarDuration.Short
            )
            if (action == SnackbarResult.ActionPerformed) {
                document = beforeDoc
                dirty = true
            }
        }
    }

    val cleanSummaryText = remember(
        mode, title, speaker, series, churchOrEvent, passage, keyVerse, tags, sections, plainBodyText, updatedAt
    ) {
        EditorSummaryBuilder.buildCleanSummary(
            mode, title, speaker, series, churchOrEvent, passage, keyVerse, tags, sections, plainBodyText, updatedAt
        )
    }

    val exportPayload = remember(
        mode, title, speaker, series, churchOrEvent, passage, keyVerse, tags, sections,
        document, validImageFiles, updatedAt
    ) {
        val detectedKey = VerseDetector.detectFirst(keyVerse.ifBlank { passage })
        val keyVerseQuote = detectedKey?.let { BsbOfflineVerseBank.findByReference(it.canonicalDisplay)?.text }
        ExportNotePayload(
            mode = mode,
            title = title,
            speaker = speaker,
            series = series,
            churchOrEvent = churchOrEvent,
            passage = passage,
            keyVerse = keyVerse,
            tags = tags,
            sections = sections,
            document = document,
            imageFiles = validImageFiles,
            updatedAtEpochMs = updatedAt,
            dateLabel = FriendlyDateFormatter.formatFullDate(
                updatedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
            ),
            verseQuoteText = keyVerseQuote
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        AmbientSanctuaryBackdrop()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                AnimatedVisibility(
                    visible = !focusMode,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(140))
                ) {
                    EditorQuickToolbar(
                        contextItems = contextItems,
                        formatDrawerOpen = formatDrawerOpen,
                        activeBlockType = focusedBlock.type,
                        activeStyles = activeInlineStyles,
                        canUndo = history.canUndo,
                        canRedo = history.canRedo,
                        onToggleFormatDrawer = { formatDrawerOpen = !formatDrawerOpen },
                        onUndoClick = ::performUndo,
                        onRedoClick = ::performRedo,
                        onToggleInlineStyle = ::handleToggleInlineStyle,
                        onToggleBlockType = { targetType ->
                            pushUndoSnapshot(force = true)
                            document = RichTextEditorEngine.toggleBlockType(document, focusedBlock.id, targetType)
                            focusRequestToken++
                            dirty = true
                        },
                        onIndentClick = {
                            pushUndoSnapshot(force = true)
                            document = RichTextEditorEngine.adjustIndent(document, focusedBlock.id, delta = 1)
                            dirty = true
                        },
                        onOutdentClick = {
                            pushUndoSnapshot(force = true)
                            document = RichTextEditorEngine.adjustIndent(document, focusedBlock.id, delta = -1)
                            dirty = true
                        },
                        onInsertDividerClick = {
                            pushUndoSnapshot(force = true)
                            val result = RichTextEditorEngine.insertDividerAfter(document, focusedBlock.id)
                            applyEngineResult(result, requestFocus = true)
                        },
                        onVerseChipTap = { verse -> selectedVerse = verse },
                        onTakeawayTap = { text ->
                            scope.launch {
                                isPinnedToReflect = true
                                markDirty()
                                persistNow()
                                val res = snackbarHostState.showSnackbar(
                                    message = "Saved to A quiet pause",
                                    actionLabel = "Pray this",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    pendingPrayerDraft = text.take(80) to keyVerse
                                }
                            }
                        },
                        onOutlinePointTap = { point ->
                            pendingPrayerDraft = point.take(80) to (VerseDetector.detectFirst(point)?.normalizedText ?: keyVerse)
                        },
                        onInsertVerseClick = { showVerseInsertDialog = true },
                        onAttachImageClick = { showPhotoSourceSheet = true },
                        onTidyUpClick = { runTidyUp() },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .imePadding()
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar (hidden cleanly in Focus Mode)
                    AnimatedVisibility(
                        visible = !focusMode,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        persistNow()
                                        onNavigateBack()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Save and go back",
                                    tint = colors.inkPrimary
                                )
                            }

                            Box {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.accentContainer.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { showModeMenu = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = mode.icon(),
                                            contentDescription = null,
                                            tint = colors.onAccentContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = mode.shortLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onAccentContainer
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showModeMenu,
                                    onDismissRequest = { showModeMenu = false },
                                    containerColor = colors.surfaceElevated
                                ) {
                                    NoteMode.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option.displayName, color = colors.inkPrimary) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = option.icon(),
                                                    contentDescription = null,
                                                    tint = if (option == mode) colors.accent else colors.inkMuted
                                                )
                                            },
                                            onClick = {
                                                mode = option
                                                showModeMenu = false
                                                markDirty()
                                            }
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = saveStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkMuted,
                                    modifier = Modifier.padding(end = 2.dp)
                                )
                                IconButton(onClick = { focusMode = true }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Fullscreen,
                                        contentDescription = "Enter focus mode",
                                        tint = colors.inkSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        isPinnedToReflect = !isPinnedToReflect
                                        markDirty()
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (isPinnedToReflect) "Pinned to A quiet pause"
                                                else "Removed from A quiet pause"
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPinnedToReflect) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save to A quiet pause",
                                        tint = if (isPinnedToReflect) colors.accent else colors.inkSecondary
                                    )
                                }
                                IconButton(onClick = { showShareSheet = true }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Share or export note",
                                        tint = colors.inkSecondary
                                    )
                                }
                                Box {
                                    IconButton(onClick = { showMoreMenu = true }) {
                                        Icon(
                                            imageVector = Icons.Outlined.MoreVert,
                                            contentDescription = "More options",
                                            tint = colors.inkSecondary
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showMoreMenu,
                                        onDismissRequest = { showMoreMenu = false },
                                        containerColor = colors.surfaceElevated
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Delete note", color = colors.inkPrimary) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = null,
                                                    tint = colors.inkMuted
                                                )
                                            },
                                            onClick = {
                                                showMoreMenu = false
                                                scope.launch {
                                                    if (noteId > 0L) onDeleteNote(noteId)
                                                    dirty = false
                                                    onNavigateBack()
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Scrollable writing canvas (capped at 640dp reading measure on tablets/foldables)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp)
                                .padding(top = if (focusMode) 48.dp else 8.dp, bottom = 48.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Editorial Title Field
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (title.isEmpty()) {
                                    Text(
                                        text = when (mode) {
                                            NoteMode.DEVOTION -> "Today's quiet title…"
                                            NoteMode.SERMON -> "Sermon title…"
                                            NoteMode.CONFERENCE -> "Session title…"
                                            NoteMode.BIBLE_STUDY -> "Study title…"
                                            NoteMode.OUTLINE -> "Message or lesson title…"
                                        },
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = colors.inkMuted.copy(alpha = 0.7f)
                                    )
                                }
                                BasicTextField(
                                    value = title,
                                    onValueChange = {
                                        title = it
                                        markDirty()
                                    },
                                    textStyle = MaterialTheme.typography.headlineMedium.copy(color = colors.inkPrimary),
                                    cursorBrush = SolidColor(colors.accent),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (!focusMode) {
                                // Collapsible Mode Header Fields
                                NoteEditorHeaderFields(
                                    mode = mode,
                                    expanded = headerExpanded,
                                    onToggleExpanded = { headerExpanded = !headerExpanded },
                                    speaker = speaker,
                                    onSpeakerChange = { speaker = it; markDirty() },
                                    series = series,
                                    onSeriesChange = { series = it; markDirty() },
                                    churchOrEvent = churchOrEvent,
                                    onChurchOrEventChange = { churchOrEvent = it; markDirty() },
                                    passage = passage,
                                    onPassageChange = { passage = it; markDirty() },
                                    keyVerse = keyVerse,
                                    onKeyVerseChange = { keyVerse = it; markDirty() },
                                    tags = tags,
                                    onAddTag = { newTag ->
                                        if (tags.none { it.equals(newTag, ignoreCase = true) }) {
                                            tags = tags + newTag
                                            markDirty()
                                        }
                                    },
                                    onRemoveTag = { target ->
                                        tags = tags.filterNot { it == target }
                                        markDirty()
                                    },
                                    sections = sections,
                                    onSectionChange = { key, value ->
                                        sections = sections.toMutableMap().apply { put(key, value) }
                                        markDirty()
                                    },
                                    onVerseClick = { selectedVerse = it }
                                )

                                // Gentle 1-tap mode starter prompt only when the canvas is completely empty
                                if (document.isEffectivelyEmpty() && document.blocks.size == 1) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.surface.copy(alpha = 0.7f),
                                        border = BorderStroke(0.7.dp, colors.outlineSoft),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                pushUndoSnapshot(force = true)
                                                val starter = RichTextEditorEngine.templateForMode(mode)
                                                document = starter
                                                val target = starter.blocks.firstOrNull {
                                                    it.text.isEmpty() && it.type != RichBlockType.DIVIDER
                                                } ?: starter.blocks.first()
                                                focusedBlockId = target.id
                                                selectionByBlock = mapOf(target.id to TextRange(0))
                                                focusRequestToken++
                                                markDirty()
                                            }
                                    ) {
                                        Text(
                                            text = when (mode) {
                                                NoteMode.DEVOTION -> "Start with SOAP Devotion outline"
                                                NoteMode.SERMON -> "Start with Sermon template"
                                                NoteMode.CONFERENCE -> "Start with Conference notes template"
                                                NoteMode.BIBLE_STUDY -> "Start with Bible Study template"
                                                NoteMode.OUTLINE -> "Start with Teaching Outline template"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.accentText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                // Attached Photo Thumbnails
                                if (imagePaths.isNotEmpty()) {
                                    NoteImageStrip(
                                        imagePaths = imagePaths,
                                        onTapImage = { name -> viewingImageName = name },
                                        onDeleteImage = ::removeAttachedImage
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // True 1:1 WYSIWYG Rich Block Editor
                            RichBlockEditorColumn(
                                document = document,
                                mode = mode,
                                focusedBlockId = focusedBlock.id,
                                selectionByBlock = selectionByBlock,
                                focusRequestToken = focusRequestToken,
                                onBlockFocused = { id, sel ->
                                    focusedBlockId = id
                                    selectionByBlock = selectionByBlock + (id to sel)
                                },
                                onBlockTextChanged = { id, newText, newSel ->
                                    val oldBlock = document.blocks.firstOrNull { it.id == id }
                                    val textChanged = oldBlock != null && oldBlock.text != newText
                                    if (textChanged) {
                                        pushUndoSnapshot(force = false)
                                        val result = RichTextEditorEngine.applyBlockTextChange(
                                            document = document,
                                            blockId = id,
                                            newTextRaw = newText,
                                            newCursorRaw = newSel.end,
                                            typingStyle = typingStyle,
                                            autoFormatLive = preferences.autoFormatLive,
                                            autoNormalizeRefs = preferences.autoNormalizeRefs,
                                            autoCallouts = preferences.autoCallouts
                                        )
                                        val structurallyChanged =
                                            result.document.blocks.size != document.blocks.size ||
                                                result.focusedBlockId != id ||
                                                result.pushToUndo
                                        if (structurallyChanged) {
                                            history = history.push(currentSnapshot())
                                            lastHistoryPushMs = System.currentTimeMillis()
                                            applyEngineResult(result, requestFocus = true)
                                        } else {
                                            document = result.document
                                            focusedBlockId = result.focusedBlockId
                                            selectionByBlock = selectionByBlock + (id to newSel)
                                            dirty = true
                                        }
                                    } else {
                                        selectionByBlock = selectionByBlock + (id to newSel)
                                    }
                                },
                                onBackspaceAtStart = { id ->
                                    val result = RichTextEditorEngine.handleBackspaceAtStart(document, id)
                                    if (result != null) {
                                        pushUndoSnapshot(force = true)
                                        applyEngineResult(result, requestFocus = true)
                                    }
                                },
                                onToggleCheckbox = { id ->
                                    pushUndoSnapshot(force = true)
                                    document = RichTextEditorEngine.toggleCheckbox(document, id)
                                    markDirty()
                                },
                                onRemoveDivider = { id ->
                                    pushUndoSnapshot(force = true)
                                    val result = RichTextEditorEngine.removeBlock(document, id)
                                    applyEngineResult(result, requestFocus = true)
                                }
                            )

                            // Quiet photo-proof mentor check-in tucked cleanly below the canvas body
                            if (!focusMode && mode == NoteMode.DEVOTION) {
                                Spacer(modifier = Modifier.height(8.dp))
                                MentorCheckInBar(
                                    gate = mentorGate,
                                    mentorName = preferences.mentorName,
                                    sentToPartnerAt = sentToPartnerAt,
                                    sentPartnerName = sentPartnerName,
                                    onAttachPhotoClick = { showPhotoSourceSheet = true },
                                    onSendClick = ::sendDevotionToMentor
                                )
                            }
                        }
                    }
                }

                // Quiet floating exit button shown only in Focus Mode
                AnimatedVisibility(
                    visible = focusMode,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(140)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 10.dp, end = 14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.surfaceElevated.copy(alpha = 0.88f),
                        border = BorderStroke(0.7.dp, colors.outlineSoft),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { focusMode = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FullscreenExit,
                                contentDescription = "Exit focus mode",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Exit Focus",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    // Photo Source Bottom Sheet
    if (showPhotoSourceSheet) {
        PhotoSourceBottomSheet(
            onTakePhoto = {
                showPhotoSourceSheet = false
                launchCameraSnap()
            },
            onPickGallery = {
                showPhotoSourceSheet = false
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPasteClipboard = {
                showPhotoSourceSheet = false
                pasteClipboardImage()
            },
            onDismiss = { showPhotoSourceSheet = false }
        )
    }

    // Full-screen zoomable viewer
    viewingImageName?.let { name ->
        FullScreenImageViewerDialog(
            fileName = name,
            onDelete = { removeAttachedImage(name) },
            onDismiss = { viewingImageName = null }
        )
    }

    // Calm Verse Bottom Sheet (with offline BSB insert quote action!)
    selectedVerse?.let { verse ->
        CalmVerseBottomSheet(
            verse = verse,
            preferredTranslation = preferences.preferredBlbTranslation,
            onDismiss = { selectedVerse = null },
            onInsertText = { snippet ->
                insertAtActiveCursor(snippet)
            },
            onPinKeyVerse = { ref ->
                keyVerse = ref
                headerExpanded = true
                markDirty()
                scope.launch { snackbarHostState.showSnackbar("Pinned $ref as key verse") }
            },
            onSaveToReflect = { ref ->
                if (keyVerse.isBlank()) keyVerse = ref
                isPinnedToReflect = true
                markDirty()
                scope.launch { snackbarHostState.showSnackbar("Saved $ref to A quiet pause") }
            },
            onAddToPrayers = { ref ->
                pendingPrayerDraft = "Praying over $ref" to ref
            }
        )
    }

    if (showVerseInsertDialog) {
        InsertVerseDialog(
            onInsertAndOpen = { rawRef ->
                val detected = VerseDetector.detectFirst(rawRef)
                val finalRef = detected?.normalizedText ?: rawRef.trim()
                if (finalRef.isNotEmpty()) {
                    insertAtActiveCursor("$finalRef ")
                    if (detected != null) {
                        selectedVerse = detected
                    }
                }
                showVerseInsertDialog = false
            },
            onInsertOnly = { rawRef ->
                val detected = VerseDetector.detectFirst(rawRef)
                val finalRef = detected?.normalizedText ?: rawRef.trim()
                if (finalRef.isNotEmpty()) {
                    insertAtActiveCursor("$finalRef ")
                }
                showVerseInsertDialog = false
            },
            onDismiss = { showVerseInsertDialog = false }
        )
    }

    pendingPrayerDraft?.let { (initialTitle, initialVerse) ->
        PrayerEditorBottomSheet(
            initialNoteId = noteId.takeIf { it > 0L },
            initialTitle = initialTitle,
            initialVerseRef = initialVerse,
            availableNotes = allNotes,
            onSave = { prayer ->
                onSavePrayer(prayer)
                scope.launch { snackbarHostState.showSnackbar("Added to Prayers") }
            },
            onDismiss = { pendingPrayerDraft = null }
        )
    }

    if (showShareSheet) {
        ShareExportBottomSheet(
            payload = exportPayload,
            cleanSummaryText = cleanSummaryText,
            onDismiss = { showShareSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhotoSourceBottomSheet(
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    onPasteClipboard: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLinkColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Attach a photo",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            Text(
                text = "Snap a Bible page, slide, or whiteboard — stored privately and compressed on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )
            PhotoOptionRow(
                icon = Icons.Outlined.AddAPhoto,
                title = "Take a photo",
                subtitle = "Open your camera to snap a quick shot",
                onClick = onTakePhoto
            )
            HairlineDivider()
            PhotoOptionRow(
                icon = Icons.Outlined.PhotoLibrary,
                title = "Choose from photos",
                subtitle = "Pick a screenshot or saved picture",
                onClick = onPickGallery
            )
            HairlineDivider()
            PhotoOptionRow(
                icon = Icons.Outlined.ContentPaste,
                title = "Paste copied image",
                subtitle = "Use an image you just copied",
                onClick = onPasteClipboard
            )
        }
    }
}

@Composable
private fun PhotoOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accentText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.inkMuted)
        }
    }
}

@Composable
private fun InsertVerseDialog(
    onInsertAndOpen: (String) -> Unit,
    onInsertOnly: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLinkColors.current
    var text by remember { mutableStateOf("") }
    val preview = remember(text) { VerseDetector.detectFirst(text) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text("Insert a Scripture verse", color = colors.inkPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Type in English or Tagalog — e.g. \"jn 3 16\", \"awit 23 1\", or \"1 cor 13 4-7\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    placeholder = { Text("John 3:16 or Awit 23:1") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.outlineSoft,
                        focusedTextColor = colors.inkPrimary,
                        unfocusedTextColor = colors.inkPrimary,
                        cursorColor = colors.accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (preview != null) {
                    Text(
                        text = "Detected: ${preview.normalizedText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onInsertOnly(text) },
                enabled = text.isNotBlank()
            ) {
                Text("Insert", color = colors.accentText, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            Row {
                if (preview != null) {
                    TextButton(onClick = { onInsertAndOpen(text) }) {
                        Text("Insert & look up", color = colors.inkPrimary)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = colors.inkMuted)
                }
            }
        }
    )
}
