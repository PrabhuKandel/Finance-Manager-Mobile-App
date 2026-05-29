package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppScreen(val route: String, val title: String, val icon: ImageVector) {
    Dashboard("dashboard", "Dashboard", Icons.Default.Dashboard),
    Transactions("transactions", "Transactions", Icons.Default.ReceiptLong),
    Budget("budget", "Budget", Icons.Default.AccountBalanceWallet),
    Insights("insights", "Insights", Icons.Default.PieChart),
    Settings("settings", "Settings", Icons.Default.Settings)
}
