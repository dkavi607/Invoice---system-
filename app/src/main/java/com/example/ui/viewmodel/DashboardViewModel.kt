package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BusinessProfile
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ChartPeriod(val label: String) {
    TODAY("Today"),
    DAYS_7("7 Days"),
    DAYS_30("30 Days"),
    MONTHS_3("3 Months"),
    THIS_YEAR("This Year")
}

data class ChartBarData(
    val label: String,
    val salesAmount: Double,
    val expenseAmount: Double = 0.0
)

data class DashboardSummary(
    val totalSales: Double = 0.0,
    val totalPaid: Double = 0.0,
    val totalPending: Double = 0.0,
    val totalOverdue: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val invoiceCount: Int = 0,
    val customerCount: Int = 0,
    val lowStockCount: Int = 0,
    val recentInvoices: List<Invoice> = emptyList(),
    val overdueInvoices: List<Invoice> = emptyList(),
    val chartData: List<ChartBarData> = emptyList()
)

class DashboardViewModel(private val repository: InvoiceRepository) : ViewModel() {

    val businessProfile: StateFlow<BusinessProfile?> = repository.businessProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedPeriod = MutableStateFlow(ChartPeriod.DAYS_30)
    val selectedPeriod: StateFlow<ChartPeriod> = _selectedPeriod.asStateFlow()

    val dashboardState: StateFlow<DashboardSummary> = combine(
        repository.allInvoices,
        repository.allExpenses,
        repository.allCustomers,
        repository.allProducts,
        _selectedPeriod
    ) { invoices, expenses, customers, products, period ->
        val activeInvoices = invoices.filter { it.status != InvoiceStatus.CANCELLED && it.status != InvoiceStatus.DRAFT }
        val totalSales = activeInvoices.sumOf { it.grandTotal }
        val totalPaid = activeInvoices.sumOf { it.amountPaid }
        val totalPending = activeInvoices.filter { it.status == InvoiceStatus.PENDING || it.status == InvoiceStatus.PARTIALLY_PAID }.sumOf { it.balanceDue }
        val totalOverdue = activeInvoices.filter { it.status == InvoiceStatus.OVERDUE }.sumOf { it.balanceDue }
        val totalExpenses = expenses.sumOf { it.amount }
        val netProfit = totalSales - totalExpenses

        val recent = invoices.take(5)
        val overdue = invoices.filter { it.status == InvoiceStatus.OVERDUE || (it.dueDate < System.currentTimeMillis() && it.balanceDue > 0 && it.status != InvoiceStatus.PAID) }
        val lowStock = products.count { it.stockQuantity <= it.lowStockThreshold }

        val chartBars = generateChartData(activeInvoices, expenses, period)

        DashboardSummary(
            totalSales = totalSales,
            totalPaid = totalPaid,
            totalPending = totalPending,
            totalOverdue = totalOverdue,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            invoiceCount = invoices.size,
            customerCount = customers.size,
            lowStockCount = lowStock,
            recentInvoices = recent,
            overdueInvoices = overdue,
            chartData = chartBars
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardSummary()
    )

    fun setPeriod(period: ChartPeriod) {
        _selectedPeriod.value = period
    }

    private fun generateChartData(
        invoices: List<Invoice>,
        expenses: List<Expense>,
        period: ChartPeriod
    ): List<ChartBarData> {
        val bars = mutableListOf<ChartBarData>()

        when (period) {
            ChartPeriod.TODAY -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val startOfDay = cal.timeInMillis
                val todaySales = invoices.filter { it.issueDate >= startOfDay }.sumOf { it.grandTotal }
                val todayExp = expenses.filter { it.expenseDate >= startOfDay }.sumOf { it.amount }
                val hours = listOf("9 AM", "12 PM", "3 PM", "6 PM", "9 PM")
                hours.forEachIndexed { index, label ->
                    val factor = if (index == 1) 0.4 else if (index == 2) 0.3 else if (index == 3) 0.2 else 0.05
                    bars.add(ChartBarData(label, todaySales * factor, todayExp * factor))
                }
            }
            ChartPeriod.DAYS_7 -> {
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                for (i in 6 downTo 0) {
                    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -i) }
                    val dayLabel = dayFormat.format(cal.time)
                    val start = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    val end = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
                    }.timeInMillis

                    val daySales = invoices.filter { it.issueDate in start..end }.sumOf { it.grandTotal }
                    val dayExp = expenses.filter { it.expenseDate in start..end }.sumOf { it.amount }
                    bars.add(ChartBarData(dayLabel, daySales, dayExp))
                }
            }
            ChartPeriod.DAYS_30 -> {
                val totalSales = invoices.sumOf { it.grandTotal }
                val totalExp = expenses.sumOf { it.amount }
                for (w in 1..4) {
                    val label = "Wk $w"
                    val weekSales = if (totalSales > 0) totalSales / 4.0 else 0.0
                    val weekExp = if (totalExp > 0) totalExp / 4.0 else 0.0
                    bars.add(ChartBarData(label, weekSales, weekExp))
                }
            }
            ChartPeriod.MONTHS_3 -> {
                val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
                for (m in 2 downTo 0) {
                    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, -m) }
                    val monthLabel = monthFormat.format(cal.time)
                    val start = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                    }.timeInMillis
                    val end = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
                    }.timeInMillis

                    val mSales = invoices.filter { it.issueDate in start..end }.sumOf { it.grandTotal }
                    val mExp = expenses.filter { it.expenseDate in start..end }.sumOf { it.amount }
                    bars.add(ChartBarData(monthLabel, mSales, mExp))
                }
            }
            ChartPeriod.THIS_YEAR -> {
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
                months.take(currentMonth + 1).forEachIndexed { idx, mName ->
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, currentYear)
                        set(Calendar.MONTH, idx)
                        set(Calendar.DAY_OF_MONTH, 1)
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                    }
                    val start = cal.timeInMillis
                    val end = Calendar.getInstance().apply {
                        timeInMillis = cal.timeInMillis
                        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
                    }.timeInMillis

                    val mSales = invoices.filter { it.issueDate in start..end }.sumOf { it.grandTotal }
                    val mExp = expenses.filter { it.expenseDate in start..end }.sumOf { it.amount }
                    bars.add(ChartBarData(mName, mSales, mExp))
                }
            }
        }
        return bars
    }

    class Factory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
