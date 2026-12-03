package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WorkspaceRepository
import com.example.data.local.DevDeskDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.AccentPreset
import com.example.data.model.CommandEntity
import com.example.data.model.DashboardWorkflowStepEntity
import com.example.data.model.NoteCategory
import com.example.data.model.NoteEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.SnippetEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowStepEntity
import com.example.data.model.WorkspaceSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class WorkspaceDestination(val label: String) {
    DASHBOARD("Dashboard"),
    PROJECTS("Projects"),
    TASKS("Tasks"),
    NOTES("Notes"),
    SNIPPETS("Snippets"),
    COMMANDS("Commands"),
    TOOLBOX("Toolbox"),
    WORKFLOW("Workflow"),
    SETTINGS("Settings")
}

data class DevDeskUiState(
    val isReady: Boolean = false,
    val settings: WorkspaceSettings = WorkspaceSettings(),
    val projects: List<ProjectEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val snippets: List<SnippetEntity> = emptyList(),
    val commands: List<CommandEntity> = emptyList(),
    val workflows: List<WorkflowEntity> = emptyList(),
    val workflowSteps: List<WorkflowStepEntity> = emptyList(),
    val dashboardWorkflowSteps: List<DashboardWorkflowStepEntity> = emptyList()
) {
    val activeProject: ProjectEntity?
        get() = projects.firstOrNull { it.id == settings.activeProjectId } ?: projects.firstOrNull()

    val hasSampleData: Boolean
        get() = projects.any { it.isSample } ||
            tasks.any { it.isSample } ||
            notes.any { it.isSample } ||
            snippets.any { it.isSample } ||
            commands.any { it.isSample } ||
            workflows.any { it.isSample }

    val accentPreset: AccentPreset
        get() = AccentPreset.fromName(settings.accentPreset)
}

class DevDeskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkspaceRepository(
        dao = DevDeskDatabase.getInstance(application).devDeskDao(),
        settingsStore = SettingsDataStore(application)
    )

    private val _isReady = MutableStateFlow(false)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    val uiState: StateFlow<DevDeskUiState> = combine(
        _isReady,
        repository.settings,
        repository.projects,
        repository.tasks,
        repository.notes
    ) { ready, settings, projects, tasks, notes ->
        DevDeskUiState(
            isReady = ready,
            settings = settings,
            projects = projects,
            tasks = tasks,
            notes = notes
        )
    }.combine(
        combine(
            repository.snippets,
            repository.commands,
            repository.workflows,
            repository.workflowSteps,
            repository.dashboardWorkflowSteps
        ) { snippets, commands, workflows, workflowSteps, dashSteps ->
            SecondaryCollections(snippets, commands, workflows, workflowSteps, dashSteps)
        }
    ) { base, secondary ->
        base.copy(
            snippets = secondary.snippets,
            commands = secondary.commands,
            workflows = secondary.workflows,
            workflowSteps = secondary.workflowSteps,
            dashboardWorkflowSteps = secondary.dashSteps
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DevDeskUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _isReady.value = true
        }
    }

    fun notify(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    // Projects
    fun saveProject(project: ProjectEntity) {
        viewModelScope.launch {
            val isNew = project.id == 0L
            repository.saveProject(project)
            notify(if (isNew) "Project created." else "Project updated.")
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
            notify("Project deleted.")
        }
    }

    fun openProject(projectId: Long) {
        viewModelScope.launch {
            repository.openProject(projectId)
        }
    }

    fun setActiveProject(projectId: Long) {
        viewModelScope.launch {
            repository.setActiveProject(projectId)
            notify("Active project updated.")
        }
    }

    // Tasks
    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            val isNew = task.id == 0L
            repository.saveTask(task)
            notify(if (isNew) "Task saved." else "Task updated.")
        }
    }

    fun cycleTaskStatus(task: TaskEntity) {
        viewModelScope.launch {
            val next = TaskStatus.fromName(task.status).next()
            repository.saveTask(task.copy(status = next.name))
        }
    }

    fun toggleTaskDone(task: TaskEntity) {
        viewModelScope.launch {
            val current = TaskStatus.fromName(task.status)
            val updated = if (current == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
            repository.saveTask(task.copy(status = updated.name))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            notify("Task deleted.")
        }
    }

    fun moveTask(list: List<TaskEntity>, index: Int, delta: Int) {
        val targetIndex = index + delta
        if (index !in list.indices || targetIndex !in list.indices) return
        viewModelScope.launch {
            repository.swapTaskOrder(list[index], list[targetIndex])
        }
    }

    // Notes
    fun saveNote(note: NoteEntity) {
        viewModelScope.launch {
            val isNew = note.id == 0L
            repository.saveNote(note)
            notify(if (isNew) "Note saved." else "Note updated.")
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            notify("Note deleted.")
        }
    }

    // Snippets
    fun saveSnippet(snippet: SnippetEntity) {
        viewModelScope.launch {
            val isNew = snippet.id == 0L
            repository.saveSnippet(snippet)
            notify(if (isNew) "Snippet saved." else "Snippet updated.")
        }
    }

    fun deleteSnippet(snippet: SnippetEntity) {
        viewModelScope.launch {
            repository.deleteSnippet(snippet)
            notify("Snippet deleted.")
        }
    }

    // Commands
    fun saveCommand(command: CommandEntity) {
        viewModelScope.launch {
            val isNew = command.id == 0L
            repository.saveCommand(command)
            notify(if (isNew) "Command saved." else "Command updated.")
        }
    }

    fun deleteCommand(command: CommandEntity) {
        viewModelScope.launch {
            repository.deleteCommand(command)
            notify("Command deleted.")
        }
    }

    // Workflows
    fun createWorkflow(name: String, description: String, steps: List<String>) {
        viewModelScope.launch {
            repository.createWorkflow(name, description, steps)
            notify("Workflow created.")
        }
    }

    fun updateWorkflow(workflow: WorkflowEntity) {
        viewModelScope.launch {
            repository.updateWorkflow(workflow)
            notify("Workflow updated.")
        }
    }

    fun deleteWorkflow(workflow: WorkflowEntity) {
        viewModelScope.launch {
            repository.deleteWorkflow(workflow)
            notify("Workflow deleted.")
        }
    }

    fun addWorkflowStep(workflowId: Long, title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addWorkflowStep(workflowId, title)
        }
    }

    fun toggleWorkflowStep(step: WorkflowStepEntity) {
        viewModelScope.launch {
            repository.toggleWorkflowStep(step)
        }
    }

    fun deleteWorkflowStep(step: WorkflowStepEntity) {
        viewModelScope.launch {
            repository.deleteWorkflowStep(step)
        }
    }

    fun moveWorkflowStep(steps: List<WorkflowStepEntity>, index: Int, delta: Int) {
        val target = index + delta
        if (index !in steps.indices || target !in steps.indices) return
        viewModelScope.launch {
            repository.swapWorkflowSteps(steps[index], steps[target])
        }
    }

    fun resetWorkflow(workflowId: Long) {
        viewModelScope.launch {
            repository.resetWorkflow(workflowId)
            notify("Workflow progress reset.")
        }
    }

    // Dashboard workflow strip
    fun toggleDashboardStep(step: DashboardWorkflowStepEntity) {
        viewModelScope.launch {
            repository.toggleDashboardStep(step)
        }
    }

    fun resetDashboardSteps() {
        viewModelScope.launch {
            repository.resetDashboardSteps()
            notify("Developer workflow reset.")
        }
    }

    // Quick Capture helpers
    fun quickCaptureTask(title: String, priority: TaskPriority, dueDateIso: String, projectId: Long?) {
        viewModelScope.launch {
            repository.saveTask(
                TaskEntity(
                    title = title.trim(),
                    priority = priority.name,
                    status = TaskStatus.TODO.name,
                    dueDateIso = dueDateIso,
                    projectId = projectId
                )
            )
            notify("Task captured.")
        }
    }

    fun quickCaptureNote(title: String, content: String, category: NoteCategory) {
        viewModelScope.launch {
            repository.saveNote(
                NoteEntity(
                    title = title.trim(),
                    content = content.trim(),
                    category = category.name
                )
            )
            notify(if (category == NoteCategory.IDEAS) "Idea captured." else "Note captured.")
        }
    }

    fun quickCaptureSnippet(title: String, language: String, code: String) {
        viewModelScope.launch {
            repository.saveSnippet(
                SnippetEntity(
                    title = title.trim(),
                    language = language.trim().ifEmpty { "Plain Text" },
                    code = code
                )
            )
            notify("Code snippet captured.")
        }
    }

    // Settings & Backup
    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(isDark) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { repository.setAccentPreset(preset) }
    }

    fun clearSampleData() {
        viewModelScope.launch {
            repository.clearSampleData()
            notify("Sample data removed.")
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllLocalData()
            notify("All local workspace data cleared.")
        }
    }

    fun exportWorkspaceJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportWorkspaceJson()
            onReady(json)
        }
    }

    fun importWorkspaceJson(rawJson: String, onDone: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val result = repository.importWorkspaceJson(rawJson)
            result.fold(
                onSuccess = { msg ->
                    notify(msg)
                    onDone?.invoke(true)
                },
                onFailure = { err ->
                    notify(err.message ?: "Import failed.")
                    onDone?.invoke(false)
                }
            )
        }
    }

    private data class SecondaryCollections(
        val snippets: List<SnippetEntity>,
        val commands: List<CommandEntity>,
        val workflows: List<WorkflowEntity>,
        val workflowSteps: List<WorkflowStepEntity>,
        val dashSteps: List<DashboardWorkflowStepEntity>
    )
}
