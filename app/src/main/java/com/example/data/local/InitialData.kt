package com.example.data.local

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
import com.example.data.model.ProductType
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import org.json.JSONArray
import org.json.JSONObject

object InitialData {
    suspend fun populateDatabase(database: AppDatabase) {
        val businessProfileDao = database.businessProfileDao()
        val userDao = database.userDao()

        // 1. Initial Clean Business Profile
        val profile = BusinessProfile(
            id = 1,
            businessName = "My Business",
            ownerName = "Admin Owner",
            tagline = "Create. Manage. Get Paid.",
            email = "business@example.com",
            phone = "+94 11 000 0000",
            website = "",
            address = "Colombo, Sri Lanka",
            businessRegNumber = "",
            taxVatNumber = "",
            currencyCode = "LKR",
            currencySymbol = "Rs.",
            defaultVatRate = 18.0,
            defaultSsclRate = 2.5,
            isVatRegistered = false,
            invoicePrefix = "INV-",
            invoiceStartNumber = 1001,
            defaultPaymentTerms = "Net 15 Days",
            bankName = "",
            bankBranch = "",
            accountName = "",
            accountNumber = "",
            invoiceNotes = "Thank you for your business.",
            invoiceTerms = "1. Payment is due within the stated credit period."
        )
        businessProfileDao.insertOrUpdate(profile)

        // 2. Default Users for Authentication
        val adminUser = UserAccount(
            id = 1,
            username = "admin",
            email = "admin@tvkinvoice.lk",
            fullName = "Business Owner",
            role = UserRole.OWNER,
            passwordHash = "password123"
        )
        val managerUser = UserAccount(
            id = 2,
            username = "manager",
            email = "manager@tvkinvoice.lk",
            fullName = "Finance Manager",
            role = UserRole.MANAGER,
            passwordHash = "password123"
        )
        val staffUser = UserAccount(
            id = 3,
            username = "staff",
            email = "staff@tvkinvoice.lk",
            fullName = "Billing Staff",
            role = UserRole.BILLING_STAFF,
            passwordHash = "password123"
        )
        userDao.insertUser(adminUser)
        userDao.insertUser(managerUser)
        userDao.insertUser(staffUser)

        // No default dummy invoices, customers, products, payments, or expenses
    }

    suspend fun clearAllData(database: AppDatabase) {
        database.invoiceDao().deleteAllInvoices()
        database.paymentDao().deleteAllPayments()
        database.expenseDao().deleteAllExpenses()
        database.customerDao().deleteAllCustomers()
        database.productDao().deleteAllProducts()
    }

    fun serializeItems(items: List<InvoiceItem>): String {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("id", item.id)
            if (item.productId != null) obj.put("productId", item.productId)
            obj.put("itemName", item.itemName)
            obj.put("description", item.description)
            obj.put("quantity", item.quantity)
            obj.put("unit", item.unit)
            obj.put("unitPrice", item.unitPrice)
            obj.put("discountPercent", item.discountPercent)
            obj.put("taxRatePercent", item.taxRatePercent)
            obj.put("totalAmount", item.totalAmount)
            array.put(obj)
        }
        return array.toString()
    }

    fun deserializeItems(json: String?): List<InvoiceItem> {
        if (json.isNullOrBlank()) return emptyList()
        val list = mutableListOf<InvoiceItem>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val item = InvoiceItem(
                    id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                    productId = if (obj.has("productId") && !obj.isNull("productId")) obj.optLong("productId") else null,
                    itemName = obj.optString("itemName", ""),
                    description = obj.optString("description", ""),
                    quantity = obj.optDouble("quantity", 1.0),
                    unit = obj.optString("unit", "Pcs"),
                    unitPrice = obj.optDouble("unitPrice", 0.0),
                    discountPercent = obj.optDouble("discountPercent", 0.0),
                    taxRatePercent = obj.optDouble("taxRatePercent", 0.0),
                    totalAmount = obj.optDouble("totalAmount", 0.0)
                )
                list.add(item)
            }
        } catch (_: Exception) {
        }
        return list
    }
}
