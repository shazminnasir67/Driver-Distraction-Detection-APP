package com.example.app.ui.trip

import android.content.Context
import android.location.Location
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.app.R
import android.graphics.Bitmap
import android.graphics.drawable.Drawable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import android.graphics.drawable.GradientDrawable
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Matrix
import androidx.compose.ui.graphics.Color
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import org.osmdroid.views.overlay.Polyline
import androidx.compose.ui.graphics.toArgb
import com.example.app.ui.theme.PrimaryNeon
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope

/**
 * MapViewComposable - Wrapper for OsmMapView with simplified parameters
 */
@Composable
fun MapViewComposable(
    modifier: Modifier = Modifier,
    initialLocation: GeoPoint = GeoPoint(33.6844, 73.0479),
    initialZoom: Double = 15.0,
    sourceGeoPoint: GeoPoint? = null,
    destinationGeoPoint: GeoPoint? = null,
    showMyLocation: Boolean = true,
    customSourceMarker: Int? = null,
    onLocationChanged: ((Location) -> Unit)? = null
) {
    OsmMapView(
        modifier = modifier,
        initialLocation = initialLocation,
        initialZoom = initialZoom,
        showMyLocation = showMyLocation,
        sourceLocation = sourceGeoPoint,
        destinationLocation = destinationGeoPoint,
        showRoute = sourceGeoPoint != null && destinationGeoPoint != null,
        customSourceMarker = customSourceMarker,
        onLocationChanged = onLocationChanged
    )
}

/**
 * Composable wrapper for Osmdroid MapView
 * Provides live location tracking, markers, and map controls
 */
@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    initialLocation: GeoPoint = GeoPoint(33.6844, 73.0479), // Islamabad default
    initialZoom: Double = 15.0,
    showMyLocation: Boolean = true,
    sourceLocation: GeoPoint? = null,
    destinationLocation: GeoPoint? = null,
    showRoute: Boolean = false,
    customSourceMarker: Int? = null, // Custom drawable resource for source marker
    onMapReady: ((MapView) -> Unit)? = null,
    onLocationChanged: ((Location) -> Unit)? = null
) {
    val context = LocalContext.current
    var mapView by remember { mutableStateOf<MapView?>(null) }

    // Initialize Osmdroid configuration
    DisposableEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            // Set cache path
            osmdroidBasePath = context.filesDir
            osmdroidTileCache = context.cacheDir
        }
        onDispose { }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                mapView = this

                // Using standard MAPNIK (better visibility with labels)
                setTileSource(TileSourceFactory.MAPNIK)

                // --- Optional dark theme sources ---
                //setTileSource(TileSourceFactory.USGS_SAT) // Satellite imagery (darkish)
                //setTileSource(TileSourceFactory.CYCLEMAP) // Different contrast style
                //setTileSource(TileSourceFactory.PUBLIC_TRANSPORT) // Greyish tone
                // setTileSource(TileSourceFactory.HIKEBIKEMAP) // Muted colors
                // setTileSource(TileSourceFactory.OPEN_SEAMAP) // Dark ocean map

                // --- Or use a custom dark tile URL ---
