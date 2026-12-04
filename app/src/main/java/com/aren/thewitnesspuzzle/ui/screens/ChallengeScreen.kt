package com.aren.thewitnesspuzzle.ui.screens

import android.content.Context
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aren.thewitnesspuzzle.R
import com.aren.thewitnesspuzzle.game.Game
import com.aren.thewitnesspuzzle.puzzle.animation.PuzzleFadeInAnimation
import com.aren.thewitnesspuzzle.puzzle.factory.*
import com.aren.thewitnesspuzzle.puzzle.sound.Sounds
import com.aren.thewitnesspuzzle.render.PuzzleRenderer
import com.aren.thewitnesspuzzle.ui.components.PuzzleCanvasView
import com.aren.thewitnesspuzzle.ui.theme.WitnessAmber
import com.aren.thewitnesspuzzle.ui.theme.WitnessCyan
import com.aren.thewitnesspuzzle.ui.theme.WitnessGreen
import com.aren.thewitnesspuzzle.ui.theme.WitnessRed
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.Random

enum class ChallengeState {
    IDLE, RUNNING, WON, LOST
}

@Composable
fun ChallengeScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val random = remember { Random() }

    // Build the authentic Challenge sequence
    val challengeFactories = remember {
        listOf(
            ChallengeMaze1PuzzleFactory(context),
            ChallengeMaze2PuzzleFactory(context),
            ChallengeMaze3PuzzleFactory(context),
            ChallengeTwoHexPuzzleFactory(context),
            ChallengeMazePuzzleFactory(context),
            ChallengeSymmetryPuzzleFactory(context),
            ChallengeSunBlocksPuzzleFactory(context),
            ChallengeSunHexagonPuzzleFactory(context),
            ChallengeTwoSquarePuzzleFactory(context),
            ChallengeThreeSquarePuzzleFactory(context),
            ChallengeTrianglesPuzzleFactory(context)
        )
    }

    var state by remember { mutableStateOf(ChallengeState.IDLE) }
    var currentIndex by remember { mutableStateOf(0) }
    val totalTimeSeconds = 400 // 6 min 40 sec (standard Witness Challenge duration)
    var timeLeftSeconds by remember { mutableStateOf(totalTimeSeconds) }

    val game = remember {
        Game(context, Game.Mode.PLAY)
    }

    var showExitConfirmDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (state == ChallengeState.RUNNING) {
            showExitConfirmDialog = true
        } else {
            onNavigateBack()
        }
    }

    var musicPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val prefs = remember {
        context.getSharedPreferences("com.aren.thewitnesspuzzle.game", Context.MODE_PRIVATE)
    }
    var isMusicEnabled by remember {
        mutableStateOf(prefs.getBoolean("challenge_music", true))
    }

    fun stopMusic() {
        musicPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            } catch (_: Exception) {}
            musicPlayer = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopMusic()
        }
    }

    fun loadChallengePuzzle(index: Int) {
        if (index < challengeFactories.size) {
            val factory = challengeFactories[index]
            val puzzle: PuzzleRenderer = factory.generate(game, random)
            game.puzzle = puzzle
            puzzle.addAnimation(PuzzleFadeInAnimation(puzzle, 400))
            game.update()
        }
    }

    // Set on solved
    LaunchedEffect(game, currentIndex, state) {
        game.setOnSolved {
            if (state == ChallengeState.RUNNING) {
                val nextIndex = currentIndex + 1
                if (nextIndex >= challengeFactories.size) {
                    stopMusic()
                    state = ChallengeState.WON
                    game.playSound(Sounds.SUCCESS)
                } else {
                    currentIndex = nextIndex
                    loadChallengePuzzle(nextIndex)
                }
            }
        }
    }

    // Timer coroutine
    LaunchedEffect(state) {
        if (state == ChallengeState.RUNNING) {
            while (timeLeftSeconds > 0 && state == ChallengeState.RUNNING) {
                delay(1000L)
                timeLeftSeconds--
            }
            if (timeLeftSeconds <= 0 && state == ChallengeState.RUNNING) {
                stopMusic()
                state = ChallengeState.LOST
                game.playSound(Sounds.ABORT_TRACING)
            }
        }
    }

    fun startChallenge() {
        currentIndex = 0
        timeLeftSeconds = totalTimeSeconds
        state = ChallengeState.RUNNING
        game.playSound(Sounds.CHALLENGE_START)

        stopMusic()
        if (isMusicEnabled) {
            try {
                musicPlayer = MediaPlayer.create(context, R.raw.challenge_music)?.apply {
                    isLooping = true
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        loadChallengePuzzle(0)
    }

    fun abortChallenge() {
        stopMusic()
        state = ChallengeState.IDLE
        game.playSound(Sounds.CABLE_UNPOWERED)
        game.puzzle?.clearCursor()
        game.puzzle?.resetAnimation()
        game.update()
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (state == ChallengeState.IDLE) {
            // Idle Introduction Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = WitnessAmber,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "THE CHALLENGE",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = WitnessAmber
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Solve a sequence of 11 procedurally generated puzzles before the music stops.\n" +
                            "Mazes, Twin Lines, Sun Pairs, Hexagons, and Triangles await.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Toggle for Challenge classical music
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isMusicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                                contentDescription = null,
                                tint = if (isMusicEnabled) WitnessAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text(
                                    text = "Musique du Challenge",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Grieg - Dans l'antre du roi de la montagne",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isMusicEnabled,
                            onCheckedChange = { checked ->
                                isMusicEnabled = checked
                                prefs.edit().putBoolean("challenge_music", checked).apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = WitnessAmber
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { startChallenge() },
                    colors = ButtonDefaults.buttonColors(containerColor = WitnessAmber),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "START CHALLENGE",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Status Bar (cleanly above the puzzle)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (state == ChallengeState.RUNNING) {
                                            showExitConfirmDialog = true
                                        } else {
                                            abortChallenge()
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Abort", modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Puzzle ${currentIndex + 1} / ${challengeFactories.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = WitnessAmber
                                )
                            }

                            val minutes = timeLeftSeconds / 60
                            val seconds = timeLeftSeconds % 60
                            val timeStr = String.format(Locale.ROOT, "%02d:%02d", minutes, seconds)
                            val timerColor = if (timeLeftSeconds < 60) WitnessRed else WitnessCyan

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = timeStr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = timerColor
                                )
                            }
                        }

                        // Progress bar
                        val progress = (currentIndex.toFloat()) / challengeFactories.size.toFloat()
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = WitnessAmber,
                            trackColor = Color(0xFF333333)
                        )
                    }
                }

                // Center Area: OpenGL Puzzle Canvas with victory/lost dialog overlays
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    PuzzleCanvasView(
                        game = game,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Victory Dialog / Overlay
                    if (state == ChallengeState.WON) {
                        Surface(
                            color = Color(0xEE101E14),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(2.dp, WitnessGreen),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = WitnessAmber, modifier = Modifier.size(56.dp))
                                Text(
                                    text = "CHALLENGE COMPLETED!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = WitnessGreen
                                )
                                val elapsed = totalTimeSeconds - timeLeftSeconds
                                Text(
                                    text = "Time: ${elapsed / 60}m ${elapsed % 60}s",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = { startChallenge() },
                                    colors = ButtonDefaults.buttonColors(containerColor = WitnessGreen)
                                ) {
                                    Text("Play Again", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Lost / TLE Overlay
                    if (state == ChallengeState.LOST) {
                        Surface(
                            color = Color(0xEE2A1212),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(2.dp, WitnessRed),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(Icons.Default.HourglassDisabled, contentDescription = null, tint = WitnessRed, modifier = Modifier.size(56.dp))
                                Text(
                                    text = "TIME EXPIRED",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = WitnessRed
                                )
                                Text(
                                    text = "The record player stopped. The cable lost power.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedButton(onClick = { abortChallenge() }) {
                                        Text("Exit")
                                    }
                                    Button(
                                        onClick = { startChallenge() },
                                        colors = ButtonDefaults.buttonColors(containerColor = WitnessAmber)
                                    ) {
                                        Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            title = {
                Text(text = "Abandonner le Challenge ?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = "Un défi est en cours. Si vous quittez maintenant, votre progression sera perdue.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        abortChallenge()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WitnessRed)
                ) {
                    Text("Abandonner", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmDialog = false }) {
                    Text("Continuer le défi")
                }
            }
        )
    }
}
