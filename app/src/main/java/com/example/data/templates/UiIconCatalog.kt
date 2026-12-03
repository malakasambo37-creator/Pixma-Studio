package com.example.data.templates

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.BadgeShape
import com.example.data.model.DesignNode
import com.example.data.model.IconStyleVariant
import com.example.data.model.LayerType
import com.example.data.model.ShapeKind
import com.example.data.model.TextAlignOption
import java.util.UUID

enum class IconCategory(val label: String) {
    ALL("Semua"),
    ESSENTIALS("Esensial"),
    MEDIA("Media & Desain"),
    COMMERCE("Finansial"),
    NAVIGATION("Navigasi"),
}

data class UiIconDefinition(
    val id: String,
    val label: String,
    val category: IconCategory,
    val outlined: ImageVector,
    val filled: ImageVector,
)

data class IconPackTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val primaryColor: Long,
    val gradientEnd: Long,
    val style: IconStyleVariant,
    val badgeShape: BadgeShape,
    val iconIds: List<String>,
)

data class UiKitComponentTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val buildNodes: (frameId: String, baseZ: Int) -> List<DesignNode>,
)

object UiIconCatalog {
    val icons: List<UiIconDefinition> = listOf(
        // Essentials
        UiIconDefinition("home", "Home", IconCategory.ESSENTIALS, Icons.Outlined.Home, Icons.Filled.Home),
        UiIconDefinition("search", "Search", IconCategory.ESSENTIALS, Icons.Outlined.Search, Icons.Filled.Search),
        UiIconDefinition("settings", "Settings", IconCategory.ESSENTIALS, Icons.Outlined.Settings, Icons.Filled.Settings),
        UiIconDefinition("user", "Profile", IconCategory.ESSENTIALS, Icons.Outlined.Person, Icons.Filled.Person),
        UiIconDefinition("bell", "Notifikasi", IconCategory.ESSENTIALS, Icons.Outlined.Notifications, Icons.Filled.Notifications),
        UiIconDefinition("heart", "Favorit", IconCategory.ESSENTIALS, Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
        UiIconDefinition("star", "Bintang", IconCategory.ESSENTIALS, Icons.Outlined.StarOutline, Icons.Filled.Star),
        UiIconDefinition("bookmark", "Simpan", IconCategory.ESSENTIALS, Icons.Outlined.BookmarkBorder, Icons.Filled.Bookmark),
        UiIconDefinition("share", "Bagikan", IconCategory.ESSENTIALS, Icons.Outlined.Share, Icons.Filled.Share),
        UiIconDefinition("edit", "Edit", IconCategory.ESSENTIALS, Icons.Outlined.Edit, Icons.Filled.Edit),
        UiIconDefinition("trash", "Hapus", IconCategory.ESSENTIALS, Icons.Outlined.Delete, Icons.Filled.Delete),
        UiIconDefinition("check", "Centang", IconCategory.ESSENTIALS, Icons.Outlined.Check, Icons.Filled.Check),
        UiIconDefinition("close", "Tutup", IconCategory.ESSENTIALS, Icons.Outlined.Close, Icons.Filled.Close),
        UiIconDefinition("plus", "Tambah", IconCategory.ESSENTIALS, Icons.Outlined.Add, Icons.Filled.Add),
        UiIconDefinition("menu", "Menu", IconCategory.ESSENTIALS, Icons.Outlined.Menu, Icons.Filled.Menu),
        UiIconDefinition("verified", "Terverifikasi", IconCategory.ESSENTIALS, Icons.Outlined.Verified, Icons.Filled.Verified),

        // Media & Design
        UiIconDefinition("sparkles", "Kilau AI", IconCategory.MEDIA, Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome),
        UiIconDefinition("palette", "Palet", IconCategory.MEDIA, Icons.Outlined.Palette, Icons.Filled.Palette),
        UiIconDefinition("brush", "Kuas", IconCategory.MEDIA, Icons.Outlined.Brush, Icons.Filled.Brush),
        UiIconDefinition("layers", "Layer", IconCategory.MEDIA, Icons.Outlined.Layers, Icons.Filled.Layers),
        UiIconDefinition("sliders", "Kontrol", IconCategory.MEDIA, Icons.Outlined.Tune, Icons.Filled.Tune),
        UiIconDefinition("camera", "Kamera", IconCategory.MEDIA, Icons.Outlined.CameraAlt, Icons.Filled.CameraAlt),
        UiIconDefinition("image", "Galeri", IconCategory.MEDIA, Icons.Outlined.Image, Icons.Filled.Image),
        UiIconDefinition("play", "Putar", IconCategory.MEDIA, Icons.Outlined.PlayArrow, Icons.Filled.PlayArrow),
        UiIconDefinition("pause", "Jeda", IconCategory.MEDIA, Icons.Outlined.Pause, Icons.Filled.Pause),
        UiIconDefinition("music", "Audio", IconCategory.MEDIA, Icons.Outlined.MusicNote, Icons.Filled.MusicNote),

        // Commerce & Finance
        UiIconDefinition("wallet", "Dompet", IconCategory.COMMERCE, Icons.Outlined.AccountBalanceWallet, Icons.Filled.AccountBalanceWallet),
        UiIconDefinition("card", "Kartu", IconCategory.COMMERCE, Icons.Outlined.CreditCard, Icons.Filled.CreditCard),
        UiIconDefinition("cart", "Keranjang", IconCategory.COMMERCE, Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart),
        UiIconDefinition("bag", "Belanja", IconCategory.COMMERCE, Icons.Outlined.ShoppingBag, Icons.Filled.ShoppingBag),
        UiIconDefinition("tag", "Promo", IconCategory.COMMERCE, Icons.Outlined.LocalOffer, Icons.Filled.LocalOffer),
        UiIconDefinition("trend", "Grafik", IconCategory.COMMERCE, Icons.Outlined.TrendingUp, Icons.Filled.TrendingUp),
        UiIconDefinition("shield", "Keamanan", IconCategory.COMMERCE, Icons.Outlined.Shield, Icons.Filled.Shield),

        // Navigation & System
        UiIconDefinition("arrow_left", "Kembali", IconCategory.NAVIGATION, Icons.AutoMirrored.Outlined.ArrowBack, Icons.AutoMirrored.Filled.ArrowBack),
        UiIconDefinition("arrow_right", "Lanjut", IconCategory.NAVIGATION, Icons.AutoMirrored.Outlined.ArrowForward, Icons.AutoMirrored.Filled.ArrowForward),
        UiIconDefinition("send", "Kirim", IconCategory.NAVIGATION, Icons.AutoMirrored.Outlined.Send, Icons.AutoMirrored.Filled.Send),
        UiIconDefinition("compass", "Jelajah", IconCategory.NAVIGATION, Icons.Outlined.Explore, Icons.Filled.Explore),
        UiIconDefinition("pin", "Lokasi", IconCategory.NAVIGATION, Icons.Outlined.Place, Icons.Filled.Place),
        UiIconDefinition("globe", "Web", IconCategory.NAVIGATION, Icons.Outlined.Public, Icons.Filled.Public),
        UiIconDefinition("wifi", "Wi-Fi", IconCategory.NAVIGATION, Icons.Outlined.Wifi, Icons.Filled.Wifi),
        UiIconDefinition("battery", "Baterai", IconCategory.NAVIGATION, Icons.Outlined.BatteryFull, Icons.Filled.BatteryFull),
        UiIconDefinition("lock", "Kunci", IconCategory.NAVIGATION, Icons.Outlined.Lock, Icons.Filled.Lock),
        UiIconDefinition("cloud", "Cloud", IconCategory.NAVIGATION, Icons.Outlined.Cloud, Icons.Filled.Cloud),
    )

    fun findIcon(id: String): UiIconDefinition =
        icons.firstOrNull { it.id == id } ?: icons.first()

    val iconPacks: List<IconPackTemplate> = listOf(
        IconPackTemplate(
            id = "pack_fintech",
            title = "Fintech Icon Set",
            subtitle = "6 ikon keuangan gaya Squircle Cyan",
            primaryColor = 0xFF0EA5E9L,
            gradientEnd = 0xFF2DD4BFL,
            style = IconStyleVariant.SQUIRCLE_BADGE,
            badgeShape = BadgeShape.SQUIRCLE,
            iconIds = listOf("wallet", "card", "trend", "shield", "send", "lock"),
        ),
        IconPackTemplate(
            id = "pack_social",
            title = "Social Nav Bar",
            subtitle = "6 ikon navigasi gaya Duotone Violet",
            primaryColor = 0xFF818CF8L,
            gradientEnd = 0xFFF472B6L,
            style = IconStyleVariant.DUOTONE,
            badgeShape = BadgeShape.CIRCLE,
            iconIds = listOf("home", "search", "heart", "bell", "bookmark", "user"),
        ),
        IconPackTemplate(
            id = "pack_media",
            title = "Media Studio Pack",
            subtitle = "6 ikon kreatif gaya Glass Tile",
            primaryColor = 0xFFF472B6L,
            gradientEnd = 0xFFFB923CL,
            style = IconStyleVariant.GLASS_TILE,
            badgeShape = BadgeShape.SQUIRCLE,
            iconIds = listOf("sparkles", "palette", "layers", "camera", "play", "music"),
        ),
        IconPackTemplate(
            id = "pack_commerce",
            title = "E-Commerce Badges",
            subtitle = "6 ikon toko gaya Filled Hexagon",
            primaryColor = 0xFF10B981L,
            gradientEnd = 0xFF14B8A6L,
            style = IconStyleVariant.FILLED,
            badgeShape = BadgeShape.HEXAGON,
            iconIds = listOf("bag", "cart", "tag", "star", "verified", "share"),
        ),
    )

    val uiKitComponents: List<UiKitComponentTemplate> = listOf(
        UiKitComponentTemplate(
            id = "comp_cta_button",
            title = "Tombol CTA Primer",
            subtitle = "Tombol gradien siap prototipe",
        ) { frameId, baseZ ->
            val groupId = "comp_${UUID.randomUUID().toString().take(8)}"
            listOf(
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.SHAPE,
                    name = "CTA Background",
                    x = 40f,
                    y = 280f,
                    width = 280f,
                    height = 54f,
                    zIndex = baseZ,
                    fillColor = 0xFF0EA5E9L,
                    fillGradientEnd = 0xFF818CF8L,
                    useGradient = true,
                    cornerRadius = 16f,
                    shadowBlur = 14f,
                    shadowColor = 0x550EA5E9L,
                    shapeKind = ShapeKind.ROUNDED_RECT,
                    componentGroupId = groupId,
                ),
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.TEXT,
                    name = "CTA Label",
                    x = 60f,
                    y = 294f,
                    width = 240f,
                    height = 28f,
                    zIndex = baseZ + 1,
                    fillColor = 0xFFFFFFFFL,
                    text = "Mulai Sekarang",
                    fontFamily = "space_grotesk",
                    fontSize = 17f,
                    fontWeight = 700,
                    textAlign = TextAlignOption.CENTER,
                    componentGroupId = groupId,
                ),
            )
        },
        UiKitComponentTemplate(
            id = "comp_metric_card",
            title = "Kartu Statistik UI",
            subtitle = "Kartu metrik dengan ikon & angka",
        ) { frameId, baseZ ->
            val groupId = "comp_${UUID.randomUUID().toString().take(8)}"
            listOf(
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.SHAPE,
                    name = "Card Container",
                    x = 24f,
                    y = 140f,
                    width = 312f,
                    height = 128f,
                    zIndex = baseZ,
                    fillColor = 0xFF1E293BL,
                    strokeColor = 0xFF334155L,
                    strokeWidth = 2f,
                    cornerRadius = 20f,
                    shadowBlur = 16f,
                    shapeKind = ShapeKind.ROUNDED_RECT,
                    componentGroupId = groupId,
                ),
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.ICON,
                    name = "Card Icon",
                    x = 42f,
                    y = 162f,
                    width = 52f,
                    height = 52f,
                    zIndex = baseZ + 1,
                    fillColor = 0xFF2DD4BFL,
                    fillGradientEnd = 0xFF3B82F6L,
                    useGradient = true,
                    iconName = "trend",
                    iconStyle = IconStyleVariant.SQUIRCLE_BADGE,
                    badgeShape = BadgeShape.SQUIRCLE,
                    componentGroupId = groupId,
                ),
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.TEXT,
                    name = "Metric Label",
                    x = 110f,
                    y = 164f,
                    width = 200f,
                    height = 24f,
                    zIndex = baseZ + 2,
                    fillColor = 0xFF94A3B8L,
                    text = "Pertumbuhan Bulanan",
                    fontSize = 13f,
                    fontWeight = 500,
                    componentGroupId = groupId,
                ),
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.TEXT,
                    name = "Metric Value",
                    x = 110f,
                    y = 192f,
                    width = 200f,
                    height = 38f,
                    zIndex = baseZ + 3,
                    fillColor = 0xFFFFFFFFL,
                    text = "+148.5%",
                    fontFamily = "space_grotesk",
                    fontSize = 26f,
                    fontWeight = 700,
                    componentGroupId = groupId,
                ),
            )
        },
        UiKitComponentTemplate(
            id = "comp_input_field",
            title = "Kolom Input Modern",
            subtitle = "Input pencarian dengan ikon",
        ) { frameId, baseZ ->
            val groupId = "comp_${UUID.randomUUID().toString().take(8)}"
            listOf(
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.SHAPE,
                    name = "Input Box",
                    x = 24f,
                    y = 88f,
                    width = 312f,
                    height = 52f,
                    zIndex = baseZ,
                    fillColor = 0xFFF1F5F9L,
                    strokeColor = 0xFFCBD5E1L,
                    strokeWidth = 1.5f,
                    cornerRadius = 14f,
                    shapeKind = ShapeKind.ROUNDED_RECT,
                    componentGroupId = groupId,
                ),
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.ICON,
                    name = "Search Icon",
                    x = 38f,
                    y = 100f,
                    width = 28f,
                    height = 28f,
                    zIndex = baseZ + 1,
                    fillColor = 0xFF64748BL,
                    iconName = "search",
                    iconStyle = IconStyleVariant.OUTLINE,
                    badgeShape = BadgeShape.NONE,
                    componentGroupId = groupId,
                ),
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.TEXT,
                    name = "Placeholder",
                    x = 76f,
                    y = 103f,
                    width = 230f,
                    height = 24f,
                    zIndex = baseZ + 2,
                    fillColor = 0xFF64748BL,
                    text = "Cari komponen atau ikon...",
                    fontSize = 14f,
                    fontWeight = 400,
                    componentGroupId = groupId,
                ),
            )
        },
        UiKitComponentTemplate(
            id = "comp_bottom_nav",
            title = "Bottom Navigation Bar",
            subtitle = "4 ikon navigasi aplikasi mobile",
        ) { frameId, baseZ ->
            val groupId = "comp_${UUID.randomUUID().toString().take(8)}"
            val bar = DesignNode(
                id = "node_${UUID.randomUUID().toString().take(8)}",
                frameId = frameId,
                type = LayerType.SHAPE,
                name = "Nav Container",
                x = 16f,
                y = 556f,
                width = 328f,
                height = 64f,
                zIndex = baseZ,
                fillColor = 0xFF0F172AL,
                cornerRadius = 22f,
                shadowBlur = 18f,
                shapeKind = ShapeKind.ROUNDED_RECT,
                componentGroupId = groupId,
            )
            val navIcons = listOf("home", "compass", "layers", "user")
            val iconNodes = navIcons.mapIndexed { idx, iconKey ->
                DesignNode(
                    id = "node_${UUID.randomUUID().toString().take(8)}",
                    frameId = frameId,
                    type = LayerType.ICON,
                    name = "Nav $iconKey",
                    x = 46f + idx * 78f,
                    y = 572f,
                    width = 32f,
                    height = 32f,
                    zIndex = baseZ + 1 + idx,
                    fillColor = if (idx == 0) 0xFF2DD4BFL else 0xFF94A3B8L,
                    iconName = iconKey,
                    iconStyle = if (idx == 0) IconStyleVariant.FILLED else IconStyleVariant.OUTLINE,
                    badgeShape = BadgeShape.NONE,
                    componentGroupId = groupId,
                )
            }
            listOf(bar) + iconNodes
        },
    )
}
