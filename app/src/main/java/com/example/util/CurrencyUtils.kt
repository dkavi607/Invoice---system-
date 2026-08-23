package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

data class TaxCalculationResult(
    val subtotal: Double,
    val discount: Double,
    val netAmount: Double,
    val ssclAmount: Double,
    val vatAmount: Double,
    val totalTax: Double,
    val grandTotal: Double
)

object CurrencyUtils {
    private val formatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

    fun formatLkr(amount: Double, includeSymbol: Boolean = true): String {
        val formatted = formatter.format(amount)
        return if (includeSymbol) "Rs. $formatted" else formatted
    }

    fun formatShortLkr(amount: Double): String {
        return when {
            amount >= 1_000_000 -> String.format(Locale.US, "Rs. %.2fM", amount / 1_000_000.0)
            amount >= 1_000 -> String.format(Locale.US, "Rs. %.1fK", amount / 1_000.0)
            else -> formatLkr(amount)
        }
    }

    fun calculateTaxes(
        subtotalAfterDiscount: Double,
        vatRate: Double,
        ssclRate: Double,
        isVatRegistered: Boolean
    ): Triple<Double, Double, Double> {
        val ssclAmount = if (isVatRegistered && ssclRate > 0) {
            subtotalAfterDiscount * (ssclRate / 100.0)
        } else 0.0

        val taxableAmount = subtotalAfterDiscount + ssclAmount
        val vatAmount = if (isVatRegistered && vatRate > 0) {
            taxableAmount * (vatRate / 100.0)
        } else 0.0

        val totalTax = ssclAmount + vatAmount
        return Triple(ssclAmount, vatAmount, totalTax)
    }

    fun calculateInvoiceTaxes(
        subtotal: Double,
        discount: Double,
        applySscl: Boolean = true,
        applyVat: Boolean = true,
        ssclRate: Double = 2.5,
        vatRate: Double = 18.0
    ): TaxCalculationResult {
        val net = (subtotal - discount).coerceAtLeast(0.0)
        val sscl = if (applySscl) net * (ssclRate / 100.0) else 0.0
        val vat = if (applyVat) (net + sscl) * (vatRate / 100.0) else 0.0
        val totalTax = sscl + vat
        val grandTotal = net + totalTax
        return TaxCalculationResult(
            subtotal = subtotal,
            discount = discount,
            netAmount = net,
            ssclAmount = sscl,
            vatAmount = vat,
            totalTax = totalTax,
            grandTotal = grandTotal
        )
    }
}
