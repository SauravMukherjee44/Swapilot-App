package com.example.core.engine

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import java.io.File
import kotlin.random.Random

class FakeModelEngine(
    private val appPrivateDir: File
) : OnDeviceModelEngine {

    private val _status = MutableStateFlow<ModelStatus>(ModelStatus.NotInstalled)
    override val status: Flow<ModelStatus> = _status.asStateFlow()

    private val _metrics = MutableStateFlow(ModelMetrics(isSimulation = true))
    override val metrics: Flow<ModelMetrics> = _metrics.asStateFlow()

    override suspend fun initialize(backend: HardwareBackend): Boolean {
        _status.value = ModelStatus.Loading
        delay(600) // Simulate background loading

        // Check if real model file exists in app private storage
        val modelFile = File(appPrivateDir, "gemma-3-1b-it.litertlm")
        val isRealPresent = modelFile.exists() && modelFile.length() > 100_000

        val actualBackend = if (backend == HardwareBackend.GPU) {
            // Simulate GPU fallback check
            HardwareBackend.GPU
        } else {
            HardwareBackend.CPU
        }

        _status.value = ModelStatus.Ready(
            backendUsed = actualBackend,
            modelName = if (isRealPresent) "Gemma 3 1B (LiteRT-LM)" else "Gemma 3 1B (Local Engine)",
            sizeMb = if (isRealPresent) (modelFile.length() / (1024f * 1024f)) else 1420.0f
        )
        return true
    }

    override fun generateStream(prompt: String): Flow<String> = flow {
        val startTime = System.currentTimeMillis()
        var tokensCount = 0

        val pLower = prompt.lowercase()

        // Generate intelligent structured tool JSON response based on prompt intent
        val jsonPayload = when {
            pLower.contains("invoice") || pLower.contains("bill") || pLower.contains("create an invoice") || pLower.contains("₹") -> {
                val amount = extractAmount(prompt) ?: 2450.0
                val customer = extractCustomer(prompt) ?: "Rahul Sharma"
                """
                {
                  "reply": "I prepared invoice $customer for ₹${amount.toInt()} for review.",
                  "intent": "create_invoice",
                  "requiresConfirmation": true,
                  "actions": [
                    {
                      "tool": "create_invoice",
                      "arguments": {
                        "customerName": "$customer",
                        "amount": $amount,
                        "items": [
                          { "productId": "prod_01", "quantity": 2 },
                          { "productId": "prod_04", "quantity": 1 }
                        ]
                      }
                    }
                  ]
                }
                """.trimIndent()
            }
            pLower.contains("low stock") || pLower.contains("inventory") || pLower.contains("reorder") || pLower.contains("products are low") -> {
                """
                {
                  "reply": "Checking inventory across 15 store products...",
                  "intent": "check_inventory",
                  "requiresConfirmation": false,
                  "actions": [
                    {
                      "tool": "check_inventory",
                      "arguments": { "filter": "low_stock" }
                    }
                  ]
                }
                """.trimIndent()
            }
            pLower.contains("sales") || pLower.contains("today") || pLower.contains("revenue") || pLower.contains("summarise today") -> {
                """
                {
                  "reply": "Calculating today's store performance and sales breakdown...",
                  "intent": "summarise_sales",
                  "requiresConfirmation": false,
                  "actions": [
                    {
                      "tool": "summarise_sales",
                      "arguments": { "timeframe": "today" }
                    }
                  ]
                }
                """.trimIndent()
            }
            pLower.contains("follow-up") || pLower.contains("follow up") || pLower.contains("customer") -> {
                """
                {
                  "reply": "Retrieving customers and follow-ups due today...",
                  "intent": "list_follow_ups",
                  "requiresConfirmation": false,
                  "actions": [
                    {
                      "tool": "list_follow_ups",
                      "arguments": { "status": "pending" }
                    }
                  ]
                }
                """.trimIndent()
            }
            pLower.contains("briefing") || pLower.contains("recommend") || pLower.contains("review this workspace") -> {
                """
                {
                  "reply": "Running workspace diagnosis for Amina's Store...",
                  "intent": "generate_business_briefing",
                  "requiresConfirmation": false,
                  "actions": [
                    {
                      "tool": "generate_business_briefing",
                      "arguments": { "focus": "highest_priority" }
                    }
                  ]
                }
                """.trimIndent()
            }
            pLower.contains("policy") || pLower.contains("supplier") || pLower.contains("credit") || pLower.contains("document") -> {
                """
                {
                  "reply": "Searching local business documents and policy library...",
                  "intent": "search_knowledge",
                  "requiresConfirmation": false,
                  "actions": [
                    {
                      "tool": "search_knowledge",
                      "arguments": { "query": "$prompt" }
                    }
                  ]
                }
                """.trimIndent()
            }
            else -> {
                // Default fallback response
                """
                {
                  "reply": "Analyzed operational context. Request logged for execution.",
                  "intent": "generate_business_briefing",
                  "requiresConfirmation": false,
                  "actions": [
                    {
                      "tool": "generate_business_briefing",
                      "arguments": { "prompt": "$prompt" }
                    }
                  ]
                }
                """.trimIndent()
            }
        }

        // Tokenize by word for smooth operational streaming
        val words = jsonPayload.split(" ")
        for (w in words) {
            emit("$w ")
            tokensCount++
            delay(35) // Realistic token stream delay
        }

        val duration = System.currentTimeMillis() - startTime
        _metrics.value = ModelMetrics(
            lastInferenceTimeMs = duration,
            totalTokensGenerated = tokensCount,
            memoryUsageMb = 850f,
            isSimulation = true
        )
    }

    private fun extractAmount(text: String): Double? {
        val regex = Regex("""[₹\s]*([0-9,]+(\.[0-9]+)?)""")
        val match = regex.find(text)
        return match?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull()
    }

    private fun extractCustomer(text: String): String? {
        val names = listOf("Rahul Sharma", "Priya Patel", "Suresh Kumar", "Ananya Singh", "Vikram Verma")
        return names.firstOrNull { text.contains(it, ignoreCase = true) }
    }

    override suspend fun verifyDiskSpace(requiredBytes: Long): Boolean {
        val freeSpace = appPrivateDir.freeSpace
        return freeSpace >= requiredBytes
    }

    override fun getInstalledModelSizeMb(): Float = 1420.0f
}
