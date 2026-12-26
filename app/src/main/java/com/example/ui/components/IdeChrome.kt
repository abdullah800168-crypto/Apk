package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BuiltInCommand
import com.example.data.CodeLanguage
import com.example.data.ProjectTemplateType
import com.example.ui.editor.syntaxDotColor
import com.example.ui.theme.IdeBorder
import com.example.ui.theme.IdeCyan
import com.example.ui.theme.IdeElevated
import com.example.ui.theme.IdePanel
import com.example.ui.theme.IdeRose
import com.example.ui.theme.IdeSurface
import com.example.ui.theme.IdeViolet
import com.example.ui.theme.IdeVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VsBlue

@Composable
fun AbLogoMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.26f),
        color = IdeVoid,
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(IdeCyan, VsBlue, IdeViolet))),
    ) {
        Canvas(modifier = Modifier.padding(size * 0.18f)) {
            val w = this.size.width
            val h = this.size.height
            // Diamond frame
            val diamond = Path().apply {
                moveTo(w * 0.5f, 0f)
                lineTo(w, h * 0.5f)
                lineTo(w * 0.5f, h)
                lineTo(0f, h * 0.5f)
                close()
            }
            drawPath(
                path = diamond,
                brush = Brush.linearGradient(listOf(IdeCyan.copy(alpha = 0.28f), VsBlue.copy(alpha = 0.28f))),
            )
            // Left bracket <
            drawLine(
                color = IdeCyan,
                start = Offset(w * 0.34f, h * 0.34f),
                end = Offset(w * 0.16f, h * 0.5f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = IdeCyan,
                start = Offset(w * 0.16f, h * 0.5f),
                end = Offset(w * 0.34f, h * 0.66f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round,
            )
            // Right bracket >
            drawLine(
                color = VsBlue,
                start = Offset(w * 0.66f, h * 0.34f),
                end = Offset(w * 0.84f, h * 0.5f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = VsBlue,
                start = Offset(w * 0.84f, h * 0.5f),
                end = Offset(w * 0.66f, h * 0.66f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round,
            )
            // Center slash /
            drawLine(
                color = IdeViolet,
                start = Offset(w * 0.56f, h * 0.26f),
                end = Offset(w * 0.44f, h * 0.74f),
                strokeWidth = w * 0.095f,
                cap = StrokeCap.Round,
            )
            drawPath(
                path = diamond,
                color = IdeCyan.copy(alpha = 0.35f),
                style = Stroke(width = 1.5f),
            )
        }
    }
}

@Composable
fun LanguagePill(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Text(
            text = label,
            color = accent,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun CommandPaletteDialog(
    commands: List<BuiltInCommand>,
    onSelect: (BuiltInCommand) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(commands, query) {
        if (query.isBlank()) commands
        else commands.filter {
            it.prefix.contains(query, ignoreCase = true) ||
                it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 520.dp),
            shape = RoundedCornerShape(18.dp),
            color = IdeSurface,
            border = BorderStroke(1.dp, IdeCyan.copy(alpha = 0.5f)),
            tonalElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = IdeCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Command Palette",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_palette_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = TextSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search !, html:5, flex, nav, csmain...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IdeCyan) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IdeCyan,
                        unfocusedBorderColor = IdeBorder,
                        focusedContainerColor = IdeVoid,
                        unfocusedContainerColor = IdeVoid,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("palette_search_input"),
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    items(filtered, key = { it.id }) { cmd ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelect(cmd)
                                    onDismiss()
                                }
                                .testTag("palette_cmd_${cmd.prefix}"),
                            shape = RoundedCornerShape(12.dp),
                            color = IdePanel,
                            border = BorderStroke(1.dp, IdeBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = syntaxDotColor(cmd.language).copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = cmd.prefix,
                                        color = syntaxDotColor(cmd.language),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewProjectDialog(
    initialTemplate: ProjectTemplateType = ProjectTemplateType.HTML_WEB,
    onCreate: (name: String, description: String, template: ProjectTemplateType) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf(initialTemplate) }
    var nameError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 600.dp),
            shape = RoundedCornerShape(20.dp),
            color = IdeSurface,
            border = BorderStroke(1.dp, IdeBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = IdeCyan)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "New VS Project",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close), tint = TextSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(60)
                        nameError = null
                    },
                    label = { Text("Project name") },
                    placeholder = { Text("e.g. PortfolioSite or BillingApp") },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IdeCyan,
                        unfocusedBorderColor = IdeBorder,
                        focusedContainerColor = IdeVoid,
                        unfocusedContainerColor = IdeVoid,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_project_name_input"),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(240) },
                    label = { Text("Description (optional)") },
                    placeholder = { Text(selectedTemplate.defaultDescription) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IdeCyan,
                        unfocusedBorderColor = IdeBorder,
                        focusedContainerColor = IdeVoid,
                        unfocusedContainerColor = IdeVoid,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Choose Template (VS 2022 / VS Code)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary,
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    items(ProjectTemplateType.entries, key = { it.name }) { template ->
                        val isSelected = template == selectedTemplate
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTemplate = template }
                                .testTag("template_option_${template.name}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) IdeCyan.copy(alpha = 0.12f) else IdePanel,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) IdeCyan else IdeBorder,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) IdeCyan else VsBlue.copy(alpha = 0.6f)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = template.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = template.frameworkLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                                LanguagePill(
                                    label = template.languageTag,
                                    accent = if (isSelected) IdeCyan else VsBlue,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, IdeBorder),
                    ) {
                        Text(stringResource(R.string.action_cancel), color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            if (name.trim().isEmpty()) {
                                nameError = "Enter a project name"
                            } else {
                                onCreate(name.trim(), description.trim(), selectedTemplate)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_create_project_button"),
                    ) {
                        Text(stringResource(R.string.action_create), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NewFileDialog(
    onCreate: (fileName: String, folder: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var fileName by remember { mutableStateOf("") }
    var folder by remember { mutableStateOf("") }
    val detected = remember(fileName) {
        if (fileName.isBlank()) CodeLanguage.HTML else CodeLanguage.detectFromFileName(fileName)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = IdeSurface,
            border = BorderStroke(1.dp, IdeBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = IdeCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("New Source File", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it.take(80) },
                    label = { Text("File name") },
                    placeholder = { Text("about.html, styles.css, Main.kt") },
                    singleLine = true,
                    trailingIcon = {
                        LanguagePill(label = detected.badge, accent = syntaxDotColor(detected))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IdeCyan,
                        unfocusedBorderColor = IdeBorder,
                        focusedContainerColor = IdeVoid,
                        unfocusedContainerColor = IdeVoid,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_file_name_input"),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it.take(40) },
                    label = { Text("Folder (optional)") },
                    placeholder = { Text("src, components, styles") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IdeCyan,
                        unfocusedBorderColor = IdeBorder,
                        focusedContainerColor = IdeVoid,
                        unfocusedContainerColor = IdeVoid,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.action_cancel), color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            if (fileName.isNotBlank()) onCreate(fileName.trim(), folder.trim())
                        },
                        enabled = fileName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_create_file_button"),
                    ) {
                        Text(stringResource(R.string.action_create), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAccountDialog(
    displayName: String,
    email: String,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = IdeSurface,
            border = BorderStroke(1.dp, IdeBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AbLogoMark(size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName.ifBlank { "AB Team Developer" },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = email.ifBlank { "Google Account" },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = IdeBorder)
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IdeElevated,
                    border = BorderStroke(1.dp, IdeBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = IdeCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Projects, source files, and custom snippets sync securely to your Google account. Additional auth providers (GitHub, Phone, Email/Pass) can be enabled manually in the Firebase Console.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.action_close), color = TextSecondary)
                    }
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = IdeRose, contentColor = IdeVoid),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_sign_out), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
