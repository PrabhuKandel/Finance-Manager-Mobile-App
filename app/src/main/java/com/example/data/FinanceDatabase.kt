package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(entities = [Category::class, Transaction::class, Budget::class], version = 1, exportSchema = false)
abstract class FinanceDatabase : RoomDatabase() {

    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: FinanceDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): FinanceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinanceDatabase::class.java,
                    "finance_tracker_db"
                )
                .addCallback(FinanceDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class FinanceDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.financeDao()
                    seedDefaultData(dao)
                }
            }
        }

        private suspend fun seedDefaultData(dao: FinanceDao) {
            // 1. Seed Income Categories
            val categories = listOf(
                Category(name = "Salary", type = "INCOME", iconKey = "payments", hexColor = "#4CAF50"),
                Category(name = "Freelance", type = "INCOME", iconKey = "work", hexColor = "#8BC34A"),
                Category(name = "Gift", type = "INCOME", iconKey = "card_giftcard", hexColor = "#FF9800"),
                Category(name = "Business", type = "INCOME", iconKey = "storefront", hexColor = "#FF5722"),
                Category(name = "Other Income", type = "INCOME", iconKey = "monetization_on", hexColor = "#009688"),

                // 2. Seed Expense Categories
                Category(name = "Food", type = "EXPENSE", iconKey = "restaurant", hexColor = "#FF5722"),
                Category(name = "Rent", type = "EXPENSE", iconKey = "home", hexColor = "#E91E63"),
                Category(name = "Transport", type = "EXPENSE", iconKey = "directions_car", hexColor = "#03A9F4"),
                Category(name = "Shopping", type = "EXPENSE", iconKey = "shopping_bag", hexColor = "#9C27B0"),
                Category(name = "Bills", type = "EXPENSE", iconKey = "receipt", hexColor = "#607D8B"),
                Category(name = "Entertainment", type = "EXPENSE", iconKey = "local_movies", hexColor = "#E040FB"),
                Category(name = "Health", type = "EXPENSE", iconKey = "local_hospital", hexColor = "#F44336"),
                Category(name = "Education", type = "EXPENSE", iconKey = "school", hexColor = "#3F51B5"),
                Category(name = "Other Expense", type = "EXPENSE", iconKey = "category", hexColor = "#795548")
            )

            for (cat in categories) {
                dao.insertCategory(cat)
            }

            // 3. Seed Budgets for current month (May 2026 based on timestamp 2026-05-29)
            val currentYearMonth = "2026-05"
            dao.insertBudget(Budget(month = currentYearMonth, categoryName = null, amount = 2500.0)) // Overall
            dao.insertBudget(Budget(month = currentYearMonth, categoryName = "Food", amount = 400.0))
            dao.insertBudget(Budget(month = currentYearMonth, categoryName = "Rent", amount = 1200.0))
            dao.insertBudget(Budget(month = currentYearMonth, categoryName = "Shopping", amount = 300.0))
            dao.insertBudget(Budget(month = currentYearMonth, categoryName = "Transport", amount = 150.0))
            dao.insertBudget(Budget(month = currentYearMonth, categoryName = "Entertainment", amount = 100.0))

            // 4. Seed sample Transactions
            val cal = Calendar.getInstance()
            cal.set(2026, Calendar.MAY, 1, 9, 0)
            val rentDate = cal.timeInMillis
            val salaryDate = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 3, 14, 30)
            val billsDate = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 5, 12, 15)
            val food1Date = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 10, 16, 0)
            val shopDate = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 14, 18, 0)
            val freelanceDate = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 15, 8, 30)
            val transport1Date = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 20, 20, 0)
            val movieDate = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 22, 13, 0)
            val food2Date = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 25, 11, 0)
            val healthDate = cal.timeInMillis

            cal.set(2026, Calendar.MAY, 28, 15, 0)
            val giftDate = cal.timeInMillis

            val sampleTransactions = listOf(
                Transaction(type = "INCOME", amount = 3500.0, date = salaryDate, categoryName = "Salary", description = "Monthly corporate salary"),
                Transaction(type = "EXPENSE", amount = 1200.0, date = rentDate, categoryName = "Rent", description = "Appartment rent"),
                Transaction(type = "EXPENSE", amount = 145.00, date = billsDate, categoryName = "Bills", description = "Water & Electricity bill"),
                Transaction(type = "EXPENSE", amount = 55.50, date = food1Date, categoryName = "Food", description = "Weekly grocery at superstore"),
                Transaction(type = "EXPENSE", amount = 210.00, date = shopDate, categoryName = "Shopping", description = "Summer shoes & jackets"),
                Transaction(type = "INCOME", amount = 450.00, date = freelanceDate, categoryName = "Freelance", description = "Website redesign consultation"),
                Transaction(type = "EXPENSE", amount = 40.00, date = transport1Date, categoryName = "Transport", description = "Metro card topup"),
                Transaction(type = "EXPENSE", amount = 85.00, date = movieDate, categoryName = "Entertainment", description = "Family IMAX cinema screening"),
                Transaction(type = "EXPENSE", amount = 42.10, date = food2Date, categoryName = "Food", description = "Dinner with friends"),
                Transaction(type = "EXPENSE", amount = 65.00, date = healthDate, categoryName = "Health", description = "Pharmacy prescription medicines"),
                Transaction(type = "INCOME", amount = 100.00, date = giftDate, categoryName = "Gift", description = "Birthday gift card benefit")
            )

            for (trans in sampleTransactions) {
                dao.insertTransaction(trans)
            }
        }
    }
}
