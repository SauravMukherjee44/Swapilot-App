package com.example.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val category: String,
    val price: Double,
    val stock: Int,
    val reorderLevel: Int,
    val unit: String
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val outstandingBalance: Double,
    val notes: String
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String,
    val invoiceNumber: String,
    val customerName: String,
    val customerId: String?,
    val totalAmount: Double,
    val status: String, // "PAID", "PENDING", "DRAFT"
    val timestamp: Long
)

@Entity(tableName = "invoice_items")
data class InvoiceItemEntity(
    @PrimaryKey val id: String,
    val invoiceId: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)

@Entity(tableName = "follow_ups")
data class FollowUpEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val title: String,
    val notes: String,
    val dueDate: Long,
    val isCompleted: Boolean,
    val priority: String // "HIGH", "MEDIUM", "LOW"
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val status: String, // "PENDING", "IN_PROGRESS", "COMPLETED"
    val dueDate: Long,
    val createdAt: Long
)

@Entity(tableName = "knowledge_documents")
data class KnowledgeDocumentEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val fileType: String,
    val fileSize: Long,
    val extractedText: String,
    val importedAt: Long,
    val isIndexed: Boolean
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val toolName: String,
    val argumentsJson: String,
    val status: String, // "CONFIRMED", "CANCELLED", "UNDONE"
    val timestamp: Long,
    val summary: String
)

@Entity(tableName = "workflow_runs")
data class WorkflowRunEntity(
    @PrimaryKey val id: String,
    val workflowType: String,
    val triggerSource: String,
    val stepsCompleted: Int,
    val totalSteps: Int,
    val outputSummary: String,
    val timestamp: Long
)
