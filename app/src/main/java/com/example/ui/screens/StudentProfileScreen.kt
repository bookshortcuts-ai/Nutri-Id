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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserEntity
import com.example.ui.components.SchoolShieldLogo
import com.example.ui.viewmodel.NutriIdViewModel

// Brand Colors
private val BrandBlue = Color(0xFF174EA6)
private val BrandDarkBlue = Color(0xFF0D2C54)
private val BrandLightBg = Color(0xFFE8F0FE)
private val BrandGreen = Color(0xFF2EAF5D)
private val BrandGold = Color(0xFFC8A343)
private val BrandRed = Color(0xFFE53935)
private val GlassBorderColor = Color(0xFFE2E8F0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentProfileScreen(
    viewModel: NutriIdViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val student by viewModel.currentUser.collectAsState()

    student?.let { user ->
        var isEditing by remember { mutableStateOf(false) }
        var selectedSectionIndex by remember { mutableStateOf(0) } // 0: Personal & Health, 1: Sports & Achievements, 2: Wallet & Settings

        // Editable state variables
        var editName by remember(user) { mutableStateOf(user.name) }
        var editDob by remember { mutableStateOf("2011-04-12") }
        var editGender by remember { mutableStateOf("Male") }
        var editBloodGroup by remember { mutableStateOf("O+") }
        var editHeight by remember { mutableStateOf("168") }
        var editWeight by remember { mutableStateOf("62") }
        var editAllergies by remember(user) { mutableStateOf(user.allergies) }
        var editMedicalConditions by remember(user) { mutableStateOf(user.medicalConditions) }
        var editCurrentMedications by remember { mutableStateOf("Inhaler (as needed)") }
        var editFoodRestrictions by remember(user) { mutableStateOf(user.foodRestrictions.ifEmpty { "No processed sugars" }) }
        var editDietPlan by remember(user) { mutableStateOf(user.dietPlan) }
        var editDailyCalorieGoal by remember { mutableStateOf("2200") }
        var editDailyWaterGoal by remember { mutableStateOf("2.5") }
        
        // Static info for student
        val studentId = user.id.ifEmpty { "stu123" }
        val classSection = user.classLevel.ifEmpty { "Grade 10-A" }
        val rollNumber = "24"
        val houseName = "Emerald Green House"
        val academicYear = "2026-2027"
        val lastCheckup = "2026-05-15"
        val nutritionScore = 94
        val healthScore = 92

        // Theme / settings local state
        var isDarkTheme by remember { mutableStateOf(false) }
        var selectedLanguage by remember { mutableStateOf("English") }
        var lowBalanceAlerts by remember { mutableStateOf(true) }
        var mealRecommendationsAlerts by remember { mutableStateOf(true) }
        var anonymousOnLeaderboard by remember { mutableStateOf(false) }

        // Avatar selector state
        val avatars = listOf("🦁", "🐯", "🐼", "🦊", "🐨", "🦉")
        var selectedAvatarIndex by remember { mutableStateOf(0) }
        var showAvatarPicker by remember { mutableStateOf(false) }
        var showQrEnlarged by remember { mutableStateOf(false) }

        // Calculate BMI dynamically
        val bmiValue = remember(editHeight, editWeight) {
            val h = editHeight.toDoubleOrNull()?.div(100.0) ?: 1.0
            val w = editWeight.toDoubleOrNull() ?: 0.0
            if (h > 0) {
                String.format("%.1f", w / (h * h))
            } else {
                "22.0"
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            BrandLightBg.copy(alpha = 0.5f),
                            Color(0xFFD2E3FC).copy(alpha = 0.3f)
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
                // HEADER SECTION (Glassmorphism card)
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
                            SchoolShieldLogo(modifier = Modifier.size(44.dp))
                            
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BrandGreen.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "STUDENT PORTAL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Profile Avatar with edit option
                        Box(
                            modifier = Modifier.size(96.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(BrandBlue.copy(alpha = 0.2f), BrandLightBg)
                                        )
                                    )
                                    .border(2.dp, BrandGold, CircleShape)
                                    .clickable { showAvatarPicker = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = avatars[selectedAvatarIndex],
                                    fontSize = 48.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            
                            IconButton(
                                onClick = { showAvatarPicker = true },
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(BrandBlue)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit Avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Name & Class Details
                        if (isEditing) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Student Name") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .testTag("student_name_input"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandBlue)
                            )
                        } else {
                            Text(
                                text = user.name,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDarkBlue,
                                textAlign = TextAlign.Center
                            )
                        }

                        Text(
                            text = "Student ID: $studentId",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Class & Sec", fontSize = 10.sp, color = Color.Gray)
                                Text(classSection, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Color.LightGray)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Roll No", fontSize = 10.sp, color = Color.Gray)
                                Text(rollNumber, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                            }
                            Divider(modifier = Modifier.height(24.dp).width(1.dp), color = Color.LightGray)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("House", fontSize = 10.sp, color = Color.Gray)
                                Text("Emerald 💚", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // ID QR Code Preview Button
                        Button(
                            onClick = { showQrEnlarged = true },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Show Smart ID Card QR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Toggle Edit / Save
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (isEditing) {
                                TextButton(
                                    onClick = {
                                        // Save edits to database
                                        val updatedUser = user.copy(
                                            name = editName,
                                            allergies = editAllergies,
                                            medicalConditions = editMedicalConditions,
                                            foodRestrictions = editFoodRestrictions,
                                            dietPlan = editDietPlan
                                        )
                                        viewModel.updateUserProfile(updatedUser)
                                        isEditing = false
                                        Toast.makeText(context, "Student profile saved locally!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BrandGreen)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Changes", fontWeight = FontWeight.Bold)
                                }
                                TextButton(
                                    onClick = { isEditing = false },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BrandRed)
                                ) {
                                    Text("Cancel")
                                }
                            } else {
                                TextButton(
                                    onClick = { isEditing = true },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BrandBlue)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit Personal Details", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // FILTER CHIPS (Quick jumps)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Health & Personal", "Fitness & Badges", "Wallet & Settings").forEachIndexed { index, label ->
                        FilterChip(
                            selected = selectedSectionIndex == index,
                            onClick = { selectedSectionIndex = index },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // CONDITIONAL SECTION RENDERING
                AnimatedContent(
                    targetState = selectedSectionIndex,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "SectionTransition"
                ) { section ->
                    when (section) {
                        0 -> { // PERSONAL & HEALTH
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Personal details card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Personal Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Date of Birth", fontSize = 10.sp, color = Color.Gray)
                                                if (isEditing) {
                                                    OutlinedTextField(
                                                        value = editDob,
                                                        onValueChange = { editDob = it },
                                                        shape = RoundedCornerShape(8.dp),
                                                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                } else {
                                                    Text(editDob, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Gender", fontSize = 10.sp, color = Color.Gray)
                                                if (isEditing) {
                                                    OutlinedTextField(
                                                        value = editGender,
                                                        onValueChange = { editGender = it },
                                                        shape = RoundedCornerShape(8.dp),
                                                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                } else {
                                                    Text(editGender, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Blood Group", fontSize = 10.sp, color = Color.Gray)
                                                if (isEditing) {
                                                    OutlinedTextField(
                                                        value = editBloodGroup,
                                                        onValueChange = { editBloodGroup = it },
                                                        shape = RoundedCornerShape(8.dp),
                                                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                } else {
                                                    Text(editBloodGroup, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandRed)
                                                }
                                            }
                                        }

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Height (cm)", fontSize = 10.sp, color = Color.Gray)
                                                if (isEditing) {
                                                    OutlinedTextField(
                                                        value = editHeight,
                                                        onValueChange = { editHeight = it },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        shape = RoundedCornerShape(8.dp),
                                                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                } else {
                                                    Text("$editHeight cm", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Weight (kg)", fontSize = 10.sp, color = Color.Gray)
                                                if (isEditing) {
                                                    OutlinedTextField(
                                                        value = editWeight,
                                                        onValueChange = { editWeight = it },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        shape = RoundedCornerShape(8.dp),
                                                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                } else {
                                                    Text("$editWeight kg", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("BMI (Auto)", fontSize = 10.sp, color = Color.Gray)
                                                Text(bmiValue, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandGreen)
                                                Text("Normal", fontSize = 9.sp, color = BrandGreen, fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                }

                                // Health profile card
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
                                            Text("AI Health & Nutrition Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(14.dp))
                                                Text("Active", fontSize = 10.sp, color = BrandBlue, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // Scores row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Card(
                                                modifier = Modifier.weight(1f),
                                                colors = CardDefaults.cardColors(containerColor = BrandGreen.copy(alpha = 0.05f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("Nutrition Score", fontSize = 10.sp, color = Color.Gray)
                                                    Text("$nutritionScore/100", fontSize = 18.sp, fontWeight = FontWeight.Black, color = BrandGreen)
                                                }
                                            }
                                            Card(
                                                modifier = Modifier.weight(1f),
                                                colors = CardDefaults.cardColors(containerColor = BrandBlue.copy(alpha = 0.05f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("Overall Health Score", fontSize = 10.sp, color = Color.Gray)
                                                    Text("$healthScore/100", fontSize = 18.sp, fontWeight = FontWeight.Black, color = BrandBlue)
                                                }
                                            }
                                        }

                                        // Health Details
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            HealthRowItem(
                                                label = "Allergies",
                                                value = editAllergies.ifEmpty { "None listed" },
                                                isWarning = editAllergies.isNotEmpty(),
                                                isEditing = isEditing,
                                                onValueChange = { editAllergies = it }
                                            )
                                            HealthRowItem(
                                                label = "Medical Conditions",
                                                value = editMedicalConditions.ifEmpty { "None" },
                                                isWarning = false,
                                                isEditing = isEditing,
                                                onValueChange = { editMedicalConditions = it }
                                            )
                                            HealthRowItem(
                                                label = "Diet Plan",
                                                value = editDietPlan.ifEmpty { "Vegetarian" },
                                                isWarning = false,
                                                isEditing = isEditing,
                                                onValueChange = { editDietPlan = it }
                                            )
                                            HealthRowItem(
                                                label = "Food Restrictions",
                                                value = editFoodRestrictions,
                                                isWarning = false,
                                                isEditing = isEditing,
                                                onValueChange = { editFoodRestrictions = it }
                                            )

                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Daily Calorie Goal", fontSize = 10.sp, color = Color.Gray)
                                                    if (isEditing) {
                                                        OutlinedTextField(value = editDailyCalorieGoal, onValueChange = { editDailyCalorieGoal = it })
                                                    } else {
                                                        Text("$editDailyCalorieGoal kcal", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Daily Water Intake Goal", fontSize = 10.sp, color = Color.Gray)
                                                    if (isEditing) {
                                                        OutlinedTextField(value = editDailyWaterGoal, onValueChange = { editDailyWaterGoal = it })
                                                    } else {
                                                        Text("$editDailyWaterGoal Liters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    }
                                                }
                                            }

                                            Divider(color = Color.Black.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 4.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Last Health Checkup", fontSize = 11.sp, color = Color.Gray)
                                                Text(lastCheckup, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> { // SPORTS & ACHIEVEMENTS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Sports & Fitness Goal
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Sports & Physical Activities", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column {
                                                Text("Sports Played", fontSize = 10.sp, color = Color.Gray)
                                                Text("Football, Swimming ⚽🏊‍♂️", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandDarkBlue)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Activity Level", fontSize = 10.sp, color = Color.Gray)
                                                Text("Highly Active", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandGreen)
                                            }
                                        }

                                        Column {
                                            Text("Fitness Goal", fontSize = 10.sp, color = Color.Gray)
                                            Text("Increase muscle endurance & cardiovascular fitness.", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandDarkBlue)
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
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Gamified Health Achievements", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = BrandGold.copy(alpha = 0.15f)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    "Leaderboard Rank: #4",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandDarkBlue,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // Badges flow
                                        Text("Healthy Eating Badges", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            BadgeIcon("Salad Champion 🥗")
                                            BadgeIcon("Water Tracker 💧")
                                            BadgeIcon("Fruit Devotee 🍎")
                                            BadgeIcon("Sugar Free Star 🌟")
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        // Rewards
                                        Text("Active Rewards", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            RewardItemRow("Free Canteen Green Smoothie Coupon", "Claim at counter")
                                            RewardItemRow("Double NutriPoints on Salads tomorrow", "Applied automatically")
                                        }
                                    }
                                }
                            }
                        }
                        2 -> { // WALLET, EMERGENCY & SETTINGS
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                                // Wallet stats card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = BrandBlue),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("NutriWallet Stats", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                                        }
                                        Divider(color = Color.White.copy(alpha = 0.15f))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column {
                                                Text("Current Wallet Balance", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                                Text("₹${String.format("%.2f", user.walletBalance)}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Reward Points", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                                Text("${user.rewardPoints} pts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandGold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column {
                                                Text("Est. Monthly Spent", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                                Text("₹1,240.00", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Healthy Streak", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                                                Text("🔥 12 days streak", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }

                                // Emergency Info card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Emergency Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        EmergencyItemRow("Parent Contact", "Sunita Sharma (+91 98765 43210)")
                                        EmergencyItemRow("Emergency Contact", "School Infirmary (+91 98765 43299)")
                                        EmergencyItemRow("Family Doctor", "Dr. Amit Mehta (+91 98765 12345)")
                                        
                                        Card(colors = CardDefaults.cardColors(containerColor = BrandRed.copy(alpha = 0.08f))) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                                Icon(Icons.Default.Warning, contentDescription = null, tint = BrandRed, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text("Special Emergency Note", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandRed)
                                                    Text("Mild asthma. Keep secondary rescue inhaler in class backpack or locker.", fontSize = 10.sp, color = BrandDarkBlue.copy(alpha = 0.8f))
                                                }
                                            }
                                        }
                                    }
                                }

                                // Settings card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("App & Card Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandDarkBlue)
                                        Divider(color = Color.Black.copy(alpha = 0.05f))

                                        // Dark mode toggle
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Palette, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("Dark Theme", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Switch to dark colors", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            Switch(
                                                checked = isDarkTheme,
                                                onCheckedChange = { isDarkTheme = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        // Language Settings dropdown mock
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Language, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("Language", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Select active language", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            TextButton(onClick = {
                                                selectedLanguage = if (selectedLanguage == "English") "Hindi" else "English"
                                                Toast.makeText(context, "Language changed to $selectedLanguage", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Text(selectedLanguage, fontWeight = FontWeight.Bold, color = BrandBlue)
                                            }
                                        }

                                        // Alert toggles
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("Low Balance Alerts", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Notify when wallet falls under ₹100", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            Switch(
                                                checked = lowBalanceAlerts,
                                                onCheckedChange = { lowBalanceAlerts = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Fastfood, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("AI Meal Recommendations", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Periodic notifications for meal matches", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            Switch(
                                                checked = mealRecommendationsAlerts,
                                                onCheckedChange = { mealRecommendationsAlerts = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text("Anonymous Leaderboard", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
                                                    Text("Hide your real name from others", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            Switch(
                                                checked = anonymousOnLeaderboard,
                                                onCheckedChange = { anonymousOnLeaderboard = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrandBlue)
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                Toast.makeText(context, "Initiating high-res card export PDF...", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGold),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Download QR Digital ID Card (PDF)", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // POPUP 1: ENLARGED DIGITAL QR ID CARD
            if (showQrEnlarged) {
                AlertDialog(
                    onDismissRequest = { showQrEnlarged = false },
                    title = {
                        Text(
                            "Smart Student Digital Badge",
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
                                        Text("HEALTH ID PASS", fontSize = 8.sp, color = Color.White.copy(alpha = 0.6f))
                                    }
                                    SchoolShieldLogo(modifier = Modifier.size(36.dp))
                                }

                                Text(
                                    text = avatars[selectedAvatarIndex] + "  " + editName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                // Custom drawing of an elegant high fidelity QR Code vector
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .background(Color.White, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        repeat(10) { row ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                repeat(10) { col ->
                                                    val isBlack = (row + col) % 3 == 0 || (row == 0 || col == 0 || row == 9 || col == 9) && !(row == 4 || col == 4)
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .background(if (isBlack) BrandDarkBlue else Color.White)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("GRADE: $classSection", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("ID: $studentId", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace)
                                    if (editAllergies.isNotEmpty()) {
                                        Card(colors = CardDefaults.cardColors(containerColor = BrandRed.copy(alpha = 0.2f))) {
                                            Text(
                                                "⚠️ ALLERGIC TO: $editAllergies",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            Toast.makeText(context, "Card downloaded successfully!", Toast.LENGTH_SHORT).show()
                            showQrEnlarged = false
                        }) {
                            Text("Download Offline Card")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showQrEnlarged = false }) {
                            Text("Close")
                        }
                    }
                )
            }

            // POPUP 2: AVATAR PICKER
            if (showAvatarPicker) {
                AlertDialog(
                    onDismissRequest = { showAvatarPicker = false },
                    title = { Text("Choose Profile Avatar") },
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
        }
    }
}

@Composable
fun HealthRowItem(
    label: String,
    value: String,
    isWarning: Boolean,
    isEditing: Boolean,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        if (isEditing) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
        } else {
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isWarning) BrandRed else BrandDarkBlue
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun BadgeIcon(emojiLabel: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(emojiLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
        }
    }
}

@Composable
fun RewardItemRow(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
            Text(subtitle, fontSize = 10.sp, color = Color.Gray)
        }
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun EmergencyItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, fontSize = 10.sp, color = Color.Gray)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandDarkBlue)
        }
    }
}
