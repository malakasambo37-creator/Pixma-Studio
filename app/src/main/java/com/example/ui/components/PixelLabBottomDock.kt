package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.ShapeLine
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BadgeShape
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.FrameLayoutMode
import com.example.data.model.IconStyleVariant
import com.example.data.model.LayerType
import com.example.data.model.ShapeKind
import com.example.data.model.StyleToken
import com.example.data.model.TransitionType
import com.example.data.templates.FramePreset
import com.example.data.templates.IconPackTemplate
import com.example.data.templates.ProjectTemplates
import com.example.data.templates.UiIconCatalog
import com.example.data.templates.UiKitComponentTemplate
import com.example.ui.theme.AvailableDesignFonts
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.AlignAction
import com.example.ui.viewmodel.DockTab
import com.example.ui.viewmodel.EditorToolMode
import com.example.ui.viewmodel.EditorUiData
import com.example.ui.viewmodel.EditorViewModel

private enum class StyleToolPanel {
    COLOR,
    FONT,
    SIZE,
    STROKE,
    SHADOW,
    RADIUS,
    OPACITY,
    ROTATION,
    TILT_3D,
    PROTOTYPE,
}

private val studioPalette = listOf(
    0xFF2DD4BFL, 0xFF0EA5E9L, 0xFF818CF8L, 0xFFF472B6L,
    0xFFFBBF24L, 0xFF34D399L, 0xFFF87171L, 0xFFFFFFFFL,
    0xFF0F172AL, 0xFF334155L, 0xFF94A3B8L, 0xFF7C3AEDL,
)

