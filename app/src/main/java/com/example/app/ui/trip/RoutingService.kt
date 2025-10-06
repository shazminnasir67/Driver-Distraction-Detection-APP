package com.example.app.ui.trip

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.util.concurrent.TimeUnit

/**
 * Free routing service using OSRM (Open Source Routing Machine)
 * No API key required!
 * 
 * Alternative routing services (all free):
 * - OSRM: https://router.project-osrm.org
 * - GraphHopper: https://graphhopper.com/api (limited free tier)
 * - OpenRouteService: https://openrouteservice.org (requires free API key)
 */
class RoutingService {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    /**
     * Get route between two points using OSRM
     * Returns route information including distance, duration, and polyline
     */
    suspend fun getRoute(
        start: GeoPoint,
        end: GeoPoint,
        profile: String = "driving" // driving, driving-traffic, cycling, walking
    ): RouteResult? = withContext(Dispatchers.IO) {
        try {
            val url = "https://router.project-osrm.org/route/v1/$profile/" +
                    "${start.longitude},${start.latitude};" +
                    "${end.longitude},${end.latitude}?" +
                    "overview=full&" +
                    "geometries=polyline&" +
                    "steps=true"
            
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                parseOSRMResponse(responseBody)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Parse OSRM JSON response
     */
    private fun parseOSRMResponse(json: String): RouteResult? {
        return try {
            val jsonObject = JSONObject(json)
            val routes = jsonObject.getJSONArray("routes")
            
            if (routes.length() == 0) return null
            
            val route = routes.getJSONObject(0)
            val distance = route.getDouble("distance") / 1000.0 // Convert to km
            val duration = route.getDouble("duration") / 60.0 // Convert to minutes
            
            val geometry = route.getString("geometry")
            val polyline = decodePolyline(geometry)
            
            // Get turn-by-turn steps
            val legs = route.getJSONArray("legs")
            val steps = mutableListOf<RouteStep>()
            
            for (i in 0 until legs.length()) {
                val leg = legs.getJSONObject(i)
                val legSteps = leg.getJSONArray("steps")
                
                for (j in 0 until legSteps.length()) {
                    val step = legSteps.getJSONObject(j)
                    val maneuver = step.getJSONObject("maneuver")
                    
                    steps.add(
                        RouteStep(
                            instruction = maneuver.optString("modifier", "Continue"),
                            distance = step.getDouble("distance") / 1000.0,
                            duration = step.getDouble("duration") / 60.0,
                            type = maneuver.getString("type")
                        )
                    )
                }
            }
            
            RouteResult(
                distance = distance,
                duration = duration,
                polyline = polyline,
                steps = steps
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Decode Google's polyline format
     * OSRM uses the same format as Google Maps
     */
    private fun decodePolyline(encoded: String): List<GeoPoint> {
        val poly = ArrayList<GeoPoint>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            val point = GeoPoint(lat.toDouble() / 1E5, lng.toDouble() / 1E5)
            poly.add(point)
        }

        return poly
    }
    
    /**
     * Get geocoding results from Nominatim (OpenStreetMap's free geocoding)
     * Search for places by name
     */
    suspend fun searchLocation(query: String, limit: Int = 5): List<GeocodeResult> = 
        withContext(Dispatchers.IO) {
        try {
            val url = "https://nominatim.openstreetmap.org/search?" +
                    "q=${java.net.URLEncoder.encode(query, "UTF-8")}&" +
                    "format=json&" +
                    "limit=$limit&" +
                    "addressdetails=1"
            
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "YourAppName/1.0") // Required by Nominatim
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                parseNominatimResponse(responseBody)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Search for locations specifically in Pakistan
     * More focused and faster search results
     */
    suspend fun searchLocationInPakistan(query: String, limit: Int = 8): List<GeocodeResult> = 
        withContext(Dispatchers.IO) {
        try {
            val url = "https://nominatim.openstreetmap.org/search?" +
                    "q=${java.net.URLEncoder.encode(query, "UTF-8")}&" +
                    "countrycodes=pk&" + // Restrict to Pakistan
                    "format=json&" +
                    "limit=$limit&" +
                    "addressdetails=1&" +
                    "extratags=1"
            
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "TripApp/1.0") // Required by Nominatim
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                parseNominatimResponse(responseBody)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Parse Nominatim JSON response
     */
    private fun parseNominatimResponse(json: String): List<GeocodeResult> {
        return try {
            val jsonArray = org.json.JSONArray(json)
            val results = mutableListOf<GeocodeResult>()
            
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                results.add(
                    GeocodeResult(
                        displayName = item.getString("display_name"),
                        name = item.optString("name", ""),
                        latitude = item.getDouble("lat"),
                        longitude = item.getDouble("lon"),
                        type = item.optString("type", ""),
                        address = item.optJSONObject("address")?.let { addr ->
                            Address(
                                road = addr.optString("road", ""),
                                city = addr.optString("city", ""),
                                state = addr.optString("state", ""),
                                country = addr.optString("country", "")
                            )
                        }
                    )
                )
            }
            
            results
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Reverse geocoding - get address from coordinates
     */
    suspend fun reverseGeocode(location: GeoPoint): GeocodeResult? = 
        withContext(Dispatchers.IO) {
        try {
            val url = "https://nominatim.openstreetmap.org/reverse?" +
                    "lat=${location.latitude}&" +
                    "lon=${location.longitude}&" +
                    "format=json&" +
                    "addressdetails=1"
            
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "YourAppName/1.0")
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                val item = JSONObject(responseBody)
                GeocodeResult(
                    displayName = item.getString("display_name"),
                    name = item.optString("name", ""),
                    latitude = item.getDouble("lat"),
                    longitude = item.getDouble("lon"),
                    type = item.optString("type", ""),
                    address = item.optJSONObject("address")?.let { addr ->
                        Address(
                            road = addr.optString("road", ""),
                            city = addr.optString("city", ""),
                            state = addr.optString("state", ""),
                            country = addr.optString("country", "")
                        )
                    }
                )
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

/**
 * Data classes for routing and geocoding
 */
data class RouteResult(
    val distance: Double, // in kilometers
    val duration: Double, // in minutes
    val polyline: List<GeoPoint>,
    val steps: List<RouteStep> = emptyList()
)

data class RouteStep(
    val instruction: String,
    val distance: Double, // in kilometers
    val duration: Double, // in minutes
    val type: String // turn, depart, arrive, etc.
)

data class GeocodeResult(
    val displayName: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val type: String,
    val address: Address? = null
) {
    fun toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)
    
    fun toLocationItem(): LocationItem {
        return LocationItem(
            name = name.ifEmpty { displayName.split(",").firstOrNull() ?: displayName },
            address = displayName,
            isRecent = false
        )
    }
}

data class Address(
    val road: String,
    val city: String,
    val state: String,
    val country: String
) {
    override fun toString(): String {
        return listOf(road, city, state, country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
    }
}

