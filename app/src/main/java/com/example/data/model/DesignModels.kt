package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class LayerType {
    TEXT,
    SHAPE,
    ICON,
    VECTOR_PATH,
    IMAGE,
    UI_COMPONENT,
}

enum class ShapeKind(val label: String) {
    RECTANGLE("Persegi"),
    ROUNDED_RECT("Kartu"),
    CIRCLE("Lingkaran"),
    PILL("Pil"),
    STAR("Bintang"),
    HEXAGON("Segi Enam"),
    TRIANGLE("Segitiga"),
    LINE("Garis"),
    ARROW("Panah"),
}

enum class IconStyleVariant(val label: String) {
    OUTLINE("Outline"),
    FILLED("Filled"),
    DUOTONE("Duotone"),
    SQUIRCLE_BADGE("Squircle"),
    GLASS_TILE("Glass"),
}

enum class BadgeShape(val label: String) {
    NONE("Tanpa Latar"),
    CIRCLE("Lingkaran"),
    SQUIRCLE("Squircle"),
    HEXAGON("Hexagon"),
}

enum class FrameLayoutMode(val label: String) {
    FREE("Bebas"),
    VERTICAL_STACK("Auto Vertikal"),
    HORIZONTAL_STACK("Auto Horizontal"),
}

enum class TransitionType(val label: String) {
    INSTANT("Instan"),
    SLIDE_LEFT("Geser Kiri"),
    FADE("Fade"),
    SPRING_POP("Spring Pop"),
}

enum class TextAlignOption(val label: String) {
    LEFT("Kiri"),
    CENTER("Tengah"),
    RIGHT("Kanan"),
}

enum class ProjectCategory(val label: String) {
    UI_UX("UI/UX"),
    ICON_PACK("Icon Pack"),
    SOCIAL("Social"),
    WIREFRAME("Wireframe"),
    CUSTOM("Custom");

    companion object {
        fun fromLabel(raw: String?): ProjectCategory =
            entries.firstOrNull { it.label == raw } ?: UI_UX
    }
}

data class VectorPoint(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val isCurved: Boolean = false,
) {
    fun toMap(): Map<String, Any> = mapOf(
        "x" to x.toDouble(),
        "y" to y.toDouble(),
        "isCurved" to isCurved,
    )

    companion object {
        fun fromMap(map: Map<*, *>): VectorPoint = VectorPoint(
            x = (map["x"] as? Number)?.toFloat() ?: 0.5f,
            y = (map["y"] as? Number)?.toFloat() ?: 0.5f,
            isCurved = (map["isCurved"] as? Boolean) ?: false,
        )
    }
}

data class DesignFrame(
    val id: String = "frame_1",
    val name: String = "Mobile Frame",
    val x: Float = 40f,
    val y: Float = 40f,
    val width: Float = 360f,
    val height: Float = 640f,
    val backgroundColor: Long = 0xFFFFFFFFL,
    val backgroundGradientEnd: Long = 0xFFEFF6FFL,
    val useGradient: Boolean = false,
    val cornerRadius: Float = 24f,
    val layoutMode: FrameLayoutMode = FrameLayoutMode.FREE,
    val itemSpacing: Float = 12f,
    val padding: Float = 20f,
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name.take(60),
        "x" to x.toDouble(),
        "y" to y.toDouble(),
        "width" to width.toDouble(),
        "height" to height.toDouble(),
        "backgroundColor" to backgroundColor,
        "backgroundGradientEnd" to backgroundGradientEnd,
        "useGradient" to useGradient,
        "cornerRadius" to cornerRadius.toDouble(),
        "layoutMode" to layoutMode.name,
        "itemSpacing" to itemSpacing.toDouble(),
        "padding" to padding.toDouble(),
    )

    companion object {
        fun fromMap(map: Map<*, *>): DesignFrame = DesignFrame(
            id = (map["id"] as? String)?.ifBlank { null } ?: "frame_1",
            name = (map["name"] as? String) ?: "Frame",
            x = (map["x"] as? Number)?.toFloat() ?: 40f,
            y = (map["y"] as? Number)?.toFloat() ?: 40f,
            width = ((map["width"] as? Number)?.toFloat() ?: 360f).coerceIn(80f, 2400f),
            height = ((map["height"] as? Number)?.toFloat() ?: 640f).coerceIn(80f, 2400f),
            backgroundColor = (map["backgroundColor"] as? Number)?.toLong() ?: 0xFFFFFFFFL,
            backgroundGradientEnd = (map["backgroundGradientEnd"] as? Number)?.toLong() ?: 0xFFEFF6FFL,
            useGradient = (map["useGradient"] as? Boolean) ?: false,
            cornerRadius = (map["cornerRadius"] as? Number)?.toFloat() ?: 24f,
            layoutMode = FrameLayoutMode.entries.firstOrNull { it.name == map["layoutMode"] }
                ?: FrameLayoutMode.FREE,
            itemSpacing = (map["itemSpacing"] as? Number)?.toFloat() ?: 12f,
            padding = (map["padding"] as? Number)?.toFloat() ?: 20f,
        )
    }
}

