package com.aren.thewitnesspuzzle.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aren.thewitnesspuzzle.game.GameSettings
import com.aren.thewitnesspuzzle.service.LockscreenService
import com.aren.thewitnesspuzzle.ui.theme.WitnessAmber
import com.aren.thewitnesspuzzle.ui.theme.WitnessCyan
import com.aren.thewitnesspuzzle.ui.theme.WitnessGreen
import com.aren.thewitnesspuzzle.ui.theme.WitnessRed

@Composable
fun HomeScreen(
    onNavigateToPlay: (category: String?) -> Unit,
    onNavigateToChallenge: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gameSettings = remember { GameSettings(context) }
    val prefs = remember { context.getSharedPreferences("com.aren.thewitnesspuzzle.prefs", Context.MODE_PRIVATE) }

    var isServiceEnabled by remember {
        mutableStateOf(prefs.getBoolean("lockscreen_service_enabled", false))
    }

    // Check overlay permission
    var hasOverlayPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else true
        )
    }

    // Refresh overlay state on resume
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            hasOverlayPermission = Settings.canDrawOverlays(context)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Extension,
                        contentDescription = null,
                        tint = WitnessAmber,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = "THE WITNESS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = WitnessAmber
                        )
                        Text(
                            text = "Lock Screen & Puzzle Companion",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "A tribute to Jonathan Blow's masterpiece. Solve procedurally generated grid, symmetry, and rule-based puzzles on your screen or directly at unlock.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onNavigateToPlay(null) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = WitnessAmber)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Quick Play", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onNavigateToChallenge,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WitnessCyan)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = WitnessCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Challenge", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Lockscreen Service Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isServiceEnabled) WitnessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column {
                            Text(
                                text = "Lock Screen Service",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isServiceEnabled) "Active • Presents puzzle on screen lock" else "Inactive",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isServiceEnabled) WitnessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = isServiceEnabled,
                        onCheckedChange = { enabled ->
                            isServiceEnabled = enabled
                            prefs.edit().putBoolean("lockscreen_service_enabled", enabled).apply()
                            val serviceIntent = Intent(context, LockscreenService::class.java)
                            if (enabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(serviceIntent)
                                } else {
                                    context.startService(serviceIntent)
                                }
                            } else {
                                context.stopService(serviceIntent)
                            }
                        }
                    )
                }

                // Overlay Permission Check Banner
                if (!hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    Surface(
                        color = Color(0xFF332014),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = WitnessAmber)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Overlay Permission Required",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = WitnessAmber
                                )
                                Text(
                                    text = "To show puzzles over the lock screen on Pixel 8 and Galaxy Tab S8, allow 'Display over other apps'.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WitnessAmber)
                            ) {
                                Text("Grant", color = Color.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Category Showcase Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Puzzle Areas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(
                onClick = onNavigateToGallery,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    text = "View Gallery",
                    color = WitnessAmber,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = WitnessAmber,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryTile(
                title = "Entry Area",
                description = "Basics & intro lines",
                color = WitnessCyan,
                icon = Icons.Default.Explore,
                onClick = { onNavigateToPlay("Entry Area") },
                modifier = Modifier.weight(1f)
            )
            CategoryTile(
                title = "Locks",
                description = "Classic maze & sequence",
                color = WitnessAmber,
                icon = Icons.Default.LockOpen,
                onClick = { onNavigateToPlay("Locks") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryTile(
                title = "Glass Factory",
                description = "Symmetry & twin beams",
                color = WitnessCyan,
                icon = Icons.AutoMirrored.Filled.CompareArrows,
                onClick = { onNavigateToPlay("Glass Factory") },
                modifier = Modifier.weight(1f)
            )
            CategoryTile(
                title = "Quarry",
                description = "Hexagons & Elimination",
                color = WitnessGreen,
                icon = Icons.Default.Category,
                onClick = { onNavigateToPlay("Quarry") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryTile(
                title = "Swamp",
                description = "Tetrominoes & shapes",
                color = WitnessRed,
                icon = Icons.Default.Widgets,
                onClick = { onNavigateToPlay("Swamp") },
                modifier = Modifier.weight(1f)
            )
            CategoryTile(
                title = "Treehouse",
                description = "Stars & Color pairs",
                color = Color(0xFFFFB74D),
                icon = Icons.Default.WbSunny,
                onClick = { onNavigateToPlay("Treehouse") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CategoryTile(
    title: String,
    description: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color)
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
