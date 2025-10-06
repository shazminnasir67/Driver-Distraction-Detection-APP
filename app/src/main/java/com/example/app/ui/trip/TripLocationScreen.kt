package com.example.app.ui.trip

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.PrimaryNeon
import com.example.app.ui.theme.DisabledGray
import com.example.app.ui.theme.InstructionGray
import org.osmdroid.util.GeoPoint
import android.location.Location
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.rememberCoroutineScope

data class LocationItem(
    val name: String,
    val address: String,
    val isRecent: Boolean = false
)

data class SavedAddress(
    val id: String,
    val name: String,
    val address: String,
    val type: SavedAddressType,
    val geoPoint: GeoPoint
)

enum class SavedAddressType {
    HOME, OFFICE, SCHOOL, CUSTOM
}

enum class VehicleType {
    CAR, TRUCK
}

enum class LocationInputType {
    NONE, SOURCE, DESTINATION
}

@Composable
fun TripLocationScreen(
    initialSourceLocation: String = "",
    initialDestinationLocation: String = "",
    initialVehicleType: VehicleType = VehicleType.CAR,
    onBackClick: () -> Unit = {},
    onStartTripClick: (String, String, VehicleType) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    val routingService = remember { RoutingService() }
    
    var selectedVehicle by remember { mutableStateOf(initialVehicleType) }
    var sourceLocation by remember { mutableStateOf(initialSourceLocation) }
    var destinationLocation by remember { mutableStateOf(initialDestinationLocation) }
    var expandedInput by remember { mutableStateOf(LocationInputType.NONE) }
    var searchQuery by remember { mutableStateOf("") }
    var currentLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var mapCenter by remember { mutableStateOf(GeoPoint(33.6844, 73.0479)) } // Islamabad default
    var searchResults by remember { mutableStateOf<List<LocationItem>>(emptyList()) }
    var mapViewInstance by remember { mutableStateOf<org.osmdroid.views.MapView?>(null) }
    var sourceGeoPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var destinationGeoPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var currentLocationAddress by remember { mutableStateOf("Getting location...") }
    
    // New state for saved addresses and search history
    val searchHistory = remember { mutableStateListOf<LocationItem>() }
    val savedAddresses = remember { mutableStateListOf<SavedAddress>() }
    var isEditingAddress by remember { mutableStateOf<SavedAddress?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editAddressText by remember { mutableStateOf("") }
    
    val haptic = LocalHapticFeedback.current
    
    // Get current location address
    LaunchedEffect(currentLocation) {
        currentLocation?.let { location ->
            try {
                // Reverse geocode to get address
                val result = routingService.reverseGeocode(location)
                if (result != null) {
                    currentLocationAddress = result.displayName.split(",").take(3).joinToString(", ")
                } else {
                    currentLocationAddress = "Current Location"
                }
            } catch (e: Exception) {
                currentLocationAddress = "Current Location"
            }
        }
    }
    
    // Calculate route when both locations are filled
    LaunchedEffect(sourceLocation, destinationLocation) {
        if (sourceLocation.isNotBlank() && destinationLocation.isNotBlank()) {
            try {
                // Search for source location
                val sourceResults = routingService.searchLocation(sourceLocation)
                if (sourceResults.isNotEmpty()) {
                    sourceGeoPoint = GeoPoint(sourceResults[0].latitude, sourceResults[0].longitude)
                    println("DEBUG: Source location found: ${sourceResults[0].displayName} at ${sourceResults[0].latitude}, ${sourceResults[0].longitude}")
                } else {
                    println("DEBUG: No source location results for: $sourceLocation")
                }
                
                // Search for destination location
                val destResults = routingService.searchLocation(destinationLocation)
                if (destResults.isNotEmpty()) {
                    destinationGeoPoint = GeoPoint(destResults[0].latitude, destResults[0].longitude)
                    println("DEBUG: Destination location found: ${destResults[0].displayName} at ${destResults[0].latitude}, ${destResults[0].longitude}")
                } else {
                    println("DEBUG: No destination location results for: $destinationLocation")
                }
                
                // Update map center to show both locations
                if (sourceGeoPoint != null && destinationGeoPoint != null) {
                    // Center map between source and destination
                    val centerLat = (sourceGeoPoint!!.latitude + destinationGeoPoint!!.latitude) / 2
                    val centerLon = (sourceGeoPoint!!.longitude + destinationGeoPoint!!.longitude) / 2
                    mapCenter = GeoPoint(centerLat, centerLon)
                    
                    // Force map to update and zoom to show both points
                    mapViewInstance?.let { mapView ->
                        val boundingBox = org.osmdroid.util.BoundingBox(
                            maxOf(sourceGeoPoint!!.latitude, destinationGeoPoint!!.latitude) + 0.01,
                            maxOf(sourceGeoPoint!!.longitude, destinationGeoPoint!!.longitude) + 0.01,
                            minOf(sourceGeoPoint!!.latitude, destinationGeoPoint!!.latitude) - 0.01,
                            minOf(sourceGeoPoint!!.longitude, destinationGeoPoint!!.longitude) - 0.01
                        )
                        mapView.post {
                            mapView.zoomToBoundingBox(boundingBox, true, 100)
                            mapView.invalidate()
                        }
                    }
                } else if (sourceGeoPoint != null) {
                    // If only source is available, center on source
                    mapCenter = sourceGeoPoint!!
                    mapViewInstance?.controller?.animateTo(sourceGeoPoint!!)
                }
            } catch (e: Exception) {
                // Handle error silently
            }
        } else {
            // Clear route when locations are empty
            sourceGeoPoint = null
            destinationGeoPoint = null
        }
    }
    
    // Get initial location
    LaunchedEffect(Unit) {
        locationHelper.getLastKnownLocation { location ->
            location?.let {
                currentLocation = GeoPoint(it.latitude, it.longitude)
                mapCenter = GeoPoint(it.latitude, it.longitude)
            }
        }
    }
    
    // Search for locations when query changes (Pakistan only)
    LaunchedEffect(searchQuery) {
        if (searchQuery.length >= 2) { // Faster search - reduced from 3 to 2 characters
            kotlinx.coroutines.delay(300) // Faster debounce - reduced from 500ms to 300ms
            val results = routingService.searchLocationInPakistan(searchQuery)
            searchResults = results.map { it.toLocationItem() }
        } else {
            searchResults = emptyList()
        }
    }
    
    // Initialize saved addresses with default values
    LaunchedEffect(Unit) {
        if (savedAddresses.isEmpty()) {
            savedAddresses.addAll(
                listOf(
                    SavedAddress(
                        id = "home",
                        name = "Home",
                        address = "Set your home address",
                        type = SavedAddressType.HOME,
                        geoPoint = GeoPoint(0.0, 0.0)
                    ),
                    SavedAddress(
                        id = "office",
                        name = "Office",
                        address = "Set your office address",
                        type = SavedAddressType.OFFICE,
                        geoPoint = GeoPoint(0.0, 0.0)
                    ),
                    SavedAddress(
                        id = "school",
                        name = "School",
                        address = "Set your school address",
                        type = SavedAddressType.SCHOOL,
                        geoPoint = GeoPoint(0.0, 0.0)
                    )
                )
            )
        }
    }
    
    // Use search history as recent locations
    val recentLocations = searchHistory.takeLast(5).reversed() // Show last 5 searches, most recent first
    
    // Use real search results from Nominatim API
    val searchSuggestions = searchResults
    
    val isExpanded = expandedInput != LocationInputType.NONE
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        // Map Section with real OpenStreetMap - padded to account for bottom sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isExpanded) 0.dp else 200.dp) // Offset for visible space
        ) {
            OsmMapView(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(0f),
                initialLocation = mapCenter,
                initialZoom = 15.0,
                showMyLocation = true,
                sourceLocation = sourceGeoPoint,
                destinationLocation = destinationGeoPoint,
                showRoute = sourceGeoPoint != null && destinationGeoPoint != null,
                onMapReady = { mapView ->
                    mapViewInstance = mapView
                },
                onLocationChanged = { location ->
                    currentLocation = GeoPoint(location.latitude, location.longitude)
                }
            )
            
            // Current location overlay - top right (only when not expanded)
            if (!isExpanded) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .zIndex(2f),
                    color = Color(0xCC1A1A1A),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = currentLocationAddress,
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        maxLines = 1
                    )
                }
            }
        }
        
        // Bottom Sheet with inputs
        Column(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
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
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            
            // Animated Bottom Sheet
            AnimatedBottomSheet(
                isExpanded = isExpanded,
                expandedInput = expandedInput,
                selectedVehicle = selectedVehicle,
                sourceLocation = sourceLocation,
                destinationLocation = destinationLocation,
                searchQuery = searchQuery,
                recentLocations = recentLocations,
                searchSuggestions = searchSuggestions,
                savedAddresses = savedAddresses,
                onVehicleChange = { selectedVehicle = it },
                onSourceChange = { sourceLocation = it },
                onDestinationChange = { destinationLocation = it },
                onSearchQueryChange = { searchQuery = it },
                onExpandedInputChange = { expandedInput = it },
                onLocationSelect = { location ->
                    // Add to search history
                    if (!searchHistory.contains(location)) {
                        searchHistory.add(0, location)
                        if (searchHistory.size > 10) {
                            searchHistory.removeAt(searchHistory.size - 1)
                        }
                    }
                    
                    when (expandedInput) {
                        LocationInputType.SOURCE -> sourceLocation = location.name
                        LocationInputType.DESTINATION -> destinationLocation = location.name
                        LocationInputType.NONE -> {}
                    }
                    expandedInput = LocationInputType.NONE
                    searchQuery = ""
                },
                onSavedAddressSelect = { address ->
                    when (expandedInput) {
                        LocationInputType.SOURCE -> sourceLocation = address.name
                        LocationInputType.DESTINATION -> destinationLocation = address.name
                        LocationInputType.NONE -> {}
                    }
                    expandedInput = LocationInputType.NONE
                },
                onSavedAddressEdit = { address ->
                    isEditingAddress = address
                    editAddressText = if (address.address.startsWith("Set your")) "" else address.address
                    showEditDialog = true
                },
                onSwapLocations = {
                    if (sourceLocation.isNotBlank() || destinationLocation.isNotBlank()) {
                        val temp = sourceLocation
                        sourceLocation = destinationLocation
                        destinationLocation = temp
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
                onStartTripClick = {
                    if (sourceLocation.isNotBlank() && destinationLocation.isNotBlank()) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        // Create notification for trip
                        createTripNotification(context, sourceLocation, destinationLocation)
                        onStartTripClick(sourceLocation, destinationLocation, selectedVehicle)
                    }
                }
            )
        }
        
        // Current Location Button - Left side
        if (!isExpanded) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp, bottom = 200.dp)
                    .zIndex(2f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Current Location Button
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentLocation?.let {
                                mapViewInstance?.controller?.animateTo(it)
                            }
                        },
                    color = Color(0xFF2A2A2A),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.mage_location),
                            contentDescription = "My Location",
                            modifier = Modifier.size(24.dp),
                            colorFilter = ColorFilter.tint(PrimaryNeon)
                        )
                    }
                }
                
                // Route Overview Button - Only show when route exists
                if (sourceGeoPoint != null && destinationGeoPoint != null) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                // Zoom out to show full route
                                val sourcePoint = sourceGeoPoint!!
                                val destPoint = destinationGeoPoint!!
                                val boundingBox = org.osmdroid.util.BoundingBox(
                                    maxOf(sourcePoint.latitude, destPoint.latitude) + 0.01,
                                    maxOf(sourcePoint.longitude, destPoint.longitude) + 0.01,
                                    minOf(sourcePoint.latitude, destPoint.latitude) - 0.01,
                                    minOf(sourcePoint.longitude, destPoint.longitude) - 0.01
                                )
                                mapViewInstance?.zoomToBoundingBox(boundingBox, true, 100)
                            },
                        color = Color(0xFF2A2A2A),
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.route_line),
                                contentDescription = "View Full Route",
                                modifier = Modifier.size(24.dp),
                                colorFilter = ColorFilter.tint(PrimaryNeon)
                            )
                        }
                    }
                }
            }
        }
        
        // Custom Zoom Controls - Right side
        if (!isExpanded) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp, bottom = 200.dp)
                    .zIndex(2f),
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
            }
        }
    }
    
    // Edit Address Dialog
    if (showEditDialog && isEditingAddress != null) {
        EditAddressDialog(
            address = isEditingAddress!!,
            editText = editAddressText,
            onTextChange = { editAddressText = it },
            onSave = { updatedAddress ->
                // Update the saved address
                val index = savedAddresses.indexOfFirst { it.id == updatedAddress.id }
                if (index != -1) {
                    savedAddresses[index] = updatedAddress
                }
                showEditDialog = false
                isEditingAddress = null
                editAddressText = ""
            },
            onCancel = {
                showEditDialog = false
                isEditingAddress = null
                editAddressText = ""
            }
        )
    }
}