//                 setTileSource(XYTileSource(
//                     "CartoDark",
//                     0, 19, 256, ".png", arrayOf(
//                         "https://cartodb-basemaps-a.global.ssl.fastly.net/dark_all/",
//                         "https://cartodb-basemaps-b.global.ssl.fastly.net/dark_all/"
//                     )
//                 ))
                // Enable multi-touch controls
                setMultiTouchControls(true)

                // Disable default zoom controls (we'll add custom ones)
                zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)

                // Set initial position and zoom
                controller.setZoom(initialZoom)
                controller.setCenter(initialLocation)

                // Enable location overlay if requested
                if (showMyLocation) {
                    val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                    locationOverlay.enableMyLocation()
                    locationOverlay.enableFollowLocation()

                    // Customize the location overlay to use car marker with rotation
                    try {
                        // Set custom car marker icon (rotated to point north initially)
                        val carDrawable = ContextCompat.getDrawable(ctx, R.drawable.car_marker)
                        carDrawable?.let { drawable ->
                            // Create a rotated version of the car marker (car points right, so rotate -90° to point north)
                            val rotatedCarBitmap = createRotatedCarMarkerBitmap(ctx, drawable)
                            locationOverlay.setDirectionArrow(rotatedCarBitmap, rotatedCarBitmap)
                            locationOverlay.setPersonIcon(rotatedCarBitmap)
                        }
                    } catch (e: Exception) {
                        // Fallback: Change default arrow color to black
                        val blackArrowBitmap = createBlackArrowBitmap(ctx)
                        locationOverlay.setDirectionArrow(blackArrowBitmap, blackArrowBitmap)
                    }

                    // Add location change listener for dynamic route updates
                    locationOverlay.runOnFirstFix {
                        val location = locationOverlay.myLocation
                        if (location != null) {
                            onLocationChanged?.invoke(
                                Location("osmdroid").apply {
                                    latitude = location.latitude
                                    longitude = location.longitude
                                }
                            )
                            
                            // Update route dynamically when location changes
                            destinationLocation?.let { destGeo ->
                                val currentGeo = GeoPoint(location.latitude, location.longitude)
                                updateDynamicRoute(this@apply, ctx, currentGeo, destGeo)
                            }
                        }
                    }
                    
                    // Enable follow location for continuous updates
                    locationOverlay.enableFollowLocation()
                    
                    // Set up periodic location updates for dynamic routing
                    val handler = android.os.Handler(android.os.Looper.getMainLooper())
                    val updateRunnable = object : Runnable {
                        override fun run() {
                            val currentLocation = locationOverlay.myLocation
                            if (currentLocation != null) {
                                // Notify location change callback
                                onLocationChanged?.invoke(
                                    Location("osmdroid").apply {
                                        latitude = currentLocation.latitude
                                        longitude = currentLocation.longitude
                                    }
                                )

                                // Update route dynamically
                                destinationLocation?.let { destGeo ->
                                    val currentGeo = GeoPoint(currentLocation.latitude, currentLocation.longitude)
                                    updateDynamicRoute(this@apply, ctx, currentGeo, destGeo)
                                }
                            }
                            handler.postDelayed(this, 3000) // Update every 3 seconds for better responsiveness
                        }
                    }
                    handler.postDelayed(updateRunnable, 3000) // Start after 3 seconds

                    overlays.add(locationOverlay)
                }

                // Add destination marker if provided
                destinationLocation?.let { destGeo ->
                    addDestinationMarker(this, ctx, destGeo)
                }

                // Add source marker if provided
                sourceLocation?.let { sourceGeo ->
                    addSourceMarker(this, ctx, sourceGeo, customSourceMarker)
                }

                // Draw route if both source and destination are provided and showRoute is true
                if (showRoute && sourceLocation != null && destinationLocation != null) {
                    // Get actual road route instead of straight line
                    drawRealRouteBetweenPoints(this, ctx, sourceLocation, destinationLocation)
                    println("DEBUG: Real route drawn between ${sourceLocation.latitude},${sourceLocation.longitude} and ${destinationLocation.latitude},${destinationLocation.longitude}")
                }

                // Map is ready
                onMapReady?.invoke(this)
            }
        },
        update = { view ->
            // Remove old markers and routes
            view.overlays.removeAll {
                it is Marker && (it.title == "Destination" || it.title == "Source") ||
                it is org.osmdroid.views.overlay.Polyline
            }

            // Update destination marker when it changes
            destinationLocation?.let { destGeo ->
                addDestinationMarker(view, context, destGeo)
            }

            // Update source marker when it changes
            sourceLocation?.let { sourceGeo ->
                addSourceMarker(view, context, sourceGeo, customSourceMarker)
            }

            // Draw route if both locations exist and showRoute is true
            if (showRoute && sourceLocation != null && destinationLocation != null) {
                drawRealRouteBetweenPoints(view, context, sourceLocation, destinationLocation)
                println("DEBUG: Real route updated between ${sourceLocation.latitude},${sourceLocation.longitude} and ${destinationLocation.latitude},${destinationLocation.longitude}")
            }

            view.invalidate()
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            mapView?.onDetach()
        }
    }
}

/**
 * Add a custom destination marker to the map (Red with glow)
 */
private fun addDestinationMarker(mapView: MapView, context: Context, location: GeoPoint) {
    val marker = Marker(mapView).apply {
        position = location
        title = "Destination"
        snippet = "Drop-off location"
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

        // Create custom red marker with glow
        icon = createCustomMarker(context, android.graphics.Color.RED, true)
    }
    mapView.overlays.add(marker)
}

/**
 * Add a custom source marker to the map (Green with glow or custom drawable)
 */
