package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryMapping {

    // Available colors for categories
    val PRESET_COLORS = listOf(
        "#4CAF50", // Green
        "#8BC34A", // Light Green
        "#FF9800", // Orange
        "#FF5722", // Deep Orange
        "#E91E63", // Pink
        "#03A9F4", // Light Blue
        "#9C27B0", // Purple
        "#607D8B", // Blue Grey
        "#E040FB", // Violet
        "#F44336", // Red
        "#3F51B5", // Indigo
        "#795548", // Brown
        "#009688", // Teal
        "#00BCD4"  // Cyan
    )

    // Key to Icon mapping
    fun getIcon(key: String): ImageVector {
        return when (key) {
            "payments" -> Icons.Default.Payments
            "work" -> Icons.Default.Work
            "card_giftcard" -> Icons.Default.CardGiftcard
            "storefront" -> Icons.Default.Storefront
            "monetization_on" -> Icons.Default.MonetizationOn
            "restaurant" -> Icons.Default.Restaurant
            "home" -> Icons.Default.Home
            "directions_car" -> Icons.Default.DirectionsCar
            "shopping_bag" -> Icons.Default.ShoppingBag
            "receipt" -> Icons.Default.Receipt
            "local_movies" -> Icons.Default.LocalMovies
            "local_hospital" -> Icons.Default.LocalHospital
            "school" -> Icons.Default.School
            "flight" -> Icons.Default.Flight
            "sports_esports" -> Icons.Default.SportsEsports
            "fitness_center" -> Icons.Default.FitnessCenter
            "pets" -> Icons.Default.Pets
            "redeem" -> Icons.Default.Redeem
            "savings" -> Icons.Default.Savings
            else -> Icons.Default.Category
        }
    }

    // List of selectable icons for dropdown / edit screens
    val AVAILABLE_ICONS = listOf(
        IconItem("payments", "Salary / Cash"),
        IconItem("work", "Freelance / Work"),
        IconItem("card_giftcard", "Gift / Cards"),
        IconItem("storefront", "Business / Store"),
        IconItem("monetization_on", "Monetization"),
        IconItem("restaurant", "Food / Restaurant"),
        IconItem("home", "Rent / Home"),
        IconItem("directions_car", "Transport / Vehicle"),
        IconItem("shopping_bag", "Shopping / Bag"),
        IconItem("receipt", "Bills / Receipt"),
        IconItem("local_movies", "Movies / Fun"),
        IconItem("local_hospital", "Health / Hospital"),
        IconItem("school", "Education / Study"),
        IconItem("flight", "Travel / Flight"),
        IconItem("sports_esports", "Gaming / Play"),
        IconItem("fitness_center", "Gym / Fitness"),
        IconItem("pets", "Pets / Animals"),
        IconItem("redeem", "Redeem / Bonus"),
        IconItem("savings", "Savings / Piggy Bank"),
        IconItem("category", "General / Grid")
    )

    data class IconItem(val key: String, val label: String)

    // Hex String to Color
    fun getColor(hex: String): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (e: Exception) {
            Color.Gray
        }
    }
}
