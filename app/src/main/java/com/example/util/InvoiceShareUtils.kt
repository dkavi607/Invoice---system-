package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.InitialData
import com.example.data.model.BusinessProfile
import com.example.data.model.Invoice
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object InvoiceShareUtils {

    fun generateShareText(invoice: Invoice, profile: BusinessProfile): String {
        val items = InitialData.deserializeItems(invoice.itemsJson)
        val sb = StringBuilder()
        sb.append("🧾 *INVOICE FROM ${profile.businessName.uppercase()}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("📋 *Invoice No:* ${invoice.invoiceNumber}\n")
        sb.append("📅 *Date:* ${invoice.getFormattedIssueDate()}\n")
        sb.append("⏰ *Due Date:* ${invoice.getFormattedDueDate()}\n")
        sb.append("👤 *Customer:* ${invoice.customerName}\n\n")

        sb.append("📦 *ITEMS:*\n")
        items.forEachIndexed { i, item ->
            val lineTotal = if (item.totalAmount > 0) item.totalAmount else item.calculateLineTotal()
            sb.append("${i + 1}. ${item.itemName} (${item.quantity} ${item.unit}) - ${CurrencyUtils.formatLkr(lineTotal)}\n")
        }
        sb.append("\n")

        sb.append("💵 *Grand Total:* ${CurrencyUtils.formatLkr(invoice.grandTotal)}\n")
        sb.append("💳 *Amount Paid:* ${CurrencyUtils.formatLkr(invoice.amountPaid)}\n")
        sb.append("⚠️ *Balance Due:* ${CurrencyUtils.formatLkr(invoice.balanceDue)}\n")
        sb.append("📌 *Status:* ${invoice.status.name}\n\n")

        sb.append("🏦 *BANK PAYMENT DETAILS:*\n")
        sb.append("Bank: ${profile.bankName}\n")
        sb.append("Branch: ${profile.bankBranch}\n")
        sb.append("Account Name: ${profile.accountName}\n")
        sb.append("Account No: ${profile.accountNumber}\n\n")

        sb.append("Thank you for your business!\n")
        sb.append("${profile.phone} | ${profile.email}")
        return sb.toString()
    }

    fun generatePaymentReminderMessage(invoice: Invoice, profile: BusinessProfile): String {
        return "Dear ${invoice.customerName},\n\n" +
                "This is a friendly payment reminder from *${profile.businessName}* regarding Invoice *${invoice.invoiceNumber}* for the outstanding balance of *${CurrencyUtils.formatLkr(invoice.balanceDue)}* which was due on *${invoice.getFormattedDueDate()}*.\n\n" +
                "Kindly transfer the balance to our account:\n" +
                "• Bank: ${profile.bankName} (${profile.bankBranch})\n" +
                "• Account: ${profile.accountNumber} (${profile.accountName})\n\n" +
                "Please notify us once payment is initiated. Thank you!\n" +
                "${profile.phone} | ${profile.email}"
    }

    fun shareViaText(context: Context, text: String, title: String = "Share Invoice") {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    }

    fun sharePdfFile(context: Context, pdfFile: File, invoiceNumber: String) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, pdfFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Invoice $invoiceNumber")
                putExtra(Intent.EXTRA_TEXT, "Please find attached invoice $invoiceNumber.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Invoice PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not share PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun printInvoicePdf(context: Context, pdfFile: File, jobName: String = "TVK Invoice Print") {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                Toast.makeText(context, "Printing service unavailable on this device", Toast.LENGTH_SHORT).show()
                return
            }

            val printAdapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val pdi = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback?.onLayoutFinished(pdi, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    try {
                        val input = FileInputStream(pdfFile)
                        val output = FileOutputStream(destination?.fileDescriptor)
                        val buf = ByteArray(1024)
                        var bytesRead: Int
                        while (input.read(buf).also { bytesRead = it } > 0) {
                            output.write(buf, 0, bytesRead)
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                        input.close()
                        output.close()
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    }
                }
            }

            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        } catch (e: Exception) {
            Toast.makeText(context, "Print error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
