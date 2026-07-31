package com.example.feature.operate

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.example.core.agent.AgentExecutionState
import com.example.core.agent.AllowlistedTools
import com.example.core.agent.StructuredPlan
import com.example.core.agent.ToolExecutionResult
import com.example.core.voice.VoiceState
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperateScreen(
    viewModel: OperateViewModel,
    onNavigateToRoute: ((String) -> Unit)? = null
) {
    val salesTotal by viewModel.todaySalesTotal.collectAsStateWithLifecycle()
    val lowStockCount by viewModel.lowStockCount.collectAsStateWithLifecycle()
    val followUpCount by viewModel.followUpCount.collectAsStateWithLifecycle()
    val completedActions by viewModel.completedActionCount.collectAsStateWithLifecycle()

    val agentState by viewModel.agentState.collectAsStateWithLifecycle()
    val attachedFile by viewModel.attachedFile.collectAsStateWithLifecycle()
    val recentLogs by viewModel.recentActivityLogs.collectAsStateWithLifecycle()

    val voiceState by viewModel.voiceManager.voiceState.collectAsStateWithLifecycle()
    val audioLevel by viewModel.voiceManager.audioLevel.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.voiceManager.partialTranscript.collectAsStateWithLifecycle()

    var commandText by remember { mutableStateOf("") }
    var isVoiceSheetOpen by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    val compactListState = rememberLazyListState()
    val leftListState = rememberLazyListState()
    val rightListState = rememberLazyListState()

    val executeSubmitCommand: (String) -> Unit = { textToSubmit ->
        if (textToSubmit.isNotBlank()) {
            viewModel.submitCommand(textToSubmit)
            commandText = ""
            focusManager.clearFocus()
            keyboardController?.hide()
            coroutineScope.launch {
                if (compactListState.layoutInfo.totalItemsCount > 0) {
                    compactListState.animateScrollToItem(compactListState.layoutInfo.totalItemsCount - 1)
                }
                if (rightListState.layoutInfo.totalItemsCount > 0) {
                    rightListState.animateScrollToItem(0)
                }
            }
        }
    }

    LaunchedEffect(agentState) {
        if (agentState !is AgentExecutionState.Idle) {
            coroutineScope.launch {
                if (compactListState.layoutInfo.totalItemsCount > 0) {
                    compactListState.animateScrollToItem(compactListState.layoutInfo.totalItemsCount - 1)
                }
                if (rightListState.layoutInfo.totalItemsCount > 0) {
                    rightListState.animateScrollToItem(0)
                }
            }
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.handleFileImport(it) }
    }

    Scaffold(
        topBar = {
            SwaTopBar(
                title = "Amina's Store",
                subtitle = "Operational Intelligence • On-Device Engine",
                actions = {
                    SwaStatusChip("AI READY", isActive = true)
                }
            )
        },
        containerColor = SwaBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("dashboard_screen")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isWideScreen = maxWidth >= 600.dp

                if (isWideScreen) {
                    // Responsive Wide Screen Layout (Tablets, Foldables, DeX, Landscape)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left Column: Business Metrics, Visualizer Chart, Navigation Hub
                        LazyColumn(
                            state = leftListState,
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                DashboardMetricsSection(
                                    salesTotal = salesTotal,
                                    lowStockCount = lowStockCount,
                                    followUpCount = followUpCount,
                                    completedActions = completedActions,
                                    isCompact = false
                                )
                            }
                            item {
                                AgentExecutionStateSection(
                                    agentState = agentState,
                                    viewModel = viewModel
                                )
                            }
                            item {
                                SalesTrendChart()
                            }
                            item {
                                QuickNavigationSection(onNavigateToRoute = onNavigateToRoute, isCompact = false)
                            }
                        }

                        // Right Column: AI Reasoning & Operational Audit Logs
                        LazyColumn(
                            state = rightListState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                SuggestedOperationsSection(
                                    onSelectOperation = { op ->
                                        executeSubmitCommand(op)
                                    }
                                )
                            }
                            item {
                                OperationalAuditLogsSection(recentLogs = recentLogs)
                            }
                        }
                    }
                } else {
                    // Responsive Compact Screen Layout (Smartphones)
                    LazyColumn(
                        state = compactListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(8.dp)) }

                        item {
                            DashboardMetricsSection(
                                salesTotal = salesTotal,
                                lowStockCount = lowStockCount,
                                followUpCount = followUpCount,
                                completedActions = completedActions,
                                isCompact = true
                            )
                        }

                        item {
                            AgentExecutionStateSection(
                                agentState = agentState,
                                viewModel = viewModel
                            )
                        }

                        item {
                            SuggestedOperationsSection(
                                onSelectOperation = { op ->
                                    executeSubmitCommand(op)
                                }
                            )
                        }

                        item {
                            SalesTrendChart()
                        }

                        item {
                            QuickNavigationSection(onNavigateToRoute = onNavigateToRoute, isCompact = true)
                        }

                        item {
                            OperationalAuditLogsSection(recentLogs = recentLogs)
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }

            // Attached file chip if active
            attachedFile?.let { file ->
                Surface(
                    color = SwaSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaAcidLime),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, tint = SwaAcidLime)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Context: ${file.fileName} (${file.fileSize / 1024} KB)",
                                color = SwaWarmOffWhite,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        IconButton(onClick = { viewModel.clearAttachment() }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = SwaMutedText)
                        }
                    }
                }
            }

            // Command Input Box
            Surface(
                color = SwaSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { filePickerLauncher.launch("*/*") },
                        modifier = Modifier.testTag("attachment_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Attach Document",
                            tint = SwaAcidLime
                        )
                    }

                    OutlinedTextField(
                        value = commandText,
                        onValueChange = { commandText = it },
                        placeholder = {
                            Text("Type command (e.g. Create invoice for ₹2,450)...", color = SwaMutedText, fontSize = 12.sp)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SwaAcidLime,
                            unfocusedBorderColor = SwaCardBorder,
                            focusedTextColor = SwaWarmOffWhite,
                            unfocusedTextColor = SwaWarmOffWhite
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            executeSubmitCommand(commandText)
                        }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("command_input_field")
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = {
                            isVoiceSheetOpen = true
                            viewModel.voiceManager.startListening { voiceText ->
                                commandText = voiceText
                                executeSubmitCommand(voiceText)
                            }
                        },
                        modifier = Modifier.testTag("voice_input_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Input Mode",
                            tint = if (voiceState != VoiceState.Idle) SwaAcidLime else SwaMutedText
                        )
                    }

                    IconButton(
                        onClick = {
                            executeSubmitCommand(commandText)
                        },
                        modifier = Modifier.testTag("submit_command_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Command",
                            tint = SwaAcidLime
                        )
                    }
                }
            }
        }
    }

    // Voice Overlay Sheet
    if (isVoiceSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = {
                viewModel.voiceManager.stopListening()
                isVoiceSheetOpen = false
            },
            containerColor = SwaSurface,
            contentColor = SwaWarmOffWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "VOICE OPERATIONS ASSISTANT",
                    color = SwaAcidLime,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                LiveAudioWaveform(level = audioLevel)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (partialTranscript.isBlank()) "Listening for English / Hindi instruction..." else partialTranscript,
                    color = SwaWarmOffWhite,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = {
                            viewModel.voiceManager.stopListening()
                            isVoiceSheetOpen = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SwaSurfaceVariant, contentColor = SwaMutedText)
                    ) {
                        Text("CANCEL", fontFamily = FontFamily.Monospace)
                    }

                    Button(
                        onClick = {
                            viewModel.voiceManager.stopSpeaking()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SwaAcidLime, contentColor = SwaBackground)
                    ) {
                        Text("STOP TTS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ActionPreviewCard(
    plan: StructuredPlan,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(
        color = SwaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaAcidLime),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth().testTag("action_preview_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Rule, contentDescription = null, tint = SwaAcidLime)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ACTION PREVIEW & CONFIRMATION REQUIRED",
                    color = SwaAcidLime,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = plan.reply,
                color = SwaWarmOffWhite,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(12.dp))

            plan.actions.forEach { action ->
                Text(
                    text = "Tool: ${action.tool}\nArguments: ${action.arguments}",
                    color = SwaMutedText,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier.testTag("cancel_action_button")
                ) {
                    Text("CANCEL", color = SwaMutedText, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = SwaAcidLime, contentColor = SwaBackground),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier.testTag("confirm_action_button")
                ) {
                    Text("CONFIRM ACTION", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun CompletedResultCard(
    result: ToolExecutionResult,
    onDismiss: () -> Unit = {}
) {
    when (result) {
        is ToolExecutionResult.Success -> {
            Surface(
                color = SwaSurface,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SwaSuccessGreen),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth().testTag("completed_result_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SwaSuccessGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI RESPONSE READY • EXECUTED LOCALLY",
                                color = SwaSuccessGreen,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss Response", tint = SwaMutedText)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = result.summary,
                        color = SwaWarmOffWhite,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 20.sp
                    )
                    if (result.sourceRecords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Source Records: " + result.sourceRecords.joinToString(", "),
                            color = SwaMutedText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
        is ToolExecutionResult.Error -> {
            Surface(
                color = SwaSurface,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SwaErrorRed),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth().testTag("error_result_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = SwaErrorRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OPERATION ERROR",
                                color = SwaErrorRed,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss Error", tint = SwaMutedText)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result.message,
                        color = SwaErrorRed,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardMetricsSection(
    salesTotal: Double,
    lowStockCount: Int,
    followUpCount: Int,
    completedActions: Int,
    isCompact: Boolean = false
) {
    Column {
        Text(
            text = "KEY BUSINESS METRICS",
            color = SwaMutedText,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (isCompact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SwaMetricCard(
                        title = "Sales Today",
                        value = "₹${salesTotal.toInt()}",
                        subtitle = "4 Invoices",
                        icon = Icons.Default.Payments,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_sales_today")
                    )
                    SwaMetricCard(
                        title = "Low Stock",
                        value = "$lowStockCount Items",
                        subtitle = "Reorder Urgently",
                        icon = Icons.Default.Warning,
                        accentColor = SwaWarningAmber,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_low_stock")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SwaMetricCard(
                        title = "Follow-Ups",
                        value = "$followUpCount Pending",
                        subtitle = "Due Today",
                        icon = Icons.Default.Schedule,
                        accentColor = SwaInfoCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_follow_ups")
                    )
                    SwaMetricCard(
                        title = "Actions Done",
                        value = "$completedActions Runs",
                        subtitle = "100% On-Device",
                        icon = Icons.Default.CheckCircle,
                        accentColor = SwaSuccessGreen,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_actions_done")
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwaMetricCard(
                    title = "Sales Today",
                    value = "₹${salesTotal.toInt()}",
                    subtitle = "4 Invoices",
                    icon = Icons.Default.Payments,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_sales_today")
                )
                SwaMetricCard(
                    title = "Low Stock",
                    value = "$lowStockCount Items",
                    subtitle = "Reorder Urgently",
                    icon = Icons.Default.Warning,
                    accentColor = SwaWarningAmber,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_low_stock")
                )
                SwaMetricCard(
                    title = "Follow-Ups",
                    value = "$followUpCount Pending",
                    subtitle = "Due Today",
                    icon = Icons.Default.Schedule,
                    accentColor = SwaInfoCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_follow_ups")
                )
                SwaMetricCard(
                    title = "Actions Done",
                    value = "$completedActions Runs",
                    subtitle = "100% On-Device",
                    icon = Icons.Default.CheckCircle,
                    accentColor = SwaSuccessGreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_actions_done")
                )
            }
        }
    }
}

@Composable
fun QuickNavigationSection(
    onNavigateToRoute: ((String) -> Unit)?,
    isCompact: Boolean = false
) {
    Column {
        Text(
            text = "SYSTEM NAVIGATION HUB",
            color = SwaMutedText,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (isCompact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNavCard(
                        title = "Workflows",
                        desc = "Autonomous Rules",
                        icon = Icons.Default.AccountTree,
                        route = "workflows",
                        onNavigate = onNavigateToRoute,
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavCard(
                        title = "Records",
                        desc = "Invoices & Stock",
                        icon = Icons.Default.Storage,
                        route = "records",
                        onNavigate = onNavigateToRoute,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNavCard(
                        title = "Knowledge",
                        desc = "Store Specs",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        route = "knowledge",
                        onNavigate = onNavigateToRoute,
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavCard(
                        title = "Settings",
                        desc = "AI & Voice Config",
                        icon = Icons.Default.Settings,
                        route = "settings",
                        onNavigate = onNavigateToRoute,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickNavCard(
                    title = "Workflows",
                    desc = "Autonomous Rules",
                    icon = Icons.Default.AccountTree,
                    route = "workflows",
                    onNavigate = onNavigateToRoute,
                    modifier = Modifier.weight(1f)
                )
                QuickNavCard(
                    title = "Records",
                    desc = "Invoices & Stock",
                    icon = Icons.Default.Storage,
                    route = "records",
                    onNavigate = onNavigateToRoute,
                    modifier = Modifier.weight(1f)
                )
                QuickNavCard(
                    title = "Knowledge",
                    desc = "Store Specs",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    route = "knowledge",
                    onNavigate = onNavigateToRoute,
                    modifier = Modifier.weight(1f)
                )
                QuickNavCard(
                    title = "Settings",
                    desc = "AI & Voice Config",
                    icon = Icons.Default.Settings,
                    route = "settings",
                    onNavigate = onNavigateToRoute,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun QuickNavCard(
    title: String,
    desc: String,
    icon: ImageVector,
    route: String,
    onNavigate: ((String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SwaSurface,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        modifier = modifier
            .clickable { onNavigate?.invoke(route) }
            .testTag("quick_nav_$route")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SwaAcidLime,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = SwaWarmOffWhite,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = desc,
                color = SwaMutedText,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun SuggestedOperationsSection(onSelectOperation: (String) -> Unit) {
    Column {
        Text(
            text = "SUGGESTED OPERATIONS",
            color = SwaMutedText,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val ops = listOf(
                "Create an invoice for ₹2,450",
                "Which products are low in stock?",
                "Summarise today's sales",
                "Show customers who need follow-up",
                "Review workspace priority"
            )
            items(ops) { op ->
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier
                        .clickable { onSelectOperation(op) }
                        .testTag("suggested_op_chip")
                ) {
                    Text(
                        text = op,
                        color = SwaWarmOffWhite,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AgentExecutionStateSection(
    agentState: AgentExecutionState,
    viewModel: OperateViewModel
) {
    when (val state = agentState) {
        is AgentExecutionState.StreamingReasoning -> {
            Surface(
                color = SwaSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, SwaAcidLime),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth().testTag("streaming_reasoning_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = SwaAcidLime,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ON-DEVICE GEMMA REASONING",
                            color = SwaAcidLime,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.accumulatedText,
                        color = SwaWarmOffWhite,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        is AgentExecutionState.ActionPreviewRequired -> {
            ActionPreviewCard(
                plan = state.plan,
                onConfirm = { viewModel.confirmPendingAction(state.plan) },
                onCancel = { viewModel.cancelPendingAction() }
            )
        }

        is AgentExecutionState.Completed -> {
            CompletedResultCard(
                result = state.result,
                onDismiss = { viewModel.resetAgentState() }
            )
        }

        is AgentExecutionState.Error -> {
            Surface(
                color = SwaSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, SwaErrorRed),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, contentDescription = null, tint = SwaErrorRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = state.message,
                        color = SwaErrorRed,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        AgentExecutionState.Idle -> { /* Idle */ }
    }
}

@Composable
fun OperationalAuditLogsSection(recentLogs: List<com.example.core.database.entity.AuditLogEntity>) {
    Column {
        Text(
            text = "RECENT OPERATIONAL AUDIT LOG",
            color = SwaMutedText,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        recentLogs.take(5).forEach { log ->
            Surface(
                color = SwaSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SwaAcidLime,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.summary,
                            color = SwaWarmOffWhite,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Tool: ${log.toolName} • Status: ${log.status}",
                            color = SwaMutedText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

