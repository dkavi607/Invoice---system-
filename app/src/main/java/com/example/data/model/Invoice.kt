package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class InvoiceStatus {
    DRAFT,
    PENDING,
    PAID,
    PARTIALLY_PAID,
    OVERDUE,
    CANCELLED
}

data class InvoiceItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val productId: Long? = null,
    val itemName: String,
    val description: String = "",
    val quantity: Double = 1.0,
    val unit: String = "Pcs",
    val unitPrice: Double,
    val discountPercent: Double = 0.0,
    val taxRatePercent: Double = 0.0, // e.g. 18% VAT or 0%
    val totalAmount: Double = 0.0
) {
    fun calculateLineTotal(): Double {
        val base = quantity * unitPrice
        val afterDiscount = base - (base * (discountPercent / 100.0))
        val tax = afterDiscount * (taxRatePercent / 100.0)
        return afterDiscount + tax
    }
}

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerId: Long,
    val customerName: String,
    val customerEmail: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val customerVatNumber: String = "",
    val issueDate: Long = System.currentTimeMillis(),
    val dueDate: Long = System.currentTimeMillis() + (14L * 24 * 60 * 60 * 1000), // Default +14 days
    val paymentTerms: String = "Net 15 Days",
    val status: InvoiceStatus = InvoiceStatus.PENDING,
    val itemsJson: String = "[]", // Serialized InvoiceItem list
    val subtotal: Double = 0.0,
    val discountPercent: Double = 0.0,
    val discountAmount: Double = 0.0,
    val vatRatePercent: Double = 18.0,
    val vatAmount: Double = 0.0,
    val ssclRatePercent: Double = 2.5,
    val ssclAmount: Double = 0.0,
    val shippingHandlingFee: Double = 0.0,
    val grandTotal: Double = 0.0,
    val amountPaid: Double = 0.0,
    val balanceDue: Double = 0.0,
    val notes: String = "",
    val termsAndConditions: String = "",
    val bankPaymentDetails: String = "",
    val poNumber: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getFormattedIssueDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(issueDate))
    }

    fun getFormattedDueDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(dueDate))
    }
}
