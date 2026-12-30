package com.nessuno6.snapswipe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.nessuno6.snapswipe.BuildConfig
import com.nessuno6.snapswipe.data.FolderSelection
import com.nessuno6.snapswipe.data.MediaFolder
import com.nessuno6.snapswipe.data.ScreenshotItem
import com.nessuno6.snapswipe.data.SortOrder
import com.nessuno6.snapswipe.ui.oneui.AppIcons
import com.nessuno6.snapswipe.ui.oneui.OneUi
import com.nessuno6.snapswipe.ui.oneui.OneUiDimens
import com.nessuno6.snapswipe.ui.oneui.OneUiShapes
import com.nessuno6.snapswipe.ui.oneui.RecoilKind
import com.nessuno6.snapswipe.ui.oneui.oneUiGlass
import com.nessuno6.snapswipe.ui.oneui.recoilClickable
import com.nessuno6.snapswipe.update.ReleaseInfo
import com.nessuno6.snapswipe.update.UpdateManager
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun m3eSegmentShape(index: Int, count: Int): Shape {
    if (count <= 1) return RoundedCornerShape(24.dp)
    return when (index) {
        0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        count - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
        else -> RoundedCornerShape(6.dp)
    }
}

@Composable
fun SettingsScreen(
    folderSelection: FolderSelection,
    availableFolders: List<MediaFolder>,
    sortOrder: SortOrder,
    useM3Expressive: Boolean,
    updateState: UpdateUiState,
    onSelectFolder: (FolderSelection) -> Unit,
    onSelectSort: (SortOrder) -> Unit,
    onToggleRandom: (Boolean) -> Unit,
    onToggleM3Expressive: (Boolean) -> Unit,
    onRestartSession: () -> Unit,
    onCheckUpdates: () -> Unit,
    onBack: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive
    val context = LocalContext.current
    val hazeState = remember { HazeState() }
    val totalPhotos = remember(availableFolders) { availableFolders.sumOf { it.count } }
    val specificFolders = remember(availableFolders) {
        availableFolders.filterNot { it.bucketName.equals("Screenshots", ignoreCase = true) }
    }
    val lastCheckText = remember(updateState) {
        val ts = UpdateManager.getLastCheckTimestamp(context)
        if (ts <= 0L) "Auto-checks every 24 hours"
        else "Last checked " + SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(ts))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    top = if (isM3E) 76.dp else 74.dp,
                    bottom = 32.dp,
                    start = if (isM3E) 16.dp else OneUiDimens.PageMargin,
                    end = if (isM3E) 16.dp else OneUiDimens.PageMargin,
                ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (isM3E) {
                    Text(
                        text = "Settings",
                        style = OneUi.type.hero,
                        color = cs.onSurface,
                        modifier = Modifier.padding(start = 6.dp, bottom = 4.dp),
                    )
                }

                SectionLabel("Appearance & Mode")
                SettingsGroup {
                    ToggleRow(
                        title = "Material 3 Expressive",
                        subtitle = if (useM3Expressive) "Dynamic colors, M3E icons & springs" else "One UI 9 glass theme",
                        leadingIcon = if (isM3E) AppIcons.palette() else null,
                        checked = useM3Expressive,
                        shape = if (isM3E) m3eSegmentShape(0, 2) else OneUiShapes.TileSmall,
                        onCheckedChange = onToggleM3Expressive,
                    )
                    if (!isM3E) InsetDivider()
                    ToggleRow(
                        title = "Random order",
                        subtitle = if (sortOrder == SortOrder.RANDOM) "Shuffled deck every session" else "Sorted: ${sortOrder.label}",
                        leadingIcon = if (isM3E) AppIcons.shuffle() else null,
                        checked = sortOrder == SortOrder.RANDOM,
                        shape = if (isM3E) m3eSegmentShape(1, 2) else OneUiShapes.TileSmall,
                        onCheckedChange = onToggleRandom,
                    )
                }

                SectionLabel("Source")
                SettingsGroup {
                    SelectableRow(
                        title = FolderSelection.Screenshots.label,
                        leadingIcon = if (isM3E) AppIcons.folder() else null,
                        trailingText = availableFolders
                            .firstOrNull { it.bucketName.equals("Screenshots", ignoreCase = true) }
                            ?.count?.toString(),
                        selected = folderSelection == FolderSelection.Screenshots,
                        shape = if (isM3E) m3eSegmentShape(0, 2) else OneUiShapes.TileSmall,
                        onClick = { onSelectFolder(FolderSelection.Screenshots) },
                    )
                    if (!isM3E) InsetDivider()
                    SelectableRow(
                        title = FolderSelection.AllPhotos.label,
                        leadingIcon = if (isM3E) AppIcons.folder() else null,
                        trailingText = totalPhotos.takeIf { it > 0 }?.toString(),
                        selected = folderSelection == FolderSelection.AllPhotos,
                        shape = if (isM3E) m3eSegmentShape(1, 2) else OneUiShapes.TileSmall,
                        onClick = { onSelectFolder(FolderSelection.AllPhotos) },
                    )
                }

                if (specificFolders.isNotEmpty()) {
                    SectionLabel("Folders on device")
                    SettingsGroup {
                        specificFolders.forEachIndexed { idx, folder ->
                            if (!isM3E && idx > 0) InsetDivider()
                            val target = FolderSelection.Specific(folder.bucketName)
                            SelectableRow(
                                title = folder.bucketName,
                                leadingIcon = if (isM3E) AppIcons.folder() else null,
                                trailingText = folder.count.toString(),
                                selected = folderSelection == target,
                                shape = if (isM3E) m3eSegmentShape(idx, specificFolders.size) else OneUiShapes.TileSmall,
                                onClick = { onSelectFolder(target) },
                            )
                        }
                    }
                }

                SectionLabel("Sort order")
                SettingsGroup {
                    SortOrder.entries.forEachIndexed { idx, option ->
                        if (!isM3E && idx > 0) InsetDivider()
                        SelectableRow(
                            title = option.label,
                            selected = sortOrder == option,
                            shape = if (isM3E) m3eSegmentShape(idx, SortOrder.entries.size) else OneUiShapes.TileSmall,
                            onClick = { onSelectSort(option) },
                        )
                    }
                }

                SectionLabel("Session")
                SettingsGroup {
                    ActionRow(
                        title = if (sortOrder == SortOrder.RANDOM) "Reshuffle & restart" else "Restart swipe session",
                        subtitle = if (sortOrder == SortOrder.RANDOM) "Shuffle items into a new random order" else "Reload items from the beginning",
                        iconRes = AppIcons.refresh(),
                        shape = if (isM3E) m3eSegmentShape(0, 1) else OneUiShapes.TileSmall,
                        onClick = onRestartSession,
                    )
                }

                SectionLabel("About & Updates")
                SettingsGroup {
                    ActionRow(
                        title = "Check for updates",
                        subtitle = when (updateState) {
                            UpdateUiState.Checking -> "Checking GitHub releases…"
                            is UpdateUiState.Available -> "v${updateState.release.versionName} available"
                            UpdateUiState.UpToDate -> "Up to date · v${BuildConfig.VERSION_NAME}"
                            is UpdateUiState.Downloading -> "Downloading ${(updateState.progress * 100).toInt()}%…"
                            is UpdateUiState.ReadyToInstall -> "Ready to install v${updateState.release.versionName}"
                            else -> "v${BuildConfig.VERSION_NAME} · $lastCheckText"
                        },
                        iconRes = AppIcons.download(),
                        accentValue = updateState is UpdateUiState.Available,
                        shape = if (isM3E) m3eSegmentShape(0, 1) else OneUiShapes.TileSmall,
                        onClick = onCheckUpdates,
                    )
                }
            }
        }

        // Top back button / bar
        if (isM3E) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(top = OneUiDimens.TopPillTopOffset, start = 16.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(cs.surfaceContainerHigh)
                    .recoilClickable(RecoilKind.Button, RoundedCornerShape(18.dp), onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(AppIcons.back()),
                    contentDescription = "Back",
                    tint = cs.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(top = OneUiDimens.TopPillTopOffset, start = OneUiDimens.TopPillEndMargin)
                    .height(OneUiDimens.TopPillHeight)
                    .oneUiGlass(hazeState, OneUiShapes.Capsule)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(OneUiDimens.ActionSlot)
                        .clip(OneUiShapes.Capsule)
                        .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(AppIcons.back()),
                        contentDescription = "Back",
                        tint = c.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = "Settings",
                    style = OneUi.type.subpageTitle,
                    color = c.onSurface,
                    modifier = Modifier.padding(start = 4.dp, end = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val c = OneUi.colors
    Text(
        text = text,
        style = OneUi.type.sectionLabel.copy(
            fontWeight = if (c.isM3Expressive) FontWeight.SemiBold else FontWeight.Medium,
        ),
        color = if (c.isM3Expressive) MaterialTheme.colorScheme.primary else c.onSurfaceVariant,
        modifier = Modifier.padding(start = if (c.isM3Expressive) 10.dp else 18.dp),
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    val c = OneUi.colors
    if (c.isM3Expressive) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            content()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(OneUiShapes.Card)
                .background(c.surface),
        ) {
            content()
        }
    }
}

@Composable
private fun InsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        thickness = 0.75.dp,
        color = OneUi.colors.divider,
    )
}