@Composable
fun PixelLabBottomDock(
    state: EditorUiData,
    styleTokens: List<StyleToken>,
    onSelectTab: (DockTab) -> Unit,
    onAddText: () -> Unit,
    onAddShape: (ShapeKind) -> Unit,
    onStartPenTool: () -> Unit,
    onPickImage: () -> Unit,
    onAddUiKit: (UiKitComponentTemplate) -> Unit,
    onAddFrame: (FramePreset) -> Unit,
    onInsertIcon: (String, IconStyleVariant, BadgeShape, Long, Long) -> Unit,
    onInsertIconPack: (IconPackTemplate) -> Unit,
    onSelectFrame: (String) -> Unit,
    onSelectNode: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onMoveOrder: (String, Boolean) -> Unit,
    onDuplicateSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onAlign: (AlignAction) -> Unit,
    onUpdateNode: (Boolean, (DesignNode) -> DesignNode) -> Unit,
    onApplyStyleToken: (StyleToken) -> Unit,
    onLinkPrototype: (String, TransitionType) -> Unit,
    onUpdateFrame: ((DesignFrame) -> DesignFrame) -> Unit,
    onToggleGrid: () -> Unit,
    onToggleSnap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeStylePanel by remember { mutableStateOf(StyleToolPanel.COLOR) }
    var showEditTextDialog by remember { mutableStateOf(false) }
    var showInspectDialog by remember { mutableStateOf(false) }

    Surface(
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Contextual Panel Content per DockTab
            when (state.activeTab) {
                DockTab.ADD -> AddTabContent(
                    onAddText = onAddText,
                    onAddShape = onAddShape,
                    onStartPenTool = onStartPenTool,
                    onPickImage = onPickImage,
                    onAddUiKit = onAddUiKit,
                    onAddFrame = onAddFrame,
                )

                DockTab.LAYERS -> LayerPanelContent(
                    frames = state.frames,
                    nodes = state.nodes,
                    selectedFrameId = state.selectedFrame?.id,
                    selectedNodeId = state.selectedNodeId,
                    onSelectFrame = onSelectFrame,
                    onSelectNode = onSelectNode,
                    onToggleVisibility = onToggleVisibility,
                    onToggleLock = onToggleLock,
                    onMoveOrder = onMoveOrder,
                    onDuplicateSelected = onDuplicateSelected,
                    onDeleteSelected = onDeleteSelected,
                    onAlign = onAlign,
                )

                DockTab.STYLE -> StyleTabContent(
                    selectedNode = state.selectedNode,
                    frames = state.frames,
                    styleTokens = styleTokens,
                    activePanel = activeStylePanel,
                    onSelectPanel = { activeStylePanel = it },
                    onOpenTextEdit = { showEditTextDialog = true },
                    onOpenInspect = { showInspectDialog = true },
                    onUpdateNode = onUpdateNode,
                    onApplyStyleToken = onApplyStyleToken,
                    onLinkPrototype = onLinkPrototype,
                )

                DockTab.ICONS -> UiIconStudioPanel(
                    onInsertIcon = onInsertIcon,
                    onInsertIconPack = onInsertIconPack,
                )

                DockTab.CANVAS -> CanvasTabContent(
                    state = state,
                    onUpdateFrame = onUpdateFrame,
                    onToggleGrid = onToggleGrid,
                    onToggleSnap = onToggleSnap,
                    onAddFrame = onAddFrame,
                )
            }

            // Bottom 5-Tab Bar (Classic PixelLab Navigation Strip)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioBg)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DockTabItem(
                    icon = Icons.Filled.AddCircle,
                    label = DockTab.ADD.label,
                    selected = state.activeTab == DockTab.ADD,
                    tag = "tab_add",
                ) { onSelectTab(DockTab.ADD) }

                DockTabItem(
                    icon = Icons.Filled.Layers,
                    label = DockTab.LAYERS.label,
                    selected = state.activeTab == DockTab.LAYERS,
                    tag = "tab_layers",
                ) { onSelectTab(DockTab.LAYERS) }

                DockTabItem(
                    icon = Icons.Filled.AutoFixHigh,
                    label = DockTab.STYLE.label,
                    selected = state.activeTab == DockTab.STYLE,
                    tag = "tab_style",
                ) { onSelectTab(DockTab.STYLE) }

                DockTabItem(
                    icon = Icons.Filled.Star,
                    label = DockTab.ICONS.label,
                    selected = state.activeTab == DockTab.ICONS,
                    tag = "tab_icons",
                ) { onSelectTab(DockTab.ICONS) }

                DockTabItem(
                    icon = Icons.Filled.CropFree,
                    label = DockTab.CANVAS.label,
                    selected = state.activeTab == DockTab.CANVAS,
                    tag = "tab_canvas",
                ) { onSelectTab(DockTab.CANVAS) }
            }
        }
    }

    val selNode = state.selectedNode
    if (showEditTextDialog && selNode != null) {
        var textValue by remember(selNode.id) { mutableStateOf(selNode.text) }
        AlertDialog(
            onDismissRequest = { showEditTextDialog = false },
            title = { Text("Ubah Teks") },
            text = {
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    label = { Text("Isi Teks") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateNode(true) { it.copy(text = textValue, name = textValue.take(24).ifBlank { "Teks" }) }
                    showEditTextDialog = false
                }) { Text("Terapkan") }
            },
            dismissButton = {
                TextButton(onClick = { showEditTextDialog = false }) { Text("Batal") }
            },
        )
    }

    if (showInspectDialog && selNode != null) {
        val code = remember(selNode) { ExportHelper.generateComposeInspectCode(selNode) }
        AlertDialog(
            onDismissRequest = { showInspectDialog = false },
            title = { Text("Figma Dev Inspect (Compose)") },
            text = {
                Surface(
                    color = StudioBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                ) {
                    Text(
                        text = code,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyanAccent,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showInspectDialog = false }) { Text("Tutup") }
            },
        )
    }
}

@Composable
private fun DockTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val tint = if (selected) CyanAccent else TextSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CyanAccent.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(tag),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

