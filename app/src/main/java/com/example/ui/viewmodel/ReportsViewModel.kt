package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.InitialData
import com.example.data.model.Customer
import com.example.data.model.Expense
import com.example.data.model.Invoice
import com.example.data.model.InvoiceStatus
import com.example.data.model.Product
import com.example.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class ReportTab(val title: String) {
    PROFIT_LOSS("Profit & Loss"),
    TAX_VAT("Tax & VAT"),
    CUSTOMER_AGING("Aging Report"),
    TOP_PRODUCTS("Top Products")
}

data class CustomerAgingItem(
    val customerName: String,
    val totalOutstanding: Double,
    val current0To30: Double,
    val overdue31To60: Double,
    val overdue60Plus: Double
)

data class ProductSalesItem(
    val productName: String,
    val unitsSold: Double,
    val totalRevenue: Double
)

data class ReportsData(
    val totalRevenue: Double = 0.0,
    val totalDiscounts: Double = 0.0,
    val netRevenue: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val profitMarginPercent: Double = 0.0,
    val totalTaxableSales: Double = 0.0,
    val totalSsclCollected: Double = 0.0,
    val totalVatCollected: Double = 0.0,
    val totalTaxCollected: Double = 0.0,
    val agingList: List<CustomerAgingItem> = emptyList(),
    val topProducts: List<ProductSalesItem> = emptyList(),
    val totalOutstandingAll: Double = 0.0
)

class ReportsViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _selectedTab = MutableStateFlow(ReportTab.PROFIT_LOSS)
    val selectedTab: StateFlow<ReportTab> = _selectedTab.asStateFlow()

    val reportsData: StateFlow<ReportsData> = combine(
        repository.allInvoices,
        repository.allExpenses,
        repository.allCustomers,
        repository.allProducts
    ) { invoices, expenses, customers, products ->
        val validInvoices = invoices.filter { it.status != InvoiceStatus.CANCELLED && it.status != InvoiceStatus.DRAFT }

        val totalRevenue = validInvoices.sumOf { it.grandTotal }
        val totalDiscounts = validInvoices.sumOf { it.discountAmount }
        val netRevenue = totalRevenue - totalDiscounts
        val totalExpenses = expenses.sumOf { it.amount }
        val netProfit = netRevenue - totalExpenses
        val profitMargin = if (netRevenue > 0) (netProfit / netRevenue) * 100.0 else 0.0

        val totalTaxableSales = validInvoices.sumOf { it.subtotal }
        val totalSscl = validInvoices.sumOf { it.ssclAmount }
        val totalVat = validInvoices.sumOf { it.vatAmount }
        val totalTax = totalSscl + totalVat

        // Aging report calculation
        val now = System.currentTimeMillis()
        val oneDay = 24L * 60 * 60 * 1000
        val agingItems = customers.mapNotNull { cust ->
            val custInvs = validInvoices.filter { it.customerId == cust.id && it.balanceDue > 0 }
            if (custInvs.isEmpty() && cust.outstandingBalance <= 0) null
            else {
                var current0To30 = 0.0
                var overdue31To60 = 0.0
                var overdue60Plus = 0.0
                custInvs.forEach { inv ->
                    val overdueDays = ((now - inv.dueDate) / oneDay).coerceAtLeast(0)
                    when {
                        overdueDays <= 30 -> current0To30 += inv.balanceDue
                        overdueDays in 31..60 -> overdue31To60 += inv.balanceDue
                        else -> overdue60Plus += inv.balanceDue
                    }
                }
                CustomerAgingItem(
                    customerName = cust.name,
                    totalOutstanding = cust.outstandingBalance.coerceAtLeast(current0To30 + overdue31To60 + overdue60Plus),
                    current0To30 = current0To30,
                    overdue31To60 = overdue31To60,
                    overdue60Plus = overdue60Plus
                )
            }
        }

        // Top products calculation
        val productMap = mutableMapOf<String, Pair<Double, Double>>() // Name -> (Quantity, Revenue)
        validInvoices.forEach { inv ->
            val items = InitialData.deserializeItems(inv.itemsJson)
            items.forEach { item ->
                val prev = productMap[item.itemName] ?: Pair(0.0, 0.0)
                val lineTot = if (item.totalAmount > 0) item.totalAmount else item.calculateLineTotal()
                productMap[item.itemName] = Pair(prev.first + item.quantity, prev.second + lineTot)
            }
        }
        val topProds = productMap.map { (name, pair) ->
            ProductSalesItem(name, pair.first, pair.second)
        }.sortedByDescending { it.totalRevenue }

        ReportsData(
            totalRevenue = totalRevenue,
            totalDiscounts = totalDiscounts,
            netRevenue = netRevenue,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            profitMarginPercent = profitMargin,
            totalTaxableSales = totalTaxableSales,
            totalSsclCollected = totalSscl,
            totalVatCollected = totalVat,
            totalTaxCollected = totalTax,
            agingList = agingItems,
            topProducts = topProds,
            totalOutstandingAll = validInvoices.sumOf { it.balanceDue }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportsData())

    fun setSelectedTab(tab: ReportTab) {
        _selectedTab.value = tab
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportsViewModel(repository) as T
        }
    }
}
