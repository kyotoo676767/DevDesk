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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.TaskAlt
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.DevDeskUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterChipBar
import com.example.ui.components.SampleTag
import com.example.ui.components.SearchField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalDevDeskColors
import com.example.util.DateUtils

@Composable
fun TasksScreen(
    uiState: DevDeskUiState,
    openCreateInitially: Boolean,
    onCreateConsumed: () -> Unit,
    onSaveTask: (TaskEntity) -> Unit,
    onCycleTaskStatus: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onMoveTask: (List<TaskEntity>, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var priorityFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deletingTask by remember { mutableStateOf<TaskEntity?>(null) }

    LaunchedEffect(openCreateInitially) {
        if (openCreateInitially) {
            editingTask = null
            showEditor = true
            onCreateConsumed()
        }
    }

    val projectsById = remember(uiState.projects) { uiState.projects.associateBy { it.id } }

    val filteredTasks = remember(uiState.tasks, searchQuery, priorityFilter, statusFilter, projectsById) {
        val q = searchQuery.trim().lowercase()
        uiState.tasks.filter { task ->
            val matchesPriority = priorityFilter == "All" ||
                TaskPriority.fromName(task.priority).label == priorityFilter
            val matchesStatus = statusFilter == "All" ||
                TaskStatus.fromName(task.status).label == statusFilter
            val projectName = task.projectId?.let { projectsById[it]?.name.orEmpty() }.orEmpty()
            val matchesQuery = q.isEmpty() ||
                task.title.lowercase().contains(q) ||
                task.description.lowercase().contains(q) ||
                projectName.lowercase().contains(q)
            matchesPriority && matchesStatus && matchesQuery
        }
    }

    val todayTasks = remember(filteredTasks) {
        filteredTasks.filter {
            TaskStatus.fromName(it.status) != TaskStatus.DONE && DateUtils.isTodayOrOverdue(it.dueDateIso)
        }
    }
    val upcomingTasks = remember(filteredTasks) {
        filteredTasks.filter {
            TaskStatus.fromName(it.status) != TaskStatus.DONE && DateUtils.isUpcoming(it.dueDateIso)
        }
    }
    val completedTasks = remember(filteredTasks) {
        filteredTasks.filter { TaskStatus.fromName(it.status) == TaskStatus.DONE }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tasks_screen"),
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
                    val openCount = uiState.tasks.count { TaskStatus.fromName(it.status) != TaskStatus.DONE }
                    Text(
                        text = "$openCount open / ${uiState.tasks.size} total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            editingTask = null
                            showEditor = true
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("create_task_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Task")
                    }
                }
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search tasks or related projects...",
                    testTagName = "tasks_search_input"
                )
                FilterChipBar(
                    options = listOf("All") + TaskStatus.entries.map { it.label },
                    selected = statusFilter,
                    onSelect = { statusFilter = it }
                )
                FilterChipBar(
                    options = listOf("All") + TaskPriority.entries.map { it.label },
                    selected = priorityFilter,
                    onSelect = { priorityFilter = it }
                )
            }
        }

        if (filteredTasks.isEmpty()) {
            item {
                val isFiltered = searchQuery.isNotBlank() || priorityFilter != "All" || statusFilter != "All"
                EmptyStatePanel(
                    icon = Icons.Outlined.TaskAlt,
                    title = if (isFiltered) "No matching tasks" else "No tasks yet",
                    message = if (isFiltered) {
                        "Clear or change filters to see other tasks."
                    } else {
                        "Add coding tasks or coursework deadlines to organize your day."
                    },
                    actionLabel = if (isFiltered) "Reset Filters" else "New Task",
                    onAction = {
                        if (isFiltered) {
                            searchQuery = ""
                            priorityFilter = "All"
                            statusFilter = "All"
                        } else {
                            editingTask = null
                            showEditor = true
                        }
                    },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        } else {
            if (todayTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Today",
                        count = todayTasks.size,
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
                itemsIndexed(todayTasks, key = { _, t -> "today_${t.id}" }) { index, task ->
                    TaskCard(
                        task = task,
                        projectName = task.projectId?.let { projectsById[it]?.name },
                        canMoveUp = index > 0,
                        canMoveDown = index < todayTasks.lastIndex,
                        onCycleStatus = { onCycleTaskStatus(task) },
                        onMoveUp = { onMoveTask(todayTasks, index, -1) },
                        onMoveDown = { onMoveTask(todayTasks, index, 1) },
                        onEdit = {
                            editingTask = task
                            showEditor = true
                        },
                        onDelete = { deletingTask = task },
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
            }

            if (upcomingTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Upcoming",
                        count = upcomingTasks.size,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .widthIn(max = 900.dp)
                    )
                }
                itemsIndexed(upcomingTasks, key = { _, t -> "upcoming_${t.id}" }) { index, task ->
                    TaskCard(
                        task = task,
                        projectName = task.projectId?.let { projectsById[it]?.name },
                        canMoveUp = index > 0,
                        canMoveDown = index < upcomingTasks.lastIndex,
                        onCycleStatus = { onCycleTaskStatus(task) },
                        onMoveUp = { onMoveTask(upcomingTasks, index, -1) },
                        onMoveDown = { onMoveTask(upcomingTasks, index, 1) },
                        onEdit = {
                            editingTask = task
                            showEditor = true
                        },
                        onDelete = { deletingTask = task },
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
            }

            if (completedTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Completed",
                        count = completedTasks.size,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .widthIn(max = 900.dp)
                    )
                }
                itemsIndexed(completedTasks, key = { _, t -> "done_${t.id}" }) { index, task ->
                    TaskCard(
                        task = task,
                        projectName = task.projectId?.let { projectsById[it]?.name },
                        canMoveUp = index > 0,
                        canMoveDown = index < completedTasks.lastIndex,
                        onCycleStatus = { onCycleTaskStatus(task) },
                        onMoveUp = { onMoveTask(completedTasks, index, -1) },
                        onMoveDown = { onMoveTask(completedTasks, index, 1) },
                        onEdit = {
                            editingTask = task
                            showEditor = true
                        },
                        onDelete = { deletingTask = task },
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showEditor) {
        TaskEditorDialog(
            initial = editingTask,
            projects = uiState.projects,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveTask(saved)
                showEditor = false
            }
        )
    }

    deletingTask?.let { target ->
        ConfirmActionDialog(
            title = "Delete task?",
            message = "Remove \"${target.title}\" permanently?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteTask(target)
                deletingTask = null
            },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    projectName: String?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onCycleStatus: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = TaskStatus.fromName(task.status)
    val priority = TaskPriority.fromName(task.priority)
    val isDone = status == TaskStatus.DONE
    val ext = LocalDevDeskColors.current

    val (statusBg, statusFg) = when (status) {
        TaskStatus.TODO -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        TaskStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        TaskStatus.DONE -> ext.successContainer to ext.success
    }

    DevCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        label = status.label,
                        containerColor = statusBg,
                        contentColor = statusFg,
                        onClick = onCycleStatus,
                        modifier = Modifier.testTag("task_status_pill_${task.id}")
                    )
                    TaskPriorityBadge(priority)
                    if (task.isSample) SampleTag()
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isDone) ext.textMuted else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = DateUtils.formatIsoDisplay(task.dueDateIso),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (projectName != null) {
                    Text(
                        text = "• $projectName",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowUp,
                        contentDescription = "Move task up",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Move task down",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit task",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete task",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    initial: TaskEntity?,
    projects: List<ProjectEntity>,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var priority by remember { mutableStateOf(TaskPriority.fromName(initial?.priority ?: TaskPriority.MEDIUM.name)) }
    var status by remember { mutableStateOf(TaskStatus.fromName(initial?.status ?: TaskStatus.TODO.name)) }
    var dueDateIso by remember { mutableStateOf(initial?.dueDateIso ?: DateUtils.todayIso()) }
    var selectedProjectId by remember { mutableStateOf(initial?.projectId) }
    var titleError by remember { mutableStateOf(false) }

    val projectLabels = remember(projects) {
        listOf("None") + projects.map { it.name }
    }
    val currentProjectLabel = projects.firstOrNull { it.id == selectedProjectId }?.name ?: "None"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Task" else "Edit Task") },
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
                        titleError = false
                    },
                    label = { Text("Task title *") },
                    isError = titleError,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Priority", style = MaterialTheme.typography.labelLarge)
                FilterChipBar(
                    options = TaskPriority.entries.map { it.label },
                    selected = priority.label,
                    onSelect = { label -> priority = TaskPriority.entries.first { it.label == label } }
                )
                Text("Status", style = MaterialTheme.typography.labelLarge)
                FilterChipBar(
                    options = TaskStatus.entries.map { it.label },
                    selected = status.label,
                    onSelect = { label -> status = TaskStatus.entries.first { it.label == label } }
                )
                Text("Due date", style = MaterialTheme.typography.labelLarge)
                FilterChipBar(
                    options = listOf("Today", "Tomorrow", "+3 Days", "+7 Days", "None"),
                    selected = when (dueDateIso) {
                        DateUtils.todayIso() -> "Today"
                        DateUtils.offsetDaysIso(1) -> "Tomorrow"
                        DateUtils.offsetDaysIso(3) -> "+3 Days"
                        DateUtils.offsetDaysIso(7) -> "+7 Days"
                        "" -> "None"
                        else -> ""
                    },
                    onSelect = { preset ->
                        dueDateIso = when (preset) {
                            "Today" -> DateUtils.todayIso()
                            "Tomorrow" -> DateUtils.offsetDaysIso(1)
                            "+3 Days" -> DateUtils.offsetDaysIso(3)
                            "+7 Days" -> DateUtils.offsetDaysIso(7)
                            else -> ""
                        }
                    }
                )
                OutlinedTextField(
                    value = dueDateIso,
                    onValueChange = { dueDateIso = it },
                    label = { Text("Custom due date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (projects.isNotEmpty()) {
                    Text("Related project", style = MaterialTheme.typography.labelLarge)
                    FilterChipBar(
                        options = projectLabels,
                        selected = currentProjectLabel,
                        onSelect = { chosen ->
                            selectedProjectId = if (chosen == "None") {
                                null
                            } else {
                                projects.firstOrNull { it.name == chosen }?.id
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        titleError = true
                    } else {
                        val base = initial ?: TaskEntity(title = title.trim())
                        onSave(
                            base.copy(
                                title = title.trim(),
                                description = description.trim(),
                                priority = priority.name,
                                status = status.name,
                                dueDateIso = dueDateIso.trim(),
                                projectId = selectedProjectId
                            )
                        )
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("save_task_button")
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
