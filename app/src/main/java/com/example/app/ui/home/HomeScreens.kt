package com.example.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.InstructionGray
import com.example.app.ui.theme.PrimaryNeon
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import com.example.app.ui.profile.ProfileScreen
import com.example.app.ui.profile.PersonalInfoScreen
import com.example.app.ui.profile.SettingsScreen
import com.example.app.ui.profile.HelpCenterScreen
import com.example.app.ui.profile.PrivacyPolicyScreen
import com.example.app.ui.trip.TripLocationScreen
import com.example.app.ui.trip.TripConfirmationScreen
import com.example.app.ui.trip.TripArrivingScreen
import com.example.app.ui.trip.RoutingService
import org.osmdroid.util.GeoPoint
import kotlinx.coroutines.launch

@Composable
fun HomeRoot() {
    val selected = remember { mutableStateOf(BottomTab.HOME) }
    val currentScreen = remember { mutableStateOf("home") }
    val showLogoutDialog = remember { mutableStateOf(false) }
    val showStartTripScreen = remember { mutableStateOf(false) }
    val showStartTrip2Screen = remember { mutableStateOf(false) }
    val showTripLocationScreen = remember { mutableStateOf(false) }
    val showTripConfirmationScreen = remember { mutableStateOf(false) }
    val showTripArrivingScreen = remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val routingService = remember { RoutingService() }
    
    // Trip data
    val tripSourceLocation = remember { mutableStateOf("") }
    val tripDestinationLocation = remember { mutableStateOf("") }
    val tripVehicleType = remember { mutableStateOf(com.example.app.ui.trip.VehicleType.CAR) }
    
    // Location data for arriving screen
    val tripSourceGeoPoint = remember { mutableStateOf<GeoPoint?>(null) }
    val tripDestinationGeoPoint = remember { mutableStateOf<GeoPoint?>(null) }
    val currentLocation = remember { mutableStateOf<GeoPoint?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        when (currentScreen.value) {
            "home" -> {
                when (selected.value) {
                    BottomTab.HOME -> {
                        if (showTripArrivingScreen.value) {
                            TripArrivingScreen(
                                sourceLocation = tripSourceLocation.value,
                                destinationLocation = tripDestinationLocation.value,
                                currentLocation = currentLocation.value,
                                destinationGeoPoint = tripDestinationGeoPoint.value,
                                onBackClick = {
                                    showTripArrivingScreen.value = false
                                    showTripConfirmationScreen.value = true
                                },
                                onEndTrip = {
                                    showTripArrivingScreen.value = false
                                    // Navigate back to home
                                }
                            )
                        } else if (showTripConfirmationScreen.value) {
                            TripConfirmationScreen(
                                sourceLocation = tripSourceLocation.value,
                                destinationLocation = tripDestinationLocation.value,
                                vehicleType = tripVehicleType.value,
                                onBackClick = {
                                    showTripConfirmationScreen.value = false
                                    showTripLocationScreen.value = true
                                },
                                onEditTripClick = {
                                    showTripConfirmationScreen.value = false
                                    showTripLocationScreen.value = true
                                },
                                onConfirmTripClick = {
                                    // Start actual trip monitoring and resolve coordinates
                                    scope.launch {
                                        try {
                                            // Get coordinates for both locations
                                            val sourceResults = routingService.searchLocationInPakistan(tripSourceLocation.value)
                                            val destResults = routingService.searchLocationInPakistan(tripDestinationLocation.value)
                                            
                                            if (sourceResults.isNotEmpty()) {
                                                tripSourceGeoPoint.value = GeoPoint(sourceResults[0].latitude, sourceResults[0].longitude)
                                                // Use source as current location for demo (in real app, use GPS)
                                                currentLocation.value = GeoPoint(sourceResults[0].latitude, sourceResults[0].longitude)
                                            }
                                            
                                            if (destResults.isNotEmpty()) {
                                                tripDestinationGeoPoint.value = GeoPoint(destResults[0].latitude, destResults[0].longitude)
                                            }
                                        } catch (e: Exception) {
                                            // Handle error - could show toast or fallback
                                            println("Error resolving coordinates: ${e.message}")
                                        }
                                    }
                                    
                                    showTripConfirmationScreen.value = false
                                    showTripArrivingScreen.value = true
                                }
                            )
                        } else if (showTripLocationScreen.value) {
                            TripLocationScreen(
                                initialSourceLocation = tripSourceLocation.value,
                                initialDestinationLocation = tripDestinationLocation.value,
                                initialVehicleType = tripVehicleType.value,
                                onBackClick = {
                                    showTripLocationScreen.value = false
                                    showStartTrip2Screen.value = true
                                },
                                onStartTripClick = { source, destination, vehicle ->
                                    // Update the trip data
                                    tripSourceLocation.value = source
                                    tripDestinationLocation.value = destination
                                    tripVehicleType.value = vehicle
                                    
                                    showTripLocationScreen.value = false
                                    showTripConfirmationScreen.value = true
                                }
                            )
                        } else if (showStartTrip2Screen.value) {
                            StartTrip2Screen(
                                onBackClick = { 
                                    showStartTrip2Screen.value = false
                                    showStartTripScreen.value = true
                                },
                                onStartTripClick = { 
                                    showStartTrip2Screen.value = false
                                    showTripLocationScreen.value = true
                                }
                            )
                        } else if (showStartTripScreen.value) {
                            StartTrip1Screen(
                                onBackClick = { showStartTripScreen.value = false },
                                onStartTripClick = { 
                                    showStartTripScreen.value = false
                                    showStartTrip2Screen.value = true
                                }
                            )
                        } else {
                            HomeScreen(
                                onStartTripClick = { showStartTripScreen.value = true }
                            )
                        }
                    }
                    BottomTab.INSIGHTS -> {
                        InsightsScreen()
                    }
                    BottomTab.TRIPS -> {
                        TripsScreen()
                    }
                    BottomTab.PROFILE -> {
                        ProfileScreen(
                            onBackClick = { /* Already in home */ },
                            onSettingsClick = { currentScreen.value = "settings" },
                            onPersonalInfoClick = { currentScreen.value = "personal_info" },
                            onPasswordManagerClick = { /* Handle password manager */ },
                            onHelpClick = { currentScreen.value = "help_center" },
                            onPrivacyPolicyClick = { currentScreen.value = "privacy_policy" },
                            onLogoutClick = { /* Handle logout */ },
                            onShowLogoutDialog = { showLogoutDialog.value = true }
                        )
                    }
                }
            }
            "personal_info" -> {
                PersonalInfoScreen(
                    onBackClick = { currentScreen.value = "home" },
                    onUpdateProfile = { currentScreen.value = "home" }
                )
            }
            "settings" -> {
                SettingsScreen(
                    onBackClick = { currentScreen.value = "home" },
                    onCustomAlertsClick = { /* Handle custom alerts */ },
                    onAlertsHistoryClick = { /* Handle alerts history */ }
                )
            }
            "help_center" -> {
                HelpCenterScreen(
                    onBackClick = { currentScreen.value = "home" }
                )
            }
            "privacy_policy" -> {
                PrivacyPolicyScreen(
                    onBackClick = { currentScreen.value = "home" }
                )
            }
        }

        // Shadow overlay behind navigation bar
        if (currentScreen.value == "home" && !showLogoutDialog.value && !showStartTripScreen.value && !showStartTrip2Screen.value && !showTripLocationScreen.value && !showTripConfirmationScreen.value && !showTripArrivingScreen.value) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.6f)
                            )
                        )
                    )
            )
        }
        
        // Only show bottom navigation on home screen and when not showing logout dialog or start trip screen
        if (currentScreen.value == "home" && !showLogoutDialog.value && !showStartTripScreen.value && !showStartTrip2Screen.value && !showTripLocationScreen.value && !showTripConfirmationScreen.value && !showTripArrivingScreen.value) {
            BottomBar(
                selected = selected.value,
                onSelect = { tab ->
                    selected.value = tab 
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 32.dp, vertical = 16.dp)
            )
        }
        
        // Logout Dialog - rendered at top level to overlay everything including navigation
        if (showLogoutDialog.value) {
            LogoutDialog(
                onDismiss = { showLogoutDialog.value = false },
                onConfirm = {
                    showLogoutDialog.value = false
                    // Handle logout logic here
                }
            )
        }
    }
}

