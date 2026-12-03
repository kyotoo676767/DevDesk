package com.example.data

import com.example.data.model.CommandCategory
import com.example.data.model.CommandEntity
import com.example.data.model.DashboardWorkflowStepEntity
import com.example.data.model.NoteCategory
import com.example.data.model.NoteEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectStatus
import com.example.data.model.SnippetEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowStepEntity
import com.example.util.DateUtils

object SampleDataSeeder {

    fun defaultDashboardSteps(): List<DashboardWorkflowStepEntity> = listOf(
        DashboardWorkflowStepEntity(id = 1, label = "Plan", isCompleted = true, sortOrder = 0),
        DashboardWorkflowStepEntity(id = 2, label = "Code", isCompleted = true, sortOrder = 1),
        DashboardWorkflowStepEntity(id = 3, label = "Test", isCompleted = false, sortOrder = 2),
        DashboardWorkflowStepEntity(id = 4, label = "Commit", isCompleted = false, sortOrder = 3),
        DashboardWorkflowStepEntity(id = 5, label = "Push", isCompleted = false, sortOrder = 4)
    )

    fun sampleProjects(now: Long): List<ProjectEntity> = listOf(
        ProjectEntity(
            name = "Portfolio CLI Engine",
            description = "Static site generator written in TypeScript that converts markdown case studies into clean HTML.",
            status = ProjectStatus.IN_PROGRESS.name,
            techStack = "TypeScript, Vite, Node.js",
            repoUrl = "https://github.com/devdesk-sample/portfolio-cli",
            localPath = "~/workspace/portfolio-cli",
            notes = "Next focus: add incremental rebuild watcher and clean up frontmatter schema validation.",
            lastOpenedAt = now,
            updatedAt = now,
            isSample = true
        ),
        ProjectEntity(
            name = "CS-304 Graph Visualizer",
            description = "Interactive shortest-path explorer for university algorithms coursework covering Dijkstra and A*.",
            status = ProjectStatus.PLANNING.name,
            techStack = "React, Canvas API, Vitest",
            repoUrl = "https://github.com/devdesk-sample/graph-visualizer",
            localPath = "~/school/cs304/graph-visualizer",
            notes = "Draft adjacency list data structure and benchmark grids up to 80x80 nodes.",
            lastOpenedAt = now - 3_600_000L,
            updatedAt = now - 7_200_000L,
            isSample = true
        ),
        ProjectEntity(
            name = "Dotfiles & Shell Kit",
            description = "Cross-platform terminal aliases, tmux layouts, and Neovim configuration for clean machine setup.",
            status = ProjectStatus.COMPLETED.name,
            techStack = "Bash, Zsh, Lua",
            repoUrl = "https://github.com/devdesk-sample/dotfiles",
            localPath = "~/.dotfiles",
            notes = "Verified idempotent install script on Ubuntu 24.04 and WSL2.",
            lastOpenedAt = now - 86_400_000L,
            updatedAt = now - 86_400_000L,
            isSample = true
        )
    )