/**
 * Create a persistent notification for the ongoing trip
 */
private fun createTripNotification(context: Context, source: String, destination: String) {
    val channelId = "trip_notifications"
    val notificationId = 1001
    
    // Create notification channel (required for Android 8.0+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Trip Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for ongoing trips"
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
    
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.car) // Use car icon
        .setContentTitle("Trip in Progress")
        .setContentText("$source → $destination")
        .setStyle(NotificationCompat.BigTextStyle()
            .bigText("Navigate safely to your destination\nFrom: $source\nTo: $destination"))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setOngoing(true) // Makes it persistent
        .setAutoCancel(false)
        .build()
    
    NotificationManagerCompat.from(context).notify(notificationId, notification)
}

@Composable
private fun MapSection(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF2A2A2A))
    ) {
        // Placeholder map background - replace with actual map implementation
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1A1A))
        )
        
        // Current location indicator (location_line.png)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 380.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.location_line),
                contentDescription = "Current Location",
                modifier = Modifier.size(32.dp)
            )
        }
        
        // Center marker
        Box(
            modifier = Modifier.align(Alignment.Center)
        ) {
            // Custom marker with neon glow
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top dot
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .shadow(8.dp, CircleShape, spotColor = PrimaryNeon)
                        .background(PrimaryNeon, CircleShape)
                )
                // Bottom circle glow
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .alpha(0.3f)
                        .background(PrimaryNeon, CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnimatedBottomSheet(
    isExpanded: Boolean,
    expandedInput: LocationInputType,
    selectedVehicle: VehicleType,
    sourceLocation: String,
    destinationLocation: String,
    searchQuery: String,
    recentLocations: List<LocationItem>,
    searchSuggestions: List<LocationItem>,
    savedAddresses: List<SavedAddress>,
    onVehicleChange: (VehicleType) -> Unit,
    onSourceChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onExpandedInputChange: (LocationInputType) -> Unit,
    onLocationSelect: (LocationItem) -> Unit,
    onSavedAddressSelect: (SavedAddress) -> Unit,
    onSavedAddressEdit: (SavedAddress) -> Unit,
    onSwapLocations: () -> Unit,
    onStartTripClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isExpanded) {
                    Modifier.fillMaxHeight()
                } else {
                    Modifier.height(400.dp)
                }
            )
            .zIndex(if (isExpanded) 10f else 1f), // Higher z-index when expanded
        color = Color(0xFF1A1A1A),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    color = Color(0xFF3A3A3A),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                )
        ) {
            // Top bar indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF3A3A3A))
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            AnimatedContent(
                targetState = isExpanded,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) with
                            fadeOut(animationSpec = tween(300))
                },
                label = "content"
            ) { expanded ->
                if (expanded) {
                    // Expanded search view
                    ExpandedSearchView(
                        expandedInput = expandedInput,
                        searchQuery = searchQuery,
                        recentLocations = recentLocations,
                        searchSuggestions = searchSuggestions,
                        savedAddresses = savedAddresses,
                        onSearchQueryChange = onSearchQueryChange,
                        onLocationSelect = onLocationSelect,
                        onSavedAddressSelect = onSavedAddressSelect,
                        onSavedAddressEdit = onSavedAddressEdit,
                        onClose = {
                            onExpandedInputChange(LocationInputType.NONE)
                            onSearchQueryChange("")
                        }
                    )
                } else {
                    // Normal input view
                    NormalInputView(
                        selectedVehicle = selectedVehicle,
                        sourceLocation = sourceLocation,
                        destinationLocation = destinationLocation,
                        onVehicleChange = onVehicleChange,
                        onSourceFocus = { onExpandedInputChange(LocationInputType.SOURCE) },
                        onDestinationFocus = { onExpandedInputChange(LocationInputType.DESTINATION) },
                        onSwapLocations = onSwapLocations,
                        onStartTripClick = onStartTripClick
                    )
                }
            }
        }
    }
}

