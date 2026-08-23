package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.InitialData
import com.example.data.model.BusinessProfile
import com.example.data.model.Customer
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.Invoice
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceStatus
import com.example.data.model.Payment
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.UserAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Locale

class InvoiceRepository(private val db: AppDatabase) {

    // --- Profile & Settings ---
    val businessProfile: Flow<BusinessProfile?> = db.businessProfileDao().getBusinessProfile()

    suspend fun getBusinessProfileOnce(): BusinessProfile {
        return db.businessProfileDao().getBusinessProfileOnce() ?: BusinessProfile()
    }

    suspend fun saveBusinessProfile(profile: BusinessProfile) {
        db.businessProfileDao().insertOrUpdate(profile)
    }

    // --- Users & Auth ---
    val allUsers: Flow<List<UserAccount>> = db.userDao().getAllUsers()

    suspend fun getUserByUsernameOrEmail(identifier: String): UserAccount? {
        return db.userDao().getUserByUsernameOrEmail(identifier)
    }

    suspend fun insertUser(user: UserAccount): Long {
        return db.userDao().insertUser(user)
    }

    suspend fun updateUser(user: UserAccount) {
        db.userDao().updateUser(user)
    }

    suspend fun deleteUser(userId: Long) {
        db.userDao().deleteUser(userId)
    }

    // --- Customers ---
    val allCustomers: Flow<List<Customer>> = db.customerDao().getAllCustomers()

    fun searchCustomers(query: String): Flow<List<Customer>> = db.customerDao().searchCustomers(query)

    suspend fun getCustomerById(id: Long): Customer? = db.customerDao().getCustomerById(id)

    fun getCustomerByIdFlow(id: Long): Flow<Customer?> = db.customerDao().getCustomerByIdFlow(id)

    suspend fun saveCustomer(customer: Customer): Long {
        return db.customerDao().insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) {
        db.customerDao().updateCustomer(customer)
    }

    suspend fun deleteCustomer(id: Long) {
        db.customerDao().deleteCustomer(id)
    }

    // --- Products ---
    val allProducts: Flow<List<Product>> = db.productDao().getAllProducts()
    val lowStockProducts: Flow<List<Product>> = db.productDao().getLowStockProducts()

    suspend fun getProductById(id: Long): Product? = db.productDao().getProductById(id)

    suspend fun saveProduct(product: Product): Long = db.productDao().insertProduct(product)

    suspend fun updateProduct(product: Product) = db.productDao().updateProduct(product)

    suspend fun deleteProduct(id: Long) = db.productDao().deleteProduct(id)

    // --- Invoices ---
    val allInvoices: Flow<List<Invoice>> = db.invoiceDao().getAllInvoices()

    fun getInvoicesByCustomer(customerId: Long): Flow<List<Invoice>> = db.invoiceDao().getInvoicesByCustomer(customerId)

    suspend fun getInvoiceById(id: Long): Invoice? = db.invoiceDao().getInvoiceById(id)

    fun getInvoiceByIdFlow(id: Long): Flow<Invoice?> = db.invoiceDao().getInvoiceByIdFlow(id)

    suspend fun generateNextInvoiceNumber(): String {
        val profile = getBusinessProfileOnce()
        val latest = db.invoiceDao().getLatestInvoice()
        val nextSeq = if (latest != null) {
            val digits = latest.invoiceNumber.filter { it.isDigit() }
            if (digits.isNotEmpty()) {
                digits.takeLast(4).toIntOrNull()?.plus(1) ?: (profile.invoiceStartNumber + 1)
            } else {
                profile.invoiceStartNumber
            }
        } else {
            profile.invoiceStartNumber
        }
        return "${profile.invoicePrefix}$nextSeq"
    }

    suspend fun saveInvoice(invoice: Invoice, items: List<InvoiceItem>): Long {
        val itemsJson = InitialData.serializeItems(items)
        val preparedInvoice = invoice.copy(
            itemsJson = itemsJson,
            updatedAt = System.currentTimeMillis()
        )
        val invoiceId = db.invoiceDao().insertInvoice(preparedInvoice)

        // Deduct inventory if product is linked
        for (item in items) {
            if (item.productId != null && item.productId > 0) {
                db.productDao().deductStock(item.productId, item.quantity)
            }
        }

        // Recalculate Customer stats
        recalculateCustomerStats(preparedInvoice.customerId)
        return invoiceId
    }

    suspend fun updateInvoice(invoice: Invoice, items: List<InvoiceItem>) {
        val itemsJson = InitialData.serializeItems(items)
        val updated = invoice.copy(
            itemsJson = itemsJson,
            updatedAt = System.currentTimeMillis()
        )
        db.invoiceDao().updateInvoice(updated)
        recalculateCustomerStats(updated.customerId)
    }

