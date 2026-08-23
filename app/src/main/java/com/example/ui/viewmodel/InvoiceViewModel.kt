package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.InitialData
import com.example.data.model.BusinessProfile
import com.example.data.model.Customer
import com.example.data.model.Invoice
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.repository.InvoiceRepository
import com.example.util.CurrencyUtils
import com.example.util.PdfInvoiceGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class InvoiceFilterState(
    val searchQuery: String = "",
    val statusFilter: InvoiceStatus? = null,
    val customerFilterId: Long? = null
)

class InvoiceViewModel(private val repository: InvoiceRepository) : ViewModel() {

    val businessProfile: StateFlow<BusinessProfile?> = repository.businessProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filterState = MutableStateFlow(InvoiceFilterState())
    val filterState: StateFlow<InvoiceFilterState> = _filterState.asStateFlow()

    val filteredInvoices: StateFlow<List<Invoice>> = combine(
        repository.allInvoices,
        _filterState
    ) { invoices, filter ->
        invoices.filter { inv ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                    inv.invoiceNumber.contains(filter.searchQuery, ignoreCase = true) ||
                    inv.customerName.contains(filter.searchQuery, ignoreCase = true) ||
                    inv.poNumber.contains(filter.searchQuery, ignoreCase = true)

            val matchesStatus = filter.statusFilter == null || inv.status == filter.statusFilter
            val matchesCustomer = filter.customerFilterId == null || inv.customerId == filter.customerFilterId

            matchesQuery && matchesStatus && matchesCustomer
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently selected / viewing invoice
    private val _selectedInvoice = MutableStateFlow<Invoice?>(null)
    val selectedInvoice: StateFlow<Invoice?> = _selectedInvoice.asStateFlow()

    private val _currentInvoiceItems = MutableStateFlow<List<InvoiceItem>>(emptyList())
    val currentInvoiceItems: StateFlow<List<InvoiceItem>> = _currentInvoiceItems.asStateFlow()

    private val _generatedPdfFile = MutableStateFlow<File?>(null)
    val generatedPdfFile: StateFlow<File?> = _generatedPdfFile.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun setSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun setStatusFilter(status: InvoiceStatus?) {
        _filterState.value = _filterState.value.copy(statusFilter = status)
    }

    fun clearFilters() {
        _filterState.value = InvoiceFilterState()
    }

    fun loadInvoiceForDetails(invoiceId: Long) {
        viewModelScope.launch {
            val inv = repository.getInvoiceById(invoiceId)
            _selectedInvoice.value = inv
            if (inv != null) {
                _currentInvoiceItems.value = InitialData.deserializeItems(inv.itemsJson)
            }
        }
    }

    suspend fun getNextInvoiceNumber(): String {
        return repository.generateNextInvoiceNumber()
    }

    fun duplicateInvoice(invoiceId: Long, onComplete: (Long?) -> Unit) {
        viewModelScope.launch {
            val newId = repository.duplicateInvoice(invoiceId)
            _actionMessage.value = "Invoice duplicated successfully"
            onComplete(newId)
        }
    }

    fun deleteInvoice(invoiceId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteInvoice(invoiceId)
            _actionMessage.value = "Invoice deleted"
            onComplete()
        }
    }

    fun recordInvoicePayment(
        invoice: Invoice,
        amount: Double,
        paymentMethod: PaymentMethod,
        refNo: String,
        bank: String,
        notes: String,
        receivedBy: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.recordPayment(
                invoiceId = invoice.id,
                customerId = invoice.customerId,
                customerName = invoice.customerName,
                amount = amount,
                paymentMethod = paymentMethod,
                referenceNo = refNo,
                bankName = bank,
                notes = notes,
                receivedBy = receivedBy
            )
            loadInvoiceForDetails(invoice.id)
            _actionMessage.value = "Payment of ${CurrencyUtils.formatLkr(amount)} recorded successfully!"
            onComplete()
        }
    }

    fun generatePdf(context: Context, invoice: Invoice, profile: BusinessProfile) {
        viewModelScope.launch {
            val file = PdfInvoiceGenerator.generateInvoicePdf(context, invoice, profile)
            _generatedPdfFile.value = file
            if (file != null) {
                _actionMessage.value = "PDF generated successfully"
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun saveNewOrUpdatedInvoice(
        invoice: Invoice,
        items: List<InvoiceItem>,
        isEdit: Boolean,
        onComplete: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = if (isEdit) {
                repository.updateInvoice(invoice, items)
                invoice.id
            } else {
                repository.saveInvoice(invoice, items)
            }
            _actionMessage.value = if (isEdit) "Invoice updated" else "Invoice created successfully"
            onComplete(id)
        }
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return InvoiceViewModel(repository) as T
        }
    }
}
