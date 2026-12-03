package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SnippetEntity
import com.example.ui.DevDeskUiState
import com.example.ui.components.CodeViewerBlock
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterChipBar
import com.example.ui.components.SampleTag
import com.example.ui.components.SearchField
import com.example.ui.components.StatusPill
import com.example.ui.theme.MonoCodeStyle
import com.example.util.ClipboardUtils

private val CommonLanguages = listOf(
    "Kotlin", "TypeScript", "JavaScript", "Python", "Bash", "SQL", "HTML/CSS", "JSON", "Other"
)

@Composable
fun SnippetsScreen(
    uiState: DevDeskUiState,
    openCreateInitially: Boolean,
    onCreateConsumed: () -> Unit,
    onSaveSnippet: (SnippetEntity) -> Unit,
    onDeleteSnippet: (SnippetEntity) -> Unit,
    onCopyNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var languageFilter by remember { mutableStateOf("All") }
    var editingSnippet by remember { mutableStateOf<SnippetEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deletingSnippet by remember { mutableStateOf<SnippetEntity?>(null) }

    LaunchedEffect(openCreateInitially) {
        if (openCreateInitially) {
            editingSnippet = null
            showEditor = true
            onCreateConsumed()
        }
    }

    val availableLanguages = remember(uiState.snippets) {
        val dynamic = uiState.snippets.map { it.language.trim() }.filter { it.isNotEmpty() }.distinct().sorted()
        listOf("All") + dynamic
    }

    val filteredSnippets = remember(uiState.snippets, searchQuery, languageFilter) {
        val q = searchQuery.trim().lowercase()
        uiState.snippets.filter { snippet ->
            val matchesLang = languageFilter == "All" ||
                snippet.language.equals(languageFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                snippet.title.lowercase().contains(q) ||
                snippet.description.lowercase().contains(q) ||
                snippet.language.lowercase().contains(q) ||
                snippet.tags.lowercase().contains(q) ||
                snippet.code.lowercase().contains(q)
            matchesLang && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("snippets_screen"),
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
                        text = "${uiState.snippets.size} saved snippets",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            editingSnippet = null
                            showEditor = true
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("create_snippet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Snippet")
                    }
                }
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search title, language, tags, or code...",
                    testTagName = "snippets_search_input"
                )
                FilterChipBar(
                    options = availableLanguages,
                    selected = if (languageFilter in availableLanguages) languageFilter else "All",
                    onSelect = { languageFilter = it }
                )
            }
        }

        if (filteredSnippets.isEmpty()) {
            item {
                val isFiltered = searchQuery.isNotBlank() || languageFilter != "All"
                EmptyStatePanel(
                    icon = Icons.Outlined.Code,
                    title = if (isFiltered) "No matching snippets" else "No code snippets yet",
                    message = if (isFiltered) {
                        "Try another keyword or clear the language filter."
                    } else {
                        "Store reusable functions, SQL queries, and config templates locally."
                    },
                    actionLabel = if (isFiltered) "Reset Filters" else "Add Snippet",
                    onAction = {
                        if (isFiltered) {
                            searchQuery = ""
                            languageFilter = "All"
                        } else {
                            editingSnippet = null
                            showEditor = true
                        }
                    },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        } else {
            items(filteredSnippets, key = { it.id }) { snippet ->
                SnippetCard(
                    snippet = snippet,
                    onCopy = {
                        ClipboardUtils.copyText(context, snippet.title, snippet.code)
                        onCopyNotify("Copied \"${snippet.title}\" to clipboard.")
                    },
                    onEdit = {
                        editingSnippet = snippet
                        showEditor = true
                    },
                    onDelete = { deletingSnippet = snippet },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showEditor) {
        SnippetEditorDialog(
            initial = editingSnippet,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveSnippet(saved)
                showEditor = false
            }
        )
    }

    deletingSnippet?.let { target ->
        ConfirmActionDialog(
            title = "Delete snippet?",
            message = "Remove \"${target.title}\" permanently?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteSnippet(target)
                deletingSnippet = null
            },
            onDismiss = { deletingSnippet = null }
        )
    }
}

@Composable
private fun SnippetCard(
    snippet: SnippetEntity,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    DevCard(modifier = modifier.fillMaxWidth()) {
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
                    text = snippet.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (snippet.isSample) SampleTag()
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit snippet",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete snippet",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (snippet.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = snippet.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        CodeViewerBlock(
            code = snippet.code,
            headerLabel = snippet.language.ifBlank { "Plain Text" },
            onCopy = onCopy,
            showLineNumbers = true
        )

        val tags = snippet.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tags.take(5).forEach { tag ->
                    StatusPill(
                        label = "#$tag",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SnippetEditorDialog(
    initial: SnippetEntity?,
    onDismiss: () -> Unit,
    onSave: (SnippetEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var language by remember { mutableStateOf(initial?.language ?: "Kotlin") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var tags by remember { mutableStateOf(initial?.tags ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Code Snippet" else "Edit Code Snippet") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Title *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_title_input")
                )
                FilterChipBar(
                    options = CommonLanguages,
                    selected = language,
                    onSelect = { language = it }
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Programming language") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it
                        validationError = null
                    },
                    label = { Text("Code *") },
                    textStyle = MonoCodeStyle,
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_code_input")
                )
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma-separated)") },
                    placeholder = { Text("utils, async, sql") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.trim().isEmpty() -> validationError = "Please enter a snippet title."
                        code.trim().isEmpty() -> validationError = "Please enter the code snippet."
                        else -> {
                            val base = initial ?: SnippetEntity(title = title.trim())
                            onSave(
                                base.copy(
                                    title = title.trim(),
                                    language = language.trim().ifEmpty { "Plain Text" },
                                    description = description.trim(),
                                    code = code,
                                    tags = tags.trim()
                                )
                            )
                        }
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("save_snippet_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = MaterialTheme.shapes.small) {
                Text("Cancel")
            }
        }
    )
}
