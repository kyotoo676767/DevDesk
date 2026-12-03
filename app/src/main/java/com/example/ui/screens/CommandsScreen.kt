package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CommandCategory
import com.example.data.model.CommandEntity
import com.example.ui.DevDeskUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterChipBar
import com.example.ui.components.SampleTag
import com.example.ui.components.SearchField
import com.example.ui.components.StatusPill
import com.example.ui.theme.CodeEditorBgDark
import com.example.ui.theme.CodeEditorBorder
import com.example.ui.theme.CodeEditorLineNumber
import com.example.ui.theme.CodeEditorText
import com.example.ui.theme.MonoCodeStyle
import com.example.util.ClipboardUtils

@Composable
fun CommandsScreen(
    uiState: DevDeskUiState,
    onSaveCommand: (CommandEntity) -> Unit,
    onDeleteCommand: (CommandEntity) -> Unit,
    onCopyNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }
    var editingCommand by remember { mutableStateOf<CommandEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deletingCommand by remember { mutableStateOf<CommandEntity?>(null) }

    val categories = remember { listOf("All") + CommandCategory.entries.map { it.label } }

    val filteredCommands = remember(uiState.commands, searchQuery, categoryFilter) {
        val q = searchQuery.trim().lowercase()
        uiState.commands.filter { item ->
            val matchesCat = categoryFilter == "All" ||
                CommandCategory.fromName(item.category).label == categoryFilter
            val matchesQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.command.lowercase().contains(q) ||
                item.description.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("commands_screen"),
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
                        text = "${uiState.commands.size} terminal commands",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            editingCommand = null
                            showEditor = true
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("create_command_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Command")
                    }
                }
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search command name, syntax, or description...",
                    testTagName = "commands_search_input"
                )
                FilterChipBar(
                    options = categories,
                    selected = categoryFilter,
                    onSelect = { categoryFilter = it }
                )
            }
        }

        if (filteredCommands.isEmpty()) {
            item {
                val isFiltered = searchQuery.isNotBlank() || categoryFilter != "All"
                EmptyStatePanel(
                    icon = Icons.Outlined.Terminal,
                    title = if (isFiltered) "No matching commands" else "No commands saved",
                    message = if (isFiltered) {
                        "Try another keyword or switch command category."
                    } else {
                        "Save frequently used Git, npm, Vite, React, Windows, or Linux commands for one-tap copying."
                    },
                    actionLabel = if (isFiltered) "Reset Filters" else "Add Command",
                    onAction = {
                        if (isFiltered) {
                            searchQuery = ""
                            categoryFilter = "All"
                        } else {
                            editingCommand = null
                            showEditor = true
                        }
                    },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        } else {
            items(filteredCommands, key = { it.id }) { item ->
                CommandCard(
                    item = item,
                    onCopy = {
                        ClipboardUtils.copyText(context, item.name, item.command)
                        onCopyNotify("Copied command to clipboard.")
                    },
                    onEdit = {
                        editingCommand = item
                        showEditor = true
                    },
                    onDelete = { deletingCommand = item },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showEditor) {
        CommandEditorDialog(
            initial = editingCommand,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveCommand(saved)
                showEditor = false
            }
        )
    }

    deletingCommand?.let { target ->
        ConfirmActionDialog(
            title = "Delete command?",
            message = "Remove \"${target.name}\" from your saved commands?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteCommand(target)
                deletingCommand = null
            },
            onDismiss = { deletingCommand = null }
        )
    }
}

@Composable
private fun CommandCard(
    item: CommandEntity,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    DevCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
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
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StatusPill(
                    label = CommandCategory.fromName(item.category).label,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.isSample) SampleTag()
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit command",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete command",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (item.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CodeEditorBgDark)
                .border(1.dp, CodeEditorBorder, RoundedCornerShape(8.dp))
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$ ",
                    style = MonoCodeStyle,
                    color = CodeEditorLineNumber
                )
                Text(
                    text = item.command,
                    style = MonoCodeStyle,
                    color = CodeEditorText
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("copy_command_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy command",
                    tint = CodeEditorText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CommandEditorDialog(
    initial: CommandEntity?,
    onDismiss: () -> Unit,
    onSave: (CommandEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var command by remember { mutableStateOf(initial?.command ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(CommandCategory.fromName(initial?.category ?: CommandCategory.GIT.name)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Command" else "Edit Command") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = null
                    },
                    label = { Text("Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_name_input")
                )
                OutlinedTextField(
                    value = command,
                    onValueChange = {
                        command = it
                        errorMsg = null
                    },
                    label = { Text("Command *") },
                    textStyle = MonoCodeStyle,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_value_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FilterChipBar(
                    options = CommandCategory.entries.map { it.label },
                    selected = category.label,
                    onSelect = { chosen ->
                        category = CommandCategory.entries.first { it.label == chosen }
                    }
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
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
                        name.trim().isEmpty() -> errorMsg = "Command name is required."
                        command.trim().isEmpty() -> errorMsg = "Command text is required."
                        else -> {
                            val base = initial ?: CommandEntity(name = name.trim(), command = command.trim())
                            onSave(
                                base.copy(
                                    name = name.trim(),
                                    command = command.trim(),
                                    description = description.trim(),
                                    category = category.name
                                )
                            )
                        }
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("save_command_button")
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