private fun addSourceMarker(mapView: MapView, context: Context, location: GeoPoint, customMarkerRes: Int? = null) {
    val marker = Marker(mapView).apply {
        position = location
        title = "Pickup Location"
        snippet = "Start your journey here"
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

        // Use custom marker if provided, otherwise use default green marker
        icon = if (customMarkerRes != null) {
            androidx.core.content.ContextCompat.getDrawable(context, customMarkerRes)
        } else {
            createCustomMarker(context, android.graphics.Color.GREEN, false)
        }
    }
    mapView.overlays.add(marker)
}

private fun createRotatedCarMarkerBitmap(
    context: Context,
    originalDrawable: android.graphics.drawable.Drawable,
    maxDp: Int = 78 // max dimension (width or height) in dp
): android.graphics.Bitmap {
    val origWidth = originalDrawable.intrinsicWidth
    val origHeight = originalDrawable.intrinsicHeight

    // Large enough canvas for rotation
    val size = maxOf(origWidth, origHeight) * 2
    val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    val left = (size - origWidth) / 2
    val top = (size - origHeight) / 2
    originalDrawable.setBounds(left, top, left + origWidth, top + origHeight)

    val matrix = android.graphics.Matrix().apply {
        setRotate(-90f, size / 2f, size / 2f)
    }

    canvas.save()
    canvas.concat(matrix)
    originalDrawable.draw(canvas)
    canvas.restore()

    val density = context.resources.displayMetrics.density
    val maxPx = (maxDp * density).toInt()

    val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
    val (targetW, targetH) = if (aspectRatio >= 1f) {
        // wider than tall
        maxPx to (maxPx / aspectRatio).toInt()
    } else {
        // taller than wide
        (maxPx * aspectRatio).toInt() to maxPx
    }

    return android.graphics.Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
}

/**
 * Create a black arrow bitmap for navigation
 */
private fun createBlackArrowBitmap(context: Context): android.graphics.Bitmap {
    val size = 32 // Size in pixels
    val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    val paint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.BLACK
        style = Paint.Style.FILL
    }
    
    val centerX = size / 2f
    val centerY = size / 2f
    
    // Create arrow shape pointing up (north)
    val path = android.graphics.Path().apply {
        moveTo(centerX, centerY - 12f) // Top point
        lineTo(centerX - 8f, centerY + 4f) // Bottom left
        lineTo(centerX - 3f, centerY + 4f) // Inner left
        lineTo(centerX - 3f, centerY + 8f) // Tail left
        lineTo(centerX + 3f, centerY + 8f) // Tail right
        lineTo(centerX + 3f, centerY + 4f) // Inner right
        lineTo(centerX + 8f, centerY + 4f) // Bottom right
        close()
    }
    
    canvas.drawPath(path, paint)
    
    // Add white outline for better visibility
    paint.apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    canvas.drawPath(path, paint)
    
    return bitmap
}

/**
 * Create a custom marker drawable with glow effect
 */
private fun createCustomMarker(context: Context, color: Int, isDestination: Boolean): android.graphics.drawable.Drawable {
    val size = 48 // Size in pixels
    val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    val paint = Paint().apply {
        isAntiAlias = true
    }
    
    val centerX = size / 2f
    val centerY = size / 2f
    val radius = size / 4f
    
    // Draw glow effect
    paint.color = if (isDestination) {
        android.graphics.Color.argb(100, 255, 0, 0) // Red glow
    } else {
        android.graphics.Color.argb(100, 0, 255, 0) // Green glow
    }
    canvas.drawCircle(centerX, centerY, radius + 8, paint)
    
    // Draw main circle
    paint.color = color
    canvas.drawCircle(centerX, centerY, radius, paint)
    
    // Add white center dot
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(centerX, centerY, radius / 3, paint)
    
    return android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
}

/**
 * Update route dynamically from current location to destination (like Google Maps)
 */
