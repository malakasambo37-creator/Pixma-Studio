package com.example.data.templates

import com.example.data.model.BadgeShape
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.FrameLayoutMode
import com.example.data.model.IconStyleVariant
import com.example.data.model.LayerType
import com.example.data.model.ProjectCategory
import com.example.data.model.ShapeKind
import com.example.data.model.TextAlignOption
import com.example.data.model.TransitionType

data class StarterProjectTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ProjectCategory,
    val canvasPreset: String,
    val accentHex: Long,
    val buildFrames: () -> List<DesignFrame>,
    val buildNodes: () -> List<DesignNode>,
)

data class FramePreset(
    val label: String,
    val width: Float,
    val height: Float,
    val cornerRadius: Float,
)

object ProjectTemplates {
    val framePresets = listOf(
        FramePreset("Mobile 360×640", 360f, 640f, 24f),
        FramePreset("iPhone 390×844", 390f, 844f, 32f),
        FramePreset("Icon Grid 512×512", 512f, 512f, 48f),
        FramePreset("Square 600×600", 600f, 600f, 16f),
        FramePreset("Tablet 768×1024", 768f, 1024f, 24f),
        FramePreset("Banner 800×450", 800f, 450f, 16f),
    )

    val starters: List<StarterProjectTemplate> = listOf(
        StarterProjectTemplate(
            id = "tpl_fintech",
            title = "Fintech Mobile UI",
            subtitle = "2 Frame + Prototipe interaktif",
            category = ProjectCategory.UI_UX,
            canvasPreset = "Mobile 360×640",
            accentHex = 0xFF2DD4BFL,
            buildFrames = {
                listOf(
                    DesignFrame(
                        id = "frame_home",
                        name = "01 • Beranda Dompet",
                        x = 40f,
                        y = 40f,
                        width = 360f,
                        height = 640f,
                        backgroundColor = 0xFF0F172AL,
                        backgroundGradientEnd = 0xFF1E1B4BL,
                        useGradient = true,
                        cornerRadius = 28f,
                    ),
                    DesignFrame(
                        id = "frame_detail",
                        name = "02 • Transfer Cepat",
                        x = 440f,
                        y = 40f,
                        width = 360f,
                        height = 640f,
                        backgroundColor = 0xFFF8FAFC,
                        cornerRadius = 28f,
                    ),
                )
            },
            buildNodes = {
                listOf(
                    DesignNode(
                        id = "fn_1",
                        frameId = "frame_home",
                        type = LayerType.TEXT,
                        name = "Judul Saldo",
                        x = 28f,
                        y = 42f,
                        width = 220f,
                        height = 28f,
                        zIndex = 1,
                        fillColor = 0xFF94A3B8L,
                        text = "TOTAL SALDO",
                        fontFamily = "jetbrains_mono",
                        fontSize = 12f,
                        letterSpacing = 1.5f,
                    ),
                    DesignNode(
                        id = "fn_2",
                        frameId = "frame_home",
                        type = LayerType.TEXT,
                        name = "Nominal Utama",
                        x = 28f,
                        y = 74f,
                        width = 280f,
                        height = 48f,
                        zIndex = 2,
                        fillColor = 0xFFFFFFFFL,
                        text = "Rp 24.850.000",
                        fontFamily = "space_grotesk",
                        fontSize = 30f,
                        fontWeight = 700,
                    ),
                    DesignNode(
                        id = "fn_3",
                        frameId = "frame_home",
                        type = LayerType.SHAPE,
                        name = "Kartu Virtual",
                        x = 24f,
                        y = 148f,
                        width = 312f,
                        height = 176f,
                        zIndex = 3,
                        fillColor = 0xFF0EA5E9L,
                        fillGradientEnd = 0xFF818CF8L,
                        useGradient = true,
                        cornerRadius = 24f,
                        shadowBlur = 22f,
                        shadowColor = 0x660EA5E9L,
                        shapeKind = ShapeKind.ROUNDED_RECT,
                    ),
                    DesignNode(
                        id = "fn_4",
                        frameId = "frame_home",
                        type = LayerType.ICON,
                        name = "Ikon Kartu",
                        x = 46f,
                        y = 172f,
                        width = 48f,
                        height = 48f,
                        zIndex = 4,
                        fillColor = 0xFFFFFFFFL,
                        iconName = "card",
                        iconStyle = IconStyleVariant.GLASS_TILE,
                        badgeShape = BadgeShape.SQUIRCLE,
                    ),
                    DesignNode(
                        id = "fn_5",
                        frameId = "frame_home",
                        type = LayerType.TEXT,
                        name = "Label Kartu",
                        x = 46f,
                        y = 266f,
                        width = 240f,
                        height = 28f,
                        zIndex = 5,
                        fillColor = 0xFFFFFFFFL,
                        text = "PIXMA BLACK •••• 4829",
                        fontFamily = "jetbrains_mono",
                        fontSize = 14f,
                    ),
                    DesignNode(
                        id = "fn_6",
                        frameId = "frame_home",
                        type = LayerType.SHAPE,
                        name = "Tombol Kirim",
                        x = 24f,
                        y = 356f,
                        width = 312f,
                        height = 56f,
                        zIndex = 6,
                        fillColor = 0xFF2DD4BFL,
                        cornerRadius = 18f,
                        shapeKind = ShapeKind.ROUNDED_RECT,
                        targetFrameId = "frame_detail",
                        transitionType = TransitionType.SLIDE_LEFT,
                    ),
                    DesignNode(
                        id = "fn_7",
                        frameId = "frame_home",
                        type = LayerType.TEXT,
                        name = "Teks Kirim",
                        x = 64f,
                        y = 372f,
                        width = 232f,
                        height = 26f,
                        zIndex = 7,
                        fillColor = 0xFF0F172AL,
                        text = "Kirim Dana Sekarang →",
                        fontFamily = "space_grotesk",
                        fontSize = 16f,
                        fontWeight = 700,
                        textAlign = TextAlignOption.CENTER,
                        targetFrameId = "frame_detail",
                        transitionType = TransitionType.SLIDE_LEFT,
                    ),
                    // Frame 2
                    DesignNode(
                        id = "fn_8",
                        frameId = "frame_detail",
                        type = LayerType.ICON,
                        name = "Tombol Kembali",
                        x = 24f,
                        y = 36f,
                        width = 42f,
                        height = 42f,
                        zIndex = 8,
                        fillColor = 0xFF0F172AL,
                        iconName = "arrow_left",
                        iconStyle = IconStyleVariant.SQUIRCLE_BADGE,
                        badgeShape = BadgeShape.SQUIRCLE,
                        targetFrameId = "frame_home",
                        transitionType = TransitionType.FADE,
                    ),
                    DesignNode(
                        id = "fn_9",
                        frameId = "frame_detail",
                        type = LayerType.TEXT,
                        name = "Judul Transfer",
                        x = 80f,
                        y = 42f,
                        width = 220f,
                        height = 32f,
                        zIndex = 9,
                        fillColor = 0xFF0F172AL,
                        text = "Transfer Instan",
                        fontFamily = "space_grotesk",
                        fontSize = 22f,
                        fontWeight = 700,
                    ),
                )
            },
        ),
        StarterProjectTemplate(
            id = "tpl_icon_pack",
            title = "Studio UI Icon Pack",
            subtitle = "Grid 512px + 6 Template Ikon UI",
            category = ProjectCategory.ICON_PACK,
            canvasPreset = "Icon Grid 512×512",
            accentHex = 0xFF818CF8L,
            buildFrames = {
                listOf(
                    DesignFrame(
                        id = "frame_icons",
                        name = "UI Icon Sheet 512",
                        x = 40f,
                        y = 40f,
                        width = 440f,
                        height = 440f,
                        backgroundColor = 0xFF161B24L,
                        backgroundGradientEnd = 0xFF1E293BL,
                        useGradient = true,
                        cornerRadius = 36f,
                        layoutMode = FrameLayoutMode.FREE,
                    )
                )
            },
            buildNodes = {
                val pack = UiIconCatalog.iconPacks.first()
                val header = DesignNode(
                    id = "ic_head",
                    frameId = "frame_icons",
                    type = LayerType.TEXT,
                    name = "Header Pack",
                    x = 32f,
                    y = 28f,
                    width = 360f,
                    height = 36f,
                    zIndex = 1,
                    fillColor = 0xFFF1F5F9L,
                    text = "UI ICON SYSTEM",
                    fontFamily = "space_grotesk",
                    fontSize = 22f,
                    fontWeight = 700,
                    letterSpacing = 1.2f,
                )
                val iconNodes = pack.iconIds.mapIndexed { idx, iconId ->
                    val col = idx % 3
                    val row = idx / 3
                    DesignNode(
                        id = "ic_$idx",
                        frameId = "frame_icons",
                        type = LayerType.ICON,
                        name = "Icon ${UiIconCatalog.findIcon(iconId).label}",
                        x = 44f + col * 124f,
                        y = 92f + row * 140f,
                        width = 96f,
                        height = 96f,
                        zIndex = idx + 2,
                        fillColor = pack.primaryColor,
                        fillGradientEnd = pack.gradientEnd,
                        useGradient = true,
                        iconName = iconId,
                        iconStyle = pack.style,
                        badgeShape = pack.badgeShape,
                        shadowBlur = 14f,
                    )
                }
                listOf(header) + iconNodes
            },
        ),
        StarterProjectTemplate(
            id = "tpl_social_poster",
            title = "Poster Promo PixelLab",
            subtitle = "Tipografi 3D & Gradien Berani",
            category = ProjectCategory.SOCIAL,
            canvasPreset = "Square 600×600",
            accentHex = 0xFFF472B6L,
            buildFrames = {
                listOf(
                    DesignFrame(
                        id = "frame_post",
                        name = "Poster 1:1",
                        x = 40f,
                        y = 40f,
                        width = 420f,
                        height = 420f,
                        backgroundColor = 0xFF311042L,
                        backgroundGradientEnd = 0xFF0F172AL,
                        useGradient = true,
                        cornerRadius = 20f,
                    )
                )
            },
            buildNodes = {
                listOf(
                    DesignNode(
                        id = "sp_1",
                        frameId = "frame_post",
                        type = LayerType.SHAPE,
                        name = "Orb Cahaya",
                        x = 220f,
                        y = -40f,
                        width = 240f,
                        height = 240f,
                        zIndex = 1,
                        fillColor = 0xFFF472B6L,
                        fillGradientEnd = 0xFF818CF8L,
                        useGradient = true,
                        opacity = 0.55f,
                        shapeKind = ShapeKind.CIRCLE,
                    ),
                    DesignNode(
                        id = "sp_2",
                        frameId = "frame_post",
                        type = LayerType.TEXT,
                        name = "Headline 3D",
                        x = 32f,
                        y = 120f,
                        width = 356f,
                        height = 110f,
                        zIndex = 2,
                        fillColor = 0xFFFFFFFFL,
                        strokeColor = 0xFF2DD4BFL,
                        strokeWidth = 2f,
                        shadowBlur = 18f,
                        shadowColor = 0xAA000000L,
                        tiltX = 6f,
                        tiltY = -8f,
                        text = "CREATIVE\nSTUDIO",
                        fontFamily = "montserrat",
                        fontSize = 42f,
                        fontWeight = 800,
                    ),
                    DesignNode(
                        id = "sp_3",
                        frameId = "frame_post",
                        type = LayerType.ICON,
                        name = "Badge Kilau",
                        x = 32f,
                        y = 40f,
                        width = 56f,
                        height = 56f,
                        zIndex = 3,
                        fillColor = 0xFFFBBF24L,
                        iconName = "sparkles",
                        iconStyle = IconStyleVariant.DUOTONE,
                        badgeShape = BadgeShape.CIRCLE,
                    ),
                )
            },
        ),
        StarterProjectTemplate(
            id = "tpl_blank",
            title = "Kanvas Kosong Figma",
            subtitle = "Mulai dari nol dengan frame bersih",
            category = ProjectCategory.CUSTOM,
            canvasPreset = "Mobile 360×640",
            accentHex = 0xFF94A3B8L,
            buildFrames = {
                listOf(
                    DesignFrame(
                        id = "frame_1",
                        name = "Frame 1",
                        x = 40f,
                        y = 40f,
                        width = 360f,
                        height = 640f,
                        backgroundColor = 0xFFFFFFFFL,
                        cornerRadius = 24f,
                    )
                )
            },
            buildNodes = { emptyList() },
        ),
    )
}
