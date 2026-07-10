package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class NutriIdRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val menuItemDao = db.menuItemDao()
    private val orderDao = db.orderDao()
    private val transactionDao = db.transactionDao()
    private val alertDao = db.alertDao()

    // --- Flows ---
    val allStudents: Flow<List<UserEntity>> = userDao.getAllStudents()
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()
    val allMenuItems: Flow<List<MenuItemEntity>> = menuItemDao.getAllMenuItems()
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allAlerts: Flow<List<AlertEntity>> = alertDao.getAllAlerts()

    fun getUser(id: String): Flow<UserEntity?> = userDao.getUser(id)
    fun getStudentsForParent(parentId: String): Flow<List<UserEntity>> = userDao.getStudentsForParent(parentId)
    fun getOrdersForStudent(studentId: String): Flow<List<OrderEntity>> = orderDao.getOrdersForStudent(studentId)
    fun getTransactionsForStudent(studentId: String): Flow<List<TransactionEntity>> = transactionDao.getTransactionsForStudent(studentId)
    fun getAlertsForUser(userId: String): Flow<List<AlertEntity>> = alertDao.getAlertsForUser(userId)

    // --- User Management ---
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)
    suspend fun deleteUserById(id: String) = userDao.deleteUserById(id)
    suspend fun getUserByEmail(email: String): UserEntity? = userDao.getUserByEmail(email)
    suspend fun getUserSync(id: String): UserEntity? = userDao.getUserSync(id)

    // --- Menu Management ---
    suspend fun insertMenuItem(item: MenuItemEntity) = menuItemDao.insertMenuItem(item)
    suspend fun updateMenuItem(item: MenuItemEntity) = menuItemDao.updateMenuItem(item)
    suspend fun deleteMenuItem(item: MenuItemEntity) = menuItemDao.deleteMenuItem(item)
    suspend fun deleteMenuItemById(id: Int) = menuItemDao.deleteMenuItemById(id)

    // --- Alert Management ---
    suspend fun insertAlert(alert: AlertEntity) = alertDao.insertAlert(alert)
    suspend fun markAlertsAsRead(userId: String) = alertDao.markAlertsAsRead(userId)

    // --- Order Updates ---
    suspend fun updateOrder(order: OrderEntity) = orderDao.updateOrder(order)

    // --- Core Payment & Ordering Transaction ---
    suspend fun processPurchase(
        studentId: String,
        items: List<MenuItemEntity>,
        totalPrice: Double
    ): Result<OrderEntity> {
        val student = userDao.getUserSync(studentId) ?: return Result.failure(Exception("Student not found"))

        // 1. Check Wallet Balance
        if (student.walletBalance < totalPrice) {
            // Trigger alert for low balance
            alertDao.insertAlert(
                AlertEntity(
                    targetRole = "PARENT",
                    userId = student.parentId.ifEmpty { "parent456" },
                    title = "⚠️ Low Balance Alert",
                    message = "Arjun tried to purchase meals but has insufficient funds (₹${String.format("%.2f", student.walletBalance)} available, need ₹${String.format("%.2f", totalPrice)})."
                )
            )
            return Result.failure(Exception("Insufficient wallet balance (₹${String.format("%.2f", student.walletBalance)}). Please ask your parent to top up."))
        }

        // 2. Check Spending Limits
        val newDailySpent = student.dailySpent + totalPrice
        if (newDailySpent > student.dailyLimit) {
            // Trigger alert for limit breach
            alertDao.insertAlert(
                AlertEntity(
                    targetRole = "PARENT",
                    userId = student.parentId.ifEmpty { "parent456" },
                    title = "🚫 Spending Limit Exceeded",
                    message = "Arjun's purchase of ₹${String.format("%.2f", totalPrice)} was blocked because it exceeds their daily spending limit of ₹${String.format("%.2f", student.dailyLimit)}."
                )
            )
            return Result.failure(Exception("Daily spending limit of ₹${String.format("%.2f", student.dailyLimit)} exceeded. Remaining allowance: ₹${String.format("%.2f", student.dailyLimit - student.dailySpent)}."))
        }

        // 3. Deduct Wallet & Update Student Records
        val updatedStudent = student.copy(
            walletBalance = student.walletBalance - totalPrice,
            dailySpent = newDailySpent,
            rewardPoints = student.rewardPoints + (totalPrice.toInt() / 10) // 1 point per 10 Rupees
        )
        userDao.updateUser(updatedStudent)

        // 4. Generate Order & Digital Receipt
        val orderNum = "ORD-${Random.nextInt(10000, 99999)}"
        val itemsSummary = items.joinToString(", ") { "${it.name} (x1)" }
        val itemsJson = items.joinToString(";") { "${it.name},${it.price},1" } // Custom serialization

        val order = OrderEntity(
            orderNumber = orderNum,
            studentId = studentId,
            studentName = student.name,
            itemsJson = itemsJson,
            totalPrice = totalPrice,
            status = "PENDING",
            pickupQrCode = "VERIFY:$orderNum:$studentId"
        )
        orderDao.insertOrder(order)

        // 5. Create Transaction Record
        transactionDao.insertTransaction(
            TransactionEntity(
                studentId = studentId,
                type = "PURCHASE",
                amount = totalPrice,
                description = "Purchased: $itemsSummary"
            )
        )

        // 6. Create Parent Alerts
        alertDao.insertAlert(
            AlertEntity(
                targetRole = "PARENT",
                userId = student.parentId.ifEmpty { "parent456" },
                title = "🛍️ Purchase Successful",
                message = "${student.name} purchased $itemsSummary for ₹${String.format("%.2f", totalPrice)}. Remaining balance: ₹${String.format("%.2f", updatedStudent.walletBalance)}."
            )
        )

        // Check if remaining balance is low (< ₹100.00)
        if (updatedStudent.walletBalance < 100.00) {
            alertDao.insertAlert(
                AlertEntity(
                    targetRole = "PARENT",
                    userId = student.parentId.ifEmpty { "parent456" },
                    title = "⚠️ Low Balance Warning",
                    message = "${student.name}'s wallet balance is critically low at ₹${String.format("%.2f", updatedStudent.walletBalance)}. Tap to add money."
                )
            )

            // Alert Student too
            alertDao.insertAlert(
                AlertEntity(
                    targetRole = "STUDENT",
                    userId = studentId,
                    title = "⚠️ Wallet Balance Low",
                    message = "Your wallet balance is ₹${String.format("%.2f", updatedStudent.walletBalance)}. Please remind your parents to top up!"
                )
            )
        }

        // Notify Canteen
        alertDao.insertAlert(
            AlertEntity(
                targetRole = "STAFF",
                userId = "staff789",
                title = "📦 New Incoming Order",
                message = "Order $orderNum received from ${student.name} (₹${String.format("%.2f", totalPrice)})."
            )
        )

        return Result.success(order)
    }

    suspend fun addWalletMoney(studentId: String, amount: Double): Boolean {
        val student = userDao.getUserSync(studentId) ?: return false
        val updatedStudent = student.copy(walletBalance = student.walletBalance + amount)
        userDao.updateUser(updatedStudent)

        transactionDao.insertTransaction(
            TransactionEntity(
                studentId = studentId,
                type = "DEPOSIT",
                amount = amount,
                description = "Wallet top-up via Parent Portal"
            )
        )

        // Alert student
        alertDao.insertAlert(
            AlertEntity(
                targetRole = "STUDENT",
                userId = studentId,
                title = "💵 Wallet Topped Up!",
                message = "Your parent added ₹${String.format("%.2f", amount)} to your wallet. Current balance: ₹${String.format("%.2f", updatedStudent.walletBalance)}."
            )
        )

        // Alert parent confirmation
        alertDao.insertAlert(
            AlertEntity(
                targetRole = "PARENT",
                userId = student.parentId.ifEmpty { "parent456" },
                title = "✅ Deposit Completed",
                message = "Successfully deposited ₹${String.format("%.2f", amount)} into ${student.name}'s wallet."
            )
        )

        return true
    }

    // --- Sample Data Initializer ---
    suspend fun seedDatabaseIfEmpty() {
        // Only seed if empty
        val existingUsers = userDao.getAllUsers().firstOrNull() ?: emptyList()
        if (existingUsers.isNotEmpty()) return

        // 1. Users Setup
        val student = UserEntity(
            id = "stu123",
            role = "STUDENT",
            name = "Arjun Sharma",
            email = "arjun@vedanta.edu.in",
            phone = "+91 98765 43210",
            classLevel = "Class 8B",
            school = "Vadanta International School",
            walletBalance = 1500.00,
            rewardPoints = 350,
            parentId = "parent456",
            dailyLimit = 300.0,
            weeklyLimit = 1500.0,
            dailySpent = 0.0,
            allergies = "Peanuts, Mustard",
            medicalConditions = "Slight asthma",
            dietPlan = "Vegetarian",
            foodRestrictions = "Low sodium preferences",
            preferredFoods = "Paneer Rice, Fruit Salad",
            parentConsentStored = true
        )

        val parent = UserEntity(
            id = "parent456",
            role = "PARENT",
            name = "Sunita Sharma",
            email = "parent@vedanta.edu.in",
            phone = "+91 98765 43211"
        )

        val staff = UserEntity(
            id = "staff789",
            role = "STAFF",
            name = "Chef Sanjay",
            email = "chef@vedanta.edu.in",
            phone = "+91 98765 43212"
        )

        val admin = UserEntity(
            id = "admin999",
            role = "ADMIN",
            name = "Dr. Anita Nair",
            email = "principal@vedanta.edu.in",
            phone = "+91 98765 43213"
        )

        userDao.insertUser(student)
        userDao.insertUser(parent)
        userDao.insertUser(staff)
        userDao.insertUser(admin)

        // 2. Menu Items Setup
        val menuItems = listOf(
            MenuItemEntity(
                name = "Paneer Tikka Rice Bowl",
                category = "Meals",
                price = 120.00,
                calories = 480,
                protein = 24.0,
                carbs = 55.0,
                fat = 12.0,
                allergens = "Gluten, Dairy",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Tandoori Chicken Salad",
                category = "Meals",
                price = 150.00,
                calories = 340,
                protein = 28.0,
                carbs = 14.0,
                fat = 9.0,
                allergens = "",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Masala Sprouted Salad",
                category = "Meals",
                price = 60.00,
                calories = 310,
                protein = 16.0,
                carbs = 42.0,
                fat = 6.0,
                allergens = "Soy",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Veg Hakka Noodles",
                category = "Meals",
                price = 80.00,
                calories = 590,
                protein = 14.0,
                carbs = 70.0,
                fat = 18.0,
                allergens = "Peanuts, Gluten",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Mango Lassi (Low Fat)",
                category = "Drinks",
                price = 50.00,
                calories = 210,
                protein = 3.0,
                carbs = 22.0,
                fat = 11.0,
                allergens = "Dairy",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Fresh Nariyal Paani",
                category = "Drinks",
                price = 40.00,
                calories = 45,
                protein = 0.0,
                carbs = 11.0,
                fat = 0.0,
                allergens = "",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Fresh Guava Slices",
                category = "Snacks",
                price = 30.00,
                calories = 70,
                protein = 0.5,
                carbs = 18.0,
                fat = 0.2,
                allergens = "",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Masala Baked Fries",
                category = "Snacks",
                price = 45.00,
                calories = 380,
                protein = 4.0,
                carbs = 48.0,
                fat = 16.0,
                allergens = "",
                imageUrl = ""
            ),
            MenuItemEntity(
                name = "Gajar Halwa (Low Sugar)",
                category = "Desserts",
                price = 50.00,
                calories = 350,
                protein = 4.0,
                carbs = 40.0,
                fat = 19.0,
                allergens = "Gluten, Dairy",
                imageUrl = ""
            )
        )

        for (item in menuItems) {
            menuItemDao.insertMenuItem(item)
        }

        // 3. Transactions & Alerts Seed
        transactionDao.insertTransaction(
            TransactionEntity(
                studentId = "stu123",
                type = "DEPOSIT",
                amount = 2000.00,
                description = "Initial parents allowance"
            )
        )
        transactionDao.insertTransaction(
            TransactionEntity(
                studentId = "stu123",
                type = "PURCHASE",
                amount = 150.00,
                description = "Purchased: Tandoori Chicken Salad (x1)"
            )
        )

        alertDao.insertAlert(
            AlertEntity(
                targetRole = "PARENT",
                userId = "parent456",
                title = "🛍️ Purchase Successful",
                message = "Arjun purchased Tandoori Chicken Salad (x1) for ₹150.00. Remaining balance: ₹1500.00."
            )
        )
        alertDao.insertAlert(
            AlertEntity(
                targetRole = "STUDENT",
                userId = "stu123",
                title = "👋 Welcome to NutriID",
                message = "Scan your QR at the canteen, choose healthy meals, and earn double reward points today!"
            )
        )
    }
}
