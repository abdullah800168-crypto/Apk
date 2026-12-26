package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BuiltInCommand
import com.example.data.CodeLanguage
import com.example.data.CodeSnippet
import com.example.data.StudioTemplates
import com.example.data.UiState
import com.example.ui.components.LanguagePill
import com.example.ui.editor.syntaxDotColor
import com.example.ui.theme.IdeBorder
import com.example.ui.theme.IdeCyan
import com.example.ui.theme.IdePanel
import com.example.ui.theme.IdeRose
import com.example.ui.theme.IdeSurface
import com.example.ui.theme.IdeViolet
import com.example.ui.theme.IdeVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CommandsAndSnippetsScreen(
    snippetsState: UiState<List<CodeSnippet>>,
    onInsertCommand: (BuiltInCommand) -> Unit,
    onCreateSnippet: (prefix: String, title: String, language: CodeLanguage, body: String, onDone: () -> Unit) -> Unit,
    onDeleteSnippet: (CodeSnippet) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val customSnippets = (snippetsState as? UiState.Success)?.data.orEmpty()
    val allCommands = remember(customSnippets) {
        val customMapped = customSnippets.map { s ->
            BuiltInCommand(
                id = "custom_${s.id}",
                prefix = s.prefix,
                title = s.title,
                description = "Saved in your cloud workspace",
                category = "My Snippets",
                language = s.languageEnum,
                body = s.body,
                isBuiltIn = false,
            )
        }
        customMapped + StudioTemplates.builtInCommands
    }

    val categories = listOf("All", "HTML / Emmet", "CSS Design", "JavaScript", "C# / Kotlin / Python", "My Snippets")
    val filtered = remember(allCommands, search, selectedCategory) {
        allCommands.filter { cmd ->
            val catOk = selectedCategory == "All" || cmd.category == selectedCategory
            val qOk = search.isBlank() ||
                cmd.prefix.contains(search, ignoreCase = true) ||
                cmd.title.contains(search, ignoreCase = true) ||
                cmd.description.contains(search, ignoreCase = true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = IdeSurface,
                border = BorderStroke(1.dp, IdeViolet.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IdeViolet.copy(alpha = 0.16f),
                        modifier = Modifier.size(46.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = IdeCyan)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Commands & Emmet", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text(
                            "Type '!' for HTML5 boilerplate or tap any command to insert directly into Coding Lab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search !, flex, card, csmain...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IdeCyan) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IdeCyan,
                        unfocusedBorderColor = IdeBorder,
                        focusedContainerColor = IdeSurface,
                        unfocusedContainerColor = IdeSurface,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("new_snippet_button"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IdeCyan.copy(alpha = 0.16f),
                            selectedLabelColor = IdeCyan,
                            containerColor = IdeSurface,
                            labelColor = TextSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = IdeBorder,
                            selectedBorderColor = IdeCyan,
                        ),
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { cmd ->
            val accent = syntaxDotColor(cmd.language)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = IdeSurface,
                border = BorderStroke(1.dp, IdeBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = cmd.prefix,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cmd.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = cmd.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!cmd.isBuiltIn) {
                            val source = customSnippets.firstOrNull { "custom_${it.id}" == cmd.id }
                            if (source != null) {
                                IconButton(onClick = { onDeleteSnippet(source) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete snippet", tint = IdeRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(IdeVoid)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = cmd.body.lines().take(5).joinToString("\n"),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = TextSecondary,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LanguagePill(label = cmd.language.badge, accent = accent)
                        Button(
                            onClick = { onInsertCommand(cmd) },
                            colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("insert_cmd_${cmd.prefix}"),
                        ) {
                            Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_insert), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showCreateDialog) {
        CreateSnippetDialog(
            onSave = { prefix, title, lang, body ->
                onCreateSnippet(prefix, title, lang, body) {
                    showCreateDialog = false
                }
            },
            onDismiss = { showCreateDialog = false },
        )
    }
}

@Composable
private fun CreateSnippetDialog(
    onSave: (String, String, CodeLanguage, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var prefix by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf(CodeLanguage.HTML) }
    var body by remember { mutableStateOf("") }
    val langs = listOf(CodeLanguage.HTML, CodeLanguage.CSS, CodeLanguage.JAVASCRIPT, CodeLanguage.CSHARP, CodeLanguage.KOTLIN, CodeLanguage.PYTHON)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = IdeSurface,
            border = BorderStroke(1.dp, IdeBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("New Custom Command", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = { prefix = it.take(30) },
                        label = { Text("Trigger") },
                        placeholder = { Text("btn") },
                        singleLine = true,
                        modifier = Modifier.weight(0.4f),
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(60) },
                        label = { Text("Title") },
                        placeholder = { Text("Primary CTA") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    langs.forEach { lang ->
                        val active = lang == selectedLang
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) IdeCyan.copy(alpha = 0.2f) else IdePanel,
                            border = BorderStroke(1.dp, if (active) IdeCyan else IdeBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedLang = lang },
                        ) {
                            Text(
                                text = lang.badge,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) IdeCyan else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(10000) },
                    label = { Text("Code body") },
                    placeholder = { Text("<button class=\"cta\">Click me</button>") },
                    minLines = 4,
                    maxLines = 7,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.action_cancel), color = TextSecondary)
                    }
                    Button(
                        onClick = { onSave(prefix, title, selectedLang, body) },
                        enabled = prefix.isNotBlank() && title.isNotBlank() && body.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_create), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
