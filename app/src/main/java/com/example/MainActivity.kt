package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.data.local.AppDatabase
import com.example.data.repository.InvoiceRepository
import com.example.ui.navigation.AppNavigation
import com.example.ui.theme.Slate50
import com.example.ui.theme.TvkInvoiceTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.CustomerViewModel
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.ExpenseViewModel
import com.example.ui.viewmodel.InvoiceViewModel
import com.example.ui.viewmodel.ProductViewModel
import com.example.ui.viewmodel.ReportsViewModel
import com.example.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = InvoiceRepository(database)

        val authViewModel by viewModels<AuthViewModel> { AuthViewModel.Factory(repository) }
        val dashboardViewModel by viewModels<DashboardViewModel> { DashboardViewModel.Factory(repository) }
        val invoiceViewModel by viewModels<InvoiceViewModel> { InvoiceViewModel.Factory(repository) }
        val customerViewModel by viewModels<CustomerViewModel> { CustomerViewModel.Factory(repository) }
        val productViewModel by viewModels<ProductViewModel> { ProductViewModel.Factory(repository) }
        val expenseViewModel by viewModels<ExpenseViewModel> { ExpenseViewModel.Factory(repository) }
        val reportsViewModel by viewModels<ReportsViewModel> { ReportsViewModel.Factory(repository) }
        val settingsViewModel by viewModels<SettingsViewModel> { SettingsViewModel.Factory(repository) }

        setContent {
            TvkInvoiceTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Slate50
                ) {
                    AppNavigation(
                        authViewModel = authViewModel,
                        dashboardViewModel = dashboardViewModel,
                        invoiceViewModel = invoiceViewModel,
                        customerViewModel = customerViewModel,
                        productViewModel = productViewModel,
                        expenseViewModel = expenseViewModel,
                        reportsViewModel = reportsViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }
}
