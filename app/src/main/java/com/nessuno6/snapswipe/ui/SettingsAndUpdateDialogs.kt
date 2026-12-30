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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.nessuno6.snapswipe.R
import com.nessuno6.snapswipe.data.FolderSelection
import com.nessuno6.snapswipe.data.MediaFolder
import com.nessuno6.snapswipe.data.ScreenshotItem
import com.nessuno6.snapswipe.data.SortOrder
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
                .padding(top = 74.dp, bottom = 32.dp, start = OneUiDimens.PageMargin, end = OneUiDimens.PageMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SectionLabel("Appearance & Mode")
                GroupedCard {
                    ToggleRow(
                        title = "Material 3 Expressive",
                        subtitle = if (useM3Expressive) "Dynamic colors & expressive springs" else "One UI 9 glass theme",
                        checked = useM3Expressive,
                        onCheckedChange = onToggleM3Expressive,
                    )
                    InsetDivider()
                    ToggleRow(
                        title = "Random order",
                        subtitle = if (sortOrder == SortOrder.RANDOM) "Shuffled deck every session" else "Sorted: ${sortOrder.label}",
                        checked = sortOrder == SortOrder.RANDOM,
                        onCheckedChange = onToggleRandom,
                    )
                }

                SectionLabel("Source")
                GroupedCard {
                    SelectableRow(
                        title = FolderSelection.Screenshots.label,
                        trailingText = availableFolders
                            .firstOrNull { it.bucketName.equals("Screenshots", ignoreCase = true) }
                            ?.count?.toString(),
                        selected = folderSelection == FolderSelection.Screenshots,
                        onClick = { onSelectFolder(FolderSelection.Screenshots) },
                    )
                    InsetDivider()
                    SelectableRow(
                        title = FolderSelection.AllPhotos.label,
                        trailingText = totalPhotos.takeIf { it > 0 }?.toString(),
                        selected = folderSelection == FolderSelection.AllPhotos,
                        onClick = { onSelectFolder(FolderSelection.AllPhotos) },
                    )
                }

                if (specificFolders.isNotEmpty()) {
                    SectionLabel("Folders on device")
                    GroupedCard {
                        specificFolders.forEachIndexed { idx, folder ->
                            if (idx > 0) InsetDivider()
                            val target = FolderSelection.Specific(folder.bucketName)
                            SelectableRow(
                                title = folder.bucketName,
                                trailingText = folder.count.toString(),
                                selected = folderSelection == target,
                                onClick = { onSelectFolder(target) },
                            )
                        }
                    }
                }

                SectionLabel("Sort order")
                GroupedCard {
                    SortOrder.entries.forEachIndexed { idx, option ->
                        if (idx > 0) InsetDivider()
                        SelectableRow(
                            title = option.label,
                            selected = sortOrder == option,
                            onClick = { onSelectSort(option) },
                        )
                    }
                }

                SectionLabel("Session")
                GroupedCard {
                    ActionRow(
                        title = if (sortOrder == SortOrder.RANDOM) "Reshuffle & restart" else "Restart swipe session",
                        subtitle = if (sortOrder == SortOrder.RANDOM) "Shuffle items into a new random order" else "Reload items from the beginning",
                        iconRes = R.drawable.ic_swipe_refresh, // ONEUI-FALLBACK: refresh
                        onClick = onRestartSession,
                    )
                }

                SectionLabel("About & Updates")
                GroupedCard {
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
                        iconRes = R.drawable.ic_swipe_download, // ONEUI-FALLBACK: download
                        accentValue = updateState is UpdateUiState.Available,
                        onClick = onCheckUpdates,
                    )
                }
            }
        }

        // Top floating glass bar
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
                    painter = painterResource(R.drawable.ic_swipe_back), // ONEUI-FALLBACK: arrow_back_ios_new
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

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = OneUi.type.sectionLabel,
        color = OneUi.colors.onSurfaceVariant,
        modifier = Modifier.padding(start = 18.dp),
    )
}

@Composable
private fun GroupedCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(OneUiShapes.Card)
            .background(OneUi.colors.surface),
    ) {
        content()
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
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val c = OneUi.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(OneUiDimens.ListRowDouble)
            .recoilClickable(RecoilKind.List, OneUiShapes.TileSmall) { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = OneUi.type.listPrimary,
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
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFFCFCFF),
                checkedTrackColor = c.accent,
                uncheckedThumbColor = c.onSurfaceVariant,
                uncheckedTrackColor = c.surfaceContainer,
                uncheckedBorderColor = c.divider,
            ),
        )
    }
}

@Composable
private fun SelectableRow(
    title: String,
    selected: Boolean,
    trailingText: String? = null,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(OneUiDimens.ListRowSingle)
            .recoilClickable(RecoilKind.List, OneUiShapes.TileSmall, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = OneUi.type.listPrimary,
            color = if (selected) c.accent else c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    style = OneUi.type.listSecondary,
                    color = if (selected) c.accent else c.onSurfaceVariant,
                )
            }
            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.ic_swipe_keep), // ONEUI-FALLBACK: check
                    contentDescription = "Selected",
                    tint = c.accent,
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
    accentValue: Boolean = false,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(OneUiDimens.ListRowDouble)
            .recoilClickable(RecoilKind.List, OneUiShapes.TileSmall, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (accentValue) c.accent else c.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = OneUi.type.listPrimary,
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
                .clip(OneUiShapes.Panel)
                .background(c.surface)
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
                                .background(c.accent)
                                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule) {
                                    onDownloadAndInstall(release)
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Update now",
                                style = OneUi.type.button,
                                color = Color.White,
                            )
                        }
                    }
                    is UpdateUiState.ReadyToInstall -> {
                        Box(
                            modifier = Modifier
                                .clip(OneUiShapes.Capsule)
                                .background(c.accent)
                                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule) {
                                    onInstallReady(updateState.apkFile)
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Install",
                                style = OneUi.type.button,
                                color = Color.White,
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
                    .clip(OneUiShapes.Capsule)
                    .background(Color(0xB33A3A3D))
                    .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.oui_fab_sys_close),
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
