package com.ebot.ui.wheelCarousel

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin


@Stable
class WheelCarouselState(initIndex: Int = 0) {

    var offset by mutableFloatStateOf(initIndex.toFloat())
        private set

    internal var itemCount by mutableIntStateOf(0)

    /** Index of the item currently closest to the center. */
    val selectedIndex: Int by derivedStateOf {
        val n = itemCount
        when {
            n == 0 -> 0
            else -> offset.roundToInt().coerceIn(0, n - 1)
        }
    }

    private val mutex = MutatorMutex()


    internal fun dragBy(delta: Float, itemSize: Float, itemSpacing: Float) {
        val itemsPerPx = calculateItemsPerPx(itemSize, itemSpacing)
        offset = (offset - delta * itemsPerPx).coerceIn(0f, (itemCount - 1).toFloat())
    }

    /** Smoothly rotate to [index], taking the shortest way round when looping. */
    suspend fun animateScrollToItem(index: Int) {
        if (itemCount == 0) return
        val target = index.coerceIn(0, itemCount - 1).toFloat()
        animateOffsetTo(target, 0f)
    }

    /** Cancels any running fling/snap so the finger takes over instantly. */
    internal suspend fun stopAnimation() {
        mutex.mutate(MutatePriority.UserInput) {}
    }

    /** Decelerate with [velocity] (px per second), then snap to the nearest item. */
    internal suspend fun fling(velocity: Float, itemSize: Float, itemSpacing: Float) {
        val itemPerSecond = calculateItemsPerSecond(velocity = velocity, itemSize = itemSize, itemSpacing = itemSpacing)
        if (itemCount == 0) return
        var target = exponentialDecay<Float>(frictionMultiplier = 1.5f)
            .calculateTargetValue(offset, itemPerSecond)
            .roundToInt()
            .toFloat()
        target = target.coerceIn(0f, (itemCount - 1).toFloat())
        animateOffsetTo(target, velocity)
    }

    private suspend fun animateOffsetTo(target: Float, velocity: Float) = mutex.mutate {
        animate(
            initialValue = offset,
            targetValue = target,
            initialVelocity = velocity,
            animationSpec = tween(300, easing = FastOutSlowInEasing),
        ) { value, _ -> offset = value }
    }

    internal fun calculateItemsPerSecond(
        velocity: Float,
        itemSize: Float,
        itemSpacing: Float
    ): Float {
        val itemsPerPx = calculateItemsPerPx(itemSize = itemSize, itemSpacing = itemSpacing)
        return -velocity * itemsPerPx
    }

    internal fun calculateItemsPerPx(itemSize: Float, itemSpacing: Float): Float {
        return 1f / (itemSize * itemSpacing)
    }

    companion object {
        val Saver: Saver<WheelCarouselState, Float> = Saver(
            save = { it.offset },
            restore = { WheelCarouselState(it.roundToInt()) },
        )
    }

}


@Composable
fun rememberWheelCarouselState(initIndex: Int): WheelCarouselState {
    return rememberSaveable(saver = WheelCarouselState.Saver) { WheelCarouselState(initIndex) }
}

private fun lerpF(start: Float, stop: Float, fraction: Float) =
    start + (stop - start) * fraction.coerceIn(0f, 1f)


@Composable
fun <T>WheelCarousel(
    modifier: Modifier = Modifier,
    state: WheelCarouselState = rememberWheelCarouselState(initIndex = 1),
    items: List<T>,
    itemSpacing: Float = 1.1f,
    itemSize: DpSize = DpSize(140.dp, 200.dp),
    key: (T) -> Any= {},
    onCurrentChanged: (Int) -> Unit= {},
    itemContent: @Composable (item: T, index: Int, focus: Float) -> Unit,
) {
    val n = items.size

    require(n >= 3) { "must be at least three items" }

    SideEffect {
        state.itemCount = n
    }

    LaunchedEffect(state) {
        snapshotFlow { state.selectedIndex }
            .distinctUntilChanged()
            .collect { index ->
                onCurrentChanged(index)
            }
    }

    val density = LocalDensity.current
    val offset = state.offset

    val visibleItems = 5
    val step = (PI / (visibleItems - 1)).toFloat()

    val size = with(density) { itemSize.width.toPx() }
    val center = offset.roundToInt()
    val reach = (PI / 2 / step).toInt() + 1

    val radius = size * itemSpacing / (2f * sin(step /  2f))

    val scope = rememberCoroutineScope()
    val dragState = rememberDraggableState { delta ->
        scope.launch {
            state.dragBy(
                delta = delta,
                itemSize = size,
                itemSpacing = itemSpacing
            )
        }
    }

    Box(
        modifier = modifier.draggable(
            state = dragState,
            orientation = Orientation.Horizontal,
            onDragStarted = { state.stopAnimation() },
            onDragStopped = { velocity ->
                state.fling(
                    velocity,
                    itemSize = size,
                    itemSpacing = itemSpacing
                )
            }
        ),
        contentAlignment = Alignment.Center
    ) {

        for (k in (center - reach) .. (center + reach)) {
            if (k !in 0 until n) continue

            val theta = (k - offset) * step
            if (abs(theta) >= PI / 2) continue

            val index = k.mod(n)
            val focus = cos(theta)
            val shift = sin(theta)

            val degrees = Math.toDegrees(theta.toDouble()).toFloat()
            val current = items[index]

            key(key(current)) {
                Box(
                    modifier = Modifier
                        .zIndex(focus)
                        .size(itemSize)
                        .graphicsLayer {
                            val scale = lerpF(0.35f, 1f, focus)
                            this.translationX = radius * shift
                            this.rotationY = degrees
                            this.scaleX = scale
                            this.scaleY = scale
                            this.alpha = lerpF(0.3f, 1f, focus)
                            this.cameraDistance = 6f * this.density
                        }.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            scope.launch {
                                state.animateScrollToItem(index = index)
                            }
                        },
                ) {
                    itemContent(current, index, focus)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WheelCarouselPreview() {
    WheelCarousel(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp),
        items = listOf(
            Color(0xFF2A7DAA), Color(0xFFA8D76F), Color(0xFFD27878),
            Color(0xFF1B4439), Color(0xFF912E93), Color(0xFFBB1717),
            Color(0xFFDEB746), Color(0xFFD06408), Color(0xFF9C06B1),
            Color(0xFF81CB28), Color(0xFF5F0303), Color(0xB2054299),
        ),
    ) { color, index, focus ->
        Box(
            modifier = Modifier.fillMaxSize()
                .background(
                    color = color,
                    shape = MaterialTheme.shapes.extraLarge
                )
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$index",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}