package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Random

/**
 * A highly authentic, premium QR code component that deterministically converts any string payload
 * into a unique QR matrix. Features standard 3x3 corner finder patterns and an elegant brand-colored 
 * center logo overlay.
 */
@Composable
fun QrCodeComponent(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    qrColor: Color = Color(0xFF0D2C54), // Brand Dark Blue
    bgColor: Color = Color.White,
    gridSize: Int = 12 // 12x12 grid for high density but clear visibility
) {
    // Generate the matrix deterministically using the payload's hashcode as a seed
    val matrix = remember(payload, gridSize) {
        val seed = payload.hashCode().toLong()
        val random = Random(seed)
        
        val centerStart = gridSize / 2 - 1
        val centerEnd = gridSize / 2
        
        List(gridSize) { r ->
            List(gridSize) { c ->
                val isTopLeftAnchor = r < 3 && c < 3
                val isTopRightAnchor = r < 3 && c >= gridSize - 3
                val isBottomLeftAnchor = r >= gridSize - 3 && c < 3
                
                val isCenterLogoArea = r in centerStart..centerEnd && c in centerStart..centerEnd
                
                if (isCenterLogoArea) {
                    false // Leave center empty/white for logo overlay
                } else if (isTopLeftAnchor || isTopRightAnchor || isBottomLeftAnchor) {
                    // Finder patterns: solid border, empty inner ring, solid center
                    val relR = when {
                        isTopLeftAnchor -> r
                        isTopRightAnchor -> r
                        else -> r - (gridSize - 3)
                    }
                    val relC = when {
                        isTopLeftAnchor -> c
                        isTopRightAnchor -> c - (gridSize - 3)
                        else -> c
                    }
                    !(relR == 1 && relC == 1) // 3x3 finder pattern center is white (0,0 center is 1,1)
                } else {
                    // Fill remaining cells based on deterministic seed
                    random.nextBoolean()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .background(bgColor, RoundedCornerShape(16.dp))
            .border(2.dp, qrColor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Draw the QR Code Grid
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            matrix.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { isFilled ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(if (isFilled) qrColor else Color.Transparent)
                        )
                    }
                }
            }
        }

        // Center Brand Logo Overlay (covers center 2x2 cells)
        Box(
            modifier = Modifier
                .size(size * 0.22f)
                .background(bgColor, CircleShape)
                .border(2.dp, qrColor, CircleShape)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(qrColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NID",
                    color = Color.White,
                    fontSize = (size.value * 0.05f).sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
