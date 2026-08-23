package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ExpenseCategory?>(null)
    val selectedCategory: StateFlow<ExpenseCategory?> = _selectedCategory.asStateFlow()

    val expenses: StateFlow<List<Expense>> = combine(
        repository.allExpenses,
        _searchQuery,
        _selectedCategory
    ) { list, query, cat ->
        list.filter { exp ->
            val matchesQuery = query.isBlank() ||
                    exp.title.contains(query, ignoreCase = true) ||
                    exp.vendorName.contains(query, ignoreCase = true) ||
                    exp.expenseNumber.contains(query, ignoreCase = true)
            val matchesCat = cat == null || exp.category == cat
            matchesQuery && matchesCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalExpenseAmount: StateFlow<Double> = repository.allExpenses.combine(_selectedCategory) { list, cat ->
        if (cat == null) list.sumOf { it.amount }
        else list.filter { it.category == cat }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: ExpenseCategory?) {
        _selectedCategory.value = category
    }

    fun saveExpense(expense: Expense, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (expense.id == 0L) {
                repository.saveExpense(expense)
            } else {
                repository.updateExpense(expense)
            }
            onComplete()
        }
    }

    fun deleteExpense(id: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            onComplete()
        }
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExpenseViewModel(repository) as T
        }
    }
}
