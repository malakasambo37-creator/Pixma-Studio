package com.example.ui.viewmodel

import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BadgeShape
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.DesignProject
import com.example.data.model.FrameLayoutMode
import com.example.data.model.IconStyleVariant
import com.example.data.model.LayerType
import com.example.data.model.ProjectCategory
import com.example.data.model.ShapeKind
import com.example.data.model.StyleToken
import com.example.data.model.TransitionType
import com.example.data.model.UiState
import com.example.data.model.VectorPoint
import com.example.data.repository.StudioRepository
import com.example.data.templates.FramePreset
import com.example.data.templates.IconPackTemplate
import com.example.data.templates.UiIconCatalog
import com.example.data.templates.UiKitComponentTemplate
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs

enum class DockTab(val label: String) {
    ADD("Tambah"),
    LAYERS("Layer"),
    STYLE("Gaya"),
    ICONS("Ikon UI"),
    CANVAS("Kanvas"),
}

enum class EditorToolMode(val label: String) {
    SELECT("Pilih"),
    PAN("Geser"),
    PEN("Pen Vektor"),
    PROTOTYPE("Prototipe"),
}

enum class AlignAction {
    LEFT, CENTER_H, RIGHT, TOP, CENTER_V, BOTTOM
}

data class CanvasSnapshot(
    val frames: List<DesignFrame>,
    val nodes: List<DesignNode>,
)

data class SnapGuide(
    val isVertical: Boolean,
    val position: Float,
)

data class EditorUiData(
    val title: String = "Desain Baru",
    val category: ProjectCategory = ProjectCategory.UI_UX,
    val canvasPreset: String = "Mobile 360×640",
    val frames: List<DesignFrame> = emptyList(),
    val nodes: List<DesignNode> = emptyList(),
    val selectedFrameId: String? = null,
    val selectedNodeId: String? = null,
    val activeTab: DockTab = DockTab.ADD,
    val toolMode: EditorToolMode = EditorToolMode.SELECT,
    val showGrid: Boolean = true,
    val snapEnabled: Boolean = true,
    val zoom: Float = 0.85f,
    val panOffset: Offset = Offset.Zero,
    val penDraftPoints: List<Offset> = emptyList(),
    val snapGuides: List<SnapGuide> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val isSaving: Boolean = false,
    val lastSavedLabel: String = "Tersimpan",
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
) {
    val selectedFrame: DesignFrame?
        get() = frames.firstOrNull { it.id == selectedFrameId } ?: frames.firstOrNull()

    val selectedNode: DesignNode?
        get() = nodes.firstOrNull { it.id == selectedNodeId }
}

