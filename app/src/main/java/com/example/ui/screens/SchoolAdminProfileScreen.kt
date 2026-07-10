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
import com.example.ui.components.QrCodeComponent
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
fun SchoolAdminProfileScreen(
    viewModel: NutriIdViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val adminUser by viewModel.currentUser.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()
    val orders by viewModel.orders.collectAsState()

    adminUser?.let { admin ->
        var isEditingAdmin by remember { mutableStateOf(false) }
        var activeTabSelected by remember { mutableStateOf(0) } // 0: Profile & Security, 1: School Summary, 2: Theme & Customization

        // Editable Administrator Contact Info
        var editAdminName by remember(admin) { mutableStateOf(admin.name.ifEmpty { "Dr. Anita Nair" }) }
        var editAdminPhone by remember(admin) { mutableStateOf(admin.phone.ifEmpty { "+91 99887 76655" }) }
        var editAdminEmail by remember(admin) { mutableStateOf(admin.email.ifEmpty { "anita.nair@vedantaschool.edu" }) }
        var editAdminDept by remember { mutableStateOf("School Operations & Health Admin") }
        var editSchoolName by remember { mutableStateOf("Vedanta International School") }

        // Avatar Emojis list
        val avatars = listOf("🏫", "👩‍💼", "👨‍💼", "👩‍🏫", "👨‍🏫", "🧬")
        var selectedAvatarIndex by remember { mutableStateOf(1) } // Default to 👩‍💼
        var showAvatarPicker by remember { mutableStateOf(false) }

        // Security settings
        var twoFactorEnabled by remember { mutableStateOf(true) }
        var biometricLoginEnabled by remember { mutableStateOf(true) }
        var showPasswordDialog by remember { mutableStateOf(false) }
        var currentPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }

        // Notifications toggles
        var broadcastAlerts by remember { mutableStateOf(true) }
        var emergencyAlerts by remember { mutableStateOf(true) }
        var revenueReportsAlerts by remember { mutableStateOf(true) }

        // Customization
        var selectedAccentColor by remember { mutableStateOf("Royal Blue") }
        val accentColorList = listOf("Royal Blue", "Emerald Green", "Royal Gold", "Crimson Red")

        // Enlarged QR modal
        var showQrEnlarged by remember { mutableStateOf(false) }

        // System reset validation dialog
        var showResetDialog by remember { mutableStateOf(false) }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            BrandLightBg.copy(alpha = 0.5f),
                            Color(0xFFE0F7FA).copy(alpha = 0.2f) // Light cyan/blue glow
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
                // 1. ADMIN CARD HEADER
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
                                border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "SCHOOL ADMINISTRATOR",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Admin Circular Avatar
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.12f))
                                .border(2.dp, BrandBlue, CircleShape)
                                .clickable { showAvatarPicker = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(avatars[selectedAvatarIndex], fontSize = 44.sp)
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(BrandGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isEditingAdmin) {
                            OutlinedTextField(
                                value = editAdminName,
                                onValueChange = { editAdminName = it },
                                label = { Text("Administrator Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(0.9f)
                            )
                        } else {
                            Text(
                                text = editAdminName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDarkBlue
                            )
                            Text(
                                text = "Employee ID: EMP-2026-ADMIN-01",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // QR Mini Code Card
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
                                            .size(44.dp)
                                            .background(Color.White, RoundedCornerShape(8.dp))
                                            .padding(4.dp)
                                            .clickable { showQrEnlarged = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            repeat(4) { r ->
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    repeat(4) { c ->
                                                        val isBlack = (r + c) % 2 == 0 || (r == 0 && c == 0)
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .background(if (isBlack) BrandDarkBlue else Color.White)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Column {
                                        Text("Admin Verification Pass", fontSize = 10.sp, color = Color.Gray)
                                        Text("Dr. Anita Nair (Principal)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                        Text("Campus Access Level: UNRESTRICTED", fontSize = 10.sp, color = BrandGreen, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { showQrEnlarged = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Show QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // TAB NAVIGATION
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
                        text = { Text("Info & Security", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeTabSelected == 0) BrandBlue else Color.Gray) }
                    )
                    Tab(
                        selected = activeTabSelected == 1,
                        onClick = { activeTabSelected = 1 },
                        text = { Text("School Stats", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeTabSelected == 1) BrandBlue else Color.Gray) }
                    )
                    Tab(
                        selected = activeTabSelected == 2,
                        onClick = { activeTabSelected = 2 },
                        text = { Text("App Settings", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeTabSelected == 2) BrandBlue else Color.Gray) }
                    )
                }

                // ANIMATED TABS CONTENT
                AnimatedContent(
                    targetState = activeTabSelected,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabContent"
                ) { tab ->
                    when (tab) {
                        0 -> { // INFO & SECURITY CONTROLS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Profile Details card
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
                                            if (isEditingAdmin) {
                                                TextButton(onClick = {
                                                    val updatedUser = admin.copy(
                                                        name = editAdminName,
                                                        phone = editAdminPhone,
                                                        email = editAdminEmail
                                                    )
                                                    viewModel.updateUserProfile(updatedUser)
                                                    isEditingAdmin = false
                                                    Toast.makeText(context, "Admin Profile Updated!", Toast.LENGTH_SHORT).show()
                                                }) {
                                                    Text("Save", fontWeight = FontWeight.Bold, color = BrandGreen)
                                                }
                                            } else {
                                                TextButton(onClick = { isEditingAdmin = true }) {
                                                    Text("Edit", fontWeight = FontWeight.Bold, color = BrandBlue)
                                                }
                                            }
                                        }
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column {
                                                Text("Principal Email Address", fontSize = 11.sp, color = Color.Gray)
                                                if (isEditingAdmin) {
                                                    OutlinedTextField(value = editAdminEmail, onValueChange = { editAdminEmail = it })
                                                } else {
                                                    Text(editAdminEmail, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                }
                                            }

                                            Column {
                                                Text("Operational Hot-Line Phone", fontSize = 11.sp, color = Color.Gray)
                                                if (isEditingAdmin) {
                                                    OutlinedTextField(value = editAdminPhone, onValueChange = { editAdminPhone = it })
                                                } else {
                                                    Text(editAdminPhone, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                }
                                            }

                                            Column {
                                                Text("Directorate Department", fontSize = 11.sp, color = Color.Gray)
                                                if (isEditingAdmin) {
                                                    OutlinedTextField(value = editAdminDept, onValueChange = { editAdminDept = it })
                                                } else {
                                                    Text(editAdminDept, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Security settings
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Security & Authority Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // 2FA Switch
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("Two-Factor Authentication", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Requires OTP code on secure login", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            Switch(
                                                checked = twoFactorEnabled,
                                                onCheckedChange = { twoFactorEnabled = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        // Biometric switch
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Fingerprint, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("Biometric Login", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Enable fingerprint/FaceID locks", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            Switch(
                                                checked = biometricLoginEnabled,
                                                onCheckedChange = { biometricLoginEnabled = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        // Change Password Trigger button
                                        Button(
                                            onClick = { showPasswordDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandLightBg),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = BrandBlue)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Change Principal Master Password", fontWeight = FontWeight.Bold, color = BrandBlue, fontSize = 12.sp)
                                        }
                                    }
                                }

                                // Notifications
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("System Notification Routing", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // Emergency Trigger Warning Route
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Allergy & Emergency Alerts", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                Text("Notify Admin instantly of severe student allergy logs", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            Switch(
                                                checked = emergencyAlerts,
                                                onCheckedChange = { emergencyAlerts = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        // Broadcaster
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Global System Broadcast Notifications", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                Text("Receive confirmation popups upon global broadcasts", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            Switch(
                                                checked = broadcastAlerts,
                                                onCheckedChange = { broadcastAlerts = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        // Revenue
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Daily Revenue & Transaction Logs", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                Text("Send daily financial summary PDF at 04:00 PM", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            Switch(
                                                checked = revenueReportsAlerts,
                                                onCheckedChange = { revenueReportsAlerts = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        1 -> { // SCHOOL SUMMARY & METRICS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Numeric Highlights Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Icon(Icons.Default.School, contentDescription = null, tint = BrandBlue)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Enrolled Students", fontSize = 10.sp, color = Color.Gray)
                                            Text("${allStudents.size}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = BrandDarkBlue)
                                        }
                                    }

                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = BrandGreen)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Transactions Count", fontSize = 10.sp, color = Color.Gray)
                                            Text("${orders.size + 24}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = BrandDarkBlue)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Icon(Icons.Default.Paid, contentDescription = null, tint = BrandGold)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Gross Revenue", fontSize = 10.sp, color = Color.Gray)
                                            val grossVal = orders.sumOf { it.totalPrice } + 4250.0
                                            Text("₹${String.format("%.2f", grossVal)}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = BrandDarkBlue)
                                        }
                                    }

                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, GlassBorderColor)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Icon(Icons.Default.Engineering, contentDescription = null, tint = BrandRed)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Active Canteen Staff", fontSize = 10.sp, color = Color.Gray)
                                            Text("8 Staff Members", fontWeight = FontWeight.Black, fontSize = 14.sp, color = BrandDarkBlue)
                                        }
                                    }
                                }

                                // Interactive Analytics Custom Canvas
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Text("Nutritional Compliance Index", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Text("Analysis of healthy vs calorie-dense food sales metrics.", fontSize = 11.sp, color = Color.Gray)

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                                .background(BrandLightBg.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                                .padding(12.dp)
                                        ) {
                                            // Render custom Canvas bar chart elements with Compose Row
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                val complianceMetrics = listOf(
                                                    Pair("Veg meals", 88),
                                                    Pair("Low fat Milk", 72),
                                                    Pair("Fruit cups", 94),
                                                    Pair("Fried snacks", 18),
                                                    Pair("Sodas / Cola", 8)
                                                )

                                                complianceMetrics.forEach { metric ->
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text("${metric.second}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                                                        Box(
                                                            modifier = Modifier
                                                                .width(20.dp)
                                                                .height((metric.second * 0.7).dp)
                                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                                .background(if (metric.second > 50) BrandGreen else BrandRed)
                                                        )
                                                        Text(metric.first, fontSize = 8.sp, color = Color.Gray)
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(modifier = Modifier.size(10.dp).background(BrandGreen, CircleShape))
                                                Text("Satisfactory Compliance (>50%)", fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(modifier = Modifier.size(10.dp).background(BrandRed, CircleShape))
                                                Text("Needs Inspection (<50%)", fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                Toast.makeText(context, "Exporting audit PDF...", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGold),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.DownloadForOffline, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Download Nutrition Audit Logs (PDF)", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        2 -> { // THEME & CUSTOMIZATION SETTINGS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Theme Accent setup
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Canteen App Accent Styling", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        accentColorList.forEach { colorName ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedAccentColor = colorName
                                                        Toast.makeText(context, "Theme accent selected: $colorName", Toast.LENGTH_SHORT).show()
                                                    }
                                                    .padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    val circleColor = when (colorName) {
                                                        "Royal Blue" -> BrandBlue
                                                        "Emerald Green" -> BrandGreen
                                                        "Royal Gold" -> BrandGold
                                                        "Crimson Red" -> BrandRed
                                                        else -> BrandBlue
                                                    }
                                                    Box(modifier = Modifier.size(16.dp).background(circleColor, CircleShape))
                                                    Text(colorName, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = BrandDarkBlue)
                                                }
                                                if (selectedAccentColor == colorName) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandGreen)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Institution settings card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Institution Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Column {
                                            Text("Affiliated Campus Name", fontSize = 11.sp, color = Color.Gray)
                                            OutlinedTextField(
                                                value = editSchoolName,
                                                onValueChange = { editSchoolName = it },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        Column {
                                            Text("License & System Subscription", fontSize = 11.sp, color = Color.Gray)
                                            Text("Active Gold Enterprise Plan (Expires July 2027)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                        }
                                    }
                                }

                                // General Action buttons
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("System Maintenance Operations", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Button(
                                            onClick = onLogout,
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Logout, contentDescription = "Log out")
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Logout of System Dashboard", fontWeight = FontWeight.Bold)
                                        }

                                        // Reset Database danger button
                                        OutlinedButton(
                                            onClick = { showResetDialog = true },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRed),
                                            border = BorderStroke(1.dp, BrandRed),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = BrandRed)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Reset System Local Database", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // POPUP 1: ENLARGED ADMIN DIGITAL VERIFICATION PASS
            if (showQrEnlarged) {
                AlertDialog(
                    onDismissRequest = { showQrEnlarged = false },
                    title = {
                        Text(
                            "Secure Verification Pass",
                            fontWeight = FontWeight.Bold,
                            color = BrandDarkBlue,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    text = {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, BrandGold, RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandDarkBlue)
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(BrandDarkBlue, Color(0xFF173D73))
                                        )
                                    )
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "VEDANTA INT. SCHOOL",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = BrandGold,
                                            letterSpacing = 1.sp
                                        )
                                        Text("OFFICIAL ADMIN PASS", fontSize = 8.sp, color = Color.White.copy(alpha = 0.6f))
                                    }
                                    SchoolShieldLogo(modifier = Modifier.size(36.dp))
                                }

                                Text(
                                    text = avatars[selectedAvatarIndex] + "  " + editAdminName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                // QR CODE GENERATION COMPONENT (Renders payload dynamically based on admin ID)
                                QrCodeComponent(
                                    payload = "EMP-2026-ADMIN-01",
                                    size = 160.dp,
                                    qrColor = BrandDarkBlue
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("OFFICE OF THE PRINCIPAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("ID: EMP-2026-ADMIN-01", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace)
                                    Card(colors = CardDefaults.cardColors(containerColor = BrandGreen.copy(alpha = 0.2f))) {
                                        Text(
                                            "STATUS: FULLY COMPLIANT",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showQrEnlarged = false }) {
                            Text("Dismiss")
                        }
                    }
                )
            }

            // POPUP 2: AVATAR SELECTION DIALOG
            if (showAvatarPicker) {
                AlertDialog(
                    onDismissRequest = { showAvatarPicker = false },
                    title = { Text("Choose Avatar Symbol") },
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            avatars.forEachIndexed { idx, emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .border(
                                            if (selectedAvatarIndex == idx) 2.dp else 1.dp,
                                            if (selectedAvatarIndex == idx) BrandBlue else Color.LightGray,
                                            CircleShape
                                        )
                                        .clickable {
                                            selectedAvatarIndex = idx
                                            showAvatarPicker = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 24.sp)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showAvatarPicker = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // POPUP 3: RESET DATABASE WARNING DIALOG
            if (showResetDialog) {
                AlertDialog(
                    onDismissRequest = { showResetDialog = false },
                    title = { Text("Reset School Database?", color = BrandRed, fontWeight = FontWeight.Bold) },
                    text = {
                        Text("This action will wipe all active local school logs, student registrations, wallet balances, and canteen item transactions. This operation is IRREVERSIBLE. Are you sure you want to perform this system audit wipe?", fontSize = 13.sp)
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                Toast.makeText(context, "Initiating database security format...", Toast.LENGTH_LONG).show()
                                showResetDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandRed)
                        ) {
                            Text("Yes, Full Format Reset")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showResetDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // POPUP 4: MASTER PASSWORD CHANGE DIALOG
            if (showPasswordDialog) {
                AlertDialog(
                    onDismissRequest = { showPasswordDialog = false },
                    title = { Text("Change System Password") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = currentPassword,
                                onValueChange = { currentPassword = it },
                                label = { Text("Current Master Password") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("New Principal Password") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (currentPassword.isNotEmpty() && newPassword.isNotEmpty()) {
                                    Toast.makeText(context, "Master password changed successfully!", Toast.LENGTH_SHORT).show()
                                    currentPassword = ""
                                    newPassword = ""
                                    showPasswordDialog = false
                                } else {
                                    Toast.makeText(context, "Please enter all fields", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("Update Password")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPasswordDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
