package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class ProjectStatus(val label: String) {
    PLANNING("Planning"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    companion object {
        fun fromName(value: String): ProjectStatus =
            entries.firstOrNull { it.name == value } ?: PLANNING
    }
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromName(value: String): TaskPriority =
            entries.firstOrNull { it.name == value } ?: MEDIUM
    }
}

enum class TaskStatus(val label: String) {
    TODO("Todo"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    fun next(): TaskStatus = when (this) {
        TODO -> IN_PROGRESS
        IN_PROGRESS -> DONE
        DONE -> TODO
    }

    companion object {
        fun fromName(value: String): TaskStatus =
            entries.firstOrNull { it.name == value } ?: TODO
    }
}

enum class NoteCategory(val label: String) {
    CODING("Coding"),
    SCHOOL("School"),
    PROJECT("Project"),
    IDEAS("Ideas"),
    PERSONAL("Personal");

    companion object {
        fun fromName(value: String): NoteCategory =
            entries.firstOrNull { it.name == value } ?: CODING
    }
}

enum class CommandCategory(val label: String) {
    GIT("Git"),
    NPM("npm"),
    VITE("Vite"),
    REACT("React"),
    WINDOWS("Windows"),
    LINUX("Linux"),
    OTHER("Other");

    companion object {
        fun fromName(value: String): CommandCategory =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}

enum class AccentPreset(val label: String) {
    NAVY("Navy"),
    SLATE("Slate"),
    FOREST("Forest"),
    STEEL("Steel"),
    OCHRE("Ochre");

    companion object {
        fun fromName(value: String): AccentPreset =
            entries.firstOrNull { it.name == value } ?: NAVY
    }
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val status: String = ProjectStatus.PLANNING.name,
    val techStack: String = "",
    val repoUrl: String = "",
    val localPath: String = "",
    val notes: String = "",
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String = "",
    val priority: String = TaskPriority.MEDIUM.name,
    val status: String = TaskStatus.TODO.name,
    val dueDateIso: String = "",
    val projectId: Long? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String = "",
    val category: String = NoteCategory.CODING.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "snippets")
data class SnippetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val language: String = "Kotlin",
    val description: String = "",
    val code: String = "",
    val tags: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "commands")
data class CommandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val command: String,
    val description: String = "",
    val category: String = CommandCategory.GIT.name,
    val isSample: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "workflows")
data class WorkflowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isSample: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "workflow_steps",
    foreignKeys = [
        ForeignKey(
            entity = WorkflowEntity::class,
            parentColumns = ["id"],
            childColumns = ["workflowId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["workflowId"])]
)
data class WorkflowStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val workflowId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "dashboard_workflow_steps")
data class DashboardWorkflowStepEntity(
    @PrimaryKey val id: Int,
    val label: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int
)

@JsonClass(generateAdapter = true)
data class WorkspaceSettings(
    val isDarkTheme: Boolean = true,
    val accentPreset: String = AccentPreset.NAVY.name,
    val activeProjectId: Long = -1L
)

@JsonClass(generateAdapter = true)
data class WorkspaceBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val settings: WorkspaceSettings = WorkspaceSettings(),
    val projects: List<ProjectEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val snippets: List<SnippetEntity> = emptyList(),
    val commands: List<CommandEntity> = emptyList(),
    val workflows: List<WorkflowEntity> = emptyList(),
    val workflowSteps: List<WorkflowStepEntity> = emptyList(),
    val dashboardWorkflowSteps: List<DashboardWorkflowStepEntity> = emptyList()
)
