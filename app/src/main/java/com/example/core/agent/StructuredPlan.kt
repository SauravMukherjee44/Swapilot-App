package com.example.core.agent

import org.json.JSONArray
import org.json.JSONObject

data class AgentAction(
    val tool: String,
    val arguments: Map<String, Any?>
)

data class StructuredPlan(
    val reply: String,
    val intent: String,
    val requiresConfirmation: Boolean,
    val actions: List<AgentAction>
) {
    companion object {
        fun parseFromJson(jsonString: String): StructuredPlan {
            val cleanJson = jsonString.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val root = JSONObject(cleanJson)
            val reply = root.optString("reply", "Action prepared.")
            val intent = root.optString("intent", "general_operation")
            val reqConfirm = root.optBoolean("requiresConfirmation", false)

            val actionsList = mutableListOf<AgentAction>()
            val actionsArray = root.optJSONArray("actions") ?: JSONArray()
            for (i in 0 until actionsArray.length()) {
                val actObj = actionsArray.getJSONObject(i)
                val toolName = actObj.optString("tool", "")
                val argsObj = actObj.optJSONObject("arguments") ?: JSONObject()

                val argsMap = mutableMapOf<String, Any?>()
                val keys = argsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    argsMap[key] = argsObj.get(key)
                }
                actionsList.add(AgentAction(toolName, argsMap))
            }

            return StructuredPlan(reply, intent, reqConfirm, actionsList)
        }
    }
}

sealed class ToolExecutionResult {
    data class Success(
        val toolName: String,
        val summary: String,
        val detailsHtml: String = "",
        val sourceRecords: List<String> = emptyList(),
        val undoableActionId: String? = null
    ) : ToolExecutionResult()

    data class Error(val message: String) : ToolExecutionResult()
}
