package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.NoteCategory
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskPriority
import com.example.ui.theme.MonoCodeStyle
import com.example.util.DateUtils

enum class QuickCaptureMode(val label: String) {
    TASK("Task"),
    NOTE("Note"),
    IDEA("Idea"),
    SNIPPET("Snippet")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCaptureBottomSheet(
    projects: List<ProjectEntity>,
    initialMode: QuickCaptureMode = QuickCaptureMode.TASK,
    onDismiss: () -> Unit,
    onSaveTask: (title: String, priority: TaskPriority, dueDateIso: String, projectId: Long?) -> Unit,
    onSaveNote: (title: String, content: String, category: NoteCategory) -> Unit,
    onSaveSnippet: (title: String, language: String, code: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mode by remember { mutableStateOf(initialMode) }

    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var dueDateIso by remember { mutableStateOf(DateUtils.todayIso()) }
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    var noteCategory by remember { mutableStateOf(NoteCategory.CODING) }
    var snippetLanguage by remember { mutableStateOf("Kotlin") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("quick_capture_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Quick Capture",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            FilterChipBar(
                options = QuickCaptureMode.entries.map { it.label },
                selected = mode.label,
                onSelect = { chosen ->
                    mode = QuickCaptureMode.entries.first { it.label == chosen }
                    errorMsg = null
                }
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = {
                    Text(
                        when (mode) {
                            QuickCaptureMode.TASK -> "Task title *"
                            QuickCaptureMode.NOTE -> "Note title *"
                            QuickCaptureMode.IDEA -> "Idea title *"
                            QuickCaptureMode.SNIPPET -> "Snippet title *"
                        }
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_capture_title_input")
            )

            when (mode) {
                QuickCaptureMode.TASK -> {
                    Text("Priority", style = MaterialTheme.typography.labelLarge)
                    FilterChipBar(
                        options = TaskPriority.entries.map { it.label },
                        selected = priority.label,
                        onSelect = { chosen ->
                            priority = TaskPriority.entries.first { it.label == chosen }
                        }
                    )
                    Text("Due date", style = MaterialTheme.typography.labelLarge)
                    FilterChipBar(
                        options = listOf("Today", "Tomorrow", "+3 Days", "None"),
                        selected = when (dueDateIso) {
                            DateUtils.todayIso() -> "Today"
                            DateUtils.offsetDaysIso(1) -> "Tomorrow"
                            DateUtils.offsetDaysIso(3) -> "+3 Days"
                            "" -> "None"
                            else -> ""
                        },
                        onSelect = { chosen ->
                            dueDateIso = when (chosen) {
                                "Today" -> DateUtils.todayIso()
                                "Tomorrow" -> DateUtils.offsetDaysIso(1)
                                "+3 Days" -> DateUtils.offsetDaysIso(3)
                                else -> ""
                            }
                        }
                    )
                    if (projects.isNotEmpty()) {
                        val projOptions = listOf("None") + projects.map { it.name }
                        val currentProj = projects.firstOrNull { it.id == selectedProjectId }?.name ?: "None"
                        Text("Related project", style = MaterialTheme.typography.labelLarge)
                        FilterChipBar(
                            options = projOptions,
                            selected = currentProj,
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

                QuickCaptureMode.NOTE -> {
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    FilterChipBar(
                        options = NoteCategory.entries.map { it.label },
                        selected = noteCategory.label,
                        onSelect = { chosen ->
                            noteCategory = NoteCategory.entries.first { it.label == chosen }
                        }
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Note content") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_capture_body_input")
                    )
                }

                QuickCaptureMode.IDEA -> {
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Idea details (saved to Ideas category)") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_capture_body_input")
                    )
                }

                QuickCaptureMode.SNIPPET -> {
                    OutlinedTextField(
                        value = snippetLanguage,
                        onValueChange = { snippetLanguage = it },
                        label = { Text("Language") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = {
                            body = it
                            errorMsg = null
                        },
                        label = { Text("Code *") },
                        textStyle = MonoCodeStyle,
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_capture_body_input")
                    )
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        when (mode) {
                            QuickCaptureMode.TASK -> {
                                if (title.trim().isEmpty()) {
                                    errorMsg = "Enter a task title."
                                } else {
                                    onSaveTask(title, priority, dueDateIso, selectedProjectId)
                                    onDismiss()
                                }
                            }
                            QuickCaptureMode.NOTE -> {
                                if (title.trim().isEmpty()) {
                                    errorMsg = "Enter a note title."
                                } else {
                                    onSaveNote(title, body, noteCategory)
                                    onDismiss()
                                }
                            }
                            QuickCaptureMode.IDEA -> {
                                if (title.trim().isEmpty()) {
                                    errorMsg = "Enter an idea title."
                                } else {
                                    onSaveNote(title, body, NoteCategory.IDEAS)
                                    onDismiss()
                                }
                            }
                            QuickCaptureMode.SNIPPET -> {
                                when {
                                    title.trim().isEmpty() -> errorMsg = "Enter a snippet title."
                                    body.trim().isEmpty() -> errorMsg = "Enter code content."
                                    else -> {
                                        onSaveSnippet(title, snippetLanguage, body)
                                        onDismiss()
                                    }
                                }
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_capture_save_button")
                ) {
                    Text("Save")
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
