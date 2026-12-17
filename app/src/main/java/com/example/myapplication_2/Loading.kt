package com.example.myapplication_2

import android.content.res.Resources
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Opens every picture once, in the background, when the app starts.
 * Scrolling and changing screens then never wait for a picture.
 */
object ImageStore {
    private val pictures = ConcurrentHashMap<Int, ImageBitmap>()
    var ready by mutableStateOf(false)
        private set

    operator fun get(id: Int): ImageBitmap? = pictures[id]

    suspend fun load(resources: Resources) {
        if (ready) return
        withContext(Dispatchers.Default) {
            allPictures.forEach { id ->
                // If one picture fails, the app still opens and Pic() loads it the normal way
                runCatching { pictures[id] = ImageBitmap.imageResource(resources, id).also { it.prepareToDraw() } }
            }
        }
        ready = true
    }
}

/** The logo, gently pulsing. Same size and place as the start-up logo, so the two join smoothly. */
@Composable
fun LogoLoading() {
    val pulse by rememberInfiniteTransition(label = "logo").animateFloat(
        1f, 1.1f, infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse",
    )
    Box(Modifier.fillMaxSize().background(PageBg), Alignment.Center) {
        Pic(R.drawable.app_logo, Modifier.size(98.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }, words = "Loading")
    }
}
