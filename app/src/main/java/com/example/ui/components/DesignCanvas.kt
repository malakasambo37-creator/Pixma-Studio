package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.BadgeShape
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.IconStyleVariant
import com.example.data.model.LayerType
import com.example.data.model.ShapeKind
import com.example.data.model.TextAlignOption
import com.example.data.templates.UiIconCatalog
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.resolveDesignFontFamily
import com.example.ui.viewmodel.EditorToolMode
import com.example.ui.viewmodel.EditorUiData
import java.io.File
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DesignCanvas(
    state: EditorUiData,
    onSelectFrame: (String) -> Unit,
    onSelectNode: (String?) -> Unit,
    onZoomPan: (Float, Offset) -> Unit,
    onBeginGesture: () -> Unit,
    onDragNode: (Float, Float) -> Unit,
    onResizeNode: (Float, Float) -> Unit,
    onEndGesture: () -> Unit,
    onAddPenPoint: (Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg)
            .pointerInput(state.toolMode, state.zoom, state.panOffset) {
                if (state.toolMode == EditorToolMode.PAN) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        onZoomPan(state.zoom * zoomChange, state.panOffset + pan)
                    }
                }
            }
            .pointerInput(state.toolMode, state.zoom, state.panOffset, state.frames) {
                detectTapGestures { tapOffset ->
                    if (state.toolMode == EditorToolMode.PEN) {
                        val worldX = (tapOffset.x - state.panOffset.x) / (state.zoom * density)
                        val worldY = (tapOffset.y - state.panOffset.y) / (state.zoom * density)
                        onAddPenPoint(Offset(worldX, worldY))
                    } else {
                        onSelectNode(null)
                    }
                }
            }
    ) {
        // Pasteboard background dot grid
        if (state.showGrid) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 24.dp.toPx() * state.zoom.coerceIn(0.4f, 2f)
                val offsetX = state.panOffset.x % step
                val offsetY = state.panOffset.y % step
                var x = offsetX
                while (x < size.width) {
                    var y = offsetY
                    while (y < size.height) {
                        drawCircle(
                            color = Color(0xFF283142),
                            radius = 1.4.dp.toPx(),
                            center = Offset(x, y),
                        )
                        y += step
                    }
                    x += step
                }
            }
        }

        // Transformed World Pasteboard
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = state.panOffset.x
                    translationY = state.panOffset.y
                    scaleX = state.zoom
                    scaleY = state.zoom
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                }
        ) {
            // Render Frames
            state.frames.forEach { frame ->
                val isSelectedFrame = state.selectedFrame?.id == frame.id
                FrameArtboard(
                    frame = frame,
                    isSelected = isSelectedFrame && state.selectedNodeId == null,
                    nodes = state.nodes.filter { it.frameId == frame.id && it.visible }.sortedBy { it.zIndex },
                    selectedNodeId = state.selectedNodeId,
                    toolMode = state.toolMode,
                    zoom = state.zoom,
                    onSelectFrame = { onSelectFrame(frame.id) },
                    onSelectNode = onSelectNode,
                    onBeginGesture = onBeginGesture,
                    onDragNode = onDragNode,
                    onResizeNode = onResizeNode,
                    onEndGesture = onEndGesture,
                    onAddPenPoint = { localPt ->
                        onAddPenPoint(Offset(frame.x + localPt.x, frame.y + localPt.y))
                    },
                )
            }

            // Pen Draft Preview Overlay on active frame
            val activeFrame = state.selectedFrame
            if (state.toolMode == EditorToolMode.PEN && activeFrame != null && state.penDraftPoints.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (activeFrame.x * density).roundToInt(),
                                (activeFrame.y * density).roundToInt(),
                            )
                        }
                        .size(activeFrame.width.dp, activeFrame.height.dp)
                ) {
                    val path = Path()
                    state.penDraftPoints.forEachIndexed { idx, pt ->
                        val px = pt.x * density
                        val py = pt.y * density
                        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, color = CyanAccent, style = Stroke(width = 3f * density, cap = StrokeCap.Round))
                    state.penDraftPoints.forEach { pt ->
                        drawCircle(
                            color = Color.White,
                            radius = 6f * density,
                            center = Offset(pt.x * density, pt.y * density),
                        )
                        drawCircle(
                            color = CyanAccent,
                            radius = 4f * density,
                            center = Offset(pt.x * density, pt.y * density),
                        )
                    }
                }
            }

            // Prototype Connection Wires
            if (state.toolMode == EditorToolMode.PROTOTYPE) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    state.nodes.filter { it.targetFrameId.isNotBlank() && it.visible }.forEach { node ->
                        val srcFrame = state.frames.firstOrNull { it.id == node.frameId } ?: return@forEach
                        val dstFrame = state.frames.firstOrNull { it.id == node.targetFrameId } ?: return@forEach
                        val start = Offset(
                            (srcFrame.x + node.x + node.width) * density,
                            (srcFrame.y + node.y + node.height / 2f) * density,
                        )
                        val end = Offset(
                            dstFrame.x * density,
                            (dstFrame.y + dstFrame.height * 0.3f) * density,
                        )
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            val midX = (start.x + end.x) / 2f
                            cubicTo(midX, start.y, midX, end.y, end.x, end.y)
                        }
                        drawPath(
                            path = path,
                            color = CoralAccent,
                            style = Stroke(
                                width = 3f * density,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                            ),
                        )
                        drawCircle(color = CoralAccent, radius = 6f * density, center = end)
                    }
                }
            }

            // Smart Alignment Snap Guides
            if (state.snapGuides.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    state.snapGuides.forEach { guide ->
                        if (guide.isVertical) {
                            val gx = guide.position * density
                            drawLine(
                                color = CoralAccent,
                                start = Offset(gx, -2000f),
                                end = Offset(gx, 4000f),
                                strokeWidth = 1.5f * density,
                            )
                        } else {
                            val gy = guide.position * density
                            drawLine(
                                color = CoralAccent,
                                start = Offset(-2000f, gy),
                                end = Offset(4000f, gy),
                                strokeWidth = 1.5f * density,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrameArtboard(
    frame: DesignFrame,
    isSelected: Boolean,
    nodes: List<DesignNode>,
    selectedNodeId: String?,
    toolMode: EditorToolMode,
    zoom: Float,
    onSelectFrame: () -> Unit,
    onSelectNode: (String?) -> Unit,
    onBeginGesture: () -> Unit,
    onDragNode: (Float, Float) -> Unit,
    onResizeNode: (Float, Float) -> Unit,
    onEndGesture: () -> Unit,
    onAddPenPoint: (Offset) -> Unit,
) {
    val density = LocalDensity.current.density
    val shape = RoundedCornerShape(frame.cornerRadius.dp)
    val bgBrush = if (frame.useGradient) {
        Brush.linearGradient(listOf(Color(frame.backgroundColor), Color(frame.backgroundGradientEnd)))
    } else {
        Brush.linearGradient(listOf(Color(frame.backgroundColor), Color(frame.backgroundColor)))
    }

    Box(
        modifier = Modifier
            .offset { IntOffset((frame.x * density).roundToInt(), (frame.y * density).roundToInt()) }
    ) {
        // Figma Frame Title Label above artboard
        Text(
            text = "${frame.name} (${frame.width.toInt()}×${frame.height.toInt()})",
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) CyanAccent else TextSecondary,
            modifier = Modifier
                .offset(y = (-22).dp)
                .pointerInput(frame.id) {
                    detectTapGestures { onSelectFrame() }
                },
        )

        Box(
            modifier = Modifier
                .size(frame.width.dp, frame.height.dp)
                .shadow(elevation = 12.dp, shape = shape)
                .clip(shape)
                .background(bgBrush)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) CyanAccent else Color(0xFF334155),
                    shape = shape,
                )
                .pointerInput(frame.id, toolMode) {
                    detectTapGestures { offset ->
                        if (toolMode == EditorToolMode.PEN) {
                            onAddPenPoint(Offset(offset.x / density, offset.y / density))
                        } else {
                            onSelectFrame()
                        }
                    }
                }
        ) {
            nodes.forEach { node ->
                val isNodeSelected = node.id == selectedNodeId
                NodeRenderer(
                    node = node,
                    isSelected = isNodeSelected,
                    toolMode = toolMode,
                    zoom = zoom,
                    onSelect = { onSelectNode(node.id) },
                    onBeginGesture = onBeginGesture,
                    onDrag = onDragNode,
                    onResize = onResizeNode,
                    onEndGesture = onEndGesture,
                )
            }
        }
    }
}

@Composable
private fun NodeRenderer(
    node: DesignNode,
    isSelected: Boolean,
    toolMode: EditorToolMode,
    zoom: Float,
    onSelect: () -> Unit,
    onBeginGesture: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onEndGesture: () -> Unit,
) {
    val density = LocalDensity.current.density

    Box(
        modifier = Modifier
            .offset { IntOffset((node.x * density).roundToInt(), (node.y * density).roundToInt()) }
            .size(node.width.dp, node.height.dp)
            .graphicsLayer {
                rotationZ = node.rotation
                rotationX = node.tiltX
                rotationY = node.tiltY
                alpha = node.opacity
            }
            .pointerInput(node.id, toolMode) {
                detectTapGestures {
                    onSelect()
                }
            }
            .pointerInput(node.id, node.locked, toolMode, zoom) {
                if (toolMode == EditorToolMode.SELECT && !node.locked) {
                    detectDragGestures(
                        onDragStart = {
                            onSelect()
                            onBeginGesture()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x / density, dragAmount.y / density)
                        },
                        onDragEnd = onEndGesture,
                        onDragCancel = onEndGesture,
                    )
                }
            }
    ) {
        // Content layer
        when (node.type) {
            LayerType.TEXT -> TextNodeContent(node)
            LayerType.SHAPE, LayerType.UI_COMPONENT -> ShapeNodeContent(node)
            LayerType.ICON -> IconNodeContent(node)
            LayerType.VECTOR_PATH -> VectorPathNodeContent(node)
            LayerType.IMAGE -> ImageNodeContent(node)
        }

        // Figma Selection Box & Resize Handle
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.6.dp,
                        color = if (node.targetFrameId.isNotBlank() && toolMode == EditorToolMode.PROTOTYPE) CoralAccent else CyanAccent,
                    )
            )
            // Corner Indicators
            listOf(
                Alignment.TopStart,
                Alignment.TopEnd,
                Alignment.BottomStart,
            ).forEach { align ->
                Box(
                    modifier = Modifier
                        .align(align)
                        .size(8.dp)
                        .background(Color.White, CircleShape)
                        .border(1.5.dp, CyanAccent, CircleShape)
                )
            }
            // Interactive Bottom-Right Resize Handle
            if (!node.locked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .background(CyanAccent, CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .pointerInput(node.id) {
                            detectDragGestures(
                                onDragStart = { onBeginGesture() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onResize(dragAmount.x / density, dragAmount.y / density)
                                },
                                onDragEnd = onEndGesture,
                                onDragCancel = onEndGesture,
                            )
                        }
                )
            }
            // Dimension Pill
            Surface(
                color = CyanAccent,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 20.dp),
            ) {
                Text(
                    text = "${node.width.toInt()}×${node.height.toInt()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioBg,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Composable
private fun TextNodeContent(node: DesignNode) {
    val fontFamily = resolveDesignFontFamily(node.fontFamily)
    val weight = if (node.fontWeight >= 700) FontWeight.Bold else if (node.fontWeight >= 500) FontWeight.Medium else FontWeight.Normal
    val align = when (node.textAlign) {
        TextAlignOption.LEFT -> TextAlign.Start
        TextAlignOption.CENTER -> TextAlign.Center
        TextAlignOption.RIGHT -> TextAlign.End
    }
    val brush = if (node.useGradient) {
        Brush.linearGradient(listOf(Color(node.fillColor), Color(node.fillGradientEnd)))
    } else null

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        // Simulated PixelLab stroke/shadow under-layer when strokeWidth > 0
        if (node.strokeWidth > 0f) {
            Text(
                text = node.text,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = weight,
                    fontSize = node.fontSize.sp,
                    letterSpacing = node.letterSpacing.sp,
                    color = Color(node.strokeColor),
                ),
                textAlign = align,
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = (node.strokeWidth * 0.5f).dp, y = (node.strokeWidth * 0.5f).dp),
            )
        }
        Text(
            text = node.text,
            style = if (brush != null) {
                TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = weight,
                    fontSize = node.fontSize.sp,
                    letterSpacing = node.letterSpacing.sp,
                    brush = brush,
                )
            } else {
                TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = weight,
                    fontSize = node.fontSize.sp,
                    letterSpacing = node.letterSpacing.sp,
                    color = Color(node.fillColor),
                )
            },
            textAlign = align,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun ShapeNodeContent(node: DesignNode) {
    val brush = if (node.useGradient) {
        Brush.linearGradient(listOf(Color(node.fillColor), Color(node.fillGradientEnd)))
    } else {
        Brush.linearGradient(listOf(Color(node.fillColor), Color(node.fillColor)))
    }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .let {
                if (node.shadowBlur > 0f && (node.shapeKind == ShapeKind.ROUNDED_RECT || node.shapeKind == ShapeKind.PILL)) {
                    it.shadow(
                        elevation = (node.shadowBlur / 2f).dp,
                        shape = RoundedCornerShape(node.cornerRadius.dp),
                        ambientColor = Color(node.shadowColor),
                        spotColor = Color(node.shadowColor),
                    )
                } else it
            }
    ) {
        val stroke = if (node.strokeWidth > 0f) Stroke(width = node.strokeWidth.dp.toPx()) else null
        when (node.shapeKind) {
            ShapeKind.CIRCLE -> {
                val r = min(size.width, size.height) / 2f
                drawCircle(brush = brush, radius = r)
                stroke?.let { drawCircle(color = Color(node.strokeColor), radius = r, style = it) }
            }
            ShapeKind.STAR -> {
                val path = buildComposeStarPath(size.width / 2f, size.height / 2f, min(size.width, size.height) / 2f)
                drawPath(path = path, brush = brush)
                stroke?.let { drawPath(path = path, color = Color(node.strokeColor), style = it) }
            }
            ShapeKind.HEXAGON -> {
                val path = buildComposePolygonPath(size.width / 2f, size.height / 2f, min(size.width, size.height) / 2f, 6)
                drawPath(path = path, brush = brush)
                stroke?.let { drawPath(path = path, color = Color(node.strokeColor), style = it) }
            }
            ShapeKind.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = path, brush = brush)
                stroke?.let { drawPath(path = path, color = Color(node.strokeColor), style = it) }
            }
            ShapeKind.LINE -> {
                drawLine(
                    brush = brush,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = node.strokeWidth.coerceAtLeast(4f).dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            ShapeKind.ARROW -> {
                val sw = node.strokeWidth.coerceAtLeast(4f).dp.toPx()
                val cy = size.height / 2f
                drawLine(brush = brush, start = Offset(0f, cy), end = Offset(size.width - sw, cy), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(brush = brush, start = Offset(size.width - 14.dp.toPx(), cy - 12.dp.toPx()), end = Offset(size.width, cy), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(brush = brush, start = Offset(size.width - 14.dp.toPx(), cy + 12.dp.toPx()), end = Offset(size.width, cy), strokeWidth = sw, cap = StrokeCap.Round)
            }
            else -> {
                val r = if (node.shapeKind == ShapeKind.PILL) size.height / 2f else node.cornerRadius.dp.toPx()
                drawRoundRect(brush = brush, cornerRadius = CornerRadius(r, r))
                stroke?.let { drawRoundRect(color = Color(node.strokeColor), cornerRadius = CornerRadius(r, r), style = it) }
            }
        }
    }
}

@Composable
private fun IconNodeContent(node: DesignNode) {
    val def = UiIconCatalog.findIcon(node.iconName)
    val vector = if (node.iconStyle == IconStyleVariant.FILLED || node.iconStyle == IconStyleVariant.SQUIRCLE_BADGE) {
        def.filled
    } else {
        def.outlined
    }

    val primary = Color(node.fillColor)
    val secondary = Color(node.fillGradientEnd)
    val hasBadge = node.badgeShape != BadgeShape.NONE ||
        node.iconStyle == IconStyleVariant.SQUIRCLE_BADGE ||
        node.iconStyle == IconStyleVariant.GLASS_TILE

    val badgeRadius = when (node.badgeShape) {
        BadgeShape.CIRCLE -> (min(node.width, node.height) / 2f).dp
        BadgeShape.SQUIRCLE -> (min(node.width, node.height) * 0.28f).dp
        BadgeShape.HEXAGON -> 14.dp
        BadgeShape.NONE -> 18.dp
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (hasBadge) {
            val bgModifier = when (node.iconStyle) {
                IconStyleVariant.GLASS_TILE -> Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(badgeRadius))
                    .background(primary.copy(alpha = 0.20f))
                    .border(1.5.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(badgeRadius))
                IconStyleVariant.DUOTONE -> Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(badgeRadius))
                    .background(primary.copy(alpha = 0.16f))
                else -> Modifier
                    .fillMaxSize()
                    .shadow(if (node.shadowBlur > 0f) (node.shadowBlur / 2f).dp else 0.dp, RoundedCornerShape(badgeRadius))
                    .clip(RoundedCornerShape(badgeRadius))
                    .background(
                        if (node.useGradient) Brush.linearGradient(listOf(primary, secondary))
                        else Brush.linearGradient(listOf(primary, primary))
                    )
            }
            Box(modifier = bgModifier, contentAlignment = Alignment.Center) {
                val iconTint = when (node.iconStyle) {
                    IconStyleVariant.GLASS_TILE, IconStyleVariant.DUOTONE -> primary
                    else -> Color.White
                }
                Icon(
                    imageVector = vector,
                    contentDescription = def.label,
                    tint = iconTint,
                    modifier = Modifier.size((min(node.width, node.height) * 0.56f).dp),
                )
            }
        } else {
            Icon(
                imageVector = vector,
                contentDescription = def.label,
                tint = primary,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun VectorPathNodeContent(node: DesignNode) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (node.pathPoints.size < 2) return@Canvas
        val path = Path()
        node.pathPoints.forEachIndexed { idx, pt ->
            val px = pt.x * size.width
            val py = pt.y * size.height
            if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        if (node.pathPoints.firstOrNull()?.isCurved == true) {
            path.close()
            if ((node.fillColor ushr 24) > 0) {
                drawPath(path, color = Color(node.fillColor))
            }
        }
        drawPath(
            path = path,
            color = Color(node.strokeColor),
            style = Stroke(width = node.strokeWidth.coerceAtLeast(3f).dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun ImageNodeContent(node: DesignNode) {
    val shape = RoundedCornerShape(node.cornerRadius.dp)
    if (node.imageUri.isNotBlank()) {
        AsyncImage(
            model = File(node.imageUri),
            contentDescription = node.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .border(
                    width = if (node.strokeWidth > 0f) node.strokeWidth.dp else 0.dp,
                    color = Color(node.strokeColor),
                    shape = shape,
                ),
        )
    } else {
        Surface(
            color = VioletAccent.copy(alpha = 0.25f),
            shape = shape,
            border = BorderStroke(1.dp, VioletAccent),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Gambar", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun buildComposeStarPath(cx: Float, cy: Float, outerR: Float): Path {
    val innerR = outerR * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36 - 90).toDouble())
        val r = if (i % 2 == 0) outerR else innerR
        val x = (cx + r * cos(angle)).toFloat()
        val y = (cy + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun buildComposePolygonPath(cx: Float, cy: Float, r: Float, sides: Int): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angle = Math.toRadians(i * (360.0 / sides) - 90.0)
        val x = (cx + r * cos(angle)).toFloat()
        val y = (cy + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
