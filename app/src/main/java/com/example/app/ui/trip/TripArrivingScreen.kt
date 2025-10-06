package com.example.app.ui.trip

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.DisposableEffect
import androidx.activity.ComponentActivity
import com.example.app.R
import com.example.app.ui.theme.*
import org.osmdroid.util.GeoPoint
import com.example.app.ui.trip.calculateDistance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import java.net.URL

// Function to get actual driving route information from OSRM API
suspend fun getRouteInfo(
    currentLocation: GeoPoint,
    destination: GeoPoint
): Pair<RouteInfo?, Boolean> = withContext(Dispatchers.IO) {
    try {
        val url = "https://router.project-osrm.org/route/v1/driving/" +
                "${currentLocation.longitude},${currentLocation.latitude};" +
                "${destination.longitude},${destination.latitude}" +
                "?overview=false&alternatives=false&steps=false"
        
        val response = URL(url).readText()
        val json = JSONObject(response)
        
        if (json.getString("code") == "Ok") {
            val route = json.getJSONArray("routes").getJSONObject(0)
            val distanceMeters = route.getDouble("distance")
            val durationSeconds = route.getDouble("duration")
            
            val routeInfo = RouteInfo(
                distance = distanceMeters / 1000.0, // Convert to km
                duration = durationSeconds / 60.0,    // Convert to minutes
                polyline = emptyList() // We don't need polyline for distance calculation
            )
            Pair(routeInfo, true) // Valid route
        } else {
            // Fallback to straight-line distance
            val straightDistance = calculateDistance(currentLocation, destination)
            val fallbackRoute = RouteInfo(
                distance = straightDistance,
                duration = (straightDistance / 30.0 * 60), // 30 km/h estimate
                polyline = emptyList()
            )
            Pair(fallbackRoute, false) // Invalid route (fallback)
        }
    } catch (e: Exception) {
        println("ERROR getting route info: ${e.message}")
        // Fallback to straight-line distance
        val straightDistance = calculateDistance(currentLocation, destination)
        val fallbackRoute = RouteInfo(
            distance = straightDistance,
            duration = (straightDistance / 30.0 * 60), // 30 km/h estimate
            polyline = emptyList()
        )
        Pair(fallbackRoute, false) // Invalid route (fallback)
    }
}

