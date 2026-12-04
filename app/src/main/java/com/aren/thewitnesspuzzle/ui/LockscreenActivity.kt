package com.aren.thewitnesspuzzle.ui

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import com.aren.thewitnesspuzzle.game.Game
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactory
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactoryManager
import com.aren.thewitnesspuzzle.render.PuzzleRenderer
import com.aren.thewitnesspuzzle.service.LockscreenService
import java.util.Random

class LockscreenActivity : ComponentActivity() {

    companion object {
        var isRunning: Boolean = false
    }

    private lateinit var game: Game
    private lateinit var puzzleFactoryManager: PuzzleFactoryManager
    private var puzzle: PuzzleRenderer? = null

    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == LockscreenService.ACTION_UNLOCK) {
                finishAndDismiss()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isRunning = true

        // Intercept back gesture / button to prevent bypassing the puzzle
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing: puzzle must be solved to dismiss
            }
        })

        // Show when locked & turn screen on (modern APIs)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Fullscreen immersive
        hideSystemUI()

        puzzleFactoryManager = PuzzleFactoryManager(this)
        game = Game(this, Game.Mode.PLAY)

        game.setOnSolved {
            runOnUiThread {
                val intent = Intent(LockscreenService.ACTION_UNLOCK).apply {
                    `package` = packageName
                }
                sendBroadcast(intent)
                finishAndDismiss()
            }
        }

        // Generate puzzle with robust fallback
        val random = Random()
        val profile = puzzleFactoryManager.lockProfile
        val factory: PuzzleFactory? = profile.getRandomPuzzleFactory(random)
            ?: puzzleFactoryManager.allPuzzleFactories.firstOrNull()

        if (factory != null) {
            puzzle = factory.generate(game, random)
            game.puzzle = puzzle
        }

        val container = FrameLayout(this).apply {
            addView(game.surfaceView)
        }
        setContentView(container)

        val filter = IntentFilter(LockscreenService.ACTION_UNLOCK)
        ContextCompat.registerReceiver(
            this,
            unlockReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onResume() {
        super.onResume()
        isRunning = true
        hideSystemUI()
    }

    override fun onPause() {
        super.onPause()
        if (isFinishing) {
            isRunning = false
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        hideSystemUI()
    }

    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
        }
    }

    private fun finishAndDismiss() {
        isRunning = false
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            keyguardManager?.requestDismissKeyguard(this, null)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            finishAndRemoveTask()
        } else {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        try {
            unregisterReceiver(unlockReceiver)
        } catch (_: Exception) {}
    }
}
