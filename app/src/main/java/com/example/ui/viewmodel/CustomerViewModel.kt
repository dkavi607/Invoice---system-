package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Customer
import com.example.data.model.Invoice
import com.example.data.model.Payment
import com.example.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomerViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val customers: StateFlow<List<Customer>> = combine(
        repository.allCustomers,
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.companyName.contains(query, ignoreCase = true) ||
            it.phone.contains(query, ignoreCase = true) ||
            it.city.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _customerInvoices = MutableStateFlow<List<Invoice>>(emptyList())
    val customerInvoices: StateFlow<List<Invoice>> = _customerInvoices.asStateFlow()

    private val _customerPayments = MutableStateFlow<List<Payment>>(emptyList())
    val customerPayments: StateFlow<List<Payment>> = _customerPayments.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCustomer(customer: Customer) {
        _selectedCustomer.value = customer
        viewModelScope.launch {
            repository.getInvoicesByCustomer(customer.id).collect {
                _customerInvoices.value = it
            }
        }
        viewModelScope.launch {
            repository.getPaymentsForCustomer(customer.id).collect {
                _customerPayments.value = it
            }
        }
    }

    fun saveCustomer(customer: Customer, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (customer.id == 0L) {
                repository.saveCustomer(customer)
            } else {
                repository.updateCustomer(customer)
            }
            onComplete()
        }
    }

    fun deleteCustomer(customerId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
            if (_selectedCustomer.value?.id == customerId) {
                _selectedCustomer.value = null
            }
            onComplete()
        }
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CustomerViewModel(repository) as T
        }
    }
}
