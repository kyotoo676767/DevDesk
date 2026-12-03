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
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowStepEntity
import com.example.ui.DevDeskUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DevCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterChipBar
import com.example.ui.components.SampleTag
import com.example.ui.theme.LocalDevDeskColors
import com.example.ui.theme.MonoSmallStyle

@Composable
fun WorkflowScreen(
    uiState: DevDeskUiState,
    onCreateWorkflow: (String, String, List<String>) -> Unit,
    onDeleteWorkflow: (WorkflowEntity) -> Unit,
    onAddStep: (Long, String) -> Unit,
    onToggleStep: (WorkflowStepEntity) -> Unit,
    onDeleteStep: (WorkflowStepEntity) -> Unit,
    onMoveStep: (List<WorkflowStepEntity>, Int, Int) -> Unit,
    onResetWorkflow: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedWorkflowId by remember { mutableLongStateOf(-1L) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingWorkflow by remember { mutableStateOf<WorkflowEntity?>(null) }
    var newStepTitle by remember { mutableStateOf("") }

    val selectedWorkflow = remember(uiState.workflows, selectedWorkflowId) {
        uiState.workflows.firstOrNull { it.id == selectedWorkflowId }
            ?: uiState.workflows.firstOrNull()
    }

    val stepsForSelected = remember(uiState.workflowSteps, selectedWorkflow?.id) {
        val wid = selectedWorkflow?.id ?: return@remember emptyList()
        uiState.workflowSteps
            .filter { it.workflowId == wid }
            .sortedWith(compareBy<WorkflowStepEntity> { it.sortOrder }.thenBy { it.id })
    }

    val completedCount = stepsForSelected.count { it.isCompleted }
    val totalCount = stepsForSelected.size
    val progress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("workflow_screen"),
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
                        text = "${uiState.workflows.size} checklists",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("create_workflow_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Workflow")
                    }
                }

                if (uiState.workflows.isNotEmpty() && selectedWorkflow != null) {
                    FilterChipBar(
                        options = uiState.workflows.map { it.name },
                        selected = selectedWorkflow.name,
                        onSelect = { name ->
                            uiState.workflows.firstOrNull { it.name == name }?.let {
                                selectedWorkflowId = it.id
                            }
                        }
                    )
                }
            }
        }

        if (selectedWorkflow == null) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.AccountTree,
                    title = "No workflows yet",
                    message = "Create a reusable development checklist such as Idea -> Plan -> Build -> Test -> Deploy.",
                    actionLabel = "New Workflow",
                    onAction = { showCreateDialog = true },
                    modifier = Modifier.widthIn(max = 900.dp)
                )
            }
        } else {
            item {
                DevCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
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
                                text = selectedWorkflow.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (selectedWorkflow.isSample) SampleTag()
                        }
                        Row {
                            IconButton(
                                onClick = { onResetWorkflow(selectedWorkflow.id) },
                                modifier = Modifier.testTag("reset_workflow_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Reset checklist progress",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(onClick = { deletingWorkflow = selectedWorkflow }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete workflow",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    if (selectedWorkflow.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedWorkflow.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$completedCount / $totalCount (${(progress * 100).toInt()}%)",
                            style = MonoSmallStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            if (stepsForSelected.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Outlined.AccountTree,
                        title = "No steps in this workflow",
                        message = "Add steps below to start tracking your workflow progress.",
                        modifier = Modifier.widthIn(max = 900.dp)
                    )
                }
            } else {
                itemsIndexed(stepsForSelected, key = { _, s -> s.id }) { index, step ->
                    DevCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 900.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = step.isCompleted,
                                onCheckedChange = { onToggleStep(step) },
                                modifier = Modifier.testTag("workflow_step_checkbox_${step.id}")
                            )
                            Text(
                                text = "${index + 1}.",
                                style = MonoSmallStyle,
                                color = LocalDevDeskColors.current.textMuted,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (step.isCompleted) {
                                    LocalDevDeskColors.current.textMuted
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onMoveStep(stepsForSelected, index, -1) },
                                enabled = index > 0,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowUp,
                                    contentDescription = "Move step up",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveStep(stepsForSelected, index, 1) },
                                enabled = index < stepsForSelected.lastIndex,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Move step down",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteStep(step) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Remove step",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                DevCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newStepTitle,
                            onValueChange = { newStepTitle = it },
                            placeholder = { Text("Add a new step...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_workflow_step_input")
                        )
                        Button(
                            onClick = {
                                if (newStepTitle.isNotBlank()) {
                                    onAddStep(selectedWorkflow.id, newStepTitle)
                                    newStepTitle = ""
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.testTag("add_workflow_step_button")
                        ) {
                            Text("Add")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showCreateDialog) {
        CreateWorkflowDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, desc, steps ->
                onCreateWorkflow(name, desc, steps)
                showCreateDialog = false
            }
        )
    }

    deletingWorkflow?.let { target ->
        ConfirmActionDialog(
            title = "Delete workflow?",
            message = "Delete \"${target.name}\" and all of its steps?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteWorkflow(target)
                deletingWorkflow = null
            },
            onDismiss = { deletingWorkflow = null }
        )
    }
}

@Composable
private fun CreateWorkflowDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var stepsText by remember {
        mutableStateOf("Idea\nPlan\nDesign\nBuild\nTest\nFix\nGit commit\nGitHub push\nDeploy")
    }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Workflow Checklist") },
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
                    label = { Text("Workflow name *") },
                    placeholder = { Text("Release Checklist") },
                    isError = nameError,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workflow_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it },
                    label = { Text("Steps (one per line)") },
                    minLines = 6,
                    maxLines = 10,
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
                        val steps = stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        onCreate(name.trim(), description.trim(), steps)
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("save_workflow_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = MaterialTheme.shapes.small) {
                Text("Cancel")
            }
        }
    )
}
