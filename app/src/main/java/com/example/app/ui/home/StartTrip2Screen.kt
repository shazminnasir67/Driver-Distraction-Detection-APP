package com.example.app.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.alpha
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.PrimaryNeon

data class PreconditionStatus(
    val title: String,
    val isEnabled: Boolean,
    val description: String = "",
    val expandedText: String = ""
)

@Composable
fun StartTrip2Screen(
    onBackClick: () -> Unit = {},
    onStartTripClick: () -> Unit = {}
) {
    val context = LocalContext.current
    
    // Track permission state reactively
    var hasLocationPermission by remember { 
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    // Track if we've requested permissions (to avoid repeated requests)
    var hasRequestedPermissions by remember { mutableStateOf(false) }
    
    // Location permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Update permission state when result comes back
        hasLocationPermission = permissions.values.any { it }
        println("Permission result: $permissions")
        println("Has location permission: $hasLocationPermission")
    }
    
    // System status checks
    val preconditions by remember {
        derivedStateOf {
            listOf(
                PreconditionStatus(
                    title = "Internet Connection",
                    isEnabled = isInternetConnected(context),
                    expandedText = "A stable internet connection is required to sync your trip data and receive real-time updates."
                ),
                PreconditionStatus(
                    title = "GPS Signal",
                    isEnabled = isGPSProviderEnabled(context) && hasLocationPermission,
                    expandedText = if (!isGPSProviderEnabled(context)) {
                        "Please turn on your GPS/Location services in device settings."
                    } else if (!hasLocationPermission) {
                        if (hasRequestedPermissions) {
                            "Location permission was denied. Please grant permission in app settings or tap here to try again."
                        } else {
                            "Location permission is required. Tap to grant permission."
                        }
                    } else {
                        "GPS is ready for location tracking."
                    }
                ),
                PreconditionStatus(
                    title = "Battery Level",
                    isEnabled = getBatteryLevel(context) >= 40,
//                    description = "${getBatteryLevel(context)}%",
                    expandedText = "Maintain at least 40% battery level to ensure continuous monitoring throughout your trip."
                ),
                PreconditionStatus(
                    title = "Lighting Conditions",
                    isEnabled = true, // Leave for now as requested
                    expandedText = "Adequate lighting is required for facial recognition and monitoring during your trip."
                )
            )
        }
    }
    
    // Request location permissions on first launch
    LaunchedEffect(Unit) {
        // Small delay to ensure UI is ready
        delay(500)
        
        println("LaunchedEffect triggered")
        println("hasLocationPermission: $hasLocationPermission")
        println("hasRequestedPermissions: $hasRequestedPermissions")
        
        // Request permissions if not granted and haven't asked yet
        if (!hasLocationPermission && !hasRequestedPermissions) {
            println("Requesting location permissions...")
            hasRequestedPermissions = true
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            println("Skipping permission request - already have permission or already asked")
        }
    }
    
    val allPreconditionsMet = preconditions.all { it.isEnabled }
    val haptic = LocalHapticFeedback.current
    
    // Premium gradient background with depth
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A0A0A),
            Color(0xFF1A1A1A),
            Color(0xFF0F0F0F)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp),
            contentPadding = PaddingValues(top = 8.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back button
                    Surface(
                        modifier = Modifier
                            .size(60.dp)
                            .clickable { 
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBackClick() 
                            },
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
                        text = "Checklist",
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
                Spacer(modifier = Modifier.height(24.dp))
            }
        
            // Premium Floating Status Card
            item {
                PremiumStatusCard(
                    allPreconditionsMet = allPreconditionsMet,
                    onStartTripClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartTripClick()
                    }
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        
            // Premium Preconditions Header
            item {
                PremiumSectionHeader(
                    title = "System Status",
                    subtitle = "Real-time monitoring ensures optimal trip experience"
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
            
            // Premium Precondition Items with staggered animation
            items(preconditions.size) { index ->
                val precondition = preconditions[index]
                PremiumPreconditionCard(
                    title = precondition.title,
                    isEnabled = precondition.isEnabled,
                    description = precondition.description,
                    expandedText = precondition.expandedText,
                    index = index,
                    onExpandToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onItemClick = {
                        // Handle GPS permission request when GPS item is tapped
                        if (precondition.title == "GPS Signal" && !precondition.isEnabled && !hasLocationPermission) {
                            hasRequestedPermissions = true
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp)
                )
            }
         
            // Premium Warning Card
            item {
                Spacer(modifier = Modifier.height(8.dp))
                PremiumWarningCard()
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun PreconditionItem(
    title: String,
    isEnabled: Boolean,
    description: String = "",
    expandedText: String = "",
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF2A2A28),
        shape = RoundedCornerShape(if (isExpanded) 12.dp else 50.dp) // Less rounded when expanded
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status icon using custom drawables
                val iconPainter = if (isEnabled) {
                    painterResource(id = R.drawable.check_one)
                } else {
                    painterResource(id = R.drawable.cross_circle_outline)
                }
                
                Image(
                    painter = iconPainter,
                    contentDescription = if (isEnabled) "Enabled" else "Disabled",
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    if (description.isNotEmpty()) {
                        Text(
                            text = description,
                            color = Color(0xFFB0B0B0),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp
                        )
                    }
                }
                
                // See more button for failed items
                if (!isEnabled && expandedText.isNotEmpty()) {
                    Text(
                        text = if (isExpanded) "see less" else "see more",
                        color = Color(0xFF4A90E2),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { isExpanded = !isExpanded }
                    )
                }
            }
            
            // Expanded content
            if (isExpanded && !isEnabled && expandedText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = expandedText,
                    color = Color(0xFFB0B0B0),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(start = 40.dp) // Align with main content
                )
            }
        }
    }
}

// Helper functions for system checks
private fun isInternetConnected(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || 
           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
}

private fun isGPSProviderEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
}

