package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SchoolShieldLogo
import com.example.ui.viewmodel.NutriIdViewModel

private val BrandBlue = Color(0xFF174EA6)
private val BrandDarkBlue = Color(0xFF0D2C54)
private val BrandLightBg = Color(0xFFE8F0FE)
private val BrandGreen = Color(0xFF2EAF5D)
private val BrandGold = Color(0xFFC8A343)
private val BrandRed = Color(0xFFE53935)
private val GlassBorderColor = Color(0xFFE2E8F0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChefProfileScreen(
    viewModel: NutriIdViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chefUser by viewModel.currentUser.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val menuItems by viewModel.menuItems.collectAsState()

    chefUser?.let { chef ->
        var isEditingChef by remember { mutableStateOf(false) }
        var activeTabIdx by remember { mutableStateOf(0) } // 0: Professional & Stats, 1: Inventory & Menu, 2: Analytics & Awards

        // Professional details edit state
        var editChefName by remember(chef) { mutableStateOf(chef.name.ifEmpty { "Chef Sanjay" }) }
        var editChefPhone by remember(chef) { mutableStateOf(chef.phone.ifEmpty { "+91 98765 43222" }) }
        var editChefEmail by remember(chef) { mutableStateOf(chef.email.ifEmpty { "sanjay.chef@vedantaschool.edu" }) }
        var editChefShift by remember { mutableStateOf("06:00 AM - 03:00 PM") }
        var editChefKitchen by remember { mutableStateOf("Block A Central Canteen") }
        var editChefExp by remember { mutableStateOf("12+ Years Hospitality & Health Catering") }

        // Local stock list for replenishment mock interaction
        var stockItemsList by remember {
            mutableStateOf(
                listOf(
                    Pair("Spinach Leaves (Fresh)", "Low"),
                    Pair("Whole-wheat Burger Buns", "Low"),
                    Pair("Low Fat Skimmed Milk", "Low"),
                    Pair("Quinoa Seeds", "Adequate"),
                    Pair("Greek Yogurt Cups", "Adequate")
                )
            )
        }

        // Live stats derived from actual DB data
        val pendingOrdersCount = remember(orders) {
            orders.filter { it.status == "PENDING" || it.status == "PREPARING" || it.status == "READY" }.size
        }
        val completedOrdersCount = remember(orders) {
            orders.filter { it.status == "PICKED_UP" }.size + 142 // Mock historic + live
        }
        val totalActiveMenuItems = remember(menuItems) {
            menuItems.size
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            BrandLightBg.copy(alpha = 0.5f),
                            Color(0xFFFFF9C4).copy(alpha = 0.15f) // Warm golden glow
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
                // 1. CHEF PROFILE HEADER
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
                                colors = CardDefaults.cardColors(containerColor = BrandGold.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "CANTEEN CHEF",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Chef avatar
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.1f))
                                .border(2.dp, BrandBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👨‍🍳", fontSize = 44.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isEditingChef) {
                            OutlinedTextField(
                                value = editChefName,
                                onValueChange = { editChefName = it },
                                label = { Text("Chef's Full Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(0.9f)
                            )
                        } else {
                            Text(
                                text = editChefName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDarkBlue
                            )
                            Text(
                                text = "Department: Nutrition & Catering  •  ID: ${chef.id}",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Shift Time", fontSize = 10.sp, color = Color.Gray)
                                Text("06:00 AM - 03:00 PM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Color.LightGray)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Assigned Station", fontSize = 10.sp, color = Color.Gray)
                                Text("Block A Central", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (isEditingChef) {
                                TextButton(
                                    onClick = {
                                        val updatedChef = chef.copy(
                                            name = editChefName,
                                            phone = editChefPhone,
                                            email = editChefEmail
                                        )
                                        viewModel.updateUserProfile(updatedChef)
                                        isEditingChef = false
                                        Toast.makeText(context, "Professional details updated locally!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BrandGreen)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Changes", fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { isEditingChef = false }) {
                                    Text("Cancel")
                                }
                            } else {
                                TextButton(
                                    onClick = { isEditingChef = true },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BrandBlue)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit Professional Bio", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // TAB ROWS SELECTORS
                TabRow(
                    selectedTabIndex = activeTabIdx,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp)),
                    containerColor = Color.White,
                    indicator = {}
                ) {
                    Tab(
                        selected = activeTabIdx == 0,
                        onClick = { activeTabIdx = 0 },
                        text = { Text("Shift Details", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeTabIdx == 0) BrandBlue else Color.Gray) }
                    )
                    Tab(
                        selected = activeTabIdx == 1,
                        onClick = { activeTabIdx = 1 },
                        text = { Text("Inventory / Menu", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeTabIdx == 1) BrandBlue else Color.Gray) }
                    )
                    Tab(
                        selected = activeTabIdx == 2,
                        onClick = { activeTabIdx = 2 },
                        text = { Text("Performance & Awards", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeTabIdx == 2) BrandBlue else Color.Gray) }
                    )
                }

                // TAB TRANSITIONS
                AnimatedContent(
                    targetState = activeTabIdx,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ChefTabContent"
                ) { tab ->
                    when (tab) {
                        0 -> { // PROFESSIONAL SHIFT & TODAY'S METRICS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Shift bio details
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Professional Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ChefInfoRowItem("Shift Timings", editChefShift, isEditingChef) { editChefShift = it }
                                            ChefInfoRowItem("Assigned Kitchen", editChefKitchen, isEditingChef) { editChefKitchen = it }
                                            ChefInfoRowItem("Professional Experience", editChefExp, isEditingChef) { editChefExp = it }
                                            ChefInfoRowItem("Canteen Contact Phone", editChefPhone, isEditingChef) { editChefPhone = it }
                                            ChefInfoRowItem("Internal Email ID", editChefEmail, isEditingChef) { editChefEmail = it }
                                        }
                                    }
                                }

                                // Today's Metrics
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Today's Shift Performance Metrics", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            ChefMetricMiniCard(Modifier.weight(1f), "Orders Completed", "$completedOrdersCount", BrandGreen)
                                            ChefMetricMiniCard(Modifier.weight(1f), "Pending Active", "$pendingOrdersCount", if (pendingOrdersCount > 5) BrandRed else BrandBlue)
                                        }

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            ChefMetricMiniCard(Modifier.weight(1f), "Estimated Revenue", "₹12,480.00", BrandGold)
                                            ChefMetricMiniCard(Modifier.weight(1f), "Avg Prep Duration", "6.4 mins", BrandDarkBlue)
                                        }
                                    }
                                }
                            }
                        }
                        1 -> { // INVENTORY SUMMARY & MENU STATUS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Stock Management Card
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
                                            Text("Canteen Stock & Inventory", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = BrandGreen.copy(alpha = 0.15f)),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("Stock Index: 84%", fontSize = 10.sp, color = BrandGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Text("Low Stock Warning Alert Items", fontSize = 11.sp, color = BrandRed, fontWeight = FontWeight.Bold)

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            stockItemsList.forEachIndexed { index, item ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(item.first, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                        Text("Status: ${item.second}", fontSize = 10.sp, color = if (item.second == "Low") BrandRed else BrandGreen)
                                                    }

                                                    if (item.second == "Low") {
                                                        Button(
                                                            onClick = {
                                                                Toast.makeText(context, "Restock order placed for ${item.first}!", Toast.LENGTH_SHORT).show()
                                                                val newList = stockItemsList.toMutableList()
                                                                newList[index] = Pair(item.first, "Restocked")
                                                                stockItemsList = newList
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                            shape = RoundedCornerShape(8.dp),
                                                            modifier = Modifier.height(28.dp)
                                                        ) {
                                                            Text("Replenish", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    } else {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                                                    }
                                                }
                                            }
                                        }

                                        Divider(color = Color.Black.copy(alpha = 0.05f))
                                        
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Expiring Stock Items", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text("Soy Milk (expiring in 1 day)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Restock Requests Sent (This Week)", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text("4 items", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                        }
                                    }
                                }

                                // Menu overview card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Canteen Menu Status Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        ChefMenuStatusRowItem("Total Active Items", "$totalActiveMenuItems meals")
                                        ChefMenuStatusRowItem("Today's Specials", "Greek Quinoa Bowl 🥗, Avocado Shake 🥑")
                                        ChefMenuStatusRowItem("Out of Stock Items", "Pecan Nuts 🚫")
                                        ChefMenuStatusRowItem("Most Ordered Meal", "High-Protein Lentil Pasta (46 ordered)")
                                    }
                                }
                            }
                        }
                        2 -> { // ANALYTICS & ACHIEVEMENTS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Sales Analytics card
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
                                            Text("Analytics & Customer Satisfaction", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("4.8 / 5.0", fontWeight = FontWeight.Black, color = BrandDarkBlue, fontSize = 14.sp)
                                            }
                                        }
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // Mock Sparkline drawing
                                        Text("Weekly Canteen Sales Trend", fontSize = 11.sp, color = Color.Gray)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(60.dp)
                                                .background(BrandLightBg.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                                .padding(12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val points = listOf(10f, 30f, 20f, 45f, 60f, 40f, 85f, 95f)
                                                val widthInterval = size.width / (points.size - 1)
                                                val maxVal = points.maxOrNull() ?: 100f
                                                
                                                for (i in 0 until points.size - 1) {
                                                    val startX = i * widthInterval
                                                    val startY = size.height - (points[i] / maxVal * size.height)
                                                    val endX = (i + 1) * widthInterval
                                                    val endY = size.height - (points[i+1] / maxVal * size.height)
                                                    
                                                    drawLine(
                                                        color = BrandGreen,
                                                        start = androidx.compose.ui.geometry.Offset(startX, startY),
                                                        end = androidx.compose.ui.geometry.Offset(endX, endY),
                                                        strokeWidth = 3.dp.toPx()
                                                    )
                                                }
                                            }
                                        }

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Sales Conversion Index", fontSize = 11.sp, color = Color.Gray)
                                            Text("94.2% Satisfied customers", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                        }
                                    }
                                }

                                // Achievements Card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Professional Milestones & Awards", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        ChefAwardItemRow("🏆 Cleanest Kitchen Award (Vedanta School)", "Presented by Principal in 2026")
                                        ChefAwardItemRow("🏅 Best Healthy Menu Innovation Badge", "Introduced high-protein organic quinoa choices")
                                        ChefAwardItemRow("⭐ Complete Order Mastery Achievement", "Successfully catering over 10,000 students' healthy meals!")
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

@Composable
fun ChefInfoRowItem(
    label: String,
    value: String,
    isEditing: Boolean,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 10.sp, color = Color.Gray)
        if (isEditing) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
        } else {
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun ChefMetricMiniCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = color, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun ChefMenuStatusRowItem(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 10.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
fun ChefAwardItemRow(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
    }
}
