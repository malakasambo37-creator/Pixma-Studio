package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UiState
import com.example.ui.components.DesignCanvas
import com.example.ui.components.ExportHelper
import com.example.ui.components.PixelLabBottomDock
import com.example.ui.components.PrototypePlayerDialog
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.EditorToolMode
import com.example.ui.viewmodel.EditorViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit,
) {
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()
    val state by viewModel.editorData.collectAsStateWithLifecycle()
    val styleTokens by viewModel.styleTokens.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showPrototypePlayer by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = copyUriToPrivateMedia(context, uri)
            if (savedPath != null) {
                viewModel.addImageLayer(savedPath)
            }
        }
    }

    BackHandler {
        if (state.hasUnsavedChanges) {
            viewModel.saveProject()
        }
        onNavigateBack()
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Scaffold(
        containerColor = StudioBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (val load = loadState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = CyanAccent)
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(load.message, color = MaterialTheme.colorScheme.error)
                        Button(onClick = onNavigateBack) {
                            Text("Kembali ke Proyek")
                        }
                    }
                }
            }

            is UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    // Precision Top Bar
                    Surface(
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = {
                                        if (state.hasUnsavedChanges) viewModel.saveProject()
                                        onNavigateBack()
                                    },
                                    modifier = Modifier.testTag("editor_back_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { showRenameDialog = true }
                                ) {
                                    Text(
                                        text = state.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = state.lastSavedLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.hasUnsavedChanges) CoralAccent else CyanAccent,
                                    )
                                }

                                IconButton(
                                    onClick = viewModel::undo,
                                    enabled = state.canUndo,
                                    modifier = Modifier.testTag("undo_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                                }

                                IconButton(
                                    onClick = viewModel::redo,
                                    enabled = state.canRedo,
                                    modifier = Modifier.testTag("redo_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                                }

                                IconButton(
                                    onClick = viewModel::saveProject,
                                    modifier = Modifier.testTag("save_cloud_button"),
                                ) {
                                    Icon(
                                        imageVector = if (state.hasUnsavedChanges) Icons.Filled.CloudUpload else Icons.Filled.CloudDone,
                                        contentDescription = "Simpan ke Cloud",
                                        tint = if (state.hasUnsavedChanges) CoralAccent else CyanAccent,
                                    )
                                }

                                IconButton(
                                    onClick = { showPrototypePlayer = true },
                                    modifier = Modifier.testTag("play_prototype_button"),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Putar Prototipe", tint = VioletAccent)
                                }

                                IconButton(
                                    onClick = { showExportDialog = true },
                                    modifier = Modifier.testTag("export_button"),
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = "Ekspor PNG / SVG", tint = CyanAccent)
                                }
                            }

                            // Tool Mode Strip (Select, Pan/Zoom, Pen Vector, Prototype Wire, Fit Zoom)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(StudioBg)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ToolModePill(
                                        icon = Icons.Filled.TouchApp,
                                        label = EditorToolMode.SELECT.label,
                                        selected = state.toolMode == EditorToolMode.SELECT,
                                    ) { viewModel.setToolMode(EditorToolMode.SELECT) }

                                    ToolModePill(
                                        icon = Icons.Filled.PanTool,
                                        label = EditorToolMode.PAN.label,
                                        selected = state.toolMode == EditorToolMode.PAN,
                                    ) { viewModel.setToolMode(EditorToolMode.PAN) }

                                    ToolModePill(
                                        icon = Icons.Filled.Create,
                                        label = EditorToolMode.PEN.label,
                                        selected = state.toolMode == EditorToolMode.PEN,
                                    ) { viewModel.setToolMode(EditorToolMode.PEN) }

                                    ToolModePill(
                                        icon = Icons.Filled.PlayArrow,
                                        label = EditorToolMode.PROTOTYPE.label,
                                        selected = state.toolMode == EditorToolMode.PROTOTYPE,
                                    ) { viewModel.setToolMode(EditorToolMode.PROTOTYPE) }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = StudioSurfaceElevated,
                                    modifier = Modifier.clickable { viewModel.resetViewport() },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Filled.ZoomOutMap, contentDescription = "Reset Zoom", modifier = Modifier.size(14.dp), tint = CyanAccent)
                                        Text("${(state.zoom * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // Center Canvas
                    Box(modifier = Modifier.weight(1f)) {
                        DesignCanvas(
                            state = state,
                            onSelectFrame = viewModel::selectFrame,
                            onSelectNode = viewModel::selectNode,
                            onZoomPan = viewModel::setZoomAndPan,
                            onBeginGesture = viewModel::beginNodeTransformGesture,
                            onDragNode = viewModel::dragSelectedNodeLive,
                            onResizeNode = { dw, dh -> viewModel.resizeSelectedNodeLive(dw, dh) },
                            onEndGesture = viewModel::endNodeTransformGesture,
                            onAddPenPoint = viewModel::addPenPoint,
                        )

                        // Floating Pen Tool Action Bar when drawing vector path
                        if (state.toolMode == EditorToolMode.PEN) {
                            Surface(
                                color = StudioSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, CyanAccent),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Ketuk kanvas (${state.penDraftPoints.size} titik)",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                    TextButton(onClick = { viewModel.commitPenPath(closed = false) }) {
                                        Text("Garis")
                                    }
                                    TextButton(onClick = { viewModel.commitPenPath(closed = true) }) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tutup")
                                    }
                                    TextButton(onClick = viewModel::clearPenDraft) {
                                        Text("Batal")
                                    }
                                }
                            }
                        }
                    }

                    // Bottom PixelLab-inspired Dock
                    PixelLabBottomDock(
                        state = state,
                        styleTokens = styleTokens,
                        onSelectTab = viewModel::setActiveTab,
                        onAddText = { viewModel.addTextLayer() },
                        onAddShape = viewModel::addShapeLayer,
                        onStartPenTool = { viewModel.setToolMode(EditorToolMode.PEN) },
                        onPickImage = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onAddUiKit = viewModel::addUiKitComponent,
                        onAddFrame = viewModel::addFrame,
                        onInsertIcon = viewModel::addUiIconLayer,
                        onInsertIconPack = viewModel::addIconPackTemplate,
                        onSelectFrame = viewModel::selectFrame,
                        onSelectNode = { id -> viewModel.selectNode(id) },
                        onToggleVisibility = viewModel::toggleNodeVisibility,
                        onToggleLock = viewModel::toggleNodeLock,
                        onMoveOrder = viewModel::moveLayerOrder,
                        onDuplicateSelected = viewModel::duplicateSelectedNode,
                        onDeleteSelected = viewModel::deleteSelectedNode,
                        onAlign = viewModel::alignSelectedNode,
                        onUpdateNode = viewModel::updateSelectedNode,
                        onApplyStyleToken = viewModel::applyStyleTokenToSelected,
                        onLinkPrototype = viewModel::linkPrototype,
                        onUpdateFrame = viewModel::updateSelectedFrame,
                        onToggleGrid = viewModel::toggleGrid,
                        onToggleSnap = viewModel::toggleSnap,
                    )
                }
            }
        }
    }

    if (showPrototypePlayer) {
        PrototypePlayerDialog(
            frames = state.frames,
            nodes = state.nodes,
            initialFrameId = state.selectedFrame?.id,
            onDismiss = { showPrototypePlayer = false },
        )
    }

    if (showExportDialog) {
        val activeFrame = state.selectedFrame
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Ekspor & Bagikan Desain") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Frame aktif: ${activeFrame?.name ?: "-"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Button(
                        onClick = {
                            if (activeFrame != null) {
                                val bmp = ExportHelper.renderFrameToBitmap(context, activeFrame, state.nodes)
                                val ok = ExportHelper.savePngToGallery(context, bmp, "${state.title}_${activeFrame.name}")
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (ok) "PNG disimpan ke Pictures/PixmaStudio" else "Gagal menyimpan PNG"
                                    )
                                }
                            }
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Simpan PNG Resolusi Tinggi")
                    }
                    OutlinedButton(
                        onClick = {
                            if (activeFrame != null) {
                                val bmp = ExportHelper.renderFrameToBitmap(context, activeFrame, state.nodes)
                                ExportHelper.sharePng(context, bmp, "${state.title}_${activeFrame.name}")
                            }
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Bagikan PNG")
                    }
                    OutlinedButton(
                        onClick = {
                            if (activeFrame != null) {
                                val svg = ExportHelper.generateSvg(activeFrame, state.nodes)
                                ExportHelper.shareSvg(context, svg, "${state.title}_${activeFrame.name}")
                            }
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Ekspor & Bagikan SVG Vektor")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Tutup") }
            },
        )
    }

    if (showRenameDialog) {
        var newTitle by remember(state.title) { mutableStateOf(state.title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Ubah Judul Proyek") },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.renameProjectTitle(newTitle)
                    showRenameDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun ToolModePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) CyanAccent.copy(alpha = 0.2f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) CyanAccent else StudioBorder),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) CyanAccent else TextSecondary, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) CyanAccent else TextSecondary)
        }
    }
}

private fun copyUriToPrivateMedia(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "media").apply { mkdirs() }
        val file = File(dir, "img_${UUID.randomUUID().toString().take(8)}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}
