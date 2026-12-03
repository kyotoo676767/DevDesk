package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.NoteCategory
import com.example.data.model.NoteEntity
import com.example.ui.DevDeskUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterChipBar
import com.example.ui.components.SampleTag
import com.example.ui.components.SearchField
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalDevDeskColors
import com.example.util.DateUtils

@Composable
fun NotesScreen(
    uiState: DevDeskUiState,
    openCreateInitially: Boolean,
    onCreateConsumed: () -> Unit,
    onSaveNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }
    var activeEditorNote by remember { mutableStateOf<NoteEntity?>(null) }
    var isEditorOpen by remember { mutableStateOf(false) }
    var deletingNote by remember { mutableStateOf<NoteEntity?>(null) }

    LaunchedEffect(openCreateInitially) {
        if (openCreateInitially) {
            activeEditorNote = null
            isEditorOpen = true
            onCreateConsumed()
        }
    }

    if (isEditorOpen) {
        BackHandler { isEditorOpen = false }
        NoteEditorPane(
            initial = activeEditorNote,
            onBack = { isEditorOpen = false },
            onSave = { saved ->
                onSaveNote(saved)
                isEditorOpen = false
            },
            onRequestDelete = { existing ->
                deletingNote = existing
            },
            modifier = modifier
        )
    } else {
        val categories = remember { listOf("All") + NoteCategory.entries.map { it.label } }
        val filteredNotes = remember(uiState.notes, searchQuery, categoryFilter) {
            val q = searchQuery.trim().lowercase()
            uiState.notes.filter { note ->
                val matchesCat = categoryFilter == "All" ||
                    NoteCategory.fromName(note.category).label == categoryFilter
                val matchesQuery = q.isEmpty() ||
                    note.title.lowercase().contains(q) ||
                    note.content.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("notes_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${uiState.notes.size} notes stored locally",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                activeEditorNote = null
                                isEditorOpen = true
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.testTag("create_note_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Note")
                        }
                    }
                    SearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search notes by title or content...",
                        testTagName = "notes_search_input"
                    )
                    FilterChipBar(
                        options = categories,
                        selected = categoryFilter,
                        onSelect = { categoryFilter = it }
                    )
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    val isFiltered = searchQuery.isNotBlank() || categoryFilter != "All"
                    EmptyStatePanel(
                        icon = Icons.Outlined.Description,
                        title = if (isFiltered) "No matching notes" else "No notes yet",
                        message = if (isFiltered) {
                            "Try another search query or switch category."
                        } else {
                            "Capture coding references, lecture summaries, project specs, or ideas."
                        },
                        actionLabel = if (isFiltered) "Reset Filters" else "New Note",
                        onAction = {
                            if (isFiltered) {
                                searchQuery = ""
                                categoryFilter = "All"
                            } else {
                                activeEditorNote = null
                                isEditorOpen = true
                            }
                        },
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    NoteListCard(
                        note = note,
                        onClick = {
                            activeEditorNote = note
                            isEditorOpen = true
                        },
                        onDelete = { deletingNote = note },
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    deletingNote?.let { target ->
        ConfirmActionDialog(
            title = "Delete note?",
            message = "Permanently remove \"${target.title}\"?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteNote(target)
                deletingNote = null
                if (activeEditorNote?.id == target.id) {
                    isEditorOpen = false
                }
            },
            onDismiss = { deletingNote = null }
        )
    }
}

@Composable
private fun NoteListCard(
    note: NoteEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalDevDeskColors.current
    DevCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (note.isSample) SampleTag()
            }
            StatusPill(
                label = NoteCategory.fromName(note.category).label,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (note.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Created ${DateUtils.formatTimestampShort(note.createdAt)}  •  Updated ${DateUtils.formatTimestampDateTime(note.updatedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textMuted,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete note",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun NoteEditorPane(
    initial: NoteEntity?,
    onBack: () -> Unit,
    onSave: (NoteEntity) -> Unit,
    onRequestDelete: (NoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var content by remember(initial?.id) { mutableStateOf(initial?.content ?: "") }
    var category by remember(initial?.id) {
        mutableStateOf(NoteCategory.fromName(initial?.category ?: NoteCategory.CODING.name))
    }
    var titleError by remember { mutableStateOf(false) }

    val wordCount = remember(content) {
        content.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("note_editor_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to notes"
                        )
                    }
                    Text(
                        text = if (initial == null) "New Note" else "Edit Note",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (initial != null) {
                        IconButton(onClick = { onRequestDelete(initial) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete note",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (title.trim().isEmpty()) {
                                titleError = true
                            } else {
                                val base = initial ?: NoteEntity(title = title.trim())
                                onSave(
                                    base.copy(
                                        title = title.trim(),
                                        content = content,
                                        category = category.name
                                    )
                                )
                            }
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("save_note_button")
                    ) {
                        Text("Save")
                    }
                }
            }

            if (initial != null) {
                Text(
                    text = "Created ${DateUtils.formatTimestampShort(initial.createdAt)}  •  Updated ${DateUtils.formatTimestampDateTime(initial.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalDevDeskColors.current.textMuted
                )
            }

            FilterChipBar(
                options = NoteCategory.entries.map { it.label },
                selected = category.label,
                onSelect = { chosen -> category = NoteCategory.entries.first { it.label == chosen } }
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Title *") },
                isError = titleError,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                placeholder = { Text("Write clearly in plain text or markdown...") },
                minLines = 12,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_content_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "$wordCount words  •  ${content.length} characters",
                style = MaterialTheme.typography.labelSmall,
                color = LocalDevDeskColors.current.textMuted
            )
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}