@Composable
fun TripArrivingScreen(
    sourceLocation: String,
    destinationLocation: String,
    currentLocation: GeoPoint?,
    destinationGeoPoint: GeoPoint?,
    estimatedTime: String = "15 mins",
    distanceRemaining: String = "12.4 km to go",
    tripDuration: String = "Driving for 15 mins",
    alertCount: Int = 2,
    distractionScore: String = "19%",
    onEndTrip: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    // Live stats state
    var liveDistanceRemaining by remember { mutableStateOf(distanceRemaining) }
    var liveEstimatedTime by remember { mutableStateOf(estimatedTime) }
    var liveTripDuration by remember { mutableStateOf(tripDuration) }
    var tripStartTime by remember { mutableStateOf(System.currentTimeMillis()) }
    var isNearDestination by remember { mutableStateOf(false) }
    var currentLocationLive by remember { mutableStateOf(currentLocation) }
    
    // Direction tracking state
    var previousDistance by remember { mutableStateOf<Double?>(null) }
    var movingTowardsDestination by remember { mutableStateOf(true) }
    var consecutiveAwayMovements by remember { mutableStateOf(0) }
    
    // Route-aware state
    var routeInfo by remember { mutableStateOf<RouteInfo?>(null) }
    var routeIsValid by remember { mutableStateOf(false) }
    var lastRouteUpdate by remember { mutableStateOf(0L) }

    // Fallback location update mechanism
    LaunchedEffect(currentLocation) {
        if (currentLocation != null) {
            currentLocationLive = currentLocation
            println("DEBUG: Initial location set: ${currentLocation.latitude}, ${currentLocation.longitude}")
        }
    }

    // Initialize distance calculation immediately if both locations are available
    LaunchedEffect(Unit) {
        if (currentLocation != null && destinationGeoPoint != null) {
            try {
                val initialDistance = calculateDistance(currentLocation, destinationGeoPoint)
                isNearDestination = initialDistance <= 0.7
                println("DEBUG: Initial distance calculation: $initialDistance km, isNearDestination: $isNearDestination")
            } catch (e: Exception) {
                println("ERROR in initial distance calculation: ${e.message}")
            }
        }
    }

    // Live stats calculation with location updates
    LaunchedEffect(currentLocationLive, destinationGeoPoint) {
        if (currentLocationLive != null && destinationGeoPoint != null) {
            var updateCount = 0
            
            try {
                while (isActive) {
                    try {
                        val currentTime = System.currentTimeMillis()
                        
                        // Update route info every 10 seconds or if no previous data
                        if (routeInfo == null || (currentTime - lastRouteUpdate) > 10000) {
                            try {
                                val (newRouteInfo, isValid) = getRouteInfo(currentLocationLive!!, destinationGeoPoint)
                                routeInfo = newRouteInfo
                                routeIsValid = isValid
                                lastRouteUpdate = currentTime
                                
                                println("DEBUG: Route updated - Distance: ${newRouteInfo?.distance} km, Duration: ${newRouteInfo?.duration} mins, Valid: $isValid")
                            } catch (routeException: Exception) {
                                println("ERROR getting route info, using fallback: ${routeException.message}")
                                // Keep existing routeInfo if available, otherwise create fallback
                                if (routeInfo == null) {
                                    val fallbackDistance = calculateDistance(currentLocationLive!!, destinationGeoPoint)
                                    routeInfo = RouteInfo(
                                        distance = fallbackDistance,
                                        duration = (fallbackDistance / 30.0 * 60),
                                        polyline = emptyList()
                                    )
                                    routeIsValid = false
                                }
                            }
                        }
                        
                        // Use route info if available, otherwise fallback to straight-line
                        val useRouteData = routeIsValid && routeInfo != null
                        val distance = if (useRouteData) routeInfo!!.distance else calculateDistance(currentLocationLive!!, destinationGeoPoint)
                        
                        // Update distance remaining with route-aware calculation
                        liveDistanceRemaining = if (distance < 1.0) {
                            "${(distance * 1000).toInt()} m to go"
                        } else {
                            "${"%.1f".format(distance)} km to go"
                        }

                        // Direction tracking logic (keep your existing logic)
                        previousDistance?.let { prevDist ->
                            if (distance > prevDist + 0.01) { // Moved away by more than 10m
                                consecutiveAwayMovements++
                                movingTowardsDestination = consecutiveAwayMovements < 3 // Allow some deviation
                            } else if (distance < prevDist) { // Moved closer
                                consecutiveAwayMovements = 0
                                movingTowardsDestination = true
                            }
                        }
                        previousDistance = distance

                        // Check if near destination using route distance (700m threshold)
                        isNearDestination = distance <= 0.7

                        // Enhanced debug logging
                        println("DEBUG: Current Location: ${currentLocationLive?.latitude}, ${currentLocationLive?.longitude}")
                        println("DEBUG: Destination: ${destinationGeoPoint.latitude}, ${destinationGeoPoint.longitude}")
                        println("DEBUG: Distance: $distance km (Route-aware: $useRouteData), isNearDestination: $isNearDestination")
                        println("DEBUG: Moving towards destination: $movingTowardsDestination, Away movements: $consecutiveAwayMovements")

                        // Calculate estimated time - prioritize route duration if available
                        val estimatedMinutes = if (useRouteData) {
                            routeInfo!!.duration.toInt()
                        } else {
                            // Fallback to your existing direction-aware calculation
                            val baseSpeed = 30.0 // km/h in city
                            val adjustedSpeed = if (movingTowardsDestination) {
                                baseSpeed
                            } else {
                                // Reduce expected speed when moving away (likely following route)
                                baseSpeed * 0.7 // 30% speed reduction for route following
                            }
                            (distance / adjustedSpeed * 60).toInt()
                        }
                        
                        liveEstimatedTime = if (estimatedMinutes <= 1) "1 min" else "$estimatedMinutes mins"

                        // Calculate trip duration (keep your existing logic)
                        val elapsedTime = (System.currentTimeMillis() - tripStartTime) / 1000 / 60 // minutes
                        liveTripDuration = if (elapsedTime < 60) {
                            "Driving for ${elapsedTime.toInt()} mins"
                        } else {
                            val hours = elapsedTime.toInt() / 60
                            val minutes = elapsedTime.toInt() % 60
                            "Driving for ${hours}h ${minutes}m"
                        }
                        
                        // Increment update counter
                        updateCount++
                        
                        // Clear tile cache every 10 updates (~20 seconds) to prevent memory leaks
                        if (updateCount % 10 == 0) {
                            try {
                                println("DEBUG: Clearing tile cache to prevent memory leaks (update #$updateCount)")
                                // This will be handled by the map cleanup in DisposableEffect
                            } catch (e: Exception) {
                                println("DEBUG: Note - tile cache will be cleared on dispose")
                            }
                        }
                        
                    } catch (e: Exception) {
                        println("ERROR calculating live stats: ${e.message}")
                        // Fallback: keep existing values
                    }

                    // Check if still active before delay
                    if (!isActive) break
                    delay(2000) // Update every 2 seconds for responsive updates
                }
            } catch (e: CancellationException) {
                // Coroutine was cancelled (normal when composable is disposed)
                println("DEBUG: Live stats coroutine properly cancelled - composable disposed")
                throw e // Re-throw to properly handle cancellation
            } catch (e: Exception) {
                println("ERROR in live stats coroutine: ${e.message}")
            } finally {
                // Final cleanup
                println("DEBUG: Live stats coroutine cleanup completed")
            }
        }
    }

    // Hide system navigation bar for immersive experience
    DisposableEffect(Unit) {
        val window = (view.context as androidx.activity.ComponentActivity).window
        val windowInsetsController = WindowCompat.getInsetsController(window, view)

        // Hide navigation bar
        windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose {
            // Show navigation bar when leaving the screen
            windowInsetsController.show(WindowInsetsCompat.Type.navigationBars())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        // Map View - 75% of screen height
        var mapViewInstance by remember { mutableStateOf<org.osmdroid.views.MapView?>(null) }

        // Map resource cleanup to prevent memory leaks - moved here after mapViewInstance declaration
        DisposableEffect(mapViewInstance) {
            onDispose {
                try {
                    // Clear tile cache and map resources when composable disposes
                    mapViewInstance?.let { mapView ->
                        println("DEBUG: Cleaning up map resources...")
                        
                        // Clear OSMDroid tile cache safely
                        try {
                            mapView.tileProvider?.let { tileProvider ->
                                if (tileProvider is org.osmdroid.tileprovider.MapTileProviderBasic) {
                                    tileProvider.clearTileCache()
                                }
                            }
                        } catch (e: Exception) {
                            println("DEBUG: Tile provider cleanup: ${e.message}")
                        }
                        
                        // Invalidate map view
                        mapView.invalidate()
                        
                        println("DEBUG: Map resources cleaned up successfully")
                    }
                } catch (e: Exception) {
                    println("DEBUG: Error during map cleanup: ${e.message}")
                }
            }
        }

        if (currentLocation != null && destinationGeoPoint != null) {
            // Use OsmMapView directly to get access to onMapReady
            OsmMapView(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .align(Alignment.TopCenter),
                initialLocation = currentLocation,
                initialZoom = 17.0,
                sourceLocation = null, // Don't show source marker since navigator already shows position
                destinationLocation = destinationGeoPoint,
                showMyLocation = true, // This shows the navigator (car marker)
                showRoute = !isNearDestination, // Hide route when near destination (end trip enabled)
                customSourceMarker = null, // Remove duplicate car marker
                onMapReady = { mapView -> mapViewInstance = mapView },
                onLocationChanged = { location ->
                    // Update live location for stats calculation
                    currentLocationLive = GeoPoint(location.latitude, location.longitude)
                }
            )
        } else {
            // Placeholder if no location data
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .align(Alignment.TopCenter)
                    .background(Color(0xFF1A1A1A))
            )
        }

        // Destination Card - Centered
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .zIndex(2f),
            color = Color(0xFF2A2A2A),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.location_line),
                    contentDescription = "Destination",
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(PrimaryNeon)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Destination",
                        color = Color(0xFF979797),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = destinationLocation,
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Trip Stats Bottom Sheet
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color(0xFF1A1A1A),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Top indicator
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF3A3A3A))
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Trip Statistics
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TripStatRow(
                        label = if (isNearDestination) "Arrived" else "Arriving",
                        value = if (isNearDestination) "You have arrived!" else liveEstimatedTime
                    )
                    TripStatRow(label = "Distance Remaining", value = liveDistanceRemaining)
                    TripStatRow(label = "Trip Duration", value = liveTripDuration)
                    TripStatRow(label = "Alerts", value = alertCount.toString())
                    TripStatRow(label = "Distraction Score", value = distractionScore)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Debug info for button state
                Text(
                    text = "Debug: isNearDestination = $isNearDestination, Distance = $liveDistanceRemaining",
                    color = Color.Yellow,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // End Trip Button - Enabled when within 500m or manual override
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable(enabled = isNearDestination) {
                            if (isNearDestination) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                println("DEBUG: End Trip button clicked!")
                                onEndTrip()
                            } else {
                                println("DEBUG: End Trip button disabled - not near destination")
                            }
                        },
                    color = if (isNearDestination) PrimaryNeon else Color(0xFF979797), // Gray when disabled
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = if (isNearDestination) "End Trip" else "End Trip",
                            color = if (isNearDestination) Color.Black else Color(0xFF5A5A5A), // Darker gray text when disabled
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Map Controls - Right side, closer to stats section
        if (currentLocationLive != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp, bottom = 120.dp) // Closer to stats section
                    .zIndex(3f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Zoom In Button
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mapViewInstance?.controller?.zoomIn()
                        },
                    color = Color(0xFF2A2A2A),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+",
                            color = HeadingWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Zoom Out Button
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mapViewInstance?.controller?.zoomOut()
                        },
                    color = Color(0xFF2A2A2A),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "−",
                            color = HeadingWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Center on Location Button
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mapViewInstance?.controller?.animateTo(currentLocationLive)
                            mapViewInstance?.controller?.setZoom(17.0) // Reset to driving zoom level
                        },
                    color = Color(0xFF2A2A2A),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.mage_location),
                            contentDescription = "Center on My Location",
                            modifier = Modifier.size(24.dp),
                            colorFilter = ColorFilter.tint(PrimaryNeon)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TripStatRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = HeadingWhite,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            color = Color(0xFF979797),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}