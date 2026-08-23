package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Product
import com.example.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val categories: StateFlow<List<String>> = repository.allProducts.combine(_selectedCategory) { list, _ ->
        listOf("All") + list.map { it.category }.distinct().filter { it.isNotBlank() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val products: StateFlow<List<Product>> = combine(
        repository.allProducts,
        _searchQuery,
        _selectedCategory
    ) { list, query, cat ->
        list.filter { prod ->
            val matchQuery = query.isBlank() ||
                    prod.name.contains(query, ignoreCase = true) ||
                    prod.codeSku.contains(query, ignoreCase = true) ||
                    prod.category.contains(query, ignoreCase = true)
            val matchCat = cat == null || cat == "All" || prod.category.equals(cat, ignoreCase = true)
            matchQuery && matchCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts: StateFlow<List<Product>> = repository.lowStockProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun saveProduct(product: Product, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (product.id == 0L) {
                repository.saveProduct(product)
            } else {
                repository.updateProduct(product)
            }
            onComplete()
        }
    }

    fun deleteProduct(productId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            onComplete()
        }
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductViewModel(repository) as T
        }
    }
}
