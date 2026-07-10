package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.data.db.AlertEntity
import com.example.data.db.TransactionEntity
import com.example.data.db.UserEntity
import com.example.ui.components.QrCodeComponent
import com.example.ui.components.SchoolShieldLogo
import com.example.ui.viewmodel.NutriIdViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboard(
    viewModel: NutriIdViewModel,
    onLogout: () -> Unit
) {
    val parent by viewModel.currentUser.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val alerts by viewModel.alerts.collectAsState()
    val aiWeeklyReport by viewModel.aiWeeklyReport.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    // Find children linked to this parent (Arjun)
    val kids = allStudents.filter { it.parentId == parent?.id || it.id == "stu123" }
    val selectedChild = kids.firstOrNull()

    var activeTab by remember { mutableStateOf(0) } // 0 = Kid Profile, 1 = Wallet & Limits, 2 = Notifications, 3 = Reports
    var depositAmount by remember { mutableStateOf("") }
    var showDepositSuccess by remember { mutableStateOf(false) }

    // Child profile editing state
    var editAllergies by remember { mutableStateOf(selectedChild?.allergies ?: "Peanuts, Gluten") }
    var editDailyLimit by remember { mutableStateOf(selectedChild?.dailyLimit?.toString() ?: "25.0") }
    var editBlockedCategories by remember { mutableStateOf(selectedChild?.blockedCategories ?: "Desserts") }
    var editDietPlan by remember { mutableStateOf(selectedChild?.dietPlan ?: "Vegetarian") }
    var editMedicalConditions by remember { mutableStateOf(selectedChild?.medicalConditions ?: "Slight asthma") }
    var showProfileSavedMsg by remember { mutableStateOf(false) }

    // Synchronize edit fields when child loaded
    LaunchedEffect(selectedChild) {
        selectedChild?.let {
            editAllergies = it.allergies
            editDailyLimit = it.dailyLimit.toString()
            editBlockedCategories = it.blockedCategories
            editDietPlan = it.dietPlan
            editMedicalConditions = it.medicalConditions
        }
    }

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
                                "Parent Portal",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Parent: " + (parent?.name ?: "Sunita Sharma"),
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
                    icon = { Icon(Icons.Outlined.FamilyRestroom, contentDescription = "Child") },
                    label = { Text("Child") }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = "Wallet") },
                    label = { Text("Wallet") }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = {
                        BadgedBox(badge = {
                            val unread = alerts.filter { !it.isRead && it.targetRole == "PARENT" }
                            if (unread.isNotEmpty()) {
                                Badge { Text(unread.size.toString()) }
                            }
                        }) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = "Alerts")
                        }
                    },
                    label = { Text("Alerts") }
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Outlined.Assessment, contentDescription = "Reports") },
                    label = { Text("Reports") }
                )
                NavigationBarItem(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = "Parent") },
                    label = { Text("Parent") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedChild == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                when (activeTab) {
                    0 -> { // Child Profile & Health Tab
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Kid Quick Profile Header Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(
                                                MaterialTheme.colorScheme.secondary,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Face,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            selectedChild.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            "${selectedChild.school} | ${selectedChild.classLevel}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }

                            // Dynamic NutriID Student QR Code Card (Parents can show or scan this to verify diets & allergy exclusions)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.QrCode2,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                "NutriID Digital Student Card",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                "Scan to sync diet parameters & pay at canteen counter",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    QrCodeComponent(
                                        payload = selectedChild.id,
                                        size = 140.dp,
                                        qrColor = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = selectedChild.id,
                                        fontSize = 12.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // Health & Diet Editor Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Health & Diet Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Text(
                                        "Manage student allergies and dietary profiles. These will lock canteen checkouts instantly to prevent accidents.",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )

                                    OutlinedTextField(
                                        value = editAllergies,
                                        onValueChange = { editAllergies = it },
                                        label = { Text("Allergies (comma-separated, e.g. Peanuts, Gluten)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                                    )

                                    OutlinedTextField(
                                        value = editMedicalConditions,
                                        onValueChange = { editMedicalConditions = it },
                                        label = { Text("Medical Conditions (e.g. Asthma, Diabetes)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        leadingIcon = { Icon(Icons.Default.HealthAndSafety, contentDescription = null) }
                                    )

                                    // Diet Plan Selector
                                    Text("Diet Plan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("None", "Vegetarian", "Vegan", "Halal").forEach { diet ->
                                            Card(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                                    .clickable { editDietPlan = diet },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (editDietPlan.equals(diet, ignoreCase = true))
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    else
                                                        MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Text(diet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Button(
                                        onClick = {
                                            viewModel.updateStudentLimitsAndAllergies(
                                                studentId = selectedChild.id,
                                                dailyLimit = editDailyLimit.toDoubleOrNull() ?: 25.0,
                                                allergies = editAllergies,
                                                blockedCategories = editBlockedCategories,
                                                dietPlan = editDietPlan,
                                                medicalConditions = editMedicalConditions
                                            )
                                            showProfileSavedMsg = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("save_profile_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Save Health Settings")
                                    }

                                    if (showProfileSavedMsg) {
                                        Text(
                                            "Settings successfully updated and synced with School Portal!",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> { // Wallet Management & Limits Adjuster Tab
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Current Balance and Limits Widget
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        "${selectedChild.name}'s Current Wallet",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        "₹${String.format("%.2f", selectedChild.walletBalance)}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("DAILY LIMIT", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                                            Text("₹${String.format("%.2f", selectedChild.dailyLimit)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text("SPENT TODAY", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                                            Text("₹${String.format("%.2f", selectedChild.dailySpent)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text("REMAINING", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                                            val left = selectedChild.dailyLimit - selectedChild.dailySpent
                                            Text("₹${String.format("%.2f", if (left > 0) left else 0.0)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Wallet Top up Form
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Instantly Add Money", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }

                                    // Quick deposit selection
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(10.0, 20.0, 50.0).forEach { amt ->
                                            Button(
                                                onClick = { depositAmount = amt.toString() },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("+₹${amt.toInt()}")
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = depositAmount,
                                        onValueChange = { depositAmount = it },
                                        label = { Text("Deposit Amount (₹)") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("deposit_input"),
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )

                                    Button(
                                        onClick = {
                                            val amt = depositAmount.toDoubleOrNull()
                                            if (amt != null && amt > 0) {
                                                viewModel.addWalletMoney(selectedChild.id, amt) { success ->
                                                    if (success) {
                                                        showDepositSuccess = true
                                                        depositAmount = ""
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("deposit_submit_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Text("Complete Secure Payment", fontWeight = FontWeight.Bold)
                                    }

                                    if (showDepositSuccess) {
                                        Text(
                                            "Payment Successful! Wallet topped up instantly.",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            // Adjust Spending Limits & Food Category Blocking Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Spend Rules & Block Lists", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }

                                    OutlinedTextField(
                                        value = editDailyLimit,
                                        onValueChange = { editDailyLimit = it },
                                        label = { Text("Daily Purchase Limit (₹)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )

                                    OutlinedTextField(
                                        value = editBlockedCategories,
                                        onValueChange = { editBlockedCategories = it },
                                        label = { Text("Blocked Food Categories (e.g. Desserts, Snacks)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.updateStudentLimitsAndAllergies(
                                                studentId = selectedChild.id,
                                                dailyLimit = editDailyLimit.toDoubleOrNull() ?: 25.0,
                                                allergies = editAllergies,
                                                blockedCategories = editBlockedCategories,
                                                dietPlan = editDietPlan,
                                                medicalConditions = editMedicalConditions
                                            )
                                            showProfileSavedMsg = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary
                                        )
                                    ) {
                                        Text("Update Limits & Block List")
                                    }
                                }
                            }
                        }
                    }

                    2 -> { // Alerts & Activity Notifications Tab
                        val parentAlerts = alerts.filter { it.targetRole == "PARENT" && it.userId == parent?.id }
                        if (parentAlerts.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.NotificationsNone,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        "No Activity Notifications",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Notifications of student canteen purchases will appear here.",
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
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Live School Activity Logs",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        TextButton(onClick = {
                                            parent?.id?.let { viewModel.markAlertsAsRead(it) }
                                        }) {
                                            Text("Mark all read")
                                        }
                                    }
                                }

                                items(parentAlerts) { alert ->
                                    val isWarning = alert.title.contains("Limit") || alert.title.contains("Low") || alert.title.contains("Block")
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isWarning) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isWarning) MaterialTheme.colorScheme.error.copy(alpha = 0.3f) else Color.Transparent
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = if (isWarning) Icons.Default.Dangerous else Icons.Default.ShoppingCartCheckout,
                                                contentDescription = null,
                                                tint = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    alert.title,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    alert.message,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                                )
                                                Text(
                                                    SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(alert.timestamp)),
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> { // Gemini AI Nutrition & Spending Reports Tab
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                "Nutritional Insights & Spending Analysis",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // AI Weekly Nutrition Report Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("Weekly AI Health Report", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("Powered by Gemini 3.5-flash", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        IconButton(onClick = { viewModel.generateAiWeeklyNutritionReport() }) {
                                            Icon(Icons.Default.Refresh, contentDescription = "Refresh report")
                                        }
                                    }

                                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                                    if (isAiLoading) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator()
                                        }
                                    } else {
                                        Text(
                                            text = aiWeeklyReport.ifEmpty { "Generating analysis of Arjun's eating choices..." },
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }

                            // Historical Transactions & Spending Report Cards
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text("Meal and Wallet Ledger", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(bottom = 12.dp))
                                    
                                    val kidTxList = transactions.filter { it.studentId == selectedChild.id }
                                    if (kidTxList.isEmpty()) {
                                        Text("No transactions logged yet.", fontSize = 12.sp, color = Color.Gray)
                                    } else {
                                        kidTxList.forEach { tx ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(tx.description, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(tx.timestamp)),
                                                        fontSize = 10.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Text(
                                                    text = (if (tx.type == "DEPOSIT") "+" else "-") + "₹${String.format("%.2f", tx.amount)}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (tx.type == "DEPOSIT") MaterialTheme.colorScheme.primary else Color.Red
                                                )
                                            }
                                            Divider()
                                        }
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        ParentProfileScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
