package com.example.ui.screens.invoices

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.InitialData
import com.example.data.model.Invoice
import com.example.data.model.InvoiceStatus
import com.example.data.model.PaymentMethod
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BrandBlueAccent
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyDark
import com.example.ui.theme.BrandNavyMedium
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.StatusOverdueBg
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusPaidGreen
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingOrange
import com.example.ui.viewmodel.InvoiceViewModel
import com.example.util.CurrencyUtils
import com.example.util.InvoiceShareUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDetailScreen(
    invoiceId: Long,
    invoiceViewModel: InvoiceViewModel,
    onNavigateBack: () -> Unit,
    onEditInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val invoice by invoiceViewModel.selectedInvoice.collectAsState()
    val items by invoiceViewModel.currentInvoiceItems.collectAsState()
    val profile by invoiceViewModel.businessProfile.collectAsState()
    val actionMessage by invoiceViewModel.actionMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(invoiceId) {
        invoiceViewModel.loadInvoiceForDetails(invoiceId)
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            invoiceViewModel.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(invoice?.invoiceNumber ?: "Invoice Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { invoiceId.let { onEditInvoice(it) } }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusOverdueRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Slate50,
                    titleContentColor = Slate900
                )
            )
        }
    ) { innerPadding ->
        if (invoice == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading invoice...", color = Slate500)
            }
        } else {
            val inv = invoice!!
            val prof = profile

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Slate50)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Action Command Center
                Surface(
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Action 1: Download / View PDF
                        DetailActionButton(
                            icon = Icons.Default.PictureAsPdf,
                            label = "PDF",
                            onClick = {
                                prof?.let { p ->
                                    invoiceViewModel.generatePdf(context, inv, p)
                                    val pdf = com.example.util.PdfInvoiceGenerator.generateInvoicePdf(context, inv, p)
                                    if (pdf != null) {
                                        InvoiceShareUtils.sharePdfFile(context, pdf, inv.invoiceNumber)
                                    }
                                }
                            }
                        )

                        // Action 2: Print
                        DetailActionButton(
                            icon = Icons.Default.Print,
                            label = "Print",
                            onClick = {
                                prof?.let { p ->
                                    val pdf = com.example.util.PdfInvoiceGenerator.generateInvoicePdf(context, inv, p)
                                    if (pdf != null) {
                                        InvoiceShareUtils.printInvoicePdf(context, pdf, "Invoice_${inv.invoiceNumber}")
                                    }
                                }
                            }
                        )

                        // Action 3: Share (Text / WhatsApp)
                        DetailActionButton(
                            icon = Icons.Default.Share,
                            label = "Share",
                            onClick = {
                                prof?.let { p ->
                                    val text = InvoiceShareUtils.generateShareText(inv, p)
                                    InvoiceShareUtils.shareViaText(context, text, "Share Invoice ${inv.invoiceNumber}")
                                }
                            }
                        )

                        // Action 4: Payment
                        DetailActionButton(
                            icon = Icons.Default.Payment,
                            label = "Record Pay",
                            onClick = { showPaymentDialog = true }
                        )

                        // Action 5: Duplicate
                        DetailActionButton(
                            icon = Icons.Default.ContentCopy,
                            label = "Duplicate",
                            onClick = {
                                invoiceViewModel.duplicateInvoice(inv.id) { newId ->
                                    if (newId != null) invoiceViewModel.loadInvoiceForDetails(newId)
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Payment Reminder WhatsApp banner if overdue or pending
                if (inv.balanceDue > 0 && inv.status != InvoiceStatus.PAID) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (inv.status == InvoiceStatus.OVERDUE) StatusOverdueBg else StatusPendingBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (inv.status == InvoiceStatus.OVERDUE) "⚠️ Payment is Overdue" else "⏳ Payment Pending",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (inv.status == InvoiceStatus.OVERDUE) StatusOverdueRed else StatusPendingOrange
                                )
                                Text(
                                    text = "Balance: ${CurrencyUtils.formatLkr(inv.balanceDue)} due by ${inv.getFormattedDueDate()}",
                                    fontSize = 11.sp,
                                    color = Slate700
                                )
                            }
                            Button(
                                onClick = {
                                    prof?.let { p ->
                                        val reminder = InvoiceShareUtils.generatePaymentReminderMessage(inv, p)
                                        InvoiceShareUtils.shareViaText(context, reminder, "Send Payment Reminder")
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (inv.status == InvoiceStatus.OVERDUE) StatusOverdueRed else BrandBluePrimary)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remind", fontSize = 11.sp, color = PureWhite)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // 2. Realistic A4 Document Container
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        // Invoice Header Strip
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BrandNavyDark)
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = prof?.businessName ?: "TVK Enterprises",
                                        color = PureWhite,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = prof?.address ?: "Colombo, Sri Lanka",
                                        color = Slate300,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "Phone: ${prof?.phone ?: "+94 11 234 5678"}",
                                        color = Slate300,
                                        fontSize = 11.sp
                                    )
                                    if (prof?.taxVatNumber?.isNotBlank() == true) {
                                        Text(
                                            text = "VAT: ${prof.taxVatNumber}",
                                            color = BrandBlueLight,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "INVOICE",
                                        color = BrandBlueAccent,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = inv.invoiceNumber,
                                        color = PureWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    StatusBadge(status = inv.status)
                                }
                            }
                        }

                        // Meta Information & Bill To
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Customer Info (Bill To)
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text("BILLED TO:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate500)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(inv.customerName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandBluePrimary)
                                    if (inv.customerAddress.isNotBlank()) {
                                        Text(inv.customerAddress, fontSize = 11.sp, color = Slate600)
                                    }
                                    if (inv.customerPhone.isNotBlank()) {
                                        Text("Tel: ${inv.customerPhone}", fontSize = 11.sp, color = Slate600)
                                    }
                                    if (inv.customerVatNumber.isNotBlank()) {
                                        Text("VAT: ${inv.customerVatNumber}", fontSize = 11.sp, color = Slate700, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                // Dates & P.O.
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text("Invoice Date: ${inv.getFormattedIssueDate()}", fontSize = 11.sp, color = Slate600)
                                    Text("Due Date: ${inv.getFormattedDueDate()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate800)
                                    Text("Terms: ${inv.paymentTerms}", fontSize = 11.sp, color = Slate600)
                                    if (inv.poNumber.isNotBlank()) {
                                        Text("P.O. #: ${inv.poNumber}", fontSize = 11.sp, color = Slate600)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Line Items Table
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Slate100,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("ITEM / DESCRIPTION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate700, modifier = Modifier.weight(2f))
                                    Text("QTY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate700, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                                    Text("RATE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate700, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                    Text("AMOUNT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate700, modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
                                }
                            }

                            items.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(2f)) {
                                        Text(item.itemName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900)
                                        if (item.description.isNotBlank()) {
                                            Text(item.description, fontSize = 10.sp, color = Slate500)
                                        }
                                    }
                                    Text("${item.quantity} ${item.unit}", fontSize = 11.sp, color = Slate700, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                                    Text(CurrencyUtils.formatLkr(item.unitPrice, false), fontSize = 11.sp, color = Slate700, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                    val lineTotal = if (item.totalAmount > 0) item.totalAmount else item.calculateLineTotal()
                                    Text(CurrencyUtils.formatLkr(lineTotal, false), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate900, modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
                                }
                                if (index < items.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(0.5.dp)
                                            .background(Slate200)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Totals and Tax Breakdown Box
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Slate50,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    SummaryRow("Subtotal", CurrencyUtils.formatLkr(inv.subtotal))

                                    if (inv.discountAmount > 0) {
                                        SummaryRow("Discount", "- ${CurrencyUtils.formatLkr(inv.discountAmount)}", textColor = StatusPaidGreen)
                                    }
                                    if (inv.ssclAmount > 0) {
                                        SummaryRow("SSCL (2.5%)", CurrencyUtils.formatLkr(inv.ssclAmount))
                                    }
                                    if (inv.vatAmount > 0) {
                                        SummaryRow("VAT (${inv.vatRatePercent.toInt()}%)", CurrencyUtils.formatLkr(inv.vatAmount))
                                    }
                                    if (inv.shippingHandlingFee > 0) {
                                        SummaryRow("Delivery Fee", CurrencyUtils.formatLkr(inv.shippingHandlingFee))
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Slate300))
                                    Spacer(modifier = Modifier.height(6.dp))

                                    SummaryRow("Grand Total (LKR)", CurrencyUtils.formatLkr(inv.grandTotal), isBold = true, fontSize = 15.sp, textColor = BrandNavyDark)
                                    SummaryRow("Amount Paid", CurrencyUtils.formatLkr(inv.amountPaid), textColor = StatusPaidGreen)
                                    SummaryRow(
                                        "Balance Due",
                                        CurrencyUtils.formatLkr(inv.balanceDue),
                                        isBold = true,
                                        fontSize = 14.sp,
                                        textColor = if (inv.balanceDue > 0) StatusOverdueRed else StatusPaidGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Bank Details Box
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandNavyDark.copy(alpha = 0.03f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("BANK PAYMENT DETAILS:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandNavyDark)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Bank: ${prof?.bankName ?: "Commercial Bank"}", fontSize = 11.sp, color = Slate700)
                                    Text("Branch: ${prof?.bankBranch ?: "Colombo Branch"}", fontSize = 11.sp, color = Slate700)
                                    Text("Account Name: ${prof?.accountName ?: "TVK Enterprises"}", fontSize = 11.sp, color = Slate700)
                                    Text("Account Number: ${prof?.accountNumber ?: "8002910482"}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBluePrimary)
                                }
                            }

                            if (inv.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Notes: ${inv.notes}", fontSize = 11.sp, color = Slate500)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Payment Dialog
    if (showPaymentDialog && invoice != null) {
        RecordPaymentModalDialog(
            invoice = invoice!!,
            onDismiss = { showPaymentDialog = false },
            onPaymentRecorded = { amount, method, ref, bank, notes ->
                invoiceViewModel.recordInvoicePayment(
                    invoice = invoice!!,
                    amount = amount,
                    paymentMethod = method,
                    refNo = ref,
                    bank = bank,
                    notes = notes,
                    receivedBy = "Admin",
                    onComplete = { showPaymentDialog = false }
                )
            }
        )
    }

    // Delete confirmation
    if (showDeleteConfirm && invoice != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Invoice") },
            text = { Text("Delete ${invoice!!.invoiceNumber}? This cannot be reversed.") },
            confirmButton = {
                Button(
                    onClick = {
                        invoiceViewModel.deleteInvoice(invoice!!.id) {
                            showDeleteConfirm = false
                            onNavigateBack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusOverdueRed)
                ) {
                    Text("Delete", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    textColor: Color = Slate800
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = fontSize, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, color = Slate600)
        Text(value, fontSize = fontSize, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium, color = textColor)
    }
}

@Composable
fun DetailActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(BrandNavyDark.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = BrandNavyDark, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Slate800)
    }
}

@Composable
fun RecordPaymentModalDialog(
    invoice: Invoice,
    onDismiss: () -> Unit,
    onPaymentRecorded: (Double, PaymentMethod, String, String, String) -> Unit
) {
    var amountStr by remember { mutableStateOf(invoice.balanceDue.toString()) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BANK_TRANSFER) }
    var referenceNo by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "Outstanding Balance: ${CurrencyUtils.formatLkr(invoice.balanceDue)}",
                    fontSize = 12.sp,
                    color = StatusPendingOrange,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (LKR) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Payment Method:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PaymentMethod.values().take(3).forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method.displayName, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = referenceNo,
                    onValueChange = { referenceNo = it },
                    label = { Text("Reference / Cheque #") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Payer Bank Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        onPaymentRecorded(amt, selectedMethod, referenceNo.trim(), bankName.trim(), notes.trim())
                    }
                },
                enabled = (amountStr.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Confirm Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
