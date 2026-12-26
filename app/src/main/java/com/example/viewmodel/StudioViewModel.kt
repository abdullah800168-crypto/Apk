package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BuiltInCommand
import com.example.data.CodeLanguage
import com.example.data.CodeSnippet
import com.example.data.ConsoleEntry
import com.example.data.ConsoleLevel
import com.example.data.ProjectFile
import com.example.data.ProjectTemplateType
import com.example.data.StudioProject
import com.example.data.StudioRepository
import com.example.data.StudioTemplates
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class StudioTab {
    PROJECT_LAB,
    CODING_LAB,
    COMMANDS,
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(
    private val repository: StudioRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    private var logSequence = 0L

    private val _selectedTab = MutableStateFlow(StudioTab.PROJECT_LAB)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    private val _activeProjectId = MutableStateFlow<String?>(null)
    val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

    private val _openTabIds = MutableStateFlow<List<String>>(emptyList())
    val openTabIds: StateFlow<List<String>> = _openTabIds.asStateFlow()

    private val _activeFileId = MutableStateFlow<String?>(null)
    val activeFileId: StateFlow<String?> = _activeFileId.asStateFlow()

    // Local unsaved editor buffers keyed by fileId
    private val _buffers = MutableStateFlow<Map<String, String>>(emptyMap())
    val buffers: StateFlow<Map<String, String>> = _buffers.asStateFlow()

    // Dirty flag per fileId
    private val _dirtyFileIds = MutableStateFlow<Set<String>>(emptySet())
    val dirtyFileIds: StateFlow<Set<String>> = _dirtyFileIds.asStateFlow()

    private val undoStacks = mutableMapOf<String, ArrayDeque<String>>()
    private val redoStacks = mutableMapOf<String, ArrayDeque<String>>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _previewMode = MutableStateFlow(false)
    val previewMode: StateFlow<Boolean> = _previewMode.asStateFlow()

    private val _previewVersion = MutableStateFlow(0)
    val previewVersion: StateFlow<Int> = _previewVersion.asStateFlow()

    private val _consoleExpanded = MutableStateFlow(false)
    val consoleExpanded: StateFlow<Boolean> = _consoleExpanded.asStateFlow()

    private val _consoleEntries = MutableStateFlow(
        listOf(
            ConsoleEntry(
                id = ++logSequence,
                timestamp = nowStamp(),
                level = ConsoleLevel.INFO,
                message = "AB TEAM TOOL IDE initialized. Type '!' in HTML to expand boilerplate.",
            )
        )
    )
    val consoleEntries: StateFlow<List<ConsoleEntry>> = _consoleEntries.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _pendingInsertText = MutableStateFlow<String?>(null)
    val pendingInsertText: StateFlow<String?> = _pendingInsertText.asStateFlow()

    val projectsState: StateFlow<UiState<List<StudioProject>>> =
        repository.observeProjects(currentUserId)
            .map<List<StudioProject>, UiState<List<StudioProject>>> { list ->
                if (_activeProjectId.value == null && list.isNotEmpty()) {
                    _activeProjectId.value = list.first().id
                }
                UiState.Success(list)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing projects", root)
                emit(UiState.Error(root.message ?: "Unable to load projects."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val filesState: StateFlow<UiState<List<ProjectFile>>> =
        _activeProjectId
            .flatMapLatest { projectId ->
                if (projectId.isNullOrBlank()) {
                    flowOf<UiState<List<ProjectFile>>>(UiState.Success(emptyList()))
                } else {
                    repository.observeFiles(currentUserId, projectId)
                        .map<List<ProjectFile>, UiState<List<ProjectFile>>> { files ->
                            syncOpenTabsWithFiles(files)
                            UiState.Success(files)
                        }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val root = firestoreError ?: error
                            Log.w(TAG, "Error observing files", root)
                            emit(UiState.Error(root.message ?: "Unable to load project files."))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val snippetsState: StateFlow<UiState<List<CodeSnippet>>> =
        repository.observeSnippets(currentUserId)
            .map<List<CodeSnippet>, UiState<List<CodeSnippet>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing snippets", root)
                emit(UiState.Error(root.message ?: "Unable to load custom snippets."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private fun syncOpenTabsWithFiles(files: List<ProjectFile>) {
        val validIds = files.map { it.id }.toSet()
        val retainedTabs = _openTabIds.value.filter { it in validIds }
        val nextTabs = if (retainedTabs.isEmpty() && files.isNotEmpty()) {
            listOf(files.first().id)
        } else {
            retainedTabs
        }
        _openTabIds.value = nextTabs

        val currentActive = _activeFileId.value
        val nextActive = when {
            currentActive != null && currentActive in validIds -> currentActive
            nextTabs.isNotEmpty() -> nextTabs.first()
            else -> null
        }
        _activeFileId.value = nextActive

        // Seed buffers for newly observed files unless user has unsaved edits
        _buffers.update { existing ->
            val updated = existing.filterKeys { it in validIds }.toMutableMap()
            files.forEach { file ->
                if (file.id !in _dirtyFileIds.value) {
                    updated[file.id] = file.content
                }
            }
            updated
        }
        refreshUndoRedoFlags(nextActive)
    }

    fun selectTab(tab: StudioTab) {
        _selectedTab.value = tab
    }

    fun openProject(projectId: String, switchToEditor: Boolean = true) {
        if (_activeProjectId.value != projectId) {
            _activeProjectId.value = projectId
            _openTabIds.value = emptyList()
            _activeFileId.value = null
            _buffers.value = emptyMap()
            _dirtyFileIds.value = emptySet()
            undoStacks.clear()
            redoStacks.clear()
            refreshUndoRedoFlags(null)
            _previewMode.value = false
            appendConsole(ConsoleLevel.INFO, "Opened project workspace ($projectId).")
        }
        if (switchToEditor) {
            _selectedTab.value = StudioTab.CODING_LAB
        }
    }

    fun openFileInTab(fileId: String) {
        _openTabIds.update { current ->
            if (fileId in current) current else current + fileId
        }
        _activeFileId.value = fileId
        _previewMode.value = false
        refreshUndoRedoFlags(fileId)
    }

    fun closeFileTab(fileId: String) {
        _openTabIds.update { current ->
            val updated = current.filterNot { it == fileId }
            if (_activeFileId.value == fileId) {
                _activeFileId.value = updated.lastOrNull()
                refreshUndoRedoFlags(_activeFileId.value)
            }
            updated
        }
    }

    fun updateFileBuffer(fileId: String, newContent: String) {
        val previous = _buffers.value[fileId] ?: ""
        if (previous == newContent) return
        val undoStack = undoStacks.getOrPut(fileId) { ArrayDeque() }
        if (undoStack.size >= 40) undoStack.removeFirst()
        undoStack.addLast(previous)
        redoStacks[fileId]?.clear()

        _buffers.update { it + (fileId to newContent) }
        _dirtyFileIds.update { it + fileId }
        refreshUndoRedoFlags(fileId)
    }

    fun undoActiveFile() {
        val fileId = _activeFileId.value ?: return
        val stack = undoStacks[fileId] ?: return
        if (stack.isEmpty()) return
        val current = _buffers.value[fileId] ?: ""
        val previous = stack.removeLast()
        redoStacks.getOrPut(fileId) { ArrayDeque() }.addLast(current)
        _buffers.update { it + (fileId to previous) }
        _dirtyFileIds.update { it + fileId }
        refreshUndoRedoFlags(fileId)
        appendConsole(ConsoleLevel.INFO, "Undo applied.")
    }

    fun redoActiveFile() {
        val fileId = _activeFileId.value ?: return
        val stack = redoStacks[fileId] ?: return
        if (stack.isEmpty()) return
        val current = _buffers.value[fileId] ?: ""
        val next = stack.removeLast()
        undoStacks.getOrPut(fileId) { ArrayDeque() }.addLast(current)
        _buffers.update { it + (fileId to next) }
        _dirtyFileIds.update { it + fileId }
        refreshUndoRedoFlags(fileId)
        appendConsole(ConsoleLevel.INFO, "Redo applied.")
    }

    private fun refreshUndoRedoFlags(fileId: String?) {
        _canUndo.value = fileId != null && !undoStacks[fileId].isNullOrEmpty()
        _canRedo.value = fileId != null && !redoStacks[fileId].isNullOrEmpty()
    }

    fun saveActiveFile() {
        val projectId = _activeProjectId.value ?: return
        val fileId = _activeFileId.value ?: return
        val content = _buffers.value[fileId] ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveFileContent(projectId, fileId, content)
            _isBusy.value = false
            result.onSuccess {
                _dirtyFileIds.update { it - fileId }
                _previewVersion.update { it + 1 }
                appendConsole(ConsoleLevel.SUCCESS, "Saved file to cloud workspace.")
                _bannerMessage.value = "File saved"
            }.onFailure { error ->
                appendConsole(ConsoleLevel.ERROR, "Save failed: ${error.localizedMessage ?: "Unknown error"}")
                _bannerMessage.value = error.localizedMessage ?: "Failed to save file"
            }
        }
    }

    fun formatActiveFile(language: CodeLanguage) {
        val fileId = _activeFileId.value ?: return
        val current = _buffers.value[fileId] ?: return
        val formatted = StudioTemplates.formatCodeSimple(current, language)
        updateFileBuffer(fileId, formatted)
        appendConsole(ConsoleLevel.SUCCESS, "Formatted ${language.badge} indentation.")
    }

    fun createProject(
        name: String,
        description: String,
        template: ProjectTemplateType,
        onCreated: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createProjectFromTemplate(name, description, template)
            _isBusy.value = false
            result.onSuccess { newId ->
                appendConsole(ConsoleLevel.SUCCESS, "Created project '$name' (${template.label}).")
                _bannerMessage.value = "Project '$name' created"
                openProject(newId, switchToEditor = true)
                onCreated()
            }.onFailure { error ->
                appendConsole(ConsoleLevel.ERROR, "Create project failed: ${error.localizedMessage}")
                _bannerMessage.value = error.localizedMessage ?: "Unable to create project"
            }
        }
    }

    fun togglePinProject(project: StudioProject) {
        viewModelScope.launch {
            val result = repository.togglePinProject(project.id, !project.pinned)
            result.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to update pin"
            }
        }
    }

    fun renameProject(projectId: String, name: String, description: String) {
        viewModelScope.launch {
            val result = repository.renameProject(projectId, name, description)
            result.onSuccess {
                _bannerMessage.value = "Project updated"
                appendConsole(ConsoleLevel.SUCCESS, "Renamed project to '$name'.")
            }.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to rename project"
            }
        }
    }

    fun deleteProject(project: StudioProject) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteProject(project.id)
            _isBusy.value = false
            result.onSuccess {
                if (_activeProjectId.value == project.id) {
                    _activeProjectId.value = null
                    _openTabIds.value = emptyList()
                    _activeFileId.value = null
                }
                appendConsole(ConsoleLevel.WARNING, "Deleted project '${project.name}'.")
                _bannerMessage.value = "Deleted '${project.name}'"
            }.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to delete project"
            }
        }
    }

    fun createFile(
        fileName: String,
        folderPrefix: String,
        currentFileCount: Long,
        onCreated: () -> Unit = {},
    ) {
        val projectId = _activeProjectId.value
        if (projectId.isNullOrBlank()) {
            _bannerMessage.value = "Create or open a project first"
            return
        }
        val cleanName = fileName.trim()
        if (cleanName.isEmpty()) return
        val cleanPath = if (folderPrefix.isBlank()) cleanName else "${folderPrefix.trim().trim('/')}/$cleanName"
        val language = CodeLanguage.detectFromFileName(cleanName)
        val initialContent = when (language) {
            CodeLanguage.HTML -> StudioTemplates.html5Boilerplate
            CodeLanguage.CSS -> "/* $cleanName */\n.container {\n  padding: 16px;\n}\n"
            CodeLanguage.JAVASCRIPT -> "// $cleanName\nconsole.log('Loaded $cleanName');\n"
            CodeLanguage.CSHARP -> "using System;\n\nnamespace App\n{\n    class Helper\n    {\n        public static void Run() => Console.WriteLine(\"Ready\");\n    }\n}\n"
            CodeLanguage.KOTLIN -> "fun runHelper() {\n    println(\"Ready from $cleanName\")\n}\n"
            CodeLanguage.PYTHON -> "def run() -> None:\n    print(\"Ready from $cleanName\")\n"
            CodeLanguage.JSON -> "{\n  \"name\": \"$cleanName\"\n}\n"
            CodeLanguage.MARKDOWN -> "# $cleanName\n\nNotes here.\n"
            CodeLanguage.TEXT -> ""
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createFile(
                projectId = projectId,
                name = cleanName,
                path = cleanPath,
                language = language,
                initialContent = initialContent,
                currentFileCount = currentFileCount,
            )
            _isBusy.value = false
            result.onSuccess { fileId ->
                openFileInTab(fileId)
                appendConsole(ConsoleLevel.SUCCESS, "Created file $cleanPath (${language.badge}).")
                _bannerMessage.value = "Created $cleanName"
                onCreated()
            }.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to create file"
            }
        }
    }

    fun deleteFile(file: ProjectFile, currentFileCount: Long) {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch {
            val result = repository.deleteFile(projectId, file.id, currentFileCount)
            result.onSuccess {
                closeFileTab(file.id)
                appendConsole(ConsoleLevel.WARNING, "Removed ${file.name}.")
                _bannerMessage.value = "Deleted ${file.name}"
            }.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to delete file"
            }
        }
    }

    fun saveCustomSnippet(
        prefix: String,
        title: String,
        language: CodeLanguage,
        body: String,
        onSaved: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveSnippet(prefix, title, language, body)
            _isBusy.value = false
            result.onSuccess {
                appendConsole(ConsoleLevel.SUCCESS, "Saved custom command '$prefix'.")
                _bannerMessage.value = "Snippet '$prefix' saved"
                onSaved()
            }.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to save snippet"
            }
        }
    }

    fun deleteCustomSnippet(snippet: CodeSnippet) {
        viewModelScope.launch {
            val result = repository.deleteSnippet(snippet.id)
            result.onSuccess {
                _bannerMessage.value = "Deleted '${snippet.prefix}'"
            }.onFailure { error ->
                _bannerMessage.value = error.localizedMessage ?: "Unable to delete snippet"
            }
        }
    }

    fun queueInsertIntoEditor(command: BuiltInCommand) {
        _pendingInsertText.value = command.body
        _selectedTab.value = StudioTab.CODING_LAB
        _previewMode.value = false
        appendConsole(ConsoleLevel.INFO, "Inserted command '${command.prefix}' (${command.title}).")
    }

    fun consumePendingInsert(): String? {
        val text = _pendingInsertText.value
        _pendingInsertText.value = null
        return text
    }

    fun togglePreview() {
        val next = !_previewMode.value
        _previewMode.value = next
        if (next) {
            _previewVersion.update { it + 1 }
            appendConsole(ConsoleLevel.INFO, "Running live WebView preview...")
        }
    }

    fun reloadPreview() {
        _previewVersion.update { it + 1 }
        appendConsole(ConsoleLevel.INFO, "Preview reloaded.")
    }

    fun toggleConsole() {
        _consoleExpanded.update { !it }
    }

    fun clearConsole() {
        _consoleEntries.value = emptyList()
    }

    fun appendConsole(level: ConsoleLevel, message: String) {
        _consoleEntries.update { current ->
            val updated = current + ConsoleEntry(
                id = ++logSequence,
                timestamp = nowStamp(),
                level = level,
                message = message,
            )
            if (updated.size > 120) updated.takeLast(120) else updated
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    private fun nowStamp(): String = timeFormat.format(Date())

    private companion object {
        const val TAG = "StudioVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
