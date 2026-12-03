package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.signOut
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.model.StyleToken
import com.example.data.model.UiState
import com.example.data.templates.FramePreset
import com.example.data.templates.ProjectTemplates
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.HubViewModel
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProjectsHubScreen(
    viewModel: HubViewModel,
    currentUser: FirebaseUser?,
    onOpenProject: (String) -> Unit,
) {
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val stylesState by viewModel.stylesState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var showNewCanvasDialog by remember { mutableStateOf(false) }
    var showDesignSystemDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<DesignProject?>(null) }
    var showAccountMenu by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser?.uid) {
        viewModel.syncProfile(currentUser)
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        containerColor = StudioBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewCanvasDialog = true },
                containerColor = CyanAccent,
                contentColor = StudioBg,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("new_project_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Buat kanvas baru")
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            val columns = when {
                maxWidth >= 900.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Header
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Pixma Studio",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Halo, ${currentUser?.displayName ?: "Desainer"} • Cloud Workspace",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showDesignSystemDialog = true },
                                modifier = Modifier.testTag("design_system_button"),
                            ) {
                                Icon(
                                    Icons.Filled.Palette,
                                    contentDescription = "Token Warna Design System",
                                    tint = VioletAccent,
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showAccountMenu = true },
                                    modifier = Modifier.testTag("account_menu_button"),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = StudioSurfaceElevated,
                                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = (currentUser?.displayName?.firstOrNull() ?: 'P').uppercase(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = CyanAccent,
                                            )
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = showAccountMenu,
                                    onDismissRequest = { showAccountMenu = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(currentUser?.email ?: "Akun Google") },
                                        onClick = { showAccountMenu = false },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Keluar") },
                                        leadingIcon = {
                                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                        },
                                        onClick = {
                                            showAccountMenu = false
                                            signOut(credentialManager, scope)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Search bar
                item(span = { GridItemSpan(columns) }) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        placeholder = { Text("Cari proyek UI/UX atau template ikon...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_search_input"),
                    )
                }

                // Quick-start Templates Carousel
                item(span = { GridItemSpan(columns) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Template Mulai Cepat",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            TextButton(onClick = { showNewCanvasDialog = true }) {
                                Text("Kanvas Kustom")
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(ProjectTemplates.starters, key = { it.id }) { tpl ->
                                val accent = Color(tpl.accentHex)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = StudioSurface),
                                    border = BorderStroke(1.dp, StudioBorder),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .width(188.dp)
                                        .clickable(enabled = !isBusy) {
                                            viewModel.createFromTemplate(tpl) { id ->
                                                onOpenProject(id)
                                            }
                                        }
                                        .testTag("template_${tpl.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(68.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(accent.copy(alpha = 0.35f), StudioSurfaceElevated)
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (tpl.category == ProjectCategory.ICON_PACK)
                                                    Icons.Filled.Widgets else Icons.Filled.Layers,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                        Text(
                                            text = tpl.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = tpl.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Title for Cloud Projects
                item(span = { GridItemSpan(columns) }) {
                    Text(
                        text = "Proyek Desain Cloud Anda",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                when (val state = projectsState) {
                    is UiState.Loading -> {
                        item(span = { GridItemSpan(columns) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = CyanAccent)
                            }
                        }
                    }

                    is UiState.Error -> {
                        item(span = { GridItemSpan(columns) }) {
                            Surface(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        val filtered = state.data.filter {
                            searchQuery.isBlank() ||
                                it.title.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true)
                        }
                        if (filtered.isEmpty()) {
                            item(span = { GridItemSpan(columns) }) {
                                Surface(
                                    color = StudioSurface,
                                    border = BorderStroke(1.dp, StudioBorder),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Layers,
                                            contentDescription = null,
                                            tint = CyanAccent,
                                            modifier = Modifier.size(40.dp),
                                        )
                                        Text(
                                            text = "Belum ada proyek yang cocok",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = "Pilih salah satu Template Mulai Cepat di atas atau tekan tombol + untuk membuat desain baru.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { project ->
                                ProjectCard(
                                    project = project,
                                    onClick = { onOpenProject(project.id) },
                                    onRename = { renameTarget = project },
                                    onDuplicate = { viewModel.duplicateProject(project) },
                                    onDelete = { viewModel.deleteProject(project.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewCanvasDialog) {
        NewCanvasDialog(
            onDismiss = { showNewCanvasDialog = false },
            onCreate = { title, preset, cat ->
                showNewCanvasDialog = false
                viewModel.createCustomBlank(title, preset, cat) { id ->
                    onOpenProject(id)
                }
            },
        )
    }

    renameTarget?.let { target ->
        RenameProjectDialog(
            currentTitle = target.title,
            onDismiss = { renameTarget = null },
            onConfirm = { newTitle ->
                viewModel.renameProject(target.id, newTitle)
                renameTarget = null
            },
        )
    }

    if (showDesignSystemDialog) {
        val tokens = (stylesState as? UiState.Success<List<StyleToken>>)?.data.orEmpty()
        DesignSystemTokensDialog(
            tokens = tokens,
            onAddToken = viewModel::addStyleToken,
            onDeleteToken = viewModel::deleteStyleToken,
            onDismiss = { showDesignSystemDialog = false },
        )
    }
}

@Composable
private fun ProjectCard(
    project: DesignProject,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val dateLabel = remember(project.updatedAt) {
        val date = project.updatedAt?.toDate()
        if (date != null) SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(date) else "Baru saja"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        border = BorderStroke(1.dp, StudioBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("project_card_${project.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(StudioSurfaceElevated, Color(0xFF1A2234))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Layers,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${project.frames.size} Frame • ${project.nodes.size} Layer",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${project.category} • $dateLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Opsi proyek")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Ganti Nama") },
                            leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onRename()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Duplikasi") },
                            leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onDuplicate()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Hapus") },
                            leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewCanvasDialog(
    onDismiss: () -> Unit,
    onCreate: (String, FramePreset, ProjectCategory) -> Unit,
) {
    var title by remember { mutableStateOf("Desain UI Baru") }
    var selectedPreset by remember { mutableStateOf(ProjectTemplates.framePresets.first()) }
    var selectedCategory by remember { mutableStateOf(ProjectCategory.UI_UX) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Kanvas Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Proyek") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Ukuran Frame Awal", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProjectTemplates.framePresets) { preset ->
                        val active = preset == selectedPreset
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) CyanAccent.copy(alpha = 0.2f) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) CyanAccent else StudioBorder),
                            modifier = Modifier.clickable { selectedPreset = preset },
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) CyanAccent else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                Text("Kategori", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProjectCategory.entries) { cat ->
                        val active = cat == selectedCategory
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) VioletAccent.copy(alpha = 0.2f) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) VioletAccent else StudioBorder),
                            modifier = Modifier.clickable { selectedCategory = cat },
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) VioletAccent else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title, selectedPreset, selectedCategory) }) {
                Text("Buka Editor")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

@Composable
private fun RenameProjectDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var title by remember { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ganti Nama Proyek") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                label = { Text("Judul Baru") },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(title) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

@Composable
private fun DesignSystemTokensDialog(
    tokens: List<StyleToken>,
    onAddToken: (String, String, String?, Boolean) -> Unit,
    onDeleteToken: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var primaryHex by remember { mutableStateOf("#2DD4BF") }
    var secondaryHex by remember { mutableStateOf("#818CF8") }
    var gradientEnabled by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Token Warna Design System") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Token (mis. Brand Cyan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = primaryHex,
                        onValueChange = { primaryHex = it },
                        label = { Text("Hex 1") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    if (gradientEnabled) {
                        OutlinedTextField(
                            value = secondaryHex,
                            onValueChange = { secondaryHex = it },
                            label = { Text("Hex 2") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mode Gradien", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = gradientEnabled, onCheckedChange = { gradientEnabled = it })
                }
                OutlinedButton(
                    onClick = {
                        if (EditorViewModel.parseHexColor(primaryHex) != null) {
                            onAddToken(
                                name.ifBlank { "Token Baru" },
                                primaryHex,
                                if (gradientEnabled) secondaryHex else null,
                                gradientEnabled,
                            )
                            name = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Simpan Token ke Cloud")
                }

                if (tokens.isNotEmpty()) {
                    Text("Token Tersimpan (${tokens.size})", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    tokens.take(5).forEach { token ->
                        val c1 = EditorViewModel.parseHexColor(token.primaryHex)?.let { Color(it) } ?: CyanAccent
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(c1)
                                )
                                Text(token.name, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onDeleteToken(token.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus token")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Selesai") }
        },
    )
}
