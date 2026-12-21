package com.trcalled.linknotes.feature.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.READING_MEASURE_MAX_WIDTH
import com.trcalled.linknotes.core.ui.EmptyStateCard
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.IntegralChapterDivider
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.NoteSkeletonCard
import com.trcalled.linknotes.core.ui.NoteSummaryRow
import kotlinx.coroutines.flow.distinctUntilChanged

private enum class LibraryFilterSheet { MODE, BOOK, SPEAKER, TAG }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    contentPadding: PaddingValues,
    notes: List<NoteEntity>,
    isInitialLoading: Boolean = false,
    autoFocusSearchToken: Int = 0,
    onOpenNote: (Long) -> Unit,
    onCreateNoteInMode: (NoteMode) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    onAtTopChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val listState = rememberLazyListState()
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 36
        }
            .distinctUntilChanged()
            .collect { onAtTopChange(it) }
    }

    LaunchedEffect(autoFocusSearchToken) {
        if (autoFocusSearchToken > 0) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 120f).coerceIn(0f, 1f)
        }
    }

    var query by rememberSaveable { mutableStateOf("") }
    var selectedModeName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedBook by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSpeaker by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSheet by remember { mutableStateOf<LibraryFilterSheet?>(null) }

    val selectedMode = remember(selectedModeName) {
        selectedModeName?.let { name -> NoteMode.entries.firstOrNull { it.name == name } }
    }

    val availableBooks = remember(notes) {
        notes.flatMap { it.bibleBookList() }.distinct().sorted()
    }
    val availableSpeakers = remember(notes) {
        notes.map { it.speaker.trim() }.filter { it.isNotEmpty() }.distinct().sorted()
    }
    val availableTags = remember(notes) {
        notes.flatMap { it.tagList() }.distinct().sorted()
    }

    val filteredNotes = remember(notes, query, selectedMode, selectedBook, selectedSpeaker, selectedTag) {
        val needle = query.trim().lowercase()
        notes.filter { note ->
            val modeOk = selectedMode == null || note.mode == selectedMode
            val bookOk = selectedBook == null || note.bibleBookList().any { it.equals(selectedBook, ignoreCase = true) }
            val speakerOk = selectedSpeaker == null || note.speaker.equals(selectedSpeaker, ignoreCase = true)
            val tagOk = selectedTag == null || note.tagList().any { it.equals(selectedTag, ignoreCase = true) }
            val searchOk = needle.isEmpty() || listOf(
                note.title,
                note.body,
                note.speaker,
                note.series,
                note.churchOrEvent,
                note.passage,
                note.keyVerse,
                note.bibleBooks,
                note.tags
            ).any { it.contains(needle, ignoreCase = true) }
            modeOk && bookOk && speakerOk && tagOk && searchOk
        }
    }

    val hasActiveFilter = query.isNotBlank() || selectedMode != null || selectedBook != null ||
        selectedSpeaker != null || selectedTag != null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                .fillMaxSize()
                .consumeWindowInsets(contentPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 16.dp,
                // Extra bottom clearance for bottom-anchored search bar + floating nav pill
                bottom = contentPadding.calculateBottomPadding() + 168.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header", contentType = "header") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.graphicsLayer {
                        alpha = (1f - collapseProgress * 0.9f).coerceIn(0f, 1f)
                        translationY = -collapseProgress * 12.dp.toPx()
                    }
                ) {
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.headlineLarge.copy(lineBreak = LineBreak.Heading),
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Find any note, verse, speaker, or quiet takeaway",
                        style = styles.subtleLabel,
                        color = colors.inkMuted
                    )
                }
            }

            // Quiet filter chips directly on canvas
            item(key = "filters", contentType = "filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterDropdownChip(
                        label = selectedMode?.shortLabel ?: "Mode",
                        active = selectedMode != null,
                        onClick = { activeSheet = LibraryFilterSheet.MODE }
                    )
                    FilterDropdownChip(
                        label = selectedBook ?: "Bible book",
                        active = selectedBook != null,
                        onClick = { activeSheet = LibraryFilterSheet.BOOK }
                    )
                    FilterDropdownChip(
                        label = selectedSpeaker ?: "Speaker",
                        active = selectedSpeaker != null,
                        onClick = { activeSheet = LibraryFilterSheet.SPEAKER }
                    )
                    FilterDropdownChip(
                        label = selectedTag ?: "Tag",
                        active = selectedTag != null,
                        onClick = { activeSheet = LibraryFilterSheet.TAG }
                    )

                    if (hasActiveFilter) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    query = ""
                                    selectedModeName = null
                                    selectedBook = null
                                    selectedSpeaker = null
                                    selectedTag = null
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear all",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accentText
                            )
                        }
                    }
                }
            }

            item(key = "results_divider", contentType = "divider") {
                IntegralChapterDivider(modifier = Modifier.padding(vertical = 2.dp))
            }

            if (isInitialLoading) {
                items(count = 3, key = { "lib_skel_$it" }, contentType = { "skeleton" }) {
                    NoteSkeletonCard()
                }
            } else if (filteredNotes.isEmpty()) {
                item(key = "empty", contentType = "empty_state") {
                    EmptyStateCard(
                        icon = {
                            Icon(
                                imageVector = LinkIcons.NavLibrary,
                                contentDescription = null,
                                tint = colors.inkMuted,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        title = if (notes.isEmpty()) "Your library is waiting" else "No matching notes",
                        message = if (notes.isEmpty()) {
                            "Every sermon, devotion, study, and outline you write stays organized here and searchable offline."
                        } else {
                            "Try loosening your search words or clearing one of the active filters."
                        },
                        actionLabel = if (notes.isEmpty()) "Start a sermon note" else null,
                        onAction = if (notes.isEmpty()) ({ onCreateNoteInMode(NoteMode.SERMON) }) else null
                    )
                }
            } else {
                item(key = "count", contentType = "count") {
                    Text(
                        text = if (filteredNotes.size == 1) "1 note" else "${filteredNotes.size} notes",
                        style = styles.monoMeta,
                        color = colors.inkMuted
                    )
                }
                itemsIndexed(
                    items = filteredNotes,
                    key = { _, note -> note.id },
                    contentType = { _, _ -> "note_row" }
                ) { index, note ->
                    NoteSummaryRow(
                        note = note,
                        onOpenNote = onOpenNote,
                        onVerseClick = onVerseClick,
                        showDivider = index < filteredNotes.lastIndex
                    )
                }
            }
        }

        // Collapsing compact top bar shown on scroll
        if (collapseProgress > 0.08f) {
            Surface(
                color = colors.background.copy(alpha = (collapseProgress * 0.96f).coerceIn(0f, 0.96f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .graphicsLayer { alpha = collapseProgress }
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = contentPadding.calculateTopPadding() + 8.dp, bottom = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary
                        )
                    }
                    HairlineDivider(alpha = collapseProgress)
                }
            }
        }

        // Bottom-anchored search bar (ergonomic thumb reach, Library only)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                .fillMaxWidth()
                .padding(bottom = contentPadding.calculateBottomPadding() + 82.dp)
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceElevated.copy(alpha = 0.96f),
                border = BorderStroke(0.8.dp, colors.floatingBarBorder),
                shadowElevation = 6.dp,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search notes",
                        tint = colors.accentText,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search notes, verses, or tags",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkMuted
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.inkPrimary),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = colors.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    activeSheet?.let { sheet ->
        val options: List<String> = when (sheet) {
            LibraryFilterSheet.MODE -> NoteMode.entries.map { it.displayName }
            LibraryFilterSheet.BOOK -> availableBooks
            LibraryFilterSheet.SPEAKER -> availableSpeakers
            LibraryFilterSheet.TAG -> availableTags
        }
        val title = when (sheet) {
            LibraryFilterSheet.MODE -> "Filter by note style"
            LibraryFilterSheet.BOOK -> "Filter by Bible book"
            LibraryFilterSheet.SPEAKER -> "Filter by speaker"
            LibraryFilterSheet.TAG -> "Filter by tag"
        }
        val currentSelection = when (sheet) {
            LibraryFilterSheet.MODE -> selectedMode?.displayName
            LibraryFilterSheet.BOOK -> selectedBook
            LibraryFilterSheet.SPEAKER -> selectedSpeaker
            LibraryFilterSheet.TAG -> selectedTag
        }

        FilterOptionBottomSheet(
            title = title,
            options = options,
            selected = currentSelection,
            emptyMessage = when (sheet) {
                LibraryFilterSheet.BOOK -> "Add a Scripture reference inside any note to filter by Bible book."
                LibraryFilterSheet.SPEAKER -> "Add a speaker name in your sermon or conference notes to filter here."
                LibraryFilterSheet.TAG -> "Add tags inside a note to group themes like Grace, Peace, or Prayer."
                LibraryFilterSheet.MODE -> ""
            },
            onSelect = { chosen ->
                when (sheet) {
                    LibraryFilterSheet.MODE -> {
                        selectedModeName = NoteMode.entries.firstOrNull { it.displayName == chosen }?.name
                    }
                    LibraryFilterSheet.BOOK -> selectedBook = chosen
                    LibraryFilterSheet.SPEAKER -> selectedSpeaker = chosen
                    LibraryFilterSheet.TAG -> selectedTag = chosen
                }
                activeSheet = null
            },
            onDismiss = { activeSheet = null }
        )
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) colors.accentContainer else colors.surface.copy(alpha = if (colors.isGlass) 0.55f else 0.78f),
        border = BorderStroke(0.8.dp, if (active) colors.accent.copy(alpha = 0.45f) else colors.outlineSoft),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                color = if (active) colors.onAccentContainer else colors.inkSecondary
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = if (active) colors.onAccentContainer else colors.inkMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterOptionBottomSheet(
    title: String,
    options: List<String>,
    selected: String?,
    emptyMessage: String,
    onSelect: (String?) -> Unit,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(lineBreak = LineBreak.Heading),
                color = colors.inkPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (options.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                SheetChoiceRow(
                    label = "All",
                    isSelected = selected == null,
                    onClick = { onSelect(null) }
                )
                options.forEach { option ->
                    HairlineDivider()
                    SheetChoiceRow(
                        label = option,
                        isSelected = option == selected,
                        onClick = { onSelect(option) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SheetChoiceRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) colors.accentText else colors.inkPrimary
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(3.5.dp))
                    .background(colors.accent)
            )
        }
    }
}
