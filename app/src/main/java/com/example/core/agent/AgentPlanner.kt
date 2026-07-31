package com.example.core.agent

import com.example.core.engine.OnDeviceModelEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed class AgentExecutionState {
    object Idle : AgentExecutionState()
    data class StreamingReasoning(val accumulatedText: String) : AgentExecutionState()
    data class ActionPreviewRequired(
        val plan: StructuredPlan,
        val reasoningText: String
    ) : AgentExecutionState()
    data class Completed(
        val plan: StructuredPlan,
        val result: ToolExecutionResult
    ) : AgentExecutionState()
    data class Error(val message: String) : AgentExecutionState()
}

class AgentPlanner(
    private val modelEngine: OnDeviceModelEngine,
    private val toolExecutor: ToolExecutor
) {

    fun executeOperation(userInput: String): Flow<AgentExecutionState> = flow {
        emit(AgentExecutionState.StreamingReasoning("Initializing Gemma 3 on-device inference..."))

        val prompt = """
            You are SwaPilot, an offline-first operational AI engine for small retail businesses.
            Business context: Amina's Store.
            User request: "$userInput"
            
            Return ONLY a valid JSON object matching this schema:
            {
              "reply": "Brief human readable operational status response",
              "intent": "create_invoice | check_inventory | summarise_sales | list_follow_ups | create_follow_up | search_knowledge | create_task | update_stock | navigate_to_screen | generate_business_briefing",
              "requiresConfirmation": true | false,
              "actions": [
                {
                  "tool": "tool_name_from_allowlist",
                  "arguments": { ... }
                }
              ]
            }
        """.trimIndent()

        val fullOutput = StringBuilder()

        modelEngine.generateStream(prompt).collect { chunk ->
            fullOutput.append(chunk)
            emit(AgentExecutionState.StreamingReasoning(fullOutput.toString()))
        }

        val rawText = fullOutput.toString()

        try {
            val plan = StructuredPlan.parseFromJson(rawText)

            // Validate tools in plan against allowlist
            val invalidTools = plan.actions.filter { !AllowlistedTools.ALL_TOOLS.contains(it.tool) }
            if (invalidTools.isNotEmpty()) {
                emit(AgentExecutionState.Error("Security Error: Unknown tool '${invalidTools.first().tool}' rejected."))
                return@flow
            }

            // Check if any action requires human preview and confirmation
            val requiresConfirmation = plan.requiresConfirmation || plan.actions.any { AllowlistedTools.isDataChanging(it.tool) }

            if (requiresConfirmation) {
                // Return preview required state for user confirmation UI
                emit(AgentExecutionState.ActionPreviewRequired(plan, plan.reply))
            } else {
                // Execute read-only action immediately
                if (plan.actions.isNotEmpty()) {
                    val action = plan.actions.first()
                    val result = toolExecutor.execute(action)
                    emit(AgentExecutionState.Completed(plan, result))
                } else {
                    emit(AgentExecutionState.Completed(
                        plan,
                        ToolExecutionResult.Success("general", plan.reply)
                    ))
                }
            }
        } catch (e: Exception) {
            emit(AgentExecutionState.Error("Failed to parse agent action plan: ${e.localizedMessage}"))
        }
    }

    suspend fun confirmAndExecute(plan: StructuredPlan): AgentExecutionState {
        return if (plan.actions.isNotEmpty()) {
            val action = plan.actions.first()
            val result = toolExecutor.execute(action)
            AgentExecutionState.Completed(plan, result)
        } else {
            AgentExecutionState.Completed(plan, ToolExecutionResult.Success("confirmed", plan.reply))
        }
    }
}
