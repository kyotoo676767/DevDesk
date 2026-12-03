package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectStatus
import com.example.ui.DevDeskUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterChipBar
import com.example.ui.components.SampleTag
import com.example.ui.components.SearchField
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalDevDeskColors
import com.example.ui.theme.MonoSmallStyle
import com.example.util.ClipboardUtils
import com.example.util.DateUtils

@Composable
fun ProjectsScreen(
    uiState: DevDeskUiState,
    openCreateInitially: Boolean,
    onCreateConsumed: () -> Unit,
    onSaveProject: (ProjectEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onSetActiveProject: (Long) -> Unit,
    onOpenProject: (Long) -> Unit,
    onCopyNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var deletingProject by remember { mutableStateOf<ProjectEntity?>(null) }

    LaunchedEffect(openCreateInitially) {
        if (openCreateInitially) {
            editingProject = null
            showEditorDialog = true
            onCreateConsumed()
        }
    }

    val filterOptions = remember { listOf("All") + ProjectStatus.entries.map { it.label } }

    val filteredProjects = remember(uiState.projects, searchQuery, selectedStatusFilter) {
        val q = searchQuery.trim().lowercase()
        uiState.projects.filter { project ->
            val matchesStatus = selectedStatusFilter == "All" ||
                ProjectStatus.fromName(project.status).label == selectedStatusFilter
            val matchesQuery = q.isEmpty() ||
                project.name.lowercase().contains(q) ||
                project.description.lowercase().contains(q) ||
                project.techStack.lowercase().contains(q) ||
                project.notes.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("projects_screen"),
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
                        text = "${uiState.projects.size} total projects",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            editingProject = null
                            showEditorDialog = true
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("create_project_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "New Project")
                    }
                }
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search projects, stack, or notes...",
                    testTagName = "projects_search_input"
                )
                FilterChipBar(
                    options = filterOptions,
                    selected = selectedStatusFilter,
                    onSelect = { selectedStatusFilter = it }
                )
            }
        }

        if (filteredProjects.isEmpty()) {
            item {
                val isFiltered = searchQuery.isNotBlank() || selectedStatusFilter != "All"
                EmptyStatePanel(
                    icon = Icons.Outlined.Folder,
                    title = if (isFiltered) "No matching projects" else "No projects yet",
                    message = if (isFiltered) {
                        "Try adjusting your search term or status filter."
                    } else {
                        "Create your first project to start organizing your workspace."
                    },
                    actionLabel = if (isFiltered) "Reset Filters" else "New Project",
                    onAction = {
                        if (isFiltered) {
                            searchQuery = ""
                            selectedStatusFilter = "All"
                        } else {
                            editingProject = null
                            showEditorDialog = true
                        }
                    },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        } else {
            items(filteredProjects, key = { it.id }) { project ->
                val isActive = uiState.activeProject?.id == project.id
                ProjectCard(
                    project = project,
                    isActive = isActive,
                    onSetActive = { onSetActiveProject(project.id) },
                    onEdit = {
                        onOpenProject(project.id)
                        editingProject = project
                        showEditorDialog = true
                    },
                    onDelete = { deletingProject = project },
                    onCopyText = { label, text ->
                        ClipboardUtils.copyText(context, label, text)
                        onCopyNotify("$label copied.")
                    },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showEditorDialog) {
        ProjectEditorDialog(
            initial = editingProject,
            onDismiss = { showEditorDialog = false },
            onSave = { saved ->
                onSaveProject(saved)
                showEditorDialog = false
            }
        )
    }

    deletingProject?.let { target ->
        ConfirmActionDialog(
            title = "Delete project?",
            message = "This will permanently remove \"${target.name}\" from your local workspace.",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteProject(target)
                deletingProject = null
            },
            onDismiss = { deletingProject = null }
        )
    }
}

@Composable
private fun ProjectCard(
    project: ProjectEntity,
    isActive: Boolean,
    onSetActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val status = ProjectStatus.fromName(project.status)
    val ext = LocalDevDeskColors.current

    DevCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = if (isActive) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isActive) {
                        StatusPill(
                            label = "Active",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (project.isSample) SampleTag()
                }
                Text(
                    text = "Updated ${DateUtils.formatTimestampShort(project.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted
                )
            }
            ProjectStatusBadge(status)
        }

        if (project.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (project.techStack.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                project.techStack.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(5).forEach { tech ->
                    StatusPill(
                        label = tech,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (project.repoUrl.isNotBlank() || project.localPath.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (project.repoUrl.isNotBlank()) {
                    InfoCopyRow(
                        icon = Icons.Outlined.Link,
                        value = project.repoUrl,
                        copyLabel = "Repository URL",
                        onCopy = { onCopyText("Repository URL", project.repoUrl) }
                    )
                }
                if (project.localPath.isNotBlank()) {
                    InfoCopyRow(
                        icon = Icons.Outlined.Terminal,
                        value = project.localPath,
                        copyLabel = "Local path",
                        onCopy = { onCopyText("Local path", project.localPath) }
                    )
                }
            }
        }

        if (project.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = project.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (!isActive) {
                TextButton(
                    onClick = onSetActive,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Set Active")
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit project",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete project",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCopyRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    copyLabel: String,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LocalDevDeskColors.current.textMuted,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = value,
            style = MonoSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onCopy,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "Copy $copyLabel",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun ProjectEditorDialog(
    initial: ProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (ProjectEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var status by remember { mutableStateOf(ProjectStatus.fromName(initial?.status ?: ProjectStatus.PLANNING.name)) }
    var techStack by remember { mutableStateOf(initial?.techStack ?: "") }
    var repoUrl by remember { mutableStateOf(initial?.repoUrl ?: "") }
    var localPath by remember { mutableStateOf(initial?.localPath ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "New Project" else "Edit Project",
                style = MaterialTheme.typography.titleLarge
            )
        },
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
                        nameError = false
                    },
                    label = { Text("Project name *") },
                    isError = nameError,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilterChipBar(
                    options = ProjectStatus.entries.map { it.label },
                    selected = status.label,
                    onSelect = { label ->
                        status = ProjectStatus.entries.first { it.label == label }
                    }
                )
                OutlinedTextField(
                    value = techStack,
                    onValueChange = { techStack = it },
                    label = { Text("Technology / stack (comma-separated)") },
                    placeholder = { Text("Kotlin, Compose, SQLite") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repoUrl,
                    onValueChange = { repoUrl = it },
                    label = { Text("GitHub repository URL (reference only)") },
                    placeholder = { Text("https://github.com/user/repo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = localPath,
                    onValueChange = { localPath = it },
                    label = { Text("Local project path") },
                    placeholder = { Text("~/workspace/my-project") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        nameError = true
                    } else {
                        val base = initial ?: ProjectEntity(name = name.trim())
                        onSave(
                            base.copy(
                                name = name.trim(),
                                description = description.trim(),
                                status = status.name,
                                techStack = techStack.trim(),
                                repoUrl = repoUrl.trim(),
                                localPath = localPath.trim(),
                                notes = notes.trim()
                            )
                        )
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("save_project_button")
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
