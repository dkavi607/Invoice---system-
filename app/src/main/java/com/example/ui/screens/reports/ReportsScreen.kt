package com.example.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TvkHeader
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
import com.example.ui.theme.StatusPendingOrange
import com.example.ui.viewmodel.CustomerAgingItem
import com.example.ui.viewmodel.ProductSalesItem
import com.example.ui.viewmodel.ReportTab
import com.example.ui.viewmodel.ReportsData
import com.example.ui.viewmodel.ReportsViewModel
import com.example.util.CurrencyUtils

@Composable
fun ReportsScreen(
    reportsViewModel: ReportsViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTab by reportsViewModel.selectedTab.collectAsState()
    val data by reportsViewModel.reportsData.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        TvkHeader(
            businessName = "Business Analytics",
            tagline = "P&L, Sri Lanka IRD Tax, and Sales Reports"
        )

        // Tab Navigation
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = PureWhite,
            contentColor = BrandBluePrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                    color = BrandBluePrimary,
                    height = 3.dp
                )
            }
        ) {
            ReportTab.values().forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { reportsViewModel.setSelectedTab(tab) },
                    text = {
                        Text(
                            text = tab.title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == tab) BrandNavyDark else Slate500
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            ReportTab.PROFIT_LOSS -> ProfitLossReportContent(data)
            ReportTab.TAX_VAT -> TaxVatReportContent(data)
            ReportTab.CUSTOMER_AGING -> CustomerAgingReportContent(data)
            ReportTab.TOP_PRODUCTS -> TopProductsReportContent(data)
        }
    }
}

@Composable
fun ProfitLossReportContent(data: ReportsData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Income Statement (P&L)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                Text("Summary of revenue, discounts and operating expenses", fontSize = 11.sp, color = Slate500)

                Spacer(modifier = Modifier.height(16.dp))

                ReportRowItem("Gross Invoiced Sales", CurrencyUtils.formatLkr(data.totalRevenue), isHeader = true)
                ReportRowItem("Less: Customer Discounts", "- ${CurrencyUtils.formatLkr(data.totalDiscounts)}", textColor = StatusOverdueRed)
                ReportRowItem("Net Billed Turnover", CurrencyUtils.formatLkr(data.netRevenue), isBold = true)

                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Slate200))
                Spacer(modifier = Modifier.height(10.dp))

                ReportRowItem("Operating Expenses (Rent, Utilities, Wages)", CurrencyUtils.formatLkr(data.totalExpenses), textColor = StatusOverdueRed)

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandNavyDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Net Operating Profit:", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(CurrencyUtils.formatLkr(data.netProfit), color = if (data.netProfit >= 0) BrandBlueLight else Color(0xFFFECDD3), fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Operating Profit Margin:", color = Slate400, fontSize = 11.sp)
                            Text("${String.format("%.1f", data.profitMarginPercent)}%", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaxVatReportContent(data: ReportsData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Sri Lanka IRD Tax Report", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                        Text("SSCL & VAT Compliance Schedule", fontSize = 11.sp, color = Slate500)
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BrandNavyDark.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = BrandBluePrimary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                ReportRowItem("Total Taxable Turnover", CurrencyUtils.formatLkr(data.totalTaxableSales), isBold = true)
                ReportRowItem("SSCL Collected (2.5% Statutory)", CurrencyUtils.formatLkr(data.totalSsclCollected))
                ReportRowItem("VAT Collected (18% Standard)", CurrencyUtils.formatLkr(data.totalVatCollected))

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFF6FF),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Tax Due (IRD RAMIS):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandNavyDark)
                            Text(CurrencyUtils.formatLkr(data.totalTaxCollected), fontWeight = FontWeight.Black, fontSize = 16.sp, color = BrandBluePrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "💡 Note: Inland Revenue Department (IRD) returns are filed quarterly. Keep your tax invoices with customer TIN/VAT numbers intact.",
                    fontSize = 11.sp,
                    color = Slate600,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun CustomerAgingReportContent(data: ReportsData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Accounts Receivable Aging", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                Text("Total Outstanding: ${CurrencyUtils.formatLkr(data.totalOutstandingAll)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StatusOverdueRed)

                Spacer(modifier = Modifier.height(16.dp))

                if (data.agingList.isEmpty()) {
                    Text("No outstanding debtors at this time! 🎉", color = StatusPaidGreen, fontSize = 13.sp)
                } else {
                    data.agingList.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Slate50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.customerName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                                    Text(CurrencyUtils.formatLkr(item.totalOutstanding), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StatusOverdueRed)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Current: ${CurrencyUtils.formatLkr(item.current0To30)}", fontSize = 10.sp, color = Slate600)
                                    Text("31-60d: ${CurrencyUtils.formatLkr(item.overdue31To60)}", fontSize = 10.sp, color = StatusPendingOrange)
                                    Text("60d+: ${CurrencyUtils.formatLkr(item.overdue60Plus)}", fontSize = 10.sp, color = StatusOverdueRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopProductsReportContent(data: ReportsData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Top Selling Products & Services", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                Text("Ranked by revenue contribution", fontSize = 11.sp, color = Slate500)

                Spacer(modifier = Modifier.height(14.dp))

                if (data.topProducts.isEmpty()) {
                    Text("No sales data available yet.", color = Slate500, fontSize = 13.sp)
                } else {
                    data.topProducts.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (idx == 0) BrandBluePrimary else Slate200),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = if (idx == 0) PureWhite else Slate700,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(item.productName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Slate900)
                                    Text("${item.unitsSold.toInt()} units sold", fontSize = 10.sp, color = Slate500)
                                }
                            }

                            Text(
                                text = CurrencyUtils.formatLkr(item.totalRevenue),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavyDark
                            )
                        }
                        if (idx < data.topProducts.size - 1) {
                            Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(Slate200))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportRowItem(
    label: String,
    value: String,
    isHeader: Boolean = false,
    isBold: Boolean = false,
    textColor: Color = Slate900
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (isHeader) 13.sp else 12.sp,
            fontWeight = if (isHeader || isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) Slate900 else Slate600
        )
        Text(
            text = value,
            fontSize = if (isHeader || isBold) 13.sp else 12.sp,
            fontWeight = if (isHeader || isBold) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}
