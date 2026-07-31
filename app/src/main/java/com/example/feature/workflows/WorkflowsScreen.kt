package com.example.feature.workflows

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun WorkflowsScreen(
    viewModel: WorkflowsViewModel
) {
    val history by viewModel.workflowHistory.collectAsStateWithLifecycle()
    val activeSteps by viewModel.activeWorkflowSteps.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val currentWorkflowName by viewModel.currentWorkflowName.collectAsStateWithLifecycle()
    val approvalRequired by viewModel.approvalRequired.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            SwaTopBar(
                title = "Retail Workflows",
                subtitle = "Operational Automations • Human Approval Gates",
                actions = {
                    SwaStatusChip(if (isRunning) "WORKFLOW ACTIVE" else "READY", isActive = isRunning)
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
            item {
                Text(
                    text = "AVAILABLE RETAIL AUTOMATIONS",
                    color = SwaMutedText,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            // 3 Retail Workflows Trigger Cards
            val workflows = listOf(
                Pair("Morning Business Briefing", "Reads sales, inventory & follow-ups -> Generates prioritised briefing"),
                Pair("Low-Stock Review & Restock", "Finds low stock products -> Prepares restocking task -> Requires confirmation"),
                Pair("End-of-Day Close", "Summarises sales -> Identifies unpaid balances -> Saves daily summary")
            )

            items(workflows) { (name, desc) ->
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.uppercase(),
                                color = SwaWarmOffWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = desc,
                                color = SwaMutedText,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { viewModel.runWorkflow(name) },
                            enabled = !isRunning,
                            colors = ButtonDefaults.buttonColors(containerColor = SwaAcidLime, contentColor = SwaBackground),
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.testTag("run_workflow_button")
                        ) {
                            Text("EXECUTE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Active Workflow Runner View
            if (activeSteps.isNotEmpty()) {
                item {
                    Surface(
                        color = SwaSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SwaAcidLime),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth().testTag("active_workflow_container")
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
                                    text = "EXECUTING: ${currentWorkflowName.uppercase()}",
                                    color = SwaAcidLime,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            activeSteps.forEach { step ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (step.isCompleted) Icons.Default.CheckCircle else if (step.isRunning) Icons.Default.Sync else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (step.isCompleted) SwaAcidLime else if (step.isRunning) SwaInfoCyan else SwaMutedText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Step ${step.stepIndex}: ${step.title}",
                                            color = if (step.isCompleted || step.isRunning) SwaWarmOffWhite else SwaMutedText,
                                            fontSize = 13.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = step.description,
                                            color = SwaMutedText,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            // Human Approval Gate Modal / Card
                            approvalRequired?.let { gateMsg ->
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    color = SwaSurfaceVariant,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaWarningAmber),
                                    shape = RoundedCornerShape(2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Security, contentDescription = null, tint = SwaWarningAmber)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "HUMAN APPROVAL REQUIRED",
                                                color = SwaWarningAmber,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(gateMsg, color = SwaWarmOffWhite, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = { viewModel.approvePendingStep() },
                                            colors = ButtonDefaults.buttonColors(containerColor = SwaWarningAmber, contentColor = SwaBackground),
                                            shape = RoundedCornerShape(2.dp),
                                            modifier = Modifier.testTag("approve_workflow_step_button")
                                        ) {
                                            Text("APPROVE & SAVE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Workflow Run History
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "WORKFLOW EXECUTION HISTORY",
                    color = SwaMutedText,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            items(history) { run ->
                Surface(
                    color = SwaSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = run.workflowType.uppercase(),
                                color = SwaWarmOffWhite,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            SwaStatusChip("${run.stepsCompleted}/${run.totalSteps} STEPS", isActive = true)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = run.outputSummary,
                            color = SwaMutedText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
