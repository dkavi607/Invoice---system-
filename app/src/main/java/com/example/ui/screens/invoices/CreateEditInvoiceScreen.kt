package com.example.ui.screens.invoices

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.InitialData
import com.example.data.model.Customer
import com.example.data.model.Invoice
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceStatus
import com.example.data.model.Product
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
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusPaidGreen
import com.example.ui.viewmodel.CustomerViewModel
import com.example.ui.viewmodel.InvoiceViewModel
import com.example.util.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditInvoiceScreen(
    invoiceId: Long?,
    invoiceViewModel: InvoiceViewModel,
    customerViewModel: CustomerViewModel,
    onNavigateBack: () -> Unit,
    onSavedSuccessfully: (Long) -> Unit
) {
    val customers by invoiceViewModel.customers.collectAsState()
    val products by invoiceViewModel.products.collectAsState()
    val profile by invoiceViewModel.businessProfile.collectAsState()
    val isEdit = invoiceId != null && invoiceId > 0

    var invoiceNumber by remember { mutableStateOf("") }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var customerDropdownOpen by remember { mutableStateOf(false) }
    var showNewCustomerDialog by remember { mutableStateOf(false) }

    var issueDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var dueDateMillis by remember { mutableStateOf(System.currentTimeMillis() + 14L * 24 * 60 * 60 * 1000) }
    var paymentTerms by remember { mutableStateOf("Net 14") }
    var poNumber by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(profile?.invoiceTerms ?: "Thank you for your business. Please deposit within the due date.") }

    val itemsList = remember { mutableStateListOf<InvoiceItem>() }

    var discountPercent by remember { mutableStateOf("0") }
    var discountFixed by remember { mutableStateOf("0") }
    var applySscl by remember { mutableStateOf(true) }
    var applyVat by remember { mutableStateOf(true) }
    var shippingFeeStr by remember { mutableStateOf("0") }

    var showAddItemDialog by remember { mutableStateOf(false) }
    var itemToEditIndex by remember { mutableStateOf<Int?>(null) }

    // Initialize invoice data if edit or new
    LaunchedEffect(invoiceId) {
        if (isEdit) {
            invoiceViewModel.loadInvoiceForDetails(invoiceId!!)
        } else {
            invoiceNumber = invoiceViewModel.getNextInvoiceNumber()
        }
    }

    val selectedInvFromVm by invoiceViewModel.selectedInvoice.collectAsState()
    LaunchedEffect(selectedInvFromVm) {
        if (isEdit && selectedInvFromVm != null && selectedInvFromVm!!.id == invoiceId) {
            val inv = selectedInvFromVm!!
            invoiceNumber = inv.invoiceNumber
            selectedCustomer = customers.find { it.id == inv.customerId } ?: Customer(
                id = inv.customerId,
                name = inv.customerName,
                address = inv.customerAddress,
                phone = inv.customerPhone,
                email = inv.customerEmail,
                vatNumber = inv.customerVatNumber
            )
            issueDateMillis = inv.issueDate
            dueDateMillis = inv.dueDate
            paymentTerms = inv.paymentTerms
            poNumber = inv.poNumber
            notes = inv.notes
            applySscl = inv.ssclRatePercent > 0
            applyVat = inv.vatRatePercent > 0
            discountFixed = inv.discountAmount.toString()
            shippingFeeStr = inv.shippingHandlingFee.toString()

            itemsList.clear()
            itemsList.addAll(InitialData.deserializeItems(inv.itemsJson))
        }
    }

    // Calculations
    val subtotal = itemsList.sumOf { if (it.totalAmount > 0) it.totalAmount else it.calculateLineTotal() }
    val discValue = discountFixed.toDoubleOrNull() ?: 0.0
    val shipping = shippingFeeStr.toDoubleOrNull() ?: 0.0
    val taxCalc = CurrencyUtils.calculateInvoiceTaxes(
        subtotal = subtotal,
        discount = discValue,
        applySscl = applySscl,
        applyVat = applyVat
    )
    val grandTotal = taxCalc.grandTotal + shipping

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Invoice" else "Create Invoice", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Slate50,
                    titleContentColor = Slate900
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Slate50)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Section 1: Customer Selection
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Customer Details *", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        TextButton(onClick = { showNewCustomerDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Customer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Customer Selector Box
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCustomer?.let { "${it.name} ${if (it.companyName.isNotBlank()) "(${it.companyName})" else ""}" } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Customer") },
                            placeholder = { Text("Tap to select customer") },
                            trailingIcon = {
                                IconButton(onClick = { customerDropdownOpen = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = PureWhite, unfocusedContainerColor = PureWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { customerDropdownOpen = true }
                                .testTag("select_customer_field")
                        )

                        DropdownMenu(
                            expanded = customerDropdownOpen,
                            onDismissRequest = { customerDropdownOpen = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            customers.forEach { customer ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            if (customer.companyName.isNotBlank()) {
                                                Text(customer.companyName, fontSize = 11.sp, color = Slate500)
                                            }
                                        }
                                    },
                                    onClick = {
                                        selectedCustomer = customer
                                        customerDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }

                    selectedCustomer?.let { cust ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = BrandNavyDark.copy(alpha = 0.04f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Address: ${cust.address}", fontSize = 11.sp, color = Slate700)
                                Text("Phone: ${cust.phone} | Email: ${cust.email}", fontSize = 11.sp, color = Slate700)
                                if (cust.vatNumber.isNotBlank()) {
                                    Text("VAT Number: ${cust.vatNumber}", fontSize = 11.sp, color = BrandBluePrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 2: Invoice Metadata
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Invoice Info", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = invoiceNumber,
                            onValueChange = { invoiceNumber = it },
                            label = { Text("Invoice #") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = poNumber,
                            onValueChange = { poNumber = it },
                            label = { Text("P.O. Number") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = dateFormat.format(Date(issueDateMillis)),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Issue Date") },
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Slate500) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = dateFormat.format(Date(dueDateMillis)),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Due Date") },
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Slate500) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Payment Terms Chips
                    Text("Payment Terms:", fontSize = 12.sp, color = Slate600, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Due on Receipt", "Net 7", "Net 14", "Net 30").forEach { term ->
                            FilterChip(
                                selected = paymentTerms == term,
                                onClick = {
                                    paymentTerms = term
                                    val days = when (term) {
                                        "Due on Receipt" -> 0
                                        "Net 7" -> 7
                                        "Net 14" -> 14
                                        "Net 30" -> 30
                                        else -> 14
                                    }
                                    dueDateMillis = issueDateMillis + (days.toLong() * 24 * 60 * 60 * 1000)
                                },
                                label = { Text(term, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 3: Line Items
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Invoice Items (${itemsList.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                        Button(
                            onClick = {
                                itemToEditIndex = null
                                showAddItemDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                            modifier = Modifier.testTag("add_item_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Item", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (itemsList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No items added yet. Click '+ Add Item'", color = Slate400, fontSize = 13.sp)
                        }
                    } else {
                        itemsList.forEachIndexed { index, item ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Slate50,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.itemName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                        Text(
                                            "${item.quantity} ${item.unit} × ${CurrencyUtils.formatLkr(item.unitPrice)}",
                                            fontSize = 11.sp,
                                            color = Slate600
                                        )
                                        if (item.discountPercent > 0) {
                                            Text("Discount: ${item.discountPercent}%", fontSize = 10.sp, color = StatusPaidGreen)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val lineTotal = if (item.totalAmount > 0) item.totalAmount else item.calculateLineTotal()
                                        Text(
                                            CurrencyUtils.formatLkr(lineTotal),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = BrandNavyDark
                                        )
                                        IconButton(onClick = {
                                            itemsList.removeAt(index)
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = StatusOverdueRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 4: Taxes, Discounts & Totals
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Taxes & Charges (Sri Lanka)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Global Discount Input
                    OutlinedTextField(
                        value = discountFixed,
                        onValueChange = { discountFixed = it },
                        label = { Text("Discount (LKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // SSCL 2.5% Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("SSCL (Social Security Levy - 2.5%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Slate800)
                            Text("Standard Sri Lankan statutory charge", fontSize = 10.sp, color = Slate500)
                        }
                        Switch(
                            checked = applySscl,
                            onCheckedChange = { applySscl = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BrandBluePrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // VAT 18% Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("VAT (Value Added Tax - 18%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Slate800)
                            Text("Inland Revenue Department standard VAT rate", fontSize = 10.sp, color = Slate500)
                        }
                        Switch(
                            checked = applyVat,
                            onCheckedChange = { applyVat = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BrandBluePrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Shipping fee
                    OutlinedTextField(
                        value = shippingFeeStr,
                        onValueChange = { shippingFeeStr = it },
                        label = { Text("Delivery / Transport Fee (LKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Grand Totals Breakdown Box
                    Surface(
                        color = BrandNavyDark,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subtotal:", color = Slate300, fontSize = 12.sp)
                                Text(CurrencyUtils.formatLkr(subtotal), color = PureWhite, fontSize = 12.sp)
                            }
                            if (discValue > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Discount:", color = Slate300, fontSize = 12.sp)
                                    Text("- ${CurrencyUtils.formatLkr(discValue)}", color = Color(0xFF86EFAC), fontSize = 12.sp)
                                }
                            }
                            if (taxCalc.ssclAmount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("SSCL (2.5%):", color = Slate300, fontSize = 12.sp)
                                    Text(CurrencyUtils.formatLkr(taxCalc.ssclAmount), color = PureWhite, fontSize = 12.sp)
                                }
                            }
                            if (taxCalc.vatAmount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("VAT (18%):", color = Slate300, fontSize = 12.sp)
                                    Text(CurrencyUtils.formatLkr(taxCalc.vatAmount), color = PureWhite, fontSize = 12.sp)
                                }
                            }
                            if (shipping > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Delivery:", color = Slate300, fontSize = 12.sp)
                                    Text(CurrencyUtils.formatLkr(shipping), color = PureWhite, fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(PureWhite.copy(alpha = 0.2f))
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Grand Total (LKR):", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(CurrencyUtils.formatLkr(grandTotal), color = BrandBlueLight, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 5: Notes & Terms
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Notes & Payment Instructions", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("Bank deposit info, warranties, etc.") },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Buttons
            Button(
                onClick = {
                    if (selectedCustomer == null) {
                        return@Button
                    }
                    val invoice = Invoice(
                        id = if (isEdit) invoiceId ?: 0L else 0L,
                        invoiceNumber = invoiceNumber.trim(),
                        customerId = selectedCustomer!!.id,
                        customerName = selectedCustomer!!.name,
                        customerEmail = selectedCustomer!!.email,
                        customerPhone = selectedCustomer!!.phone,
                        customerAddress = selectedCustomer!!.address,
                        customerVatNumber = selectedCustomer!!.vatNumber,
                        issueDate = issueDateMillis,
                        dueDate = dueDateMillis,
                        paymentTerms = paymentTerms,
                        poNumber = poNumber.trim(),
                        itemsJson = InitialData.serializeItems(itemsList),
                        subtotal = subtotal,
                        discountAmount = discValue,
                        ssclRatePercent = if (applySscl) 2.5 else 0.0,
                        ssclAmount = taxCalc.ssclAmount,
                        vatRatePercent = if (applyVat) 18.0 else 0.0,
                        vatAmount = taxCalc.vatAmount,
                        shippingHandlingFee = shipping,
                        grandTotal = grandTotal,
                        amountPaid = if (isEdit) selectedInvFromVm?.amountPaid ?: 0.0 else 0.0,
                        balanceDue = grandTotal - (if (isEdit) selectedInvFromVm?.amountPaid ?: 0.0 else 0.0),
                        status = if (isEdit) selectedInvFromVm?.status ?: InvoiceStatus.PENDING else InvoiceStatus.PENDING,
                        notes = notes.trim()
                    )
                    invoiceViewModel.saveNewOrUpdatedInvoice(invoice, itemsList, isEdit) { id ->
                        onSavedSuccessfully(id)
                    }
                },
                enabled = selectedCustomer != null && itemsList.isNotEmpty() && invoiceNumber.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_invoice_button")
            ) {
                Text(if (isEdit) "Update Invoice" else "Save & Issue Invoice", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PureWhite)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Add / Select Item Dialog
    if (showAddItemDialog) {
        AddItemModalDialog(
            products = products,
            onDismiss = { showAddItemDialog = false },
            onItemAdded = { newItem ->
                itemsList.add(newItem)
                showAddItemDialog = false
            }
        )
    }

    // Quick New Customer Dialog
    if (showNewCustomerDialog) {
        QuickAddCustomerModalDialog(
            onDismiss = { showNewCustomerDialog = false },
            onCustomerCreated = { newCust ->
                customerViewModel.saveCustomer(newCust) {
                    selectedCustomer = newCust
                    showNewCustomerDialog = false
                }
            }
        )
    }
}

@Composable
fun AddItemModalDialog(
    products: List<Product>,
    onDismiss: () -> Unit,
    onItemAdded: (InvoiceItem) -> Unit
) {
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var itemName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantityStr by remember { mutableStateOf("1") }
    var unitPriceStr by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Unit") }
    var discountPercentStr by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Item to Invoice", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (products.isNotEmpty()) {
                    Text("Select from Inventory (Optional):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
                    Spacer(modifier = Modifier.height(4.dp))
                    var productDropOpen by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedProduct?.name ?: "Custom Item",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { productDropOpen = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { productDropOpen = true }
                        )

                        DropdownMenu(
                            expanded = productDropOpen,
                            onDismissRequest = { productDropOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("✏️ Custom Item") },
                                onClick = {
                                    selectedProduct = null
                                    productDropOpen = false
                                }
                            )
                            products.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text("${prod.name} (${CurrencyUtils.formatLkr(prod.sellingPrice)})") },
                                    onClick = {
                                        selectedProduct = prod
                                        itemName = prod.name
                                        description = prod.description
                                        unitPriceStr = prod.sellingPrice.toString()
                                        unit = prod.unit
                                        productDropOpen = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Item Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Specs") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = { quantityStr = it },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = unitPriceStr,
                        onValueChange = { unitPriceStr = it },
                        label = { Text("Rate (LKR) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.5f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = discountPercentStr,
                        onValueChange = { discountPercentStr = it },
                        label = { Text("Disc %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityStr.toDoubleOrNull() ?: 1.0
                    val rate = unitPriceStr.toDoubleOrNull() ?: 0.0
                    val disc = discountPercentStr.toDoubleOrNull() ?: 0.0
                    val item = InvoiceItem(
                        productId = selectedProduct?.id,
                        itemName = itemName.trim().ifBlank { "Item" },
                        description = description.trim(),
                        quantity = qty,
                        unitPrice = rate,
                        unit = unit.trim().ifBlank { "Unit" },
                        discountPercent = disc,
                        totalAmount = (qty * rate) * (1 - (disc / 100.0))
                    )
                    onItemAdded(item)
                },
                enabled = itemName.isNotBlank() && (unitPriceStr.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun QuickAddCustomerModalDialog(
    onDismiss: () -> Unit,
    onCustomerCreated: (Customer) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var vatNumber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Customer", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Customer / Contact Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Company Name (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (+94)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address / City") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = vatNumber,
                    onValueChange = { vatNumber = it },
                    label = { Text("Tax / VAT Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val customer = Customer(
                        name = name.trim(),
                        companyName = company.trim(),
                        phone = phone.trim(),
                        email = email.trim(),
                        address = address.trim(),
                        vatNumber = vatNumber.trim()
                    )
                    onCustomerCreated(customer)
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save Customer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
