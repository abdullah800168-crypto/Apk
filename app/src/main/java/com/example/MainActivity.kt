package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.BuiltInCommand
import com.example.data.ProjectTemplateType
import com.example.data.StudioRepository
import com.example.data.StudioTemplates
import com.example.data.UiState
import com.example.ui.components.AbLogoMark
import com.example.ui.components.CommandPaletteDialog
import com.example.ui.components.NewFileDialog
import com.example.ui.components.NewProjectDialog
import com.example.ui.components.ProfileAccountDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CodingLabScreen
import com.example.ui.screens.CommandsAndSnippetsScreen
import com.example.ui.screens.ProjectLabScreen
import com.example.ui.theme.AbTeamToolTheme
import com.example.ui.theme.IdeBackground
import com.example.ui.theme.IdeBorder
import com.example.ui.theme.IdeCyan
import com.example.ui.theme.IdeSurface
import com.example.ui.theme.IdeVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.StudioTab
import com.example.viewmodel.StudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        super.onCreate(savedInstanceState)
        setContent {
            AbTeamToolTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            StudioWorkspaceShell(
                currentUserId = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
                onSignOut = {
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null },
                    )
                },
            )
        }
    }
}

@Composable
private fun StudioWorkspaceShell(
    currentUserId: String,
    displayName: String,
    email: String,
    onSignOut: () -> Unit,
) {
    val viewModel: StudioViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudioViewModel(StudioRepository(db), currentUserId)
            }
        },
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val activeProjectId by viewModel.activeProjectId.collectAsStateWithLifecycle()
    val filesState by viewModel.filesState.collectAsStateWithLifecycle()
    val snippetsState by viewModel.snippetsState.collectAsStateWithLifecycle()
    val openTabIds by viewModel.openTabIds.collectAsStateWithLifecycle()
    val activeFileId by viewModel.activeFileId.collectAsStateWithLifecycle()
    val buffers by viewModel.buffers.collectAsStateWithLifecycle()
    val dirtyFileIds by viewModel.dirtyFileIds.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val previewMode by viewModel.previewMode.collectAsStateWithLifecycle()
    val previewVersion by viewModel.previewVersion.collectAsStateWithLifecycle()
    val consoleExpanded by viewModel.consoleExpanded.collectAsStateWithLifecycle()
    val consoleEntries by viewModel.consoleEntries.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val pendingInsertText by viewModel.pendingInsertText.collectAsStateWithLifecycle()

    var showNewProjectDialog by remember { mutableStateOf(false) }
    var dialogTemplate by remember { mutableStateOf(ProjectTemplateType.HTML_WEB) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var showCommandPalette by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    // Handle Android back button inside secondary tabs
    BackHandler(enabled = selectedTab != StudioTab.PROJECT_LAB) {
        viewModel.selectTab(StudioTab.PROJECT_LAB)
    }

    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val activeProject = projects.firstOrNull { it.id == activeProjectId }
    val customSnippets = (snippetsState as? UiState.Success)?.data.orEmpty()
    val files = (filesState as? UiState.Success)?.data.orEmpty()
    val allPaletteCommands = remember(customSnippets) {
        customSnippets.map { s ->
            BuiltInCommand(
                id = "custom_${s.id}",
                prefix = s.prefix,
                title = s.title,
                description = "Custom cloud snippet",
                category = "My Snippets",
                language = s.languageEnum,
                body = s.body,
                isBuiltIn = false,
            )
        } + StudioTemplates.builtInCommands
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(IdeBackground)) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = IdeBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Surface(color = IdeSurface, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AbLogoMark(size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = when (selectedTab) {
                                        StudioTab.PROJECT_LAB -> "Project Lab  •  VS 2022"
                                        StudioTab.CODING_LAB -> "Coding Lab  •  VS Code"
                                        StudioTab.COMMANDS -> "Commands & Emmet"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IdeCyan,
                                )
                            }
                            IconButton(
                                onClick = { showCommandPalette = true },
                                modifier = Modifier.testTag("top_palette_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = stringResource(R.string.cd_open_palette),
                                    tint = IdeCyan,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            IconButton(
                                onClick = { showAccountDialog = true },
                                modifier = Modifier.testTag("top_account_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = stringResource(R.string.cd_account),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        HorizontalDivider(color = IdeBorder)
                    }
                }
            },
            floatingActionButton = {
                if (selectedTab == StudioTab.PROJECT_LAB) {
                    FloatingActionButton(
                        onClick = {
                            dialogTemplate = ProjectTemplateType.HTML_WEB
                            showNewProjectDialog = true
                        },
                        containerColor = IdeCyan,
                        contentColor = IdeVoid,
                        modifier = Modifier.testTag("fab_new_project"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.action_new_project),
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = IdeSurface,
                        tonalElevation = 0.dp,
                    ) {
                        StudioTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            StudioTab.PROJECT_LAB -> if (selected) Icons.Filled.FolderOpen else Icons.Outlined.FolderOpen
                                            StudioTab.CODING_LAB -> if (selected) Icons.Filled.Code else Icons.Outlined.Code
                                            StudioTab.COMMANDS -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                                        },
                                        contentDescription = null,
                                    )
                                },
                                label = {
                                    Text(
                                        text = when (tab) {
                                            StudioTab.PROJECT_LAB -> stringResource(R.string.nav_project_lab)
                                            StudioTab.CODING_LAB -> stringResource(R.string.nav_coding_lab)
                                            StudioTab.COMMANDS -> stringResource(R.string.nav_commands)
                                        },
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = IdeCyan,
                                    selectedTextColor = IdeCyan,
                                    indicatorColor = IdeCyan.copy(alpha = 0.14f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = IdeSurface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(Modifier.size(12.dp))
                        StudioTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            StudioTab.PROJECT_LAB -> if (selected) Icons.Filled.FolderOpen else Icons.Outlined.FolderOpen
                                            StudioTab.CODING_LAB -> if (selected) Icons.Filled.Code else Icons.Outlined.Code
                                            StudioTab.COMMANDS -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                                        },
                                        contentDescription = null,
                                    )
                                },
                                label = {
                                    Text(
                                        text = when (tab) {
                                            StudioTab.PROJECT_LAB -> "Projects"
                                            StudioTab.CODING_LAB -> "Code"
                                            StudioTab.COMMANDS -> "Commands"
                                        },
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = IdeCyan,
                                    selectedTextColor = IdeCyan,
                                    indicatorColor = IdeCyan.copy(alpha = 0.14f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                ),
                            )
                        }
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(IdeBorder))
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        StudioTab.PROJECT_LAB -> ProjectLabScreen(
                            projectsState = projectsState,
                            activeProjectId = activeProjectId,
                            snippetCount = customSnippets.size,
                            onOpenProject = { project -> viewModel.openProject(project.id, switchToEditor = true) },
                            onNewProjectClick = { template ->
                                dialogTemplate = template
                                showNewProjectDialog = true
                            },
                            onTogglePin = viewModel::togglePinProject,
                            onRenameProject = viewModel::renameProject,
                            onDeleteProject = viewModel::deleteProject,
                        )

                        StudioTab.CODING_LAB -> CodingLabScreen(
                            activeProject = activeProject,
                            filesState = filesState,
                            openTabIds = openTabIds,
                            activeFileId = activeFileId,
                            buffers = buffers,
                            dirtyFileIds = dirtyFileIds,
                            customSnippets = customSnippets,
                            canUndo = canUndo,
                            canRedo = canRedo,
                            previewMode = previewMode,
                            previewVersion = previewVersion,
                            consoleExpanded = consoleExpanded,
                            consoleEntries = consoleEntries,
                            pendingInsertText = pendingInsertText,
                            onConsumePendingInsert = viewModel::consumePendingInsert,
                            onOpenProjectLab = { viewModel.selectTab(StudioTab.PROJECT_LAB) },
                            onOpenFile = viewModel::openFileInTab,
                            onCloseTab = viewModel::closeFileTab,
                            onBufferChange = viewModel::updateFileBuffer,
                            onUndo = viewModel::undoActiveFile,
                            onRedo = viewModel::redoActiveFile,
                            onSave = viewModel::saveActiveFile,
                            onFormat = viewModel::formatActiveFile,
                            onTogglePreview = viewModel::togglePreview,
                            onReloadPreview = viewModel::reloadPreview,
                            onToggleConsole = viewModel::toggleConsole,
                            onClearConsole = viewModel::clearConsole,
                            onConsoleMessage = viewModel::appendConsole,
                            onNewFileClick = { showNewFileDialog = true },
                            onDeleteFile = viewModel::deleteFile,
                            onOpenPalette = { showCommandPalette = true },
                        )

                        StudioTab.COMMANDS -> CommandsAndSnippetsScreen(
                            snippetsState = snippetsState,
                            onInsertCommand = viewModel::queueInsertIntoEditor,
                            onCreateSnippet = viewModel::saveCustomSnippet,
                            onDeleteSnippet = viewModel::deleteCustomSnippet,
                        )
                    }
                }
            }
        }
    }

    if (showCommandPalette) {
        CommandPaletteDialog(
            commands = allPaletteCommands,
            onSelect = { cmd -> viewModel.queueInsertIntoEditor(cmd) },
            onDismiss = { showCommandPalette = false },
        )
    }

    if (showNewProjectDialog) {
        NewProjectDialog(
            initialTemplate = dialogTemplate,
            onCreate = { name, desc, template ->
                viewModel.createProject(name, desc, template) {
                    showNewProjectDialog = false
                }
            },
            onDismiss = { showNewProjectDialog = false },
        )
    }

    if (showNewFileDialog) {
        NewFileDialog(
            onCreate = { fileName, folder ->
                viewModel.createFile(fileName, folder, files.size.toLong()) {
                    showNewFileDialog = false
                }
            },
            onDismiss = { showNewFileDialog = false },
        )
    }

    if (showAccountDialog) {
        ProfileAccountDialog(
            displayName = displayName,
            email = email,
            onSignOut = {
                showAccountDialog = false
                onSignOut()
            },
            onDismiss = { showAccountDialog = false },
        )
    }
}
