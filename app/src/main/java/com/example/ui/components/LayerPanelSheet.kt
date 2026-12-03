package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlignHorizontalCenter
import androidx.compose.material.icons.filled.AlignHorizontalLeft
import androidx.compose.material.icons.filled.AlignHorizontalRight
import androidx.compose.material.icons.filled.AlignVerticalBottom
import androidx.compose.material.icons.filled.AlignVerticalCenter
import androidx.compose.material.icons.filled.AlignVerticalTop
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ShapeLine
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.LayerType
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RedDanger
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.viewmodel.AlignAction

@Composable
fun LayerPanelContent(
    frames: List<DesignFrame>,
    nodes: List<DesignNode>,
    selectedFrameId: String?,
    selectedNodeId: String?,
    onSelectFrame: (String) -> Unit,
    onSelectNode: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onMoveOrder: (String, Boolean) -> Unit,
    onDuplicateSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onAlign: (AlignAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Alignment + Quick Node Actions Bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                AlignChip(Icons.Filled.AlignHorizontalLeft, "Rata Kiri") { onAlign(AlignAction.LEFT) }
            }
            item {
                AlignChip(Icons.Filled.AlignHorizontalCenter, "Tengah H") { onAlign(AlignAction.CENTER_H) }
            }
            item {
                AlignChip(Icons.Filled.AlignHorizontalRight, "Rata Kanan") { onAlign(AlignAction.RIGHT) }
            }
            item {
                AlignChip(Icons.Filled.AlignVerticalTop, "Rata Atas") { onAlign(AlignAction.TOP) }
            }
            item {
                AlignChip(Icons.Filled.AlignVerticalCenter, "Tengah V") { onAlign(AlignAction.CENTER_V) }
            }
            item {
                AlignChip(Icons.Filled.AlignVerticalBottom, "Rata Bawah") { onAlign(AlignAction.BOTTOM) }
            }
            if (selectedNodeId != null) {
                item {
                    AlignChip(Icons.Filled.ContentCopy, "Duplikasi", onDuplicateSelected)
                }
                item {
                    AlignChip(Icons.Filled.Delete, "Hapus", onDeleteSelected)
                }
            }
        }

        // Frame Tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(frames, key = { it.id }) { frame ->
                val active = frame.id == selectedFrameId
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) VioletAccent.copy(alpha = 0.22f) else StudioSurfaceElevated,
                    border = BorderStroke(1.dp, if (active) VioletAccent else StudioBorder),
                    modifier = Modifier.clickable { onSelectFrame(frame.id) },
                ) {
                    Text(
                        text = frame.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) VioletAccent else TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        val activeNodes = nodes.filter { it.frameId == selectedFrameId }.sortedByDescending { it.zIndex }
        if (activeNodes.isEmpty()) {
            Surface(
                color = StudioSurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Belum ada layer di frame ini. Ketuk tab Tambah atau Ikon UI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(14.dp),
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
            ) {
                items(activeNodes, key = { it.id }) { node ->
                    val isSelected = node.id == selectedNodeId
                    val typeIcon = when (node.type) {
                        LayerType.TEXT -> Icons.Filled.TextFields
                        LayerType.ICON -> Icons.Filled.Star
                        LayerType.IMAGE -> Icons.Filled.Image
                        LayerType.VECTOR_PATH -> Icons.Filled.Layers
                        else -> Icons.Filled.ShapeLine
                    }
                    Surface(
                        color = if (isSelected) CyanAccent.copy(alpha = 0.14f) else StudioSurface,
                        border = BorderStroke(1.dp, if (isSelected) CyanAccent else StudioBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectNode(node.id) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                tint = if (isSelected) CyanAccent else TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = node.name,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                maxLines = 1,
                            )
                            IconButton(onClick = { onMoveOrder(node.id, true) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.ArrowUpward, contentDescription = "Naikkan layer", modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { onMoveOrder(node.id, false) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = "Turunkan layer", modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { onToggleVisibility(node.id) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = if (node.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = "Visibilitas",
                                    tint = if (node.visible) CyanAccent else TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            IconButton(onClick = { onToggleLock(node.id) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = if (node.locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                    contentDescription = "Kunci layer",
                                    tint = if (node.locked) RedDanger else TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlignChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(15.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
