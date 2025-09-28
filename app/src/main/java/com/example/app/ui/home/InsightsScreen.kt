package com.example.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.PrimaryNeon
import kotlin.math.sin
import kotlin.math.PI
import kotlin.math.cos

@Composable
fun InsightsScreen() {
    val haptic = LocalHapticFeedback.current
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp) // Add padding for bottom navigation
        ) {
            // Header
            item {
                InsightsHeader()
                Spacer(modifier = Modifier.height(24.dp))
            }
            item {
                Text(
                    text = "Last updated: Sep 17, 2025",
                    color = Color(0xFF888888),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(40.dp))
            }
            
            // Main content card
            item {
                InsightsMainCard()
                Spacer(modifier = Modifier.height(24.dp))
            }
            

            
            // Last updated


            item {
                Spacer(modifier = Modifier.height(8.dp))

                // Key Metric Summary section
                Text(
                    text = "Key Metric Summary",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Chart 1: Distraction Detection
            item {
                DistractionDetectionChart(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            // Chart 2: Average Drive Duration
            item {
                AverageDriveDurationChart(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            // Chart 3: Average Time Distracted
            item {
                AverageTimeDistractedChart(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            // Chart 4: Focus Level
            item {
                FocusLevelChart(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }

            // Learn more section
            item {
                LearnMoreSection()
                Spacer(modifier = Modifier.height(16.dp))
            }
        }


    }
}

@Composable
private fun InsightsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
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
            text = "Insights",
            color = HeadingWhite,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        
        // Menu button
        Surface(
            modifier = Modifier.size(60.dp),
            color = Color(0xFF3A3A3A),
            shape = CircleShape
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                val menuPainter = kotlin.runCatching { 
                    painterResource(id = R.drawable.menu_icon) 
                }.getOrNull()
                if (menuPainter != null) {
                    Image(
                        painter = menuPainter,
                        contentDescription = "Menu",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightsMainCard() {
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
            .background(Color(0xFF22221F))
           ,
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header text
            Text(
                text = "You're doing great!",
                color = HeadingWhite,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Your average focus score has improved by 11% over the past 30 days.",
                color = Color(0xFFB0B0B0),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Focus Score Section
            Text(
                text = "Focus Score",
                color = HeadingWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "72",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = "1 year +11%",
                        color = Color(0xFF4CAF50),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Chart
            FocusScoreChart()
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Chart labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val months = listOf("Jan 21", "Feb 21", "Mar 21", "Apr 21", "May 21", "Jun 21", "Jul 21")
                months.forEach { month ->
                    Text(
                        text = month,
                        color = Color(0xFF888888),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusScoreChart() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val width = size.width
        val height = size.height
        val path = Path()
        
        // Sample data points for the wavy chart
        val dataPoints = listOf(0.6f, 0.4f, 0.7f, 0.5f, 0.6f, 0.3f, 0.8f, 0.4f, 0.9f, 0.7f, 0.8f)
        val stepX = width / (dataPoints.size - 1)
        
        // Create the path for the line
        dataPoints.forEachIndexed { index, point ->
            val x = index * stepX
            val y = height - (point * height * 0.8f) - height * 0.1f
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                // Add some curve to make it smooth
                val prevX = (index - 1) * stepX
                val prevY = height - (dataPoints[index - 1] * height * 0.8f) - height * 0.1f
                val controlX1 = prevX + stepX * 0.3f
                val controlY1 = prevY
                val controlX2 = x - stepX * 0.3f
                val controlY2 = y
                
                path.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
            }
        }
        
        // Draw the line
        drawPath(
            path = path,
            color = androidx.compose.ui.graphics.Color(0xFFCDFF47), // Neon yellow/green
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}

@Composable
private fun DistractionDetectionChart(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp), // Further increased height to prevent clipping
        color = Color(0xFF22221F),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Distraction Detected",
                color = HeadingWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // "This week" text with horizontal line
            Column {
                Text(
                    text = "This week",
                    color = Color(0xFFE0E0E0), // Much whiter color
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Horizontal line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFB0B0B0)) // Much whiter color
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart with axes
            Row {
                // Chart area with Y-axis labels positioned correctly
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Y-axis labels positioned to align with grid lines
                    Column(
                        modifier = Modifier
                            .height(160.dp) // Increased height for better spacing
                            .width(35.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("60s", "45s", "30s", "15s", "0s").forEach { timeLabel ->
                            Text(
                                text = timeLabel,
                                color = Color(0xFFE0E0E0), // Much whiter color
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 10.sp,
                                modifier = Modifier.height(16.dp) // Increased height for better spacing
                            )
                        }
                    }

                    // Chart area
                    Column(
                        modifier = Modifier.padding(start = 35.dp)
                    ) {
                        // Bar chart with grid
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp) // Increased height to match Y-axis
                        ) {
                            // Grid lines and axes
                            Canvas(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))

                                // Horizontal grid lines
                                for (i in 0..4) {
                                    val y = size.height - (size.height * (i / 4f)) // Reverse to match Y-axis labels
                                    drawLine(
                                        color = Color(0xFF4A4A4A),
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = if (i == 0) null else dashEffect // Bottom line solid
                                    )
                                }

                                // Y-axis line (left)
                                drawLine(
                                    color = Color(0xFF4A4A4A),
                                    start = Offset(0f, 0f),
                                    end = Offset(0f, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            // Bars with popup
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 2.dp, end = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    val barData = listOf(12, 21, 45, 15, 30, 8, 18) // 7 days: Mon-Sun (seconds)
                                    val maxValue = barData.maxOrNull() ?: 1
                                    val maxIndex = barData.indexOf(maxValue)

                                    barData.forEachIndexed { index, seconds ->
                                        val heightPercent = (seconds / 60f) * 100f // Convert to percentage of 60s max
                                        val isHighest = index == maxIndex

                                        Box(
                                            modifier = Modifier
                                                .width(24.dp) // Slightly smaller to fit 7 bars
                                                .height((heightPercent * 1.4).dp) // Increased multiplier for better visibility
                                                .background(
                                                    color = if (isHighest) PrimaryNeon else Color.White.copy(alpha = 0.6f),
                                                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                                )
                                        )
                                    }
                                }

                                // Popup message for highest bar (Wednesday with 45 seconds)
                                val barData = listOf(12, 21, 45, 15, 30, 8, 18)
                                val maxIndex = barData.indexOf(barData.maxOrNull() ?: 0)
                                val maxValue = barData[maxIndex]

                                Box(
                                    modifier = Modifier
                                        .offset(
                                            x = (30 + maxIndex * 42).dp, // Adjusted positioning for 7 bars
                                            y = (-15).dp // Position above the bar
                                        )
                                ) {
                                    Surface(
                                        modifier = Modifier.wrapContentSize(),
                                        color = Color(0xFF2A2A2A),
                                        shape = RoundedCornerShape(6.dp),
                                        shadowElevation = 4.dp
                                    ) {
                                        Text(
                                            text = "$maxValue seconds",
                                            color = HeadingWhite,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }

                                    // Small triangle pointer
                                    Canvas(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .offset(x = 18.dp, y = 18.dp)
                                    ) {
                                        val trianglePath = Path().apply {
                                            moveTo(size.width / 2, 0f)
                                            lineTo(0f, size.height)
                                            lineTo(size.width, size.height)
                                            close()
                                        }
                                        drawPath(
                                            path = trianglePath,
                                            color = Color(0xFF2A2A2A)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // X-axis labels
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 2.dp, end = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                                Text(
                                    text = day,
                                    color = Color(0xFFE0E0E0), // Much whiter color
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 10.sp // Slightly smaller to fit 7 days
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AverageDriveDurationChart(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
        , // Increased height

        color = Color(0xFF22221F),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Statistics text on top left
            Text(
                text = "Statistics",
                color = Color(0xFFE0E0E0), // Much whiter color
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Title
            Text(
                text = "Average Drive Duration",
                color = HeadingWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Horizontal line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFB0B0B0)) // Much whiter color
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "35",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Minutes",
                    color = PrimaryNeon,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 12.dp),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                // Line chart with exact styling
                Canvas(
                    modifier = Modifier
                        .width(120.dp)
                        .height(80.dp)
                ) {
                    val points = listOf(
                        Offset(0f, size.height * 0.9f),
                        Offset(size.width * 0.15f, size.height * 0.7f),
                        Offset(size.width * 0.3f, size.height * 0.5f),
                        Offset(size.width * 0.45f, size.height * 0.8f),
                        Offset(size.width * 0.6f, size.height * 0.3f),
                        Offset(size.width * 0.75f, size.height * 0.1f),
                        Offset(size.width * 0.9f, size.height * 0.2f),
                        Offset(size.width, size.height * 0.15f)
                    )

                    // Draw connecting lines
                    val path = Path()
                    path.moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        path.lineTo(points[i].x, points[i].y)
                    }

                    drawPath(
                        path = path,
                        color = PrimaryNeon,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )

                    // Draw points
                    points.forEach { point ->
                        drawCircle(
                            color = PrimaryNeon,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Up arrow indicator
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "↗",
                    color = PrimaryNeon,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Trending up",
                    color = Color(0xFF9E9E9E),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun AverageTimeDistractedChart(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp), // Further increased height for better visibility
        color = Color(0xFF22221F),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Average Time Distracted",
                color = HeadingWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Duration and subtitle row - swapped positions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last 30 Days",
                    color = Color(0xFFE0E0E0), // Much whiter color
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp
                )

                Text(
                    text = "20m 35sec",
                    color = Color(0xFF7C5FE8), // Brighter purple color
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Horizontal line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFB0B0B0)) // Much whiter color
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Chart with Y-axis and improved design
            Row {
                // Y-axis labels in minutes
                Column(
                    modifier = Modifier
                        .height(160.dp) // Increased height to fill more space
                        .width(35.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("30m", "25m", "20m", "15m", "10m", "5m", "0m").forEach { timeLabel ->
                        Text(
                            text = timeLabel,
                            color = Color(0xFFE0E0E0), // Much whiter color
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            modifier = Modifier.height(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Area chart with only horizontal grids - fills available height
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp) // Increased to fill more of the card
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))

                        // Draw only horizontal grid lines
                        for (i in 0..6) {
                            val y = size.height - (size.height * (i / 6f))
                            drawLine(
                                color = Color(0xFF4A4A4A),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (i == 0) null else dashEffect
                            )
                        }

                        // Y-axis line
                        drawLine(
                            color = Color(0xFF4A4A4A),
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Natural trend data points (gradual changes, more realistic)
                        val points = listOf(
                            Offset(0f, size.height * 0.7f),                    // 9m - Monday
                            Offset(size.width * 0.14f, size.height * 0.65f),  // 10.5m - Tuesday (slight increase)
                            Offset(size.width * 0.28f, size.height * 0.55f),  // 13.5m - Wednesday (midweek peak)
                            Offset(size.width * 0.42f, size.height * 0.6f),   // 12m - Thursday (slight decrease)
                            Offset(size.width * 0.56f, size.height * 0.5f),   // 15m - Friday (end of week increase)
                            Offset(size.width * 0.7f, size.height * 0.35f),   // 19.5m - Saturday (weekend spike)
                            Offset(size.width * 0.84f, size.height * 0.4f),   // 18m - Sunday (slight weekend decrease)
                            Offset(size.width, size.height * 0.75f)           // 7.5m - Next Monday (back to low)
                        )

                        // Create smooth line path using quadratic curves first
                        val linePath = Path()
                        linePath.moveTo(points[0].x, points[0].y)

                        for (i in 1 until points.size) {
                            val prevPoint = points[i - 1]
                            val currentPoint = points[i]

                            // Create smooth curve between points with better control points
                            val controlX = (prevPoint.x + currentPoint.x) / 2
                            val controlY = (prevPoint.y + currentPoint.y) / 2

                            linePath.quadraticBezierTo(
                                controlX, controlY, // Use average Y for smoother curves
                                currentPoint.x, currentPoint.y
                            )
                        }

                        // Create area path that matches the smooth line exactly
                        val areaPath = Path()
                        areaPath.moveTo(0f, size.height) // Start from bottom left
                        areaPath.lineTo(points[0].x, points[0].y) // Go to first point

                        // Follow the exact same curve as the line
                        for (i in 1 until points.size) {
                            val prevPoint = points[i - 1]
                            val currentPoint = points[i]

                            val controlX = (prevPoint.x + currentPoint.x) / 2
                            val controlY = (prevPoint.y + currentPoint.y) / 2

                            areaPath.quadraticBezierTo(
                                controlX, controlY,
                                currentPoint.x, currentPoint.y
                            )
                        }

                        // Close the area by going to bottom right and back to start
                        areaPath.lineTo(size.width, size.height)
                        areaPath.lineTo(0f, size.height)
                        areaPath.close()

                        // Draw area first (behind the line)
                        drawPath(
                            path = areaPath,
                            color = PrimaryNeon.copy(alpha = 0.2f)
                        )

                        // Draw the smooth line on top
                        drawPath(
                            path = linePath,
                            color = PrimaryNeon,
                            style = Stroke(
                                width = 2.5.dp.toPx(), // Slightly thicker for better visibility
                                cap = StrokeCap.Round
                            )
                        )

                        // Draw average dashed target line (at ~15 minutes)
                        val avgY = size.height * 0.5f // 15 minutes mark
                        drawLine(
                            color = Color(0xFF7C5FE8), // Brighter purple color
                            start = Offset(0f, avgY),
                            end = Offset(size.width, avgY),
                            strokeWidth = 2.5.dp.toPx(), // Slightly thicker for better visibility
                            pathEffect = dashEffect
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Day labels aligned with chart
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(35.dp)) // Match Y-axis width
                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                        Text(
                            text = day,
                            color = Color(0xFFE0E0E0), // Much whiter color
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusLevelChart(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp), // Increased height
        color = Color(0xFF22221F),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Focus Level",
                color = HeadingWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Last month",
                color = Color(0xFFE0E0E0), // Much whiter color
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Horizontal line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFB0B0B0)) // Much whiter color
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Half-circumference donut chart centered - HUGE WIDTH
            Box(
                modifier = Modifier
                    .fillMaxWidth() // Fill the parent width first
                    .height(140.dp), // Control height here
                contentAlignment = Alignment.Center // This will center the 220dp content
            ) {
                Box(
                    modifier = Modifier
                        .width(220.dp)   // Control width here
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(220.dp)
                            .height(140.dp)
                    ) {
                        val strokeWidth = 16.dp.toPx()
                        val width = size.width
                        val height = size.height
                        val radius = width / 2 - strokeWidth / 2
                        val centerX = width / 2
                        val centerY = height

                        // Background arc
                        drawArc(
                            color = Color(0xFF4A4A4A),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth),
                            topLeft = Offset(centerX - radius, centerY - radius),
                            size = Size(radius * 2, radius * 2)
                        )

                        // Progress arc
                        val sweepAngle = 135f
                        drawArc(
                            color = PrimaryNeon,
                            startAngle = 180f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            topLeft = Offset(centerX - radius, centerY - radius),
                            size = Size(radius * 2, radius * 2)
                        )

                        // Dot indicator
                        val endAngle = 180f + sweepAngle
                        val endRad = Math.toRadians(endAngle.toDouble()).toFloat()
                        val dotX = centerX + radius * cos(endRad)
                        val dotY = centerY + radius * sin(endRad)

                        drawCircle(
                            color = Color.White,
                            radius = 7.dp.toPx(),
                            center = Offset(dotX, dotY)
                        )
                    }

                    // Text in the center
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(y = 26.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "75%",
                                color = HeadingWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp // smaller text
                            )

                        }
                        Text(
                            text = "Focused",
                            color = HeadingWhite,
                            fontSize = 12.sp
                        )
                    }
                }
            } // Close the inner Box
        } // Close the outer Box
    }
}

@Composable
private fun LearnMoreSection() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Text(
            text = "How is my Focus Score calculated?",
            color = HeadingWhite,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "Learn more",
            color = Color(0xFF4A90E2),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable {
                // Handle learn more click
            }
        )
    }
}
