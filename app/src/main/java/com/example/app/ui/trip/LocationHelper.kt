package com.example.app.ui.trip

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.osmdroid.util.GeoPoint


class LocationHelper(private val context: Context) {
    
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    
    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Get the last known location
     */
    fun getLastKnownLocation(callback: (Location?) -> Unit) {
        if (!hasLocationPermission()) {
            callback(null)
            return
        }
        
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    callback(location)
                }
                .addOnFailureListener {
                    callback(null)
                }
        } catch (e: SecurityException) {
            callback(null)
        }
    }
    
    /**
     * Get continuous location updates as a Flow
     */
    fun getLocationUpdates(): Flow<Location> = callbackFlow {
        if (!hasLocationPermission()) {
            close()
            return@callbackFlow
        }
        
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L // Update every 5 seconds
        ).apply {
            setMinUpdateIntervalMillis(2000L) // Fastest update: 2 seconds
            setWaitForAccurateLocation(false)
        }.build()
        
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    trySend(location)
                }
            }
        }
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                context.mainLooper
            )
        } catch (e: SecurityException) {
            close(e)
        }
        
        awaitClose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }
    
    /**
     * Convert Location to GeoPoint
     */
    fun Location.toGeoPoint(): GeoPoint {
        return GeoPoint(latitude, longitude)
    }
    
    /**
     * Get default location (Islamabad, Pakistan)
     */
    fun getDefaultLocation(): GeoPoint {
        return GeoPoint(33.6844, 73.0479)
    }
}

/**
 * Search for locations using Nominatim (OpenStreetMap's free geocoding service)
 * No API key required!
 */
class LocationSearchHelper {
    
    /**
     * Search for places by name
     * Returns list of search results with name, address, and coordinates
     */
    suspend fun searchLocation(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        
        return try {
            // You can use Nominatim API for free geocoding
            // Example: https://nominatim.openstreetmap.org/search?q=QUERY&format=json&limit=5
            
            // For now, return mock data
            // TODO: Implement actual API call
            listOf(
                SearchResult(
                    name = query,
                    address = "Sample Address",
                    latitude = 33.6844,
                    longitude = 73.0479
                )
            )
        } catch (e: Exception) {
            emptyList()
        }
    }
}

/**
 * Data class for search results
 */
data class SearchResult(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
) {
    fun toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)
}

