package com.example.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.SwaStatusChip
import com.example.ui.components.SwaTopBar
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val backend by viewModel.hardwareBackend.collectAsStateWithLifecycle()
    val language by viewModel.voiceLanguage.collectAsStateWithLifecycle()
    val autoSpeak by viewModel.autoSpeak.collectAsStateWithLifecycle()
    val modelProfile by viewModel.modelProfile.collectAsStateWithLifecycle()

    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SwaTopBar(
                title = "OS Settings",
                subtitle = "Local Hardware & AI Engine Architecture",
                actions = {
                    SwaStatusChip("100% ON-DEVICE", isActive = true)
                }
            )
        },
        containerColor = SwaBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. On-Device Model Config
            item {
                SectionHeader("ON-DEVICE AI ENGINE ARCHITECTURE")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Active Engine", color = SwaMutedText, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            SwaStatusChip(modelProfile, isActive = true)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Architecture: On-Device Hybrid Intent & Local Action Planner. Operates 100% offline with zero cloud server dependencies.",
                            color = SwaMutedText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Inference Acceleration", color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            Row {
                                FilterChip(
                                    selected = backend == "GPU",
                                    onClick = { viewModel.setHardwareBackend("GPU") },
                                    label = { Text("GPU", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SwaAcidLime, selectedLabelColor = SwaBackground)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FilterChip(
                                    selected = backend == "CPU",
                                    onClick = { viewModel.setHardwareBackend("CPU") },
                                    label = { Text("CPU", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SwaAcidLime, selectedLabelColor = SwaBackground)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Voice & Language Controls
            item {
                SectionHeader("VOICE & LANGUAGE PREFERENCES")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Speech Recognizer Language", color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            Row {
                                FilterChip(
                                    selected = language == "en-IN",
                                    onClick = { viewModel.setVoiceLanguage("en-IN") },
                                    label = { Text("English (IN)", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SwaAcidLime, selectedLabelColor = SwaBackground)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FilterChip(
                                    selected = language == "hi-IN",
                                    onClick = { viewModel.setVoiceLanguage("hi-IN") },
                                    label = { Text("Hindi (IN)", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SwaAcidLime, selectedLabelColor = SwaBackground)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Auto-Speak Responses (TTS)", color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            Switch(
                                checked = autoSpeak,
                                onCheckedChange = { viewModel.setAutoSpeak(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = SwaAcidLime, checkedTrackColor = SwaSurfaceVariant)
                            )
                        }
                    }
                }
            }

            // 3. Local Data & Workspace Controls
            item {
                SectionHeader("WORKSPACE DATA & BACKUP")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = { showResetDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SwaSurfaceVariant, contentColor = SwaErrorRed),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SwaErrorRed),
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.fillMaxWidth().testTag("reset_workspace_button")
                        ) {
                            Text("RESET DEMO WORKSPACE (AMINA'S STORE)", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // 4. Privacy & System Info
            item {
                SectionHeader("PRIVACY ARCHITECTURE & VERSION")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "SwaPilot v1.0.0 (Build 2026.07)\n" +
                                    "• Storage: Room SQLite Private Db\n" +
                                    "• Model Format: .litertlm 4-bit\n" +
                                    "• Internet Permission: Isolated to optional downloads only.",
                            color = SwaMutedText,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SwaSurface,
            titleContentColor = SwaWarmOffWhite,
            textContentColor = SwaWarmOffWhite,
            title = { Text("Reset Workspace?", fontFamily = FontFamily.Monospace) },
            text = { Text("This will restore Amina's Store seed data (sales, inventory, follow-ups).", fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetWorkspace()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SwaErrorRed, contentColor = SwaBackground)
                ) {
                    Text("RESET DATA", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetDialog = false }) {
                    Text("CANCEL", color = SwaMutedText, fontFamily = FontFamily.Monospace)
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = SwaMutedText,
        fontSize = 11.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}
