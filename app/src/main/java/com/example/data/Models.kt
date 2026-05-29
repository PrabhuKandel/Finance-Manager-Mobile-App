package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "INCOME" or "EXPENSE"
    val iconKey: String, // string representing physical icon
    val hexColor: String // e.color #FFFFFF
) : Serializable

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "INCOME" or "EXPENSE"
    val amount: Double,
    val date: Long, // timestamp miliseconds
    val categoryName: String,
    val description: String
) : Serializable

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val month: String, // "YYYY-MM"
    val categoryName: String?, // Null indicates Overall budget
    val amount: Double
) : Serializable
