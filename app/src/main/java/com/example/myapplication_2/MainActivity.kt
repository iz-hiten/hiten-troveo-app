package com.example.myapplication_2

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val clear = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(clear, clear)          // draw behind the phone's own clock and battery
        setContent { App() }
    }
}

/** Shows the logo until the pictures are ready, then the app. */
@Composable
fun App() {
    val resources = LocalContext.current.resources
    LaunchedEffect(Unit) { ImageStore.load(resources) }
    Crossfade(ImageStore.ready, animationSpec = tween(350), label = "start") { ready -> if (ready) FitToPhone { Screens() } else LogoLoading() }
}

/** The design is 412 wide. This scales all of it to the phone's real width, so nothing is cut on a narrow phone. */
@Composable
private fun FitToPhone(content: @Composable () -> Unit) {
    val real = LocalDensity.current
    val width = LocalWindowInfo.current.containerSize.width
    val scale = if (width == 0 || width / real.density > 600f) real.density else width / 412f
    CompositionLocalProvider(LocalDensity provides Density(scale, 1f), content = content)
}

/** The detail screen slides over the home screen. Home stays underneath, so going back is instant and keeps your place. */
@Composable
private fun Screens() {
    var showDetail by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        Box(if (showDetail) Modifier.clearAndSetSemantics { } else Modifier) { HomeScreen(active = !showDetail) { showDetail = true } }
        AnimatedVisibility(showDetail, enter = slideInHorizontally(tween(320)) { it }, exit = slideOutHorizontally(tween(280)) { it }) {
            DetailScreen { showDetail = false }
        }
    }
    BackHandler(showDetail) { showDetail = false }
}
