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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.nessuno6.snapswipe.R
import com.nessuno6.snapswipe.data.ScreenshotItem
import com.nessuno6.snapswipe.data.formatBytes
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
                    painter = painterResource(R.drawable.ic_swipe_trash), // ONEUI-FALLBACK: delete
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
                    text = "Swipe left on screenshots to queue them here.",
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
                    start = OneUiDimens.PageMargin,
                    end = OneUiDimens.PageMargin,
                    top = 96.dp,
                    bottom = 140.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(trashQueue, key = { it.id }) { item ->
                    TrashGridTile(
                        item = item,
                        onRestore = { onRestoreItem(item) },
                    )
                }
            }
        }

        OneUiTopEdgeVeil(hazeState, Modifier.align(Alignment.TopCenter))
        OneUiBottomEdgeVeil(hazeState, Modifier.align(Alignment.BottomCenter))

        // Top floating glass bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    top = OneUiDimens.TopPillTopOffset,
                    start = OneUiDimens.TopPillEndMargin,
                    end = OneUiDimens.TopPillEndMargin,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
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
                        painter = painterResource(R.drawable.ic_swipe_back), // ONEUI-FALLBACK: arrow_back_ios_new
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

        // Bottom floating confirm pill
        if (trashQueue.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Tap any screenshot to restore · Frees $totalSize",
                    style = OneUi.type.caption,
                    color = c.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .height(54.dp)
                        .clip(OneUiShapes.Capsule)
                        .background(c.negative)
                        .recoilClickable(RecoilKind.Button, OneUiShapes.Capsule, onClick = onConfirmTrash)
                        .padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_swipe_trash), // ONEUI-FALLBACK: delete
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Move ${trashQueue.size} to Trash",
                        style = OneUi.type.button,
                        color = Color.White,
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
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(OneUiShapes.TileSmall)
            .background(c.surface)
            .recoilClickable(RecoilKind.Card, OneUiShapes.TileSmall, onClick = onRestore),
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
                .padding(6.dp)
                .size(28.dp)
                .clip(OneUiShapes.Capsule)
                .background(Color.Black.copy(alpha = 0.58f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_swipe_restore), // ONEUI-FALLBACK: restore_from_trash
                contentDescription = "Restore",
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }

        // Size pill bottom-start
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
                .clip(OneUiShapes.Capsule)
                .background(Color.Black.copy(alpha = 0.62f))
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
