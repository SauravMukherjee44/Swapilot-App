package com.example.core.database.dao

import androidx.room.*
import com.example.core.database.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE stock <= reorderLevel ORDER BY stock ASC")
    fun getLowStockProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE stock <= reorderLevel ORDER BY stock ASC")
    suspend fun getLowStockProductsDirect(): List<ProductEntity>

    @Query("SELECT COUNT(*) FROM products WHERE stock <= reorderLevel")
    fun getLowStockCount(): Flow<Int>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR sku LIKE '%' || :query || '%'")
    suspend fun searchProducts(query: String): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Query("UPDATE products SET stock = stock + :delta WHERE id = :id")
    suspend fun updateStock(id: String, delta: Int)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%'")
    suspend fun searchCustomers(query: String): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(customers: List<CustomerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET outstandingBalance = outstandingBalance + :amount WHERE id = :id")
    suspend fun updateBalance(id: String, amount: Double)

    @Query("DELETE FROM customers")
    suspend fun clearAll()
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    fun getAllInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT SUM(totalAmount) FROM invoices WHERE timestamp >= :startOfDayTimestamp")
    fun getTodaySalesTotal(startOfDayTimestamp: Long): Flow<Double?>

    @Query("SELECT SUM(totalAmount) FROM invoices WHERE timestamp >= :startOfDayTimestamp")
    suspend fun getTodaySalesTotalDirect(startOfDayTimestamp: Long): Double?

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoiceById(id: String): InvoiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItems(items: List<InvoiceItemEntity>)

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun getItemsForInvoice(invoiceId: String): List<InvoiceItemEntity>

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: String)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteInvoiceItems(invoiceId: String)

    @Query("DELETE FROM invoices")
    suspend fun clearAll()

    @Query("DELETE FROM invoice_items")
    suspend fun clearAllItems()
}

@Dao
interface FollowUpDao {
    @Query("SELECT * FROM follow_ups ORDER BY isCompleted ASC, dueDate ASC")
    fun getAllFollowUps(): Flow<List<FollowUpEntity>>

    @Query("SELECT * FROM follow_ups WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getPendingFollowUps(): Flow<List<FollowUpEntity>>

    @Query("SELECT * FROM follow_ups WHERE isCompleted = 0 ORDER BY dueDate ASC")
    suspend fun getPendingFollowUpsDirect(): List<FollowUpEntity>

    @Query("SELECT COUNT(*) FROM follow_ups WHERE isCompleted = 0")
    fun getPendingFollowUpCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUp(followUp: FollowUpEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUps(followUps: List<FollowUpEntity>)

    @Query("UPDATE follow_ups SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean)

    @Query("DELETE FROM follow_ups")
    suspend fun clearAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Query("UPDATE tasks SET status = :status WHERE id = :id")
    suspend fun updateTaskStatus(id: String, status: String)

    @Query("DELETE FROM tasks")
    suspend fun clearAll()
}

@Dao
interface KnowledgeDao {
    @Query("SELECT * FROM knowledge_documents ORDER BY importedAt DESC")
    fun getAllDocuments(): Flow<List<KnowledgeDocumentEntity>>

    @Query("SELECT * FROM knowledge_documents ORDER BY importedAt DESC")
    suspend fun getAllDocumentsDirect(): List<KnowledgeDocumentEntity>

    @Query("SELECT * FROM knowledge_documents WHERE id = :id")
    suspend fun getDocumentById(id: String): KnowledgeDocumentEntity?

    @Query("SELECT * FROM knowledge_documents WHERE extractedText LIKE '%' || :query || '%' OR fileName LIKE '%' || :query || '%'")
    suspend fun searchDocuments(query: String): List<KnowledgeDocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: KnowledgeDocumentEntity)

    @Query("DELETE FROM knowledge_documents WHERE id = :id")
    suspend fun deleteDocument(id: String)

    @Query("DELETE FROM knowledge_documents")
    suspend fun clearAll()
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT COUNT(*) FROM audit_logs WHERE status = 'CONFIRMED'")
    fun getCompletedActionCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLogEntity)

    @Query("UPDATE audit_logs SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("SELECT * FROM audit_logs WHERE id = :id")
    suspend fun getLogById(id: String): AuditLogEntity?

    @Query("DELETE FROM audit_logs")
    suspend fun clearAll()
}

@Dao
interface WorkflowRunDao {
    @Query("SELECT * FROM workflow_runs ORDER BY timestamp DESC")
    fun getAllWorkflowRuns(): Flow<List<WorkflowRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowRun(run: WorkflowRunEntity)

    @Query("DELETE FROM workflow_runs")
    suspend fun clearAll()
}
