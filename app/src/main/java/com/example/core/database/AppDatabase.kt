package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.core.database.dao.*
import com.example.core.database.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        CustomerEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        FollowUpEntity::class,
        TaskEntity::class,
        KnowledgeDocumentEntity::class,
        AuditLogEntity::class,
        WorkflowRunEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun taskDao(): TaskDao
    abstract fun knowledgeDao(): KnowledgeDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun workflowRunDao(): WorkflowRunDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "swapilot_business.db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed database asynchronously on creation
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).seedInitialData()
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedInitialData() {
        val now = System.currentTimeMillis()
        val startOfDay = now - (now % (24 * 60 * 60 * 1000))

        // 1. Seed Products (including 12 low stock products)
        val products = listOf(
            ProductEntity("prod_01", "SKU-RICE-01", "Basmati Rice Premium 5kg", "Grains", 650.0, 4, 10, "pack"), // Low
            ProductEntity("prod_02", "SKU-OIL-01", "Mustard Oil Pure 1L", "Oils", 185.0, 3, 15, "bottle"), // Low
            ProductEntity("prod_03", "SKU-SALT-01", "Tata Salt Iodized 1kg", "Spices", 28.0, 8, 25, "pack"), // Low
            ProductEntity("prod_04", "SKU-TEA-01", "Assam Gold Tea Powder 500g", "Beverages", 240.0, 2, 12, "pack"), // Low
            ProductEntity("prod_05", "SKU-FLOUR-01", "Chakki Atta Wheat Flour 10kg", "Grains", 420.0, 5, 20, "pack"), // Low
            ProductEntity("prod_06", "SKU-SOAP-01", "Neem Bath Soap 125g (Pack of 3)", "Personal Care", 110.0, 6, 15, "pack"), // Low
            ProductEntity("prod_07", "SKU-PULSE-01", "Toor Dal Premium 1kg", "Pulses", 160.0, 7, 18, "pack"), // Low
            ProductEntity("prod_08", "SKU-SUGAR-01", "Refined Sugar 1kg", "Pantry", 48.0, 9, 30, "pack"), // Low
            ProductEntity("prod_09", "SKU-SPICE-01", "Garam Masala Blend 100g", "Spices", 85.0, 3, 10, "pack"), // Low
            ProductEntity("prod_10", "SKU-MILK-01", "Condensed Milk Can 400g", "Dairy", 125.0, 4, 12, "can"), // Low
            ProductEntity("prod_11", "SKU-BISCUIT-01", "Glucose Biscuits Family Pack", "Snacks", 35.0, 8, 20, "pack"), // Low
            ProductEntity("prod_12", "SKU-DETERGENT-01", "Washing Powder 1kg", "Household", 145.0, 5, 15, "pack"), // Low
            // Regular stock products
            ProductEntity("prod_13", "SKU-HONEY-01", "Organic Forest Honey 250g", "Pantry", 210.0, 45, 10, "jar"),
            ProductEntity("prod_14", "SKU-GHEE-01", "Pure Cow Ghee 500ml", "Dairy", 390.0, 32, 8, "jar"),
            ProductEntity("prod_15", "SKU-PULSE-02", "Moong Dal Split 1kg", "Pulses", 130.0, 50, 15, "pack")
        )
        productDao().insertProducts(products)

        // 2. Seed Customers
        val customers = listOf(
            CustomerEntity("cust_01", "Rahul Sharma", "+91 98765 43210", "rahul.s@example.com", 2450.0, "Regular retail buyer"),
            CustomerEntity("cust_02", "Priya Patel", "+91 98123 45678", "priya.p@example.com", 0.0, "Prefers WhatsApp invoice delivery"),
            CustomerEntity("cust_03", "Suresh Kumar", "+91 97654 32109", "suresh.k@example.com", 5800.0, "Hotel contractor, monthly billing"),
            CustomerEntity("cust_04", "Ananya Singh", "+91 99887 76655", "ananya.s@example.com", 1200.0, "Wholesale inquiry active"),
            CustomerEntity("cust_05", "Vikram Verma", "+91 96543 21098", "vikram.v@example.com", 0.0, "Restock order pending review")
        )
        customerDao().insertCustomers(customers)

        // 3. Seed Today's Invoices totaling ₹18,420
        val invoices = listOf(
            InvoiceEntity("inv_101", "INV-2026-001", "Rahul Sharma", "cust_01", 6450.0, "PAID", startOfDay + 1000 * 60 * 60 * 2),
            InvoiceEntity("inv_102", "INV-2026-002", "Priya Patel", "cust_02", 3200.0, "PAID", startOfDay + 1000 * 60 * 60 * 4),
            InvoiceEntity("inv_103", "INV-2026-003", "Walk-in Customer", null, 4320.0, "PAID", startOfDay + 1000 * 60 * 60 * 6),
            InvoiceEntity("inv_104", "INV-2026-004", "Ananya Singh", "cust_04", 4450.0, "PAID", startOfDay + 1000 * 60 * 60 * 7)
        )
        for (inv in invoices) {
            invoiceDao().insertInvoice(inv)
        }

        val invoiceItems = listOf(
            InvoiceItemEntity("item_1", "inv_101", "prod_14", "Pure Cow Ghee 500ml", 10, 390.0, 3900.0),
            InvoiceItemEntity("item_2", "inv_101", "prod_13", "Organic Forest Honey 250g", 12, 210.0, 2550.0),
            InvoiceItemEntity("item_3", "inv_102", "prod_15", "Moong Dal Split 1kg", 20, 130.0, 2600.0),
            InvoiceItemEntity("item_4", "inv_102", "prod_01", "Basmati Rice Premium 5kg", 1, 650.0, 650.0)
        )
        invoiceDao().insertInvoiceItems(invoiceItems)

        // 4. Seed 5 Follow-ups today
        val followUps = listOf(
            FollowUpEntity("fup_01", "Rahul Sharma", "Pending invoice review", "Follow up on outstanding balance ₹2,450", startOfDay + 1000 * 60 * 60 * 9, false, "HIGH"),
            FollowUpEntity("fup_02", "Priya Patel", "Order receipt confirmation", "Confirm delivery of 20kg Moong Dal order", startOfDay + 1000 * 60 * 60 * 10, false, "MEDIUM"),
            FollowUpEntity("fup_03", "Suresh Kumar", "Monthly statement payment", "Remind about hotel catering balance ₹5,800", startOfDay + 1000 * 60 * 60 * 11, false, "HIGH"),
            FollowUpEntity("fup_04", "Ananya Singh", "Wholesale quotation", "Send updated bulk pricing list for Q3", startOfDay + 1000 * 60 * 60 * 12, false, "MEDIUM"),
            FollowUpEntity("fup_05", "Vikram Verma", "Restock availability inquiry", "Notify when Basmati Rice stock is replenished", startOfDay + 1000 * 60 * 60 * 14, false, "LOW")
        )
        followUpDao().insertFollowUps(followUps)

        // 5. Seed Tasks
        val tasks = listOf(
            TaskEntity("task_01", "Supplier Order: Basmati Rice & Oil", "Reorder 50 packs Basmati Rice and 40 bottles Mustard Oil from Delhi Agro Suppliers", "PENDING", startOfDay + 1000 * 60 * 60 * 16, now),
            TaskEntity("task_02", "Check Daily Register Balance", "Verify drawer total matches ₹18,420 cash & digital log", "IN_PROGRESS", startOfDay + 1000 * 60 * 60 * 18, now),
            TaskEntity("task_03", "Amina Store Morning Audit", "Completed morning stock scanning and cash register verification", "COMPLETED", startOfDay + 1000 * 60 * 60 * 1, now - 3600000)
        )
        taskDao().insertTasks(tasks)

        // 6. Seed Knowledge Documents
        val docs = listOf(
            KnowledgeDocumentEntity(
                id = "doc_01",
                fileName = "Store Operating Policy.txt",
                fileType = "TXT",
                fileSize = 1024L * 12,
                extractedText = """
                    AMINA'S STORE - OPERATIONAL GUIDELINES & POLICIES
                    
                    1. INVOICING & CREDIT POLICY:
                    - Credit threshold for regular customers is ₹5,000.
                    - Balances exceeding ₹5,000 require store manager approval before further credit sales.
                    - Invoices must be generated immediately for all retail transactions.
                    
                    2. REORDER LEVELS & STOCK MANAGEMENT:
                    - Basmati Rice reorder trigger: 10 packs.
                    - Mustard Oil reorder trigger: 15 bottles.
                    - Tata Salt reorder trigger: 25 packs.
                    - Tea Powder reorder trigger: 12 packs.
                    
                    3. SUPPLIER CONTACTS:
                    - Delhi Agro Wholesale (Grains & Pulses): +91 91122 33445 (Delivery turnaround: 24 hrs)
                    - Bharat Oil Distributors: +91 98877 66554 (Delivery turnaround: 48 hrs)
                    - National Dairy Co: +91 94455 66778 (Fresh morning deliveries)
                """.trimIndent(),
                importedAt = now - 86400000 * 2,
                isIndexed = true
            ),
            KnowledgeDocumentEntity(
                id = "doc_02",
                fileName = "Supplier Price List - Q3.csv",
                fileType = "CSV",
                fileSize = 1024L * 8,
                extractedText = """
                    SKU,Product Name,Wholesale Unit Price,Minimum Order Qty
                    SKU-RICE-01,Basmati Rice Premium 5kg,₹520,10 packs
                    SKU-OIL-01,Mustard Oil Pure 1L,₹145,20 bottles
                    SKU-SALT-01,Tata Salt Iodized 1kg,₹21,50 packs
                    SKU-TEA-01,Assam Gold Tea Powder 500g,₹180,15 packs
                    SKU-FLOUR-01,Chakki Atta Wheat Flour 10kg,₹340,10 packs
                """.trimIndent(),
                importedAt = now - 86400000,
                isIndexed = true
            )
        )
        for (doc in docs) {
            knowledgeDao().insertDocument(doc)
        }

        // 7. Seed Initial Audit Log
        val auditLog = AuditLogEntity(
            id = "log_01",
            toolName = "generate_business_briefing",
            argumentsJson = "{\"scope\":\"morning_audit\"}",
            status = "CONFIRMED",
            timestamp = now - 3600000,
            summary = "Amina's Store workspace initialized. Today's sales: ₹18,420 across 4 invoices. 12 products marked low-stock."
        )
        auditLogDao().insertLog(auditLog)
    }
}
