package com.aren.thewitnesspuzzle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import com.aren.thewitnesspuzzle.game.Game
import com.aren.thewitnesspuzzle.game.GameSettings
import com.aren.thewitnesspuzzle.puzzle.animation.PuzzleFadeInAnimation
import com.aren.thewitnesspuzzle.puzzle.factory.Difficulty
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactory
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactoryManager
import com.aren.thewitnesspuzzle.render.PuzzleRenderer
import com.aren.thewitnesspuzzle.ui.components.PuzzleCanvasView
import com.aren.thewitnesspuzzle.ui.theme.WitnessAmber
import com.aren.thewitnesspuzzle.ui.theme.WitnessCyan
import com.aren.thewitnesspuzzle.ui.theme.WitnessGreen
import java.util.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayScreen(
    initialCategory: String? = null,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gameSettings = remember { GameSettings(context) }
    val factoryManager = remember { PuzzleFactoryManager(context) }
    val allFactories = remember { factoryManager.allPuzzleFactories }

    var selectedCategory by remember { mutableStateOf(initialCategory ?: "All") }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var isSolved by remember { mutableStateOf(false) }
    var soundEnabled by remember { mutableStateOf(gameSettings.soundsEnabled) }
    var currentFactoryName by remember { mutableStateOf("") }

    val random = remember { Random() }

    val filteredFactories = remember(selectedCategory, selectedDifficulty) {
        allFactories.filter { factory ->
            val matchCategory = if (selectedCategory == "All") true else {
                val folderUuid = factory.config.parentFolderUuid
                val folder = factoryManager.getFolder(folderUuid)
                folder?.name.equals(selectedCategory, ignoreCase = true)
            }
            val matchDifficulty = if (selectedDifficulty == null) true else {
                factory.difficulty == selectedDifficulty
            }
            matchCategory && matchDifficulty
        }.ifEmpty { allFactories }
    }

    // Initialize Game engine
    val game = remember {
        Game(context, Game.Mode.PLAY).apply {
            setOnSolved {
                isSolved = true
            }
        }
    }

    fun loadNewPuzzle() {
        if (filteredFactories.isEmpty()) return
        val chosenFactory = filteredFactories[random.nextInt(filteredFactories.size)]
        currentFactoryName = chosenFactory.name
        val newPuzzle: PuzzleRenderer = chosenFactory.generate(game, random)
        game.puzzle = newPuzzle
        newPuzzle.addAnimation(PuzzleFadeInAnimation(newPuzzle, 600))
        game.update()
        isSolved = false
    }

    LaunchedEffect(filteredFactories) {
        loadNewPuzzle()
    }

    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Top Control Bar (Fixed height, cleanly above the puzzle canvas)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = currentFactoryName.ifEmpty { "Witness Puzzle" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = WitnessAmber,
                                maxLines = 1
                            )
                            Text(
                                text = if (selectedCategory == "All") "Random Mode" else "Area: $selectedCategory",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val nextSound = !soundEnabled
                                soundEnabled = nextSound
                                gameSettings.soundsEnabled = nextSound
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "Toggle Sound",
                                tint = if (soundEnabled) WitnessCyan else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                game.puzzle?.clearCursor()
                                game.puzzle?.resetAnimation()
                                game.update()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset Line", modifier = Modifier.size(20.dp))
                        }

                        Button(
                            onClick = { loadNewPuzzle() },
                            colors = ButtonDefaults.buttonColors(containerColor = WitnessAmber),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Next",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Filter Row: Horizontally scrollable so category chips never wrap or get cut off
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val categories = listOf("All", "Locks", "Entry Area", "Glass Factory", "Quarry", "Swamp", "Treehouse", "Challenge")
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WitnessAmber.copy(alpha = 0.25f),
                                selectedLabelColor = WitnessAmber
                            ),
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }
            }
        }

        // Center Area: OpenGL Puzzle Canvas (occupies exact remaining space without overlap)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            PuzzleCanvasView(
                game = game,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom Solved Banner
            if (isSolved) {
                Surface(
                    color = Color(0xEE111E16),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WitnessGreen),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = WitnessGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Panel Solved!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = WitnessGreen
                            )
                            Text(
                                text = "Cable powered. Route validated.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = { loadNewPuzzle() },
                            colors = ButtonDefaults.buttonColors(containerColor = WitnessGreen),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Next Puzzle",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