    fun sampleTasks(now: Long, firstProjectId: Long?, secondProjectId: Long?): List<TaskEntity> {
        val today = DateUtils.todayIso()
        val tomorrow = DateUtils.offsetDaysIso(1)
        val inThreeDays = DateUtils.offsetDaysIso(3)
        return listOf(
            TaskEntity(
                title = "Implement markdown frontmatter validator",
                description = "Ensure title, date, and tags fields fail gracefully with line numbers.",
                priority = TaskPriority.HIGH.name,
                status = TaskStatus.IN_PROGRESS.name,
                dueDateIso = today,
                projectId = firstProjectId,
                sortOrder = 0,
                createdAt = now - 10_000L,
                isSample = true
            ),
            TaskEntity(
                title = "Write unit tests for slug generator",
                description = "Cover punctuation stripping, unicode normalization, and duplicate slugs.",
                priority = TaskPriority.MEDIUM.name,
                status = TaskStatus.TODO.name,
                dueDateIso = today,
                projectId = firstProjectId,
                sortOrder = 1,
                createdAt = now - 20_000L,
                isSample = true
            ),
            TaskEntity(
                title = "Finish CS-304 Dijkstra complexity writeup",
                description = "Compare binary heap vs adjacency matrix runtime on sparse graphs.",
                priority = TaskPriority.HIGH.name,
                status = TaskStatus.TODO.name,
                dueDateIso = tomorrow,
                projectId = secondProjectId,
                sortOrder = 2,
                createdAt = now - 30_000L,
                isSample = true
            ),
            TaskEntity(
                title = "Review keyboard shortcuts for project navigation",
                description = "Draft concise shortcut list for quick switching and note filtering.",
                priority = TaskPriority.LOW.name,
                status = TaskStatus.TODO.name,
                dueDateIso = inThreeDays,
                projectId = null,
                sortOrder = 3,
                createdAt = now - 40_000L,
                isSample = true
            ),
            TaskEntity(
                title = "Set up clean ESLint flat config",
                description = "Remove legacy rc file and verify pre-commit hook.",
                priority = TaskPriority.MEDIUM.name,
                status = TaskStatus.DONE.name,
                dueDateIso = today,
                projectId = firstProjectId,
                sortOrder = 4,
                createdAt = now - 50_000L,
                isSample = true
            )
        )
    }

    fun sampleNotes(now: Long): List<NoteEntity> = listOf(
        NoteEntity(
            title = "Git rebase vs merge checklist",
            content = "Use interactive rebase locally to keep feature commits tidy before opening a pull request.\n\nNever rebase shared branches that teammates have already pulled.\n\nQuick flow:\n1. git fetch origin\n2. git rebase origin/main\n3. Run full test suite before force-with-lease.",
            category = NoteCategory.CODING.name,
            createdAt = now - 172_800_000L,
            updatedAt = now - 1_800_000L,
            isSample = true
        ),
        NoteEntity(
            title = "CS-304 Midterm Topics",
            content = "Key chapters to revise:\n- Master Theorem recurrence cases\n- Red-Black tree rotations and invariants\n- Minimum Spanning Trees (Kruskal with Union-Find vs Prim)\n- Dynamic programming memoization vs bottom-up tabulation",
            category = NoteCategory.SCHOOL.name,
            createdAt = now - 86_400_000L,
            updatedAt = now - 3_600_000L,
            isSample = true
        ),
        NoteEntity(
            title = "Portfolio CLI folder structure",
            content = "Keep parser, template renderer, and static asset copier strictly separated so each module can be tested with in-memory strings rather than temp files.",
            category = NoteCategory.PROJECT.name,
            createdAt = now - 43_200_000L,
            updatedAt = now - 7_200_000L,
            isSample = true
        ),
        NoteEntity(
            title = "Offline diff viewer idea",
            content = "Small utility to paste two JSON configs side by side and highlight changed keys cleanly without uploading sensitive environment values online.",
            category = NoteCategory.IDEAS.name,
            createdAt = now - 21_600_000L,
            updatedAt = now - 21_600_000L,
            isSample = true
        )
    )

