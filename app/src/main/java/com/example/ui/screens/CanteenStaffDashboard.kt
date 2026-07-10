package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.MenuItemEntity
import com.example.ui.components.CanteenAdminAnalyticsDashboard
import com.example.ui.components.QrScannerComponent
import com.example.ui.components.SchoolShieldLogo
import com.example.ui.viewmodel.NutriIdViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanteenStaffDashboard(
    viewModel: NutriIdViewModel,
    onLogout: () -> Unit
) {
    val menuItems by viewModel.menuItems.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val aiCanteenPrediction by viewModel.aiCanteenPrediction.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Incoming Orders, 1 = Menu Management, 2 = Inventory, 3 = Analytics & AI
    var showAddItemDialog by remember { mutableStateOf(false) }

    // Form fields for Add Menu Item
    var newFoodName by remember { mutableStateOf("") }
    var newFoodCategory by remember { mutableStateOf("Meals") }
    var newFoodPrice by remember { mutableStateOf("") }
    var newFoodCalories by remember { mutableStateOf("") }
    var newFoodProtein by remember { mutableStateOf("") }
    var newFoodCarbs by remember { mutableStateOf("") }
    var newFoodFat by remember { mutableStateOf("") }
    var newFoodAllergens by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SchoolShieldLogo(
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Canteen Staff Hub",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Operator: Chef Sanjay",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                actions = {
                    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Log out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = {
                        val uncompleted = orders.filter { it.status != "PICKED_UP" }.size
                        BadgedBox(badge = {
                            if (uncompleted > 0) {
                                Badge { Text(uncompleted.toString()) }
                            }
                        }) {
                            Icon(Icons.Outlined.Kitchen, contentDescription = "Kitchen Orders")
                        }
                    },
                    label = { Text("Kitchen") }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Outlined.QrCodeScanner, contentDescription = "QR Scanner") },
                    label = { Text("Scanner") }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Outlined.EditNote, contentDescription = "Menu Edit") },
                    label = { Text("Menu") }
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Outlined.Inventory2, contentDescription = "Stock") },
                    label = { Text("Inventory") }
                )
                NavigationBarItem(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    icon = { Icon(Icons.Outlined.TrendingUp, contentDescription = "Metrics") },
                    label = { Text("Analytics") }
                )
                NavigationBarItem(
                    selected = activeTab == 5,
                    onClick = { activeTab = 5 },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = "Chef Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> { // Incoming Orders List
                    val activeOrders = orders.filter { it.status != "PICKED_UP" }
                    if (activeOrders.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.HourglassEmpty,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "No Active Orders",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "New incoming orders will appear here for preparation.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    "Incoming Orders & Prep List",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }

                            items(activeOrders) { order ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                                Text("Student: ${order.studentName}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = when (order.status) {
                                                            "PENDING" -> Color(0xFFF59E0B).copy(alpha = 0.1f)
                                                            "PREPARING" -> Color(0xFF3B82F6).copy(alpha = 0.1f)
                                                            "READY" -> Color(0xFF10B981).copy(alpha = 0.1f)
                                                            else -> Color(0xFF64748B).copy(alpha = 0.1f)
                                                        },
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = order.status,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (order.status) {
                                                        "PENDING" -> Color(0xFFD97706)
                                                        "PREPARING" -> Color(0xFF2563EB)
                                                        "READY" -> Color(0xFF059669)
                                                        else -> Color(0xFF475569)
                                                    }
                                                )
                                            }
                                        }

                                        Divider(modifier = Modifier.padding(vertical = 12.dp))

                                        // Render individual food item lists
                                        order.itemsJson.split(";").forEach { itemStr ->
                                            val parts = itemStr.split(",")
                                            if (parts.size >= 3) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${parts[0]} x${parts[2]}",
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Text(
                                                        text = "₹${parts[1]}",
                                                        fontSize = 14.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Kitchen Status Progression Controls
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            when (order.status) {
                                                "PENDING" -> {
                                                    Button(
                                                        onClick = { viewModel.updateOrderStatus(order.orderNumber, "PREPARING") },
                                                        modifier = Modifier.weight(1f),
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("Accept & Prep")
                                                    }
                                                }
                                                "PREPARING" -> {
                                                    Button(
                                                        onClick = { viewModel.updateOrderStatus(order.orderNumber, "READY") },
                                                        modifier = Modifier.weight(1f),
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("Set Ready")
                                                    }
                                                }
                                                "READY" -> {
                                                    Button(
                                                        onClick = { viewModel.updateOrderStatus(order.orderNumber, "PICKED_UP") },
                                                        modifier = Modifier.weight(1f),
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Collected")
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

                1 -> {
                    QrScannerComponent(viewModel = viewModel)
                }

                2 -> { // Menu Management List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Canteen Master Menu",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { showAddItemDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("add_item_fab")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Item", fontSize = 12.sp)
                                }
                            }
                        }

                        items(menuItems) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isOutOfStock) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (item.isOutOfStock) Color.Gray else MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text(
                                                "₹${String.format("%.2f", item.price)}",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                item.category,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    // Controls: Out-of-stock toggle & Delete button
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            if (item.isOutOfStock) "Out of Stock" else "In Stock",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (item.isOutOfStock) Color.Red else Color.Gray,
                                            modifier = Modifier.padding(end = 4.dp)
                                        )
                                        Switch(
                                            checked = !item.isOutOfStock,
                                            onCheckedChange = { viewModel.toggleOutOfStock(item) },
                                            modifier = Modifier.testTag("stock_switch_${item.id}")
                                        )

                                        IconButton(onClick = { viewModel.deleteMenuItem(item) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> { // Canteen Inventory Stock Levels
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Ingredient Inventory & Alert Levels",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Hardcoded warning items (Low Stock alerts)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD97706))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.ReportProblem, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Low Stock Warning Alert", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF92400E))
                                    Text("Fresh Avocado & Lettuce bundles are running critically low. Predictor expects high demand tomorrow due to sports day warm temperatures.", fontSize = 12.sp, color = Color(0xFF92400E))
                                }
                            }
                        }

                        // Ingredient listing
                        listOf(
                            "Fresh Salmon Fillet" to 42,
                            "Chicken Breast Strips" to 15,
                            "Fresh Avocado Halves" to 3, // LOW
                            "Organic Tofu Blocks" to 22,
                            "Crispy Salad Lettuce" to 2, // LOW
                            "Organic Coconut Water" to 68,
                            "French Fries Bags" to 5
                        ).forEach { (ingredient, stock) ->
                            val isLow = stock <= 5
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(if (isLow) Color.Red else Color.Green, CircleShape)
                                                .align(Alignment.CenterVertically)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(ingredient, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    }

                                    Text(
                                        text = "$stock units left",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLow) Color.Red else MaterialTheme.colorScheme.primary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                4 -> { // Canteen Analytics & AI Predictive Demand
                    CanteenAdminAnalyticsDashboard(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                5 -> {
                    ChefProfileScreen(viewModel = viewModel)
                }
            }
        }
    }

    // Add Menu Item Dialog
    if (showAddItemDialog) {
        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text("Add Canteen Menu Item", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newFoodName,
                        onValueChange = { newFoodName = it },
                        label = { Text("Food Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_item_name_input")
                    )

                    Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Meals", "Drinks", "Snacks", "Desserts").forEach { cat ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .clickable { newFoodCategory = cat },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (newFoodCategory == cat)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(cat, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newFoodPrice,
                        onValueChange = { newFoodPrice = it },
                        label = { Text("Price (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_item_price_input")
                    )
                    OutlinedTextField(
                        value = newFoodCalories,
                        onValueChange = { newFoodCalories = it },
                        label = { Text("Calories (kcal)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = newFoodProtein,
                            onValueChange = { newFoodProtein = it },
                            label = { Text("Protein (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newFoodCarbs,
                            onValueChange = { newFoodCarbs = it },
                            label = { Text("Carbs (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newFoodFat,
                            onValueChange = { newFoodFat = it },
                            label = { Text("Fat (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = newFoodAllergens,
                        onValueChange = { newFoodAllergens = it },
                        label = { Text("Allergens (e.g. Gluten, Dairy)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val priceVal = newFoodPrice.toDoubleOrNull() ?: 5.0
                        val calVal = newFoodCalories.toIntOrNull() ?: 300
                        val proteinVal = newFoodProtein.toDoubleOrNull() ?: 10.0
                        val carbsVal = newFoodCarbs.toDoubleOrNull() ?: 30.0
                        val fatVal = newFoodFat.toDoubleOrNull() ?: 5.0

                        if (newFoodName.isNotEmpty()) {
                            viewModel.addMenuItem(
                                name = newFoodName,
                                category = newFoodCategory,
                                price = priceVal,
                                calories = calVal,
                                protein = proteinVal,
                                carbs = carbsVal,
                                fat = fatVal,
                                allergens = newFoodAllergens
                            )

                            // Reset fields & dismiss
                            newFoodName = ""
                            newFoodPrice = ""
                            newFoodCalories = ""
                            newFoodProtein = ""
                            newFoodCarbs = ""
                            newFoodFat = ""
                            newFoodAllergens = ""
                            showAddItemDialog = false
                        }
                    },
                    modifier = Modifier.testTag("add_item_dialog_confirm")
                ) {
                    Text("Add Item")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddItemDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
