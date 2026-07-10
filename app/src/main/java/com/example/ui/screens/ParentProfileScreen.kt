package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.TransactionEntity
import com.example.data.db.UserEntity
import com.example.ui.components.SchoolShieldLogo
import com.example.ui.viewmodel.NutriIdViewModel
import java.text.SimpleDateFormat
import java.util.*

private val BrandBlue = Color(0xFF174EA6)
private val BrandDarkBlue = Color(0xFF0D2C54)
private val BrandLightBg = Color(0xFFE8F0FE)
private val BrandGreen = Color(0xFF2EAF5D)
private val BrandGold = Color(0xFFC8A343)
private val BrandRed = Color(0xFFE53935)
private val GlassBorderColor = Color(0xFFE2E8F0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentProfileScreen(
    viewModel: NutriIdViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val parentUser by viewModel.currentUser.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    // Pick first child for linked status
    val linkedChild = allStudents.firstOrNull { it.parentId == parentUser?.id } ?: allStudents.firstOrNull()

    parentUser?.let { parent ->
        var isEditingParent by remember { mutableStateOf(false) }
        var isEditingChildHealth by remember { mutableStateOf(false) }
        var activeTabSelected by remember { mutableStateOf(0) } // 0: Child Wallet, 1: Child Health, 2: Parent Profile & Payments

        // Editable Parent Contact Info
        var editParentName by remember(parent) { mutableStateOf(parent.name.ifEmpty { "Sunita Sharma" }) }
        var editParentPhone by remember(parent) { mutableStateOf(parent.phone.ifEmpty { "+91 98765 43210" }) }
        var editParentEmail by remember(parent) { mutableStateOf(parent.email.ifEmpty { "sunita.sharma@gmail.com" }) }
        var editParentAddress by remember { mutableStateOf("Flat 402, Vedanta Heights, New Delhi, India") }

        // Top-up amount state
        var topupAmountStr by remember { mutableStateOf("") }
        var selectedPaymentMethod by remember { mutableStateOf("UPI") }
        var showTopupDialog by remember { mutableStateOf(false) }

        // Child Health Settings
        var editChildDailyLimit by remember(linkedChild) { mutableStateOf(linkedChild?.dailyLimit?.toString() ?: "150.0") }
        var editChildAllergies by remember(linkedChild) { mutableStateOf(linkedChild?.allergies ?: "Peanuts,Gluten") }
        var editChildDietPlan by remember(linkedChild) { mutableStateOf(linkedChild?.dietPlan ?: "Vegetarian") }
        var editChildConditions by remember(linkedChild) { mutableStateOf(linkedChild?.medicalConditions ?: "Asthma") }
        var editChildRestrictions by remember(linkedChild) { mutableStateOf(linkedChild?.foodRestrictions ?: "No processed sugars") }

        // Alert Toggles
        var purchaseAlerts by remember { mutableStateOf(true) }
        var walletAlerts by remember { mutableStateOf(true) }
        var lowBalanceAlerts by remember { mutableStateOf(true) }
        var weeklyReportsAlerts by remember { mutableStateOf(true) }
        var monthlySpendingAlerts by remember { mutableStateOf(true) }

        // Local Settings Switch
        var isBiometricEnabled by remember { mutableStateOf(true) }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            BrandLightBg.copy(alpha = 0.5f),
                            Color(0xFFE8F5E9).copy(alpha = 0.2f) // Light emerald glow
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. PARENT HEADER
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                    border = BorderStroke(1.dp, GlassBorderColor)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SchoolShieldLogo(modifier = Modifier.size(40.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BrandBlue.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "PARENT PORTAL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(BrandGold.copy(alpha = 0.15f))
                                .border(2.dp, BrandGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👩‍💼", fontSize = 44.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isEditingParent) {
                            OutlinedTextField(
                                value = editParentName,
                                onValueChange = { editParentName = it },
                                label = { Text("Parent Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(0.9f)
                            )
                        } else {
                            Text(
                                text = editParentName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDarkBlue
                            )
                            Text(
                                text = "Relationship: Mother  •  ID: ${parent.id}",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick stats of Linked child
                        linkedChild?.let { child ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BrandLightBg.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(BrandGreen.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("👦", fontSize = 20.sp)
                                        }
                                        Column {
                                            Text("Linked Child", fontSize = 10.sp, color = Color.Gray)
                                            Text(child.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                            Text(child.classLevel.ifEmpty { "Grade 10-A" }, fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            Toast.makeText(context, "Switched to profile of ${child.name}", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Switch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB SELECTION
                TabRow(
                    selectedTabIndex = activeTabSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp)),
                    containerColor = Color.White,
                    indicator = {}
                ) {
                    Tab(
                        selected = activeTabSelected == 0,
                        onClick = { activeTabSelected = 0 },
                        text = { Text("Wallet Control", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (activeTabSelected == 0) BrandBlue else Color.Gray) }
                    )
                    Tab(
                        selected = activeTabSelected == 1,
                        onClick = { activeTabSelected = 1 },
                        text = { Text("Health Setup", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (activeTabSelected == 1) BrandBlue else Color.Gray) }
                    )
                    Tab(
                        selected = activeTabSelected == 2,
                        onClick = { activeTabSelected = 2 },
                        text = { Text("Profile & Security", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (activeTabSelected == 2) BrandBlue else Color.Gray) }
                    )
                }

                // TABS CONTENT
                AnimatedContent(
                    targetState = activeTabSelected,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabContent"
                ) { tab ->
                    when (tab) {
                        0 -> { // WALLET MANAGEMENT
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                linkedChild?.let { child ->
                                    // Balance Card
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = BrandGreen),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Child's Smart Wallet Balance", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.8f))
                                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                                            }

                                            Text(
                                                "₹${String.format("%.2f", child.walletBalance)}",
                                                fontSize = 32.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Button(
                                                onClick = { showTopupDialog = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Recharge Child Wallet", fontWeight = FontWeight.Bold, color = BrandGreen)
                                            }
                                        }
                                    }

                                    // Spending Limits card
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Daily & Weekly Limits Setup", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                                if (isEditingChildHealth) {
                                                    TextButton(onClick = {
                                                        val limitDouble = editChildDailyLimit.toDoubleOrNull() ?: 150.0
                                                        viewModel.updateStudentLimitsAndAllergies(
                                                            studentId = child.id,
                                                            dailyLimit = limitDouble,
                                                            allergies = editChildAllergies,
                                                            blockedCategories = child.blockedCategories,
                                                            dietPlan = editChildDietPlan,
                                                            medicalConditions = editChildConditions
                                                        )
                                                        isEditingChildHealth = false
                                                        Toast.makeText(context, "Spending limits saved successfully!", Toast.LENGTH_SHORT).show()
                                                    }) {
                                                        Text("Save", fontWeight = FontWeight.Bold, color = BrandGreen)
                                                    }
                                                } else {
                                                    TextButton(onClick = { isEditingChildHealth = true }) {
                                                        Text("Edit Limits", fontWeight = FontWeight.Bold, color = BrandBlue)
                                                    }
                                                }
                                            }
                                            Divider(color = Color.Black.copy(alpha = 0.05f))

                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Column {
                                                        Text("Daily Allowance Limit", fontSize = 11.sp, color = Color.Gray)
                                                        if (isEditingChildHealth) {
                                                            OutlinedTextField(
                                                                value = editChildDailyLimit,
                                                                onValueChange = { editChildDailyLimit = it },
                                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                modifier = Modifier.width(100.dp)
                                                            )
                                                        } else {
                                                            Text("₹${String.format("%.2f", child.dailyLimit)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                        }
                                                    }
                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text("Weekly Cumulative Limit", fontSize = 11.sp, color = Color.Gray)
                                                        Text("₹${String.format("%.2f", child.weeklyLimit)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    }
                                                }

                                                // Monthly estimated limit
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Column {
                                                        Text("Monthly Cap Recommendation", fontSize = 11.sp, color = Color.Gray)
                                                        Text("₹1,500.00", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    }
                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text("Remaining Today", fontSize = 11.sp, color = Color.Gray)
                                                        val remaining = child.dailyLimit - child.dailySpent
                                                        Text("₹${String.format("%.2f", if (remaining > 0) remaining else 0.0)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                                    }
                                                }

                                                Divider(color = Color.Black.copy(alpha = 0.05f))

                                                // Auto Recharge Threshold
                                                var isAutoRechargeEnabled by remember { mutableStateOf(true) }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text("Auto Recharge (Smart Fill)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                        Text("Auto top-up ₹500 if balance drops below ₹100", fontSize = 11.sp, color = Color.Gray)
                                                    }
                                                    Switch(
                                                        checked = isAutoRechargeEnabled,
                                                        onCheckedChange = { isAutoRechargeEnabled = it },
                                                        colors = SwitchDefaults.colors(checkedThumbColor = BrandGreen)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Transaction History
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Transaction History", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            Divider(color = Color.Black.copy(alpha = 0.05f))

                                            val kidTransactions = transactions.filter { it.studentId == child.id }.take(5)
                                            if (kidTransactions.isEmpty()) {
                                                Text("No transactions found.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
                                            } else {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    kidTransactions.forEach { tx ->
                                                        TransactionRowItem(tx)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> { // HEALTH SETTING & REPORTS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                linkedChild?.let { child ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Diet & Allergen Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                                if (isEditingChildHealth) {
                                                    Button(
                                                        onClick = {
                                                            viewModel.updateStudentLimitsAndAllergies(
                                                                studentId = child.id,
                                                                dailyLimit = child.dailyLimit,
                                                                allergies = editChildAllergies,
                                                                blockedCategories = child.blockedCategories,
                                                                dietPlan = editChildDietPlan,
                                                                medicalConditions = editChildConditions
                                                            )
                                                            isEditingChildHealth = false
                                                            Toast.makeText(context, "Child health profile updated!", Toast.LENGTH_SHORT).show()
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        modifier = Modifier.height(32.dp)
                                                    ) {
                                                        Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                } else {
                                                    OutlinedButton(
                                                        onClick = { isEditingChildHealth = true },
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                        modifier = Modifier.height(32.dp)
                                                    ) {
                                                        Text("Edit Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Divider(color = Color.Black.copy(alpha = 0.05f))

                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Column {
                                                    Text("Student Allergies (Warning triggers)", fontSize = 11.sp, color = Color.Gray)
                                                    if (isEditingChildHealth) {
                                                        OutlinedTextField(
                                                            value = editChildAllergies,
                                                            onValueChange = { editChildAllergies = it },
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    } else {
                                                        Text(child.allergies.ifEmpty { "None listed" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandRed)
                                                    }
                                                }

                                                Column {
                                                    Text("Medical Conditions (Diseases)", fontSize = 11.sp, color = Color.Gray)
                                                    if (isEditingChildHealth) {
                                                        OutlinedTextField(
                                                            value = editChildConditions,
                                                            onValueChange = { editChildConditions = it },
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    } else {
                                                        Text(child.medicalConditions.ifEmpty { "None" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    }
                                                }

                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Active Diet Plan", fontSize = 11.sp, color = Color.Gray)
                                                        if (isEditingChildHealth) {
                                                            OutlinedTextField(
                                                                value = editChildDietPlan,
                                                                onValueChange = { editChildDietPlan = it }
                                                            )
                                                        } else {
                                                            Text(child.dietPlan.ifEmpty { "None" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                                        }
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Food Restrictions", fontSize = 11.sp, color = Color.Gray)
                                                        if (isEditingChildHealth) {
                                                            OutlinedTextField(
                                                                value = editChildRestrictions,
                                                                onValueChange = { editChildRestrictions = it }
                                                            )
                                                        } else {
                                                            Text(editChildRestrictions, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // School AI reports
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Canteen Health & Nutrition Reports", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            Divider(color = Color.Black.copy(alpha = 0.05f))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("Latest Nutritional Intake Grade", fontSize = 11.sp, color = Color.Gray)
                                                    Text("A- Grade (Macronutrients optimal)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                                }
                                                IconButton(onClick = {
                                                    Toast.makeText(context, "Downloading PDF nutrition card...", Toast.LENGTH_SHORT).show()
                                                }) {
                                                    Icon(Icons.Default.Download, contentDescription = null, tint = BrandBlue)
                                                }
                                            }

                                            Button(
                                                onClick = {
                                                    Toast.makeText(context, "Initiating diagnostic report request...", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Request Full Diagnostic Health Report", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        2 -> { // PARENT PROFILE & SECURITY
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Contact Info card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Contact Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            if (isEditingParent) {
                                                TextButton(onClick = {
                                                    val updatedParent = parent.copy(
                                                        name = editParentName,
                                                        phone = editParentPhone,
                                                        email = editParentEmail
                                                    )
                                                    viewModel.updateUserProfile(updatedParent)
                                                    isEditingParent = false
                                                    Toast.makeText(context, "Parent profile updated!", Toast.LENGTH_SHORT).show()
                                                }) {
                                                    Text("Save", fontWeight = FontWeight.Bold, color = BrandGreen)
                                                }
                                            } else {
                                                TextButton(onClick = { isEditingParent = true }) {
                                                    Text("Edit", fontWeight = FontWeight.Bold, color = BrandBlue)
                                                }
                                            }
                                        }
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column {
                                                Text("Phone Number", fontSize = 11.sp, color = Color.Gray)
                                                if (isEditingParent) {
                                                    OutlinedTextField(value = editParentPhone, onValueChange = { editParentPhone = it })
                                                } else {
                                                    Text(editParentPhone, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                }
                                            }

                                            Column {
                                                Text("Email Address", fontSize = 11.sp, color = Color.Gray)
                                                if (isEditingParent) {
                                                    OutlinedTextField(value = editParentEmail, onValueChange = { editParentEmail = it })
                                                } else {
                                                    Text(editParentEmail, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                }
                                            }

                                            Column {
                                                Text("Residential Address", fontSize = 11.sp, color = Color.Gray)
                                                if (isEditingParent) {
                                                    OutlinedTextField(value = editParentAddress, onValueChange = { editParentAddress = it })
                                                } else {
                                                    Text(editParentAddress, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Payment Methods card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Saved Payment Methods", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        PaymentItemRow("UPI Auto-Pay", "sunita@okhdfcbank", isDefault = true)
                                        PaymentItemRow("Visa Debit Card", "•••• •••• •••• 4192", isDefault = false)
                                        PaymentItemRow("HDFC Credit Card", "•••• •••• •••• 8820", isDefault = false)
                                        PaymentItemRow("Net Banking link", "State Bank of India", isDefault = false)
                                    }
                                }

                                // Security Toggles
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Security & Notifications Setup", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // Biometric
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Biometric Login", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                Text("Use Fingerprint / Face ID to verify recharges", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            Switch(
                                                checked = isBiometricEnabled,
                                                onCheckedChange = { isBiometricEnabled = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        // Alerts config
                                        NotificationToggleItem("Purchase Alerts", "Receive SMS notifications of canteen purchases", purchaseAlerts) { purchaseAlerts = it }
                                        NotificationToggleItem("Wallet Activity Warnings", "Receive alerts on manual limit recharges", walletAlerts) { walletAlerts = it }
                                        NotificationToggleItem("Low Wallet Warning", "Receive push warning when under threshold", lowBalanceAlerts) { lowBalanceAlerts = it }
                                        NotificationToggleItem("Weekly Nutrition Reports", "Email PDF summaries from NutriID AI Coach", weeklyReportsAlerts) { weeklyReportsAlerts = it }
                                        NotificationToggleItem("Monthly Spending Analysis", "Email cost breakdowns on the 1st", monthlySpendingAlerts) { monthlySpendingAlerts = it }
                                    }
                                }

                                // Help & Support
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Help & FAQ Support", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        FaqRowItem("How do I block unhealthful items?", "Go to Child Health Setup and add comma-separated foods to block them from showing on the student's menu.")
                                        FaqRowItem("Is my financial data secure?", "Yes, Vedanta International School conforms fully to Payment Card Industry Data Security Standards (PCI DSS) and uses AES-256 local encryption.")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // POPUP RECHARGE WALLET DIALOG
            if (showTopupDialog) {
                AlertDialog(
                    onDismissRequest = { showTopupDialog = false },
                    title = { Text("Recharge Student Wallet", fontWeight = FontWeight.Bold, color = BrandDarkBlue) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Please enter recharge amount (₹):", fontSize = 12.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = topupAmountStr,
                                onValueChange = { topupAmountStr = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, color = BrandGreen) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Select Payment Method:", fontSize = 12.sp, color = Color.Gray)
                            listOf("UPI", "Visa Debit Card", "HDFC Credit Card", "SBI Net Banking").forEach { method ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPaymentMethod = method }
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = selectedPaymentMethod == method,
                                        onClick = { selectedPaymentMethod = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = BrandBlue)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(method, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val amt = topupAmountStr.toDoubleOrNull() ?: 0.0
                                if (amt > 0 && linkedChild != null) {
                                    viewModel.addWalletMoney(linkedChild.id, amt) { success ->
                                        if (success) {
                                            Toast.makeText(context, "Wallet successfully loaded with ₹${String.format("%.2f", amt)}!", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "An error occurred with topup.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    showTopupDialog = false
                                    topupAmountStr = ""
                                } else {
                                    Toast.makeText(context, "Please enter a valid amount.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                        ) {
                            Text("Confirm Deposit", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTopupDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TransactionRowItem(tx: TransactionEntity) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (tx.type == "DEPOSIT") BrandGreen.copy(alpha = 0.12f) else BrandRed.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (tx.type == "DEPOSIT") Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = if (tx.type == "DEPOSIT") BrandGreen else BrandRed,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(tx.description, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                Text(
                    SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(tx.timestamp)),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
        Text(
            text = (if (tx.type == "DEPOSIT") "+" else "-") + " ₹" + String.format("%.2f", tx.amount),
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = if (tx.type == "DEPOSIT") BrandGreen else BrandDarkBlue
        )
    }
}

@Composable
fun PaymentItemRow(label: String, value: String, isDefault: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(value, fontSize = 11.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
        }
        if (isDefault) {
            Card(colors = CardDefaults.cardColors(containerColor = BrandGreen.copy(alpha = 0.15f))) {
                Text("Primary", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BrandGreen, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        } else {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun NotificationToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
        )
    }
}

@Composable
fun FaqRowItem(q: String, a: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(q, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = BrandBlue
            )
        }
        if (expanded) {
            Text(
                text = a,
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }
    }
}