    fun sampleSnippets(now: Long): List<SnippetEntity> = listOf(
        SnippetEntity(
            title = "Debounce Function (TypeScript)",
            language = "TypeScript",
            description = "Generic typed debounce helper for search inputs without external packages.",
            code = "export function debounce<T extends (...args: unknown[]) => void>(\n  fn: T,\n  delayMs: number\n): (...args: Parameters<T>) => void {\n  let timer: ReturnType<typeof setTimeout> | undefined;\n  return (...args: Parameters<T>) => {\n    if (timer) clearTimeout(timer);\n    timer = setTimeout(() => fn(...args), delayMs);\n  };\n}",
            tags = "typescript, utils, performance",
            updatedAt = now - 1_000L,
            isSample = true
        ),
        SnippetEntity(
            title = "Safe Kotlin Result Wrapper",
            language = "Kotlin",
            description = "Clean sealed interface for local repository operations.",
            code = "sealed interface LocalResult<out T> {\n    data class Success<T>(val data: T) : LocalResult<T>\n    data class Failure(val message: String) : LocalResult<Nothing>\n}\n\ninline fun <T> runLocalCatching(block: () -> T): LocalResult<T> =\n    try {\n        LocalResult.Success(block())\n    } catch (e: Exception) {\n        LocalResult.Failure(e.message ?: \"Unexpected error\")\n    }",
            tags = "kotlin, error-handling, clean-code",
            updatedAt = now - 5_000L,
            isSample = true
        ),
        SnippetEntity(
            title = "Find Largest Directories",
            language = "Bash",
            description = "Inspect disk usage in the current workspace folder sorted descending.",
            code = "du -sh -- * .[!.]* 2>/dev/null | sort -hr | head -n 15",
            tags = "linux, disk, terminal",
            updatedAt = now - 9_000L,
            isSample = true
        ),
        SnippetEntity(
            title = "SQLite Group Count by Status",
            language = "SQL",
            description = "Summarize tasks by status ordered by count descending.",
            code = "SELECT status, COUNT(*) AS total_tasks\nFROM tasks\nGROUP BY status\nORDER BY total_tasks DESC;",
            tags = "sql, sqlite, query",
            updatedAt = now - 12_000L,
            isSample = true
        )
    )

    fun sampleCommands(): List<CommandEntity> = listOf(
        CommandEntity(
            name = "Clean git log graph",
            command = "git log --oneline --graph --decorate -n 20",
            description = "Compact branch history view for the last 20 commits.",
            category = CommandCategory.GIT.name,
            isSample = true
        ),
        CommandEntity(
            name = "Undo last commit (keep changes)",
            command = "git reset --soft HEAD~1",
            description = "Moves HEAD back one commit while keeping files staged.",
            category = CommandCategory.GIT.name,
            isSample = true
        ),
        CommandEntity(
            name = "Audit outdated npm packages",
            command = "npm outdated --depth=0",
            description = "Lists top-level dependencies with available updates.",
            category = CommandCategory.NPM.name,
            isSample = true
        ),
        CommandEntity(
            name = "Start Vite dev server on LAN",
            command = "npx vite --host --port 5173",
            description = "Exposes Vite locally for mobile testing on the same network.",
            category = CommandCategory.VITE.name,
            isSample = true
        ),
        CommandEntity(
            name = "Scaffold React + TS project",
            command = "npm create vite@latest my-app -- --template react-ts",
            description = "Creates a clean React TypeScript starter using Vite.",
            category = CommandCategory.REACT.name,
            isSample = true
        ),
        CommandEntity(
            name = "Find process using port (Windows)",
            command = "netstat -ano | findstr :3000",
            description = "Shows the PID listening on port 3000 in PowerShell or CMD.",
            category = CommandCategory.WINDOWS.name,
            isSample = true
        ),
        CommandEntity(
            name = "Inspect listening ports (Linux)",
            command = "ss -tulpn | grep LISTEN",
            description = "Lists active TCP/UDP listening sockets and process IDs.",
            category = CommandCategory.LINUX.name,
            isSample = true
        )
    )

    fun sampleDefaultWorkflow(now: Long): Pair<WorkflowEntity, List<String>> {
        val workflow = WorkflowEntity(
            name = "Standard Feature Delivery",
            description = "End-to-end checklist from initial concept to deployment.",
            createdAt = now,
            isSample = true
        )
        val steps = listOf(
            "Idea",
            "Plan",
            "Design",
            "Build",
            "Test",
            "Fix",
            "Git commit",
            "GitHub push",
            "Deploy"
        )
        return workflow to steps
    }

    fun buildSampleWorkflowSteps(workflowId: Long, titles: List<String>): List<WorkflowStepEntity> =
        titles.mapIndexed { index, title ->
            WorkflowStepEntity(
                workflowId = workflowId,
                title = title,
                isCompleted = index < 3,
                sortOrder = index
            )
        }
}
