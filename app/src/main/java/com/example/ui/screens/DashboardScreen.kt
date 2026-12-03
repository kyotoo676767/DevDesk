package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DashboardWorkflowStepEntity
import com.example.data.model.NoteCategory
import com.example.data.model.NoteEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectStatus
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.DevDeskUiState
import com.example.ui.WorkspaceDestination
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SampleTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalDevDeskColors
import com.example.ui.theme.MonoSmallStyle
import com.example.util.DateUtils

enum class DashboardQuickAction {
    NEW_PROJECT,
    NEW_TASK,
    NEW_NOTE,
    NEW_SNIPPET
}

@Composable
fun DashboardScreen(
    uiState: DevDeskUiState,
    onNavigate: (WorkspaceDestination) -> Unit,
    onQuickAction: (DashboardQuickAction) -> Unit,
    onToggleDashboardStep: (DashboardWorkflowStepEntity) -> Unit,
    onResetDashboardSteps: () -> Unit,
    onToggleTaskDone: (TaskEntity) -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onClearSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember { DateUtils.greetingForCurrentHour() }
    val todayFormatted = remember { DateUtils.formattedTodayHeader() }
    val todayTasks = remember(uiState.tasks) {
        uiState.tasks.filter { task ->
            val status = TaskStatus.fromName(task.status)
            DateUtils.isTodayOrOverdue(task.dueDateIso) && status != TaskStatus.DONE
        }
    }
    val recentProjects = remember(uiState.projects) {
        uiState.projects.sortedByDescending { it.lastOpenedAt }.take(3)
    }
    val recentNotes = remember(uiState.notes) {
        uiState.notes.sortedByDescending { it.updatedAt }.take(3)
    }
    val projectsById = remember(uiState.projects) {
        uiState.projects.associateBy { it.id }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = todayFormatted,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.hasSampleData) {
            item {
                DevCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Sample workspace entries are loaded for preview.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onClearSampleData,
                            modifier = Modifier.testTag("dashboard_clear_sample_button")
                        ) {
                            Text(text = "Remove sample", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Quick Actions")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        label = "New Project",
                        icon = Icons.Outlined.Folder,
                        onClick = { onQuickAction(DashboardQuickAction.NEW_PROJECT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_new_project")
                    )
                    QuickActionTile(
                        label = "New Task",
                        icon = Icons.Outlined.TaskAlt,
                        onClick = { onQuickAction(DashboardQuickAction.NEW_TASK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_new_task")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        label = "New Note",
                        icon = Icons.Outlined.Description,
                        onClick = { onQuickAction(DashboardQuickAction.NEW_NOTE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_new_note")
                    )
                    QuickActionTile(
                        label = "Add Snippet",
                        icon = Icons.Outlined.Code,
                        onClick = { onQuickAction(DashboardQuickAction.NEW_SNIPPET) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_new_snippet")
                    )
                }
            }
        }

        // Current Active Project
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Active Project",
                    actionLabel = "All Projects",
                    onActionClick = { onNavigate(WorkspaceDestination.PROJECTS) }
                )
                val active = uiState.activeProject
                if (active == null) {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Folder,
                        title = "No active project",
                        message = "Create a project to pin your current work here.",
                        actionLabel = "New Project",
                        onAction = { onQuickAction(DashboardQuickAction.NEW_PROJECT) }
                    )
                } else {
                    ActiveProjectCard(
                        project = active,
                        openTaskCount = uiState.tasks.count {
                            it.projectId == active.id && TaskStatus.fromName(it.status) != TaskStatus.DONE
                        },
                        onOpen = {
                            onOpenProject(active)
                            onNavigate(WorkspaceDestination.PROJECTS)
                        }
                    )
                }
            }
        }

        // Developer Workflow Strip (Plan -> Code -> Test -> Commit -> Push)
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
                        text = "Developer Workflow",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val done = uiState.dashboardWorkflowSteps.count { it.isCompleted }
                        val total = uiState.dashboardWorkflowSteps.size
                        Text(
                            text = "$done/$total",
                            style = MonoSmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = onResetDashboardSteps,
                            modifier = Modifier.testTag("reset_dashboard_workflow_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Reset developer workflow",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                DevCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.dashboardWorkflowSteps.forEachIndexed { index, step ->
                            WorkflowStepChip(
                                step = step,
                                onToggle = { onToggleDashboardStep(step) }
                            )
                            if (index < uiState.dashboardWorkflowSteps.lastIndex) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = LocalDevDeskColors.current.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tasks for Today
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Tasks for Today",
                    count = todayTasks.size,
                    actionLabel = "All Tasks",
                    onActionClick = { onNavigate(WorkspaceDestination.TASKS) }
                )
                if (todayTasks.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Outlined.TaskAlt,
                        title = "No open tasks for today",
                        message = "You are all caught up for today. Add a task if something comes up.",
                        actionLabel = "New Task",
                        onAction = { onQuickAction(DashboardQuickAction.NEW_TASK) }
                    )
                } else {
                    DevCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                        todayTasks.forEachIndexed { index, task ->
                            DashboardTaskRow(
                                task = task,
                                projectName = task.projectId?.let { projectsById[it]?.name },
                                onToggle = { onToggleTaskDone(task) }
                            )
                            if (index < todayTasks.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recently Opened Projects
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Recently Opened Projects",
                    count = recentProjects.size,
                    actionLabel = "Manage",
                    onActionClick = { onNavigate(WorkspaceDestination.PROJECTS) }
                )
                if (recentProjects.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Folder,
                        title = "No recent projects",
                        message = "Projects you open or edit will appear here for quick access."
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentProjects.forEach { project ->
                            DevCard(
                                onClick = {
                                    onOpenProject(project)
                                    onNavigate(WorkspaceDestination.PROJECTS)
                                },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = project.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (project.isSample) SampleTag()
                                        }
                                        if (project.techStack.isNotBlank()) {
                                            Text(
                                                text = project.techStack,
                                                style = MonoSmallStyle,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    ProjectStatusBadge(ProjectStatus.fromName(project.status))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Notes
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Quick Notes",
                    count = recentNotes.size,
                    actionLabel = "All Notes",
                    onActionClick = { onNavigate(WorkspaceDestination.NOTES) }
                )
                if (recentNotes.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Description,
                        title = "No notes yet",
                        message = "Jot down technical reminders, class summaries, or architecture notes.",
                        actionLabel = "New Note",
                        onAction = { onQuickAction(DashboardQuickAction.NEW_NOTE) }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentNotes.forEach { note ->
                            DashboardNoteCard(
                                note = note,
                                onClick = { onNavigate(WorkspaceDestination.NOTES) }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DevCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActiveProjectCard(
    project: ProjectEntity,
    openTaskCount: Int,
    onOpen: () -> Unit
) {
    val status = ProjectStatus.fromName(project.status)
    DevCard(
        onClick = onOpen,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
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
                    text = project.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (project.isSample) SampleTag()
            }
            ProjectStatusBadge(status)
        }
        if (project.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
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
                text = project.localPath.ifBlank { project.techStack.ifBlank { "No local path set" } },
                style = MonoSmallStyle,
                color = LocalDevDeskColors.current.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$openTaskCount open tasks",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WorkflowStepChip(
    step: DashboardWorkflowStepEntity,
    onToggle: () -> Unit
) {
    val ext = LocalDevDeskColors.current
    val bgColor = if (step.isCompleted) ext.successContainer else MaterialTheme.colorScheme.surfaceVariant
    val fgColor = if (step.isCompleted) ext.success else MaterialTheme.colorScheme.onSurface
    val border = if (step.isCompleted) ext.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant

    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, border),
        modifier = Modifier.testTag("dashboard_workflow_step_${step.label.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (step.isCompleted) Icons.Outlined.Check else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (step.isCompleted) "${step.label} completed" else "${step.label} pending",
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = step.label,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor
            )
        }
    }
}

@Composable
private fun DashboardTaskRow(
    task: TaskEntity,
    projectName: String?,
    onToggle: () -> Unit
) {
    val isDone = TaskStatus.fromName(task.status) == TaskStatus.DONE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isDone,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag("dashboard_task_checkbox_${task.id}")
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDone) LocalDevDeskColors.current.textMuted else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (projectName != null) {
                Text(
                    text = projectName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        TaskPriorityBadge(TaskPriority.fromName(task.priority))
    }
}

@Composable
private fun DashboardNoteCard(
    note: NoteEntity,
    onClick: () -> Unit
) {
    DevCard(onClick = onClick, contentPadding = PaddingValues(14.dp)) {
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
                    style = MaterialTheme.typography.titleSmall,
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
                text = note.content.replace("\n", " "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProjectStatusBadge(status: ProjectStatus) {
    val ext = LocalDevDeskColors.current
    val (bg, fg) = when (status) {
        ProjectStatus.PLANNING -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        ProjectStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        ProjectStatus.COMPLETED -> ext.successContainer to ext.success
    }
    StatusPill(label = status.label, containerColor = bg, contentColor = fg)
}

@Composable
fun TaskPriorityBadge(priority: TaskPriority) {
    val ext = LocalDevDeskColors.current
    val (bg, fg) = when (priority) {
        TaskPriority.HIGH -> ext.dangerContainer to ext.danger
        TaskPriority.MEDIUM -> ext.warningContainer to ext.warning
        TaskPriority.LOW -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    StatusPill(label = priority.label, containerColor = bg, contentColor = fg)
}
