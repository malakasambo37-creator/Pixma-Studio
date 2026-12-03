package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.LayerType
import com.example.data.model.TransitionType
import com.example.data.templates.UiIconCatalog
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.resolveDesignFontFamily
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun PrototypePlayerDialog(
    frames: List<DesignFrame>,
    nodes: List<DesignNode>,
    initialFrameId: String?,
    onDismiss: () -> Unit,
) {
    val startFrameId = initialFrameId ?: frames.firstOrNull()?.id.orEmpty()
    var activeFrameId by remember { mutableStateOf(startFrameId) }
    var lastTransition by remember { mutableStateOf(TransitionType.SLIDE_LEFT) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = StudioBg,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Player Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = CoralAccent)
                        Column {
                            Text("Pratinjau Prototipe", style = MaterialTheme.typography.titleMedium)
                            val activeFrame = frames.firstOrNull { it.id == activeFrameId }
                            Text(
                                text = activeFrame?.name ?: "Frame",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent,
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { activeFrameId = startFrameId }) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = "Reset prototipe")
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Tutup prototipe")
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val density = LocalDensity.current.density
                    val availW = maxWidth.value
                    val availH = maxHeight.value

                    AnimatedContent(
                        targetState = activeFrameId,
                        transitionSpec = {
                            when (lastTransition) {
                                TransitionType.SLIDE_LEFT -> (slideInHorizontally(tween(260)) { it } + fadeIn())
                                    .togetherWith(slideOutHorizontally(tween(260)) { -it } + fadeOut())
                                TransitionType.INSTANT -> fadeIn(tween(0)).togetherWith(fadeOut(tween(0)))
                                else -> fadeIn(tween(240)).togetherWith(fadeOut(tween(240)))
                            }
                        },
                        label = "prototype_frame_transition",
                    ) { frameId ->
                        val frame = frames.firstOrNull { it.id == frameId }
                        if (frame == null) {
                            Text("Tidak ada frame untuk diputar", color = TextSecondary)
                        } else {
                            val scale = min(availW / frame.width, availH / frame.height).coerceIn(0.4f, 1.5f)
                            val frameNodes = nodes.filter { it.frameId == frame.id && it.visible }.sortedBy { it.zIndex }
                            val bgBrush = if (frame.useGradient) {
                                Brush.linearGradient(listOf(Color(frame.backgroundColor), Color(frame.backgroundGradientEnd)))
                            } else {
                                Brush.linearGradient(listOf(Color(frame.backgroundColor), Color(frame.backgroundColor)))
                            }
                            val shape = RoundedCornerShape((frame.cornerRadius * scale).dp)

                            Box(
                                modifier = Modifier
                                    .size((frame.width * scale).dp, (frame.height * scale).dp)
                                    .clip(shape)
                                    .background(bgBrush)
                                    .border(1.dp, Color(0xFF334155), shape)
                            ) {
                                frameNodes.forEach { node ->
                                    val isInteractive = node.targetFrameId.isNotBlank()
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    (node.x * scale * density).roundToInt(),
                                                    (node.y * scale * density).roundToInt(),
                                                )
                                            }
                                            .size((node.width * scale).dp, (node.height * scale).dp)
                                            .graphicsLayer {
                                                rotationZ = node.rotation
                                                alpha = node.opacity
                                            }
                                            .let { mod ->
                                                if (isInteractive) {
                                                    mod.clickable {
                                                        lastTransition = node.transitionType
                                                        activeFrameId = node.targetFrameId
                                                    }
                                                } else mod
                                            }
                                    ) {
                                        when (node.type) {
                                            LayerType.TEXT -> {
                                                Text(
                                                    text = node.text,
                                                    fontFamily = resolveDesignFontFamily(node.fontFamily),
                                                    fontSize = (node.fontSize * scale).sp,
                                                    color = Color(node.fillColor),
                                                )
                                            }
                                            LayerType.ICON -> {
                                                val def = UiIconCatalog.findIcon(node.iconName)
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape((12 * scale).dp))
                                                        .background(Color(node.fillColor)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = def.filled,
                                                        contentDescription = def.label,
                                                        tint = Color.White,
                                                        modifier = Modifier.size((min(node.width, node.height) * 0.55f * scale).dp),
                                                    )
                                                }
                                            }
                                            else -> {
                                                val r = (node.cornerRadius * scale).dp
                                                val b = if (node.useGradient) {
                                                    Brush.linearGradient(listOf(Color(node.fillColor), Color(node.fillGradientEnd)))
                                                } else {
                                                    Brush.linearGradient(listOf(Color(node.fillColor), Color(node.fillColor)))
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(r))
                                                        .background(b)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    color = StudioSurface,
                    border = BorderStroke(1.dp, Color(0xFF283142)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Ketuk elemen yang memiliki tautan prototipe untuk berpindah antar frame.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}
