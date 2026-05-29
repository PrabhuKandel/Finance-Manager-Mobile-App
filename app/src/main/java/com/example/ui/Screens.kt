package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Budget
import com.example.data.Category
import com.example.data.Transaction
import java.text.SimpleDateFormat
import java.util.*

fun formatCurrency(amount: Double, currency: String, includeSignPrefix: Boolean = false, explicitSign: String? = null): String {
    val symbol = if (currency == "USD") "$" else "Rs. "
    val isNegative = amount < 0
    val absAmount = if (isNegative) -amount else amount
    val formatted = String.format("%,.2f", absAmount)
    val sign = if (isNegative) "-" else if (explicitSign != null && amount > 0) String.format("%s", explicitSign) else ""
    return "$sign$symbol$formatted"
}

// --- MAIN COMPOSE ROUTING AND SHEETS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationContent(
    viewModel: FinanceViewModel,
    currentScreen: AppScreen,
    onTabSelected: (AppScreen) -> Unit
) {
    val context = LocalContext.current

    // Observe active data states
    val transactions by viewModel.filteredTransactions.collectAsState()
    val rawTransactions by viewModel.allTransactions.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val activeMonth by viewModel.activeMonth.collectAsState()

    // Dialog flags
    var showAddTxDialog by remember { mutableStateOf(false) }
    var txToEdit by remember { mutableStateOf<Transaction?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        topBar = {
            // High-fidelity Frosted top header matching the user's design specifications
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WELCOME BACK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Finance Tracker",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Action: Quick Share Report
                        IconButton(
                            onClick = { viewModel.shareCSV(context) },
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), CircleShape)
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share Report",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Avatar layout
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .border(BorderStroke(2.dp, Color.White), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "User profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Exquisite Frosted Glass Custom Floating Bottom Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppScreen.values().forEach { screen ->
                            val isSelected = currentScreen == screen
                            val tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.6f)
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onTabSelected(screen) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = screen.title,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Centered glass flotation FAB with a physical white inset border
            FloatingActionButton(
                onClick = { showAddTxDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .border(BorderStroke(2.dp, Color.White), CircleShape),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction", modifier = Modifier.size(28.dp))
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .drawBehind {
                    // Inject real depth with radial glow bubbles under the frosted elements
                    drawCircle(
                        color = Color(0x0C4F46E5), // faint Indigo
                        radius = 240.dp.toPx(),
                        center = Offset(size.width * 0.9f, size.height * 0.12f)
                    )
                    drawCircle(
                        color = Color(0x086366F1), // faint light Indigo/blue
                        radius = 300.dp.toPx(),
                        center = Offset(size.width * 0.1f, size.height * 0.85f)
                    )
                }
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                AppScreen.Dashboard -> DashboardScreen(
                    viewModel = viewModel,
                    onViewAllTransactions = { onTabSelected(AppScreen.Transactions) },
                    onEditTx = { txToEdit = it }
                )
                AppScreen.Transactions -> TransactionsScreen(
                    viewModel = viewModel,
                    onEditTx = { txToEdit = it }
                )
                AppScreen.Budget -> BudgetScreen(
                    viewModel = viewModel
                )
                AppScreen.Insights -> InsightsScreen(
                    viewModel = viewModel
                )
                AppScreen.Settings -> SettingsScreen(
                    viewModel = viewModel,
                    onAddCategory = { showCategoryDialog = true },
                    onEditCategory = { categoryToEdit = it }
                )
            }
        }
    }

    // Modal Add Dialog
    if (showAddTxDialog) {
        TransactionEntryDialog(
            categories = categories,
            onDismiss = { showAddTxDialog = false },
            onSave = { type, amt, date, cat, desc ->
                viewModel.insertTransaction(type, amt, date, cat, desc)
                showAddTxDialog = false
                Toast.makeText(context, "Transaction log successful!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Modal Edit Dialog
    if (txToEdit != null) {
        TransactionEntryDialog(
            transaction = txToEdit,
            categories = categories,
            onDismiss = { txToEdit = null },
            onSave = { type, amt, date, cat, desc ->
                viewModel.updateTransaction(txToEdit!!.id, type, amt, date, cat, desc)
                txToEdit = null
                Toast.makeText(context, "Transaction updated successfully!", Toast.LENGTH_SHORT).show()
            },
            onDelete = {
                viewModel.deleteTransaction(txToEdit!!)
                txToEdit = null
                Toast.makeText(context, "Transaction deleted successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Category Creation Dialog
    if (showCategoryDialog) {
        CategoryEntryDialog(
            onDismiss = { showCategoryDialog = false },
            onSave = { name, type, iconKey, hex ->
                viewModel.insertCategory(name, type, iconKey, hex)
                showCategoryDialog = false
                Toast.makeText(context, "Category added successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Category Editing Dialog
    if (categoryToEdit != null) {
        CategoryEntryDialog(
            category = categoryToEdit,
            onDismiss = { categoryToEdit = null },
            onSave = { name, type, iconKey, hex ->
                viewModel.updateCategory(categoryToEdit!!.id, name, type, iconKey, hex)
                categoryToEdit = null
                Toast.makeText(context, "Category updated successfully!", Toast.LENGTH_SHORT).show()
            },
            onDelete = {
                viewModel.deleteCategory(categoryToEdit!!)
                categoryToEdit = null
                Toast.makeText(context, "Category deleted!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}


// --- 1. DASHBOARD SCREEN ---

@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    onViewAllTransactions: () -> Unit,
    onEditTx: (Transaction) -> Unit
) {
    val activeMonth by viewModel.activeMonth.collectAsState()
    val totalIncome by viewModel.totalIncomeThisMonth.collectAsState()
    val totalExpense by viewModel.totalExpenseThisMonth.collectAsState()
    val balance by viewModel.remainingBalance.collectAsState()
    val currencySetting by viewModel.selectedCurrency.collectAsState()

    val currentMonthTxs by viewModel.currentMonthTransactions.collectAsState()
    val topSpendCategories by viewModel.categorySpendSummary.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val budgets by viewModel.currentBudgets.collectAsState()

    // Parse values for Overall monthly budget
    val overallBudget = budgets.find { it.categoryName == null }?.amount ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Month Navigation Selector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.updateActiveMonth(-1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                    }
                    Text(
                        text = formatCycleMonth(activeMonth),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { viewModel.updateActiveMonth(1) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                    }
                }
            }
        }

        // Summary Cards Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF4F46E5),
                                    Color(0xFF6366F1)
                                )
                            )
                        )
                ) {
                    // Decorative glassy sparkline / bubble details
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = 120.dp.toPx(),
                            center = Offset(size.width * 1.1f, -20.dp.toPx())
                        )
                    }
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Balance",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.85f),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatCurrency(balance, currencySetting, includeSignPrefix = true),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = (-0.5).sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "INCOME",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White.copy(alpha = 0.7f),
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = formatCurrency(totalIncome, currencySetting, includeSignPrefix = true, explicitSign = "+"),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))
                                Box(
                                    modifier = Modifier
                                        .height(24.dp)
                                        .width(1.dp)
                                        .background(Color.White.copy(alpha = 0.25f))
                                )
                                Spacer(modifier = Modifier.width(16.dp))

                                Column {
                                    Text(
                                        text = "EXPENSES",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White.copy(alpha = 0.7f),
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = formatCurrency(totalExpense, currencySetting, includeSignPrefix = true, explicitSign = "-"),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            // Frosted Glass Date Badge
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(100.dp))
                                    .border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.4f)), RoundedCornerShape(100.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = formatCycleMonth(activeMonth),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Budget Warning Card redesigned to match the modern dark purple/indigo dashboard
        if (overallBudget > 0.0) {
            val progressRatio = totalExpense / overallBudget
            val roundedPct = (progressRatio * 100).toInt()
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, Color(0xFF4F46E5).copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(Color(0xFF1E1B4B), Color(0xFF2E1065))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            // Header row: Title and elegant custom budget percentage badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = "Wallet Icon",
                                        tint = Color(0xFFA78BFA),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Monthly Budget",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF8B5CF6).copy(alpha = 0.3f), RoundedCornerShape(100.dp))
                                        .border(BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.4f)), RoundedCornerShape(100.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$roundedPct% used",
                                        fontSize = 11.sp,
                                        color = Color(0xFFDDD6FE),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Custom horizontal gradient progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = progressRatio.toFloat().coerceIn(0f, 1f))
                                        .fillMaxHeight()
                                        .background(
                                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFA78BFA),
                                                    Color(0xFF8B5CF6)
                                                )
                                            ),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Three columns of values representing Spent, Budget, and Remaining
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Spent",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCurrency(totalExpense, currencySetting),
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Budget",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCurrency(overallBudget, currencySetting),
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                val remainingValue = overallBudget - totalExpense
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Remaining",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCurrency(remainingValue, currencySetting),
                                        fontSize = 14.sp,
                                        color = if (remainingValue >= 0) Color(0xFF34D399) else Color(0xFFF87171),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Dynamic warnings with subtle inline premium design and no clutter
                            if (progressRatio >= 0.8) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFEF4444).copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                        .border(BorderStroke(0.5.dp, Color(0xFFF87171).copy(alpha = 0.25f)), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Warning Info",
                                            tint = Color(0xFFFCA5A5),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (progressRatio >= 1.0) "Budget limits crossed!" else "You are close to your monthly budget",
                                            fontSize = 11.sp,
                                            color = Color(0xFFFECACA),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Expense Categories Section
        if (topSpendCategories.isNotEmpty()) {
            item {
                Column {
                    Text(
                        "TOP EXPENDITURE CATEGORIES",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Map top entries to list
                            val topSortedList = topSpendCategories.entries.sortedByDescending { it.value }.take(3)
                            for (entry in topSortedList) {
                                val catObj = categories.find { it.name == entry.key }
                                val color = if (catObj != null) CategoryMapping.getColor(catObj.hexColor) else MaterialTheme.colorScheme.primary
                                val icon = if (catObj != null) CategoryMapping.getIcon(catObj.iconKey) else Icons.Default.Category
                                val pctVal = if (totalExpense > 0) (entry.value / totalExpense).toFloat() else 0f

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(color.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = entry.key, tint = color, modifier = Modifier.size(20.dp))
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(entry.key, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(
                                                text = formatCurrency(entry.value, currencySetting),
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = pctVal,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = color,
                                            trackColor = color.copy(alpha = 0.1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Transactions Section
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "RECENT TRANSACTIONS",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onViewAllTransactions) {
                        Text("View All", fontWeight = FontWeight.Bold)
                    }
                }

                if (currentMonthTxs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No transactions in this cycle. Complete your logs by pressing the '+' floating key.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            // Show last 5
                            val subset = currentMonthTxs.take(5)
                            subset.forEachIndexed { idx, tx ->
                                val catObj = categories.find { it.name == tx.categoryName }
                                val color = if (catObj != null) CategoryMapping.getColor(catObj.hexColor) else MaterialTheme.colorScheme.onSurface
                                val icon = if (catObj != null) CategoryMapping.getIcon(catObj.iconKey) else Icons.Default.Category

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditTx(tx) }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(color.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = tx.categoryName, tint = color, modifier = Modifier.size(20.dp))
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (tx.description.isNotBlank()) tx.description else tx.categoryName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${tx.categoryName} • ${formatDateRaw(tx.date)}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = formatCurrency(tx.amount, currencySetting, includeSignPrefix = true, explicitSign = if (tx.type == "INCOME") "+" else "-"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (tx.type == "INCOME") Color(0xFF4CAF50) else Color(0xFFFF5722)
                                    )
                                }
                                if (idx < subset.size - 1) {
                                    Divider(thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 2. TRANSACTIONS SCREEN ---

@Composable
fun TransactionsScreen(
    viewModel: FinanceViewModel,
    onEditTx: (Transaction) -> Unit
) {
    val transactions by viewModel.filteredTransactions.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val currencySetting by viewModel.selectedCurrency.collectAsState()

    // Filter flows
    val query by viewModel.searchQuery.collectAsState()
    val typeFilter by viewModel.filterType.collectAsState()
    val catFilter by viewModel.filterCategory.collectAsState()
    val timeFilter by viewModel.filterTimeRange.collectAsState()
    val sortType by viewModel.sortType.collectAsState()

    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search bar - Sleeker and more compact density layout
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("Search description, category, amount...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(
                        onClick = { viewModel.searchQuery.value = "" },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(14.dp))
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Type filter Row + Sort Selection Trigger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL" to "All", "INCOME" to "Income", "EXPENSE" to "Expense").forEach { (key, label) ->
                    FilterChip(
                        selected = typeFilter == key,
                        onClick = { viewModel.filterType.value = key },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }

            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort Options")
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    listOf(
                        "NEWEST" to "Newest First",
                        "OLDEST" to "Oldest First",
                        "HIGHEST_AMOUNT" to "Highest Amount",
                        "LOWEST_AMOUNT" to "Lowest Amount"
                    ).forEach { (key, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                viewModel.sortType.value = key
                                showSortMenu = false
                            },
                            trailingIcon = {
                                if (sortType == key) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(16.dp))
                                }
                            }
                        )
                    }
                }
            }
        }

        // Time Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "ALL" to "All Time",
                "DAILY" to "Today",
                "WEEKLY" to "Last 7 Days",
                "MONTHLY" to "This Month",
                "YEARLY" to "This Year"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = timeFilter == key,
                    onClick = { viewModel.filterTimeRange.value = key },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }

        // Category direct horizontal filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = catFilter == null,
                onClick = { viewModel.filterCategory.value = null },
                label = { Text("All Categories", fontSize = 11.sp) }
            )

            categories.forEach { cat ->
                FilterChip(
                    selected = catFilter == cat.name,
                    onClick = { viewModel.filterCategory.value = cat.name },
                    label = { Text(cat.name, fontSize = 11.sp) }
                )
            }
        }

        // Transactions List
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.MoneyOff,
                        contentDescription = "Empty",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No matching transactions found.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transactions) { tx ->
                    val catObj = categories.find { it.name == tx.categoryName }
                    val color = if (catObj != null) CategoryMapping.getColor(catObj.hexColor) else MaterialTheme.colorScheme.onSurface
                    val icon = if (catObj != null) CategoryMapping.getIcon(catObj.iconKey) else Icons.Default.Category

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditTx(tx) },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = tx.categoryName, tint = color, modifier = Modifier.size(20.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (tx.description.isNotBlank()) tx.description else tx.categoryName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${tx.categoryName} • ${formatDateRaw(tx.date)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = formatCurrency(tx.amount, currencySetting, includeSignPrefix = true, explicitSign = if (tx.type == "INCOME") "+" else "-"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (tx.type == "INCOME") Color(0xFF4CAF50) else Color(0xFFFF5722)
                            )
                        }
                    }
                }
            }
        }
    }
}


