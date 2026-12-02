package com.aren.thewitnesspuzzle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aren.thewitnesspuzzle.puzzle.factory.Difficulty
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactory
import com.aren.thewitnesspuzzle.puzzle.factory.PuzzleFactoryManager
import com.aren.thewitnesspuzzle.ui.theme.WitnessAmber
import com.aren.thewitnesspuzzle.ui.theme.WitnessCyan
import com.aren.thewitnesspuzzle.ui.theme.WitnessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onSelectPuzzle: (category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val factoryManager = remember { PuzzleFactoryManager(context) }
    val allFactories = remember { factoryManager.allPuzzleFactories }

    var selectedFolder by remember { mutableStateOf("All") }

    val folders = remember {
        listOf("All", "Locks", "Entry Area", "Glass Factory", "Quarry", "Swamp", "Treehouse", "Challenge")
    }

    val filteredFactories = remember(selectedFolder) {
        if (selectedFolder == "All") {
            allFactories
        } else {
            allFactories.filter { factory ->
                val folderUuid = factory.config.parentFolderUuid
                val folder = factoryManager.getFolder(folderUuid)
                folder?.name.equals(selectedFolder, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Column {
            Text(
                text = "Puzzle Gallery",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = WitnessAmber
            )
            Text(
                text = "${filteredFactories.size} puzzle types available across The Island",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Folder Chips
        ScrollableTabRow(
            selectedTabIndex = folders.indexOf(selectedFolder).coerceAtLeast(0),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = WitnessAmber,
            divider = {}
        ) {
            folders.forEach { folderName ->
                Tab(
                    selected = selectedFolder == folderName,
                    onClick = { selectedFolder = folderName },
                    text = {
                        Text(
                            text = folderName,
                            fontWeight = if (selectedFolder == folderName) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedFolder == folderName) WitnessAmber else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        // Grid of Puzzles
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredFactories) { factory ->
                PuzzleGalleryCard(
                    factory = factory,
                    category = selectedFolder,
                    onPlay = {
                        val folderUuid = factory.config.parentFolderUuid
                        val folder = factoryManager.getFolder(folderUuid)
                        val cat = folder?.name ?: "All"
                        onSelectPuzzle(cat)
                    }
                )
            }
        }
    }
}

@Composable
fun PuzzleGalleryCard(
    factory: PuzzleFactory,
    category: String,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Extension,
                    contentDescription = null,
                    tint = WitnessAmber,
                    modifier = Modifier.size(20.dp)
                )

                val diff = factory.difficulty
                val diffColor = when (diff) {
                    Difficulty.VERY_EASY, Difficulty.EASY, Difficulty.ALWAYS_SOLVABLE -> WitnessGreen
                    Difficulty.NORMAL -> WitnessCyan
                    Difficulty.HARD, Difficulty.VERY_HARD -> WitnessAmber
                    Difficulty.CUSTOM_PATTERN -> WitnessAmber
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = diff?.toUserFriendlyString() ?: "Standard",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = diffColor
                )
            }

            Text(
                text = factory.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )

            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = WitnessAmber),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Solve", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