private fun updateDynamicRoute(mapView: MapView, context: Context, currentLocation: GeoPoint, destination: GeoPoint) {
    GlobalScope.launch(Dispatchers.IO) {
        try {
            // Remove existing route overlays
            launch(Dispatchers.Main) {
                mapView.overlays.removeAll { it is Polyline }
                mapView.invalidate()
            }
            
            // Check if we're within 1km of destination - if so, don't show route
            val distance = calculateDistance(currentLocation, destination)
            if (distance <= 1.0) {
                // Don't draw route when within 1km
                return@launch
            }
            
            val routingService = RoutingService()
            val route = routingService.getRoute(currentLocation, destination)

            launch(Dispatchers.Main) {
                if (route != null && route.polyline.isNotEmpty()) {
                    // Create dynamic route from current position to destination
                    val dynamicRoutePoints = ArrayList<GeoPoint>().apply {
                        add(currentLocation) // Current navigator position
                        addAll(route.polyline)
                        add(destination) // Exact destination
                    }

                    val routeLine = Polyline().apply {
                        setPoints(dynamicRoutePoints)
                        color = Color.Blue.toArgb()
                        width = 6f
                        isGeodesic = false
                        paint.strokeCap = android.graphics.Paint.Cap.ROUND
                        paint.strokeJoin = android.graphics.Paint.Join.ROUND
                    }

                    // Add route line at the beginning (lowest z-index)
                    mapView.overlays.add(0, routeLine)
                    mapView.invalidate()
                    println("DEBUG: Dynamic route updated from current location to destination")
                } else {
                    // Fallback to simple line
                    drawSimpleRouteBetweenPoints(mapView, currentLocation, destination)
                }
            }
        } catch (e: Exception) {
            launch(Dispatchers.Main) {
                drawSimpleRouteBetweenPoints(mapView, currentLocation, destination)
            }
        }
    }
}

private fun drawRealRouteBetweenPoints(mapView: MapView, context: Context, start: GeoPoint, end: GeoPoint) {
    GlobalScope.launch(Dispatchers.IO) {
        try {
            val routingService = RoutingService()
            val route = routingService.getRoute(start, end)

            launch(Dispatchers.Main) {
                if (route != null && route.polyline.isNotEmpty()) {
                    // Create route that definitely connects to markers
                    val fullRoutePoints = ArrayList<GeoPoint>().apply {
                        add(start) // Exact start marker position
                        addAll(route.polyline)
                        add(end) // Exact end marker position
                    }

                    val routeLine = Polyline().apply {
                        setPoints(fullRoutePoints)
                        color = Color.Blue.toArgb()
                        width = 5f
                        isGeodesic = false
                        paint.strokeCap = android.graphics.Paint.Cap.ROUND
                        paint.strokeJoin = android.graphics.Paint.Join.ROUND
                    }

                    // Add route line at the beginning (lowest z-index)
                    mapView.overlays.add(0, routeLine)
                    mapView.invalidate()
                    println("DEBUG: Route drawn from exact start to exact end")
                } else {
                    // For fallback, use simple direct line
                    drawSimpleRouteBetweenPoints(mapView, start, end)
                }
            }
        } catch (e: Exception) {
            launch(Dispatchers.Main) {
                drawSimpleRouteBetweenPoints(mapView, start, end)
            }
        }
    }
}
private fun drawSimpleRouteBetweenPoints(mapView: MapView, start: GeoPoint, end: GeoPoint) {
    val routePoints = arrayListOf(start, end)
    val routeLine = Polyline().apply {
        setPoints(routePoints)
        color = PrimaryNeon.toArgb()
        width = 8f
        isGeodesic = true
        paint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(20f, 10f), 0f)
        paint.strokeCap = android.graphics.Paint.Cap.ROUND
    }

    // Add route line at the beginning (lowest z-index)
    mapView.overlays.add(0, routeLine)
    mapView.invalidate()
}
fun calculateDistance(start: GeoPoint, end: GeoPoint): Double {
    val results = FloatArray(1)
    Location.distanceBetween(
        start.latitude, start.longitude,
        end.latitude, end.longitude,
        results
    )
    return (results[0] / 1000.0) // Convert to kilometers
}

/**
 * Get route polyline between two points using OSRM (Open Source Routing Machine)
 * Free alternative to Google Directions API
 */
suspend fun getRoute(start: GeoPoint, end: GeoPoint): List<GeoPoint>? {
    return try {
        val url = "https://router.project-osrm.org/route/v1/driving/" +
                "${start.longitude},${start.latitude};" +
                "${end.longitude},${end.latitude}?" +
                "overview=full&geometries=polyline"

        // Note: You'll need to implement the actual HTTP call here
        // For now, return null
        null
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/**
 * Data class to hold route information
 */
data class RouteInfo(
    val distance: Double, // in kilometers
    val duration: Double, // in minutes
    val polyline: List<GeoPoint>
)

