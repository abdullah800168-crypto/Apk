package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ProjectTemplateType
import com.example.data.StudioProject
import com.example.data.UiState
import com.example.ui.components.LanguagePill
import com.example.ui.theme.IdeBorder
import com.example.ui.theme.IdeCyan
import com.example.ui.theme.IdeElevated
import com.example.ui.theme.IdeEmerald
import com.example.ui.theme.IdePanel
import com.example.ui.theme.IdeRose
import com.example.ui.theme.IdeSurface
import com.example.ui.theme.IdeViolet
import com.example.ui.theme.IdeVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VsBlue
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProjectLabScreen(
    projectsState: UiState<List<StudioProject>>,
    activeProjectId: String?,
    snippetCount: Int,
    onOpenProject: (StudioProject) -> Unit,
    onNewProjectClick: (ProjectTemplateType) -> Unit,
    onTogglePin: (StudioProject) -> Unit,
    onRenameProject: (String, String, String) -> Unit,
    onDeleteProject: (StudioProject) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") }
    var renameTarget by remember { mutableStateOf<StudioProject?>(null) }
    var deleteTarget by remember { mutableStateOf<StudioProject?>(null) }

    val filters = listOf("ALL" to "All", "PINNED" to "Pinned", "WEB" to "Web", "CSHARP" to "C#", "KOTLIN" to "Kotlin", "PYTHON" to "Python")
    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_project_banner_1798266833451)
    } else null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // VS 2022 Blueprint Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(IdeSurface),
                ) {
                    AsyncImage(
                        model = R.drawable.img_project_banner_1798266833451,
                        contentDescription = stringResource(R.string.cd_project_banner),
                        placeholder = bannerPreview,
                        error = bannerPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(IdeVoid.copy(alpha = 0.94f), IdeVoid.copy(alpha = 0.65f), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LanguagePill(label = "VS 2022 // PROJECT LAB", accent = IdeCyan)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.project_lab_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = stringResource(R.string.project_lab_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(12.dp))
                        val totalProjects = (projectsState as? UiState.Success)?.data?.size ?: 0
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiniStat(label = "Solutions", value = "$totalProjects", accent = IdeCyan)
                            MiniStat(label = "Templates", value = "${ProjectTemplateType.entries.size}", accent = VsBlue)
                            MiniStat(label = "Snippets", value = "${16 + snippetCount}", accent = IdeViolet)
                        }
                    }
                }
            }

            // Quick Create Template Rail
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Start a New Solution",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        TextButton(
                            onClick = { onNewProjectClick(ProjectTemplateType.HTML_WEB) },
                            modifier = Modifier.testTag("browse_templates_button"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = IdeCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Custom", color = IdeCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ProjectTemplateType.entries, key = { it.name }) { template ->
                            TemplateCard(
                                template = template,
                                onClick = { onNewProjectClick(template) },
                            )
                        }
                    }
                }
            }

            // Search & Filter Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search projects, stacks, templates...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IdeCyan) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IdeCyan,
                            unfocusedBorderColor = IdeBorder,
                            focusedContainerColor = IdeSurface,
                            unfocusedContainerColor = IdeSurface,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("project_search_input"),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        filters.forEach { (key, label) ->
                            val selected = activeFilter == key
                            FilterChip(
                                selected = selected,
                                onClick = { activeFilter = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IdeCyan.copy(alpha = 0.18f),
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
            }

            // Projects List Content
            when (projectsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = IdeCyan)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = IdeRose.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, IdeRose.copy(alpha = 0.4f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Could not load projects", color = IdeRose, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(projectsState.message, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    val filtered = projectsState.data.filter { project ->
                        val matchesFilter = when (activeFilter) {
                            "ALL" -> true
                            "PINNED" -> project.pinned
                            else -> project.languageTag.equals(activeFilter, ignoreCase = true)
                        }
                        val matchesQuery = searchQuery.isBlank() ||
                            project.name.contains(searchQuery, ignoreCase = true) ||
                            project.description.contains(searchQuery, ignoreCase = true) ||
                            project.frameworkLabel.contains(searchQuery, ignoreCase = true)
                        matchesFilter && matchesQuery
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = IdeSurface,
                                border = BorderStroke(1.dp, IdeBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        tint = IdeCyan,
                                        modifier = Modifier.size(42.dp),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = if (projectsState.data.isEmpty()) "No projects yet" else "No matching solutions",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (projectsState.data.isEmpty()) {
                                            "Pick a VS 2022 or HTML5 template above to launch your first workspace inside Coding Lab."
                                        } else {
                                            "Try clearing your search or switching filter tabs."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Button(
                                        onClick = { onNewProjectClick(ProjectTemplateType.HTML_WEB) },
                                        colors = ButtonDefaults.buttonColors(containerColor = IdeCyan, contentColor = IdeVoid),
                                        modifier = Modifier.testTag("empty_create_project_button"),
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create HTML5 Web Project", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (isWide) {
                        items(filtered.chunked(2)) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { project ->
                                    ProjectSolutionCard(
                                        project = project,
                                        isActive = project.id == activeProjectId,
                                        onOpen = { onOpenProject(project) },
                                        onTogglePin = { onTogglePin(project) },
                                        onRename = { renameTarget = project },
                                        onDelete = { deleteTarget = project },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { project ->
                            ProjectSolutionCard(
                                project = project,
                                isActive = project.id == activeProjectId,
                                onOpen = { onOpenProject(project) },
                                onTogglePin = { onTogglePin(project) },
                                onRename = { renameTarget = project },
                                onDelete = { deleteTarget = project },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    renameTarget?.let { project ->
        var name by remember(project.id) { mutableStateOf(project.name) }
        var desc by remember(project.id) { mutableStateOf(project.description) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = IdeSurface,
            title = { Text("Rename Solution", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(60) },
                        label = { Text("Project name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it.take(240) },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onRenameProject(project.id, name.trim(), desc.trim())
                            renameTarget = null
                        }
                    },
                ) { Text("Save", color = IdeCyan, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text(stringResource(R.string.action_cancel), color = TextSecondary)
                }
            },
        )
    }

    deleteTarget?.let { project ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = IdeSurface,
            title = { Text("Delete '${project.name}'?", color = TextPrimary) },
            text = {
                Text(
                    "This permanently removes the solution and all its source files from your cloud workspace.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(project)
                        deleteTarget = null
                    },
                ) { Text(stringResource(R.string.action_delete), color = IdeRose, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.action_cancel), color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, accent: Color) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun TemplateCard(
    template: ProjectTemplateType,
    onClick: () -> Unit,
) {
    val accent = when (template.languageTag) {
        "CSHARP" -> IdeCyan
        "KOTLIN" -> IdeViolet
        "PYTHON" -> IdeEmerald
        else -> VsBlue
    }
    Surface(
        modifier = Modifier
            .width(164.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("quick_template_${template.name}"),
        shape = RoundedCornerShape(14.dp),
        color = IdePanel,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                LanguagePill(label = template.languageTag, accent = accent)
                Icon(Icons.Default.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = template.label,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = template.frameworkLabel,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProjectSolutionCard(
    project: StudioProject,
    isActive: Boolean,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when (project.languageTag) {
        "CSHARP" -> IdeCyan
        "KOTLIN" -> IdeViolet
        "PYTHON" -> IdeEmerald
        else -> VsBlue
    }
    val dateLabel = remember(project.updatedAt, project.createdAt) {
        val ts = project.updatedAt ?: project.createdAt
        if (ts == null) "Just now"
        else SimpleDateFormat("MMM d, HH:mm", Locale.US).format(ts.toDate())
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .testTag("project_card_${project.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) IdeElevated else IdeSurface,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) IdeCyan else IdeBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${project.frameworkLabel}  •  ${project.fileCount} files",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                }
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = if (project.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = stringResource(R.string.cd_pin_project),
                        tint = if (project.pinned) IdeCyan else TextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (project.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LanguagePill(label = project.languageTag, accent = accent)
                    Text(text = dateLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRename) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Rename project",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_project),
                            tint = IdeRose,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
