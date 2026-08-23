package com.example.ui.screens.settings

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BusinessProfile
import com.example.data.model.UserAccount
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
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.SettingsViewModel

@Composable
fun BusinessSettingsScreen(
    settingsViewModel: SettingsViewModel,
    authViewModel: AuthViewModel,
    authUiState: AuthUiState,
    onNavigateToBusinessSetup: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by settingsViewModel.businessProfile.collectAsState()
    val users by settingsViewModel.users.collectAsState()
    val statusMsg by settingsViewModel.statusMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteAllDataDialog by remember { mutableStateOf(false) }
    var showUserManagementDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            settingsViewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Slate50)
                .verticalScroll(rememberScrollState())
        ) {
            TvkHeader(
                businessName = "Business Settings",
                tagline = "Company details, bank accounts & users"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Active User Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(BrandNavyDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (authUiState.currentUser?.fullName?.take(2) ?: "TV").uppercase(),
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = authUiState.currentUser?.fullName ?: "Tharindu Visal",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                                Text(
                                    text = "${authUiState.currentUser?.role?.name ?: "OWNER"} • ${authUiState.currentUser?.email ?: "admin@tvkinvoice.lk"}",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                        }

                        Surface(
                            color = StatusPaidGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "ACTIVE",
                                color = StatusPaidGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Company Profile Setting Option
                SettingsOptionCard(
                    title = "Business Registration & Info",
                    subtitle = profile?.let { "${it.businessName} • BR: ${it.businessRegNumber}" } ?: "Configure company name & contacts",
                    icon = Icons.Default.Business,
                    onClick = onNavigateToBusinessSetup
                )

                // Bank Account Info Setting Option
                SettingsOptionCard(
                    title = "Bank Account for Invoices",
                    subtitle = profile?.let { "${it.bankName} (${it.accountNumber})" } ?: "Set up payment bank details",
                    icon = Icons.Default.AccountBalance,
                    onClick = onNavigateToBusinessSetup
                )

                // User Management
                SettingsOptionCard(
                    title = "User Management & Access",
                    subtitle = "${users.size} registered business accounts",
                    icon = Icons.Default.People,
                    onClick = { showUserManagementDialog = true }
                )

                // Delete All Data Option
                SettingsOptionCard(
                    title = "Clear All Records & Invoices",
                    subtitle = "Permanently delete all invoices, customers, products and expenses",
                    icon = Icons.Default.DeleteForever,
                    onClick = { showDeleteAllDataDialog = true }
                )

                // Reset Demo Data
                SettingsOptionCard(
                    title = "Restore Sample Business Data",
                    subtitle = "Load realistic Sri Lankan invoices, customers & products",
                    icon = Icons.Default.Refresh,
                    onClick = { showResetDialog = true }
                )

                // Logout Option
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLogout() }
                        .testTag("settings_logout_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StatusOverdueRed.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = null, tint = StatusOverdueRed, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Log Out", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = StatusOverdueRed)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Footer version
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TVK Invoice — Sri Lanka Edition", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Slate600)
                    Text("Version 1.0.0 (Production Ready)", fontSize = 10.sp, color = Slate400)
                }

                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

    if (showDeleteAllDataDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDataDialog = false },
            title = { Text("Delete All Records?") },
            text = { Text("This will permanently delete all invoices, payments, customers, products, and expense records. This action cannot be undone. Are you sure?") },
            confirmButton = {
                Button(
                    onClick = {
                        settingsViewModel.deleteAllData {
                            showDeleteAllDataDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusOverdueRed)
                ) {
                    Text("Delete Everything", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDataDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Restore Sample Data") },
            text = { Text("This will reset sample Sri Lankan invoices, customers, and inventory data for testing. Proceed?") },
            confirmButton = {
                Button(
                    onClick = {
                        settingsViewModel.resetToDemoData {
                            showResetDialog = false
                        }
                    }
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showUserManagementDialog) {
        AlertDialog(
            onDismissRequest = { showUserManagementDialog = false },
            title = { Text("Business Accounts", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    users.forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(user.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${user.username} • ${user.role.name}", fontSize = 11.sp, color = Slate500)
                            }
                            if (user.isLocked) {
                                Surface(color = StatusOverdueRed.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
                                    Text("LOCKED", color = StatusOverdueRed, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUserManagementDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun SettingsOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BrandNavyDark.copy(alpha = 0.06f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = BrandNavyMedium, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Text(subtitle, fontSize = 11.sp, color = Slate500)
                }
            }

            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Slate400)
        }
    }
}
