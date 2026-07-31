package com.example.feature.knowledge

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
fun KnowledgeScreen(
    viewModel: KnowledgeViewModel
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDoc by viewModel.selectedDocument.collectAsStateWithLifecycle()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.importFile(it) }
    }

    Scaffold(
        topBar = {
            SwaTopBar(
                title = "Knowledge Base",
                subtitle = "Local Business Documents & OCR Library",
                actions = {
                    SwaStatusChip("${documents.size} DOCS INDEXED", isActive = true)
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { filePickerLauncher.launch("*/*") },
                containerColor = SwaAcidLime,
                contentColor = SwaBackground,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.testTag("import_document_fab")
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = "Import Document")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("IMPORT FILE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        containerColor = SwaBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Input Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search knowledge documents...", color = SwaMutedText, fontSize = 12.sp) },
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

            val filtered = documents.filter {
                it.fileName.contains(searchQuery, true) || it.extractedText.contains(searchQuery, true)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered) { doc ->
                    Surface(
                        color = SwaSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectDocument(doc) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (doc.fileType == "CSV") Icons.Default.TableChart else Icons.Default.Description,
                                    contentDescription = null,
                                    tint = SwaAcidLime
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = doc.fileName,
                                        color = SwaWarmOffWhite,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Type: ${doc.fileType} • Size: ${doc.fileSize / 1024} KB",
                                        color = SwaMutedText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteDocument(doc.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SwaMutedText)
                            }
                        }
                    }
                }
            }
        }
    }

    // Document Preview Dialog
    selectedDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { viewModel.selectDocument(null) },
            containerColor = SwaSurface,
            titleContentColor = SwaWarmOffWhite,
            textContentColor = SwaWarmOffWhite,
            title = {
                Text(
                    text = "📄 ${doc.fileName.uppercase()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Extracted Text Preview:",
                        color = SwaAcidLime,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = SwaSurfaceVariant,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)
                    ) {
                        Text(
                            text = doc.extractedText,
                            color = SwaWarmOffWhite,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.selectDocument(null) },
                    colors = ButtonDefaults.buttonColors(containerColor = SwaAcidLime, contentColor = SwaBackground)
                ) {
                    Text("CLOSE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
