/*
 * Copyright (C) 2025 Kaori
 */

package com.kaori.circletosearch.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kaori.circletosearch.R
import com.kaori.circletosearch.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverlaySettingsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val configManager = remember(context) { OverlayConfigurationManager(context) }
    var config by remember { mutableStateOf(configManager.getConfig()) }

    fun updateConfig(newConfig: OverlayConfig) {
        config = newConfig
        configManager.saveConfig(newConfig)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_overlay_settings),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { updateConfig(OverlayConfig()) }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_reset)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionHeader(stringResource(R.string.general))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column {
                    SettingsToggleItem(
                        title = stringResource(R.string.overlay_setting_enable_title),
                        subtitle = stringResource(R.string.overlay_setting_enable_subtitle),
                        icon = Icons.Default.Layers,
                        checked = config.isEnabled,
                        onCheckedChange = { updateConfig(config.copy(isEnabled = it)) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsToggleItem(
                        title = stringResource(R.string.overlay_setting_landscape_title),
                        subtitle = stringResource(R.string.overlay_setting_landscape_subtitle),
                        icon = Icons.Default.ScreenRotation,
                        checked = config.isEnabledInLandscape,
                        onCheckedChange = { updateConfig(config.copy(isEnabledInLandscape = it)) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsToggleItem(
                        title = stringResource(R.string.overlay_setting_show_title),
                        subtitle = stringResource(R.string.overlay_setting_show_subtitle),
                        icon = Icons.Default.Visibility,
                        checked = config.isVisible,
                        onCheckedChange = { updateConfig(config.copy(isVisible = it)) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsSectionHeader(
                    title = stringResource(R.string.section_overlays),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = {
                        val segments = config.segments.toMutableList()
                        segments.add(OverlaySegment(xOffset = 300))
                        updateConfig(config.copy(segments = segments))
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_add_overlay))
                }
            }

            if (config.segments.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.label_no_overlays),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            config.segments.forEachIndexed { index, segment ->
                SegmentEditorItem(
                    index = index,
                    segment = segment,
                    isExpanded = config.activeSegmentIndex == index,
                    onExpandToggle = {
                        val nextIndex = if (config.activeSegmentIndex == index) -1 else index
                        updateConfig(config.copy(activeSegmentIndex = nextIndex))
                    },
                    onUpdate = { updatedSegment ->
                        val segments = config.segments.toMutableList()
                        segments[index] = updatedSegment
                        updateConfig(config.copy(segments = segments))
                    },
                    onDelete = {
                        val segments = config.segments.toMutableList()
                        segments.removeAt(index)
                        val nextActiveIndex = when {
                            config.activeSegmentIndex == index -> -1
                            config.activeSegmentIndex > index -> config.activeSegmentIndex - 1
                            else -> config.activeSegmentIndex
                        }
                        updateConfig(
                            config.copy(
                                segments = segments,
                                activeSegmentIndex = nextActiveIndex
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SegmentEditorItem(
    index: Int,
    segment: OverlaySegment,
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    onUpdate: (OverlaySegment) -> Unit,
    onDelete: () -> Unit
) {
    var showGestureDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val metrics = context.resources.displayMetrics
    val maxWidth = metrics.widthPixels.toFloat().coerceAtLeast(10f)
    val maxHeight = metrics.heightPixels.toFloat().coerceAtLeast(10f)
    val maxX = (maxWidth - segment.width).coerceAtLeast(1f)
    val maxY = (maxHeight - segment.height).coerceAtLeast(1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onExpandToggle)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (index + 1).toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_overlay_number, index + 1),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(
                            R.string.label_segment_size,
                            segment.width,
                            segment.height
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Default.ExpandLess
                    } else {
                        Icons.Default.ExpandMore
                    },
                    contentDescription = stringResource(
                        if (isExpanded) R.string.cd_collapse else R.string.cd_expand
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SliderSetting(
                        label = stringResource(R.string.label_x_position),
                        value = segment.xOffset,
                        valueRange = 0f..maxX,
                        onValueChange = { onUpdate(segment.copy(xOffset = it)) }
                    )
                    SliderSetting(
                        label = stringResource(R.string.label_y_position),
                        value = segment.yOffset,
                        valueRange = 0f..maxY,
                        onValueChange = { onUpdate(segment.copy(yOffset = it)) }
                    )
                    SliderSetting(
                        label = stringResource(R.string.label_width),
                        value = segment.width,
                        valueRange = 10f..maxWidth,
                        onValueChange = { onUpdate(segment.copy(width = it)) }
                    )
                    SliderSetting(
                        label = stringResource(R.string.label_height),
                        value = segment.height,
                        valueRange = 10f..maxHeight,
                        onValueChange = { onUpdate(segment.copy(height = it)) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Surface(
                        onClick = { showGestureDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        ListItem(
                            headlineContent = {
                                Text(stringResource(R.string.section_gestures))
                            },
                            supportingContent = {
                                Text(stringResource(R.string.gestures_subtitle))
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Default.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingContent = {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = Color.Transparent
                            )
                        )
                    }

                    val configuredGestures = segment.gestures.entries
                        .filter { it.value != ActionType.NONE }
                        .take(3)
                    if (configuredGestures.isEmpty()) {
                        Text(
                            text = stringResource(R.string.label_no_gestures),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            configuredGestures.forEach { (gesture, action) ->
                                Text(
                                    text = "${gesture.getFriendlyName(context)}: ${action.getFriendlyName(context)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGestureDialog) {
        GestureConfigDialog(
            segment = segment,
            onDismiss = { showGestureDialog = false },
            onUpdate = onUpdate
        )
    }
}

@Composable
private fun SliderSetting(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit
) {
    val safeValue = value.toFloat().coerceIn(valueRange.start, valueRange.endInclusive)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = stringResource(R.string.label_value_pixels, safeValue.toInt()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        Slider(
            value = safeValue,
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun GestureConfigDialog(
    segment: OverlaySegment,
    onDismiss: () -> Unit,
    onUpdate: (OverlaySegment) -> Unit
) {
    var showAppPicker by remember { mutableStateOf<GestureType?>(null) }
    val context = LocalContext.current

    if (showAppPicker != null) {
        AppPickerDialog(
            onDismiss = { showAppPicker = null },
            onAppSelected = { packageName ->
                val gesture = showAppPicker
                if (gesture != null) {
                    val gestures = segment.gestures.toMutableMap()
                    gestures[gesture] = ActionType.OPEN_APP
                    val gestureData = segment.gestureData.toMutableMap()
                    gestureData[gesture] = packageName
                    onUpdate(segment.copy(gestures = gestures, gestureData = gestureData))
                    showAppPicker = null
                }
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .fillMaxHeight(0.88f),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.title_configure_gestures),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(R.string.gestures_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                GestureType.values().forEach { gesture ->
                    val currentAction = segment.gestures[gesture] ?: ActionType.NONE
                    var showPicker by remember(gesture) { mutableStateOf(false) }
                    val actionLabel = if (currentAction == ActionType.OPEN_APP) {
                        val packageName = segment.gestureData[gesture]
                        val appName = runCatching {
                            val info = context.packageManager.getApplicationInfo(packageName ?: "", 0)
                            context.packageManager.getApplicationLabel(info).toString()
                        }.getOrDefault(packageName ?: context.getString(R.string.unknown_app))
                        stringResource(R.string.label_open_app, appName)
                    } else {
                        currentAction.getFriendlyName(context)
                    }

                    Text(
                        text = gesture.getFriendlyName(context),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        onClick = { showPicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = getActionIcon(currentAction),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (showPicker) {
                        ActionPickerDialog(
                            currentAction = currentAction,
                            onDismiss = { showPicker = false },
                            onActionSelected = { action ->
                                if (action == ActionType.OPEN_APP) {
                                    showAppPicker = gesture
                                } else {
                                    val gestures = segment.gestures.toMutableMap()
                                    gestures[gesture] = action
                                    onUpdate(segment.copy(gestures = gestures))
                                }
                                showPicker = false
                            }
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionPickerDialog(
    currentAction: ActionType,
    onDismiss: () -> Unit,
    onActionSelected: (ActionType) -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .fillMaxHeight(0.82f),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(R.string.title_select_action),
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(ActionType.values().size) { index ->
                        val action = ActionType.values()[index]
                        val isSelected = action == currentAction
                        Surface(
                            onClick = { onActionSelected(action) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            }
                        ) {
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = action.getFriendlyName(context),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                },
                                leadingContent = {
                                    Icon(
                                        imageVector = getActionIcon(action),
                                        contentDescription = null,
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                },
                                trailingContent = if (isSelected) {
                                    {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = stringResource(R.string.label_selected),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else {
                                    null
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        }
    }
}

fun getActionIcon(action: ActionType): ImageVector = when (action) {
    ActionType.NONE -> Icons.Default.Block
    ActionType.SCREENSHOT -> Icons.Default.Screenshot
    ActionType.FLASHLIGHT -> Icons.Default.FlashlightOn
    ActionType.HOME -> Icons.Default.Home
    ActionType.BACK -> Icons.AutoMirrored.Filled.ArrowBack
    ActionType.RECENTS -> Icons.Default.History
    ActionType.LOCK_SCREEN -> Icons.Default.Lock
    ActionType.OPEN_NOTIFICATIONS -> Icons.Default.Notifications
    ActionType.OPEN_QUICK_SETTINGS -> Icons.Default.Settings
    ActionType.SPLIT_SCREEN -> Icons.Default.VerticalSplit
    ActionType.OPEN_APP -> Icons.Default.Apps
    ActionType.SCROLL_TOP -> Icons.Default.VerticalAlignTop
    ActionType.SCROLL_BOTTOM -> Icons.Default.VerticalAlignBottom
    ActionType.SCREEN_OFF -> Icons.Default.PowerSettingsNew
    ActionType.CTS_AUTO -> Icons.Default.SettingsSuggest
    ActionType.TOGGLE_AUTO_ROTATE -> Icons.Default.ScreenRotation
    ActionType.MEDIA_PLAY_PAUSE -> Icons.Default.PlayArrow
    ActionType.MEDIA_NEXT -> Icons.Default.SkipNext
    ActionType.MEDIA_PREVIOUS -> Icons.Default.SkipPrevious
}

@Composable
fun AppPickerDialog(onDismiss: () -> Unit, onAppSelected: (String) -> Unit) {
    val context = LocalContext.current
    data class AppItem(val label: String, val packageName: String)

    var allApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isEmpty()) {
            allApps
        } else {
            allApps.filter {
                it.label.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val packageManager = context.packageManager
                val apps = packageManager.getInstalledPackages(0).mapNotNull { packageInfo ->
                    if (packageManager.getLaunchIntentForPackage(packageInfo.packageName) != null) {
                        AppItem(
                            label = packageInfo.applicationInfo?.loadLabel(packageManager).toString(),
                            packageName = packageInfo.packageName
                        )
                    } else {
                        null
                    }
                }.sortedBy { it.label.lowercase() }
                allApps = apps
            }
        } finally {
            isLoading = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .fillMaxHeight(0.88f),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(R.string.title_select_app),
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.hint_search_apps)) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredApps.size) { index ->
                            val app = filteredApps[index]
                            Surface(
                                onClick = { onAppSelected(app.packageName) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 64.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.ui.viewinterop.AndroidView(
                                        factory = { ctx ->
                                            android.widget.ImageView(ctx).apply {
                                                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                                            }
                                        },
                                        update = { imageView ->
                                            try {
                                                imageView.setImageDrawable(
                                                    context.packageManager.getApplicationIcon(app.packageName)
                                                )
                                            } catch (_: Exception) {
                                                imageView.setImageResource(android.R.drawable.sym_def_app_icon)
                                            }
                                        },
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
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

@Composable
private fun SettingsSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun SettingsToggleItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) },
        headlineContent = {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        },
        supportingContent = {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingContent = {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        trailingContent = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}
