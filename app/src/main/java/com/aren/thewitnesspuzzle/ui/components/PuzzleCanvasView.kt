package com.aren.thewitnesspuzzle.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aren.thewitnesspuzzle.game.Game

@Composable
fun PuzzleCanvasView(
    game: Game,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, game) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    game.surfaceView?.onResume()
                    game.update()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    game.surfaceView?.onPause()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                game.surfaceView?.onPause()
            } catch (_: Exception) {}
        }
    }

    AndroidView(
        factory = {
            game.surfaceView.apply {
                // Ensure parent can measure properly
            }
        },
        update = {
            game.update()
        },
        modifier = modifier.fillMaxSize()
    )
}
