package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // Can be Student ID, email, or a unique ID
    val role: String, // "STUDENT", "PARENT", "STAFF", "ADMIN"
    val name: String,
    val email: String,
    val phone: String,
    
    // Student-specific fields (default or empty if other role)
    val classLevel: String = "",
    val school: String = "",
    val walletBalance: Double = 0.0,
    val rewardPoints: Int = 0,
    val parentId: String = "", // Links student to parent user id
    
    // Parent-specific configurations for their child
    val dailyLimit: Double = 50.0,
    val weeklyLimit: Double = 250.0,
    val dailySpent: Double = 0.0,
    val blockedCategories: String = "", // Comma-separated (e.g. "Sodas,Fried Food")
    
    // Health profile (Managed by Parents/Students)
    val allergies: String = "", // Comma-separated (e.g. "Peanuts,Gluten,Shellfish")
    val medicalConditions: String = "", // e.g. "Diabetes", "Asthma"
    val dietPlan: String = "", // "None", "Vegan", "Vegetarian", "Keto", "Halal"
    val foodRestrictions: String = "", // e.g. "No beef", "Low sodium"
    val preferredFoods: String = "", // e.g. "Apples,Chicken Salad"
    val parentConsentStored: Boolean = false
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Meals", "Drinks", "Snacks", "Desserts"
    val price: Double,
    val calories: Int,
    val protein: Double, // grams
    val carbs: Double, // grams
    val fat: Double, // grams
    val allergens: String, // Comma-separated (e.g. "Gluten,Dairy")
    val isOutOfStock: Boolean = false,
    val imageUrl: String = "" // Optional asset/network URL
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderNumber: String, // e.g., "ORD-94812"
    val studentId: String,
    val studentName: String,
    val itemsJson: String, // JSON list of ordered items (name, price, quantity)
    val totalPrice: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // "PENDING", "PREPARING", "READY", "PICKED_UP"
    val pickupQrCode: String = "" // String containing safe verification token
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val type: String, // "DEPOSIT", "PURCHASE"
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetRole: String, // "STUDENT", "PARENT", "STAFF", "ADMIN"
    val userId: String, // The recipient user's ID
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
