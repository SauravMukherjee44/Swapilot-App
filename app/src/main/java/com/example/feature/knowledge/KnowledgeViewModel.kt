package com.example.feature.knowledge

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.database.entity.KnowledgeDocumentEntity
import com.example.core.files.LocalKnowledgeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KnowledgeViewModel(
    private val knowledgeRepository: LocalKnowledgeRepository
) : ViewModel() {

    val documents: StateFlow<List<KnowledgeDocumentEntity>> = knowledgeRepository.allDocuments
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDocument = MutableStateFlow<KnowledgeDocumentEntity?>(null)
    val selectedDocument: StateFlow<KnowledgeDocumentEntity?> = _selectedDocument.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDocument(doc: KnowledgeDocumentEntity?) {
        _selectedDocument.value = doc
    }

    fun importFile(uri: Uri) {
        viewModelScope.launch {
            val details = knowledgeRepository.importFileFromUri(uri)
            knowledgeRepository.saveToKnowledgeBase(details)
        }
    }

    fun deleteDocument(id: String) {
        viewModelScope.launch {
            knowledgeRepository.deleteDocument(id)
            if (_selectedDocument.value?.id == id) {
                _selectedDocument.value = null
            }
        }
    }

    class Factory(private val knowledgeRepository: LocalKnowledgeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KnowledgeViewModel(knowledgeRepository) as T
        }
    }
}