private fun hasLocationPermissions(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
           ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
}

private fun getBatteryLevel(context: Context): Int {
    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
}

// ========== PREMIUM 2025 UI COMPONENTS ==========


@Composable
private fun PremiumStatusCard(
    allPreconditionsMet: Boolean,
    onStartTripClick: () -> Unit
) {
    val animatedScale by animateFloatAsState(
        targetValue = if (allPreconditionsMet) 1.0f else 0.98f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    
    val cardGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF2A2A2A),
            Color(0xFF1A1A1A),
            Color(0xFF0F0F0F)
        )
    )
    
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .scale(animatedScale)
//            .shadow(
//                elevation = 24.dp,
//                spotColor = if (allPreconditionsMet) PrimaryNeon else Color.Transparent,
//                ambientColor = if (allPreconditionsMet) PrimaryNeon else Color.Transparent,
//                shape = RoundedCornerShape(28.dp)
//            )
            .clip(RoundedCornerShape(28.dp))
            .background(cardGradient)
            .then(
                Modifier.border(
                    2.dp,
                    Color(0xFF666666),
                    RoundedCornerShape(28.dp)
                )

            )
            .padding(24.dp)
    ) {
         Column(
             horizontalAlignment = Alignment.CenterHorizontally
         ) {
            
            Text(
                text = if (allPreconditionsMet) "Ready for Takeoff" else "System Check Required",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (allPreconditionsMet) 
                    "All systems are optimal for your journey" 
                else 
                    "Please resolve the issues below to continue",
                color = Color(0xFFB0B0B0),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(54.dp))
            
            // Premium CTA Button
            Surface(
                color = if (allPreconditionsMet) PrimaryNeon else Color(0xFF444444),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .shadow(
                        elevation = if (allPreconditionsMet) 16.dp else 0.dp,
                        spotColor = PrimaryNeon,
                        shape = RoundedCornerShape(50.dp)
                    )
                    .clickable(enabled = allPreconditionsMet) { 
                        if (allPreconditionsMet) onStartTripClick() 
                    }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    )

                    {
                        Text(
                            text = if (allPreconditionsMet) "Begin Journey" else "System Check Pending",
                            color = if (allPreconditionsMet) Color.Black else Color(0xFF888888),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (allPreconditionsMet) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "→",
                                color = Color.Black,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumSectionHeader(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = Color(0xFF888888),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun PremiumPreconditionCard(
    title: String,
    isEnabled: Boolean,
    description: String,
    expandedText: String,
    index: Int,
    onExpandToggle: () -> Unit,
    onItemClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    
    // Card entrance animation (simplified)
    val animatedAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = index * 100,
            easing = FastOutSlowInEasing
        ), label = "alpha"
    )
    
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(animatedAlpha)
            .clickable { onItemClick() }
//            .shadow(
//                elevation = if (isExpanded) 12.dp else 6.dp,
//                spotColor = if (isEnabled) PrimaryNeon.copy(0.3f) else Color.Transparent,
//                shape = RoundedCornerShape(if (isExpanded) 20.dp else 28.dp)
//            )
            .border(
                width = 1.dp,
                color = if (isEnabled) PrimaryNeon.copy(alpha = 0.4f) else Color(0xFF666666),
                shape = RoundedCornerShape(if (isExpanded) 20.dp else 28.dp)
            ),
        color = Color(0xFF1A1A1A),
        shape = RoundedCornerShape(if (isExpanded) 20.dp else 28.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Premium Status Indicator using custom drawables
                val statusIconPainter = if (isEnabled) {
                    painterResource(id = R.drawable.check_one)
                } else {
                    painterResource(id = R.drawable.cross_circle_outline)
                }
                
//                Image(
//                    painter = statusIconPainter,
//                    contentDescription = if (isEnabled) "Enabled" else "Disabled",
//                    modifier = Modifier.size(32.dp)
//                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (description.isNotEmpty()) {
                        Text(
                            text = description,
                            color = if (isEnabled) PrimaryNeon else Color(0xFFFF5252),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Smart Expand Button
                if (!isEnabled && expandedText.isNotEmpty()) {
                    Surface(
                        color = Color(0xFF2A2A2A),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable { 
                            isExpanded = !isExpanded
                            onExpandToggle()
                        }
                    ) {
                        Text(
                            text = if (isExpanded) "Less" else "Help",
                            color = Color(0xFF4A90E2),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            
            // Smooth Expansion Animation
            AnimatedVisibility(
                visible = isExpanded && !isEnabled && expandedText.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A0A0A))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = expandedText,
                            color = Color(0xFFCCCCCC),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumWarningCard() {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF2A1810),
                        Color(0xFF1A1008),
                        Color(0xFF2A1810)
                    )
                )
            )
            .border(
                1.dp,
                Color(0x40FFB800),
                RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top
        ) {

            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = "Critical Notice",
                    color = Color(0xFFFFB800),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Maintain all systems during your journey. Disabling any component will terminate trip monitoring and data collection.",
                    color = Color(0xFFE0E0E0),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
