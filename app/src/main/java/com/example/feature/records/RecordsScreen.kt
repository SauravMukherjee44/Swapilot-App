package com.example.feature.records

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.SwaStatusChip
import com.example.ui.components.SwaTopBar
import com.example.ui.theme.*

@Composable
fun RecordsScreen(
    viewModel: RecordsViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("INVOICES", "INVENTORY", "CUSTOMERS", "TASKS", "AUDIT LOG")

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val invoices by viewModel.invoices.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val logs by viewModel.auditLogs.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            SwaTopBar(
                title = "Business Records",
                subtitle = "Structured Room Database • Offline Ledger",
                actions = {
                    SwaStatusChip("SQLITE LOCAL", isActive = true)
                }
            )
        },
        containerColor = SwaBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Selector
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SwaSurface,
                contentColor = SwaWarmOffWhite,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = SwaAcidLime
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) SwaAcidLime else SwaMutedText
                            )
                        }
                    )
                }
            }

            // Search Filter Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Filter records...", color = SwaMutedText, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SwaAcidLime) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SwaAcidLime,
                    unfocusedBorderColor = SwaCardBorder,
                    focusedTextColor = SwaWarmOffWhite,
                    unfocusedTextColor = SwaWarmOffWhite
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            // Content List based on selected tab
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    0 -> { // Invoices
                        val filtered = invoices.filter { it.customerName.contains(searchQuery, true) || it.invoiceNumber.contains(searchQuery, true) }
                        items(filtered) { inv ->
                            Surface(
                                color = SwaSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(inv.invoiceNumber, color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        Text("Customer: ${inv.customerName}", color = SwaMutedText, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("₹${inv.totalAmount.toInt()}", color = SwaAcidLime, fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        SwaStatusChip(inv.status, isActive = inv.status == "PAID")
                                    }
                                }
                            }
                        }
                    }

                    1 -> { // Inventory
                        val filtered = products.filter { it.name.contains(searchQuery, true) || it.sku.contains(searchQuery, true) }
                        items(filtered) { prod ->
                            val isLow = prod.stock <= prod.reorderLevel
                            Surface(
                                color = SwaSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isLow) SwaWarningAmber else SwaCardBorder),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(prod.name, color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        Text("SKU: ${prod.sku} • Reorder level: ${prod.reorderLevel}", color = SwaMutedText, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("₹${prod.price.toInt()} / ${prod.unit}", color = SwaWarmOffWhite, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                        Text("${prod.stock} ${prod.unit} in stock", color = if (isLow) SwaWarningAmber else SwaAcidLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    2 -> { // Customers
                        val filtered = customers.filter { it.name.contains(searchQuery, true) || it.phone.contains(searchQuery, true) }
                        items(filtered) { cust ->
                            Surface(
                                color = SwaSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(cust.name, color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        Text("Phone: ${cust.phone}", color = SwaMutedText, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Balance: ₹${cust.outstandingBalance.toInt()}", color = if (cust.outstandingBalance > 0) SwaWarningAmber else SwaAcidLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    3 -> { // Tasks
                        val filtered = tasks.filter { it.title.contains(searchQuery, true) }
                        items(filtered) { task ->
                            Surface(
                                color = SwaSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(task.title, color = SwaWarmOffWhite, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        SwaStatusChip(task.status, isActive = task.status == "COMPLETED")
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(task.description, color = SwaMutedText, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    4 -> { // Audit Log
                        val filtered = logs.filter { it.summary.contains(searchQuery, true) || it.toolName.contains(searchQuery, true) }
                        items(filtered) { log ->
                            Surface(
                                color = SwaSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(log.summary, color = SwaWarmOffWhite, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Tool: ${log.toolName} • Args: ${log.argumentsJson}", color = SwaMutedText, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
