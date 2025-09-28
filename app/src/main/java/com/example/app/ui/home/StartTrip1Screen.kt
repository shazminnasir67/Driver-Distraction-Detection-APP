package com.example.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import com.example.app.R
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.PrimaryNeon



@Composable
fun StartTrip1Screen(
    onBackClick: () -> Unit,
    onStartTripClick: () -> Unit = {}

) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp) // No navigation bar, so less padding
        ) {
            item {
                // Same header as home screen with back button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,   // Start color
                                    PrimaryNeon    // End color
                                ),
                                startY = -30f,         // Top of the box
                                endY = 400f          // Where the gradient finishes
                            ),
                            shape = RoundedCornerShape(
                                bottomStart = 40.dp, // bottom-left corner
                                bottomEnd = 40.dp,   // bottom-right corner
                                topStart = 0.dp,     // top-left corner
                                topEnd = 0.dp        // top-right corner
                            )
                        )
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 25.dp,     // custom top padding
                            bottom = 38.dp   // custom bottom padding
                        )
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Back button
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1F1F1F))
                                    .clickable { onBackClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "←",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Hello, Shazmin", color = Color.Black, style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val locPainter = kotlin.runCatching { painterResource(id = R.drawable.location) }.getOrNull()
                                    if (locPainter != null) {
                                        Image(
                                            painter = locPainter,
                                            contentDescription = "Location",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Islamabad", color = Color(0xFF1F1F1F), style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            // Notification icon
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1F1F1F))
                                    .clickable { /* Handle notification click */ }
                                    .padding(10.dp)
                            ) {
                                val bellPainter = kotlin.runCatching { painterResource(id = R.drawable.notification) }.getOrNull()
                                if (bellPainter != null) {
                                    Image(
                                        painter = bellPainter,
                                        contentDescription = "Notifications",
                                        modifier = Modifier
                                            .size(22.dp)
                                            .align(Alignment.Center)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = "Where's Your Next\nDestination?",
                            color = Color.Black,
                            style = MaterialTheme.typography.displayMedium
                        )
                    }
                }
            }
            val cardGradient = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF2A2A28),
                    Color(0xFF1A1A18),
                    Color(0xFF0F0F0F)
                )
            )
            
            item {
                // Ready To Start Your Journey card
                Box(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardGradient)
                        .border(
                            width = 1.dp,
                            color = Color(0xFF4A4A4A),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Ready To Start Your\nJourney?",
                            color = HeadingWhite,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Surface(
                            color = PrimaryNeon,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clickable { onStartTripClick() }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Text(text = "Start Trip", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Info message with icon - centered
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Info icon using drawable
                            val infoPainter = kotlin.runCatching { painterResource(id = R.drawable.info_outlined) }.getOrNull()
                            if (infoPainter != null) {
                                Image(
                                    painter = infoPainter,
                                    contentDescription = "Info",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = "Keep your face visible during the trip for continuous monitoring.",
                                color = Color(0xFFB0B0B0),
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                textAlign = TextAlign.Left
                            )
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Recent Activity section
                Text(
                    text = "Recent Activity",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                
                Spacer(modifier = Modifier.height(2.dp))
                
                // Shadow at bottom of page above cards
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)

                )
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Recent activity items with more gap
            item {
                RecentActivityCard(
                    date = "Friday, May 09",
                    pickUp = "Blue Area",
                    destination = "Bahria Town",
                    percentage = "-15%",
                    percentageColor = Color(0xFFFF6B6B),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp) // Increased gap
                )
            }
            
            item {
                RecentActivityCard(
                    date = "Friday, May 19",
                    pickUp = "Blue Area",
                    destination = "Bahria Town",
                    percentage = "+3%",
                    percentageColor = Color(0xFF4CAF50),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp) // Increased gap
                )
            }
            
            item {
                RecentActivityCard(
                    date = "Friday, June 09",
                    pickUp = "Blue Area",
                    destination = "Bahria Town",
                    percentage = "+33%",
                    percentageColor = Color(0xFF4CAF50),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp) // Increased gap
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun RecentActivityCard(
    date: String,
    pickUp: String,
    destination: String,
    percentage: String,
    percentageColor: Color,
    modifier: Modifier = Modifier
) {
    PremiumTripCard(
        date = date,
        pickUp = pickUp,
        destination = destination,
        percentage = percentage,
        percentageColor = percentageColor,
        modifier = modifier
    )
}

// ========== PREMIUM 2025 TRIP CARD DESIGN ==========

@Composable
private fun PremiumTripCard(
    date: String,
    pickUp: String,
    destination: String,
    percentage: String,
    percentageColor: Color,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }
    
    // Simple card design without performance categorization
    
    // Dynamic trip duration (mock data - would come from actual trip data)
    val tripDuration = when (date) {
        "Friday, May 09" -> "24 min"
        "Friday, May 19" -> "31 min" 
        "Friday, June 09" -> "18 min"
        else -> "25 min"
    }
    
    // Micro-interaction animations
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    
    val animatedElevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 8.dp,
        animationSpec = tween(150),
        label = "elevation"
    )
    
    // Simple card gradient - no performance-based colors

    
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(animatedScale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                // Handle trip details navigation
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { 
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    }
                )
            },
        shape = RoundedCornerShape(24.dp),
        shadowElevation = animatedElevation,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(Color(0xFF22221F))
//                .border(
//                    width = 1.dp,
//                    color = Color(0xFF4A4A4A),
//                    shape = RoundedCornerShape(24.dp)
//                )
                .padding(20.dp)
        ) {
            Column {
                // Simple header - date on left, percentage on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatSmartDate(date),
                        color = Color(0xFFE0E0E0),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Text(
                        text = percentage,
                        color = percentageColor,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Simple route with original dotted line
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pick Up",
                            color = Color(0xFFB0B0B0),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp
                        )
                        Text(
                            text = pickUp,
                            color = HeadingWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    // Original dotted line
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
                            drawLine(
                                color = PrimaryNeon,
                                start = Offset(0f, size.height / 2),
                                end = Offset(size.width, size.height / 2),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = pathEffect
                            )
                        }
                    }
                    
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Destination",
                            color = Color(0xFFB0B0B0),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp
                        )
                        Text(
                            text = destination,
                            color = HeadingWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// Helper function for smart date formatting
private fun formatSmartDate(date: String): String {
    return when {
        date.contains("June 09") -> "Today"
        date.contains("May 19") -> "Last week"
        date.contains("May 09") -> "2 weeks ago"
        else -> date.substringAfter(", ")
    }
}
