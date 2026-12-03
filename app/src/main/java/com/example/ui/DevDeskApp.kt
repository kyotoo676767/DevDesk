package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.QuickCaptureBottomSheet
import com.example.ui.components.QuickCaptureMode
import com.example.ui.screens.CommandsScreen
import com.example.ui.screens.DashboardQuickAction
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SnippetsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.ToolboxScreen
import com.example.ui.screens.WorkflowScreen
import com.example.ui.theme.LocalDevDeskColors
import com.example.ui.theme.MonoSmallStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevDeskApp(
    viewModel: DevDeskViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var currentDestinationName by rememberSaveable { mutableStateOf(WorkspaceDestination.DASHBOARD.name) }
    val currentDestination = remember(currentDestinationName) {
        WorkspaceDestination.entries.firstOrNull { it.name == currentDestinationName }
            ?: WorkspaceDestination.DASHBOARD
    }

    var openProjectCreate by remember { mutableStateOf(false) }
    var openTaskCreate by remember { mutableStateOf(false) }
    var openNoteCreate by remember { mutableStateOf(false) }
    var openSnippetCreate by remember { mutableStateOf(false) }
    var showQuickCapture by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateTo: (WorkspaceDestination) -> Unit = { dest ->
        currentDestinationName = dest.name
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        }
    }

    BackHandler(enabled = drawerState.isOpen || currentDestination != WorkspaceDestination.DASHBOARD) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            currentDestinationName = WorkspaceDestination.DASHBOARD.name
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Text(
                                    text = currentDestination.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            navigationIcon = {
                                if (!isExpanded) {
                                    IconButton(
                                        onClick = { coroutineScope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("open_drawer_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Menu,
                                            contentDescription = "Open navigation menu"
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                titleContentColor = MaterialTheme.colorScheme.onBackground,
                                navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { showQuickCapture = true },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null
                            )
                        },
                        text = { Text("Quick Capture") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.testTag("quick_capture_fab")
                    )
                }
            ) { innerPadding ->
                Crossfade(
                    targetState = currentDestination,
                    animationSpec = tween(durationMillis = 150),
                    label = "workspace_screen_transition",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { destination ->
                    when (destination) {
                        WorkspaceDestination.DASHBOARD -> DashboardScreen(
                            uiState = uiState,
                            onNavigate = navigateTo,
                            onQuickAction = { action ->
                                when (action) {
                                    DashboardQuickAction.NEW_PROJECT -> {
                                        openProjectCreate = true
                                        navigateTo(WorkspaceDestination.PROJECTS)
                                    }
                                    DashboardQuickAction.NEW_TASK -> {
                                        openTaskCreate = true
                                        navigateTo(WorkspaceDestination.TASKS)
                                    }
                                    DashboardQuickAction.NEW_NOTE -> {
                                        openNoteCreate = true
                                        navigateTo(WorkspaceDestination.NOTES)
                                    }
                                    DashboardQuickAction.NEW_SNIPPET -> {
                                        openSnippetCreate = true
                                        navigateTo(WorkspaceDestination.SNIPPETS)
                                    }
                                }
                            },
                            onToggleDashboardStep = viewModel::toggleDashboardStep,
                            onResetDashboardSteps = viewModel::resetDashboardSteps,
                            onToggleTaskDone = viewModel::toggleTaskDone,
                            onOpenProject = { viewModel.openProject(it.id) },
                            onClearSampleData = viewModel::clearSampleData
                        )

                        WorkspaceDestination.PROJECTS -> ProjectsScreen(
                            uiState = uiState,
                            openCreateInitially = openProjectCreate,
                            onCreateConsumed = { openProjectCreate = false },
                            onSaveProject = viewModel::saveProject,
                            onDeleteProject = viewModel::deleteProject,
                            onSetActiveProject = viewModel::setActiveProject,
                            onOpenProject = viewModel::openProject,
                            onCopyNotify = viewModel::notify
                        )

                        WorkspaceDestination.TASKS -> TasksScreen(
                            uiState = uiState,
                            openCreateInitially = openTaskCreate,
                            onCreateConsumed = { openTaskCreate = false },
                            onSaveTask = viewModel::saveTask,
                            onCycleTaskStatus = viewModel::cycleTaskStatus,
                            onDeleteTask = viewModel::deleteTask,
                            onMoveTask = viewModel::moveTask
                        )

                        WorkspaceDestination.NOTES -> NotesScreen(
                            uiState = uiState,
                            openCreateInitially = openNoteCreate,
                            onCreateConsumed = { openNoteCreate = false },
                            onSaveNote = viewModel::saveNote,
                            onDeleteNote = viewModel::deleteNote
                        )

                        WorkspaceDestination.SNIPPETS -> SnippetsScreen(
                            uiState = uiState,
                            openCreateInitially = openSnippetCreate,
                            onCreateConsumed = { openSnippetCreate = false },
                            onSaveSnippet = viewModel::saveSnippet,
                            onDeleteSnippet = viewModel::deleteSnippet,
                            onCopyNotify = viewModel::notify
                        )

                        WorkspaceDestination.COMMANDS -> CommandsScreen(
                            uiState = uiState,
                            onSaveCommand = viewModel::saveCommand,
                            onDeleteCommand = viewModel::deleteCommand,
                            onCopyNotify = viewModel::notify
                        )

                        WorkspaceDestination.TOOLBOX -> ToolboxScreen(
                            onCopyNotify = viewModel::notify
                        )

                        WorkspaceDestination.WORKFLOW -> WorkflowScreen(
                            uiState = uiState,
                            onCreateWorkflow = viewModel::createWorkflow,
                            onDeleteWorkflow = viewModel::deleteWorkflow,
                            onAddStep = viewModel::addWorkflowStep,
                            onToggleStep = viewModel::toggleWorkflowStep,
                            onDeleteStep = viewModel::deleteWorkflowStep,
                            onMoveStep = viewModel::moveWorkflowStep,
                            onResetWorkflow = viewModel::resetWorkflow
                        )

                        WorkspaceDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onSetDarkTheme = viewModel::setDarkTheme,
                            onSetAccentPreset = viewModel::setAccentPreset,
                            onRequestExportJson = viewModel::exportWorkspaceJson,
                            onImportJson = viewModel::importWorkspaceJson,
                            onClearSampleData = viewModel::clearSampleData,
                            onClearAllData = viewModel::clearAllLocalData,
                            onNotify = viewModel::notify
                        )
                    }
                }
            }
        }

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(248.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        drawerContentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets(0)
                    ) {
                        SidebarContent(
                            currentDestination = currentDestination,
                            uiState = uiState,
                            onSelect = navigateTo
                        )
                    }
                },
                content = mainScaffold
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(276.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        drawerContentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets(0)
                    ) {
                        SidebarContent(
                            currentDestination = currentDestination,
                            uiState = uiState,
                            onSelect = navigateTo
                        )
                    }
                },
                content = mainScaffold
            )
        }
    }

    if (showQuickCapture) {
        QuickCaptureBottomSheet(
            projects = uiState.projects,
            initialMode = QuickCaptureMode.TASK,
            onDismiss = { showQuickCapture = false },
            onSaveTask = viewModel::quickCaptureTask,
            onSaveNote = viewModel::quickCaptureNote,
            onSaveSnippet = viewModel::quickCaptureSnippet
        )
    }
}

