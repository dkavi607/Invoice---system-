package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PaymentMethod(val displayName: String) {
    BANK_TRANSFER("Bank Transfer"),
    CASH("Cash"),
    CHEQUE("Cheque"),
    CREDIT_CARD("Card / POS"),
    ONLINE_PAYMENT("Online Portal"),
    GENIE_FRIMI("Genie / FriMi / QR")
}

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val paymentNumber: String = "",
    val invoiceId: Long? = null,
    val invoiceNumber: String = "",
    val customerId: Long = 0,
    val customerName: String = "",
    val amount: Double = 0.0,
    val paymentDate: Long = System.currentTimeMillis(),
    val paymentMethod: PaymentMethod = PaymentMethod.BANK_TRANSFER,
    val referenceNumber: String = "",
    val bankName: String = "",
    val notes: String = "",
    val receivedBy: String = "Admin",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(paymentDate))
    }
}
