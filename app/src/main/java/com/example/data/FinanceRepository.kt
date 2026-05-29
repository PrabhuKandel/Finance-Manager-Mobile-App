package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class FinanceRepository(private val dao: FinanceDao) {

    // Categories
    val allCategories: Flow<List<Category>> = dao.getAllCategories()

    suspend fun insertCategory(category: Category) = dao.insertCategory(category)
    suspend fun updateCategory(category: Category) = dao.updateCategory(category)
    suspend fun deleteCategory(category: Category) {
        // According to requirements, when deleting a category, we can also clean up transactions or budgets associated with it
        dao.deleteCategory(category)
        dao.deleteTransactionsByCategory(category.name)
        dao.deleteBudgetsByCategory(category.name)
    }

    suspend fun getCategoriesCount(): Int = dao.getCategoriesCount()

    // Transactions
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactions()

    suspend fun insertTransaction(transaction: Transaction) = dao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: Transaction) = dao.updateTransaction(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = dao.deleteTransaction(transaction)

    // Budgets
    val allBudgets: Flow<List<Budget>> = dao.getAllBudgets()

    fun getBudgetsForMonth(month: String): Flow<List<Budget>> = dao.getBudgetsForMonth(month)

    suspend fun insertBudget(budget: Budget) = dao.insertBudget(budget)
    suspend fun updateBudget(budget: Budget) = dao.updateBudget(budget)
    suspend fun deleteBudget(budget: Budget) = dao.deleteBudget(budget)

    // Manual Reset & Seed (Called from Settings if they wish)
    suspend fun resetAndSeed() {
        // Note: Direct deletion of lists requires Room queries, or we can delete individual items or re-seed.
        // To keep it simple, we can delete the tables using SQLite, but we can also just let the database clear categories and reseed
        // We'll write dynamic methods or simply re-insert starting items. Let's provide a function to write initial items if empty.
    }
}
