package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExpenseCategory(val displayName: String) {
    RENT("Office & Warehouse Rent"),
    UTILITIES("Electricity, Water & Internet"),
    SALARIES("Staff Salaries & Wages"),
    INVENTORY_PURCHASE("Stock & Inventory Purchases"),
    MARKETING("Advertising & Marketing"),
    TRANSPORT_LOGISTICS("Fuel, Transport & Courier"),
    OFFICE_SUPPLIES("Stationery & Consumables"),
    MAINTENANCE("Repairs & Maintenance"),
    TAXES_DUTIES("Government Taxes & Duties"),
    MISCELLANEOUS("General & Miscellaneous")
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expenseNumber: String = "",
    val title: String = "",
    val category: ExpenseCategory = ExpenseCategory.MISCELLANEOUS,
    val amount: Double = 0.0,
    val expenseDate: Long = System.currentTimeMillis(),
    val vendorName: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val referenceReceiptNo: String = "",
    val notes: String = "",
    val isTaxDeductible: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(expenseDate))
    }
}
