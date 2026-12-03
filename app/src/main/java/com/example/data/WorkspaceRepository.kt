package com.example.data

import com.example.data.local.DevDeskDao
import com.example.data.local.SettingsDataStore
import com.example.data.model.AccentPreset
import com.example.data.model.CommandEntity
import com.example.data.model.DashboardWorkflowStepEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.SnippetEntity
import com.example.data.model.TaskEntity
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowStepEntity
import com.example.data.model.WorkspaceBackupPayload
import com.example.data.model.WorkspaceSettings
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(
    private val dao: DevDeskDao,
    private val settingsStore: SettingsDataStore
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(WorkspaceBackupPayload::class.java).indent("  ")

    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val tasks: Flow<List<TaskEntity>> = dao.observeTasks()
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val snippets: Flow<List<SnippetEntity>> = dao.observeSnippets()
    val commands: Flow<List<CommandEntity>> = dao.observeCommands()
    val workflows: Flow<List<WorkflowEntity>> = dao.observeWorkflows()
    val workflowSteps: Flow<List<WorkflowStepEntity>> = dao.observeWorkflowSteps()
    val dashboardWorkflowSteps: Flow<List<DashboardWorkflowStepEntity>> = dao.observeDashboardWorkflowSteps()
    val settings: Flow<WorkspaceSettings> = settingsStore.settingsFlow

    suspend fun ensureInitialized() {
        val existingDash = dao.getDashboardWorkflowStepsOnce()
        if (existingDash.isEmpty()) {
            dao.insertDashboardWorkflowSteps(SampleDataSeeder.defaultDashboardSteps())
        }
        if (!settingsStore.hasSeededInitialData()) {
            val now = System.currentTimeMillis()
            val sampleProjects = SampleDataSeeder.sampleProjects(now)
            val insertedIds = sampleProjects.map { dao.upsertProject(it) }
            val firstId = insertedIds.firstOrNull()
            val secondId = insertedIds.getOrNull(1)
            if (firstId != null) {
                settingsStore.setActiveProjectId(firstId)
            }
            dao.insertTasks(SampleDataSeeder.sampleTasks(now, firstId, secondId))
            dao.insertNotes(SampleDataSeeder.sampleNotes(now))
            dao.insertSnippets(SampleDataSeeder.sampleSnippets(now))
            dao.insertCommands(SampleDataSeeder.sampleCommands())
            val (workflow, stepTitles) = SampleDataSeeder.sampleDefaultWorkflow(now)
            val workflowId = dao.upsertWorkflow(workflow)
            dao.insertWorkflowSteps(SampleDataSeeder.buildSampleWorkflowSteps(workflowId, stepTitles))
            settingsStore.markSeeded()
        }
    }

    // Projects
    suspend fun saveProject(project: ProjectEntity): Long {
        val now = System.currentTimeMillis()
        val id = dao.upsertProject(project.copy(updatedAt = now, isSample = false))
        val currentSettings = settingsStore.getSettingsOnce()
        if (currentSettings.activeProjectId <= 0L) {
            settingsStore.setActiveProjectId(id)
        }
        return id
    }

    suspend fun deleteProject(project: ProjectEntity) {
        dao.deleteProject(project)
        val current = settingsStore.getSettingsOnce()
        if (current.activeProjectId == project.id) {
            val remaining = dao.getProjectsOnce().firstOrNull()?.id ?: -1L
            settingsStore.setActiveProjectId(remaining)
        }
    }

    suspend fun openProject(projectId: Long) {
        dao.touchProjectOpened(projectId, System.currentTimeMillis())
    }

    suspend fun setActiveProject(projectId: Long) {
        settingsStore.setActiveProjectId(projectId)
        dao.touchProjectOpened(projectId, System.currentTimeMillis())
    }

    // Tasks
    suspend fun saveTask(task: TaskEntity): Long {
        val finalTask = if (task.id == 0L) {
            task.copy(
                sortOrder = dao.getNextTaskSortOrder(),
                createdAt = System.currentTimeMillis(),
                isSample = false
            )
        } else {
            task.copy(isSample = false)
        }
        return dao.upsertTask(finalTask)
    }

    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    suspend fun swapTaskOrder(first: TaskEntity, second: TaskEntity) {
        val firstOrder = first.sortOrder
        val secondOrder = second.sortOrder
        val updatedFirst = first.copy(sortOrder = if (firstOrder == secondOrder) secondOrder + 1 else secondOrder)
        val updatedSecond = second.copy(sortOrder = firstOrder)
        dao.updateTasks(listOf(updatedFirst, updatedSecond))
    }

    // Notes
    suspend fun saveNote(note: NoteEntity): Long {
        val now = System.currentTimeMillis()
        val finalNote = if (note.id == 0L) {
            note.copy(createdAt = now, updatedAt = now, isSample = false)
        } else {
            note.copy(updatedAt = now, isSample = false)
        }
        return dao.upsertNote(finalNote)
    }

    suspend fun deleteNote(note: NoteEntity) = dao.deleteNote(note)

    // Snippets
    suspend fun saveSnippet(snippet: SnippetEntity): Long {
        return dao.upsertSnippet(snippet.copy(updatedAt = System.currentTimeMillis(), isSample = false))
    }

    suspend fun deleteSnippet(snippet: SnippetEntity) = dao.deleteSnippet(snippet)

    // Commands
    suspend fun saveCommand(command: CommandEntity): Long {
        return dao.upsertCommand(command.copy(isSample = false))
    }

    suspend fun deleteCommand(command: CommandEntity) = dao.deleteCommand(command)

    // Workflows
    suspend fun createWorkflow(name: String, description: String, initialSteps: List<String>): Long {
        val workflowId = dao.upsertWorkflow(
            WorkflowEntity(
                name = name.trim(),
                description = description.trim(),
                createdAt = System.currentTimeMillis(),
                isSample = false
            )
        )
        val steps = initialSteps
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { idx, title ->
                WorkflowStepEntity(
                    workflowId = workflowId,
                    title = title,
                    isCompleted = false,
                    sortOrder = idx
                )
            }
        if (steps.isNotEmpty()) {
            dao.insertWorkflowSteps(steps)
        }
        return workflowId
    }

    suspend fun updateWorkflow(workflow: WorkflowEntity) {
        dao.upsertWorkflow(workflow.copy(isSample = false))
    }

    suspend fun deleteWorkflow(workflow: WorkflowEntity) = dao.deleteWorkflow(workflow)

    suspend fun addWorkflowStep(workflowId: Long, title: String) {
        val nextOrder = dao.getNextWorkflowStepOrder(workflowId)
        dao.upsertWorkflowStep(
            WorkflowStepEntity(
                workflowId = workflowId,
                title = title.trim(),
                isCompleted = false,
                sortOrder = nextOrder
            )
        )
    }

    suspend fun toggleWorkflowStep(step: WorkflowStepEntity) {
        dao.upsertWorkflowStep(step.copy(isCompleted = !step.isCompleted))
    }

    suspend fun deleteWorkflowStep(step: WorkflowStepEntity) {
        dao.deleteWorkflowStep(step)
    }

    suspend fun swapWorkflowSteps(first: WorkflowStepEntity, second: WorkflowStepEntity) {
        val firstOrder = first.sortOrder
        val secondOrder = second.sortOrder
        dao.updateWorkflowSteps(
            listOf(
                first.copy(sortOrder = if (firstOrder == secondOrder) secondOrder + 1 else secondOrder),
                second.copy(sortOrder = firstOrder)
            )
        )
    }

    suspend fun resetWorkflow(workflowId: Long) = dao.resetWorkflowSteps(workflowId)

    // Dashboard workflow strip
    suspend fun toggleDashboardStep(step: DashboardWorkflowStepEntity) {
        dao.setDashboardStepCompleted(step.id, !step.isCompleted)
    }

    suspend fun resetDashboardSteps() {
        dao.resetDashboardWorkflowSteps()
    }

    // Settings
    suspend fun setDarkTheme(isDark: Boolean) = settingsStore.setDarkTheme(isDark)

    suspend fun setAccentPreset(preset: AccentPreset) = settingsStore.setAccentPreset(preset)

    suspend fun clearSampleData() {
        dao.clearSampleData()
        val remaining = dao.getProjectsOnce()
        val currentActive = settingsStore.getSettingsOnce().activeProjectId
        if (remaining.none { it.id == currentActive }) {
            settingsStore.setActiveProjectId(remaining.firstOrNull()?.id ?: -1L)
        }
    }

    suspend fun clearAllLocalData() {
        dao.clearAllWorkspaceData()
        settingsStore.resetSettingsPreservingTheme()
    }

    // JSON Export & Import
    suspend fun exportWorkspaceJson(): String {
        val payload = WorkspaceBackupPayload(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            settings = settingsStore.getSettingsOnce(),
            projects = dao.getProjectsOnce(),
            tasks = dao.getTasksOnce(),
            notes = dao.getNotesOnce(),
            snippets = dao.getSnippetsOnce(),
            commands = dao.getCommandsOnce(),
            workflows = dao.getWorkflowsOnce(),
            workflowSteps = dao.getWorkflowStepsOnce(),
            dashboardWorkflowSteps = dao.getDashboardWorkflowStepsOnce()
        )
        return backupAdapter.toJson(payload)
    }

    suspend fun importWorkspaceJson(rawJson: String): Result<String> {
        return try {
            val payload = backupAdapter.fromJson(rawJson)
                ?: return Result.failure(IllegalArgumentException("Empty or invalid JSON backup."))
            val dashSteps = payload.dashboardWorkflowSteps.ifEmpty {
                SampleDataSeeder.defaultDashboardSteps()
            }
            dao.replaceAllWorkspaceData(
                projects = payload.projects,
                tasks = payload.tasks,
                notes = payload.notes,
                snippets = payload.snippets,
                commands = payload.commands,
                workflows = payload.workflows,
                workflowSteps = payload.workflowSteps,
                dashboardSteps = dashSteps
            )
            settingsStore.applySettings(payload.settings)
            val total = payload.projects.size + payload.tasks.size + payload.notes.size +
                payload.snippets.size + payload.commands.size + payload.workflows.size
            Result.success("Imported $total workspace records successfully.")
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Invalid DevDesk JSON: ${e.message ?: "Parse error"}"))
        }
    }
}
