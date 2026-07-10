package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import com.example.data.db.MenuItemEntity
import com.example.data.db.OrderEntity
import com.example.data.db.UserEntity
import com.example.ui.viewmodel.NutriIdViewModel
import kotlinx.coroutines.launch

private val BrandBlue = Color(0xFF174EA6)
private val BrandDarkBlue = Color(0xFF0D2C54)
private val BrandLightBg = Color(0xFFE8F0FE)
private val BrandGreen = Color(0xFF2EAF5D)
private val BrandGold = Color(0xFFC8A343)
private val BrandRed = Color(0xFFE53935)
private val GlassBorderColor = Color(0xFFE2E8F0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QrScannerComponent(
    viewModel: NutriIdViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val allStudents by viewModel.allStudents.collectAsState()
    val allOrders by viewModel.orders.collectAsState()
    val allMenuItems by viewModel.menuItems.collectAsState()

    // Scanning states
    var isScanningActive by remember { mutableStateOf(true) }
    var scanPayloadInput by remember { mutableStateOf("") }
    var lastScannedResult by remember { mutableStateOf<ScanResult?>(null) }
    
    // Tray for touchless checkout transaction
    val checkoutTray = remember { mutableStateListOf<MenuItemEntity>() }
    var selectedStudentForCheckout by remember { mutableStateOf<UserEntity?>(null) }

    // Active simulation tab (0: Pickup QR, 1: Student Badges, 2: Custom Payload)
    var simulationTab by remember { mutableStateOf(0) }

    // Laser scan animation
    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserOffset by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserLine"
    )

    // Function to parse and execute a scanned QR payload
    fun processPayload(payload: String) {
        if (payload.isBlank()) return
        isScanningActive = false
        
        coroutineScope.launch {
            if (payload.startsWith("VERIFY:")) {
                // Format: VERIFY:orderNumber:studentId
                val parts = payload.split(":")
                if (parts.size >= 3) {
                    val orderNum = parts[1]
                    val studentId = parts[2]
                    
                    val order = allOrders.find { it.orderNumber == orderNum }
                    val student = viewModel.getStudentSync(studentId)
                    
                    if (order != null) {
                        lastScannedResult = ScanResult.OrderPickup(
                            order = order,
                            student = student,
                            errorMessage = when (order.status) {
                                "PENDING", "PREPARING" -> "This order is not ready yet! Status: ${order.status}"
                                "PICKED_UP" -> "Security Warning: This order was already picked up!"
                                else -> null
                            }
                        )
                    } else {
                        lastScannedResult = ScanResult.Error("Order record $orderNum not found in canteen database.")
                    }
                } else {
                    lastScannedResult = ScanResult.Error("Malformed Pickup Verification Token: $payload")
                }
            } else {
                // Assume Student Wallet/ID card payload (e.g. "stu123")
                val student = viewModel.getStudentSync(payload)
                if (student != null && student.role == "STUDENT") {
                    selectedStudentForCheckout = student
                    lastScannedResult = ScanResult.StudentCheckout(student)
                } else {
                    lastScannedResult = ScanResult.Error("Unknown Student ID Card: '$payload'. No associated school profile.")
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mode Selector Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = BrandLightBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = BrandBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Multi-Mode Canteen QR Desk", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandDarkBlue)
                    Text("Scans wallet codes for touchless payment & pickup tokens for meals.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT SIDE: Viewfinder & Laser (Compact Scanner Aspect)
            Card(
                modifier = Modifier
                    .weight(1.1f)
                    .height(310.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(2.dp, if (isScanningActive) BrandBlue else Color.Gray)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isScanningActive) {
                        // Scanner HUD Grid Overlay
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("◤", color = BrandBlue, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text("◥", color = BrandBlue, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("◣", color = BrandBlue, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text("◢", color = BrandBlue, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Scanning Laser line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .offset(y = laserOffset.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color.Transparent, Color.Cyan, BrandBlue, Color.Cyan, Color.Transparent)
                                    )
                                )
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.size(60.dp)
                            )
                            Text(
                                "Live Optical Scanner\nReady",
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        // Scan Paused / Completed view
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(BrandGreen.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(36.dp))
                            }
                            Text(
                                "Scan Completed!",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Button(
                                onClick = {
                                    isScanningActive = true
                                    lastScannedResult = null
                                    selectedStudentForCheckout = null
                                    checkoutTray.clear()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tap to Scan Next", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // RIGHT SIDE: Detailed Interactive Result Analyzer
            Card(
                modifier = Modifier
                    .weight(1.3f)
                    .height(310.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GlassBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Scan Analyzer Engine",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = BrandDarkBlue
                    )
                    Divider(color = Color.Black.copy(alpha = 0.05f))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        when (val result = lastScannedResult) {
                            null -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        Icons.Default.HourglassBottom,
                                        contentDescription = null,
                                        tint = Color.Gray.copy(alpha = 0.5f),
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "No QR code scanned yet.",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "Select a payload from the Simulation Deck below to simulate scanning.",
                                        fontSize = 10.sp,
                                        color = Color.Gray.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                            is ScanResult.Error -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(Icons.Default.Error, contentDescription = null, tint = BrandRed, modifier = Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Verification Failed",
                                        fontWeight = FontWeight.Bold,
                                        color = BrandRed,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        result.message,
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                            is ScanResult.OrderPickup -> {
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(result.order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandBlue)
                                            Text(
                                                result.order.status,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (result.order.status == "READY") BrandGreen else BrandRed
                                            )
                                        }
                                        Text("Student: ${result.order.studentName}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        
                                        // Allergies reminder
                                        result.student?.let { stud ->
                                            if (stud.allergies.isNotEmpty()) {
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = BrandRed.copy(alpha = 0.1f)),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "⚠️ Student Allergies: ${stud.allergies}",
                                                        color = BrandRed,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Items included in pickup tray:", fontSize = 10.sp, color = Color.Gray)
                                        
                                        // Display food items
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(80.dp)
                                                .background(BrandLightBg.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                .verticalScroll(rememberScrollState())
                                                .padding(6.dp)
                                        ) {
                                            result.order.itemsJson.split(";").forEach { item ->
                                                val parts = item.split(",")
                                                if (parts.size >= 3) {
                                                    Text("• ${parts[0]} (x${parts[2]})", fontSize = 11.sp, color = BrandDarkBlue)
                                                }
                                            }
                                        }
                                    }

                                    if (result.errorMessage != null) {
                                        Text(
                                            result.errorMessage,
                                            color = BrandRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                viewModel.updateOrderStatus(result.order.orderNumber, "PICKED_UP")
                                                Toast.makeText(context, "Meal handed over! Order status set to PICKED_UP", Toast.LENGTH_LONG).show()
                                                lastScannedResult = null
                                                isScanningActive = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Dispense & Mark Picked Up", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            is ScanResult.StudentCheckout -> {
                                // Touchless transaction in progress
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(result.student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandDarkBlue)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Wallet: ₹${String.format("%.2f", result.student.walletBalance)}", fontSize = 11.sp, color = BrandBlue, fontWeight = FontWeight.Bold)
                                            Text("Spent: ₹${String.format("%.2f", result.student.dailySpent)} / ₹${String.format("%.2f", result.student.dailyLimit)}", fontSize = 11.sp, color = Color.Gray)
                                        }

                                        if (result.student.allergies.isNotEmpty()) {
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = BrandRed.copy(alpha = 0.12f)),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    "⚠️ Allergen Defenses: ${result.student.allergies}",
                                                    color = BrandRed,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Current Active Checkout Tray:", fontSize = 10.sp, color = Color.Gray)
                                        
                                        if (checkoutTray.isEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(60.dp)
                                                    .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("Canteen checkout tray is empty. Add food items below!", fontSize = 10.sp, color = Color.Gray)
                                            }
                                        } else {
                                            // Render Tray list
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(75.dp)
                                                    .background(BrandLightBg.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(6.dp)
                                            ) {
                                                checkoutTray.forEach { item ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text("• ${item.name}", fontSize = 11.sp, color = BrandDarkBlue)
                                                        Text("₹${String.format("%.2f", item.price)}", fontSize = 10.sp, color = Color.Gray)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Check allergen clashes and spending limit
                                    val containsAllergenClash = remember(checkoutTray, result.student.allergies) {
                                        if (result.student.allergies.isBlank()) false
                                        else {
                                            val studentAllergensList = result.student.allergies.split(",").map { it.trim().lowercase() }
                                            checkoutTray.any { item ->
                                                val itemAllergensList = item.allergens.split(",").map { it.trim().lowercase() }
                                                itemAllergensList.any { it in studentAllergensList }
                                            }
                                        }
                                    }

                                    val totalCost = checkoutTray.sumOf { it.price }
                                    val isLimitExceeded = (result.student.dailySpent + totalCost) > result.student.dailyLimit
                                    val hasBalanceDeficit = result.student.walletBalance < totalCost

                                    if (containsAllergenClash) {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = BrandRed),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "CRITICAL ALLERGEN HAZARD DETECTED! PURCHASE BLOCKED",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(6.dp)
                                            )
                                        }
                                    } else if (isLimitExceeded) {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = BrandGold),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "BLOCKED: Exceeds Student's Daily Limit remaining: ₹${String.format("%.2f", result.student.dailyLimit - result.student.dailySpent)}",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(6.dp)
                                            )
                                        }
                                    } else if (hasBalanceDeficit) {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = BrandRed),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "BLOCKED: Insufficient Balance (Available: ₹${String.format("%.2f", result.student.walletBalance)})",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(6.dp)
                                            )
                                        }
                                    } else if (checkoutTray.isNotEmpty()) {
                                        Button(
                                            onClick = {
                                                viewModel.processQrCheckout(
                                                    studentId = result.student.id,
                                                    items = checkoutTray.toList(),
                                                    onSuccess = { order ->
                                                        Toast.makeText(context, "Touchless Debit Success! Order generated: ${order.orderNumber}", Toast.LENGTH_LONG).show()
                                                        lastScannedResult = null
                                                        isScanningActive = true
                                                    },
                                                    onError = { err ->
                                                        Toast.makeText(context, "Transaction Failure: $err", Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Debit ₹${String.format("%.2f", totalCost)} & Finalize", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text(
                                            "Tray is Empty. Tap food items below to add.",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // TRAY ITEM BUILDER SECTION (Visible during Student Checkout Mode)
        if (lastScannedResult is ScanResult.StudentCheckout) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GlassBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Canteen Counter - Tap to Add Food items to Checked-In Student's Tray",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BrandDarkBlue
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allMenuItems.take(8).forEach { item ->
                            val isOutOfStock = item.isOutOfStock
                            Card(
                                onClick = {
                                    if (!isOutOfStock) {
                                        checkoutTray.add(item)
                                    } else {
                                        Toast.makeText(context, "${item.name} is out of stock!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isOutOfStock) Color(0xFFF1F5F9) else BrandLightBg.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(1.dp, if (isOutOfStock) Color.LightGray else BrandBlue.copy(alpha = 0.15f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val emoji = when (item.category) {
                                        "Meals" -> "🍲"
                                        "Drinks" -> "🥤"
                                        "Snacks" -> "🍪"
                                        "Desserts" -> "🍰"
                                        else -> "🍎"
                                    }
                                    Text(emoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = item.name, 
                                            fontSize = 11.sp, 
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOutOfStock) Color.Gray else BrandDarkBlue
                                        )
                                        Text(
                                            text = if (isOutOfStock) "OUT" else "₹${String.format("%.2f", item.price)}", 
                                            fontSize = 10.sp, 
                                            color = if (isOutOfStock) Color.Red else Color.Gray,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SIMULATION CONTROL DECK
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, GlassBorderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "QR Simulator & Payload Injector Deck",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BrandDarkBlue
                )
                Text(
                    "Since physical cameras cannot capture physical objects inside a cloud developer web emulator, use this interactive payload simulator deck to simulate scanning QR codes seamlessly.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                TabRow(
                    selectedTabIndex = simulationTab,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                    containerColor = Color(0xFFF1F5F9),
                    indicator = {}
                ) {
                    Tab(
                        selected = simulationTab == 0,
                        onClick = { simulationTab = 0 },
                        text = { Text("Meal Pickups", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
                    Tab(
                        selected = simulationTab == 1,
                        onClick = { simulationTab = 1 },
                        text = { Text("Student Badges", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
                    Tab(
                        selected = simulationTab == 2,
                        onClick = { simulationTab = 2 },
                        text = { Text("Custom QR Code", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    when (simulationTab) {
                        0 -> { // Meal Pickups
                            val pickableOrders = allOrders.filter { it.status != "PICKED_UP" }
                            if (pickableOrders.isEmpty()) {
                                Text(
                                    "No uncollected kitchen orders found. Place an order on the Student dashboard first!",
                                    fontSize = 11.sp,
                                    color = BrandRed,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pickableOrders.forEach { order ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BrandBlue)
                                                Text("Student: ${order.studentName} • Status: ${order.status}", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            
                                            Button(
                                                onClick = {
                                                    val payload = "VERIFY:${order.orderNumber}:${order.studentId}"
                                                    processPayload(payload)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Scan QR", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> { // Student ID Cards
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                allStudents.forEach { student ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(student.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BrandDarkBlue)
                                            Text("Wallet: ₹${String.format("%.2f", student.walletBalance)} • ID: ${student.id}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        
                                        Button(
                                            onClick = { processPayload(student.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGold),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Scan ID Badge", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                        2 -> { // Custom Payload
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = scanPayloadInput,
                                    onValueChange = { scanPayloadInput = it },
                                    label = { Text("Custom Decoded QR Payload String") },
                                    placeholder = { Text("e.g. VERIFY:ORD-55442:stu123") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { processPayload(scanPayloadInput) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandDarkBlue),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Inject QR Code Payload")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Sealed class representing parsed scan outcomes
sealed class ScanResult {
    data class OrderPickup(
        val order: OrderEntity, 
        val student: UserEntity?,
        val errorMessage: String? = null
    ) : ScanResult()
    
    data class StudentCheckout(val student: UserEntity) : ScanResult()
    data class Error(val message: String) : ScanResult()
}
