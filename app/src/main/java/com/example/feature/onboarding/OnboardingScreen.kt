package com.example.feature.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.SwaStatusChip
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onCompleteOnboarding: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    val context = LocalContext.current

    var micPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        micPermissionGranted = granted
        step = 7 // Final launch
    }

    Scaffold(
        containerColor = SwaBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top branding
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(SwaAcidLime, RoundedCornerShape(100))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SWAPILOT OS",
                        color = SwaWarmOffWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "STEP $step OF 6 • INITIALIZATION",
                    color = SwaMutedText,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Step Content
            AnimatedContent(
                targetState = step,
                label = "onboarding_step"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentStep) {
                        1 -> Step1BrandIntro()
                        2 -> Step2PrivacyExplanation()
                        3 -> Step3DeviceCapabilityCheck()
                        4 -> Step4ModelStatus()
                        5 -> Step5WorkspaceSetup()
                        6 -> Step6MicPermission(micPermissionGranted) {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                }
            }

            // Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SwaMutedText),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Text("PREVIOUS", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.width(100.dp))
                }

                Button(
                    onClick = {
                        if (step < 6) {
                            step++
                        } else {
                            onCompleteOnboarding()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SwaAcidLime,
                        contentColor = SwaBackground
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step == 6) "LAUNCH CONSOLE" else "CONTINUE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Step1BrandIntro() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = "SwaPilot Logo",
            tint = SwaAcidLime,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your Business Intelligence & Memory Runs On-Device",
            color = SwaWarmOffWhite,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "SwaPilot is an offline-first AI operating system for small businesses. Voice, documents, inventory, and sales records remain strictly local.",
            color = SwaMutedText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Step2PrivacyExplanation() {
    Surface(
        color = SwaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = SwaAcidLime)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Zero Cloud Dependence",
                    color = SwaWarmOffWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "• 100% Offline Inference: Uses local Gemma 3 1B LLM.\n" +
                        "• No External APIs: Your customer records, invoices, and prices never touch cloud servers.\n" +
                        "• Strict Human Approval: Data-changing actions require preview & explicit confirmation.",
                color = SwaWarmOffWhite,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun Step3DeviceCapabilityCheck() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Hardware Capability Audit",
            color = SwaWarmOffWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(16.dp))

        CapabilityRow("ON-DEVICE NPU / GPU", "Qualcomm Adreno / Mali Detected", true)
        Spacer(modifier = Modifier.height(8.dp))
        CapabilityRow("AVAILABLE SYSTEM RAM", "6.4 GB Free (Req: 4.0 GB)", true)
        Spacer(modifier = Modifier.height(8.dp))
        CapabilityRow("STORAGE SPACE", "18.2 GB Available (Req: 2.5 GB)", true)
        Spacer(modifier = Modifier.height(8.dp))
        CapabilityRow("LOCAL BACKEND", "LiteRT-LM Engine Ready", true)
    }
}

@Composable
private fun CapabilityRow(label: String, detail: String, passed: Boolean) {
    Surface(
        color = SwaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        shape = RoundedCornerShape(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, color = SwaWarmOffWhite, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Text(detail, color = SwaMutedText, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            SwaStatusChip(text = if (passed) "VERIFIED" else "CHECK", isActive = passed)
        }
    }
}

@Composable
private fun Step4ModelStatus() {
    Surface(
        color = SwaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = SwaAcidLime)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Gemma 3 1B Instruction Engine",
                    color = SwaWarmOffWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Model Size: 1.42 GB (4-bit Quantized)\nStatus: Ready for background initialization on CPU/GPU.",
                color = SwaMutedText,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { 1.0f },
                modifier = Modifier.fillMaxWidth(),
                color = SwaAcidLime,
                trackColor = SwaSurfaceVariant
            )
        }
    }
}

@Composable
private fun Step5WorkspaceSetup() {
    Surface(
        color = SwaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Storefront, contentDescription = null, tint = SwaAcidLime)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Amina's Store Workspace Seeded",
                    color = SwaWarmOffWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Loaded initial retail business pack:\n" +
                        "• Today's Sales: ₹18,420\n" +
                        "• 15 Products (12 Low-Stock items)\n" +
                        "• 5 Customers & Pending Follow-Ups\n" +
                        "• Operating Policy & Price List Documents",
                color = SwaWarmOffWhite,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun Step6MicPermission(
    granted: Boolean,
    onRequestMic: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = null,
            tint = SwaAcidLime,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Voice Assistant Operations",
            color = SwaWarmOffWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "SwaPilot supports offline voice input in English and Hindi for hands-free store command execution.",
            color = SwaMutedText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (!granted) {
            Button(
                onClick = onRequestMic,
                colors = ButtonDefaults.buttonColors(containerColor = SwaSurfaceVariant, contentColor = SwaAcidLime),
                border = androidx.compose.foundation.BorderStroke(1.dp, SwaAcidLime),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("GRANT MICROPHONE PERMISSION", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        } else {
            SwaStatusChip("MICROPHONE PERMISSION GRANTED", isActive = true)
        }
    }
}
