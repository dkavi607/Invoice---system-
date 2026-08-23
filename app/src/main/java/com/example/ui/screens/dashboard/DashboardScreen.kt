package com.example.ui.screens.dashboard

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Invoice
import com.example.ui.components.KpiCard
import com.example.ui.components.QuickActionButton
import com.example.ui.components.SalesBarChart
import com.example.ui.components.StatusBadge
import com.example.ui.components.TvkHeader
import com.example.ui.theme.BrandBlueAccent
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyDark
import com.example.ui.theme.BrandNavyMedium
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.StatusOverdueBg
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPaidGreen
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingOrange
import com.example.ui.viewmodel.ChartPeriod
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.DashboardViewModel
import com.example.util.CurrencyUtils
import com.example.util.InvoiceShareUtils
import java.util.Calendar

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onCreateInvoiceClick: () -> Unit,
    onAddCustomerClick: () -> Unit,
    onAddProductClick: () -> Unit,
    onAddPaymentClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onViewAllInvoicesClick: () -> Unit,
    onInvoiceClick: (Long) -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile by dashboardViewModel.businessProfile.collectAsState()
    val summary by dashboardViewModel.dashboardState.collectAsState()
    val selectedPeriod by dashboardViewModel.selectedPeriod.collectAsState()

    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        currentHour < 12 -> "Good Morning 👋"
        currentHour < 17 -> "Good Afternoon ☀️"
        else -> "Good Evening 🌙"
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Slate50)
            .verticalScroll(scrollState)
    ) {
        // 1. App Header
        TvkHeader(
            businessName = profile?.businessName ?: "TVK Enterprises",
            tagline = profile?.tagline ?: "Create. Manage. Get Paid.",
            onNotificationClick = onNotificationClick,
            onProfileClick = onProfileClick
        )

        // 2. Greeting & Subtitle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = greeting,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = "Here's your business overview.",
                fontSize = 14.sp,
                color = Slate500,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // 3. Dashboard KPI Cards (Horizontally scrollable)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Total Sales
            KpiCard(
                title = "Total Sales",
                amount = summary.totalSales,
                subtitle = "${summary.invoiceCount} invoices generated",
                icon = Icons.Default.MonetizationOn,
                gradientColors = listOf(BrandBluePrimary, BrandNavyMedium),
                onClick = onViewAllInvoicesClick,
                modifier = Modifier.testTag("kpi_total_sales")
            )

            // Card 2: Paid
            KpiCard(
                title = "Paid",
                amount = summary.totalPaid,
                subtitle = "Collected revenue",
                icon = Icons.Default.CheckCircle,
                gradientColors = listOf(Color(0xFF059669), Color(0xFF10B981)),
                onClick = onViewAllInvoicesClick,
                modifier = Modifier.testTag("kpi_total_paid")
            )

            // Card 3: Pending
            KpiCard(
                title = "Pending",
                amount = summary.totalPending,
                subtitle = "Awaiting settlement",
                icon = Icons.Default.PendingActions,
                gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
                onClick = onViewAllInvoicesClick,
                modifier = Modifier.testTag("kpi_total_pending")
            )

            // Card 4: Overdue
            KpiCard(
                title = "Overdue",
                amount = summary.totalOverdue,
                subtitle = "Requires follow-up",
                icon = Icons.Default.ErrorOutline,
                gradientColors = listOf(Color(0xFFDC2626), Color(0xFFEF4444)),
                onClick = onViewAllInvoicesClick,
                modifier = Modifier.testTag("kpi_total_overdue")
            )

            // Card 5: Net Profit
            KpiCard(
                title = "Net Profit",
                amount = summary.netProfit,
                subtitle = "After Rs. ${CurrencyUtils.formatLkr(summary.totalExpenses, false)} exp.",
                icon = Icons.Default.AccountBalanceWallet,
                gradientColors = listOf(BrandNavyDark, Color(0xFF334155)),
                onClick = onViewAllInvoicesClick,
                modifier = Modifier.testTag("kpi_net_profit")
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Quick Actions
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Quick Actions",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionButton(
                        label = "Create\nInvoice",
                        icon = Icons.Default.PostAdd,
                        backgroundColor = BrandBlueLight,
                        iconColor = BrandBluePrimary,
                        onClick = onCreateInvoiceClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_create_invoice")
                    )

                    QuickActionButton(
                        label = "Add\nCustomer",
                        icon = Icons.Default.PersonAdd,
                        backgroundColor = Color(0xFFF0FDF4),
                        iconColor = Color(0xFF16A34A),
                        onClick = onAddCustomerClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_customer")
                    )

                    QuickActionButton(
                        label = "Add\nProduct",
                        icon = Icons.Default.Inventory,
                        backgroundColor = Color(0xFFFAF5FF),
                        iconColor = Color(0xFF9333EA),
                        onClick = onAddProductClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_product")
                    )

                    QuickActionButton(
                        label = "Add\nPayment",
                        icon = Icons.Default.Payment,
                        backgroundColor = Color(0xFFFFFBEB),
                        iconColor = Color(0xFFD97706),
                        onClick = onAddPaymentClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_payment")
                    )

                    QuickActionButton(
                        label = "Add\nExpense",
                        icon = Icons.Default.ReceiptLong,
                        backgroundColor = Color(0xFFFFF1F2),
                        iconColor = Color(0xFFE11D48),
                        onClick = onAddExpenseClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_expense")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Overdue Reminder Alert Banner (if any overdue invoices)
        AnimatedVisibility(visible = summary.overdueInvoices.isNotEmpty()) {
            val firstOverdue = summary.overdueInvoices.firstOrNull()
            if (firstOverdue != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusOverdueBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(StatusOverdueRed.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = StatusOverdueRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Overdue Invoice: ${firstOverdue.invoiceNumber}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusOverdueRed
                            )
                            Text(
                                text = "${firstOverdue.customerName} owes ${CurrencyUtils.formatLkr(firstOverdue.balanceDue)}",
                                fontSize = 12.sp,
                                color = Slate700
                            )
                        }

                        Button(
                            onClick = {
                                profile?.let { prof ->
                                    val msg = InvoiceShareUtils.generatePaymentReminderMessage(firstOverdue, prof)
                                    InvoiceShareUtils.shareViaText(context, msg, "Send Payment Reminder")
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusOverdueRed),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp), tint = PureWhite)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remind", fontSize = 11.sp, color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 6. Sales Overview Analytics Chart
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sales Overview",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        Text(
                            text = "Revenue vs Expenses Analytics",
                            fontSize = 12.sp,
                            color = Slate500
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filter tabs: Today, 7 Days, 30 Days, 3 Months, This Year
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChartPeriod.values().forEach { period ->
                        val isSelected = selectedPeriod == period
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) BrandBluePrimary else Slate100,
                            modifier = Modifier
                                .clickable { dashboardViewModel.setPeriod(period) }
                        ) {
                            Text(
                                text = period.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PureWhite else Slate700,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                SalesBarChart(data = summary.chartData)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 7. Recent Invoices Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Invoices",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                TextButton(onClick = onViewAllInvoicesClick) {
                    Text("View All", color = BrandBluePrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (summary.recentInvoices.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No invoices yet. Click 'Create Invoice' to begin.",
                        fontSize = 13.sp,
                        color = Slate500,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                summary.recentInvoices.forEach { invoice ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onInvoiceClick(invoice.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrandNavyDark.copy(alpha = 0.06f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = BrandNavyMedium,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = invoice.invoiceNumber,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Slate900
                                    )
                                    Text(
                                        text = invoice.customerName,
                                        fontSize = 12.sp,
                                        color = Slate600,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = invoice.getFormattedIssueDate(),
                                        fontSize = 10.sp,
                                        color = Slate400
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyUtils.formatLkr(invoice.grandTotal),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavyDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusBadge(status = invoice.status)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
