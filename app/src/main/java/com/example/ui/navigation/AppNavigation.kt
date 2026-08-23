package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.auth.BusinessSetupScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.customers.CustomersScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.expenses.ExpensesScreen
import com.example.ui.screens.invoices.CreateEditInvoiceScreen
import com.example.ui.screens.invoices.InvoiceDetailScreen
import com.example.ui.screens.invoices.InvoicesListScreen
import com.example.ui.screens.payments.PaymentsScreen
import com.example.ui.screens.products.ProductsScreen
import com.example.ui.screens.reports.ReportsScreen
import com.example.ui.screens.settings.BusinessSettingsScreen
import com.example.ui.theme.BrandBlueAccent
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandNavyDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.CustomerViewModel
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.ExpenseViewModel
import com.example.ui.viewmodel.InvoiceViewModel
import com.example.ui.viewmodel.ProductViewModel
import com.example.ui.viewmodel.ReportsViewModel
import com.example.ui.viewmodel.SettingsViewModel

sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object Invoices : Screen("invoices", "Invoices", Icons.Filled.Receipt, Icons.Outlined.Receipt)
    object Customers : Screen("customers", "Customers", Icons.Filled.People, Icons.Outlined.People)
    object Products : Screen("products", "Inventory", Icons.Filled.Inventory, Icons.Outlined.Inventory)
    object Reports : Screen("reports", "Reports", Icons.Filled.Assessment, Icons.Filled.Assessment)
    object MoreHub : Screen("more_hub", "More", Icons.Filled.GridView, Icons.Outlined.GridView)

    // Non-tab routes
    object Login : Screen("login", "Login", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object Register : Screen("register", "Register", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object BusinessSetup : Screen("business_setup", "Business Setup", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object CreateInvoice : Screen("create_invoice?id={id}", "Create Invoice", Icons.Filled.Receipt, Icons.Outlined.Receipt) {
        fun createRoute(invoiceId: Long? = null) = if (invoiceId != null) "create_invoice?id=$invoiceId" else "create_invoice"
    }
    object InvoiceDetail : Screen("invoice_detail/{id}", "Invoice Details", Icons.Filled.Receipt, Icons.Outlined.Receipt) {
        fun createRoute(invoiceId: Long) = "invoice_detail/$invoiceId"
    }
    object Expenses : Screen("expenses", "Expenses", Icons.Filled.Receipt, Icons.Outlined.Receipt)
    object Payments : Screen("payments", "Payments", Icons.Filled.Receipt, Icons.Outlined.Receipt)
    object Settings : Screen("settings", "Settings", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
}

val BottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Invoices,
    Screen.Customers,
    Screen.Products,
    Screen.Reports
)

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    invoiceViewModel: InvoiceViewModel,
    customerViewModel: CustomerViewModel,
    productViewModel: ProductViewModel,
    expenseViewModel: ExpenseViewModel,
    reportsViewModel: ReportsViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavHostController = rememberNavController()
) {
    val authUiState by authViewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in BottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar && authUiState.isAuthenticated) {
                NavigationBar(
                    containerColor = PureWhite,
                    contentColor = BrandNavyDark,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("main_bottom_nav")
                ) {
                    BottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandBluePrimary,
                                selectedTextColor = BrandBluePrimary,
                                unselectedIconColor = Slate400,
                                unselectedTextColor = Slate500,
                                indicatorColor = Slate100
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (authUiState.isAuthenticated) Screen.Dashboard.route else Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Auth Routes
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    authUiState = authUiState,
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onNavigateToBusinessSetup = { navController.navigate(Screen.BusinessSetup.route) },
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    authUiState = authUiState,
                    onNavigateBack = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(Screen.BusinessSetup.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.BusinessSetup.route) {
                val profile by authViewModel.businessProfile.collectAsState()
                BusinessSetupScreen(
                    currentProfile = profile,
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onSetupComplete = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.BusinessSetup.route) { inclusive = true }
                        }
                    }
                )
            }

            // Main Tab Routes
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    dashboardViewModel = dashboardViewModel,
                    onCreateInvoiceClick = { navController.navigate(Screen.CreateInvoice.createRoute()) },
                    onAddCustomerClick = { navController.navigate(Screen.Customers.route) },
                    onAddProductClick = { navController.navigate(Screen.Products.route) },
                    onAddPaymentClick = { navController.navigate(Screen.Payments.route) },
                    onAddExpenseClick = { navController.navigate(Screen.Expenses.route) },
                    onViewAllInvoicesClick = { navController.navigate(Screen.Invoices.route) },
                    onInvoiceClick = { invId -> navController.navigate(Screen.InvoiceDetail.createRoute(invId)) },
                    onProfileClick = { navController.navigate(Screen.Settings.route) },
                    onNotificationClick = { navController.navigate(Screen.Invoices.route) }
                )
            }

            composable(Screen.Invoices.route) {
                InvoicesListScreen(
                    invoiceViewModel = invoiceViewModel,
                    onCreateInvoiceClick = { navController.navigate(Screen.CreateInvoice.createRoute()) },
                    onInvoiceClick = { invId -> navController.navigate(Screen.InvoiceDetail.createRoute(invId)) },
                    onEditInvoiceClick = { invId -> navController.navigate(Screen.CreateInvoice.createRoute(invId)) }
                )
            }

            composable(Screen.Customers.route) {
                CustomersScreen(
                    customerViewModel = customerViewModel,
                    onCustomerInvoiceHistoryClick = { custId ->
                        invoiceViewModel.setSearchQuery("")
                        navController.navigate(Screen.Invoices.route)
                    }
                )
            }

            composable(Screen.Products.route) {
                ProductsScreen(productViewModel = productViewModel)
            }

            composable(Screen.Reports.route) {
                ReportsScreen(reportsViewModel = reportsViewModel)
            }

            // Sub Routes
            composable(
                route = Screen.CreateInvoice.route,
                arguments = listOf(navArgument("id") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStackEntry ->
                val invId = backStackEntry.arguments?.getLong("id")?.takeIf { it > 0 }
                CreateEditInvoiceScreen(
                    invoiceId = invId,
                    invoiceViewModel = invoiceViewModel,
                    customerViewModel = customerViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onSavedSuccessfully = { savedId ->
                        navController.navigate(Screen.InvoiceDetail.createRoute(savedId)) {
                            popUpTo(Screen.Invoices.route)
                        }
                    }
                )
            }

            composable(
                route = Screen.InvoiceDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val invId = backStackEntry.arguments?.getLong("id") ?: 0L
                InvoiceDetailScreen(
                    invoiceId = invId,
                    invoiceViewModel = invoiceViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditInvoice = { editId ->
                        navController.navigate(Screen.CreateInvoice.createRoute(editId))
                    }
                )
            }

            composable(Screen.Expenses.route) {
                ExpensesScreen(expenseViewModel = expenseViewModel)
            }

            composable(Screen.Payments.route) {
                val payments by customerViewModel.customerPayments.collectAsState()
                PaymentsScreen(customerViewModel = customerViewModel, payments = payments)
            }

            composable(Screen.Settings.route) {
                BusinessSettingsScreen(
                    settingsViewModel = settingsViewModel,
                    authViewModel = authViewModel,
                    authUiState = authUiState,
                    onNavigateToBusinessSetup = { navController.navigate(Screen.BusinessSetup.route) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
