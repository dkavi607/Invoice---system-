package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.local.InitialData
import com.example.data.model.BusinessProfile
import com.example.data.model.Invoice
import java.io.File
import java.io.FileOutputStream

object PdfInvoiceGenerator {

    fun generateInvoicePdf(
        context: Context,
        invoice: Invoice,
        profile: BusinessProfile
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 (595 x 842 pt)
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }
        val items = InitialData.deserializeItems(invoice.itemsJson)

        // 1. Header Banner (Deep Navy)
        paint.color = Color.parseColor("#0B192C")
        canvas.drawRect(0f, 0f, 595f, 90f, paint)

        // Business Name in Header
        paint.color = Color.WHITE
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(profile.businessName, 30f, 40f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("${profile.address} | ${profile.phone}", 30f, 60f, paint)
        canvas.drawText("Tax/VAT: ${profile.taxVatNumber} | Reg: ${profile.businessRegNumber}", 30f, 75f, paint)

        // "INVOICE" Title right side
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.parseColor("#38BDF8") // Vibrant light blue
        canvas.drawText("INVOICE", 440f, 45f, paint)

        paint.textSize = 10f
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(invoice.invoiceNumber, 440f, 65f, paint)

        // 2. Meta Info Section (Invoice Date, Due Date, Status)
        var y = 120f
        paint.color = Color.parseColor("#0F172A")

        // Bill To Box
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("BILLED TO:", 30f, y, paint)

        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.parseColor("#2563EB")
        canvas.drawText(invoice.customerName, 30f, y + 16f, paint)

        paint.textSize = 10f
        paint.color = Color.parseColor("#475569")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var custY = y + 30f
        if (invoice.customerAddress.isNotBlank()) {
            canvas.drawText(invoice.customerAddress, 30f, custY, paint)
            custY += 14f
        }
        if (invoice.customerPhone.isNotBlank() || invoice.customerEmail.isNotBlank()) {
            canvas.drawText("${invoice.customerPhone}  ${invoice.customerEmail}", 30f, custY, paint)
            custY += 14f
        }
        if (invoice.customerVatNumber.isNotBlank()) {
            canvas.drawText("VAT: ${invoice.customerVatNumber}", 30f, custY, paint)
            custY += 14f
        }

        // Invoice Dates on Right
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.parseColor("#475569")
        canvas.drawText("Date: ${invoice.getFormattedIssueDate()}", 380f, y, paint)
        canvas.drawText("Due Date: ${invoice.getFormattedDueDate()}", 380f, y + 16f, paint)
        canvas.drawText("Terms: ${invoice.paymentTerms}", 380f, y + 32f, paint)
        if (invoice.poNumber.isNotBlank()) {
            canvas.drawText("P.O. #: ${invoice.poNumber}", 380f, y + 48f, paint)
        }

        // Status Badge
        paint.color = when (invoice.status.name) {
            "PAID" -> Color.parseColor("#10B981")
            "PENDING" -> Color.parseColor("#F59E0B")
            "OVERDUE" -> Color.parseColor("#EF4444")
            else -> Color.parseColor("#64748B")
        }
        canvas.drawRoundRect(380f, y + 60f, 480f, y + 80f, 6f, 6f, paint)
        paint.color = Color.WHITE
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(invoice.status.name, 400f, y + 74f, paint)

        // 3. Line Items Table Header
        val tableTop = maxOf(custY + 20f, y + 100f)
        paint.color = Color.parseColor("#1E3E62")
        canvas.drawRect(30f, tableTop, 565f, tableTop + 24f, paint)

        paint.color = Color.WHITE
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("#", 38f, tableTop + 16f, paint)
        canvas.drawText("Item / Description", 60f, tableTop + 16f, paint)
        canvas.drawText("Qty", 320f, tableTop + 16f, paint)
        canvas.drawText("Rate (LKR)", 370f, tableTop + 16f, paint)
        canvas.drawText("Total (LKR)", 480f, tableTop + 16f, paint)

        // 4. Line Items Rows
        var rowY = tableTop + 40f
        paint.color = Color.parseColor("#0F172A")

        items.forEachIndexed { index, item ->
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            paint.color = Color.parseColor("#334155")
            canvas.drawText("${index + 1}", 38f, rowY, paint)

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = Color.parseColor("#0F172A")
            canvas.drawText(item.itemName, 60f, rowY, paint)

            if (item.description.isNotBlank()) {
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9f
                paint.color = Color.parseColor("#64748B")
                canvas.drawText(item.description, 60f, rowY + 12f, paint)
            }

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            paint.color = Color.parseColor("#334155")
            canvas.drawText("${item.quantity} ${item.unit}", 320f, rowY, paint)
            canvas.drawText(CurrencyUtils.formatLkr(item.unitPrice, false), 370f, rowY, paint)
            val lineTotal = if (item.totalAmount > 0) item.totalAmount else item.calculateLineTotal()
            canvas.drawText(CurrencyUtils.formatLkr(lineTotal, false), 480f, rowY, paint)

            // Row separator line
            paint.color = Color.parseColor("#E2E8F0")
            val nextOffset = if (item.description.isNotBlank()) 26f else 20f
            canvas.drawLine(30f, rowY + nextOffset - 6f, 565f, rowY + nextOffset - 6f, paint)

            rowY += nextOffset
        }

        // 5. Totals & Tax Summary Box
        val totalsY = rowY + 20f
        paint.color = Color.parseColor("#F8FAFC")
        canvas.drawRoundRect(330f, totalsY, 565f, totalsY + 140f, 8f, 8f, paint)
        paint.color = Color.parseColor("#E2E8F0")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRoundRect(330f, totalsY, 565f, totalsY + 140f, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        paint.textSize = 10f
        paint.color = Color.parseColor("#475569")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        var tY = totalsY + 20f
        canvas.drawText("Subtotal:", 345f, tY, paint)
        canvas.drawText(CurrencyUtils.formatLkr(invoice.subtotal), 445f, tY, paint)

        if (invoice.discountAmount > 0) {
            tY += 16f
            canvas.drawText("Discount:", 345f, tY, paint)
            canvas.drawText("- ${CurrencyUtils.formatLkr(invoice.discountAmount)}", 445f, tY, paint)
        }

        if (invoice.ssclAmount > 0) {
            tY += 16f
            canvas.drawText("SSCL (2.5%):", 345f, tY, paint)
            canvas.drawText(CurrencyUtils.formatLkr(invoice.ssclAmount), 445f, tY, paint)
        }

        if (invoice.vatAmount > 0) {
            tY += 16f
            canvas.drawText("VAT (${invoice.vatRatePercent.toInt()}%):", 345f, tY, paint)
            canvas.drawText(CurrencyUtils.formatLkr(invoice.vatAmount), 445f, tY, paint)
        }

        // Grand Total Line
        tY += 22f
        paint.color = Color.parseColor("#2563EB")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText("Grand Total:", 345f, tY, paint)
        canvas.drawText(CurrencyUtils.formatLkr(invoice.grandTotal), 445f, tY, paint)

        // Balance Due
        tY += 20f
        paint.color = if (invoice.balanceDue > 0) Color.parseColor("#EF4444") else Color.parseColor("#10B981")
        canvas.drawText("Balance Due:", 345f, tY, paint)
        canvas.drawText(CurrencyUtils.formatLkr(invoice.balanceDue), 445f, tY, paint)

        // 6. Payment / Bank Info & Notes Section (Left bottom)
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("BANK PAYMENT DETAILS:", 30f, totalsY + 16f, paint)

        paint.color = Color.parseColor("#334155")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 9f
        canvas.drawText("Bank: ${profile.bankName}", 30f, totalsY + 30f, paint)
        canvas.drawText("Branch: ${profile.bankBranch}", 30f, totalsY + 44f, paint)
        canvas.drawText("Account Name: ${profile.accountName}", 30f, totalsY + 58f, paint)
        canvas.drawText("Account No: ${profile.accountNumber}", 30f, totalsY + 72f, paint)

        if (invoice.notes.isNotBlank()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("NOTES:", 30f, totalsY + 92f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            canvas.drawText(invoice.notes.take(80), 30f, totalsY + 106f, paint)
        }

        // 7. Footer & Signature
        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawLine(30f, 780f, 565f, 780f, paint)

        paint.color = Color.parseColor("#64748B")
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Generated via TVK Invoice — ${profile.tagline}", 30f, 800f, paint)
        canvas.drawText("Authorized Signature: _______________________", 340f, 800f, paint)

        document.finishPage(page)

        // Save PDF to cache directory
        return try {
            val pdfDir = File(context.cacheDir, "invoices")
            if (!pdfDir.exists()) pdfDir.mkdirs()
            val pdfFile = File(pdfDir, "${invoice.invoiceNumber}.pdf")
            val out = FileOutputStream(pdfFile)
            document.writeTo(out)
            out.flush()
            out.close()
            document.close()
            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            document.close()
            null
        }
    }
}
