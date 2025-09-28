package com.example.app.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingBlack
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.PrimaryNeon

data class TripData(
    val id: Int,
    val date: String,
    val pickUp: String,
    val destination: String,
    val distance: String,
    val duration: String,
    val distractionScore: String
)

@Composable
fun TripsScreen() {
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    
    // Sample trip data - replace with actual data from your repository
    val allTrips = remember {
        listOf(
            TripData(1, "Friday, May 09", "Blue Area", "Bahria Town", "21km", "40 mins", "33%"),
            TripData(2, "Friday, May 09", "Blue Area", "Bahria Town", "21km", "40 mins", "33%"),
            TripData(3, "Friday, May 09", "Blue Area", "Bahria Town", "21km", "40 mins", "33%"),
            TripData(4, "Friday, May 09", "Blue Area", "Bahria Town", "21km", "40 mins", "33%"),
            TripData(5, "Friday, May 09", "Blue Area", "Bahria Town", "21km", "40 mins", "33%"),
            TripData(6, "Thursday, May 08", "F-7 Markaz", "DHA Phase 2", "15km", "25 mins", "18%"),
            TripData(7, "Wednesday, May 07", "Gulberg", "Johar Town", "18km", "35 mins", "42%"),
            TripData(8, "Tuesday, May 06", "Model Town", "Liberty Market", "12km", "22 mins", "15%"),
            TripData(9, "Monday, May 05", "Cantt", "Mall Road", "16km", "30 mins", "28%"),
            TripData(10, "Sunday, May 04", "DHA", "Emporium Mall", "25km", "45 mins", "55%")
        )
    }
    
    // Filter trips based on search query
    val filteredTrips = remember(searchQuery, allTrips) {
        if (searchQuery.isBlank()) {
            allTrips
        } else {
            allTrips.filter { trip ->
                trip.date.contains(searchQuery, ignoreCase = true) ||
                trip.pickUp.contains(searchQuery, ignoreCase = true) ||
                trip.destination.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp) // Add padding for bottom navigation
        ) {
            // Header with search
            item {
                TripsHeader(
                    isSearchExpanded = isSearchExpanded,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSearchToggle = { 
                        isSearchExpanded = !isSearchExpanded
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Total trips counter
            item {
                TotalTripsCard(totalTrips = filteredTrips.size)
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Trip cards
            items(filteredTrips) { trip ->
                TripCard(
                    date = trip.date,
                    pickUp = trip.pickUp,
                    destination = trip.destination,
                    distance = trip.distance,
                    duration = trip.duration,
                    distractionScore = trip.distractionScore,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun TripsHeader(
    isSearchExpanded: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Main header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            Surface(
                modifier = Modifier.size(60.dp),
                color = Color(0xFF3A3A3A),
                shape = CircleShape
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "←",
                        color = HeadingWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            // Title
            Text(
                text = "Trips",
                color = HeadingWhite,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            
            // Search button
            Surface(
                modifier = Modifier
                    .size(60.dp)
                    .clickable { onSearchToggle() },
                color = Color(0xFF3A3A3A),
                shape = CircleShape
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    val searchPainter = kotlin.runCatching { 
                        painterResource(id = R.drawable.search_white)
                    }.getOrNull()
                    if (searchPainter != null) {
                        Image(
                            painter = searchPainter,
                            contentDescription = "Search",
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "🔍",
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
        
        // Animated search bar
        AnimatedVisibility(
            visible = isSearchExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Beautiful search bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.85f) // Not full width, just 85%
                        .height(48.dp),
                    color = Color(0xFF2A2A2A),
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val searchBarPainter = kotlin.runCatching { 
                            painterResource(id = R.drawable.search_white)
                        }.getOrNull()
                        if (searchBarPainter != null) {
                            Image(
                                painter = searchBarPainter,
                                contentDescription = "Search",
                                modifier = Modifier.size(18.dp),
                                colorFilter = ColorFilter.tint(Color(0xFF888888))
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 14.sp,
                                color = HeadingWhite
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(PrimaryNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search trips...",
                                    color = Color(0xFF888888),
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalTripsCard(totalTrips: Int) {
    // Use the same gradient as current status card
    val cardGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF2A2A28),
            Color(0xFF1A1A18),
            Color(0xFF0F0F0F)
        )
    )
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(HeadingBlack)
            .border(
                width = 1.dp,
                color = Color(0xFF4A4A4A),
                shape = RoundedCornerShape(24.dp)
            ),
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Trips",
                        color = Color.Black,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Last 30 days",
                        color = Color(0xFF888888),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                Text(
                    text = totalTrips.toString(),
                    color = Color.Black,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp
                )
            }
        }
    }
}

@Composable
private fun MetricChip(
    iconRes: Int,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF2A2A2A),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val iconPainter = kotlin.runCatching { 
                painterResource(id = iconRes) 
            }.getOrNull()
            
            if (iconPainter != null) {
                Image(
                    painter = iconPainter,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(Color(0xFF888888))
                )
            }
            
            Spacer(modifier = Modifier.width(6.dp))
            
            Text(
                text = value,
                color = HeadingWhite,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TripCard(
    date: String,
    pickUp: String,
    destination: String,
    distance: String,
    duration: String,
    distractionScore: String,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }
    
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
    
    // Date outside the card
    Column(modifier = modifier) {
        // Date outside card (only show if different from previous)
        Text(
            text = date,
            color = Color(0xFFE0E0E0),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Card content
        Surface(
            modifier = Modifier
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
                    .border(
                        width = 1.dp,
                        color = Color(0xFF4A4A4A),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    // Route with dotted line (original design)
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
                        
                        // Dotted line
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
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Modern metrics row - visual icons + minimal text
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Distance with location icon
                        MetricChip(
                            iconRes = R.drawable.location,
                            value = distance
                        )
                        
                        // Duration with time icon
                        MetricChip(
                            iconRes = R.drawable.time,
                            value = duration
                        )
                        
                        // Distraction score with warning icon
                        MetricChip(
                            iconRes = R.drawable.warning_rounded,
                            value = distractionScore
                        )
                    }
                }
            }
        }
    }
    }
