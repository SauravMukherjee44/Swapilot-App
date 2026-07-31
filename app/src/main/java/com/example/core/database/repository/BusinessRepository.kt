package com.example.core.database.repository

import com.example.core.database.AppDatabase
import com.example.core.database.entity.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class BusinessRepository(private val db: AppDatabase) {

    val allProducts: Flow<List<ProductEntity>> = db.productDao().getAllProducts()
    val lowStockProducts: Flow<List<ProductEntity>> = db.productDao().getLowStockProducts()
    val lowStockCount: Flow<Int> = db.productDao().getLowStockCount()

    val allCustomers: Flow<List<CustomerEntity>> = db.customerDao().getAllCustomers()

    val allInvoices: Flow<List<InvoiceEntity>> = db.invoiceDao().getAllInvoices()

    val allFollowUps: Flow<List<FollowUpEntity>> = db.followUpDao().getAllFollowUps()
    val pendingFollowUps: Flow<List<FollowUpEntity>> = db.followUpDao().getPendingFollowUps()
    val pendingFollowUpCount: Flow<Int> = db.followUpDao().getPendingFollowUpCount()

    val allTasks: Flow<List<TaskEntity>> = db.taskDao().getAllTasks()

    val allDocuments: Flow<List<KnowledgeDocumentEntity>> = db.knowledgeDao().getAllDocuments()

    val allAuditLogs: Flow<List<AuditLogEntity>> = db.auditLogDao().getAllAuditLogs()
    val completedActionCount: Flow<Int> = db.auditLogDao().getCompletedActionCount()

    val allWorkflowRuns: Flow<List<WorkflowRunEntity>> = db.workflowRunDao().getAllWorkflowRuns()

    fun getTodaySalesTotal(startOfDayTimestamp: Long): Flow<Double?> {
        return db.invoiceDao().getTodaySalesTotal(startOfDayTimestamp)
    }

    suspend fun getTodaySalesTotalDirect(startOfDayTimestamp: Long): Double {
        return db.invoiceDao().getTodaySalesTotalDirect(startOfDayTimestamp) ?: 0.0
    }

    suspend fun getLowStockProductsDirect(): List<ProductEntity> {
        return db.productDao().getLowStockProductsDirect()
    }

    suspend fun getPendingFollowUpsDirect(): List<FollowUpEntity> {
        return db.followUpDao().getPendingFollowUpsDirect()
    }

    suspend fun createInvoice(
        customerName: String,
        customerId: String?,
        totalAmount: Double,
        items: List<Pair<ProductEntity, Int>>
    ): InvoiceEntity {
        val invoiceId = "inv_" + UUID.randomUUID().toString().take(8)
        val invoiceNum = "INV-" + (100 + (10..99).random())
        val now = System.currentTimeMillis()

        val invoice = InvoiceEntity(
            id = invoiceId,
            invoiceNumber = invoiceNum,
            customerName = customerName,
            customerId = customerId,
            totalAmount = totalAmount,
            status = "PAID",
            timestamp = now
        )
        db.invoiceDao().insertInvoice(invoice)

        val invoiceItemEntities = items.map { (prod, qty) ->
            InvoiceItemEntity(
                id = "item_" + UUID.randomUUID().toString().take(8),
                invoiceId = invoiceId,
                productId = prod.id,
                productName = prod.name,
                quantity = qty,
                unitPrice = prod.price,
                totalPrice = prod.price * qty
            )
        }
        db.invoiceDao().insertInvoiceItems(invoiceItemEntities)

        // Deduct product stock
        for ((prod, qty) in items) {
            db.productDao().updateStock(prod.id, -qty)
        }

        return invoice
    }

    suspend fun updateStock(productId: String, delta: Int) {
        db.productDao().updateStock(productId, delta)
    }

    suspend fun createFollowUp(customerName: String, title: String, notes: String, priority: String): FollowUpEntity {
        val followUp = FollowUpEntity(
            id = "fup_" + UUID.randomUUID().toString().take(8),
            customerName = customerName,
            title = title,
            notes = notes,
            dueDate = System.currentTimeMillis() + 86400000,
            isCompleted = false,
            priority = priority
        )
        db.followUpDao().insertFollowUp(followUp)
        return followUp
    }

    suspend fun setFollowUpCompleted(id: String, completed: Boolean) {
        db.followUpDao().setCompleted(id, completed)
    }

    suspend fun createTask(title: String, description: String): TaskEntity {
        val task = TaskEntity(
            id = "task_" + UUID.randomUUID().toString().take(8),
            title = title,
            description = description,
            status = "PENDING",
            dueDate = System.currentTimeMillis() + 86400000,
            createdAt = System.currentTimeMillis()
        )
        db.taskDao().insertTask(task)
        return task
    }

    suspend fun updateTaskStatus(id: String, status: String) {
        db.taskDao().updateTaskStatus(id, status)
    }

    suspend fun searchKnowledge(query: String): List<KnowledgeDocumentEntity> {
        return db.knowledgeDao().searchDocuments(query)
    }

    suspend fun insertKnowledgeDocument(fileName: String, fileType: String, fileSize: Long, text: String): KnowledgeDocumentEntity {
        val doc = KnowledgeDocumentEntity(
            id = "doc_" + UUID.randomUUID().toString().take(8),
            fileName = fileName,
            fileType = fileType,
            fileSize = fileSize,
            extractedText = text,
            importedAt = System.currentTimeMillis(),
            isIndexed = true
        )
        db.knowledgeDao().insertDocument(doc)
        return doc
    }

    suspend fun deleteKnowledgeDocument(id: String) {
        db.knowledgeDao().deleteDocument(id)
    }

    suspend fun logAuditAction(toolName: String, argumentsJson: String, summary: String): AuditLogEntity {
        val log = AuditLogEntity(
            id = "log_" + UUID.randomUUID().toString().take(8),
            toolName = toolName,
            argumentsJson = argumentsJson,
            status = "CONFIRMED",
            timestamp = System.currentTimeMillis(),
            summary = summary
        )
        db.auditLogDao().insertLog(log)
        return log
    }

    suspend fun recordWorkflowRun(workflowType: String, triggerSource: String, steps: Int, outputSummary: String) {
        val run = WorkflowRunEntity(
            id = "run_" + UUID.randomUUID().toString().take(8),
            workflowType = workflowType,
            triggerSource = triggerSource,
            stepsCompleted = steps,
            totalSteps = steps,
            outputSummary = outputSummary,
            timestamp = System.currentTimeMillis()
        )
        db.workflowRunDao().insertWorkflowRun(run)
    }

    suspend fun searchProducts(query: String): List<ProductEntity> = db.productDao().searchProducts(query)
    suspend fun searchCustomers(query: String): List<CustomerEntity> = db.customerDao().searchCustomers(query)

    suspend fun resetToSampleData() {
        db.productDao().clearAll()
        db.customerDao().clearAll()
        db.invoiceDao().clearAll()
        db.invoiceDao().clearAllItems()
        db.followUpDao().clearAll()
        db.taskDao().clearAll()
        db.knowledgeDao().clearAll()
        db.auditLogDao().clearAll()
        db.workflowRunDao().clearAll()

        db.seedInitialData()
    }
}
