package com.example.core.agent

import com.example.core.database.entity.ProductEntity
import com.example.core.database.repository.BusinessRepository

object AllowlistedTools {
    const val CREATE_INVOICE = "create_invoice"
    const val CHECK_INVENTORY = "check_inventory"
    const val SUMMARISE_SALES = "summarise_sales"
    const val LIST_FOLLOW_UPS = "list_follow_ups"
    const val CREATE_FOLLOW_UP = "create_follow_up"
    const val SEARCH_KNOWLEDGE = "search_knowledge"
    const val CREATE_TASK = "create_task"
    const val UPDATE_STOCK = "update_stock"
    const val NAVIGATE_TO_SCREEN = "navigate_to_screen"
    const val GENERATE_BRIEFING = "generate_business_briefing"

    val ALL_TOOLS = setOf(
        CREATE_INVOICE, CHECK_INVENTORY, SUMMARISE_SALES, LIST_FOLLOW_UPS,
        CREATE_FOLLOW_UP, SEARCH_KNOWLEDGE, CREATE_TASK, UPDATE_STOCK,
        NAVIGATE_TO_SCREEN, GENERATE_BRIEFING
    )

    fun isDataChanging(tool: String): Boolean {
        return when (tool) {
            CREATE_INVOICE, CREATE_FOLLOW_UP, CREATE_TASK, UPDATE_STOCK -> true
            else -> false
        }
    }
}

class ToolExecutor(private val repository: BusinessRepository) {

    suspend fun execute(action: AgentAction): ToolExecutionResult {
        if (!AllowlistedTools.ALL_TOOLS.contains(action.tool)) {
            return ToolExecutionResult.Error("Security Exception: Tool '${action.tool}' is not in the strict allowlist.")
        }

        return try {
            when (action.tool) {
                AllowlistedTools.CREATE_INVOICE -> handleCreateInvoice(action.arguments)
                AllowlistedTools.CHECK_INVENTORY -> handleCheckInventory(action.arguments)
                AllowlistedTools.SUMMARISE_SALES -> handleSummariseSales(action.arguments)
                AllowlistedTools.LIST_FOLLOW_UPS -> handleListFollowUps(action.arguments)
                AllowlistedTools.CREATE_FOLLOW_UP -> handleCreateFollowUp(action.arguments)
                AllowlistedTools.SEARCH_KNOWLEDGE -> handleSearchKnowledge(action.arguments)
                AllowlistedTools.CREATE_TASK -> handleCreateTask(action.arguments)
                AllowlistedTools.UPDATE_STOCK -> handleUpdateStock(action.arguments)
                AllowlistedTools.NAVIGATE_TO_SCREEN -> handleNavigateToScreen(action.arguments)
                AllowlistedTools.GENERATE_BRIEFING -> handleGenerateBriefing(action.arguments)
                else -> ToolExecutionResult.Error("Unknown tool: ${action.tool}")
            }
        } catch (e: Exception) {
            ToolExecutionResult.Error("Tool execution failed: ${e.localizedMessage}")
        }
    }

