package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApiClient
import com.example.data.db.AlertEntity
import com.example.data.db.AppDatabase
import com.example.data.db.MenuItemEntity
import com.example.data.db.OrderEntity
import com.example.data.db.TransactionEntity
import com.example.data.db.UserEntity
import com.example.data.repository.NutriIdRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NutriIdViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = NutriIdRepository(database)

    // --- Persisted Theme Switcher ---
    private val prefs = application.getSharedPreferences("nutriid_prefs", android.content.Context.MODE_PRIVATE)
    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("is_dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        val newValue = !_isDarkTheme.value
        _isDarkTheme.value = newValue
        prefs.edit().putBoolean("is_dark_theme", newValue).apply()
    }

    private val TAG = "NutriIdViewModel"

    // --- Authentication & Session States ---
    private val _currentUserId = MutableStateFlow<String>("")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // --- UI/UX States ---
    private val _cart = MutableStateFlow<List<MenuItemEntity>>(emptyList())
    val cart: StateFlow<List<MenuItemEntity>> = _cart.asStateFlow()

    private val _activeOrder = MutableStateFlow<OrderEntity?>(null)
    val activeOrder: StateFlow<OrderEntity?> = _activeOrder.asStateFlow()

    // --- AI Suggestions States ---
    private val _aiRecommendation = MutableStateFlow<String>("")
    val aiRecommendation: StateFlow<String> = _aiRecommendation.asStateFlow()

    private val _aiAllergenWarning = MutableStateFlow<String>("")
    val aiAllergenWarning: StateFlow<String> = _aiAllergenWarning.asStateFlow()

    private val _aiWeeklyReport = MutableStateFlow<String>("")
    val aiWeeklyReport: StateFlow<String> = _aiWeeklyReport.asStateFlow()

    private val _aiCanteenPrediction = MutableStateFlow<String>("")
    val aiCanteenPrediction: StateFlow<String> = _aiCanteenPrediction.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // --- Dynamic Streams from Repository ---
    val menuItems: StateFlow<List<MenuItemEntity>> = repository.allMenuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<AlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<UserEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // --- Authentication ---
    fun loginWithEmail(email: String, role: String) {
        viewModelScope.launch {
            _loginError.value = null
            val user = repository.getUserByEmail(email)
            if (user != null) {
                if (user.role.equals(role, ignoreCase = true)) {
                    _currentUserId.value = user.id
                    _currentUser.value = user
                    loadSessionDataForRole(user)
                } else {
                    _loginError.value = "User found, but does not have the '$role' role."
                }
            } else {
                _loginError.value = "Invalid email or credentials for '$role'."
            }
        }
    }

    fun loginWithStudentId(id: String) {
        viewModelScope.launch {
            _loginError.value = null
            val user = repository.getUserSync(id)
            if (user != null && user.role == "STUDENT") {
                _currentUserId.value = user.id
                _currentUser.value = user
                loadSessionDataForRole(user)
            } else {
                _loginError.value = "Invalid School ID. Please try 'stu123'."
            }
        }
    }

    fun loginDemoUser(role: String) {
        viewModelScope.launch {
            _loginError.value = null
            val id = when (role) {
                "STUDENT" -> "stu123"
                "PARENT" -> "parent456"
                "STAFF" -> "staff789"
                "ADMIN" -> "admin999"
                else -> ""
            }
            val user = repository.getUserSync(id)
            if (user != null) {
                _currentUserId.value = user.id
                _currentUser.value = user
                loadSessionDataForRole(user)
            } else {
                _loginError.value = "Demo user for role $role not found."
            }
        }
    }

    fun logout() {
        _currentUserId.value = ""
        _currentUser.value = null
        _cart.value = emptyList()
        _activeOrder.value = null
        _aiRecommendation.value = ""
        _aiAllergenWarning.value = ""
        _aiWeeklyReport.value = ""
        _aiCanteenPrediction.value = ""
        _loginError.value = null
    }

    fun markAlertsAsRead(userId: String) {
        viewModelScope.launch {
            repository.markAlertsAsRead(userId)
        }
    }

    private fun loadSessionDataForRole(user: UserEntity) {
        viewModelScope.launch {
            // Fetch reactive state updates of the active user
            repository.getUser(user.id).collect { updated ->
                _currentUser.value = updated
            }
        }
        // Warm up AI suggestions automatically
        generateAiMealRecommendations()
        if (user.role == "PARENT") {
            generateAiWeeklyNutritionReport()
        } else if (user.role == "STAFF" || user.role == "ADMIN") {
            generateAiCanteenDemandPrediction()
        }
    }

    // --- Student Cart Management ---
    fun addToCart(item: MenuItemEntity) {
        val currentCart = _cart.value.toMutableList()
        currentCart.add(item)
        _cart.value = currentCart
    }

    fun removeFromCart(item: MenuItemEntity) {
        val currentCart = _cart.value.toMutableList()
        currentCart.remove(item)
        _cart.value = currentCart
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun processCheckout(onSuccess: (OrderEntity) -> Unit, onError: (String) -> Unit) {
        val studentId = _currentUserId.value
        val items = _cart.value
        if (items.isEmpty()) {
            onError("Cart is empty!")
            return
        }

        val total = items.sumOf { it.price }
        viewModelScope.launch {
            val result = repository.processPurchase(studentId, items, total)
            if (result.isSuccess) {
                val order = result.getOrThrow()
                _activeOrder.value = order
                _cart.value = emptyList() // Clear cart on success
                onSuccess(order)
            } else {
                onError(result.exceptionOrNull()?.message ?: "Checkout failed")
            }
        }
    }

    // --- QR-based Checkout for Touchless Transactions ---
    fun processQrCheckout(studentId: String, items: List<MenuItemEntity>, onSuccess: (OrderEntity) -> Unit, onError: (String) -> Unit) {
        if (items.isEmpty()) {
            onError("Tray is empty! Please add menu items to purchase.")
            return
        }
        val total = items.sumOf { it.price }
        viewModelScope.launch {
            val result = repository.processPurchase(studentId, items, total)
            if (result.isSuccess) {
                val order = result.getOrThrow()
                onSuccess(order)
            } else {
                onError(result.exceptionOrNull()?.message ?: "Checkout failed")
            }
        }
    }

    suspend fun getStudentSync(studentId: String): UserEntity? {
        return repository.getUserSync(studentId)
    }

    // --- Parent Wallet Top-up ---
    fun addWalletMoney(studentId: String, amount: Double, onCompleted: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.addWalletMoney(studentId, amount)
            onCompleted(success)
        }
    }

    // --- Parent Update Limits & Preferences ---
    fun updateStudentLimitsAndAllergies(
        studentId: String,
        dailyLimit: Double,
        allergies: String,
        blockedCategories: String,
        dietPlan: String,
        medicalConditions: String
    ) {
        viewModelScope.launch {
            val student = repository.getUserSync(studentId)
            if (student != null) {
                val updated = student.copy(
                    dailyLimit = dailyLimit,
                    allergies = allergies,
                    blockedCategories = blockedCategories,
                    dietPlan = dietPlan,
                    medicalConditions = medicalConditions
                )
                repository.updateUser(updated)
                
                // Add alert
                repository.insertAlert(
                    AlertEntity(
                        targetRole = "STUDENT",
                        userId = studentId,
                        title = "⚙️ Health Profile Updated",
                        message = "Your parents have updated your daily spending limit to $${String.format("%.2f", dailyLimit)} and set dietary restrictions."
                    )
                )
            }
        }
    }

    fun updateUserProfile(user: UserEntity) {
        viewModelScope.launch {
            repository.updateUser(user)
            _currentUser.value = user
        }
    }

    // --- Canteen Staff Controls ---
    fun updateOrderStatus(orderNumber: String, newStatus: String) {
        viewModelScope.launch {
            val order = orders.value.find { it.orderNumber == orderNumber }
            if (order != null) {
                val updated = order.copy(status = newStatus)
                repository.updateOrder(updated)

                // Notify student
                val messageText = when (newStatus) {
                    "PREPARING" -> "Your order ${order.orderNumber} is now being prepared by Chef Mario!"
                    "READY" -> "Ding! Your order ${order.orderNumber} is ready for pickup! Show your QR code at the counter."
                    "PICKED_UP" -> "Thank you! Order ${order.orderNumber} has been successfully collected."
                    else -> "Your order status is updated to $newStatus"
                }

                repository.insertAlert(
                    AlertEntity(
                        targetRole = "STUDENT",
                        userId = order.studentId,
                        title = "🍽️ Order Status: $newStatus",
                        message = messageText
                    )
                )

                if (newStatus == "PICKED_UP" || newStatus == "READY") {
                    _activeOrder.value = updated
                }
            }
        }
    }

    fun addMenuItem(name: String, category: String, price: Double, calories: Int, protein: Double, carbs: Double, fat: Double, allergens: String) {
        viewModelScope.launch {
            val newItem = MenuItemEntity(
                name = name,
                category = category,
                price = price,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                allergens = allergens
            )
            repository.insertMenuItem(newItem)
        }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.deleteMenuItem(item)
        }
    }

    fun toggleOutOfStock(item: MenuItemEntity) {
        viewModelScope.launch {
            val updated = item.copy(isOutOfStock = !item.isOutOfStock)
            repository.updateMenuItem(updated)
        }
    }

    // --- School Admin Controls ---
    fun registerStudent(name: String, email: String, schoolId: String, classLevel: String, allergies: String, initialWallet: Double) {
        viewModelScope.launch {
            val newStudent = UserEntity(
                id = schoolId,
                role = "STUDENT",
                name = name,
                email = email,
                phone = "1-555-010-0000",
                classLevel = classLevel,
                school = "Vadanta International School",
                walletBalance = initialWallet,
                parentId = "parent456", // Mock parent link
                allergies = allergies,
                parentConsentStored = true
            )
            repository.insertUser(newStudent)
            
            repository.insertAlert(
                AlertEntity(
                    targetRole = "ADMIN",
                    userId = "admin999",
                    title = "✅ Student Registered",
                    message = "Successfully added student $name ($schoolId) in $classLevel."
                )
            )
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            repository.deleteUserById(userId)
        }
    }

    fun postSchoolAnnouncement(title: String, message: String) {
        viewModelScope.launch {
            // Post notification to student & parent
            repository.insertAlert(
                AlertEntity(
                    targetRole = "STUDENT",
                    userId = "stu123",
                    title = "📢 Announcement: $title",
                    message = message
                )
            )
            repository.insertAlert(
                AlertEntity(
                    targetRole = "PARENT",
                    userId = "parent456",
                    title = "📢 School Announcement: $title",
                    message = message
                )
            )
        }
    }

    // --- AI REST Queries (Gemini Model 3.5-flash) ---
    fun generateAiMealRecommendations() {
        val student = _currentUser.value ?: return
        if (student.role != "STUDENT") return

        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Based on a student named ${student.name} with allergies: '${student.allergies}', diet preferences: '${student.dietPlan}', and target daily limit remaining: $${String.format("%.2f", student.dailyLimit - student.dailySpent)}. Recommend 2 healthy menu items or combinations from the canteen. Keep it to 3 highly actionable bullet points with clean markdown."
            val response = GeminiApiClient.generateContent(
                prompt = prompt,
                systemInstruction = "You are NutriID AI, a school canteen nutritional coach that helps students make optimized, protein-rich, allergy-safe food selections."
            )
            _aiRecommendation.value = response
            _isAiLoading.value = false
        }
    }

    fun checkItemAllergensWithAi(itemName: String, itemAllergens: String) {
        val student = _currentUser.value ?: return
        if (student.role != "STUDENT") return

        viewModelScope.launch {
            val prompt = "Student ${student.name} is allergic to: '${student.allergies}'. The canteen food '${itemName}' lists ingredients or allergens: '${itemAllergens}'. Analyze if this is safe to eat or if there is a cross-contamination hazard. Keep response to 2 short sentences."
            val response = GeminiApiClient.generateContent(prompt)
            _aiAllergenWarning.value = response
        }
    }

    fun generateAiWeeklyNutritionReport() {
        val parent = _currentUser.value ?: return
        if (parent.role != "PARENT") return

        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Create a brief Weekly Nutrition Report and analysis for parent ${parent.name} about student Alex Carter's healthy habits. Alex is a Vegetarian, has a Peanut allergy, and loves Salads. Highlight caloric balance and macronutrient optimization in 4 brief bullet points."
            val response = GeminiApiClient.generateContent(
                prompt = prompt,
                systemInstruction = "You are NutriID AI Health Advisor, generating professional, comforting, highly informative weekly food summaries for school parents."
            )
            _aiWeeklyReport.value = response
            _isAiLoading.value = false
        }
    }

    fun generateAiCanteenDemandPrediction() {
        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Predict canteen demand and food waste reduction insights for tomorrow based on school enrollment (820 active students) and warm sunny weather (80°F). Suggest which categories (salads vs warm pastas) will trend. Provide 3 high-impact bullets for canteen staff."
            val response = GeminiApiClient.generateContent(
                prompt = prompt,
                systemInstruction = "You are NutriID AI Canteen Optimization Expert, assisting chefs and canteen managers with food stock forecasting and waste reduction suggestions."
            )
            _aiCanteenPrediction.value = response
            _isAiLoading.value = false
        }
    }
}
