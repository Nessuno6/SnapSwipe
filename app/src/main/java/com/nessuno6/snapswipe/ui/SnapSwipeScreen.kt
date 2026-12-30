package com.nessuno6.snapswipe.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nessuno6.snapswipe.data.FolderSelection
import com.nessuno6.snapswipe.data.SortOrder
import com.nessuno6.snapswipe.data.formatBytes
import com.nessuno6.snapswipe.ui.oneui.AppIcons
import com.nessuno6.snapswipe.ui.oneui.OneUi
import com.nessuno6.snapswipe.ui.oneui.OneUiDimens
import com.nessuno6.snapswipe.ui.oneui.OneUiShapes
import com.nessuno6.snapswipe.ui.oneui.RecoilKind
import com.nessuno6.snapswipe.ui.oneui.oneUiGlass
import com.nessuno6.snapswipe.ui.oneui.recoilClickable
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SnapSwipeScreen(
    viewModel: SnapSwipeViewModel,
    openUpdateOnStart: Boolean,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hazeState = remember { HazeState() }

    val mediaPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, mediaPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            viewModel.loadScreenshots(resetSession = true)
        }
    }

    var pendingTrashItems by remember { mutableStateOf(emptyList<com.nessuno6.snapswipe.data.ScreenshotItem>()) }
    val trashRequestLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pendingTrashItems.isNotEmpty()) {
            viewModel.onTrashConfirmed(pendingTrashItems)
        }
        pendingTrashItems = emptyList()
    }

    fun triggerSystemTrash() {
        val itemsToTrash = state.trashQueue
        if (itemsToTrash.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pendingTrashItems = itemsToTrash
            val pendingIntent = MediaStore.createTrashRequest(
                context.contentResolver,
                itemsToTrash.map { it.uri },
                true,
            )
            trashRequestLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
        } else {
            scope.launch {
                val deleted = withContext(Dispatchers.IO) {
                    itemsToTrash.filter { item ->
                        runCatching { context.contentResolver.delete(item.uri, null, null) > 0 }
                            .getOrDefault(false)
                    }
                }
                if (deleted.isNotEmpty()) {
                    viewModel.onTrashConfirmed(deleted)
                } else {
                    viewModel.showToast("Could not delete selected items")
                }
            }
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && !state.hasLoadedOnce) {
            viewModel.loadScreenshots(resetSession = true)
        }
    }

    LaunchedEffect(openUpdateOnStart) {
        viewModel.checkForUpdatesIfDue(forceShowDialog = openUpdateOnStart)
    }

    BackHandler(enabled = state.showTrashReview || state.showSettings) {
        if (state.showTrashReview) viewModel.setShowTrashReview(false)
        else if (state.showSettings) viewModel.setShowSettings(false)
    }

    var pendingSwipe by remember { mutableStateOf<ProgrammaticSwipe?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OneUi.colors.background),
    ) {
        when {
            state.showTrashReview -> {
                TrashReviewScreen(
                    trashQueue = state.trashQueue,
                    onBack = { viewModel.setShowTrashReview(false) },
                    onRestoreItem = viewModel::restoreFromTrash,
                    onRestoreAll = viewModel::restoreAllFromTrash,
                    onConfirmTrash = ::triggerSystemTrash,
                )
            }

            state.showSettings -> {
                SettingsScreen(
                    folderSelection = state.folderSelection,
                    availableFolders = state.availableFolders,
                    sortOrder = state.sortOrder,
                    useM3Expressive = state.useM3Expressive,
                    updateState = state.updateState,
                    onSelectFolder = viewModel::setFolderSelection,
                    onSelectSort = viewModel::setSortOrder,
                    onToggleRandom = viewModel::setRandomOrderEnabled,
                    onToggleM3Expressive = viewModel::setUseM3Expressive,
                    onRestartSession = viewModel::restartSession,
                    onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                    onBack = { viewModel.setShowSettings(false) },
                )
            }

            else -> {
                MainSwipeContent(
                    state = state,
                    hasPermission = hasPermission,
                    hazeState = hazeState,
                    pendingSwipe = pendingSwipe,
                    onPendingSwipeConsumed = { pendingSwipe = null },
                    onRequestPermission = { permissionLauncher.launch(mediaPermission) },
                    onSwipeLeft = viewModel::swipeLeftTrash,
                    onSwipeRight = viewModel::swipeRightKeep,
                    onTriggerSwipe = { pendingSwipe = it },
                    onUndo = viewModel::undoLastSwipe,
                    onOpenTrashReview = { viewModel.setShowTrashReview(true) },
                    onOpenSettings = { viewModel.setShowSettings(true) },
                    onTapCard = { viewModel.setPreviewItem(it) },
                    onSwitchToAllPhotos = { viewModel.setFolderSelection(FolderSelection.AllPhotos) },
                    onRestartSession = viewModel::restartSession,
                )
            }
        }

        // Floating toast
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp, start = 24.dp, end = 24.dp),
        ) {
            state.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(if (OneUi.colors.isM3Expressive) RoundedCornerShape(20.dp) else OneUiShapes.Capsule)
                        .background(OneUi.colors.toast)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = msg,
                        style = OneUi.type.body,
                        color = OneUi.colors.onToast,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    if (state.showUpdateDialog) {
        UpdateAvailableDialog(
            updateState = state.updateState,
            onDismiss = { viewModel.setShowUpdateDialog(false) },
            onDownloadAndInstall = viewModel::downloadAndInstallUpdate,
            onInstallReady = viewModel::installDownloadedApk,
        )
    }

    state.previewItem?.let { item ->
        ZoomablePreviewDialog(
            item = item,
            onDismiss = { viewModel.setPreviewItem(null) },
        )
    }
}

