package com.example.myapplication_2

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sin

/** Two photos in a pile. `progress` goes 0 to 1 while the front photo slides out and goes to the back. */
class PhotoStack {
    var front by mutableIntStateOf(0)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var side by mutableFloatStateOf(-1f)                   // -1 = slides out to the left, 1 = to the right
        private set
    private val turn = MutatorMutex()                      // only one movement at a time; a finger always wins

    suspend fun next() = turn.mutate {
        val time = ((1f - progress) * 800).toInt().coerceAtLeast(200)
        animate(progress, 1f, animationSpec = tween(time, easing = FastOutSlowInEasing)) { v, _ -> progress = v }
        front = 1 - front
        progress = 0f
    }

    suspend fun goBack() = turn.mutate { animate(progress, 0f, animationSpec = tween(250)) { v, _ -> progress = v } }

    suspend fun hold() = turn.mutate(MutatePriority.UserInput) { }

    fun drag(pixels: Float, width: Float) {
        if (progress == 0f && pixels != 0f) side = pixels.sign
        progress = (progress + pixels * side / (3f * width)).coerceIn(0f, 0.98f)
    }
}

@Composable
fun PhotoCarousel(stack: PhotoStack, onClick: () -> Unit) {
    LaunchedEffect(stack) { if (stack.progress != 0f) stack.goBack() }       // tidy up if it was left half way
    val width = with(LocalDensity.current) { 412.dp.toPx() }
    Box(
        Modifier.fillMaxWidth().height(230.dp)
            .draggable(
                rememberDraggableState { stack.drag(it, width) }, Orientation.Horizontal,
                onDragStarted = { stack.hold() },
                onDragStopped = { speed ->
                    val flicked = abs(speed) > 600f && speed.sign == stack.side
                    if (stack.progress > 0.1f || flicked) stack.next() else stack.goBack()
                },
            )
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
        Alignment.TopCenter,
    ) {
        Box(Modifier.requiredSize(412.dp, 230.dp)) {
            StackedPhoto(stack, 0, R.drawable.banner_front)
            StackedPhoto(stack, 1, R.drawable.banner_back)
            // The words fade out with the old photo and fade in with the new one
            Box(Modifier.zIndex(3f).graphicsLayer { alpha = (abs(1f - 2f * stack.progress) * 1.5f - 0.5f).coerceIn(0f, 1f) }) {
                Label("4 favorites\nexpiring soon", 20, 23, Modifier.offset(59.dp, 138.dp), FontWeight.SemiBold, Color.White, Poppins)
                Label("Sephora, Adidas, GAP, Wendy’s, use rewards now", 13, 16, Modifier.offset(59.dp, 192.dp), FontWeight.SemiBold, Color.White, maxLines = 1)
            }
        }
    }
}

@Composable
private fun StackedPhoto(stack: PhotoStack, index: Int, picture: Int) {
    val onTop by remember(stack) { derivedStateOf { (index == stack.front) == (stack.progress < 0.5f) } }
    Box(
        Modifier.zIndex(if (onTop) 2f else 1f).size(347.2.dp, 173.dp).graphicsLayer {
            val leaving = index == stack.front
            val p = if (leaving) stack.progress else 1f - stack.progress      // 0 = front place, 1 = back place
            val out = if (leaving) sin(PI * stack.progress).toFloat() * stack.side else 0f
            translationX = lerp(31.4f, 43.7f, p).dp.toPx() + out * 390.dp.toPx()
            translationY = lerp(50.5f, 9f, p).dp.toPx()
            rotationZ = lerp(-3f, 3f, p) + out * 6f
            shape = RoundedCornerShape(28.dp)
            clip = true
        },
    ) {
        Pic(picture, Modifier.fillMaxSize(), scale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color(0xB3000000))))
    }
}

/**
 * Moves the two carousels by themselves, one after the other, never both at once.
 * Waits while the user is touching or scrolling, and skips a carousel that is off the screen.
 */
@Composable
fun AutoPlay(active: Boolean, page: LazyListState, cards: LazyListState, stack: PhotoStack) {
    val touching by cards.interactionSource.collectIsDraggedAsState()
    val step = with(LocalDensity.current) { 329.dp.toPx() }                  // one card and its gap
    LaunchedEffect(active, touching) {
        if (!active || touching) return@LaunchedEffect
        var cardsTurn = true
        while (true) {
            delay(3500)
            if (page.isScrollInProgress || cards.isScrollInProgress || stack.progress != 0f) continue
            val visible = page.layoutInfo.visibleItemsInfo.map { it.index }
            try {
                if (cardsTurn && 0 in visible) {
                    if (cards.canScrollForward) cards.animateScrollBy(step, tween(700)) else cards.animateScrollToItem(0)
                } else if (1 in visible) stack.next()
            } catch (e: CancellationException) {
                currentCoroutineContext().ensureActive()                     // a finger stopped the movement: carry on later
            }
            cardsTurn = !cardsTurn
        }
    }
}