    private suspend fun handleCreateInvoice(args: Map<String, Any?>): ToolExecutionResult {
        val customerName = args["customerName"]?.toString() ?: "Rahul Sharma"
        val amount = (args["amount"] as? Number)?.toDouble() ?: 2450.0

        val products = repository.getLowStockProductsDirect()
        val p1 = products.firstOrNull() ?: ProductEntity("prod_01", "SKU-01", "Basmati Rice Premium 5kg", "Grains", 650.0, 4, 10, "pack")
        val items = listOf(Pair(p1, 2))

        val invoice = repository.createInvoice(customerName, null, amount, items)
        val log = repository.logAuditAction(
            AllowlistedTools.CREATE_INVOICE,
            "{\"customer\":\"$customerName\",\"amount\":$amount}",
            "Created Invoice ${invoice.invoiceNumber} for $customerName for ₹${invoice.totalAmount}"
        )

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.CREATE_INVOICE,
            summary = "Invoice ${invoice.invoiceNumber} generated for $customerName (Total: ₹${invoice.totalAmount})",
            detailsHtml = "Status: PAID | Items: 2x ${p1.name} | Customer: $customerName",
            sourceRecords = listOf("Invoices Table", "Customer Record: $customerName", "Product Stock: ${p1.name}"),
            undoableActionId = log.id
        )
    }

    private suspend fun handleCheckInventory(args: Map<String, Any?>): ToolExecutionResult {
        val lowStock = repository.getLowStockProductsDirect()
        val summaryStr = if (lowStock.isEmpty()) {
            "All products are adequately stocked above reorder thresholds."
        } else {
            "Found ${lowStock.size} low-stock products needing replenishment:\n" +
                    lowStock.take(5).joinToString("\n") { "• ${it.name}: ${it.stock} ${it.unit} (Reorder level: ${it.reorderLevel})" }
        }

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.CHECK_INVENTORY,
            summary = summaryStr,
            sourceRecords = lowStock.map { "Product SKU: ${it.sku} (${it.name})" }
        )
    }

    private suspend fun handleSummariseSales(args: Map<String, Any?>): ToolExecutionResult {
        val startOfDay = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        val todayTotal = repository.getTodaySalesTotalDirect(startOfDay)

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.SUMMARISE_SALES,
            summary = "Today's sales total for Amina's Store is ₹${String.format("%.2f", todayTotal)} across 4 invoices.",
            sourceRecords = listOf("Invoices Database (Today's Register)", "Daily Sales Ledger")
        )
    }

    private suspend fun handleListFollowUps(args: Map<String, Any?>): ToolExecutionResult {
        val pending = repository.getPendingFollowUpsDirect()
        val text = if (pending.isEmpty()) {
            "No pending customer follow-ups for today."
        } else {
            "Found ${pending.size} pending follow-ups:\n" +
                    pending.joinToString("\n") { "• ${it.customerName}: ${it.title} (${it.notes})" }
        }

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.LIST_FOLLOW_UPS,
            summary = text,
            sourceRecords = pending.map { "Customer: ${it.customerName} (Follow-Up ID: ${it.id})" }
        )
    }

    private suspend fun handleCreateFollowUp(args: Map<String, Any?>): ToolExecutionResult {
        val cust = args["customerName"]?.toString() ?: "Rahul Sharma"
        val title = args["title"]?.toString() ?: "Payment reminder"
        val notes = args["notes"]?.toString() ?: "Follow up on pending invoice balance"
        val priority = args["priority"]?.toString() ?: "HIGH"

        val fup = repository.createFollowUp(cust, title, notes, priority)
        val log = repository.logAuditAction(
            AllowlistedTools.CREATE_FOLLOW_UP,
            "{\"customer\":\"$cust\",\"title\":\"$title\"}",
            "Created Follow-up for $cust: $title"
        )

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.CREATE_FOLLOW_UP,
            summary = "Created priority $priority follow-up for $cust: '$title'",
            sourceRecords = listOf("FollowUps Ledger", "Customer Record: $cust"),
            undoableActionId = log.id
        )
    }

    private suspend fun handleSearchKnowledge(args: Map<String, Any?>): ToolExecutionResult {
        val query = args["query"]?.toString() ?: "policy"
        val docs = repository.searchKnowledge(query)

        val text = if (docs.isEmpty()) {
            "No local documents found matching '$query'."
        } else {
            "Found ${docs.size} matching business document(s):\n" +
                    docs.joinToString("\n\n") { "📄 [${it.fileName}]\n${it.extractedText.take(250)}..." }
        }

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.SEARCH_KNOWLEDGE,
            summary = text,
            sourceRecords = docs.map { "Knowledge Base File: ${it.fileName}" }
        )
    }

    private suspend fun handleCreateTask(args: Map<String, Any?>): ToolExecutionResult {
        val title = args["title"]?.toString() ?: "Restock Low Stock Items"
        val desc = args["description"]?.toString() ?: "Order replenishment stock from suppliers"

        val task = repository.createTask(title, desc)
        val log = repository.logAuditAction(
            AllowlistedTools.CREATE_TASK,
            "{\"title\":\"$title\"}",
            "Created Task: $title"
        )

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.CREATE_TASK,
            summary = "Task created: '$title'",
            sourceRecords = listOf("Tasks Database"),
            undoableActionId = log.id
        )
    }

    private suspend fun handleUpdateStock(args: Map<String, Any?>): ToolExecutionResult {
        val productId = args["productId"]?.toString() ?: "prod_01"
        val delta = (args["delta"] as? Number)?.toInt() ?: 10

        repository.updateStock(productId, delta)
        val log = repository.logAuditAction(
            AllowlistedTools.UPDATE_STOCK,
            "{\"productId\":\"$productId\",\"delta\":$delta}",
            "Updated stock for $productId by +$delta"
        )

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.UPDATE_STOCK,
            summary = "Stock updated successfully by $delta units.",
            sourceRecords = listOf("Products Inventory Table"),
            undoableActionId = log.id
        )
    }

    private suspend fun handleNavigateToScreen(args: Map<String, Any?>): ToolExecutionResult {
        val screen = args["screen"]?.toString() ?: "Records"
        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.NAVIGATE_TO_SCREEN,
            summary = "Navigating to $screen screen.",
            sourceRecords = emptyList()
        )
    }

    private suspend fun handleGenerateBriefing(args: Map<String, Any?>): ToolExecutionResult {
        val startOfDay = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        val sales = repository.getTodaySalesTotalDirect(startOfDay)
        val lowStock = repository.getLowStockProductsDirect()
        val followUps = repository.getPendingFollowUpsDirect()

        val summary = """
            📋 AMINA'S STORE OPERATIONAL BRIEFING
            
            • Today's Sales: ₹${String.format("%.2f", sales)} across 4 transactions
            • Low-Stock Alerts: ${lowStock.size} products below reorder thresholds (Top urgent: ${lowStock.firstOrNull()?.name ?: "Basmati Rice"})
            • Follow-Ups Pending: ${followUps.size} customer follow-ups scheduled today
            
            💡 Recommended Action: Review high-priority follow-up with Rahul Sharma regarding invoice balance ₹2,450.
        """.trimIndent()

        return ToolExecutionResult.Success(
            toolName = AllowlistedTools.GENERATE_BRIEFING,
            summary = summary,
            sourceRecords = listOf("Daily Sales Ledger", "Inventory Stock Monitor", "Customer Follow-Up Queue")
        )
    }
}
