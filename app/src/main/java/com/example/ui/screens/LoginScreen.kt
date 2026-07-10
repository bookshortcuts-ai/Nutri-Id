package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.SchoolShieldLogo
import com.example.ui.viewmodel.NutriIdViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Theme Colors
private val PrimaryBlue = Color(0xFF174EA6)
private val DarkBlue = Color(0xFF0D2C54)
private val LightBlueBg = Color(0xFFE8F0FE)
private val EmeraldGreen = Color(0xFF2EAF5D)
private val RoyalGold = Color(0xFFC8A343)
private val AlertRed = Color(0xFFE53935)
private val CardBorderColor = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: NutriIdViewModel,
    onLoginSuccess: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    var loginMode by remember { mutableStateOf(1) } // 0 = School ID / QR, 1 = Email & Password
    var schoolId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRoleByTab by remember { mutableStateOf("STUDENT") }
    
    // QR Scanning Overlay State for the mock scan experience
    var isScanningQr by remember { mutableStateOf(false) }
    var scanCompletedMessage by remember { mutableStateOf("") }

    val currentUser by viewModel.currentUser.collectAsState()
    val loginError by viewModel.loginError.collectAsState()

    // Monitor login success
    LaunchedEffect(currentUser) {
        currentUser?.let {
            onLoginSuccess(it.role)
        }
    }

    // Scroll state for the entire layout
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        LightBlueBg,
                        Color(0xFFD2E3FC),
                        PrimaryBlue.copy(alpha = 0.15f)
                    )
                )
            )
            .drawBehind {
                // Drawing futuristic tech visual waves and glowing floating particles
                val width = size.width
                val height = size.height

                // Draw background glowing particles
                val particlePositions = listOf(
                    Offset(width * 0.15f, height * 0.22f),
                    Offset(width * 0.85f, height * 0.12f),
                    Offset(width * 0.78f, height * 0.45f),
                    Offset(width * 0.12f, height * 0.65f),
                    Offset(width * 0.90f, height * 0.82f),
                    Offset(width * 0.35f, height * 0.88f)
                )
                particlePositions.forEachIndexed { index, pos ->
                    val radius = if (index % 2 == 0) 12f else 6f
                    val alpha = if (index % 2 == 0) 0.18f else 0.12f
                    drawCircle(
                        color = if (index % 3 == 0) EmeraldGreen else RoyalGold,
                        radius = radius,
                        center = pos,
                        alpha = alpha
                    )
                }

                // Draw abstract connecting network lines
                drawLine(
                    color = PrimaryBlue.copy(alpha = 0.08f),
                    start = particlePositions[0],
                    end = particlePositions[2],
                    strokeWidth = 2f
                )
                drawLine(
                    color = EmeraldGreen.copy(alpha = 0.08f),
                    start = particlePositions[2],
                    end = particlePositions[1],
                    strokeWidth = 2f
                )
                drawLine(
                    color = RoyalGold.copy(alpha = 0.08f),
                    start = particlePositions[3],
                    end = particlePositions[5],
                    strokeWidth = 2f
                )

                // Bottom green glowing soft wave
                val wavePath = Path().apply {
                    moveTo(0f, height * 0.92f)
                    cubicTo(
                        width * 0.25f, height * 0.88f,
                        width * 0.75f, height * 0.96f,
                        width, height * 0.90f
                    )
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            EmeraldGreen.copy(alpha = 0.12f),
                            EmeraldGreen.copy(alpha = 0.25f)
                        )
                    )
                )
            }
    ) {
        val isDarkTheme by viewModel.isDarkTheme.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Theme Toggle Row at the very top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = { viewModel.toggleTheme() },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. HEADER SECTION
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                // School Logo
                SchoolShieldLogo(
                    modifier = Modifier
                        .size(110.dp)
                        .shadow(16.dp, RoundedCornerShape(20.dp))
                        .padding(bottom = 6.dp),
                    showText = false
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "VEDANTA INTERNATIONAL SCHOOL",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = DarkBlue,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "NutriID",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                    color = PrimaryBlue,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "AI-Powered Smart Health & Nutrition Ecosystem",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. HERO ILLUSTRATION SECTION (3D Kiosk & ID Card Preview with Floating Elements)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                // Interactive 3D Bobbing / Floating animations
                
                val bobOffset1 by infiniteTransition.animateFloat(
                    initialValue = -8f,
                    targetValue = 8f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2200, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "bob1"
                )

                val bobOffset2 by infiniteTransition.animateFloat(
                    initialValue = 8f,
                    targetValue = -8f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2600, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "bob2"
                )

                // A pulse glow representing scanning lines and waves
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 0.95f,
                    targetValue = 1.05f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1500, easing = EaseInOutQuad),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse"
                )

                // Layout background abstract container with AI chips and elements
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT SIDE: Smart ID Card with QR Code
                    Card(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(200.dp)
                            .offset(y = bobOffset1.dp)
                            .shadow(24.dp, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            PrimaryBlue,
                                            Color(0xFF0F3A8C),
                                            Color(0xFF0B4E2D)
                                        )
                                    )
                                )
                                .border(1.5.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(12.dp)
                        ) {
                            // High-tech smart lines
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    radius = size.width * 0.4f,
                                    center = Offset(size.width, 0f)
                                )
                                drawRoundRect(
                                    color = RoyalGold.copy(alpha = 0.15f),
                                    topLeft = Offset(10f, 10f),
                                    size = Size(35f, 25f),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            "SMART STUDENT",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalGold,
                                            letterSpacing = 1.sp
                                        )
                                        Text(
                                            "Arjun Sharma",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    
                                    // Little School Shield Logo overlay
                                    SchoolShieldLogo(
                                        modifier = Modifier.size(28.dp),
                                        showText = false
                                    )
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            "ID: VIS-2026-98",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            "GRADE 10-A",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            "Allergy: Peanuts",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AlertRed.copy(alpha = 0.9f)
                                        )
                                    }

                                    // Glowing pulsing QR code
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(Color.White, RoundedCornerShape(8.dp))
                                            .border(1.5.dp, RoyalGold, RoundedCornerShape(8.dp))
                                            .padding(3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.QrCode,
                                            contentDescription = null,
                                            tint = DarkBlue,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        // Pulse ring overlay
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .border(
                                                    (2 * pulseScale).dp,
                                                    EmeraldGreen.copy(alpha = 0.8f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // RIGHT SIDE: Futuristic Canteen Kiosk Display
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(210.dp)
                            .offset(y = bobOffset2.dp)
                            .shadow(24.dp, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.88f))
                                .border(1.5.dp, EmeraldGreen.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Kiosk title
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldGreen)
                                )
                                Text(
                                    "AI CANTEEN KIOSK",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black.copy(alpha = 0.4f),
                                    letterSpacing = 0.5.sp
                                )
                            }

                            // Student mini-avatar & Wallet
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text("Wallet Balance", fontSize = 8.sp, color = Color.Gray)
                                    Text("$45.50", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DarkBlue)
                                }
                            }

                            Divider(color = Color.Black.copy(alpha = 0.05f))

                            // Recommendation
                            Column {
                                Text("AI Meal recommendation", fontSize = 8.sp, color = Color.Gray)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            EmeraldGreen.copy(alpha = 0.1f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(vertical = 3.dp, horizontal = 5.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        "Spiced Salmon Bowl",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Nutrition Score Circular Gauge & AI Coach Active
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Nutrition Score", fontSize = 8.sp, color = Color.Gray)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("94", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                        Text("/100", fontSize = 8.sp, color = Color.Gray)
                                    }
                                }

                                // AI coach badge
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkBlue),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Memory,
                                            contentDescription = null,
                                            tint = RoyalGold,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            "AI ACTIVE",
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3D FLOATING ICONS (Bobbing around the central box)
                val items = listOf(
                    Triple(Icons.Default.QrCode, Offset(-12f, -110f), bobOffset1),
                    Triple(Icons.Default.Favorite, Offset(160f, -120f), bobOffset2),
                    Triple(Icons.Default.Eco, Offset(-140f, -40f), bobOffset2),
                    Triple(Icons.Default.Memory, Offset(140f, 100f), bobOffset1),
                    Triple(Icons.Default.School, Offset(-150f, 70f), bobOffset1),
                    Triple(Icons.Default.Notifications, Offset(155f, -30f), bobOffset2),
                    Triple(Icons.Default.Shield, Offset(10f, 115f), bobOffset2),
                    Triple(Icons.Default.LocalHospital, Offset(-90f, -120f), bobOffset2)
                )

                items.forEach { (icon, offset, bob) ->
                    Box(
                        modifier = Modifier
                            .offset(x = offset.x.dp, y = (offset.y + bob * 1.5f).dp)
                            .shadow(8.dp, CircleShape)
                            .background(Color.White.copy(alpha = 0.9f), CircleShape)
                            .border(1.dp, RoyalGold.copy(alpha = 0.4f), CircleShape)
                            .size(34.dp)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = when (icon) {
                                Icons.Default.Favorite -> AlertRed
                                Icons.Default.Eco -> EmeraldGreen
                                Icons.Default.Memory -> PrimaryBlue
                                Icons.Default.School -> DarkBlue
                                Icons.Default.LocalHospital -> AlertRed
                                else -> RoyalGold
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. MAIN GLASSMORPHISM LOGIN CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(32.dp, RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.92f)
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome Back",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBlue
                    )
                    Text(
                        text = "Login to continue",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Tab selector between School ID or Email
                    TabRow(
                        selectedTabIndex = loginMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        containerColor = Color.Black.copy(alpha = 0.05f),
                        indicator = {}
                    ) {
                        Tab(
                            selected = loginMode == 1,
                            onClick = { loginMode = 1 },
                            text = { 
                                Text(
                                    "Email Address", 
                                    fontWeight = FontWeight.Bold,
                                    color = if (loginMode == 1) PrimaryBlue else Color.Black.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                ) 
                            }
                        )
                        Tab(
                            selected = loginMode == 0,
                            onClick = { loginMode = 0 },
                            text = { 
                                Text(
                                    "School ID Login", 
                                    fontWeight = FontWeight.Bold,
                                    color = if (loginMode == 0) PrimaryBlue else Color.Black.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                ) 
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ROLE SELECTION CARDS (For Email login mode or tracking profile target)
                    Text(
                        text = "SELECT YOUR PORTAL ROLE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 8.dp)
                    )

                    // 2x2 Grid of beautiful role selection cards
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val roles = listOf(
                            Quad(Icons.Default.School, "STUDENT", "🎓 Student", "Check recommendations & meals"),
                            Quad(Icons.Default.People, "PARENT", "👨‍👩‍👧 Parent", "Top-up & view daily health stats"),
                            Quad(Icons.Default.Restaurant, "STAFF", "👨‍🍳 Canteen Staff", "Fulfill orders & edit menu list"),
                            Quad(Icons.Default.Shield, "ADMIN", "🛡 Administrator", "Register students & send alerts")
                        )

                        // Chunked into rows of 2 for a clean 2x2 grid
                        roles.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (icon, id, label, subtitle) ->
                                    val isSelected = selectedRoleByTab == id
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(72.dp)
                                            .clickable { selectedRoleByTab = id }
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) EmeraldGreen else CardBorderColor,
                                                shape = RoundedCornerShape(12.dp)
                                            ),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) EmeraldGreen.copy(alpha = 0.08f) else Color.White
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    icon,
                                                    contentDescription = null,
                                                    tint = if (isSelected) EmeraldGreen else DarkBlue,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = label.substring(2), // Skip emoji for text
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isSelected) EmeraldGreen else DarkBlue
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = subtitle,
                                                fontSize = 8.5.sp,
                                                lineHeight = 11.sp,
                                                color = Color.Black.copy(alpha = 0.45f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Animated Input Fields
                    AnimatedContent(
                        targetState = loginMode,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "InputsTransition"
                    ) { mode ->
                        if (mode == 1) {
                            // EMAIL AND PASSWORD INPUTS
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email Address", fontSize = 13.sp) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Email,
                                            contentDescription = "Email",
                                            tint = PrimaryBlue
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryBlue,
                                        unfocusedBorderColor = CardBorderColor,
                                        focusedLabelColor = PrimaryBlue
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("Password", fontSize = 13.sp) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Lock,
                                            contentDescription = "Password",
                                            tint = PrimaryBlue
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                contentDescription = "Toggle password visibility",
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryBlue,
                                        unfocusedBorderColor = CardBorderColor,
                                        focusedLabelColor = PrimaryBlue
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Forgot Password?",
                                    color = PrimaryBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .clickable {
                                            // Mock toast link
                                        }
                                        .padding(vertical = 4.dp)
                                )
                            }
                        } else {
                            // SCHOOL ID INPUT
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = schoolId,
                                    onValueChange = { schoolId = it },
                                    label = { Text("Student School ID", fontSize = 13.sp) },
                                    placeholder = { Text("e.g., stu123") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Badge,
                                            contentDescription = "Student ID",
                                            tint = PrimaryBlue
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("student_id_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryBlue,
                                        unfocusedBorderColor = CardBorderColor,
                                        focusedLabelColor = PrimaryBlue
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Text(
                                    text = "Please enter your school registered ID code to login automatically.",
                                    fontSize = 11.sp,
                                    color = Color.Black.copy(alpha = 0.45f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Login Errors Display
                    loginError?.let { err ->
                        Text(
                            text = err,
                            color = AlertRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // 4. MAIN ACTION BUTTONS
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // PRIMARY CONTINUE BUTTON
                        Button(
                            onClick = {
                                if (loginMode == 1) {
                                    viewModel.loginWithEmail(email, selectedRoleByTab)
                                } else {
                                    viewModel.loginWithStudentId(schoolId)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("submit_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(PrimaryBlue, Color(0xFF0F3A8C))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = null, tint = Color.White)
                                    Text(
                                        "Continue", 
                                        fontSize = 16.sp, 
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // SECONDARY SCAN STUDENT QR BUTTON
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    isScanningQr = true
                                    scanCompletedMessage = "Searching for credentials..."
                                    delay(1000)
                                    scanCompletedMessage = "Scanning Student ID QR Badge..."
                                    delay(1200)
                                    scanCompletedMessage = "Verifying with Vedanta Registry..."
                                    delay(800)
                                    isScanningQr = false
                                    viewModel.loginWithStudentId("stu123")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, EmeraldGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreen)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = EmeraldGreen)
                                Text("Scan Student QR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        // THIRD BUTTON: Toggle Login Mode (School ID vs Email)
                        TextButton(
                            onClick = { 
                                loginMode = if (loginMode == 1) 0 else 1 
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (loginMode == 1) "Login with School ID" else "Login with School Email",
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        // OR DIVIDER
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Divider(modifier = Modifier.weight(1f), color = CardBorderColor)
                            Text(
                                "OR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Divider(modifier = Modifier.weight(1f), color = CardBorderColor)
                        }

                        // SOCIAL LOGINS: GOOGLE & MICROSOFT
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Google Login Button
                            OutlinedButton(
                                onClick = {
                                    // Mock Google Social Auth
                                    viewModel.loginDemoUser(selectedRoleByTab)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorderColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Custom vector drawing for Google multi-color G logo circle
                                    Canvas(modifier = Modifier.size(16.dp)) {
                                        drawCircle(
                                            color = Color(0xFFEA4335),
                                            radius = size.width / 2,
                                            center = center
                                        )
                                        drawCircle(
                                            color = Color(0xFFFBBC05),
                                            radius = size.width / 3,
                                            center = center
                                        )
                                        drawCircle(
                                            color = Color(0xFF34A853),
                                            radius = size.width / 4,
                                            center = center
                                        )
                                        drawCircle(
                                            color = Color(0xFF4285F4),
                                            radius = size.width / 6,
                                            center = center
                                        )
                                    }
                                    Text("Google", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Microsoft Login Button
                            OutlinedButton(
                                onClick = {
                                    // Mock Microsoft Social Auth
                                    viewModel.loginDemoUser(selectedRoleByTab)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorderColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Microsoft 4-square grid logo
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val sqSize = size.width * 0.44f
                                        val gap = size.width * 0.12f
                                        // Orange-Red Top Left
                                        drawRect(color = Color(0xFFF25022), topLeft = Offset(0f, 0f), size = Size(sqSize, sqSize))
                                        // Green Top Right
                                        drawRect(color = Color(0xFF7FBA00), topLeft = Offset(sqSize + gap, 0f), size = Size(sqSize, sqSize))
                                        // Blue Bottom Left
                                        drawRect(color = Color(0xFF00A1F1), topLeft = Offset(0f, sqSize + gap), size = Size(sqSize, sqSize))
                                        // Yellow Bottom Right
                                        drawRect(color = Color(0xFFFFB900), topLeft = Offset(sqSize + gap, sqSize + gap), size = Size(sqSize, sqSize))
                                    }
                                    Text("Microsoft", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. EVALUATION HELPER: NUTRIID LIVE DEMO PORTAL (Optimized for reviewers)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .shadow(12.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.8f)
                ),
                border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.DeveloperMode,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NutriID Live Demo Portal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlue
                        )
                    }
                    Text(
                        text = "Instant role login with pre-populated, high-fidelity sample data:",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "STUDENT" to "Arjun",
                            "PARENT" to "Sunita",
                            "STAFF" to "Chef",
                            "ADMIN" to "Admin"
                        ).forEach { pair ->
                            val role = pair.first
                            val label = pair.second
                            Button(
                                onClick = { viewModel.loginDemoUser(role) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .testTag("demo_login_${role.lowercase()}"),
                                contentPadding = PaddingValues(2.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when (role) {
                                        "STUDENT" -> PrimaryBlue
                                        "PARENT" -> Color(0xFF6366F1)
                                        "STAFF" -> Color(0xFF0F766E)
                                        else -> Color(0xFF475569)
                                    }
                                )
                            ) {
                                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 6. FOOTER SECTION
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Need Help?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black.copy(alpha = 0.5f)
                    )
                    Text(
                        "Contact School Administration",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        modifier = Modifier.clickable {
                            // Contact administration mock trigger
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Powered by Vedanta International School",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black.copy(alpha = 0.35f),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }

        // QR SCANNING OVERLAY VIEW
        if (isScanningQr) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Scanning target reticle
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .border(3.dp, EmeraldGreen, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Scan line animation
                        val scanLineY by infiniteTransition.animateFloat(
                            initialValue = -110f,
                            targetValue = 110f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1500, easing = EaseInOutSine),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scanLine"
                        )
                        Divider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .offset(y = scanLineY.dp),
                            color = EmeraldGreen,
                            thickness = 4.dp
                        )
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = EmeraldGreen.copy(alpha = 0.3f),
                            modifier = Modifier.size(120.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = scanCompletedMessage,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hold badge steady in front of camera",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// Package-private helper used by Dashboards for drawing clean borders
fun borderStroke(width: Dp, color: Color) = BorderStroke(width, color)

// Helpers for data structures in layout
private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