data class DesignNode(
    val id: String = "",
    val frameId: String = "frame_1",
    val type: LayerType = LayerType.SHAPE,
    val name: String = "Layer",
    val x: Float = 40f,
    val y: Float = 40f,
    val width: Float = 160f,
    val height: Float = 64f,
    val rotation: Float = 0f,
    val opacity: Float = 1f,
    val zIndex: Int = 0,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val fillColor: Long = 0xFF2DD4BFL,
    val fillGradientEnd: Long = 0xFF818CF8L,
    val useGradient: Boolean = false,
    val strokeColor: Long = 0xFF0F172AL,
    val strokeWidth: Float = 0f,
    val cornerRadius: Float = 14f,
    val shadowBlur: Float = 0f,
    val shadowColor: Long = 0x66000000L,
    val shadowOffsetY: Float = 6f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val text: String = "Teks Baru",
    val fontFamily: String = "plus_jakarta",
    val fontSize: Float = 20f,
    val fontWeight: Int = 600,
    val letterSpacing: Float = 0f,
    val textAlign: TextAlignOption = TextAlignOption.LEFT,
    val iconName: String = "sparkles",
    val iconStyle: IconStyleVariant = IconStyleVariant.OUTLINE,
    val badgeShape: BadgeShape = BadgeShape.NONE,
    val shapeKind: ShapeKind = ShapeKind.ROUNDED_RECT,
    val pathPoints: List<VectorPoint> = emptyList(),
    val imageUri: String = "",
    val targetFrameId: String = "",
    val transitionType: TransitionType = TransitionType.SLIDE_LEFT,
    val componentGroupId: String = "",
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "frameId" to frameId,
        "type" to type.name,
        "name" to name.take(60),
        "x" to x.toDouble(),
        "y" to y.toDouble(),
        "width" to width.toDouble(),
        "height" to height.toDouble(),
        "rotation" to rotation.toDouble(),
        "opacity" to opacity.toDouble(),
        "zIndex" to zIndex,
        "visible" to visible,
        "locked" to locked,
        "fillColor" to fillColor,
        "fillGradientEnd" to fillGradientEnd,
        "useGradient" to useGradient,
        "strokeColor" to strokeColor,
        "strokeWidth" to strokeWidth.toDouble(),
        "cornerRadius" to cornerRadius.toDouble(),
        "shadowBlur" to shadowBlur.toDouble(),
        "shadowColor" to shadowColor,
        "shadowOffsetY" to shadowOffsetY.toDouble(),
        "tiltX" to tiltX.toDouble(),
        "tiltY" to tiltY.toDouble(),
        "text" to text.take(400),
        "fontFamily" to fontFamily,
        "fontSize" to fontSize.toDouble(),
        "fontWeight" to fontWeight,
        "letterSpacing" to letterSpacing.toDouble(),
        "textAlign" to textAlign.name,
        "iconName" to iconName,
        "iconStyle" to iconStyle.name,
        "badgeShape" to badgeShape.name,
        "shapeKind" to shapeKind.name,
        "pathPoints" to pathPoints.map { it.toMap() },
        "imageUri" to imageUri.take(300),
        "targetFrameId" to targetFrameId,
        "transitionType" to transitionType.name,
        "componentGroupId" to componentGroupId,
    )

    companion object {
        fun fromMap(map: Map<*, *>): DesignNode {
            val rawPoints = (map["pathPoints"] as? List<*>)?.mapNotNull {
                (it as? Map<*, *>)?.let { pt -> VectorPoint.fromMap(pt) }
            } ?: emptyList()

            return DesignNode(
                id = (map["id"] as? String) ?: "",
                frameId = (map["frameId"] as? String)?.ifBlank { null } ?: "frame_1",
                type = LayerType.entries.firstOrNull { it.name == map["type"] } ?: LayerType.SHAPE,
                name = (map["name"] as? String) ?: "Layer",
                x = (map["x"] as? Number)?.toFloat() ?: 40f,
                y = (map["y"] as? Number)?.toFloat() ?: 40f,
                width = ((map["width"] as? Number)?.toFloat() ?: 120f).coerceAtLeast(12f),
                height = ((map["height"] as? Number)?.toFloat() ?: 60f).coerceAtLeast(12f),
                rotation = (map["rotation"] as? Number)?.toFloat() ?: 0f,
                opacity = ((map["opacity"] as? Number)?.toFloat() ?: 1f).coerceIn(0f, 1f),
                zIndex = (map["zIndex"] as? Number)?.toInt() ?: 0,
                visible = (map["visible"] as? Boolean) ?: true,
                locked = (map["locked"] as? Boolean) ?: false,
                fillColor = (map["fillColor"] as? Number)?.toLong() ?: 0xFF2DD4BFL,
                fillGradientEnd = (map["fillGradientEnd"] as? Number)?.toLong() ?: 0xFF818CF8L,
                useGradient = (map["useGradient"] as? Boolean) ?: false,
                strokeColor = (map["strokeColor"] as? Number)?.toLong() ?: 0xFF0F172AL,
                strokeWidth = (map["strokeWidth"] as? Number)?.toFloat() ?: 0f,
                cornerRadius = (map["cornerRadius"] as? Number)?.toFloat() ?: 14f,
                shadowBlur = (map["shadowBlur"] as? Number)?.toFloat() ?: 0f,
                shadowColor = (map["shadowColor"] as? Number)?.toLong() ?: 0x66000000L,
                shadowOffsetY = (map["shadowOffsetY"] as? Number)?.toFloat() ?: 6f,
                tiltX = (map["tiltX"] as? Number)?.toFloat() ?: 0f,
                tiltY = (map["tiltY"] as? Number)?.toFloat() ?: 0f,
                text = (map["text"] as? String) ?: "",
                fontFamily = (map["fontFamily"] as? String) ?: "plus_jakarta",
                fontSize = (map["fontSize"] as? Number)?.toFloat() ?: 20f,
                fontWeight = (map["fontWeight"] as? Number)?.toInt() ?: 600,
                letterSpacing = (map["letterSpacing"] as? Number)?.toFloat() ?: 0f,
                textAlign = TextAlignOption.entries.firstOrNull { it.name == map["textAlign"] }
                    ?: TextAlignOption.LEFT,
                iconName = (map["iconName"] as? String) ?: "sparkles",
                iconStyle = IconStyleVariant.entries.firstOrNull { it.name == map["iconStyle"] }
                    ?: IconStyleVariant.OUTLINE,
                badgeShape = BadgeShape.entries.firstOrNull { it.name == map["badgeShape"] }
                    ?: BadgeShape.NONE,
                shapeKind = ShapeKind.entries.firstOrNull { it.name == map["shapeKind"] }
                    ?: ShapeKind.ROUNDED_RECT,
                pathPoints = rawPoints,
                imageUri = (map["imageUri"] as? String) ?: "",
                targetFrameId = (map["targetFrameId"] as? String) ?: "",
                transitionType = TransitionType.entries.firstOrNull { it.name == map["transitionType"] }
                    ?: TransitionType.SLIDE_LEFT,
                componentGroupId = (map["componentGroupId"] as? String) ?: "",
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DesignProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Desain Baru",
    val category: String = "UI/UX",
    val canvasPreset: String = "Mobile 360x640",
    val showGrid: Boolean = true,
    val snapEnabled: Boolean = true,
    val frames: List<Map<String, Any>> = emptyList(),
    val nodes: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun parsedFrames(): List<DesignFrame> =
        frames.map { DesignFrame.fromMap(it) }

    fun parsedNodes(): List<DesignNode> =
        nodes.map { DesignNode.fromMap(it) }.sortedBy { it.zIndex }
}

@Keep
@IgnoreExtraProperties
data class StyleToken(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Color Token",
    val primaryHex: String = "#2DD4BF",
    val secondaryHex: String? = null,
    val gradientEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
