package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLang
import com.example.model.ComponentType
import com.example.model.PreviewPalette
import com.example.model.UiComponent
import com.example.model.UiScreen

@Composable
fun DevicePreviewFrame(
    screen: UiScreen,
    palette: PreviewPalette,
    darkPreview: Boolean,
    rtlPreview: Boolean,
    selectedComponentId: String?,
    onSelectComponent: (String) -> Unit,
    emptyTitle: String,
    emptyHint: String,
    modifier: Modifier = Modifier
) {
    val bg = if (darkPreview) Color(0xFF0A0F1C) else Color(0xFFF6F8FC)
    val surface = if (darkPreview) Color(0xFF131B2E) else Color(0xFFFFFFFF)
    val surfaceMuted = if (darkPreview) Color(0xFF1C263E) else Color(0xFFEEF2F8)
    val onBg = if (darkPreview) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val onMuted = if (darkPreview) Color(0xFF94A3B8) else Color(0xFF64748B)
    val outline = if (darkPreview) Color(0xFF283553) else Color(0xFFD6DFEE)
    val previewLang = if (rtlPreview) AppLang.AR else AppLang.EN
    val layoutDir = if (rtlPreview) LayoutDirection.Rtl else LayoutDirection.Ltr

    val topBar = screen.components.firstOrNull { it.type == ComponentType.TOP_BAR }
    val bottomNav = screen.components.firstOrNull { it.type == ComponentType.BOTTOM_NAV }
    val bodyComponents = screen.components.filter {
        it.type != ComponentType.TOP_BAR && it.type != ComponentType.BOTTOM_NAV
    }

    // Refined bezel phone container
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 3.dp,
                brush = Brush.linearGradient(
                    listOf(
                        palette.primary.copy(alpha = 0.55f),
                        Color(0xFF2A3656),
                        palette.secondary.copy(alpha = 0.45f)
                    )
                ),
                shape = RoundedCornerShape(34.dp)
            ),
        shape = RoundedCornerShape(34.dp),
        color = bg,
        tonalElevation = 8.dp
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Status bar + notch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "9:41",
                        color = onBg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (darkPreview) Color.Black else Color(0xFF1E293B))
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = onBg, modifier = Modifier.size(12.dp))
                        Icon(Icons.Rounded.Wifi, contentDescription = null, tint = onBg, modifier = Modifier.size(12.dp))
                        Icon(Icons.Rounded.BatteryFull, contentDescription = null, tint = onBg, modifier = Modifier.size(13.dp))
                    }
                }

                // Top Bar if present
                if (topBar != null) {
                    SelectableWidgetWrapper(
                        selected = selectedComponentId == topBar.id,
                        accent = palette.primary,
                        onClick = { onSelectComponent(topBar.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(surface.copy(alpha = 0.9f))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.primary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = resolveBuilderIcon(topBar.iconKey),
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = topBar.label(previewLang).ifBlank { screen.title(previewLang) },
                                    color = onBg,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = topBar.subText(previewLang)
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        color = onMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Body Canvas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bodyComponents.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(emptyTitle, color = onBg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(emptyHint, color = onMuted, fontSize = 12.sp)
                        }
                    } else {
                        bodyComponents.forEach { cmp ->
                            SelectableWidgetWrapper(
                                selected = selectedComponentId == cmp.id,
                                accent = palette.primary,
                                onClick = { onSelectComponent(cmp.id) }
                            ) {
                                PreviewWidgetItem(
                                    cmp = cmp,
                                    lang = previewLang,
                                    palette = palette,
                                    darkPreview = darkPreview,
                                    surface = surface,
                                    surfaceMuted = surfaceMuted,
                                    onBg = onBg,
                                    onMuted = onMuted,
                                    outline = outline
                                )
                            }
                        }
                    }
                }

                // Bottom Nav if present
                if (bottomNav != null) {
                    SelectableWidgetWrapper(
                        selected = selectedComponentId == bottomNav.id,
                        accent = palette.primary,
                        onClick = { onSelectComponent(bottomNav.id) }
                    ) {
                        var activeNav by remember(bottomNav.id) { mutableIntStateOf(0) }
                        val tabs = bottomNav.label(previewLang)
                            .split("،", ",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .take(4)
                            .ifEmpty { listOf("Home", "Explore", "Saved", "Profile") }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(surface)
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                val isActive = activeNav == idx
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { activeNav = idx }
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isActive) palette.primary.copy(alpha = 0.2f) else Color.Transparent)
                                            .padding(horizontal = 12.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Circle,
                                            contentDescription = null,
                                            tint = if (isActive) palette.primary else onMuted,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        color = if (isActive) palette.primary else onMuted,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Gesture indicator pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(onMuted.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectableWidgetWrapper(
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else Color.Transparent,
        label = "widgetSelection"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(if (selected) 2.dp else 0.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(if (selected) 3.dp else 0.dp)
    ) {
        content()
    }
}

@Composable
private fun PreviewWidgetItem(
    cmp: UiComponent,
    lang: AppLang,
    palette: PreviewPalette,
    darkPreview: Boolean,
    surface: Color,
    surfaceMuted: Color,
    onBg: Color,
    onMuted: Color,
    outline: Color
) {
    val title = cmp.label(lang)
    val sub = cmp.subText(lang)

    when (cmp.type) {
        ComponentType.HERO_BANNER -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(palette.primary, palette.secondary)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        resolveBuilderIcon(cmp.iconKey),
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (sub.isNotBlank()) {
                        Text(sub, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
            }
        }
        ComponentType.HEADLINE -> {
            Text(
                text = title,
                color = onBg,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
        ComponentType.BODY_TEXT -> {
            Text(text = title, color = onMuted, fontSize = 12.5.sp, lineHeight = 18.sp)
        }
        ComponentType.PRIMARY_BUTTON -> {
            Button(
                onClick = {},
                enabled = false,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = palette.primary,
                    disabledContentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(resolveBuilderIcon(cmp.iconKey), contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
        ComponentType.OUTLINED_BUTTON -> {
            OutlinedButton(
                onClick = {},
                enabled = false,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, palette.primary),
                colors = ButtonDefaults.outlinedButtonColors(disabledContentColor = palette.primary),
                contentPadding = PaddingValues(vertical = 11.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
        ComponentType.FEATURE_CARD -> {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                border = BorderStroke(1.dp, outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (darkPreview) palette.containerDark else palette.containerLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(resolveBuilderIcon(cmp.iconKey), contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, color = onBg, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        if (sub.isNotBlank()) {
                            Text(sub, color = onMuted, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
        ComponentType.STAT_ROW -> {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(title, sub.ifBlank { "98%" }).forEachIndexed { idx, value ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = surface,
                        border = BorderStroke(1.dp, outline)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == 0) palette.primary else palette.secondary)
                            )
                            Text(value, color = onBg, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
        ComponentType.LIST_ITEM -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = surface,
                border = BorderStroke(1.dp, outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(surfaceMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(resolveBuilderIcon(cmp.iconKey), contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(title, color = onBg, fontWeight = FontWeight.Medium, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (sub.isNotBlank()) {
                            Text(sub, color = onMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        ComponentType.TEXT_FIELD -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = surfaceMuted,
                border = BorderStroke(1.dp, outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(resolveBuilderIcon(cmp.iconKey), contentDescription = null, tint = onMuted, modifier = Modifier.size(16.dp))
                    Text(title, color = onMuted, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        ComponentType.TOGGLE_SWITCH -> {
            var checked by remember(cmp.id, cmp.checked) { mutableStateOf(cmp.checked) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = onBg, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    if (sub.isNotBlank()) Text(sub, color = onMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.primary)
                )
            }
        }
        ComponentType.CHIP_ROW -> {
            val chips = title.split("،", ",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("All", "New") }
            var activeIdx by remember(cmp.id) { mutableIntStateOf(0) }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(chips) { idx, label ->
                    val selected = idx == activeIdx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) palette.primary else surfaceMuted,
                        modifier = Modifier.clickable { activeIdx = idx }
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else onBg,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
        ComponentType.PROGRESS_BAR -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(title, color = onBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(sub.ifBlank { "${(cmp.progress * 100).toInt()}%" }, color = palette.primary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { cmp.progress },
                    color = palette.primary,
                    trackColor = surfaceMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
        ComponentType.DIVIDER -> {
            HorizontalDivider(color = outline, modifier = Modifier.padding(vertical = 4.dp))
        }
        ComponentType.SPACER -> {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .border(1.dp, outline.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            )
        }
        else -> Unit
    }
}
