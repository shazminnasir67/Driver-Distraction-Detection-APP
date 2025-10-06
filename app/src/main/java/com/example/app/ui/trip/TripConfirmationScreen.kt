package com.example.app.ui.trip

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.PrimaryNeon
import com.example.app.ui.theme.DisabledGray
import com.example.app.ui.theme.InstructionGray
import org.osmdroid.util.GeoPoint
import kotlinx.coroutines.launch

@Composable
fun TripConfirmationScreen(
    sourceLocation: String,
    destinationLocation: String,
    vehicleType: VehicleType,
    onBackClick: () -> Unit = {},
    onEditTripClick: () -> Unit = {},
    onConfirmTripClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val routingService = remember { RoutingService() }
    
    var mapViewInstance by remember { mutableStateOf<org.osmdroid.views.MapView?>(null) }
    var estimatedTime by remember { mutableStateOf("Calculating...") }
    var sourceGeoPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var destinationGeoPoint by remember { mutableStateOf<GeoPoint?>(null) }
    
    // Calculate route and estimated time only if both locations are provided
    LaunchedEffect(sourceLocation, destinationLocation) {
        if (sourceLocation.isNotBlank() && destinationLocation.isNotBlank()) {
            scope.launch {
                try {
                    // Search for source location
                    val sourceResults = routingService.searchLocation(sourceLocation)
                    if (sourceResults.isNotEmpty()) {
                        sourceGeoPoint = GeoPoint(sourceResults[0].latitude, sourceResults[0].longitude)
                        println("DEBUG CONFIRMATION: Source found: ${sourceResults[0].displayName}")
                    }
                    
                    // Search for destination location
                    val destResults = routingService.searchLocation(destinationLocation)
                    if (destResults.isNotEmpty()) {
                        destinationGeoPoint = GeoPoint(destResults[0].latitude, destResults[0].longitude)
                        println("DEBUG CONFIRMATION: Destination found: ${destResults[0].displayName}")
                    }
                    
                    println("DEBUG CONFIRMATION: Route calculation - Source: $sourceGeoPoint, Dest: $destinationGeoPoint")
                    
                    // Calculate route if both locations found
                    if (sourceGeoPoint != null && destinationGeoPoint != null) {
                        val sourcePoint = sourceGeoPoint!!
                        val destPoint = destinationGeoPoint!!
                        val route = routingService.getRoute(sourcePoint, destPoint)
                        estimatedTime = route?.let { 
                            "${(it.duration).toInt()} min" 
                        } ?: "N/A"
                    } else {
                        estimatedTime = "N/A"
                    }
                } catch (e: Exception) {
                    estimatedTime = "N/A"
                }
            }
        } else {
            estimatedTime = "N/A"
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header with back button and menu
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
                    Box(contentAlignment = Alignment.Center) {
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
                    text = "Trip",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                // Menu button
                Surface(
                    modifier = Modifier.size(60.dp),
                    color = Color(0xFF3A3A3A),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.menu_icon),
                            contentDescription = "Menu",
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(HeadingWhite)
                        )
                    }
                }
            }
            
            // "Have a Safe Journey!" text
            Text(
                text = "Have a Safe Journey!",
                color = HeadingWhite,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            
            // Map with route
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.4f)
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF2A2A2A))
            ) {
                // Determine map center and zoom
                val mapCenter = sourceGeoPoint ?: GeoPoint(33.6844, 73.0479)
                val mapZoom = if (sourceGeoPoint != null && destinationGeoPoint != null) 12.0 else 13.0
                
                OsmMapView(
                    modifier = Modifier.fillMaxSize(),
                    initialLocation = mapCenter,
                    initialZoom = mapZoom,
                    showMyLocation = false,
                    sourceLocation = sourceGeoPoint,
                    destinationLocation = destinationGeoPoint,
                    showRoute = sourceGeoPoint != null && destinationGeoPoint != null,
                    onMapReady = { mapView ->
                        mapViewInstance = mapView
                        // Fit map to show both markers if they exist
                        if (sourceGeoPoint != null && destinationGeoPoint != null) {
                            val sourcePoint = sourceGeoPoint!!
                            val destPoint = destinationGeoPoint!!
                            val boundingBox = org.osmdroid.util.BoundingBox(
                                maxOf(sourcePoint.latitude, destPoint.latitude) + 0.01,
                                maxOf(sourcePoint.longitude, destPoint.longitude) + 0.01,
                                minOf(sourcePoint.latitude, destPoint.latitude) - 0.01,
                                minOf(sourcePoint.longitude, destPoint.longitude) - 0.01
                            )
                            mapView.zoomToBoundingBox(boundingBox, true, 100)
                        }
                    }
                )
                
                // Time indicator overlay
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    color = Color(0xCC1A1A1A),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = estimatedTime,
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Trip Summary Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f)
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "Trip Summary Card",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Pickup and Destination
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp)),
                    color = Color(0xFF2A2A2A)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        // Pickup
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .border(2.dp, HeadingWhite, CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(40.dp)
                                        .background(Color(0xFF4A4A4A))
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Column {
                                Text(
                                    text = if (sourceLocation.isNotBlank()) sourceLocation else "Pickup location",
                                    color = HeadingWhite,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Pick up",
                                    color = InstructionGray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        
                        // Destination
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(PrimaryNeon, CircleShape)
                            )
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Column {
                                Text(
                                    text = if (destinationLocation.isNotBlank()) destinationLocation else "Destination location",
                                    color = HeadingWhite,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Destination",
                                    color = InstructionGray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Divider(color = Color(0xFF4A4A4A), thickness = 1.dp)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Vehicle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Vehicle",
                                color = InstructionGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = vehicleType.name.lowercase().replaceFirstChar { it.uppercase() },
                                color = HeadingWhite,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Estimated Time
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Estimated Time",
                                color = InstructionGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = estimatedTime,
                                color = HeadingWhite,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Edit Trip Button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEditTripClick()
                        },
                    color = Color(0xFF4A4A4A),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "Edit Trip",
                            color = HeadingWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Confirm Trip Button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirmTripClick()
                        },
                    color = PrimaryNeon,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "Confirm Trip",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

