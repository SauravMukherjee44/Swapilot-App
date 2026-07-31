package com.example.feature.operate

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.agent.*
import com.example.core.database.entity.AuditLogEntity
import com.example.core.database.repository.BusinessRepository
import com.example.core.engine.OnDeviceModelEngine
import com.example.core.files.ImportedFileDetails
import com.example.core.files.LocalKnowledgeRepository
import com.example.core.voice.VoiceManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OperateViewModel(
    private val repository: BusinessRepository,
    private val modelEngine: OnDeviceModelEngine,
    private val knowledgeRepository: LocalKnowledgeRepository,
    val voiceManager: VoiceManager
) : ViewModel() {

    private val agentPlanner = AgentPlanner(modelEngine, ToolExecutor(repository))

    val todaySalesTotal = repository.getTodaySalesTotal(
        System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
    ).map { it ?: 0.0 }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 18420.0)

    val lowStockCount = repository.lowStockCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 12)

    val followUpCount = repository.pendingFollowUpCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    val completedActionCount = repository.completedActionCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val recentActivityLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _agentState = MutableStateFlow<AgentExecutionState>(AgentExecutionState.Idle)
    val agentState: StateFlow<AgentExecutionState> = _agentState.asStateFlow()

    private val _attachedFile = MutableStateFlow<ImportedFileDetails?>(null)
    val attachedFile: StateFlow<ImportedFileDetails?> = _attachedFile.asStateFlow()

    init {
        viewModelScope.launch {
            modelEngine.initialize()
        }
    }

    fun submitCommand(input: String) {
        if (input.isBlank()) return
        viewModelScope.launch {
            val fullPrompt = if (_attachedFile.value != null) {
                "$input\n\n[Attached Context File: ${_attachedFile.value?.fileName}]\n${_attachedFile.value?.extractedText}"
            } else {
                input
            }

            agentPlanner.executeOperation(fullPrompt).collect { state ->
                _agentState.value = state
                if (state is AgentExecutionState.Completed) {
                    val text = when (val res = state.result) {
                        is ToolExecutionResult.Success -> res.summary
                        is ToolExecutionResult.Error -> res.message
                    }
                    voiceManager.speak(text)
                }
            }
        }
    }

    fun confirmPendingAction(plan: StructuredPlan) {
        viewModelScope.launch {
            val resultState = agentPlanner.confirmAndExecute(plan)
            _agentState.value = resultState
            if (resultState is AgentExecutionState.Completed) {
                val text = when (val res = resultState.result) {
                    is ToolExecutionResult.Success -> res.summary
                    is ToolExecutionResult.Error -> res.message
                }
                voiceManager.speak(text)
            }
        }
    }

    fun cancelPendingAction() {
        _agentState.value = AgentExecutionState.Idle
    }

    fun resetAgentState() {
        _agentState.value = AgentExecutionState.Idle
    }

    fun handleFileImport(uri: Uri) {
        viewModelScope.launch {
            val details = knowledgeRepository.importFileFromUri(uri)
            _attachedFile.value = details
        }
    }

    fun clearAttachment() {
        _attachedFile.value = null
    }

    class Factory(
        private val repository: BusinessRepository,
        private val modelEngine: OnDeviceModelEngine,
        private val knowledgeRepository: LocalKnowledgeRepository,
        private val voiceManager: VoiceManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OperateViewModel(repository, modelEngine, knowledgeRepository, voiceManager) as T
        }
    }
}
