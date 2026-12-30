package com.nessuno6.snapswipe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.nessuno6.snapswipe.data.ScreenshotItem
import com.nessuno6.snapswipe.data.formatBytes
import com.nessuno6.snapswipe.ui.oneui.AppIcons
import com.nessuno6.snapswipe.ui.oneui.OneUi
import com.nessuno6.snapswipe.ui.oneui.OneUiBottomEdgeVeil
import com.nessuno6.snapswipe.ui.oneui.OneUiDimens
import com.nessuno6.snapswipe.ui.oneui.OneUiShapes
import com.nessuno6.snapswipe.ui.oneui.OneUiTopEdgeVeil
import com.nessuno6.snapswipe.ui.oneui.RecoilKind
import com.nessuno6.snapswipe.ui.oneui.oneUiGlass
import com.nessuno6.snapswipe.ui.oneui.recoilClickable
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun TrashReviewScreen(
    trashQueue: List<ScreenshotItem>,
    onBack: () -> Unit,
    onRestoreItem: (ScreenshotItem) -> Unit,
    onRestoreAll: () -> Unit,
    onConfirmTrash: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive
    val hazeState = remember { HazeState() }
    val totalSize = remember(trashQueue) { formatBytes(trashQueue.sumOf { it.sizeBytes }) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        if (trashQueue.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(AppIcons.trash()),
                    contentDescription = null,
                    tint = c.onSurfaceTertiary,
                    modifier = Modifier.size(56.dp),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Trash pile is empty",
                    style = OneUi.type.sectionHeader,
                    color = c.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Swipe left on items to queue them here.",
                    style = OneUi.type.body,
                    color = c.onSurfaceVariant,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 112.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
                contentPadding = PaddingValues(
                    start = if (isM3E) 14.dp else OneUiDimens.PageMargin,
                    end = if (isM3E) 14.dp else OneUiDimens.PageMargin,
                    top = 96.dp,
                    bottom = 148.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(trashQueue, key = { it.id }) { item ->
                    TrashGridTile(
                        item = item,
                        onRestore = { onRestoreItem(item) },
                    )
                }
            }
        }

        if (!isM3E) {
            OneUiTopEdgeVeil(hazeState, Modifier.align(Alignment.TopCenter))
            OneUiBottomEdgeVeil(hazeState, Modifier.align(Alignment.BottomCenter))
        }

        // Top bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    top = OneUiDimens.TopPillTopOffset,
                    start = if (isM3E) 14.dp else OneUiDimens.TopPillEndMargin,
                    end = if (isM3E) 14.dp else OneUiDimens.TopPillEndMargin,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (isM3E) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val backShape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(backShape)
                            .background(cs.surfaceContainerHigh)
                            .recoilClickable(RecoilKind.Button, backShape, onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(AppIcons.back()),
                            contentDescription = "Back",
                            tint = cs.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = "Trash pile (${trashQueue.size})",
                        style = OneUi.type.toolbarTitle,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (trashQueue.isNotEmpty()) {
                    val restoreShape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(restoreShape)
                            .background(cs.secondaryContainer)
                            .recoilClickable(RecoilKind.Button, restoreShape, onClick = onRestoreAll)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Restore all",
                            style = OneUi.type.chip.copy(fontWeight = FontWeight.SemiBold),
                            color = cs.onSecondaryContainer,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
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
                        text = "Trash pile (${trashQueue.size})",
                        style = OneUi.type.subpageTitle,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp, end = 14.dp),
                    )
                }

                if (trashQueue.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .height(OneUiDimens.TopPillHeight)
                            .oneUiGlass(hazeState, OneUiShapes.Capsule)
                            .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onRestoreAll)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Restore all",
                            style = OneUi.type.chip,
                            color = c.accent,
                        )
                    }
                }
            }
        }

        // Bottom confirm bar
        if (trashQueue.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isM3E) cs.surfaceContainerHighest else Color.Transparent)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Tap any item to restore · Frees $totalSize",
                        style = OneUi.type.caption.copy(fontWeight = FontWeight.Medium),
                        color = if (isM3E) cs.onSurfaceVariant else c.onSurfaceVariant,
                    )
                }
                val confirmShape = if (isM3E) RoundedCornerShape(22.dp) else OneUiShapes.Capsule
                Row(
                    modifier = Modifier
                        .height(if (isM3E) 58.dp else 54.dp)
                        .then(if (isM3E) Modifier.shadow(6.dp, confirmShape, clip = false) else Modifier)
                        .clip(confirmShape)
                        .background(if (isM3E) cs.error else c.negative)
                        .recoilClickable(RecoilKind.Button, confirmShape, onClick = onConfirmTrash)
                        .padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(AppIcons.trash()),
                        contentDescription = null,
                        tint = if (isM3E) cs.onError else Color.White,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = "Move ${trashQueue.size} to Trash",
                        style = OneUi.type.button,
                        color = if (isM3E) cs.onError else Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrashGridTile(
    item: ScreenshotItem,
    onRestore: () -> Unit,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val isM3E = c.isM3Expressive
    val context = LocalContext.current
    val tileShape = if (isM3E) RoundedCornerShape(22.dp) else OneUiShapes.TileSmall

    Box(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(tileShape)
            .background(c.surface)
            .recoilClickable(RecoilKind.Card, tileShape, onClick = onRestore),
    ) {
        AsyncImage(
            model = remember(item.uri) {
                ImageRequest.Builder(context).data(item.uri).build()
            },
            contentDescription = "Restore ${item.displayName}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Restore badge top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(30.dp)
                .clip(if (isM3E) RoundedCornerShape(11.dp) else OneUiShapes.Capsule)
                .background(if (isM3E) cs.secondaryContainer.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.58f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(AppIcons.restore()),
                contentDescription = "Restore",
                tint = if (isM3E) cs.onSecondaryContainer else Color.White,
                modifier = Modifier.size(17.dp),
            )
        }

        // Size pill bottom-start
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(if (isM3E) RoundedCornerShape(10.dp) else OneUiShapes.Capsule)
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Text(
                text = item.formattedSize(),
                style = OneUi.type.caption.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
            )
        }
    }
}