class EditorViewModel(
    private val repository: StudioRepository,
    private val currentUserId: String,
    private val projectId: String,
) : ViewModel() {

    private val _loadState = MutableStateFlow<UiState<Unit>>(UiState.Loading)
    val loadState: StateFlow<UiState<Unit>> = _loadState.asStateFlow()

    private val _editorData = MutableStateFlow(EditorUiData())
    val editorData: StateFlow<EditorUiData> = _editorData.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val styleTokens: StateFlow<List<StyleToken>> = repository.observeStyleTokens(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing style tokens in editor", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList(),
        )

    private val undoStack = ArrayDeque<CanvasSnapshot>()
    private val redoStack = ArrayDeque<CanvasSnapshot>()
    private var loadedOnce = false

    init {
        loadProject()
    }

    fun loadProject() {
        viewModelScope.launch {
            _loadState.value = UiState.Loading
            try {
                val project: DesignProject? = repository.observeProject(currentUserId, projectId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        throw (firestoreError ?: error)
                    }
                    .firstOrNull()

                if (project == null) {
                    _loadState.value = UiState.Error("Proyek tidak ditemukan.")
                } else {
                    val frames = project.parsedFrames().ifEmpty {
                        listOf(DesignFrame(id = "frame_1", name = "Frame 1"))
                    }
                    val nodes = project.parsedNodes()
                    if (!loadedOnce) {
                        loadedOnce = true
                        _editorData.value = EditorUiData(
                            title = project.title,
                            category = ProjectCategory.fromLabel(project.category),
                            canvasPreset = project.canvasPreset,
                            frames = frames,
                            nodes = nodes,
                            selectedFrameId = frames.firstOrNull()?.id,
                            selectedNodeId = nodes.lastOrNull()?.id,
                            showGrid = project.showGrid,
                            snapEnabled = project.snapEnabled,
                        )
                    }
                    _loadState.value = UiState.Success(Unit)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _loadState.value = UiState.Error(e.message ?: "Gagal membuka proyek")
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun pushUndoSnapshot() {
        val current = _editorData.value
        undoStack.addLast(CanvasSnapshot(current.frames, current.nodes))
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun updateCanvasState(
        recordUndo: Boolean = true,
        transform: (EditorUiData) -> EditorUiData,
    ) {
        if (recordUndo) pushUndoSnapshot()
        val updated = transform(_editorData.value)
        _editorData.value = updated.copy(
            hasUnsavedChanges = true,
            lastSavedLabel = "Belum disimpan",
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
        )
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        val current = _editorData.value
        redoStack.addLast(CanvasSnapshot(current.frames, current.nodes))
        _editorData.value = current.copy(
            frames = prev.frames,
            nodes = prev.nodes,
            selectedNodeId = current.selectedNodeId?.takeIf { id -> prev.nodes.any { it.id == id } },
            selectedFrameId = current.selectedFrameId?.takeIf { id -> prev.frames.any { it.id == id } }
                ?: prev.frames.firstOrNull()?.id,
            hasUnsavedChanges = true,
            lastSavedLabel = "Belum disimpan",
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
        )
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        val current = _editorData.value
        undoStack.addLast(CanvasSnapshot(current.frames, current.nodes))
        _editorData.value = current.copy(
            frames = next.frames,
            nodes = next.nodes,
            hasUnsavedChanges = true,
            lastSavedLabel = "Belum disimpan",
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
        )
    }

    fun setActiveTab(tab: DockTab) {
        _editorData.value = _editorData.value.copy(activeTab = tab)
    }

    fun setToolMode(mode: EditorToolMode) {
        _editorData.value = _editorData.value.copy(
            toolMode = mode,
            penDraftPoints = if (mode != EditorToolMode.PEN) emptyList() else _editorData.value.penDraftPoints,
        )
    }

    fun setZoomAndPan(zoom: Float, panOffset: Offset) {
        _editorData.value = _editorData.value.copy(
            zoom = zoom.coerceIn(0.3f, 3.0f),
            panOffset = panOffset,
        )
    }

    fun resetViewport() {
        _editorData.value = _editorData.value.copy(zoom = 0.85f, panOffset = Offset.Zero)
    }

    fun toggleGrid() {
        updateCanvasState(recordUndo = false) { it.copy(showGrid = !it.showGrid) }
    }

    fun toggleSnap() {
        updateCanvasState(recordUndo = false) { it.copy(snapEnabled = !it.snapEnabled) }
    }

    fun renameProjectTitle(newTitle: String) {
        val safe = newTitle.trim().ifBlank { "Desain Baru" }.take(80)
        updateCanvasState(recordUndo = false) { it.copy(title = safe) }
        saveProject()
    }

    fun selectFrame(frameId: String) {
        _editorData.value = _editorData.value.copy(selectedFrameId = frameId, selectedNodeId = null)
    }

    fun selectNode(nodeId: String?) {
        val node = _editorData.value.nodes.firstOrNull { it.id == nodeId }
        _editorData.value = _editorData.value.copy(
            selectedNodeId = nodeId,
            selectedFrameId = node?.frameId ?: _editorData.value.selectedFrameId,
            activeTab = if (node != null && _editorData.value.activeTab == DockTab.ADD) DockTab.STYLE else _editorData.value.activeTab,
        )
    }

    fun addFrame(preset: FramePreset) {
        val state = _editorData.value
        if (state.frames.size >= 20) {
            _toastMessage.value = "Maksimal 20 frame per proyek"
            return
        }
        val rightMostX = state.frames.maxOfOrNull { it.x + it.width } ?: 0f
        val newFrame = DesignFrame(
            id = "frame_${UUID.randomUUID().toString().take(8)}",
            name = "${preset.label.substringBefore(" ")} ${state.frames.size + 1}",
            x = if (state.frames.isEmpty()) 40f else rightMostX + 48f,
            y = 40f,
            width = preset.width,
            height = preset.height,
            cornerRadius = preset.cornerRadius,
        )
        updateCanvasState {
            it.copy(
                frames = it.frames + newFrame,
                selectedFrameId = newFrame.id,
                selectedNodeId = null,
            )
        }
    }

    fun updateSelectedFrame(transform: (DesignFrame) -> DesignFrame) {
        val targetId = _editorData.value.selectedFrame?.id ?: return
        updateCanvasState { state ->
            val updatedFrames = state.frames.map { if (it.id == targetId) transform(it) else it }
            val updatedFrame = updatedFrames.first { it.id == targetId }
            val reflowedNodes = applyAutoLayoutIfEnabled(updatedFrame, state.nodes)
            state.copy(frames = updatedFrames, nodes = reflowedNodes)
        }
    }

    fun addTextLayer(initialText: String = "Teks Studio") {
        val frame = _editorData.value.selectedFrame ?: return
        if (_editorData.value.nodes.size >= 150) {
            _toastMessage.value = "Batas 150 layer tercapai"
            return
        }
        val nextZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val node = DesignNode(
            id = "txt_${UUID.randomUUID().toString().take(8)}",
            frameId = frame.id,
            type = LayerType.TEXT,
            name = initialText.take(24),
            x = (frame.width - 220f).coerceAtLeast(20f) / 2f,
            y = (frame.height - 60f).coerceAtLeast(20f) / 2f,
            width = 220f,
            height = 56f,
            zIndex = nextZ,
            fillColor = 0xFF0F172AL,
            text = initialText,
            fontFamily = "space_grotesk",
            fontSize = 26f,
            fontWeight = 700,
        )
        insertNode(node)
    }

    fun addShapeLayer(kind: ShapeKind) {
        val frame = _editorData.value.selectedFrame ?: return
        if (_editorData.value.nodes.size >= 150) {
            _toastMessage.value = "Batas 150 layer tercapai"
            return
        }
        val nextZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val w = if (kind == ShapeKind.LINE || kind == ShapeKind.ARROW) 200f else 140f
        val h = if (kind == ShapeKind.LINE) 24f else if (kind == ShapeKind.ARROW) 44f else 140f
        val node = DesignNode(
            id = "shp_${UUID.randomUUID().toString().take(8)}",
            frameId = frame.id,
            type = LayerType.SHAPE,
            name = kind.label,
            x = (frame.width - w).coerceAtLeast(20f) / 2f,
            y = (frame.height - h).coerceAtLeast(20f) / 2f,
            width = w,
            height = h,
            zIndex = nextZ,
            fillColor = 0xFF2DD4BFL,
            fillGradientEnd = 0xFF818CF8L,
            useGradient = kind == ShapeKind.ROUNDED_RECT || kind == ShapeKind.PILL,
            cornerRadius = if (kind == ShapeKind.PILL) 999f else if (kind == ShapeKind.RECTANGLE) 0f else 22f,
            shapeKind = kind,
        )
        insertNode(node)
    }

    fun addUiIconLayer(
        iconId: String,
        style: IconStyleVariant,
        badgeShape: BadgeShape,
        primaryColor: Long = 0xFF2DD4BFL,
        gradientEnd: Long = 0xFF818CF8L,
    ) {
        val frame = _editorData.value.selectedFrame ?: return
        if (_editorData.value.nodes.size >= 150) {
            _toastMessage.value = "Batas 150 layer tercapai"
            return
        }
        val def = UiIconCatalog.findIcon(iconId)
        val nextZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val node = DesignNode(
            id = "icn_${UUID.randomUUID().toString().take(8)}",
            frameId = frame.id,
            type = LayerType.ICON,
            name = "Ikon ${def.label}",
            x = (frame.width - 76f).coerceAtLeast(20f) / 2f,
            y = (frame.height - 76f).coerceAtLeast(20f) / 2f,
            width = 76f,
            height = 76f,
            zIndex = nextZ,
            fillColor = primaryColor,
            fillGradientEnd = gradientEnd,
            useGradient = style == IconStyleVariant.SQUIRCLE_BADGE || style == IconStyleVariant.GLASS_TILE,
            iconName = def.id,
            iconStyle = style,
            badgeShape = badgeShape,
            shadowBlur = if (badgeShape != BadgeShape.NONE) 12f else 0f,
        )
        insertNode(node)
    }

    fun addIconPackTemplate(pack: IconPackTemplate) {
        val frame = _editorData.value.selectedFrame ?: return
        val remaining = 150 - _editorData.value.nodes.size
        if (remaining < pack.iconIds.size) {
            _toastMessage.value = "Sisa kapasitas layer tidak cukup untuk paket ini"
            return
        }
        val baseZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val newNodes = pack.iconIds.mapIndexed { idx, iconId ->
            val col = idx % 3
            val row = idx / 3
            val def = UiIconCatalog.findIcon(iconId)
            DesignNode(
                id = "pk_${UUID.randomUUID().toString().take(8)}",
                frameId = frame.id,
                type = LayerType.ICON,
                name = "${def.label} (${pack.title})",
                x = 32f + col * 104f,
                y = 80f + row * 108f,
                width = 80f,
                height = 80f,
                zIndex = baseZ + idx,
                fillColor = pack.primaryColor,
                fillGradientEnd = pack.gradientEnd,
                useGradient = true,
                iconName = iconId,
                iconStyle = pack.style,
                badgeShape = pack.badgeShape,
                shadowBlur = 10f,
            )
        }
        updateCanvasState { state ->
            state.copy(
                nodes = state.nodes + newNodes,
                selectedNodeId = newNodes.firstOrNull()?.id,
                activeTab = DockTab.STYLE,
            )
        }
        _toastMessage.value = "${pack.title} ditambahkan ke kanvas"
    }

    fun addUiKitComponent(template: UiKitComponentTemplate) {
        val frame = _editorData.value.selectedFrame ?: return
        val baseZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val created = template.buildNodes(frame.id, baseZ)
        if (_editorData.value.nodes.size + created.size > 150) {
            _toastMessage.value = "Batas 150 layer tercapai"
            return
        }
        updateCanvasState { state ->
            state.copy(
                nodes = state.nodes + created,
                selectedNodeId = created.firstOrNull()?.id,
                activeTab = DockTab.STYLE,
            )
        }
        _toastMessage.value = "${template.title} ditambahkan"
    }

    fun addImageLayer(persistedFilePath: String) {
        val frame = _editorData.value.selectedFrame ?: return
        if (_editorData.value.nodes.size >= 150) {
            _toastMessage.value = "Batas 150 layer tercapai"
            return
        }
        val nextZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val node = DesignNode(
            id = "img_${UUID.randomUUID().toString().take(8)}",
            frameId = frame.id,
            type = LayerType.IMAGE,
            name = "Gambar Galeri",
            x = 32f,
            y = 80f,
            width = (frame.width - 64f).coerceAtLeast(120f),
            height = 200f,
            zIndex = nextZ,
            cornerRadius = 18f,
            imageUri = persistedFilePath,
        )
        insertNode(node)
    }

    fun addPenPoint(worldPoint: Offset) {
        val frame = _editorData.value.selectedFrame ?: return
        val localPoint = Offset(worldPoint.x - frame.x, worldPoint.y - frame.y)
        _editorData.value = _editorData.value.copy(
            penDraftPoints = _editorData.value.penDraftPoints + localPoint
        )
    }

    fun commitPenPath(closed: Boolean = false) {
        val frame = _editorData.value.selectedFrame ?: return
        val pts = _editorData.value.penDraftPoints
        if (pts.size < 2) {
            _editorData.value = _editorData.value.copy(
                penDraftPoints = emptyList(),
                toolMode = EditorToolMode.SELECT,
            )
            return
        }
        val minX = pts.minOf { it.x }
        val minY = pts.minOf { it.y }
        val maxX = pts.maxOf { it.x }
        val maxY = pts.maxOf { it.y }
        val w = (maxX - minX).coerceAtLeast(36f)
        val h = (maxY - minY).coerceAtLeast(36f)
        val normalized = pts.map { pt ->
            VectorPoint(
                x = ((pt.x - minX) / w).coerceIn(0f, 1f),
                y = ((pt.y - minY) / h).coerceIn(0f, 1f),
                isCurved = closed,
            )
        }
        val nextZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val node = DesignNode(
            id = "vec_${UUID.randomUUID().toString().take(8)}",
            frameId = frame.id,
            type = LayerType.VECTOR_PATH,
            name = "Path Vektor",
            x = minX,
            y = minY,
            width = w,
            height = h,
            zIndex = nextZ,
            fillColor = if (closed) 0xFF818CF8L else 0x00000000L,
            strokeColor = 0xFF2DD4BFL,
            strokeWidth = 5f,
            pathPoints = normalized,
        )
        updateCanvasState { state ->
            state.copy(
                nodes = state.nodes + node,
                selectedNodeId = node.id,
                penDraftPoints = emptyList(),
                toolMode = EditorToolMode.SELECT,
                activeTab = DockTab.STYLE,
            )
        }
    }

    fun clearPenDraft() {
        _editorData.value = _editorData.value.copy(
            penDraftPoints = emptyList(),
            toolMode = EditorToolMode.SELECT,
        )
    }

    private fun insertNode(node: DesignNode) {
        updateCanvasState { state ->
            val updatedNodes = state.nodes + node
            val frame = state.frames.firstOrNull { it.id == node.frameId }
            val finalNodes = if (frame != null) applyAutoLayoutIfEnabled(frame, updatedNodes) else updatedNodes
            state.copy(
                nodes = finalNodes,
                selectedNodeId = node.id,
                activeTab = DockTab.STYLE,
            )
        }
    }

    fun beginNodeTransformGesture() {
        pushUndoSnapshot()
    }

    fun dragSelectedNodeLive(dx: Float, dy: Float) {
        val state = _editorData.value
        val node = state.selectedNode ?: return
        if (node.locked) return
        val frame = state.frames.firstOrNull { it.id == node.frameId } ?: return

        var newX = node.x + dx
        var newY = node.y + dy
        val guides = mutableListOf<SnapGuide>()

        if (state.snapEnabled) {
            val threshold = 8f
            val frameCenterX = frame.width / 2f
            val frameCenterY = frame.height / 2f
            val nodeCenterX = newX + node.width / 2f
            val nodeCenterY = newY + node.height / 2f

            if (abs(nodeCenterX - frameCenterX) < threshold) {
                newX = frameCenterX - node.width / 2f
                guides.add(SnapGuide(isVertical = true, position = frame.x + frameCenterX))
            } else if (abs(newX) < threshold) {
                newX = 0f
                guides.add(SnapGuide(isVertical = true, position = frame.x))
            } else if (abs((newX + node.width) - frame.width) < threshold) {
                newX = frame.width - node.width
                guides.add(SnapGuide(isVertical = true, position = frame.x + frame.width))
            }

            if (abs(nodeCenterY - frameCenterY) < threshold) {
                newY = frameCenterY - node.height / 2f
                guides.add(SnapGuide(isVertical = false, position = frame.y + frameCenterY))
            } else if (abs(newY) < threshold) {
                newY = 0f
                guides.add(SnapGuide(isVertical = false, position = frame.y))
            } else if (abs((newY + node.height) - frame.height) < threshold) {
                newY = frame.height - node.height
                guides.add(SnapGuide(isVertical = false, position = frame.y + frame.height))
            }
        }

        _editorData.value = state.copy(
            nodes = state.nodes.map {
                if (it.id == node.id) it.copy(x = newX, y = newY) else it
            },
            snapGuides = guides,
            hasUnsavedChanges = true,
            lastSavedLabel = "Belum disimpan",
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
        )
    }

    fun endNodeTransformGesture() {
        _editorData.value = _editorData.value.copy(snapGuides = emptyList())
    }

    fun resizeSelectedNodeLive(dw: Float, dh: Float, dx: Float = 0f, dy: Float = 0f) {
        val state = _editorData.value
        val node = state.selectedNode ?: return
        if (node.locked) return
        val newW = (node.width + dw).coerceIn(20f, 1200f)
        val newH = (node.height + dh).coerceIn(20f, 1200f)
        _editorData.value = state.copy(
            nodes = state.nodes.map {
                if (it.id == node.id) it.copy(x = node.x + dx, y = node.y + dy, width = newW, height = newH)
                else it
            },
            hasUnsavedChanges = true,
            lastSavedLabel = "Belum disimpan",
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
        )
    }

    fun updateSelectedNode(recordUndo: Boolean = true, transform: (DesignNode) -> DesignNode) {
        val targetId = _editorData.value.selectedNodeId ?: return
        updateCanvasState(recordUndo = recordUndo) { state ->
            state.copy(
                nodes = state.nodes.map { if (it.id == targetId) transform(it) else it }
            )
        }
    }

    fun applyStyleTokenToSelected(token: StyleToken) {
        val primary = parseHexColor(token.primaryHex) ?: return
        val secondary = token.secondaryHex?.let { parseHexColor(it) } ?: primary
        updateSelectedNode { node ->
            node.copy(
                fillColor = primary,
                fillGradientEnd = secondary,
                useGradient = token.gradientEnabled,
            )
        }
    }

    fun duplicateSelectedNode() {
        val node = _editorData.value.selectedNode ?: return
        if (_editorData.value.nodes.size >= 150) {
            _toastMessage.value = "Batas 150 layer tercapai"
            return
        }
        val nextZ = (_editorData.value.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val copy = node.copy(
            id = "dup_${UUID.randomUUID().toString().take(8)}",
            name = "${node.name} Salinan",
            x = node.x + 20f,
            y = node.y + 20f,
            zIndex = nextZ,
        )
        insertNode(copy)
    }

    fun deleteSelectedNode() {
        val targetId = _editorData.value.selectedNodeId ?: return
        updateCanvasState { state ->
            val remaining = state.nodes.filterNot { it.id == targetId }
            state.copy(
                nodes = remaining,
                selectedNodeId = remaining.lastOrNull()?.id,
            )
        }
    }

    fun toggleNodeVisibility(nodeId: String) {
        updateCanvasState { state ->
            state.copy(nodes = state.nodes.map { if (it.id == nodeId) it.copy(visible = !it.visible) else it })
        }
    }

    fun toggleNodeLock(nodeId: String) {
        updateCanvasState { state ->
            state.copy(nodes = state.nodes.map { if (it.id == nodeId) it.copy(locked = !it.locked) else it })
        }
    }

    fun moveLayerOrder(nodeId: String, up: Boolean) {
        updateCanvasState { state ->
            val sorted = state.nodes.sortedBy { it.zIndex }.toMutableList()
            val idx = sorted.indexOfFirst { it.id == nodeId }
            if (idx == -1) return@updateCanvasState state
            val targetIdx = if (up) (idx + 1).coerceAtMost(sorted.lastIndex) else (idx - 1).coerceAtLeast(0)
            if (idx == targetIdx) return@updateCanvasState state
            val item = sorted.removeAt(idx)
            sorted.add(targetIdx, item)
            val reindexed = sorted.mapIndexed { i, n -> n.copy(zIndex = i + 1) }
            state.copy(nodes = reindexed)
        }
    }

    fun alignSelectedNode(action: AlignAction) {
        val node = _editorData.value.selectedNode ?: return
        val frame = _editorData.value.frames.firstOrNull { it.id == node.frameId } ?: return
        updateSelectedNode { n ->
            when (action) {
                AlignAction.LEFT -> n.copy(x = 16f)
                AlignAction.CENTER_H -> n.copy(x = (frame.width - n.width) / 2f)
                AlignAction.RIGHT -> n.copy(x = frame.width - n.width - 16f)
                AlignAction.TOP -> n.copy(y = 16f)
                AlignAction.CENTER_V -> n.copy(y = (frame.height - n.height) / 2f)
                AlignAction.BOTTOM -> n.copy(y = frame.height - n.height - 16f)
            }
        }
    }

    fun linkPrototype(targetFrameId: String, transition: TransitionType) {
        updateSelectedNode { it.copy(targetFrameId = targetFrameId, transitionType = transition) }
        _toastMessage.value = if (targetFrameId.isBlank()) "Tautan prototipe dihapus" else "Tautan prototipe terhubung"
    }

    private fun applyAutoLayoutIfEnabled(
        frame: DesignFrame,
        nodes: List<DesignNode>,
    ): List<DesignNode> {
        if (frame.layoutMode == FrameLayoutMode.FREE) return nodes
        val children = nodes.filter { it.frameId == frame.id && it.visible }.sortedBy { it.zIndex }
        if (children.isEmpty()) return nodes

        var cursorX = frame.padding
        var cursorY = frame.padding
        val updatedMap = mutableMapOf<String, DesignNode>()

        for (child in children) {
            if (frame.layoutMode == FrameLayoutMode.VERTICAL_STACK) {
                updatedMap[child.id] = child.copy(x = frame.padding, y = cursorY)
                cursorY += child.height + frame.itemSpacing
            } else {
                updatedMap[child.id] = child.copy(x = cursorX, y = frame.padding)
                cursorX += child.width + frame.itemSpacing
            }
        }
        return nodes.map { updatedMap[it.id] ?: it }
    }

    fun saveProject() {
        val state = _editorData.value
        if (state.isSaving) return
        viewModelScope.launch {
            _editorData.value = state.copy(isSaving = true, lastSavedLabel = "Menyimpan...")
            val result = repository.saveProject(
                userId = currentUserId,
                projectId = projectId,
                title = state.title,
                category = state.category,
                canvasPreset = state.canvasPreset,
                showGrid = state.showGrid,
                snapEnabled = state.snapEnabled,
                frames = state.frames,
                nodes = state.nodes,
            )
            result.onSuccess {
                _editorData.value = _editorData.value.copy(
                    isSaving = false,
                    hasUnsavedChanges = false,
                    lastSavedLabel = "Tersimpan di Cloud",
                )
            }.onFailure { err ->
                _editorData.value = _editorData.value.copy(
                    isSaving = false,
                    lastSavedLabel = "Gagal simpan",
                )
                _toastMessage.value = err.message ?: "Gagal menyimpan ke cloud"
            }
        }
    }

    companion object {
        private const val TAG = "EditorVM"

        fun parseHexColor(hex: String): Long? {
            val clean = hex.trim().removePrefix("#")
            return when (clean.length) {
                6 -> ("FF$clean").toLongOrNull(16)
                8 -> clean.toLongOrNull(16)
                else -> null
            }
        }
    }
}
