package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.BuiltInCommand
import com.example.data.CodeLanguage
import com.example.data.CodeSnippet
import com.example.data.ConsoleEntry
import com.example.data.ConsoleLevel
import com.example.data.ProjectFile
import com.example.data.StudioProject
import com.example.data.StudioTemplates
import com.example.data.UiState
import com.example.ui.components.LanguagePill
import com.example.ui.editor.CodeSyntaxVisualTransformation
import com.example.ui.editor.PreviewBuilder
import com.example.ui.editor.syntaxDotColor
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.IdeAmber
import com.example.ui.theme.IdeBorder
import com.example.ui.theme.IdeCyan
import com.example.ui.theme.IdeElevated
import com.example.ui.theme.IdeEmerald
import com.example.ui.theme.IdePanel
import com.example.ui.theme.IdeRose
import com.example.ui.theme.IdeSurface
import com.example.ui.theme.IdeViolet
import com.example.ui.theme.IdeVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VsBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodingLabScreen(
    activeProject: StudioProject?,
    filesState: UiState<List<ProjectFile>>,
    openTabIds: List<String>,
    activeFileId: String?,
    buffers: Map<String, String>,
    dirtyFileIds: Set<String>,
    customSnippets: List<CodeSnippet>,
    canUndo: Boolean,
    canRedo: Boolean,
    previewMode: Boolean,
    previewVersion: Int,
    consoleExpanded: Boolean,
    consoleEntries: List<ConsoleEntry>,
    pendingInsertText: String?,
    onConsumePendingInsert: () -> String?,
    onOpenProjectLab: () -> Unit,
    onOpenFile: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onBufferChange: (String, String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit,
    onFormat: (CodeLanguage) -> Unit,
    onTogglePreview: () -> Unit,
    onReloadPreview: () -> Unit,
    onToggleConsole: () -> Unit,
    onClearConsole: () -> Unit,
    onConsoleMessage: (ConsoleLevel, String) -> Unit,
    onNewFileClick: () -> Unit,
    onDeleteFile: (ProjectFile, Long) -> Unit,
    onOpenPalette: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showExplorerSheet by remember { mutableStateOf(false) }

    val files = (filesState as? UiState.Success)?.data.orEmpty()
    val activeFile = files.firstOrNull { it.id == activeFileId }
    val activeText = activeFile?.let { buffers[it.id] ?: it.content }.orEmpty()

    if (activeProject == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = IdeSurface,
                border = BorderStroke(1.dp, IdeBorder),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = IdeCyan, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No active workspace", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Create or open a project in Project Lab to start coding with syntax highlighting, Emmet '!' shortcuts, and live preview.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onOpenProjectLab,
                        colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Go to Project Lab", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    var textFieldValue by remember(activeFileId) {
        mutableStateOf(TextFieldValue(text = activeText, selection = TextRange(activeText.length)))
    }

    // Keep textFieldValue synced when undo/redo/format/external save updates buffer
    LaunchedEffect(activeText, activeFileId) {
        if (textFieldValue.text != activeText) {
            val newCursor = textFieldValue.selection.end.coerceIn(0, activeText.length)
            textFieldValue = TextFieldValue(
                text = activeText,
                selection = TextRange(newCursor),
            )
        }
    }

    // Consume snippet insertion triggered from Commands screen or Command Palette
    LaunchedEffect(pendingInsertText, activeFileId) {
        if (pendingInsertText != null && activeFileId != null) {
            val snippet = onConsumePendingInsert() ?: return@LaunchedEffect
            val start = textFieldValue.selection.min.coerceIn(0, textFieldValue.text.length)
            val end = textFieldValue.selection.max.coerceIn(0, textFieldValue.text.length)
            val updated = textFieldValue.text.replaceRange(start, end, snippet)
            val nextCursor = start + snippet.length
            textFieldValue = TextFieldValue(updated, TextRange(nextCursor))
            onBufferChange(activeFileId, updated)
        }
    }

    val matchedEmmet: BuiltInCommand? = remember(textFieldValue, customSnippets) {
        StudioTemplates.findMatchingCommand(
            text = textFieldValue.text,
            cursorIndex = textFieldValue.selection.end,
            customSnippets = customSnippets,
        )
    }

    Column(modifier = modifier.fillMaxSize().background(IdeVoid)) {
        // VS Code Action Toolbar
        Surface(
            color = IdeSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { showExplorerSheet = true },
                    modifier = Modifier.testTag("open_explorer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = stringResource(R.string.cd_open_explorer),
                        tint = IdeCyan,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showExplorerSheet = true }
                        .padding(horizontal = 2.dp),
                ) {
                    Text(
                        text = activeProject.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = activeFile?.path ?: "Select a file",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier.testTag("undo_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = stringResource(R.string.cd_undo),
                        tint = if (canUndo) TextPrimary else TextMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier.testTag("redo_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = stringResource(R.string.cd_redo),
                        tint = if (canRedo) TextPrimary else TextMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(
                    onClick = onSave,
                    enabled = activeFile != null,
                    modifier = Modifier.testTag("save_file_button"),
                ) {
                    val isDirty = activeFile != null && activeFile.id in dirtyFileIds
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = stringResource(R.string.cd_save_file),
                        tint = if (isDirty) IdeAmber else IdeEmerald,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onTogglePreview,
                    modifier = Modifier.testTag("toggle_preview_button"),
                ) {
                    Icon(
                        imageVector = if (previewMode) Icons.Default.Code else Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.cd_toggle_preview),
                        tint = if (previewMode) IdeViolet else IdeCyan,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = IdeBorder)

        // Open File Tabs Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F141F))
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val openFiles = openTabIds.mapNotNull { id -> files.firstOrNull { it.id == id } }
            openFiles.forEach { file ->
                val isActive = file.id == activeFileId && !previewMode
                val isDirty = file.id in dirtyFileIds
                val dotColor = syntaxDotColor(file.languageEnum)
                Surface(
                    color = if (isActive) IdeVoid else Color(0xFF131924),
                    modifier = Modifier
                        .clickable { onOpenFile(file.id) }
                        .testTag("editor_tab_${file.name}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 12.dp, end = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = file.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) TextPrimary else TextSecondary,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                        )
                        if (isDirty) {
                            Spacer(Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(IdeAmber),
                            )
                        }
                        IconButton(
                            onClick = { onCloseTab(file.id) },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_close_tab),
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
                Box(modifier = Modifier.width(1.dp).height(36.dp).background(IdeBorder))
            }
            IconButton(
                onClick = onNewFileClick,
                modifier = Modifier.testTag("tab_new_file_button"),
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_new_file), tint = IdeCyan, modifier = Modifier.size(18.dp))
            }
        }
        HorizontalDivider(color = IdeBorder)

        // Main Workspace: Editor OR Live WebView Preview
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (previewMode) {
                LiveWebPreviewPane(
                    files = files,
                    activeFileId = activeFileId,
                    activeBuffer = activeText,
                    previewVersion = previewVersion,
                    onReload = onReloadPreview,
                    onBackToCode = onTogglePreview,
                    onConsoleMessage = onConsoleMessage,
                )
            } else if (activeFile == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No file open", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { showExplorerSheet = true }) {
                            Text("Open Solution Explorer", color = IdeCyan)
                        }
                    }
                }
            } else {
                CodeEditorCanvas(
                    value = textFieldValue,
                    language = activeFile.languageEnum,
                    onValueChange = { updated ->
                        textFieldValue = updated
                        onBufferChange(activeFile.id, updated.text)
                    },
                )
            }
        }

        // Emmet / Snippet Live Expansion Bar (appears automatically when user types '!' or any prefix!)
        AnimatedVisibility(visible = !previewMode && matchedEmmet != null && activeFile != null) {
            val cmd = matchedEmmet ?: return@AnimatedVisibility
            Surface(
                color = IdeElevated,
                border = BorderStroke(1.dp, IdeCyan.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (activeFile != null) {
                                val (newText, newCursor) = StudioTemplates.expandAtCursor(
                                    text = textFieldValue.text,
                                    cursorIndex = textFieldValue.selection.end,
                                    command = cmd,
                                )
                                textFieldValue = TextFieldValue(newText, TextRange(newCursor))
                                onBufferChange(activeFile.id, newText)
                                onConsoleMessage(ConsoleLevel.SUCCESS, "Expanded '${cmd.prefix}' -> ${cmd.title}")
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("emmet_expand_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = IdeCyan, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Emmet: ${cmd.prefix}  →  ${cmd.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = IdeCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = cmd.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = IdeCyan,
                    ) {
                        Text(
                            text = "TAB / EXPAND",
                            color = IdeVoid,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Collapsible Output / Terminal Console
        AnimatedVisibility(visible = consoleExpanded) {
            Surface(
                color = Color(0xFF0A0E16),
                border = BorderStroke(1.dp, IdeBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IdeSurface)
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null, tint = IdeCyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("OUTPUT / CONSOLE", style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                        TextButton(onClick = onClearConsole) {
                            Text("Clear", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        IconButton(onClick = onToggleConsole) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close), tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                    HorizontalDivider(color = IdeBorder)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(consoleEntries, key = { it.id }) { entry ->
                            val color = when (entry.level) {
                                ConsoleLevel.INFO -> TextSecondary
                                ConsoleLevel.SUCCESS -> IdeEmerald
                                ConsoleLevel.WARNING -> IdeAmber
                                ConsoleLevel.ERROR -> IdeRose
                            }
                            Text(
                                text = "[${entry.timestamp}] ${entry.message}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = color,
                            )
                        }
                    }
                }
            }
        }

        // Always-Visible Main Commands & Symbols Bar (as requested by user!)
        if (!previewMode && activeFile != null) {
            HorizontalDivider(color = IdeBorder)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IdeSurface)
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    QuickCmdChip(
                        label = "HTML5 !",
                        accent = IdeCyan,
                        tag = "quick_cmd_html5",
                        onClick = {
                            val updated = StudioTemplates.html5Boilerplate
                            textFieldValue = TextFieldValue(updated, TextRange(updated.length))
                            onBufferChange(activeFile.id, updated)
                            onConsoleMessage(ConsoleLevel.SUCCESS, "Inserted HTML5 boilerplate (!).")
                        },
                    )
                }
                item {
                    QuickCmdChip(
                        label = "Palette",
                        accent = IdeViolet,
                        tag = "quick_cmd_palette",
                        onClick = onOpenPalette,
                    )
                }
                item {
                    QuickCmdChip(
                        label = "Format",
                        accent = IdeEmerald,
                        tag = "quick_cmd_format",
                        onClick = { onFormat(activeFile.languageEnum) },
                    )
                }
                item {
                    QuickCmdChip(
                        label = "Output",
                        accent = if (consoleExpanded) IdeCyan else TextSecondary,
                        tag = "quick_cmd_console",
                        onClick = onToggleConsole,
                    )
                }
                val quickSymbols = listOf("!", "  ", "<", ">", "/", "{", "}", "(", ")", ";", "=", "\"")
                items(quickSymbols) { sym ->
                    val label = if (sym == "  ") "TAB" else sym
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = IdePanel,
                        border = BorderStroke(1.dp, IdeBorder),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (sym == "!" && textFieldValue.text.isBlank()) {
                                    val expanded = StudioTemplates.html5Boilerplate
                                    textFieldValue = TextFieldValue(expanded, TextRange(expanded.length))
                                    onBufferChange(activeFile.id, expanded)
                                } else {
                                    val start = textFieldValue.selection.min.coerceIn(0, textFieldValue.text.length)
                                    val end = textFieldValue.selection.max.coerceIn(0, textFieldValue.text.length)
                                    val next = textFieldValue.text.replaceRange(start, end, sym)
                                    textFieldValue = TextFieldValue(next, TextRange(start + sym.length))
                                    onBufferChange(activeFile.id, next)
                                }
                            },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }
        }

        // VS Code Status Bar
        Surface(color = Color(0xFF0E3A5F), modifier = Modifier.fillMaxWidth()) {
            val lineCount = activeText.count { it == '\n' } + 1
            val cursorLine = textFieldValue.text.take(textFieldValue.selection.end).count { it == '\n' } + 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (previewMode) "LIVE PREVIEW" else "Ln $cursorLine / $lineCount  •  UTF-8",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (activeFile != null && activeFile.id in dirtyFileIds) "MODIFIED" else "SYNCED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeFile != null && activeFile.id in dirtyFileIds) IdeAmber else IdeEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = activeFile?.languageEnum?.badge ?: "IDE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    // Solution Explorer Modal Sheet
    if (showExplorerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showExplorerSheet = false },
            sheetState = sheetState,
            containerColor = IdeSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = IdeCyan)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Solution Explorer", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(activeProject.name, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            showExplorerSheet = false
                            onNewFileClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New File", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    items(files, key = { it.id }) { file ->
                        val isActive = file.id == activeFileId
                        val accent = syntaxDotColor(file.languageEnum)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isActive) IdeCyan.copy(alpha = 0.14f) else IdePanel,
                            border = BorderStroke(1.dp, if (isActive) IdeCyan else IdeBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onOpenFile(file.id)
                                    showExplorerSheet = false
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(file.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(file.path, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                LanguagePill(label = file.languageEnum.badge, accent = accent)
                                if (files.size > 1) {
                                    IconButton(
                                        onClick = { onDeleteFile(file, files.size.toLong()) },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete ${file.name}",
                                            tint = IdeRose,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeEditorCanvas(
    value: TextFieldValue,
    language: CodeLanguage,
    onValueChange: (TextFieldValue) -> Unit,
) {
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()
    val highlighter = remember(language) { CodeSyntaxVisualTransformation(language) }
    val lineCount = remember(value.text) { value.text.count { it == '\n' } + 1 }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(IdeVoid)
            .verticalScroll(verticalScroll),
    ) {
        // Line Number Gutter
        Column(
            modifier = Modifier
                .background(Color(0xFF0A0E16))
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.End,
        ) {
            for (line in 1..lineCount) {
                Text(
                    text = line.toString(),
                    style = CodeTextStyle.copy(color = TextMuted, fontSize = 12.sp),
                )
            }
        }
        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(IdeBorder))
        // Code Editing Surface
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(horizontalScroll)
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            if (value.text.isEmpty()) {
                Text(
                    text = stringResource(R.string.emmet_hint),
                    style = CodeTextStyle.copy(color = TextMuted),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = CodeTextStyle.copy(color = TextPrimary),
                cursorBrush = SolidColor(IdeCyan),
                visualTransformation = highlighter,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 420.dp)
                    .testTag("coding_lab_editor_input"),
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveWebPreviewPane(
    files: List<ProjectFile>,
    activeFileId: String?,
    activeBuffer: String,
    previewVersion: Int,
    onReload: () -> Unit,
    onBackToCode: () -> Unit,
    onConsoleMessage: (ConsoleLevel, String) -> Unit,
) {
    val htmlBundle = remember(files, activeFileId, activeBuffer, previewVersion) {
        PreviewBuilder.buildRunnableHtml(
            files = files,
            activeFileId = activeFileId,
            activeBufferContent = activeBuffer,
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(IdePanel)
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LanguagePill(label = "LOCALHOST // LIVE", accent = IdeEmerald)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onReload) {
                Icon(Icons.Default.Refresh, contentDescription = "Reload preview", tint = IdeCyan, modifier = Modifier.size(19.dp))
            }
            TextButton(onClick = onBackToCode) {
                Text("Edit Code", color = IdeCyan, fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider(color = IdeBorder)
        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(IdeVoid),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.builtInZoomControls = false
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun log(level: String, msg: String) {
                                val parsed = when (level) {
                                    "ERROR" -> ConsoleLevel.ERROR
                                    "WARNING" -> ConsoleLevel.WARNING
                                    else -> ConsoleLevel.INFO
                                }
                                post { onConsoleMessage(parsed, "[WebView] $msg") }
                            }
                        },
                        "AbConsole",
                    )
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL(
                    "https://abteamtool.local/",
                    htmlBundle,
                    "text/html",
                    "UTF-8",
                    null,
                )
            },
        )
    }
}

@Composable
private fun QuickCmdChip(
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
