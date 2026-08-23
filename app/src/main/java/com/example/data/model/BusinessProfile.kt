package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_profiles")
data class BusinessProfile(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "TVK Enterprises (Pvt) Ltd",
    val ownerName: String = "Tharindu Visal K.",
    val tagline: String = "Create. Manage. Get Paid.",
    val email: String = "contact@tvkenterprises.lk",
    val phone: String = "+94 11 234 5678",
    val website: String = "www.tvkenterprises.lk",
    val address: String = "No. 45, Galle Road, Colombo 03, Sri Lanka",
    val businessRegNumber: String = "PV-129482/2022",
    val taxVatNumber: String = "104829104-7000",
    val currencyCode: String = "LKR",
    val currencySymbol: String = "Rs.",
    val defaultVatRate: Double = 18.0, // Sri Lanka standard VAT rate 18%
    val defaultSsclRate: Double = 2.5, // Sri Lanka SSCL rate 2.5%
    val isVatRegistered: Boolean = true,
    val invoicePrefix: String = "INV-",
    val invoiceStartNumber: Int = 1001,
    val defaultPaymentTerms: String = "Net 15 Days",
    val bankName: String = "Commercial Bank of Ceylon",
    val bankBranch: String = "Kollupitiya Branch",
    val accountName: String = "TVK Enterprises (Pvt) Ltd",
    val accountNumber: String = "1000 2938 4910",
    val invoiceNotes: String = "Thank you for your valued business. All payments should be made to the designated bank account.",
    val invoiceTerms: String = "1. Goods sold are subject to manufacturer warranty.\n2. Interest of 2% p.m. will be charged on overdue payments.",
    val createdAt: Long = System.currentTimeMillis()
)
