package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BadgeShape
import com.example.data.model.IconStyleVariant
import com.example.data.templates.IconCategory
import com.example.data.templates.IconPackTemplate
import com.example.data.templates.UiIconCatalog
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent

private val iconSwatches = listOf(
    0xFF2DD4BFL to 0xFF3B82F6L,
    0xFF818CF8L to 0xFFF472B6L,
    0xFFF59E0BL to 0xFFEF4444L,
    0xFF10B981L to 0xFF06B6D4L,
    0xFF0F172AL to 0xFF334155L,
)

@Composable
fun UiIconStudioPanel(
    onInsertIcon: (iconId: String, style: IconStyleVariant, badgeShape: BadgeShape, primary: Long, gradEnd: Long) -> Unit,
    onInsertIconPack: (IconPackTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(IconCategory.ALL) }
    var selectedStyle by remember { mutableStateOf(IconStyleVariant.SQUIRCLE_BADGE) }
    var selectedBadge by remember { mutableStateOf(BadgeShape.SQUIRCLE) }
    var selectedPrimary by remember { mutableLongStateOf(iconSwatches.first().first) }
    var selectedGradEnd by remember { mutableLongStateOf(iconSwatches.first().second) }

    val filteredIcons = remember(search, selectedCategory) {
        UiIconCatalog.icons.filter { icon ->
            (selectedCategory == IconCategory.ALL || icon.category == selectedCategory) &&
                (search.isBlank() || icon.label.contains(search, ignoreCase = true) || icon.id.contains(search, ignoreCase = true))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1-Tap UI Icon Pack Templates
        Text(
            text = "Paket Template Ikon UI (1-Ketuk)",
            style = MaterialTheme.typography.labelMedium,
            color = CyanAccent,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(UiIconCatalog.iconPacks, key = { it.id }) { pack ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = StudioSurfaceElevated),
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(176.dp)
                        .clickable { onInsertIconPack(pack) }
                        .testTag("icon_pack_${pack.id}"),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pack.iconIds.take(3).forEach { id ->
                                val def = UiIconCatalog.findIcon(id)
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Brush.linearGradient(listOf(Color(pack.primaryColor), Color(pack.gradientEnd)))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(def.filled, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        Text(pack.title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(pack.subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Style + Badge + Color Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari ikon UI...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                iconSwatches.forEach { (c1, c2) ->
                    val active = c1 == selectedPrimary
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(c1), Color(c2))))
                            .clickable {
                                selectedPrimary = c1
                                selectedGradEnd = c2
                            }
                            .let {
                                if (active) it.padding(2.dp) else it
                            }
                    )
                }
            }
        }

        // Style Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(IconStyleVariant.entries) { style ->
                val active = style == selectedStyle
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) CyanAccent.copy(alpha = 0.2f) else StudioSurfaceElevated,
                    border = BorderStroke(1.dp, if (active) CyanAccent else StudioBorder),
                    modifier = Modifier.clickable {
                        selectedStyle = style
                        selectedBadge = when (style) {
                            IconStyleVariant.SQUIRCLE_BADGE, IconStyleVariant.GLASS_TILE -> BadgeShape.SQUIRCLE
                            IconStyleVariant.DUOTONE -> BadgeShape.CIRCLE
                            else -> BadgeShape.NONE
                        }
                    },
                ) {
                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) CyanAccent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            items(IconCategory.entries) { cat ->
                val active = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) VioletAccent.copy(alpha = 0.2f) else StudioSurface,
                    border = BorderStroke(1.dp, if (active) VioletAccent else StudioBorder),
                    modifier = Modifier.clickable { selectedCategory = cat },
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) VioletAccent else TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Icon Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 68.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
        ) {
            items(filteredIcons, key = { it.id }) { iconDef ->
                val vector = if (selectedStyle == IconStyleVariant.FILLED || selectedStyle == IconStyleVariant.SQUIRCLE_BADGE) {
                    iconDef.filled
                } else iconDef.outlined

                Surface(
                    color = StudioSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier
                        .clickable {
                            onInsertIcon(
                                iconDef.id,
                                selectedStyle,
                                selectedBadge,
                                selectedPrimary,
                                selectedGradEnd,
                            )
                        }
                        .testTag("ui_icon_${iconDef.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selectedBadge != BadgeShape.NONE)
                                        Brush.linearGradient(listOf(Color(selectedPrimary), Color(selectedGradEnd)))
                                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = vector,
                                contentDescription = iconDef.label,
                                tint = if (selectedBadge != BadgeShape.NONE) Color.White else Color(selectedPrimary),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = iconDef.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