// --- 3. BUDGET SCREEN ---

@Composable
fun BudgetScreen(
    viewModel: FinanceViewModel
) {
    val activeMonth by viewModel.activeMonth.collectAsState()
    val totalExpense by viewModel.totalExpenseThisMonth.collectAsState()
    val budgets by viewModel.currentBudgets.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val currentMonthTxs by viewModel.currentMonthTransactions.collectAsState()
    val currencySetting by viewModel.selectedCurrency.collectAsState()

    var showSetOverallDialog by remember { mutableStateOf(false) }
    var selectedCatForBudget by remember { mutableStateOf<Category?>(null) }
    var expandedCategoryName by remember { mutableStateOf<String?>(null) }

    // Deduce parameters
    val overallBudgetObj = budgets.find { it.categoryName == null }
    val overallBudget = overallBudgetObj?.amount ?: 0.0

    // Compute category level budgets
    val expCategories = categories.filter { it.type == "EXPENSE" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overall Budget Indicator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "OVERALL BUDGET RULES (" + formatCycleMonth(activeMonth) + ")",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (overallBudget == 0.0) {
                        Text(
                            "No overall monthly budget has been defined yet. Define limits to manage your finances safely.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showSetOverallDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Set Overall Monthly Budget")
                        }
                    } else {
                        val progressRatio = totalExpense / overallBudget
                        val roundedPct = (progressRatio * 100).toInt()
                        val remainingAmount = overallBudget - totalExpense

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatCurrency(overallBudget, currencySetting) + " Limit",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { showSetOverallDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Budget")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = progressRatio.toFloat().coerceIn(0f, 1f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = when {
                                progressRatio >= 1.0 -> Color(0xFFD32F2F)
                                progressRatio >= 0.8 -> Color(0xFFF57C00)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Remaining", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                Text(
                                    text = formatCurrency(remainingAmount, currencySetting),
                                    fontWeight = FontWeight.Bold,
                                    color = if (remainingAmount >= 0) Color(0xFF4CAF50) else Color(0xFFD32F2F)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Usage Rate", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                Text("$roundedPct%", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Trigger notifications removed as requested
                    }
                }
            }
        }

        // Category wise Budgets section
        item {
            Text(
                "CATEGORY SPECIFIC ALLOCATIONS",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (expCategories.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text("No expense categories found. Setup categories in Settings.")
                }
            }
        } else {
            items(expCategories) { cat ->
                val catBudgetObj = budgets.find { it.categoryName == cat.name }
                val allocatedAmount = catBudgetObj?.amount ?: 0.0

                // Calculate actual spend for this category in currentMonth
                val categorySpend = currentMonthTxs
                    .filter { it.type == "EXPENSE" && it.categoryName == cat.name }
                    .sumOf { it.amount }

                val color = CategoryMapping.getColor(cat.hexColor)
                val icon = CategoryMapping.getIcon(cat.iconKey)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedCategoryName = if (expandedCategoryName == cat.name) null else cat.name },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = cat.name, tint = color, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (allocatedAmount > 0) {
                                    Text(
                                        text = "Spent: " + formatCurrency(categorySpend, currencySetting) + " / " + formatCurrency(allocatedAmount, currencySetting),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text("No budget defined", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (allocatedAmount > 0.0) {
                                    val progressRatio = categorySpend / allocatedAmount
                                    Text(
                                        text = "${(progressRatio * 100).toInt()}%",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (progressRatio >= 1.0) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Dedicated edit budget button
                                IconButton(
                                    onClick = { selectedCatForBudget = cat },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (allocatedAmount > 0.0) Icons.Default.Edit else Icons.Default.AddCircleOutline,
                                        contentDescription = "Edit Budget Limit",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Expand / Collapse chevron indicator to trigger transactions view
                                Icon(
                                    imageVector = if (expandedCategoryName == cat.name) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Show transactions",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (allocatedAmount > 0.0) {
                            val ratio = (categorySpend / allocatedAmount).toFloat()
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = ratio.coerceIn(0f, 1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (ratio >= 1.0f) Color(0xFFD32F2F) else if (ratio >= 0.8f) Color(0xFFF57C00) else color,
                                trackColor = color.copy(alpha = 0.1f)
                            )
                        }

                        // Inline Transactions list for this category budget
                        if (expandedCategoryName == cat.name) {
                            val catTransactions = currentMonthTxs.filter { it.categoryName == cat.name }
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "THIS MONTH'S TRANSACTIONS ON BUDGET",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            if (catTransactions.isEmpty()) {
                                Text(
                                    text = "No transactions logged under this category this month.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    catTransactions.forEach { tx ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (tx.description.isNotBlank()) tx.description else tx.categoryName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = formatDateRaw(tx.date),
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = formatCurrency(tx.amount, currencySetting, includeSignPrefix = true, explicitSign = if (tx.type == "INCOME") "+" else "-"),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (tx.type == "INCOME") Color(0xFF4CAF50) else Color(0xFFFF5722)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Set overall budget Dialog
    if (showSetOverallDialog) {
        BudgetEntryDialog(
            title = "Set Overall Monthly Budget",
            initialAmount = overallBudget,
            onDismiss = { showSetOverallDialog = false },
            onSave = { amt ->
                viewModel.setBudget(null, amt)
                showSetOverallDialog = false
            }
        )
    }

    // Set category specific budget dialog
    if (selectedCatForBudget != null) {
        val cat = selectedCatForBudget!!
        val preAmt = budgets.find { it.categoryName == cat.name }?.amount ?: 0.0
        BudgetEntryDialog(
            title = "Set Budget for ${cat.name}",
            initialAmount = preAmt,
            onDismiss = { selectedCatForBudget = null },
            onSave = { amt ->
                viewModel.setBudget(cat.name, amt)
                selectedCatForBudget = null
            }
        )
    }
}


// --- 4. INSIGHTS SCREEN ---

@Composable
fun InsightsScreen(
    viewModel: FinanceViewModel
) {
    val activeMonth by viewModel.activeMonth.collectAsState()
    val totalIncome by viewModel.totalIncomeThisMonth.collectAsState()
    val totalExpense by viewModel.totalExpenseThisMonth.collectAsState()
    val currencySetting by viewModel.selectedCurrency.collectAsState()

    val currentMonthTxs by viewModel.currentMonthTransactions.collectAsState()
    val categorySpendSummary by viewModel.categorySpendSummary.collectAsState()
    val categoryIncomeSummary by viewModel.categoryIncomeSummary.collectAsState()
    val categories by viewModel.allCategories.collectAsState()

    // Deduce stats
    val highestCategoryEntry = categorySpendSummary.entries.maxByOrNull { it.value }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Month Header Display
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Spending Insights: " + formatCycleMonth(activeMonth),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Summary Statistics Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Income (In)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCurrency(totalIncome, currencySetting),
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Expenses (Out)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCurrency(totalExpense, currencySetting),
                            color = Color(0xFFFF5722),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Spending Trend Chart (Canvas Drawn Sparkline / Bar Chart)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "WEEKLY EXPENDITURE BREAKOFF",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Divide currentMonth into 4 weeks and compute sum
                    val weeklyAmounts = remember(currentMonthTxs) {
                        val arr = DoubleArray(4) { 0.0 }
                        val calendar = Calendar.getInstance()
                        for (tx in currentMonthTxs) {
                            if (tx.type == "EXPENSE") {
                                calendar.timeInMillis = tx.date
                                val day = calendar.get(Calendar.DAY_OF_MONTH)
                                val weekIdx = ((day - 1) / 7).coerceIn(0, 3)
                                arr[weekIdx] += tx.amount
                            }
                        }
                        arr.toList()
                    }

                    // Draw Bar charts
                    val maxVal = weeklyAmounts.maxOrNull() ?: 1.0
                    val divisor = if (maxVal == 0.0) 1.0 else maxVal

                    weeklyAmounts.forEachIndexed { index, amount ->
                        val ratio = (amount / divisor).toFloat()
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Week ${index + 1} (Days ${index * 7 + 1}-${(index + 1) * 7})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = formatCurrency(amount, currencySetting),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = ratio.coerceIn(0f, 1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Expenses by Category Progress bar list
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "EXPENSES BY CATEGORY",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (categorySpendSummary.isEmpty()) {
                        Text(
                            "No expenses logged in this current cycle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        categorySpendSummary.entries.sortedByDescending { it.value }.forEach { entry ->
                            val catObj = categories.find { it.name == entry.key }
                            val color = if (catObj != null) CategoryMapping.getColor(catObj.hexColor) else MaterialTheme.colorScheme.primary
                            val ratio = if (totalExpense > 0) (entry.value / totalExpense).toFloat() else 0f

                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(entry.key, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = formatCurrency(entry.value, currencySetting) + String.format(" (%d%%)", (ratio * 100).toInt()),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = ratio,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = color,
                                    trackColor = color.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Income by Category list
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "INCOME SOURCE BREAKDOWN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (categoryIncomeSummary.isEmpty()) {
                        Text(
                            "No income logs present for this period.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        categoryIncomeSummary.entries.sortedByDescending { it.value }.forEach { entry ->
                            val catObj = categories.find { it.name == entry.key }
                            val color = if (catObj != null) CategoryMapping.getColor(catObj.hexColor) else Color(0xFF4CAF50)
                            val ratio = if (totalIncome > 0) (entry.value / totalIncome).toFloat() else 0f

                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(entry.key, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = formatCurrency(entry.value, currencySetting) + String.format(" (%d%%)", (ratio * 100).toInt()),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = ratio,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = color,
                                    trackColor = color.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 5. SETTINGS SCREEN ---

@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    onAddCategory: () -> Unit,
    onEditCategory: (Category) -> Unit
) {
    val categories by viewModel.allCategories.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()
    val context = LocalContext.current

    var selectedTypeTab by remember { mutableStateOf("EXPENSE") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Preferences - Currency settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "APP PREFERENCES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = "Preferred Currency",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Select your preferred currency symbol for balance reports and transactions.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Rupees option
                        val isRupees = selectedCurrency == "rupees"
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setCurrency("rupees") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isRupees) 2.dp else 1.dp,
                                color = if (isRupees) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isRupees) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("₨", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isRupees) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Rupees (₨)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isRupees) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        // Dollar option
                        val isDollars = selectedCurrency == "dollars"
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setCurrency("dollars") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isDollars) 2.dp else 1.dp,
                                color = if (isDollars) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDollars) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("$", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isDollars) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Dollars ($)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDollars) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        // App Preferences, CSV Share Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "UTILITIES & ACTION CHESTS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = { viewModel.shareCSV(context) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Report")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Financials (CSV)", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            Toast.makeText(
                                context,
                                "Sample data has already been fully loaded on first database launch!",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = "Load Data")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Seed Sample Demo Records", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Category Section headers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "MANAGE CATEGORIES",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onAddCategory) {
                    Icon(Icons.Default.Add, contentDescription = "Add Custom Category", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add New", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Category Income/Expense list toggler
        item {
            TabRow(
                selectedTabIndex = if (selectedTypeTab == "EXPENSE") 0 else 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Tab(
                    selected = selectedTypeTab == "EXPENSE",
                    onClick = { selectedTypeTab = "EXPENSE" },
                    text = { Text("Expense Headers", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTypeTab == "INCOME",
                    onClick = { selectedTypeTab = "INCOME" },
                    text = { Text("Income Headers", fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Filter actual list
        val filteredCats = categories.filter { it.type == selectedTypeTab }
        if (filteredCats.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No custom categories setup here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(filteredCats) { cat ->
                val color = CategoryMapping.getColor(cat.hexColor)
                val icon = CategoryMapping.getIcon(cat.iconKey)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = cat.name, tint = color, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Row {
                            IconButton(onClick = { onEditCategory(cat) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Categories", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- POPUP DIALOG FOR TRANSACTION CREATION / EDITING ---

@Composable
fun TransactionEntryDialog(
    transaction: Transaction? = null,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (type: String, amount: Double, date: Long, category: String, description: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var type by remember { mutableStateOf(transaction?.type ?: "EXPENSE") }
    var amountStr by remember { mutableStateOf(transaction?.amount?.toString() ?: "") }
    var description by remember { mutableStateOf(transaction?.description ?: "") }
    var selectedCategory by remember { mutableStateOf(transaction?.categoryName ?: "") }

    // Date calculations: default to now
    var dateMillis by remember { mutableStateOf(transaction?.date ?: System.currentTimeMillis()) }

    val formattedDate = remember(dateMillis) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.format(Date(dateMillis))
    }

    val scaffoldTypeCats = categories.filter { it.type == type }

    // Setup fallback category selection if empty
    LaunchedEffect(type, scaffoldTypeCats) {
        if (selectedCategory.isBlank() && scaffoldTypeCats.isNotEmpty()) {
            selectedCategory = scaffoldTypeCats[0].name
        } else if (scaffoldTypeCats.isNotEmpty() && scaffoldTypeCats.none { it.name == selectedCategory }) {
            selectedCategory = scaffoldTypeCats[0].name
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (transaction == null) "Log Transaction" else "Edit Transaction",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Tab Row Switcher for Income vs Expense
                TabRow(
                    selectedTabIndex = if (type == "EXPENSE") 0 else 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Tab(
                        selected = type == "EXPENSE",
                        onClick = { type = "EXPENSE" },
                        text = { Text("Expense", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = type == "INCOME",
                        onClick = { type = "INCOME" },
                        text = { Text("Income", fontWeight = FontWeight.Bold) }
                    )
                }

                // Amount text input
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                // Category List picker dropdown
                Text("Category", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    scaffoldTypeCats.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.name,
                            onClick = { selectedCategory = cat.name },
                            label = { Text(cat.name, fontSize = 12.sp) }
                        )
                    }
                }

                // Simple Date changer input (Direct text entry for robustness and streaming visualizer ease)
                var showDatePicker by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = formattedDate,
                    onValueChange = {
                        try {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val date = sdf.parse(it)
                            if (date != null) dateMillis = date.time
                        } catch (e: Exception) {
                            // ignore typo edits until complete
                        }
                    },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = !showDatePicker }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Alter Date")
                        }
                    },
                    supportingText = { Text("Edit date directly or use picker") }
                )

                // Inline standard Date Pick calendar dropdown if active
                if (showDatePicker) {
                    // Quick selection helpers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                dateMillis = System.currentTimeMillis()
                                showDatePicker = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Today", fontSize = 11.sp)
                        }
                        Button(
                            onClick = {
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.DAY_OF_YEAR, -1)
                                dateMillis = cal.timeInMillis
                                showDatePicker = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Yesterday", fontSize = 11.sp)
                        }
                    }
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onDelete != null) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F))
                        ) {
                            Text("Delete")
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull()
                            if (amt != null && amt > 0.0 && selectedCategory.isNotBlank()) {
                                onSave(type, amt, dateMillis, selectedCategory, description)
                            }
                        },
                        enabled = amountStr.toDoubleOrNull() != null && selectedCategory.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}


// --- POPUP DIALOG FOR BUDGET CREATION ---

@Composable
fun BudgetEntryDialog(
    title: String,
    initialAmount: Double,
    onDismiss: () -> Unit,
    onSave: (amount: Double) -> Unit
) {
    var amountStr by remember { mutableStateOf(if (initialAmount > 0) initialAmount.toString() else "") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Budget Limit ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull()
                            if (amt != null && amt >= 0.0) {
                                onSave(amt)
                            }
                        },
                        enabled = amountStr.toDoubleOrNull() != null
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}


// --- POPUP DIALOG FOR CATEGORY CREATION / EDITING ---

@Composable
fun CategoryEntryDialog(
    category: Category? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, iconKey: String, hexColor: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var type by remember { mutableStateOf(category?.type ?: "EXPENSE") }
    var selectedIconKey by remember { mutableStateOf(category?.iconKey ?: "category") }
    var selectedColorHex by remember { mutableStateOf(category?.hexColor ?: "#4CAF50") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (category == null) "Add Custom Category" else "Edit Category",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Category Name input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                // Tab Row Type Switcher (Income or Expense)
                TabRow(
                    selectedTabIndex = if (type == "EXPENSE") 0 else 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Tab(
                        selected = type == "EXPENSE",
                        onClick = { type = "EXPENSE" },
                        text = { Text("Expense", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = type == "INCOME",
                        onClick = { type = "INCOME" },
                        text = { Text("Income", fontWeight = FontWeight.Bold) }
                    )
                }

                // Visual Icon key selectors
                Text("Select Icon", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryMapping.AVAILABLE_ICONS.forEach { item ->
                        val isSelected = selectedIconKey == item.key
                        val vector = CategoryMapping.getIcon(item.key)

                        IconButton(
                            onClick = { selectedIconKey = item.key },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                        ) {
                            Icon(
                                vector,
                                contentDescription = item.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Choose hex color swatches
                Text("Select Swatch Color", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryMapping.PRESET_COLORS.forEach { hex ->
                        val parsedColor = CategoryMapping.getColor(hex)
                        val isSelected = selectedColorHex == hex

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(parsedColor)
                                .clickable { selectedColorHex = hex }
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onDelete != null) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F))
                        ) {
                            Text("Delete")
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, type, selectedIconKey, selectedColorHex)
                            }
                        },
                        enabled = name.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}


// --- DATE FORMATTING HELPER UTILS ---

fun formatDateRaw(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatCycleMonth(monthStr: String): String {
    return try {
        val originalFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val date = originalFormat.parse(monthStr) ?: Date()
        val prettyFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        prettyFormat.format(date)
    } catch (e: Exception) {
        monthStr
    }
}