@Composable
private fun M3ELeadingIconBadge(iconRes: Int, highlighted: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) cs.primaryContainer else cs.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (highlighted) cs.onPrimaryContainer else cs.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    shape: Shape,
    leadingIcon: Int? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isM3E) Modifier.clip(shape).background(cs.surfaceContainerLow) else Modifier)
            .height(if (isM3E) 74.dp else OneUiDimens.ListRowDouble)
            .recoilClickable(RecoilKind.List, shape) { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (leadingIcon != null) {
            M3ELeadingIconBadge(iconRes = leadingIcon, highlighted = checked)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = OneUi.type.listPrimary.copy(fontWeight = if (isM3E) FontWeight.Medium else FontWeight.Normal),
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = OneUi.type.listSecondary,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            thumbContent = if (isM3E) {
                {
                    Icon(
                        painter = painterResource(if (checked) AppIcons.check() else AppIcons.close()),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
            } else null,
            colors = if (isM3E) {
                SwitchDefaults.colors(
                    checkedThumbColor = cs.onPrimary,
                    checkedIconColor = cs.primary,
                    checkedTrackColor = cs.primary,
                    uncheckedThumbColor = cs.outline,
                    uncheckedIconColor = cs.surfaceContainerHighest,
                    uncheckedTrackColor = cs.surfaceContainerHighest,
                    uncheckedBorderColor = cs.outline,
                )
            } else {
                SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFFFCFCFF),
                    checkedTrackColor = c.accent,
                    uncheckedThumbColor = c.onSurfaceVariant,
                    uncheckedTrackColor = c.surfaceContainer,
                    uncheckedBorderColor = c.divider,
                )
            },
        )
    }
}

