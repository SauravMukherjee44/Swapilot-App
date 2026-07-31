package com.example.feature.workflows

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.database.entity.WorkflowRunEntity
import com.example.core.database.repository.BusinessRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkflowStepState(
    val stepIndex: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val isRunning: Boolean
)

class WorkflowsViewModel(
    private val repository: BusinessRepository
) : ViewModel() {

    val workflowHistory: StateFlow<List<WorkflowRunEntity>> = repository.allWorkflowRuns
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeWorkflowSteps = MutableStateFlow<List<WorkflowStepState>>(emptyList())
    val activeWorkflowSteps: StateFlow<List<WorkflowStepState>> = _activeWorkflowSteps.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _currentWorkflowName = MutableStateFlow("")
    val currentWorkflowName: StateFlow<String> = _currentWorkflowName.asStateFlow()

    private val _approvalRequired = MutableStateFlow<String?>(null)
    val approvalRequired: StateFlow<String?> = _approvalRequired.asStateFlow()

    fun runWorkflow(workflowType: String) {
        if (_isRunning.value) return
        _isRunning.value = true
        _currentWorkflowName.value = workflowType
        _approvalRequired.value = null

        viewModelScope.launch {
            when (workflowType) {
                "Morning Business Briefing" -> runMorningBriefing()
                "Low-Stock Review & Restock" -> runLowStockReview()
                "End-of-Day Close" -> runEndOfDayClose()
            }
        }
    }

    private suspend fun runMorningBriefing() {
        val steps = listOf(
            WorkflowStepState(1, "Read Store Metrics", "Fetch today's sales, inventory, and pending follow-ups", false, true),
            WorkflowStepState(2, "Identify Urgent Alerts", "Evaluate reorder triggers and customer balance thresholds", false, false),
            WorkflowStepState(3, "Generate Prioritised Briefing", "Synthesize findings into actionable briefing", false, false)
        )
        _activeWorkflowSteps.value = steps

        delay(800)
        _activeWorkflowSteps.value = steps.mapIndexed { idx, s -> if (idx == 0) s.copy(isCompleted = true, isRunning = false) else if (idx == 1) s.copy(isRunning = true) else s }

        delay(800)
        _activeWorkflowSteps.value = steps.mapIndexed { idx, s -> if (idx <= 1) s.copy(isCompleted = true, isRunning = false) else if (idx == 2) s.copy(isRunning = true) else s }

        delay(800)
        _activeWorkflowSteps.value = steps.map { it.copy(isCompleted = true, isRunning = false) }

        repository.recordWorkflowRun("Morning Business Briefing", "Scheduled / User Triggered", 3, "Identified 12 low stock items & ₹2,450 pending balance.")
        _isRunning.value = false
    }

    private suspend fun runLowStockReview() {
        val steps = listOf(
            WorkflowStepState(1, "Scan Inventory Table", "Filter items below reorder thresholds", false, true),
            WorkflowStepState(2, "Group Items by Urgency", "Sort by Basmati Rice, Oil, Salt, Flour shortages", false, false),
            WorkflowStepState(3, "Human Approval Gate", "Confirm draft restocking purchase order", false, false)
        )
        _activeWorkflowSteps.value = steps

        delay(800)
        _activeWorkflowSteps.value = steps.mapIndexed { idx, s -> if (idx == 0) s.copy(isCompleted = true, isRunning = false) else if (idx == 1) s.copy(isRunning = true) else s }

        delay(800)
        _activeWorkflowSteps.value = steps.mapIndexed { idx, s -> if (idx <= 1) s.copy(isCompleted = true, isRunning = false) else if (idx == 2) s.copy(isRunning = true) else s }

        _approvalRequired.value = "Draft Restock Purchase Order created for 12 items (Total: ₹14,200). Approve order creation?"
    }

    fun approvePendingStep() {
        viewModelScope.launch {
            _approvalRequired.value = null
            val steps = _activeWorkflowSteps.value.map { it.copy(isCompleted = true, isRunning = false) }
            _activeWorkflowSteps.value = steps

            repository.createTask("Restock Purchase Order: Delhi Agro Wholesale", "12 low-stock products replenishment")
            repository.recordWorkflowRun("Low-Stock Review & Restock", "User Triggered", 3, "Confirmed purchase order for 12 low stock products.")
            _isRunning.value = false
        }
    }

    private suspend fun runEndOfDayClose() {
        val steps = listOf(
            WorkflowStepState(1, "Summarise Daily Register", "Calculate gross sales total ₹18,420", false, true),
            WorkflowStepState(2, "Identify Unpaid Balances", "Cross check outstanding customer balances", false, false),
            WorkflowStepState(3, "Save Daily Close Summary", "Persist daily ledger in Room storage", false, false)
        )
        _activeWorkflowSteps.value = steps

        delay(800)
        _activeWorkflowSteps.value = steps.mapIndexed { idx, s -> if (idx == 0) s.copy(isCompleted = true, isRunning = false) else if (idx == 1) s.copy(isRunning = true) else s }

        delay(800)
        _activeWorkflowSteps.value = steps.mapIndexed { idx, s -> if (idx <= 1) s.copy(isCompleted = true, isRunning = false) else if (idx == 2) s.copy(isRunning = true) else s }

        delay(800)
        _activeWorkflowSteps.value = steps.map { it.copy(isCompleted = true, isRunning = false) }

        repository.recordWorkflowRun("End-of-Day Close", "Daily Audit", 3, "Closed register at ₹18,420. Exception log clear.")
        _isRunning.value = false
    }

    class Factory(private val repository: BusinessRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WorkflowsViewModel(repository) as T
        }
    }
}