private enum class BottomTab { HOME, INSIGHTS, TRIPS, PROFILE }

@Composable
private fun BottomBarIcon(
    activeRes: Int,
    inactiveRes: Int,
    tab: BottomTab,
    selected: BottomTab,
    onSelect: (BottomTab) -> Unit
) {
    val isSelected = selected == tab
    Box(
        modifier = Modifier
            .size(56.dp) // Same size as home icon
            .clip(CircleShape) // Always circle shape
            .background(if (isSelected) PrimaryNeon else Color.Transparent)
            .clickable { onSelect(tab) }
    ) {
        val resId = if (isSelected) activeRes else inactiveRes
        val painter = kotlin.runCatching { painterResource(id = resId) }.getOrNull()
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = tab.name,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(26.dp) // Same size as home icon
            )
        }
    }
}

@Composable
private fun BottomBar(
    selected: BottomTab,
    onSelect: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(320.dp) // Fixed width instead of full width
            .wrapContentHeight()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(62.dp),
                ambientColor = Color.Black.copy(alpha = 0.3f),
                spotColor = Color.Black.copy(alpha = 0.3f)
            ),
        color = Color( 0xFF2E2E2D), // Darker background
        shape = RoundedCornerShape(62.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween, // Even spacing instead of space between
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home icon (special styling)
            Box(modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (selected == BottomTab.HOME) PrimaryNeon else Color.Transparent)
                .clickable { onSelect(BottomTab.HOME) }
            ) {
                val homeId = if (selected == BottomTab.HOME) R.drawable.home_black else R.drawable.home_grey
                val homePainter = kotlin.runCatching { painterResource(id = homeId) }.getOrNull()
                if (homePainter != null) {
                    Image(
                        painter = homePainter,
                        contentDescription = "Home",
                        modifier = Modifier.align(Alignment.Center).size(26.dp)
                    )
                }
            }

            BottomBarIcon(R.drawable.insights_black, R.drawable.insights_grey, BottomTab.INSIGHTS, selected, onSelect)
            BottomBarIcon(R.drawable.trips_black, R.drawable.trips_grey, BottomTab.TRIPS, selected, onSelect)
            BottomBarIcon(R.drawable.user_black, R.drawable.user_grey, BottomTab.PROFILE, selected, onSelect)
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
@Composable
private fun HomeScreen(
    onStartTripClick: () -> Unit = {}
) {
    Log.d("HomeRoot","HomeScreen compose start")

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp) // Add padding for bottom navigation
        ) {
            item {

        // Top header with neon gradient/solid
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
                        endY = 400f          // Where the gradient finishes (adjust this)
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
                    val profilePainter = kotlin.runCatching { painterResource(id = R.drawable.profile) }.getOrNull()
                    if (profilePainter != null) {
                        Image(
                            painter = profilePainter,
                            contentDescription = "Profile",
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(PrimaryNeon.copy(alpha = 0.2f))
                        ) {
                            // Fallback profile icon
                            Text(
                                text = "👤",
                                modifier = Modifier.align(Alignment.Center),
                                fontSize = 24.sp
                            )
                        }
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

                    // Notification icon with clickable round button
                    Box(
                        modifier = Modifier
                            .size(58.dp) // Enlarged from 44dp
                            .clip(CircleShape)
                            .background(Color(0xFF1F1F1F))
                            .clickable { /* Handle notification click */ }
                            .padding(10.dp) // Increased padding
                    ) {
                        val bellPainter = kotlin.runCatching { painterResource(id = R.drawable.notification) }.getOrNull()
                        if (bellPainter != null) {
                            Image(
                                painter = bellPainter,
                                contentDescription = "Notifications",
                                modifier = Modifier
                                    .size(22.dp) // Enlarged from 28dp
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
            item {
                // Current Trip Status card
                Box(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
//                        .background(Color(0xFF373732))
                        .background(cardGradient)
                        .border(
                            width = 1.dp,
                            color = Color(0xFF4A4A4A),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Current Trip\nStatus",
                                color = HeadingWhite,
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = Color(0xFF3A3A3A),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Not Started",
                                    color = InstructionGray,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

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
                    }
                }
            }

            // Bento Cards Layout - Trendy Metrics
            item {
                Spacer(modifier = Modifier.height(5.dp))
                BentoMetricsLayout()
                Spacer(modifier = Modifier.height(20.dp))
            }
            

        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = HeadingWhite)
    }
}



@Composable
private fun LogoutDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color.Black.copy(alpha = 0.3f),
                    spotColor = Color.Black.copy(alpha = 0.3f)
                ),
            color = Color(0xFF2E2E2D),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Logout",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "are you sure you want to log out?",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cancel Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onDismiss() },
                        color = Color(0xFF4A4A4A),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            color = HeadingWhite,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    // Confirm Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onConfirm() },
                        color = PrimaryNeon,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Yes, Logout",
                            color = Color.Black,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ========== BENTO CARDS LAYOUT ==========

@Composable
private fun BentoMetricsLayout() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(280.dp), // Fixed height for the entire bento layout
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left column - 1 full-height card (Total Trips - Purple theme)
        BentoCard(
            title = "Total Trips",
            value = "127",
            subtitle = "This month: +23",
            backgroundColor = Color(0xFFD1D7FF), // Purple
            textColor = Color.Black,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        
        // Right column - 2 stacked cards
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top card - Total Distance (White theme)
            BentoCard(
                title = "Total Distance",
                value = "2,847",
                subtitle = "km driven",
                backgroundColor = Color(0xFFF8FAFC), // Light grey/white
                textColor = Color(0xFF1E293B), // Dark text
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            
            // Bottom card - Focus Events (Grey theme)
            BentoCard(
                title = "Focus Events",
                value = "89",
                subtitle = "improvements",
                backgroundColor = Color(0xFF374151), // Dark grey
                textColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun BentoCard(
    title: String,
    value: String,
    subtitle: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp)),
        color = backgroundColor,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Title
                Text(
                    text = title,
                    color = textColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                
                // Main content area
                Column {
                    // Large value
                    Text(
                        text = value,
                        color = textColor,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Subtitle
                    Text(
                        text = subtitle,
                        color = textColor.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp
                    )
                }
            }
            
            // Minimal decorative element (top right)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.1f))
            )
        }
    }
}




