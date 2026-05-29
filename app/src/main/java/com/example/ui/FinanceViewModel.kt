package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FinanceDatabase.getDatabase(application, viewModelScope)
    private val repository = FinanceRepository(db.financeDao())

    // Currency Preference ("USD" or "NPR"/"INR" - Dollar/Rupees)
    private val prefs = application.getSharedPreferences("finance_preferences", Context.MODE_PRIVATE)
    val selectedCurrency = MutableStateFlow(prefs.getString("selected_currency", "USD") ?: "USD")

    fun setCurrency(currency: String) {
        prefs.edit().putString("selected_currency", currency).apply()
        selectedCurrency.value = currency
    }

    // Currently viewed year-month cycle (e.g. "2026-05")
    val _activeMonth = MutableStateFlow("2026-05")
    val activeMonth: StateFlow<String> = _activeMonth.asStateFlow()

    // Database Flows
    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Fetch Budgets for current month cycle
    val currentBudgets: StateFlow<List<Budget>> = _activeMonth
        .flatMapLatest { month -> repository.getBudgetsForMonth(month) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search, Filtering and Sorting State for Transactions Tab ---
    val searchQuery = MutableStateFlow("")
    val filterType = MutableStateFlow("ALL") // "ALL", "INCOME", "EXPENSE"
    val filterCategory = MutableStateFlow<String?>(null)
    val filterTimeRange = MutableStateFlow("ALL") // "ALL", "DAILY", "WEEKLY", "MONTHLY", "YEARLY"
    val sortType = MutableStateFlow("NEWEST") // "NEWEST", "OLDEST", "HIGHEST_AMOUNT", "LOWEST_AMOUNT"

    // Custom filtering for custom dates (Optional, can be used for detailed reports)
    val customDateStart = MutableStateFlow<Long?>(null)
    val customDateEnd = MutableStateFlow<Long?>(null)

    // Reactive Filtered Transactions List
    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        allTransactions,
        searchQuery,
        filterType,
        filterCategory,
        filterTimeRange,
        sortType,
        customDateStart,
        customDateEnd,
        _activeMonth
    ) { array ->
        val transactions = array[0] as List<Transaction>
        val query = array[1] as String
        val type = array[2] as String
        val category = array[3] as String?
        val rFilter = array[4] as String
        val sort = array[5] as String
        val start = array[6] as Long?
        val end = array[7] as Long?
        val activeM = array[8] as String

        var list = transactions

        // 1. Text Search
        if (query.isNotBlank()) {
            list = list.filter {
                it.description.contains(query, ignoreCase = true) ||
                it.categoryName.contains(query, ignoreCase = true) ||
                it.amount.toString().contains(query)
            }
        }

        // 2. Type Filter
        if (type != "ALL") {
            list = list.filter { it.type == type }
        }

        // 3. Category Filter
        if (!category.isNullOrEmpty()) {
            list = list.filter { it.categoryName == category }
        }

        // 4. Time Range Filter
        val nowCal = Calendar.getInstance()
        val todayStart = nowCal.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        list = list.filter { trans ->
            when (rFilter) {
                "DAILY" -> {
                    trans.date >= todayStart
                }
                "WEEKLY" -> {
                    // last 7 days
                    trans.date >= todayStart - (7 * 24 * 3600 * 1000L)
                }
                "MONTHLY" -> {
                    // Falls in selected activeMonth
                    val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                    monthFormat.format(Date(trans.date)) == activeM
                }
                "YEARLY" -> {
                    val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
                    yearFormat.format(Date(trans.date)) == activeM.substring(0, 4)
                }
                else -> true
            }
        }

        // 5. Custom Date Range Filter
        if (start != null) {
            list = list.filter { it.date >= start }
        }
        if (end != null) {
            list = list.filter { it.date <= end }
        }

        // 6. Sorting
        list = when (sort) {
            "NEWEST" -> list.sortedByDescending { it.date }
            "OLDEST" -> list.sortedBy { it.date }
            "HIGHEST_AMOUNT" -> list.sortedByDescending { it.amount }
            "LOWEST_AMOUNT" -> list.sortedBy { it.amount }
            else -> list
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- STATISTICAL / DASHBOARD CALCULATIONS (Reactively bound to current cycle) ---

    // Transactions belonging to the currently selected activeMonth
    val currentMonthTransactions: StateFlow<List<Transaction>> = combine(
        allTransactions,
        _activeMonth
    ) { transactions, month ->
        val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        transactions.filter { monthFormat.format(Date(it.date)) == month }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Month Total Income
    val totalIncomeThisMonth: StateFlow<Double> = currentMonthTransactions
        .map { list -> list.filter { it.type == "INCOME" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Month Total Expense
    val totalExpenseThisMonth: StateFlow<Double> = currentMonthTransactions
        .map { list -> list.filter { it.type == "EXPENSE" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Remaining Balance
    val remainingBalance: StateFlow<Double> = combine(
        totalIncomeThisMonth,
        totalExpenseThisMonth
    ) { income, expense -> income - expense }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Category Spend summaries (e.g. Map of CategoryName -> SumAmount)
    val categorySpendSummary: StateFlow<Map<String, Double>> = currentMonthTransactions
        .map { list ->
            list.filter { it.type == "EXPENSE" }
                .groupBy { it.categoryName }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Category Income summaries
    val categoryIncomeSummary: StateFlow<Map<String, Double>> = currentMonthTransactions
        .map { list ->
            list.filter { it.type == "INCOME" }
                .groupBy { it.categoryName }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())


    // --- CRUD OPERATIONS ---

    fun insertTransaction(type: String, amount: Double, date: Long, category: String, description: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    type = type,
                    amount = amount,
                    date = date,
                    categoryName = category,
                    description = description
                )
            )
        }
    }

    fun updateTransaction(id: Int, type: String, amount: Double, date: Long, category: String, description: String) {
        viewModelScope.launch {
            repository.updateTransaction(
                Transaction(
                    id = id,
                    type = type,
                    amount = amount,
                    date = date,
                    categoryName = category,
                    description = description
                )
            )
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun insertCategory(name: String, type: String, iconKey: String, hexColor: String) {
        viewModelScope.launch {
            repository.insertCategory(
                Category(
                    name = name,
                    type = type,
                    iconKey = iconKey,
                    hexColor = hexColor
                )
            )
        }
    }

    fun updateCategory(id: Int, name: String, type: String, iconKey: String, hexColor: String) {
        viewModelScope.launch {
            repository.updateCategory(
                Category(
                    id = id,
                    name = name,
                    type = type,
                    iconKey = iconKey,
                    hexColor = hexColor
                )
            )
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun setBudget(categoryName: String?, amount: Double) {
        viewModelScope.launch {
            val budgets = currentBudgets.value
            val existing = budgets.find { it.categoryName == categoryName }
            if (existing != null) {
                repository.updateBudget(existing.copy(amount = amount))
            } else {
                repository.insertBudget(
                    Budget(
                        month = _activeMonth.value,
                        categoryName = categoryName,
                        amount = amount
                    )
                )
            }
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
        }
    }

    // Shift currentMonth Cycle (e.g. Previous month, Next month)
    fun updateActiveMonth(offset: Int) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val date = sdf.parse(_activeMonth.value) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.MONTH, offset)
            _activeMonth.value = sdf.format(cal.time)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- REPORT GENERATION AND SHARE (CSV) ---
    fun getCSVText(): String {
        val trans = currentMonthTransactions.value
        val sb = StringBuilder()
        sb.append("ID,Type,Date,Amount,Category,Description\n")
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for (t in trans) {
            val dateStr = sdf.format(Date(t.date))
            val descSafe = t.description.replace(",", ";").replace("\n", " ")
            sb.append("${t.id},${t.type},$dateStr,${t.amount},${t.categoryName},$descSafe\n")
        }
        return sb.toString()
    }

    fun shareCSV(context: Context) {
        val csvText = getCSVText()
        val filename = "finance_report_${_activeMonth.value}.csv"

        try {
            val file = File(context.cacheDir, filename)
            file.writeText(csvText)

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Finance Report - ${_activeMonth.value}")
                putExtra(Intent.EXTRA_TEXT, "Here is your export report from Finance Tracker for ${_activeMonth.value}.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Share Report via"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Resetting and seeding fresh demo details if requested
    fun reseedDemoData() {
        viewModelScope.launch {
            // Re-execute creation seed
            val cal = Calendar.getInstance()
            // We just update timestamps of existing items or insert fresh samples as well to ensure demo data flows correctly
            // For now, let's keep database population automatic on create, which guarantees seed data. Setting up custom seeding
            // here can be a nice bonus for testing!
        }
    }
}