@Composable
private fun SelectableRow(
    title: String,
    selected: Boolean,
    shape: Shape,
    leadingIcon: Int? = null,
    trailingText: String? = null,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isM3E) {
                    Modifier
                        .clip(shape)
                        .background(if (selected) cs.secondaryContainer else cs.surfaceContainerLow)
                } else {
                    Modifier
                }
            )
            .height(if (isM3E) 60.dp else OneUiDimens.ListRowSingle)
            .recoilClickable(RecoilKind.List, shape, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (leadingIcon != null) {
            M3ELeadingIconBadge(iconRes = leadingIcon, highlighted = selected)
        }
        Text(
            text = title,
            style = OneUi.type.listPrimary.copy(fontWeight = if (selected && isM3E) FontWeight.SemiBold else FontWeight.Normal),
            color = when {
                isM3E && selected -> cs.onSecondaryContainer
                !isM3E && selected -> c.accent
                else -> c.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!trailingText.isNullOrBlank()) {
                if (isM3E) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) cs.primary else cs.surfaceContainerHigh)
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = trailingText,
                            style = OneUi.type.caption.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                        )
                    }
                } else {
                    Text(
                        text = trailingText,
                        style = OneUi.type.listSecondary,
                        color = if (selected) c.accent else c.onSurfaceVariant,
                    )
                }
            }
            if (selected) {
                Icon(
                    painter = painterResource(AppIcons.check()),
                    contentDescription = "Selected",
                    tint = if (isM3E) cs.onSecondaryContainer else c.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    title: String,
    subtitle: String,
    iconRes: Int,
    shape: Shape,
    accentValue: Boolean = false,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isM3E) Modifier.clip(shape).background(cs.surfaceContainerLow) else Modifier)
            .height(if (isM3E) 74.dp else OneUiDimens.ListRowDouble)
            .recoilClickable(RecoilKind.List, shape, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isM3E) {
            M3ELeadingIconBadge(iconRes = iconRes, highlighted = accentValue)
        } else {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (accentValue) c.accent else c.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = OneUi.type.listPrimary.copy(fontWeight = if (isM3E) FontWeight.Medium else FontWeight.Normal),
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = OneUi.type.listSecondary,
                color = if (accentValue) c.accent else c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun UpdateAvailableDialog(
    updateState: UpdateUiState,
    onDismiss: () -> Unit,
    onDownloadAndInstall: (ReleaseInfo) -> Unit,
    onInstallReady: (File) -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val release = when (updateState) {
        is UpdateUiState.Available -> updateState.release
        is UpdateUiState.Downloading -> updateState.release
        is UpdateUiState.ReadyToInstall -> updateState.release
        else -> return
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(if (c.isM3Expressive) RoundedCornerShape(32.dp) else OneUiShapes.Panel)
                .background(if (c.isM3Expressive) cs.surfaceContainerHigh else c.surface)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Update available",
                style = OneUi.type.sectionHeader,
                color = c.onSurface,
            )
            Text(
                text = "SnapSwipe v${release.versionName} (current: v${BuildConfig.VERSION_NAME})",
                style = OneUi.type.listSecondary,
                color = c.accent,
            )
            Text(
                text = release.releaseNotes,
                style = OneUi.type.body,
                color = c.onSurfaceVariant,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis,
            )

            if (updateState is UpdateUiState.Downloading) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { updateState.progress },
                        modifier = Modifier.fillMaxWidth().clip(OneUiShapes.Capsule),
                        color = c.accent,
                        trackColor = c.surfaceContainer,
                    )
                    Text(
                        text = "Downloading… ${(updateState.progress * 100).toInt()}%",
                        style = OneUi.type.caption,
                        color = c.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(OneUiShapes.Capsule)
                        .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onDismiss)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Later",
                        style = OneUi.type.button,
                        color = c.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.size(8.dp))
                when (updateState) {
                    is UpdateUiState.Available -> {
                        Box(
                            modifier = Modifier
                                .clip(OneUiShapes.Capsule)
                                .background(if (c.isM3Expressive) cs.primary else c.accent)
                                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule) {
                                    onDownloadAndInstall(release)
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Update now",
                                style = OneUi.type.button,
                                color = if (c.isM3Expressive) cs.onPrimary else Color.White,
                            )
                        }
                    }
                    is UpdateUiState.ReadyToInstall -> {
                        Box(
                            modifier = Modifier
                                .clip(OneUiShapes.Capsule)
                                .background(if (c.isM3Expressive) cs.primary else c.accent)
                                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule) {
                                    onInstallReady(updateState.apkFile)
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Install",
                                style = OneUi.type.button,
                                color = if (c.isM3Expressive) cs.onPrimary else Color.White,
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
fun ZoomablePreviewDialog(
    item: ScreenshotItem,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var scale by remember(item.id) { mutableFloatStateOf(1f) }
    var offsetX by remember(item.id) { mutableFloatStateOf(0f) }
    var offsetY by remember(item.id) { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF010102)),
        ) {
            AsyncImage(
                model = remember(item.uri) {
                    ImageRequest.Builder(context).data(item.uri).build()
                },
                contentDescription = item.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offsetX
                        translationY = offsetY
                    }
                    .pointerInput(item.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.5f
                                }
                            },
                        )
                    }
                    .pointerInput(item.id) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 5f)
                            scale = nextScale
                            if (nextScale > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    },
            )

            // Close pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(14.dp)
                    .size(44.dp)
                    .clip(if (OneUi.colors.isM3Expressive) RoundedCornerShape(16.dp) else OneUiShapes.Capsule)
                    .background(Color(0xB33A3A3D))
                    .recoilClickable(
                        RecoilKind.Button,
                        if (OneUi.colors.isM3Expressive) RoundedCornerShape(16.dp) else OneUiShapes.Capsule,
                        onClick = onDismiss,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(AppIcons.close()),
                    contentDescription = "Close preview",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }

            // Metadata footer
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .background(Color(0x99010102))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.displayName,
                    style = OneUi.type.body.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(
                        item.formattedDate().takeIf { it.isNotBlank() },
                        item.formattedSize(),
                        item.formattedResolution().takeIf { it.isNotBlank() },
                        item.bucketName.takeIf { it.isNotBlank() },
                    ).joinToString(" · "),
                    style = OneUi.type.caption,
                    color = Color(0xCCFCFCFF),
                )
            }
        }
    }
}
