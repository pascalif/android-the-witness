package com.aren.thewitnesspuzzle.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.aren.thewitnesspuzzle.game.GameSettings
import com.aren.thewitnesspuzzle.service.LockscreenService
import com.aren.thewitnesspuzzle.ui.LockscreenActivity
import com.aren.thewitnesspuzzle.ui.theme.WitnessAmber
import com.aren.thewitnesspuzzle.ui.theme.WitnessCyan
import com.aren.thewitnesspuzzle.ui.theme.WitnessGreen
import com.aren.thewitnesspuzzle.ui.theme.WitnessRed

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gameSettings = remember { GameSettings(context) }
    val prefs = remember { context.getSharedPreferences("com.aren.thewitnesspuzzle.prefs", Context.MODE_PRIVATE) }

    var isServiceEnabled by remember {
        mutableStateOf(prefs.getBoolean("lockscreen_service_enabled", false))
    }
    var soundsEnabled by remember { mutableStateOf(gameSettings.soundsEnabled) }
    var bloomEnabled by remember { mutableStateOf(gameSettings.bloomEnabled) }
    var holdingEnabled by remember { mutableStateOf(gameSettings.holdingPuzzles) }
    var lockDelay by remember { mutableIntStateOf(gameSettings.lockDelay) }

    var hasOverlayPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else true
        )
    }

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
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = WitnessAmber
        )

        // Lockscreen Service Section
        Text(
            text = "Lock Screen Service",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = WitnessAmber
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Lock Screen",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Show puzzle when device is turned on",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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

                HorizontalDivider(color = Color(0xFF2C353F))

                // Overlay Permission Item
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Draw Over Other Apps",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (hasOverlayPermission) "Permission granted ✓" else "Required on Android 10-15 to display over lockscreen",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasOverlayPermission) WitnessGreen else WitnessRed
                        )
                    }
                    if (!hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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
                            Text("Configure", color = Color.Black, fontSize = 12.sp)
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF2C353F))

                // Test Button
                Button(
                    onClick = {
                        val testIntent = Intent(context, LockscreenActivity::class.java)
                        testIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(testIntent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = WitnessCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test Lock Screen View Now", color = WitnessCyan)
                }
            }
        }

        // Lock Delay Section
        Text(
            text = "Lock Delay (seconds)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = WitnessAmber
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Delay after screen off before locking: ${lockDelay}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 5, 10, 30).forEach { sec ->
                        FilterChip(
                            selected = lockDelay == sec,
                            onClick = {
                                lockDelay = sec
                                gameSettings.lockDelay = sec
                            },
                            label = { Text("${sec}s") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WitnessAmber.copy(alpha = 0.25f),
                                selectedLabelColor = WitnessAmber
                            )
                        )
                    }
                }
            }
        }

        // Puzzle & Graphics Options
        Text(
            text = "Puzzle & Effects",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = WitnessAmber
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Authentic Sound Effects", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("Witness panel tracing and cable audio", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = soundsEnabled,
                        onCheckedChange = {
                            soundsEnabled = it
                            gameSettings.soundsEnabled = it
                        }
                    )
                }

                HorizontalDivider(color = Color(0xFF2C353F))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("HDR Bloom & Line Glow", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("OpenGL post-processing shader bloom", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = bloomEnabled,
                        onCheckedChange = {
                            bloomEnabled = it
                            gameSettings.bloomEnabled = it
                        }
                    )
                }

                HorizontalDivider(color = Color(0xFF2C353F))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Hold Unsolved Puzzle", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("Keep the same puzzle until solved", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = holdingEnabled,
                        onCheckedChange = {
                            holdingEnabled = it
                            gameSettings.holdingPuzzles = it
                        }
                    )
                }
            }
        }

        // Disclaimer & Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("About The Witness LockScreen", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "Based on Jonathan Blow's video game 'The Witness'. All rights belong to Jonathan Blow and Thekla, Inc.\n\n" +
                            "This sideloaded app is built for personal amusement and practice. To unlock in any emergency, you can use the system unlock or reboot your device.\n\n" +
                            "Direct installation compatible with Pixel 8 and Galaxy Tab S8 (Android 12 to 15).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
