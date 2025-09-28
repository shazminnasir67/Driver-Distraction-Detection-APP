package com.example.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.app.data.api.ApiService
import com.example.app.data.models.AuthenticationResponse
import com.example.app.data.models.Driver
import com.example.app.ml.FaceEmbeddingExtractor

class FaceRecognitionRepository(private val context: Context) {
    
    private val apiService = ApiService()
    private val faceEmbeddingExtractor = FaceEmbeddingExtractor(context)
    
    suspend fun authenticateFace(faceBitmap: Bitmap): AuthenticationResponse {
        return try {
            // Extract face embedding (now async)
            val embedding = faceEmbeddingExtractor.extractEmbedding(faceBitmap)
            
            if (embedding == null) {
                return AuthenticationResponse(
                    success = false,
                    message = "Failed to extract face embedding"
                )
            }
            
            // Debug: Print embedding info
            println("Android - Sending embedding with ${embedding.size} dimensions")
            println("Android - First 5 values: ${embedding.take(5)}")
            println("Android - Embedding range: ${embedding.minOrNull()} to ${embedding.maxOrNull()}")
            
            // Send to backend for authentication
            apiService.authenticateDriver(embedding)
            
        } catch (e: Exception) {
            println("Android - Authentication error: ${e.message}")
            AuthenticationResponse(
                success = false,
                message = "Authentication failed: ${e.message}"
            )
        }
    }
    
    suspend fun checkBackendHealth(): Boolean {
        return try {
            val response = apiService.healthCheck()
            println("Backend health check successful: ${response.data}")
            true // If we get a response without exception, backend is healthy
        } catch (e: Exception) {
            println("Backend health check failed: ${e.message}")
            false
        }
    }
    
    suspend fun testConnection(): String {
        return try {
            val response = apiService.healthCheck()
            "Backend connected successfully: ${response.data}"
        } catch (e: Exception) {
            "Connection failed: ${e.message}"
        }
    }
    
    fun cleanup() {
        apiService.close()
        faceEmbeddingExtractor.close()
    }
}
