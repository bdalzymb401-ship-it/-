package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatTextdirectionLToR
import androidx.compose.material.icons.rounded.FormatTextdirectionRToL
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLang
import com.example.i18n.LocalAppLang
import com.example.i18n.LocalAppStrings
import com.example.model.AppProject
import com.example.model.AvailableIcons
import com.example.model.ComponentCategory
import com.example.model.ComponentStyle
import com.example.model.ComponentType
import com.example.model.UiComponent
import com.example.ui.components.DevicePreviewFrame
import com.example.ui.components.resolveBuilderIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuilderStudioScreen(
    project: AppProject?,
    activeScreenIndex: Int,
    selectedComponentId: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    isSaving: Boolean,
    onSelectScreen: (Int) -> Unit,
    onAddScreen: (ar: String, en: String, route: String) -> Unit,
    onDeleteActiveScreen: () -> Unit,
    onToggleDarkPreview: () -> Unit,
    onToggleRtlPreview: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSelectComponent: (String?) -> Unit,
    onAddComponent: (ComponentType) -> Unit,
    onUpdateComponent: (UiComponent) -> Unit,
    onMoveComponent: (String, Int) -> Unit,
    onDuplicateComponent: (String) -> Unit,
    onDeleteComponent: (String) -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLang.current

    if (project == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                Text(strings.builderEmptyTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(strings.builderEmptySubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onGoHome, shape = RoundedCornerShape(14.dp)) {
                    Text(strings.navHome)
                }
            }
        }
        return
    }

    val safeIndex = activeScreenIndex.coerceIn(0, (project.screens.size - 1).coerceAtLeast(0))
    val activeScreen = project.screens.getOrNull(safeIndex)
    val selectedComponent = activeScreen?.components?.firstOrNull { it.id == selectedComponentId }

    var showLayers by remember { mutableStateOf(false) }
    var showAddWidgetSheet by remember { mutableStateOf(false) }
    var showAddScreenSheet by remember { mutableStateOf(false) }
    var showInspectorSheet by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Studio Header Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = project.displayName(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(11.dp), strokeWidth = 1.8.dp)
                                Text(strings.saving, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            } else {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                                Text(strings.savedSynced, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.testTag("builder_undo_button")) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = strings.undo, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.testTag("builder_redo_button")) {
                            Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = strings.redo, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onToggleDarkPreview, modifier = Modifier.testTag("builder_theme_toggle")) {
                            Icon(
                                if (project.darkPreview) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (project.darkPreview) strings.lightPreview else strings.darkPreview,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onToggleRtlPreview, modifier = Modifier.testTag("builder_rtl_toggle")) {
                            Icon(
                                if (project.rtlPreview) Icons.Rounded.FormatTextdirectionRToL else Icons.Rounded.FormatTextdirectionLToR,
                                contentDescription = if (project.rtlPreview) strings.rtlPreview else strings.ltrPreview,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Screens Carousel + Add Screen
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    itemsIndexed(project.screens) { idx, screen ->
                        val active = idx == safeIndex
                        Surface(
                            onClick = { onSelectScreen(idx) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = screen.title(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    if (project.screens.size < 12) {
                        item(key = "add_screen") {
                            Surface(
                                onClick = { showAddScreenSheet = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.testTag("builder_add_screen_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = strings.addScreen, modifier = Modifier.size(16.dp))
                                    Text(strings.addScreen, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    if (project.screens.size > 1) {
                        item(key = "del_screen") {
                            IconButton(onClick = onDeleteActiveScreen) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteScreen, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Mode Switch + Add Widget CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModePill(
                        label = strings.previewMode,
                        icon = Icons.Rounded.PhoneAndroid,
                        selected = !showLayers,
                        onClick = { showLayers = false },
                        modifier = Modifier.weight(1f)
                    )
                    ModePill(
                        label = "${strings.layersMode} (${activeScreen?.components?.size ?: 0})",
                        icon = Icons.Rounded.Layers,
                        selected = showLayers,
                        onClick = { showLayers = true },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showAddWidgetSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("builder_add_widget_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addComponent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Canvas or Layers List
        if (activeScreen != null) {
            if (!showLayers) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "device_frame") {
                        DevicePreviewFrame(
                            screen = activeScreen,
                            palette = project.palette,
                            darkPreview = project.darkPreview,
                            rtlPreview = project.rtlPreview,
                            selectedComponentId = selectedComponentId,
                            onSelectComponent = { id ->
                                onSelectComponent(id)
                                showInspectorSheet = true
                            },
                            emptyTitle = strings.noComponentsYet,
                            emptyHint = strings.tapToAddHint
                        )
                    }

                    // Quick Action Bar for selected widget
                    if (selectedComponent != null) {
                        item(key = "selected_bar") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = selectedComponent.type.title(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row {
                                        IconButton(onClick = { onMoveComponent(selectedComponent.id, -1) }) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = strings.moveUp, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onMoveComponent(selectedComponent.id, 1) }) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = strings.moveDown, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { showInspectorSheet = true }) {
                                            Icon(Icons.Rounded.Tune, contentDescription = strings.inspectorTitle, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                                        }
                                        IconButton(onClick = { onDuplicateComponent(selectedComponent.id) }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = strings.duplicate, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteComponent(selectedComponent.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "bottom_space") { Spacer(Modifier.height(16.dp)) }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeScreen.components.isEmpty()) {
                        item(key = "empty_layers") {
                            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                Text(strings.noComponentsYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        itemsIndexed(activeScreen.components, key = { _, c -> c.id }) { idx, cmp ->
                            val isSelected = cmp.id == selectedComponentId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectComponent(cmp.id)
                                        showInspectorSheet = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(resolveBuilderIcon(cmp.iconKey), contentDescription = null, tint = project.palette.primary, modifier = Modifier.size(18.dp))
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(cmp.type.title(lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        val lbl = cmp.label(lang)
                                        if (lbl.isNotBlank()) {
                                            Text(lbl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { onMoveComponent(cmp.id, -1) }, enabled = idx > 0) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = strings.moveUp, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onMoveComponent(cmp.id, 1) }, enabled = idx < activeScreen.components.lastIndex) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = strings.moveDown, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteComponent(cmp.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Widget Bottom Sheet
    if (showAddWidgetSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddWidgetSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(strings.componentPaletteTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                ComponentCategory.entries.forEach { category ->
                    val catTitle = when (category) {
                        ComponentCategory.LAYOUT -> strings.catLayout
                        ComponentCategory.ACTIONS -> strings.catActions
                        ComponentCategory.INPUTS -> strings.catInputs
                        ComponentCategory.DISPLAY -> strings.catDisplay
                    }
                    val types = ComponentType.entries.filter { it.category == category }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(catTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        types.chunked(2).forEach { rowItems ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowItems.forEach { type ->
                                    Surface(
                                        onClick = {
                                            showAddWidgetSheet = false
                                            onAddComponent(type)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("add_widget_${type.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                            Text(type.title(lang), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Screen Bottom Sheet
    if (showAddScreenSheet) {
        var sAr by remember { mutableStateOf("") }
        var sEn by remember { mutableStateOf("") }
        var sRoute by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showAddScreenSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.newScreenTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = sAr, onValueChange = { sAr = it }, label = { Text(strings.screenNameAr) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = sEn,
                    onValueChange = {
                        sEn = it
                        sRoute = it.lowercase().replace(Regex("[^a-z0-9]"), "_")
                    },
                    label = { Text(strings.screenNameEn) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = sRoute, onValueChange = { sRoute = it }, label = { Text(strings.routeName) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        showAddScreenSheet = false
                        onAddScreen(sAr, sEn, sRoute)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text(strings.addScreen, fontWeight = FontWeight.Bold) }
            }
        }
    }

    // Component Inspector Sheet
    if (showInspectorSheet && selectedComponent != null) {
        ComponentInspectorSheet(
            component = selectedComponent,
            lang = lang,
            onDismiss = { showInspectorSheet = false },
            onSave = { updated ->
                onUpdateComponent(updated)
                showInspectorSheet = false
            },
            onDelete = {
                showInspectorSheet = false
                onDeleteComponent(selectedComponent.id)
            }
        )
    }
}

@Composable
private fun ModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComponentInspectorSheet(
    component: UiComponent,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (UiComponent) -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    var labelAr by remember(component.id) { mutableStateOf(component.labelAr) }
    var labelEn by remember(component.id) { mutableStateOf(component.labelEn) }
    var subAr by remember(component.id) { mutableStateOf(component.subTextAr) }
    var subEn by remember(component.id) { mutableStateOf(component.subTextEn) }
    var iconKey by remember(component.id) { mutableStateOf(component.iconKey) }
    var checked by remember(component.id) { mutableStateOf(component.checked) }
    var progress by remember(component.id) { mutableFloatStateOf(component.progress) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("${strings.inspectorTitle} • ${component.type.title(lang)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                }
            }

            if (component.type != ComponentType.DIVIDER && component.type != ComponentType.SPACER) {
                OutlinedTextField(value = labelAr, onValueChange = { labelAr = it }, label = { Text(strings.labelAr) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = labelEn, onValueChange = { labelEn = it }, label = { Text(strings.labelEn) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subAr, onValueChange = { subAr = it }, label = { Text(strings.subTextAr) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subEn, onValueChange = { subEn = it }, label = { Text(strings.subTextEn) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            }

            if (component.type == ComponentType.TOGGLE_SWITCH) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.checkedLabel, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = checked, onCheckedChange = { checked = it })
                }
            }

            if (component.type == ComponentType.PROGRESS_BAR) {
                Column {
                    Text("${strings.progressLabel}: ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(value = progress, onValueChange = { progress = it }, valueRange = 0.05f..1f)
                }
            }

            Text(strings.iconLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvailableIcons) { key ->
                    val selected = key == iconKey
                    Surface(
                        onClick = { iconKey = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                            Icon(resolveBuilderIcon(key), contentDescription = key, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        onSave(
                            component.copy(
                                labelAr = labelAr,
                                labelEn = labelEn,
                                subTextAr = subAr,
                                subTextEn = subEn,
                                iconKey = iconKey,
                                checked = checked,
                                progress = progress
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text(strings.done, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