    suspend fun duplicateInvoice(originalId: Long): Long? {
        val original = getInvoiceById(originalId) ?: return null
        val newInvNumber = generateNextInvoiceNumber()
        val duplicated = original.copy(
            id = 0,
            invoiceNumber = newInvNumber,
            issueDate = System.currentTimeMillis(),
            dueDate = System.currentTimeMillis() + (14L * 24 * 60 * 60 * 1000),
            status = InvoiceStatus.PENDING,
            amountPaid = 0.0,
            balanceDue = original.grandTotal,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val items = InitialData.deserializeItems(original.itemsJson)
        return saveInvoice(duplicated, items)
    }

    suspend fun deleteInvoice(id: Long) {
        val invoice = getInvoiceById(id)
        db.invoiceDao().deleteInvoice(id)
        if (invoice != null) {
            recalculateCustomerStats(invoice.customerId)
        }
    }

    // --- Payments ---
    val allPayments: Flow<List<Payment>> = db.paymentDao().getAllPayments()

    fun getPaymentsForInvoice(invoiceId: Long): Flow<List<Payment>> = db.paymentDao().getPaymentsForInvoice(invoiceId)

    fun getPaymentsForCustomer(customerId: Long): Flow<List<Payment>> = db.paymentDao().getPaymentsForCustomer(customerId)

    suspend fun recordPayment(
        invoiceId: Long?,
        customerId: Long,
        customerName: String,
        amount: Double,
        paymentMethod: PaymentMethod,
        referenceNo: String,
        bankName: String,
        notes: String,
        receivedBy: String
    ): Long {
        var invoiceNo = ""
        if (invoiceId != null && invoiceId > 0) {
            val invoice = db.invoiceDao().getInvoiceById(invoiceId)
            if (invoice != null) {
                invoiceNo = invoice.invoiceNumber
                val newPaid = invoice.amountPaid + amount
                val newBalance = (invoice.grandTotal - newPaid).coerceAtLeast(0.0)
                val newStatus = when {
                    newBalance <= 0.001 -> InvoiceStatus.PAID
                    newPaid > 0 -> InvoiceStatus.PARTIALLY_PAID
                    else -> invoice.status
                }
                db.invoiceDao().updateInvoicePayment(
                    id = invoice.id,
                    status = newStatus,
                    amountPaid = newPaid,
                    balanceDue = newBalance,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }

        val nextPayNumber = "PAY-${System.currentTimeMillis().toString().takeLast(6)}"
        val payment = Payment(
            paymentNumber = nextPayNumber,
            invoiceId = invoiceId,
            invoiceNumber = invoiceNo,
            customerId = customerId,
            customerName = customerName,
            amount = amount,
            paymentDate = System.currentTimeMillis(),
            paymentMethod = paymentMethod,
            referenceNumber = referenceNo,
            bankName = bankName,
            notes = notes,
            receivedBy = receivedBy
        )

        val paymentId = db.paymentDao().insertPayment(payment)
        recalculateCustomerStats(customerId)
        return paymentId
    }

    suspend fun deletePayment(id: Long) {
        db.paymentDao().deletePayment(id)
    }

    // --- Expenses ---
    val allExpenses: Flow<List<Expense>> = db.expenseDao().getAllExpenses()

    fun getExpensesByCategory(category: ExpenseCategory): Flow<List<Expense>> = db.expenseDao().getExpensesByCategory(category)

    suspend fun saveExpense(expense: Expense): Long = db.expenseDao().insertExpense(expense)

    suspend fun updateExpense(expense: Expense) = db.expenseDao().updateExpense(expense)

    suspend fun deleteExpense(id: Long) = db.expenseDao().deleteExpense(id)

    // --- Helpers ---
    private suspend fun recalculateCustomerStats(customerId: Long) {
        val invoices = db.invoiceDao().getInvoicesByCustomer(customerId).firstOrNull() ?: return
        val totalInvoiced = invoices.filter { it.status != InvoiceStatus.CANCELLED && it.status != InvoiceStatus.DRAFT }.sumOf { it.grandTotal }
        val totalPaid = invoices.filter { it.status != InvoiceStatus.CANCELLED && it.status != InvoiceStatus.DRAFT }.sumOf { it.amountPaid }
        val balance = (totalInvoiced - totalPaid).coerceAtLeast(0.0)
        db.customerDao().updateCustomerBalances(customerId, totalInvoiced, totalPaid, balance)
    }

    suspend fun clearAllData() {
        InitialData.clearAllData(db)
    }

    suspend fun resetToSampleData() {
        InitialData.populateDatabase(db)
    }
}