@Composable
private fun MainSwipeContent(
    state: SnapSwipeUiState,
    hasPermission: Boolean,
    hazeState: HazeState,
    pendingSwipe: ProgrammaticSwipe?,
    onPendingSwipeConsumed: () -> Unit,
    onRequestPermission: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onTriggerSwipe: (ProgrammaticSwipe) -> Unit,
    onUndo: () -> Unit,
    onOpenTrashReview: () -> Unit,
    onOpenSettings: () -> Unit,
    onTapCard: (com.nessuno6.snapswipe.data.ScreenshotItem) -> Unit,
    onSwitchToAllPhotos: () -> Unit,
    onRestartSession: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive

    val targetProgress = if (state.items.isNotEmpty()) {
        (state.currentIndex.toFloat() / state.items.size.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "deckProgress",
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactHeightOrWide = maxHeight < 500.dp || (maxWidth >= 600.dp && maxWidth > maxHeight)

        // Content layer (hazeSource for One UI floating glass chrome)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState),
        ) {
            when {
                !hasPermission -> {
                    PermissionEmptyCard(
                        onRequestPermission = onRequestPermission,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                state.isLoading -> {
                    CircularProgressIndicator(
                        color = c.accent,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                state.items.isEmpty() -> {
                    EmptyScreenshotsCard(
                        folderSelection = state.folderSelection,
                        onSwitchToAllPhotos = onSwitchToAllPhotos,
                        onReload = onRestartSession,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                state.isDone -> {
                    SessionDoneCard(
                        trashCount = state.trashQueue.size,
                        trashBytes = state.trashSizeBytes,
                        onOpenTrashReview = onOpenTrashReview,
                        onRestart = onRestartSession,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                else -> {
                    val current = state.currentItem
                    if (current != null) {
                        if (isCompactHeightOrWide) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .padding(
                                        top = if (isM3E) 76.dp else 66.dp,
                                        bottom = 14.dp,
                                        start = 14.dp,
                                        end = 14.dp,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    SwipeCardDeck(
                                        currentItem = current,
                                        nextItem = state.nextItem,
                                        pendingSwipe = pendingSwipe,
                                        onPendingSwipeConsumed = onPendingSwipeConsumed,
                                        onSwipeLeft = onSwipeLeft,
                                        onSwipeRight = onSwipeRight,
                                        onTapCard = onTapCard,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .widthIn(max = 460.dp)
                                            .fillMaxWidth(),
                                    )
                                }

                                VerticalActionPill(
                                    canUndo = state.canUndo,
                                    hazeState = hazeState,
                                    onTrash = { onTriggerSwipe(ProgrammaticSwipe.LEFT) },
                                    onUndo = onUndo,
                                    onKeep = { onTriggerSwipe(ProgrammaticSwipe.RIGHT) },
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .padding(
                                        top = if (isM3E) 84.dp else 72.dp,
                                        bottom = if (isM3E) 100.dp else 90.dp,
                                        start = if (isM3E) 14.dp else OneUiDimens.PageMargin,
                                        end = if (isM3E) 14.dp else OneUiDimens.PageMargin,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                SwipeCardDeck(
                                    currentItem = current,
                                    nextItem = state.nextItem,
                                    pendingSwipe = pendingSwipe,
                                    onPendingSwipeConsumed = onPendingSwipeConsumed,
                                    onSwipeLeft = onSwipeLeft,
                                    onSwipeRight = onSwipeRight,
                                    onTapCard = onTapCard,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 520.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top Bar (M3E Expressive Tonal Bar vs One UI 9 Two-Island Glass Bar)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    top = OneUiDimens.TopPillTopOffset,
                    start = OneUiDimens.TopPillEndMargin,
                    end = OneUiDimens.TopPillEndMargin,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (isM3E) {
                    // M3E Expressive Folder Filter Chip + Counter Badge
                    val chipShape = RoundedCornerShape(18.dp)
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(max = 228.dp)
                            .clip(chipShape)
                            .background(cs.secondaryContainer)
                            .recoilClickable(RecoilKind.Button, chipShape, onClick = onOpenSettings)
                            .padding(start = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(
                                if (state.sortOrder == SortOrder.RANDOM) AppIcons.shuffle() else AppIcons.folder()
                            ),
                            contentDescription = null,
                            tint = cs.onSecondaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = state.folderSelection.label,
                            style = OneUi.type.chip.copy(fontWeight = FontWeight.Bold),
                            color = cs.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (state.items.isNotEmpty() && !state.isDone) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cs.primary)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "${state.currentIndex + 1}/${state.items.size}",
                                    style = OneUi.type.caption.copy(fontWeight = FontWeight.Bold),
                                    color = cs.onPrimary,
                                )
                            }
                        }
                    }
                } else {
                    // One UI 9 Glass Pill
                    Row(
                        modifier = Modifier
                            .height(OneUiDimens.TopPillHeight)
                            .widthIn(max = 210.dp)
                            .oneUiGlass(hazeState, OneUiShapes.Capsule)
                            .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onOpenSettings)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(AppIcons.folder()),
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (state.items.isNotEmpty() && !state.isDone) {
                                "${state.folderSelection.label} · ${state.currentIndex + 1}/${state.items.size}"
                            } else {
                                state.folderSelection.label
                            },
                            style = OneUi.type.chip.copy(fontWeight = FontWeight.SemiBold),
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Right actions: Trash pile chip + Settings button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.trashQueue.isNotEmpty()) {
                        if (isM3E) {
                            val trashShape = RoundedCornerShape(18.dp)
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(trashShape)
                                    .background(cs.errorContainer)
                                    .recoilClickable(RecoilKind.Button, trashShape, onClick = onOpenTrashReview)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(AppIcons.trash()),
                                    contentDescription = "Review trash pile",
                                    tint = cs.onErrorContainer,
                                    modifier = Modifier.size(19.dp),
                                )
                                Text(
                                    text = "${state.trashQueue.size} · ${formatBytes(state.trashSizeBytes)}",
                                    style = OneUi.type.chip.copy(fontWeight = FontWeight.Bold),
                                    color = cs.onErrorContainer,
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .height(OneUiDimens.TopPillHeight)
                                    .oneUiGlass(hazeState, OneUiShapes.Capsule)
                                    .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onOpenTrashReview)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(AppIcons.trash()),
                                    contentDescription = "Review trash pile",
                                    tint = c.negative,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "${state.trashQueue.size} · ${formatBytes(state.trashSizeBytes)}",
                                    style = OneUi.type.chip.copy(fontWeight = FontWeight.SemiBold),
                                    color = c.negative,
                                )
                            }
                        }
                    }

                    if (isM3E) {
                        val settingsShape = RoundedCornerShape(18.dp)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(settingsShape)
                                .background(cs.surfaceContainerHigh)
                                .recoilClickable(RecoilKind.Button, settingsShape, onClick = onOpenSettings),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(AppIcons.settings()),
                                contentDescription = "Settings",
                                tint = cs.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(OneUiDimens.TopPillHeight)
                                .oneUiGlass(hazeState, OneUiShapes.Capsule)
                                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onOpenSettings),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(AppIcons.settings()),
                                contentDescription = "Settings",
                                tint = c.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // M3E Expressive thick rounded progress bar
            if (isM3E && hasPermission && state.items.isNotEmpty() && !state.isDone) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(OneUiShapes.Capsule),
                    color = cs.primary,
                    trackColor = cs.surfaceContainerHighest,
                )
            }
        }

        // Bottom Floating Action Bar (portrait / tall windows)
        if (!isCompactHeightOrWide && hasPermission && state.currentItem != null) {
            if (isM3E) {
                // M3E Expressive Asymmetric Floating Toolbar
                val toolbarShape = RoundedCornerShape(32.dp)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp)
                        .height(72.dp)
                        .shadow(
                            elevation = if (c.isDark) 4.dp else 8.dp,
                            shape = toolbarShape,
                            clip = false,
                        )
                        .clip(toolbarShape)
                        .background(cs.surfaceContainerHighest)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ExpressiveActionButton(
                        iconRes = AppIcons.trash(),
                        contentDescription = "Swipe left to trash",
                        tint = cs.onErrorContainer,
                        containerColor = cs.errorContainer,
                        width = 66.dp,
                        height = 54.dp,
                        shape = RoundedCornerShape(22.dp),
                        iconSize = 26.dp,
                        onClick = { onTriggerSwipe(ProgrammaticSwipe.LEFT) },
                    )
                    ExpressiveActionButton(
                        iconRes = AppIcons.undo(),
                        contentDescription = "Undo last swipe",
                        tint = if (state.canUndo) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.4f),
                        containerColor = cs.surfaceContainerLow,
                        width = 48.dp,
                        height = 48.dp,
                        shape = OneUiShapes.Capsule,
                        iconSize = 22.dp,
                        enabled = state.canUndo,
                        onClick = onUndo,
                    )
                    ExpressiveActionButton(
                        iconRes = AppIcons.keep(),
                        contentDescription = "Swipe right to like",
                        tint = cs.onPrimary,
                        containerColor = cs.primary,
                        width = 86.dp,
                        height = 54.dp,
                        shape = OneUiShapes.Capsule,
                        iconSize = 26.dp,
                        onClick = { onTriggerSwipe(ProgrammaticSwipe.RIGHT) },
                    )
                }
            } else {
                // One UI 9 Floating Glass Capsule
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                        .height(64.dp)
                        .oneUiGlass(hazeState, OneUiShapes.Capsule)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ExpressiveActionButton(
                        iconRes = AppIcons.trash(),
                        contentDescription = "Swipe left to trash",
                        tint = c.negative,
                        containerColor = c.negative.copy(alpha = 0.14f),
                        width = 50.dp,
                        height = 50.dp,
                        shape = OneUiShapes.Capsule,
                        onClick = { onTriggerSwipe(ProgrammaticSwipe.LEFT) },
                    )
                    ExpressiveActionButton(
                        iconRes = AppIcons.undo(),
                        contentDescription = "Undo last swipe",
                        tint = if (state.canUndo) c.onSurface else c.onSurfaceTertiary,
                        containerColor = c.surfaceContainer.copy(alpha = if (state.canUndo) 0.7f else 0.35f),
                        width = 44.dp,
                        height = 44.dp,
                        shape = OneUiShapes.Capsule,
                        enabled = state.canUndo,
                        onClick = onUndo,
                    )
                    ExpressiveActionButton(
                        iconRes = AppIcons.keep(),
                        contentDescription = "Swipe right to keep",
                        tint = c.positive,
                        containerColor = c.positive.copy(alpha = 0.14f),
                        width = 50.dp,
                        height = 50.dp,
                        shape = OneUiShapes.Capsule,
                        onClick = { onTriggerSwipe(ProgrammaticSwipe.RIGHT) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalActionPill(
    canUndo: Boolean,
    hazeState: HazeState,
    onTrash: () -> Unit,
    onUndo: () -> Unit,
    onKeep: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive

    if (isM3E) {
        val shape = RoundedCornerShape(30.dp)
        Column(
            modifier = Modifier
                .width(72.dp)
                .shadow(if (c.isDark) 4.dp else 8.dp, shape, clip = false)
                .clip(shape)
                .background(cs.surfaceContainerHighest)
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ExpressiveActionButton(
                iconRes = AppIcons.keep(),
                contentDescription = "Swipe right to like",
                tint = cs.onPrimary,
                containerColor = cs.primary,
                width = 54.dp,
                height = 64.dp,
                shape = OneUiShapes.Capsule,
                iconSize = 24.dp,
                onClick = onKeep,
            )
            ExpressiveActionButton(
                iconRes = AppIcons.undo(),
                contentDescription = "Undo last swipe",
                tint = if (canUndo) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.4f),
                containerColor = cs.surfaceContainerLow,
                width = 46.dp,
                height = 46.dp,
                shape = OneUiShapes.Capsule,
                iconSize = 20.dp,
                enabled = canUndo,
                onClick = onUndo,
            )
            ExpressiveActionButton(
                iconRes = AppIcons.trash(),
                contentDescription = "Swipe left to trash",
                tint = cs.onErrorContainer,
                containerColor = cs.errorContainer,
                width = 54.dp,
                height = 54.dp,
                shape = RoundedCornerShape(20.dp),
                iconSize = 24.dp,
                onClick = onTrash,
            )
        }
    } else {
        Column(
            modifier = Modifier
                .width(64.dp)
                .oneUiGlass(hazeState, OneUiShapes.Capsule)
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveActionButton(
                iconRes = AppIcons.keep(),
                contentDescription = "Swipe right to keep",
                tint = c.positive,
                containerColor = c.positive.copy(alpha = 0.14f),
                width = 48.dp,
                height = 48.dp,
                shape = OneUiShapes.Capsule,
                onClick = onKeep,
            )
            ExpressiveActionButton(
                iconRes = AppIcons.undo(),
                contentDescription = "Undo last swipe",
                tint = if (canUndo) c.onSurface else c.onSurfaceTertiary,
                containerColor = c.surfaceContainer.copy(alpha = if (canUndo) 0.7f else 0.35f),
                width = 42.dp,
                height = 42.dp,
                shape = OneUiShapes.Capsule,
                enabled = canUndo,
                onClick = onUndo,
            )
            ExpressiveActionButton(
                iconRes = AppIcons.trash(),
                contentDescription = "Swipe left to trash",
                tint = c.negative,
                containerColor = c.negative.copy(alpha = 0.14f),
                width = 48.dp,
                height = 48.dp,
                shape = OneUiShapes.Capsule,
                onClick = onTrash,
            )
        }
    }
}

@Composable
private fun ExpressiveActionButton(
    iconRes: Int,
    contentDescription: String,
    tint: Color,
    containerColor: Color,
    width: Dp,
    height: Dp,
    shape: Shape,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(shape)
            .background(containerColor)
            .recoilClickable(
                kind = RecoilKind.Button,
                shape = shape,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun HeroBadgeIcon(iconRes: Int, tint: Color, containerColor: Color) {
    if (OneUi.colors.isM3Expressive) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(34.dp),
            )
        }
    } else {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(48.dp),
        )
    }
}

@Composable
private fun PermissionEmptyCard(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val cardShape = if (c.isM3Expressive) RoundedCornerShape(32.dp) else OneUiShapes.Card

    Column(
        modifier = modifier
            .padding(horizontal = 24.dp)
            .widthIn(max = 420.dp)
            .clip(cardShape)
            .background(c.surface)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HeroBadgeIcon(
            iconRes = AppIcons.folder(),
            tint = if (c.isM3Expressive) cs.onPrimaryContainer else c.accent,
            containerColor = cs.primaryContainer,
        )
        Text(
            text = "Access your screenshots",
            style = OneUi.type.sectionHeader,
            color = c.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "SnapSwipe needs photo access to load your screenshots and folders. Everything stays 100% on your device.",
            style = OneUi.type.body,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(OneUiShapes.Capsule)
                .background(if (c.isM3Expressive) cs.primary else c.accent)
                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onRequestPermission)
                .padding(horizontal = 28.dp, vertical = 14.dp),
        ) {
            Text(
                text = "Allow access",
                style = OneUi.type.button,
                color = if (c.isM3Expressive) cs.onPrimary else Color.White,
            )
        }
    }
}

@Composable
private fun EmptyScreenshotsCard(
    folderSelection: FolderSelection,
    onSwitchToAllPhotos: () -> Unit,
    onReload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val cardShape = if (c.isM3Expressive) RoundedCornerShape(32.dp) else OneUiShapes.Card

    Column(
        modifier = modifier
            .padding(horizontal = 24.dp)
            .widthIn(max = 420.dp)
            .clip(cardShape)
            .background(c.surface)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HeroBadgeIcon(
            iconRes = AppIcons.folder(),
            tint = if (c.isM3Expressive) cs.onSecondaryContainer else c.onSurfaceTertiary,
            containerColor = cs.secondaryContainer,
        )
        Text(
            text = "No images in ${folderSelection.label}",
            style = OneUi.type.sectionHeader,
            color = c.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = if (folderSelection != FolderSelection.AllPhotos) {
                "This folder is clean! Switch to another folder in Settings or browse all photos."
            } else {
                "No images were found in your gallery."
            },
            style = OneUi.type.body,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (folderSelection != FolderSelection.AllPhotos) {
                Box(
                    modifier = Modifier
                        .clip(OneUiShapes.Capsule)
                        .background(if (c.isM3Expressive) cs.primary else c.accent)
                        .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onSwitchToAllPhotos)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Browse all photos",
                        style = OneUi.type.button,
                        color = if (c.isM3Expressive) cs.onPrimary else Color.White,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(OneUiShapes.Capsule)
                    .background(if (c.isM3Expressive) cs.secondaryContainer else c.surfaceContainer)
                    .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onReload)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "Refresh",
                    style = OneUi.type.button,
                    color = if (c.isM3Expressive) cs.onSecondaryContainer else c.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SessionDoneCard(
    trashCount: Int,
    trashBytes: Long,
    onOpenTrashReview: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val cardShape = if (c.isM3Expressive) RoundedCornerShape(32.dp) else OneUiShapes.Card

    Column(
        modifier = modifier
            .padding(horizontal = 24.dp)
            .widthIn(max = 420.dp)
            .clip(cardShape)
            .background(c.surface)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HeroBadgeIcon(
            iconRes = AppIcons.keep(),
            tint = if (c.isM3Expressive) cs.onPrimaryContainer else c.positive,
            containerColor = cs.primaryContainer,
        )
        Text(
            text = "All caught up!",
            style = OneUi.type.sectionHeader,
            color = c.onSurface,
        )
        Text(
            text = if (trashCount > 0) {
                "$trashCount items (${formatBytes(trashBytes)}) are queued for Trash."
            } else {
                "You reviewed every item in this session."
            },
            style = OneUi.type.body,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (trashCount > 0) {
            val trashBtnShape = if (c.isM3Expressive) RoundedCornerShape(20.dp) else OneUiShapes.Capsule
            Box(
                modifier = Modifier
                    .clip(trashBtnShape)
                    .background(if (c.isM3Expressive) cs.error else c.negative)
                    .recoilClickable(RecoilKind.Button, trashBtnShape, onClick = onOpenTrashReview)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "Review & Trash ($trashCount)",
                    style = OneUi.type.button,
                    color = if (c.isM3Expressive) cs.onError else Color.White,
                )
            }
        }
        Box(
            modifier = Modifier
                .clip(OneUiShapes.Capsule)
                .background(if (c.isM3Expressive) cs.secondaryContainer else c.surfaceContainer)
                .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onRestart)
                .padding(horizontal = 22.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Start over",
                style = OneUi.type.button,
                color = if (c.isM3Expressive) cs.onSecondaryContainer else c.onSurface,
            )
        }
    }
}
