package com.nessuno6.snapswipe.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nessuno6.snapswipe.data.ScreenshotItem
import com.nessuno6.snapswipe.ui.oneui.AppIcons
import com.nessuno6.snapswipe.ui.oneui.OneUi
import com.nessuno6.snapswipe.ui.oneui.OneUiDuration
import com.nessuno6.snapswipe.ui.oneui.OneUiEasing
import com.nessuno6.snapswipe.ui.oneui.OneUiShapes
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class ProgrammaticSwipe { LEFT, RIGHT }

@Composable
fun SwipeCardDeck(
    currentItem: ScreenshotItem,
    nextItem: ScreenshotItem?,
    pendingSwipe: ProgrammaticSwipe?,
    onPendingSwipeConsumed: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onTapCard: (ScreenshotItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val density = LocalDensity.current
        val cardWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(300f) }
        val thresholdPx = cardWidthPx * 0.28f

        val isM3E = OneUi.colors.isM3Expressive
        val snapBackSpec = if (isM3E) {
            spring<Float>(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        } else {
            tween(OneUiDuration.CardSnapBack, easing = OneUiEasing.Default)
        }

        val offsetX = remember(currentItem.id) { Animatable(0f) }
        val offsetY = remember(currentItem.id) { Animatable(0f) }
        var isAnimatingOut by remember(currentItem.id) { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        fun animateOut(direction: ProgrammaticSwipe) {
            if (isAnimatingOut) return
            isAnimatingOut = true
            val targetX = if (direction == ProgrammaticSwipe.LEFT) -cardWidthPx * 1.45f else cardWidthPx * 1.45f
            scope.launch {
                offsetX.animateTo(
                    targetValue = targetX,
                    animationSpec = tween(OneUiDuration.CardSwipeOut, easing = OneUiEasing.Push),
                )
                if (direction == ProgrammaticSwipe.LEFT) onSwipeLeft() else onSwipeRight()
            }
        }

        LaunchedEffect(pendingSwipe, currentItem.id) {
            if (pendingSwipe != null && !isAnimatingOut) {
                onPendingSwipeConsumed()
                animateOut(pendingSwipe)
            }
        }

        val dragProgress = (abs(offsetX.value) / thresholdPx).coerceIn(0f, 1f)

        // Underneath next card (parallax scale-up)
        if (nextItem != null) {
            key(nextItem.id) {
                val nextScale = if (isM3E) 0.92f + 0.08f * dragProgress else 0.94f + 0.06f * dragProgress
                val nextAlpha = 0.65f + 0.35f * dragProgress
                ScreenshotCardContent(
                    item = nextItem,
                    trashStampAlpha = 0f,
                    keepStampAlpha = 0f,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = nextScale
                            scaleY = nextScale
                            alpha = nextAlpha
                        },
                )
            }
        }

        // Active top card
        key(currentItem.id) {
            val rotationDeg = (offsetX.value / cardWidthPx * 15f).coerceIn(-15f, 15f)
            val trashAlpha = ((-offsetX.value) / thresholdPx).coerceIn(0f, 1f)
            val keepAlpha = (offsetX.value / thresholdPx).coerceIn(0f, 1f)

            ScreenshotCardContent(
                item = currentItem,
                trashStampAlpha = trashAlpha,
                keepStampAlpha = keepAlpha,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = offsetX.value
                        translationY = offsetY.value
                        rotationZ = rotationDeg
                    }
                    .pointerInput(currentItem.id, cardWidthPx) {
                        detectDragGestures(
                            onDragEnd = {
                                if (isAnimatingOut) return@detectDragGestures
                                when {
                                    offsetX.value <= -thresholdPx -> animateOut(ProgrammaticSwipe.LEFT)
                                    offsetX.value >= thresholdPx -> animateOut(ProgrammaticSwipe.RIGHT)
                                    else -> {
                                        scope.launch {
                                            launch { offsetX.animateTo(0f, snapBackSpec) }
                                            launch { offsetY.animateTo(0f, snapBackSpec) }
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                if (isAnimatingOut) return@detectDragGestures
                                scope.launch {
                                    launch { offsetX.animateTo(0f, snapBackSpec) }
                                    launch { offsetY.animateTo(0f, snapBackSpec) }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                if (isAnimatingOut) return@detectDragGestures
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                    offsetY.snapTo((offsetY.value + dragAmount.y * 0.35f).coerceIn(-120f, 120f))
                                }
                            },
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (!isAnimatingOut && abs(offsetX.value) < 8f) {
                            onTapCard(currentItem)
                        }
                    },
            )
        }
    }
}

@Composable
private fun ScreenshotCardContent(
    item: ScreenshotItem,
    trashStampAlpha: Float,
    keepStampAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val c = OneUi.colors
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val cardShape = if (c.isM3Expressive) RoundedCornerShape(32.dp) else OneUiShapes.Card

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(if (c.isM3Expressive) cs.surfaceContainerHighest else c.surface)
            .then(
                if (c.isM3Expressive) {
                    Modifier.border(1.5.dp, cs.outlineVariant.copy(alpha = 0.45f), cardShape)
                } else {
                    Modifier
                }
            ),
    ) {
        AsyncImage(
            model = remember(item.uri) {
                ImageRequest.Builder(context)
                    .data(item.uri)
                    .crossfade(120)
                    .build()
            },
            contentDescription = item.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (c.isM3Expressive) cs.surfaceContainerHigh
                    else if (c.isDark) Color(0xFF0E0E10)
                    else Color(0xFFE9E9EC)
                ),
        )

        // Directional tint overlay during drag
        if (trashStampAlpha > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(c.negative.copy(alpha = 0.24f * trashStampAlpha))
            )
        } else if (keepStampAlpha > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        (if (c.isM3Expressive) cs.primary else c.positive).copy(alpha = 0.22f * keepStampAlpha)
                    )
            )
        }

        // Swipe-left TRASH stamp (top-right)
        if (trashStampAlpha > 0.02f) {
            SwipeStampPill(
                label = "Trash",
                iconRes = AppIcons.trash(),
                containerColor = if (c.isM3Expressive) cs.errorContainer else c.negative.copy(alpha = 0.92f),
                contentColor = if (c.isM3Expressive) cs.onErrorContainer else Color.White,
                isM3E = c.isM3Expressive,
                alpha = trashStampAlpha,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp),
            )
        }

        // Swipe-right KEEP/LIKE stamp (top-left)
        if (keepStampAlpha > 0.02f) {
            SwipeStampPill(
                label = if (c.isM3Expressive) "Like" else "Keep",
                iconRes = AppIcons.keep(),
                containerColor = if (c.isM3Expressive) cs.primaryContainer else c.positive.copy(alpha = 0.92f),
                contentColor = if (c.isM3Expressive) cs.onPrimaryContainer else Color.White,
                isM3E = c.isM3Expressive,
                alpha = keepStampAlpha,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(18.dp),
            )
        }

        // Bottom caption scrim with metadata
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.4f to Color.Black.copy(alpha = 0.48f),
                        1f to Color.Black.copy(alpha = 0.82f),
                    )
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = item.displayName,
                    style = OneUi.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFFCFCFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (c.isM3Expressive) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val chips = listOfNotNull(
                            item.formattedSize().takeIf { it.isNotBlank() },
                            item.formattedResolution().takeIf { it.isNotBlank() },
                            item.formattedDate().takeIf { it.isNotBlank() },
                        )
                        chips.forEach { chipText ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = chipText,
                                    style = OneUi.type.caption.copy(fontWeight = FontWeight.Medium),
                                    color = Color(0xFFFCFCFF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                } else {
                    val meta = listOfNotNull(
                        item.formattedDate().takeIf { it.isNotBlank() },
                        item.formattedSize(),
                        item.formattedResolution().takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    Text(
                        text = meta,
                        style = OneUi.type.caption,
                        color = Color(0xCCFCFCFF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeStampPill(
    label: String,
    iconRes: Int,
    containerColor: Color,
    contentColor: Color,
    isM3E: Boolean,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    val shape = if (isM3E) RoundedCornerShape(20.dp) else OneUiShapes.Capsule
    Row(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
                val s = 0.82f + 0.18f * alpha
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .background(containerColor)
            .border(
                width = if (isM3E) 2.dp else 1.5.dp,
                color = contentColor.copy(alpha = 0.35f),
                shape = shape,
            )
            .padding(
                horizontal = if (isM3E) 18.dp else 16.dp,
                vertical = if (isM3E) 11.dp else 9.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(if (isM3E) 20.dp else 18.dp),
        )
        Text(
            text = label,
            style = OneUi.type.button.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
        )
    }
}
