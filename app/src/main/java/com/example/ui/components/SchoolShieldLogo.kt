package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SchoolShieldLogo(
    modifier: Modifier = Modifier,
    showText: Boolean = false
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2
            
            // Gold and Green Colors from Logo
            val goldColor = Color(0xFFC5A059) // Warm school gold
            val forestGreen = Color(0xFF0B4E2D) // Forest green from crest
            val goldLight = Color(0xFFE5C158)
            
            // 1. Draw Golden Laurels (Olive Wreaths) on left and right sides
            val radiusX = width * 0.42f
            val radiusY = height * 0.40f
            
            // Left Laurel branch
            for (angleDeg in 100..260 step 20) {
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val lx = centerX + radiusX * cos(angleRad).toFloat()
                val ly = centerY + radiusY * sin(angleRad).toFloat()
                
                rotate(degrees = angleDeg + 90f, pivot = Offset(lx, ly)) {
                    // Draw main leaf
                    drawOval(
                        color = goldColor,
                        topLeft = Offset(lx - width * 0.04f, ly - height * 0.08f),
                        size = Size(width * 0.08f, height * 0.15f)
                    )
                    // Draw highlight
                    drawOval(
                        color = goldLight,
                        topLeft = Offset(lx - width * 0.02f, ly - height * 0.06f),
                        size = Size(width * 0.04f, height * 0.10f)
                    )
                }
            }
            
            // Right Laurel branch
            for (angleDeg in -80..80 step 20) {
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val rx = centerX + radiusX * cos(angleRad).toFloat()
                val ry = centerY + radiusY * sin(angleRad).toFloat()
                
                rotate(degrees = angleDeg - 90f, pivot = Offset(rx, ry)) {
                    drawOval(
                        color = goldColor,
                        topLeft = Offset(rx - width * 0.04f, ry - height * 0.08f),
                        size = Size(width * 0.08f, height * 0.15f)
                    )
                    drawOval(
                        color = goldLight,
                        topLeft = Offset(rx - rx * 0.01f, ry - height * 0.06f),
                        size = Size(width * 0.04f, height * 0.10f)
                    )
                }
            }

            // 2. Draw Shield Path
            val shieldPath = Path().apply {
                val w = width * 0.55f
                val h = height * 0.65f
                val left = centerX - w / 2
                val top = centerY - h / 2 - height * 0.05f
                val right = centerX + w / 2
                val bottom = top + h
                
                // Shield top curve & ears
                moveTo(centerX, top + h * 0.12f)
                cubicTo(centerX - w * 0.25f, top, left + w * 0.1f, top, left, top + h * 0.15f)
                
                // Shield sides
                cubicTo(left - w * 0.05f, top + h * 0.45f, left + w * 0.05f, top + h * 0.75f, centerX, bottom)
                cubicTo(right - w * 0.05f, top + h * 0.75f, right + w * 0.05f, top + h * 0.45f, right, top + h * 0.15f)
                
                cubicTo(right - w * 0.1f, top, centerX + w * 0.25f, top, centerX, top + h * 0.12f)
                close()
            }
            
            // Fill Shield Background with Forest Green
            drawPath(path = shieldPath, color = forestGreen)
            
            // Draw Gold Shield Border
            drawPath(
                path = shieldPath,
                color = goldColor,
                style = Stroke(width = width * 0.04f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            
            // Inner gold accent line
            drawPath(
                path = shieldPath,
                color = goldLight,
                style = Stroke(width = width * 0.01f)
            )

            // 3. Draw Golden Open Book in upper-middle of shield
            val bookW = width * 0.26f
            val bookH = height * 0.16f
            val bookLeft = centerX - bookW / 2
            val bookTop = centerY - height * 0.22f
            
            val bookPath = Path().apply {
                // Left page
                moveTo(centerX, bookTop + bookH * 0.4f)
                cubicTo(centerX - bookW * 0.25f, bookTop, bookLeft + bookW * 0.1f, bookTop, bookLeft, bookTop + bookH * 0.1f)
                lineTo(bookLeft, bookTop + bookH * 0.8f)
                cubicTo(bookLeft + bookW * 0.1f, bookTop + bookH * 0.7f, centerX - bookW * 0.25f, bookTop + bookH * 0.7f, centerX, bookTop + bookH * 0.95f)
                
                // Right page
                cubicTo(centerX + bookW * 0.25f, bookTop + bookH * 0.7f, bookLeft + bookW * 0.9f, bookTop + bookH * 0.7f, bookLeft + bookW, bookTop + bookH * 0.8f)
                lineTo(bookLeft + bookW, bookTop + bookH * 0.1f)
                cubicTo(bookLeft + bookW * 0.9f, bookTop, centerX + bookW * 0.25f, bookTop, centerX, bookTop + bookH * 0.4f)
                close()
            }
            drawPath(path = bookPath, color = goldLight)
            drawPath(path = bookPath, color = goldColor, style = Stroke(width = width * 0.015f))
            
            // Draw letters "V", "I", "S" inside book
            // Left page letter "V"
            val vPath = Path().apply {
                moveTo(centerX - bookW * 0.28f, bookTop + bookH * 0.25f)
                lineTo(centerX - bookW * 0.22f, bookTop + bookH * 0.55f)
                lineTo(centerX - bookW * 0.16f, bookTop + bookH * 0.25f)
            }
            drawPath(path = vPath, color = forestGreen, style = Stroke(width = width * 0.018f, cap = StrokeCap.Round))
            
            // Center separator letter "I"
            val iPath = Path().apply {
                moveTo(centerX, bookTop + bookH * 0.35f)
                lineTo(centerX, bookTop + bookH * 0.65f)
            }
            drawPath(path = iPath, color = forestGreen, style = Stroke(width = width * 0.018f, cap = StrokeCap.Round))
            
            // Right page letter "S"
            val sPath = Path().apply {
                moveTo(centerX + bookW * 0.16f, bookTop + bookH * 0.28f)
                cubicTo(centerX + bookW * 0.22f, bookTop + bookH * 0.22f, centerX + bookW * 0.24f, bookTop + bookH * 0.38f, centerX + bookW * 0.21f, bookTop + bookH * 0.42f)
                cubicTo(centerX + bookW * 0.18f, bookTop + bookH * 0.46f, centerX + bookW * 0.26f, bookTop + bookH * 0.52f, centerX + bookW * 0.20f, bookTop + bookH * 0.58f)
            }
            drawPath(path = sPath, color = forestGreen, style = Stroke(width = width * 0.015f, cap = StrokeCap.Round))

            // 4. Draw Ribbon Banner (Below the shield)
            val bannerPath = Path().apply {
                val bW = width * 0.50f
                val bH = height * 0.15f
                val bL = centerX - bW / 2
                val bT = centerY + height * 0.15f
                
                moveTo(bL, bT + bH * 0.2f)
                lineTo(centerX, bT)
                lineTo(bL + bW, bT + bH * 0.2f)
                lineTo(bL + bW * 0.9f, bT + bH * 0.8f)
                lineTo(centerX, bT + bH)
                lineTo(bL + bW * 0.1f, bT + bH * 0.8f)
                close()
            }
            drawPath(path = bannerPath, color = goldColor)
            drawPath(path = bannerPath, color = goldLight, style = Stroke(width = width * 0.01f))
        }
        
        if (showText) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.52f)
                    .padding(top = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "VEDANTA",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "INTERNATIONAL",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 9.sp
                )
                Text(
                    text = "SCHOOL",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