@Composable
private fun SidebarContent(
    currentDestination: WorkspaceDestination,
    uiState: DevDeskUiState,
    onSelect: (WorkspaceDestination) -> Unit
) {
    val ext = LocalDevDeskColors.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = ">_",
                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column {
                Text(
                    text = "DevDesk",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Offline Workspace",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            WorkspaceDestination.entries.forEach { destination ->
                val selected = destination == currentDestination
                val badgeCount = when (destination) {
                    WorkspaceDestination.PROJECTS -> uiState.projects.size
                    WorkspaceDestination.TASKS -> uiState.tasks.count { it.status != "DONE" }
                    WorkspaceDestination.NOTES -> uiState.notes.size
                    WorkspaceDestination.SNIPPETS -> uiState.snippets.size
                    WorkspaceDestination.COMMANDS -> uiState.commands.size
                    else -> null
                }
                SidebarNavRow(
                    destination = destination,
                    selected = selected,
                    badgeCount = badgeCount,
                    onClick = { onSelect(destination) }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "DevDesk",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Your personal coding workspace",
                style = MaterialTheme.typography.bodySmall,
                color = ext.textMuted
            )
        }
    }
}

@Composable
private fun SidebarNavRow(
    destination: WorkspaceDestination,
    selected: Boolean,
    badgeCount: Int?,
    onClick: () -> Unit
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nav_${destination.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = destinationIcon(destination, selected),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = contentColor
                )
            }
            if (badgeCount != null && badgeCount > 0) {
                Text(
                    text = badgeCount.toString(),
                    style = MonoSmallStyle,
                    color = if (selected) contentColor else LocalDevDeskColors.current.textMuted
                )
            }
        }
    }
}

private fun destinationIcon(destination: WorkspaceDestination, selected: Boolean): ImageVector =
    when (destination) {
        WorkspaceDestination.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
        WorkspaceDestination.PROJECTS -> if (selected) Icons.Filled.Folder else Icons.Outlined.Folder
        WorkspaceDestination.TASKS -> if (selected) Icons.Filled.TaskAlt else Icons.Outlined.TaskAlt
        WorkspaceDestination.NOTES -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
        WorkspaceDestination.SNIPPETS -> if (selected) Icons.Filled.Code else Icons.Outlined.Code
        WorkspaceDestination.COMMANDS -> if (selected) Icons.Filled.Terminal else Icons.Outlined.Terminal
        WorkspaceDestination.TOOLBOX -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
        WorkspaceDestination.WORKFLOW -> if (selected) Icons.Filled.AccountTree else Icons.Outlined.AccountTree
        WorkspaceDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