@Composable
private fun AddTabContent(
    onAddText: () -> Unit,
    onAddShape: (ShapeKind) -> Unit,
    onStartPenTool: () -> Unit,
    onPickImage: () -> Unit,
    onAddUiKit: (UiKitComponentTemplate) -> Unit,
    onAddFrame: (FramePreset) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { QuickActionChip(Icons.Filled.TextFields, "Teks Baru", CyanAccent, onAddText) }
            item { QuickActionChip(Icons.Filled.Create, "Pen Vektor", VioletAccent, onStartPenTool) }
            item { QuickActionChip(Icons.Filled.Image, "Foto Galeri", CoralAccent, onPickImage) }
            item {
                QuickActionChip(Icons.Filled.CropFree, "Frame Baru", CyanAccent) {
                    onAddFrame(ProjectTemplates.framePresets.first())
                }
            }
        }

        Text(
            text = "Bentuk Vektor & UI Kit",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(ShapeKind.entries) { kind ->
                Surface(
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.clickable { onAddShape(kind) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.ShapeLine, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                        Text(kind.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(UiIconCatalog.uiKitComponents, key = { it.id }) { comp ->
                Surface(
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.clickable { onAddUiKit(comp) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Widgets, contentDescription = null, tint = VioletAccent, modifier = Modifier.size(16.dp))
                        Column {
                            Text(comp.title, style = MaterialTheme.typography.labelMedium)
                            Text(comp.subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StyleTabContent(
    selectedNode: DesignNode?,
    frames: List<DesignFrame>,
    styleTokens: List<StyleToken>,
    activePanel: StyleToolPanel,
    onSelectPanel: (StyleToolPanel) -> Unit,
    onOpenTextEdit: () -> Unit,
    onOpenInspect: () -> Unit,
    onUpdateNode: (Boolean, (DesignNode) -> DesignNode) -> Unit,
    onApplyStyleToken: (StyleToken) -> Unit,
    onLinkPrototype: (String, TransitionType) -> Unit,
) {
    if (selectedNode == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Ketuk elemen di kanvas untuk mengedit gaya ala PixelLab & Figma.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Horizontal PixelLab-style Icon Action Carousel
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (selectedNode.type == LayerType.TEXT) {
                item {
                    QuickActionChip(Icons.Filled.Edit, "Edit Teks", CyanAccent, onOpenTextEdit)
                }
                item {
                    StyleChip(Icons.Filled.FontDownload, "Font", activePanel == StyleToolPanel.FONT) {
                        onSelectPanel(StyleToolPanel.FONT)
                    }
                }
                item {
                    StyleChip(Icons.Filled.FormatSize, "Ukuran", activePanel == StyleToolPanel.SIZE) {
                        onSelectPanel(StyleToolPanel.SIZE)
                    }
                }
            }
            item {
                StyleChip(Icons.Filled.ColorLens, "Warna", activePanel == StyleToolPanel.COLOR) {
                    onSelectPanel(StyleToolPanel.COLOR)
                }
            }
            item {
                StyleChip(Icons.Filled.RoundedCorner, "Sudut", activePanel == StyleToolPanel.RADIUS) {
                    onSelectPanel(StyleToolPanel.RADIUS)
                }
            }
            item {
                StyleChip(Icons.Filled.BorderColor, "Stroke", activePanel == StyleToolPanel.STROKE) {
                    onSelectPanel(StyleToolPanel.STROKE)
                }
            }
            item {
                StyleChip(Icons.Filled.AutoFixHigh, "Shadow", activePanel == StyleToolPanel.SHADOW) {
                    onSelectPanel(StyleToolPanel.SHADOW)
                }
            }
            item {
                StyleChip(Icons.Filled.Flip, "3D Tilt", activePanel == StyleToolPanel.TILT_3D) {
                    onSelectPanel(StyleToolPanel.TILT_3D)
                }
            }
            item {
                StyleChip(Icons.Filled.Opacity, "Opasitas", activePanel == StyleToolPanel.OPACITY) {
                    onSelectPanel(StyleToolPanel.OPACITY)
                }
            }
            item {
                StyleChip(Icons.Filled.RotateRight, "Putar", activePanel == StyleToolPanel.ROTATION) {
                    onSelectPanel(StyleToolPanel.ROTATION)
                }
            }
            item {
                StyleChip(Icons.Filled.TouchApp, "Prototipe", activePanel == StyleToolPanel.PROTOTYPE) {
                    onSelectPanel(StyleToolPanel.PROTOTYPE)
                }
            }
            item {
                QuickActionChip(Icons.Filled.Code, "Inspect", VioletAccent, onOpenInspect)
            }
        }

        // Active Control Strip
        Surface(
            color = StudioSurfaceElevated,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when (activePanel) {
                    StyleToolPanel.COLOR -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Warna & Gradien", style = MaterialTheme.typography.labelMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Gradien", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Spacer(Modifier.width(6.dp))
                                Switch(
                                    checked = selectedNode.useGradient,
                                    onCheckedChange = { grad -> onUpdateNode(true) { it.copy(useGradient = grad) } },
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(studioPalette) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selectedNode.fillColor == hex) 2.5.dp else 1.dp,
                                            color = if (selectedNode.fillColor == hex) CyanAccent else StudioBorder,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            onUpdateNode(true) { it.copy(fillColor = hex) }
                                        }
                                )
                            }
                            items(styleTokens, key = { it.id }) { token ->
                                val c1 = EditorViewModel.parseHexColor(token.primaryHex)?.let { Color(it) } ?: CyanAccent
                                val c2 = token.secondaryHex?.let { EditorViewModel.parseHexColor(it) }?.let { Color(it) } ?: c1
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, CyanAccent),
                                    modifier = Modifier.clickable { onApplyStyleToken(token) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(listOf(c1, c2)))
                                        )
                                        Text(token.name, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    StyleToolPanel.FONT -> {
                        Text("Tipografi Font", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AvailableDesignFonts, key = { it.key }) { f ->
                                val active = f.key == selectedNode.fontFamily
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) CyanAccent.copy(alpha = 0.2f) else StudioSurface,
                                    border = BorderStroke(1.dp, if (active) CyanAccent else StudioBorder),
                                    modifier = Modifier.clickable {
                                        onUpdateNode(true) { it.copy(fontFamily = f.key) }
                                    },
                                ) {
                                    Text(
                                        text = f.label,
                                        fontFamily = f.fontFamily,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    StyleToolPanel.SIZE -> {
                        SliderRow(
                            label = "Ukuran Teks (${selectedNode.fontSize.toInt()} sp)",
                            value = selectedNode.fontSize,
                            range = 10f..72f,
                        ) { v -> onUpdateNode(false) { it.copy(fontSize = v) } }
                    }

                    StyleToolPanel.RADIUS -> {
                        SliderRow(
                            label = "Radius Sudut (${selectedNode.cornerRadius.toInt()} dp)",
                            value = selectedNode.cornerRadius,
                            range = 0f..64f,
                        ) { v -> onUpdateNode(false) { it.copy(cornerRadius = v) } }
                    }

                    StyleToolPanel.STROKE -> {
                        SliderRow(
                            label = "Garis Tepi (${selectedNode.strokeWidth.toInt()} dp)",
                            value = selectedNode.strokeWidth,
                            range = 0f..14f,
                        ) { v -> onUpdateNode(false) { it.copy(strokeWidth = v) } }
                    }

                    StyleToolPanel.SHADOW -> {
                        SliderRow(
                            label = "Bayangan / Glow (${selectedNode.shadowBlur.toInt()} dp)",
                            value = selectedNode.shadowBlur,
                            range = 0f..36f,
                        ) { v -> onUpdateNode(false) { it.copy(shadowBlur = v) } }
                    }

                    StyleToolPanel.OPACITY -> {
                        SliderRow(
                            label = "Opasitas (${(selectedNode.opacity * 100).toInt()}%)",
                            value = selectedNode.opacity,
                            range = 0.1f..1f,
                        ) { v -> onUpdateNode(false) { it.copy(opacity = v) } }
                    }

                    StyleToolPanel.ROTATION -> {
                        SliderRow(
                            label = "Rotasi (${selectedNode.rotation.toInt()}°)",
                            value = selectedNode.rotation,
                            range = -180f..180f,
                        ) { v -> onUpdateNode(false) { it.copy(rotation = v) } }
                    }

                    StyleToolPanel.TILT_3D -> {
                        SliderRow(
                            label = "3D Tilt X (${selectedNode.tiltX.toInt()}°)",
                            value = selectedNode.tiltX,
                            range = -45f..45f,
                        ) { v -> onUpdateNode(false) { it.copy(tiltX = v) } }
                        SliderRow(
                            label = "3D Tilt Y (${selectedNode.tiltY.toInt()}°)",
                            value = selectedNode.tiltY,
                            range = -45f..45f,
                        ) { v -> onUpdateNode(false) { it.copy(tiltY = v) } }
                    }

                    StyleToolPanel.PROTOTYPE -> {
                        Text("Tautan Interaksi Prototipe", style = MaterialTheme.typography.labelMedium, color = CoralAccent)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                val noneActive = selectedNode.targetFrameId.isBlank()
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (noneActive) CyanAccent.copy(alpha = 0.2f) else StudioSurface,
                                    border = BorderStroke(1.dp, if (noneActive) CyanAccent else StudioBorder),
                                    modifier = Modifier.clickable { onLinkPrototype("", TransitionType.INSTANT) },
                                ) {
                                    Text("Tanpa Tautan", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
                                }
                            }
                            items(frames.filter { it.id != selectedNode.frameId }, key = { it.id }) { targetFrame ->
                                val active = selectedNode.targetFrameId == targetFrame.id
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) CoralAccent.copy(alpha = 0.2f) else StudioSurface,
                                    border = BorderStroke(1.dp, if (active) CoralAccent else StudioBorder),
                                    modifier = Modifier.clickable {
                                        onLinkPrototype(targetFrame.id, TransitionType.SLIDE_LEFT)
                                    },
                                ) {
                                    Text("→ ${targetFrame.name}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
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
private fun CanvasTabContent(
    state: EditorUiData,
    onUpdateFrame: ((DesignFrame) -> DesignFrame) -> Unit,
    onToggleGrid: () -> Unit,
    onToggleSnap: () -> Unit,
    onAddFrame: (FramePreset) -> Unit,
) {
    val activeFrame = state.selectedFrame ?: return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.GridOn, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                Text("Grid Kanvas", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = state.showGrid, onCheckedChange = { onToggleGrid() })
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Smart Snap", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = state.snapEnabled, onCheckedChange = { onToggleSnap() })
            }
        }

        // Auto-Layout Figma Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.ViewColumn, contentDescription = null, tint = VioletAccent, modifier = Modifier.size(18.dp))
            Text("Auto-Layout:", style = MaterialTheme.typography.labelMedium)
            FrameLayoutMode.entries.forEach { mode ->
                val active = activeFrame.layoutMode == mode
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) VioletAccent.copy(alpha = 0.2f) else StudioSurfaceElevated,
                    border = BorderStroke(1.dp, if (active) VioletAccent else StudioBorder),
                    modifier = Modifier.clickable {
                        onUpdateFrame { it.copy(layoutMode = mode) }
                    },
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Frame Background Color
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(studioPalette) { hex ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (activeFrame.backgroundColor == hex) 2.5.dp else 1.dp,
                            color = if (activeFrame.backgroundColor == hex) CyanAccent else StudioBorder,
                            shape = CircleShape,
                        )
                        .clickable { onUpdateFrame { it.copy(backgroundColor = hex, useGradient = false) } }
                )
            }
        }

        // Add Frame Presets
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ProjectTemplates.framePresets) { preset ->
                OutlinedButton(
                    onClick = { onAddFrame(preset) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("+ ${preset.label}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(17.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun StyleChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CyanAccent.copy(alpha = 0.2f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) CyanAccent else StudioBorder),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) CyanAccent else TextSecondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) CyanAccent else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
        )
    }
}