@Composable
private fun NormalInputView(
    selectedVehicle: VehicleType,
    sourceLocation: String,
    destinationLocation: String,
    onVehicleChange: (VehicleType) -> Unit,
    onSourceFocus: () -> Unit,
    onDestinationFocus: () -> Unit,
    onSwapLocations: () -> Unit,
    onStartTripClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Vehicle Type Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(Color(0xFF0F0F0F))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VehicleTab(
                vehicle = VehicleType.CAR,
                isSelected = selectedVehicle == VehicleType.CAR,
                onClick = { onVehicleChange(VehicleType.CAR) },
                icon = R.drawable.car,
                modifier = Modifier.weight(1f)
            )
            VehicleTab(
                vehicle = VehicleType.TRUCK,
                isSelected = selectedVehicle == VehicleType.TRUCK,
                onClick = { onVehicleChange(VehicleType.TRUCK) },
                icon = R.drawable.truck,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Source and Destination Inputs Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF2D3038)) // Outer grayish container
                .padding(top = 16.dp, bottom = 0.dp, start = 16.dp, end = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Source Input
                LocationInputField(
                    value = sourceLocation,
                    placeholder = "Enter pickup location",
                    onFocus = onSourceFocus,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-12).dp)
                        .zIndex(2f), // Negative margin for overlap
                    contentAlignment = Alignment.Center
                ) {
                    val isSwapEnabled = sourceLocation.isNotBlank() || destinationLocation.isNotBlank()
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable(enabled = isSwapEnabled) { onSwapLocations() },
                        color = if (isSwapEnabled) Color(0xFF2A2A2A) else Color(0xFF1A1A1A),
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.switch_arrow),
                                contentDescription = "Swap locations",
                                modifier = Modifier.size(28.dp),
                               // colorFilter = if (isSwapEnabled) ColorFilter.tint(PrimaryNeon) else ColorFilter.tint(DisabledGray)
                            )
                        }
                    }
                }
                
                // Destination Input (with negative top margin)
                LocationInputField(
                    value = destinationLocation,
                    placeholder = "Enter drop-off location",
                    onFocus = onDestinationFocus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp) // Negative margin for overlap
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Start Trip Button - Enabled when both locations are filled
        val isTripReady = sourceLocation.isNotBlank() && destinationLocation.isNotBlank()
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable(enabled = isTripReady) { 
                    if (isTripReady) onStartTripClick() 
                },
            color = if (isTripReady) PrimaryNeon else Color(0xFF979797),
            shape = RoundedCornerShape(50.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Start Trip",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VehicleTab(
    vehicle: VehicleType,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: Int,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        color = if (isSelected) PrimaryNeon else Color.Transparent,
        shape = RoundedCornerShape(50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = vehicle.name,
                modifier = Modifier.size(24.dp),
                colorFilter = if (isSelected) ColorFilter.tint(Color.Black) else ColorFilter.tint(
                    InstructionGray
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = vehicle.name.lowercase().replaceFirstChar { it.uppercase() },
                color = if (isSelected) Color.Black else InstructionGray,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun LocationInputField(
    value: String,
    placeholder: String,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(62.dp)
            .clickable { onFocus() },
        color = Color(0xFF060911), // Black background
        shape = RoundedCornerShape(34.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with circular background
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F222A)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.location_line),
                    contentDescription = "Location",
                    modifier = Modifier.size(18.dp),
                    colorFilter = ColorFilter.tint(PrimaryNeon)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value.ifBlank { placeholder },
                color = if (value.isBlank()) DisabledGray else HeadingWhite,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Light
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandedSearchView(
    expandedInput: LocationInputType,
    searchQuery: String,
    recentLocations: List<LocationItem>,
    searchSuggestions: List<LocationItem>,
    savedAddresses: List<SavedAddress>,
    onSearchQueryChange: (String) -> Unit,
    onLocationSelect: (LocationItem) -> Unit,
    onSavedAddressSelect: (SavedAddress) -> Unit,
    onSavedAddressEdit: (SavedAddress) -> Unit,
    onClose: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Search Header
        Text(
            text = if (expandedInput == LocationInputType.SOURCE) "Pickup Location" else "Drop-off Location",
            color = HeadingWhite,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Search Bar with stroke
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(56.dp)),
            color = Color(0xFF0F0F0F),
            shape = RoundedCornerShape(56.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.search_white),
                    contentDescription = "Search",
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(DisabledGray)
                )
                Spacer(modifier = Modifier.width(12.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.weight(1f),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = HeadingWhite),
                    singleLine = true,
                    cursorBrush = SolidColor(PrimaryNeon),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search for location...",
                                color = DisabledGray,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Recent locations or Search suggestions
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (searchQuery.isBlank()) {
                // Show saved addresses first
                item {
                    Text(
                        text = "Saved Addresses",
                        color = InstructionGray,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        savedAddresses.forEach { address ->
                            SavedAddressCard(
                                address = address,
                                onSelect = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSavedAddressSelect(address) 
                                },
                                onEdit = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSavedAddressEdit(address) 
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                
                // Add spacing after saved addresses
                if (savedAddresses.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                
                // Show recent locations
                if (recentLocations.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent",
                            color = InstructionGray,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                items(recentLocations) { location ->
                    LocationListItem(
                        location = location,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLocationSelect(location)
                        }
                    )
                }
            } else {
                // Show search suggestions
                if (searchSuggestions.isNotEmpty()) {
                    items(searchSuggestions) { location ->
                        LocationListItem(
                            location = location,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLocationSelect(location)
                            }
                        )
                    }
                } else {
                    // Show no results message
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.search_white),
                                contentDescription = "No results",
                                modifier = Modifier.size(48.dp),
                                colorFilter = ColorFilter.tint(DisabledGray)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No locations found",
                                color = HeadingWhite,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Try searching with a different keyword",
                                color = InstructionGray,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationListItem(
    location: LocationItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color(0xFF0F0F0F),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.location_line),
                contentDescription = "Location",
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(PrimaryNeon)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = location.name,
                    color = HeadingWhite,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = location.address,
                    color = Color(0XFF979797),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SavedAddressCard(
    address: SavedAddress,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if (address.address != "Set your ${address.name.lowercase()} address") {
                    onSelect()
                } else {
                    onEdit()
                }
            },
        color = Color(0xFF2A2A2A),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon based on address type
            val iconRes = when (address.type) {
                SavedAddressType.HOME -> R.drawable.home_grey
                SavedAddressType.OFFICE -> R.drawable.office
                SavedAddressType.SCHOOL -> R.drawable.warehouse
                SavedAddressType.CUSTOM -> R.drawable.location_line
            }
            
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = address.name,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(
                    if (address.address.startsWith("Set your")) DisabledGray else PrimaryNeon
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = address.name,
                color = HeadingWhite,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            
            if (!address.address.startsWith("Set your")) {
                Text(
                    text = address.address.split(",").firstOrNull() ?: "",
                    color = Color(0XFF979797),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun EditAddressDialog(
    address: SavedAddress,
    editText: String,
    onTextChange: (String) -> Unit,
    onSave: (SavedAddress) -> Unit,
    onCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val routingService = remember { RoutingService() }
    val coroutineScope = rememberCoroutineScope()
    var isSearching by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Color(0xFF1A1A1A),
        tonalElevation = 8.dp,
        title = {
            Text(
                text = "Edit ${address.name} Address",
                color = HeadingWhite,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter your ${address.name.lowercase()} address",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(12.dp)),
                    color = Color(0xFF0F0F0F),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.location_line),
                            contentDescription = "Location",
                            modifier = Modifier.size(20.dp),
                            colorFilter = ColorFilter.tint(DisabledGray)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        BasicTextField(
                            value = editText,
                            onValueChange = onTextChange,
                            modifier = Modifier.weight(1f),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = HeadingWhite),
                            singleLine = true,
                            cursorBrush = SolidColor(PrimaryNeon),
                            decorationBox = { innerTextField ->
                                if (editText.isEmpty()) {
                                    Text(
                                        text = "Enter address...",
                                        color = DisabledGray,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                modifier = Modifier
                    .clickable(enabled = editText.isNotBlank() && !isSearching) {
                        if (editText.isNotBlank()) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isSearching = true
                            
                            // Search for the location and update the address
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    val results = routingService.searchLocationInPakistan(editText)
                                    if (results.isNotEmpty()) {
                                        val result = results[0]
                                        val updatedAddress = address.copy(
                                            address = result.displayName,
                                            geoPoint = GeoPoint(result.latitude, result.longitude)
                                        )
                                        coroutineScope.launch(Dispatchers.Main) {
                                            onSave(updatedAddress)
                                            isSearching = false
                                        }
                                    } else {
                                        // If no results found, just save the text as is
                                        val updatedAddress = address.copy(address = editText)
                                        coroutineScope.launch(Dispatchers.Main) {
                                            onSave(updatedAddress)
                                            isSearching = false
                                        }
                                    }
                                } catch (e: Exception) {
                                    val updatedAddress = address.copy(address = editText)
                                    coroutineScope.launch(Dispatchers.Main) {
                                        onSave(updatedAddress)
                                        isSearching = false
                                    }
                                }
                            }
                        }
                    },
                color = if (editText.isNotBlank() && !isSearching) PrimaryNeon else Color(0xFF3A3A3A),
                shape = RoundedCornerShape(25.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Save",
                            color = if (editText.isNotBlank()) Color.Black else DisabledGray,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        dismissButton = {
            Surface(
                modifier = Modifier
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCancel()
                    },
                color = Color.Transparent,
                shape = RoundedCornerShape(25.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        color = InstructionGray,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    )
}
