package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.CommandEntity
import com.example.data.model.DashboardWorkflowStepEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.SnippetEntity
import com.example.data.model.TaskEntity
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowStepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DevDeskDao {

    // Projects
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    suspend fun getProjectsOnce(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("UPDATE projects SET lastOpenedAt = :timestamp WHERE id = :projectId")
    suspend fun touchProjectOpened(projectId: Long, timestamp: Long)

    @Query("DELETE FROM projects WHERE isSample = 1")
    suspend fun deleteSampleProjects()

    @Query("DELETE FROM projects")
    suspend fun clearProjects()

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC, createdAt DESC")
    suspend fun getTasksOnce(): List<TaskEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM tasks")
    suspend fun getNextTaskSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTasks(tasks: List<TaskEntity>)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE isSample = 1")
    suspend fun deleteSampleTasks()

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    suspend fun getNotesOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE isSample = 1")
    suspend fun deleteSampleNotes()

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    // Snippets
    @Query("SELECT * FROM snippets ORDER BY updatedAt DESC")
    fun observeSnippets(): Flow<List<SnippetEntity>>

    @Query("SELECT * FROM snippets ORDER BY updatedAt DESC")
    suspend fun getSnippetsOnce(): List<SnippetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnippet(snippet: SnippetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnippets(snippets: List<SnippetEntity>)

    @Delete
    suspend fun deleteSnippet(snippet: SnippetEntity)

    @Query("DELETE FROM snippets WHERE isSample = 1")
    suspend fun deleteSampleSnippets()

    @Query("DELETE FROM snippets")
    suspend fun clearSnippets()

    // Commands
    @Query("SELECT * FROM commands ORDER BY category ASC, name ASC")
    fun observeCommands(): Flow<List<CommandEntity>>

    @Query("SELECT * FROM commands ORDER BY category ASC, name ASC")
    suspend fun getCommandsOnce(): List<CommandEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommand(command: CommandEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommands(commands: List<CommandEntity>)

    @Delete
    suspend fun deleteCommand(command: CommandEntity)

    @Query("DELETE FROM commands WHERE isSample = 1")
    suspend fun deleteSampleCommands()

    @Query("DELETE FROM commands")
    suspend fun clearCommands()

    // Workflows & Steps
    @Query("SELECT * FROM workflows ORDER BY createdAt ASC")
    fun observeWorkflows(): Flow<List<WorkflowEntity>>

    @Query("SELECT * FROM workflows ORDER BY createdAt ASC")
    suspend fun getWorkflowsOnce(): List<WorkflowEntity>

    @Query("SELECT * FROM workflow_steps ORDER BY sortOrder ASC, id ASC")
    fun observeWorkflowSteps(): Flow<List<WorkflowStepEntity>>

    @Query("SELECT * FROM workflow_steps ORDER BY sortOrder ASC, id ASC")
    suspend fun getWorkflowStepsOnce(): List<WorkflowStepEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM workflow_steps WHERE workflowId = :workflowId")
    suspend fun getNextWorkflowStepOrder(workflowId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkflow(workflow: WorkflowEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflows(workflows: List<WorkflowEntity>)

    @Delete
    suspend fun deleteWorkflow(workflow: WorkflowEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkflowStep(step: WorkflowStepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowSteps(steps: List<WorkflowStepEntity>)

    @Update
    suspend fun updateWorkflowSteps(steps: List<WorkflowStepEntity>)

    @Delete
    suspend fun deleteWorkflowStep(step: WorkflowStepEntity)

    @Query("UPDATE workflow_steps SET isCompleted = 0 WHERE workflowId = :workflowId")
    suspend fun resetWorkflowSteps(workflowId: Long)

    @Query("DELETE FROM workflows WHERE isSample = 1")
    suspend fun deleteSampleWorkflows()

    @Query("DELETE FROM workflows")
    suspend fun clearWorkflows()

    @Query("DELETE FROM workflow_steps")
    suspend fun clearWorkflowSteps()

    // Dashboard Developer Workflow strip (Plan -> Code -> Test -> Commit -> Push)
    @Query("SELECT * FROM dashboard_workflow_steps ORDER BY sortOrder ASC")
    fun observeDashboardWorkflowSteps(): Flow<List<DashboardWorkflowStepEntity>>

    @Query("SELECT * FROM dashboard_workflow_steps ORDER BY sortOrder ASC")
    suspend fun getDashboardWorkflowStepsOnce(): List<DashboardWorkflowStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDashboardWorkflowSteps(steps: List<DashboardWorkflowStepEntity>)

    @Query("UPDATE dashboard_workflow_steps SET isCompleted = :completed WHERE id = :stepId")
    suspend fun setDashboardStepCompleted(stepId: Int, completed: Boolean)

    @Query("UPDATE dashboard_workflow_steps SET isCompleted = 0")
    suspend fun resetDashboardWorkflowSteps()

    @Query("DELETE FROM dashboard_workflow_steps")
    suspend fun clearDashboardWorkflowSteps()

    @Transaction
    suspend fun clearSampleData() {
        deleteSampleTasks()
        deleteSampleNotes()
        deleteSampleSnippets()
        deleteSampleCommands()
        deleteSampleWorkflows()
        deleteSampleProjects()
    }

    @Transaction
    suspend fun clearAllWorkspaceData() {
        clearWorkflowSteps()
        clearWorkflows()
        clearTasks()
        clearNotes()
        clearSnippets()
        clearCommands()
        clearProjects()
        resetDashboardWorkflowSteps()
    }

    @Transaction
    suspend fun replaceAllWorkspaceData(
        projects: List<ProjectEntity>,
        tasks: List<TaskEntity>,
        notes: List<NoteEntity>,
        snippets: List<SnippetEntity>,
        commands: List<CommandEntity>,
        workflows: List<WorkflowEntity>,
        workflowSteps: List<WorkflowStepEntity>,
        dashboardSteps: List<DashboardWorkflowStepEntity>
    ) {
        clearWorkflowSteps()
        clearWorkflows()
        clearTasks()
        clearNotes()
        clearSnippets()
        clearCommands()
        clearProjects()
        clearDashboardWorkflowSteps()

        if (projects.isNotEmpty()) insertProjects(projects)
        if (tasks.isNotEmpty()) insertTasks(tasks)
        if (notes.isNotEmpty()) insertNotes(notes)
        if (snippets.isNotEmpty()) insertSnippets(snippets)
        if (commands.isNotEmpty()) insertCommands(commands)
        if (workflows.isNotEmpty()) insertWorkflows(workflows)
        if (workflowSteps.isNotEmpty()) insertWorkflowSteps(workflowSteps)
        if (dashboardSteps.isNotEmpty()) insertDashboardWorkflowSteps(dashboardSteps)
    }
}
