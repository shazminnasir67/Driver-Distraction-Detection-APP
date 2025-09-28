package com.example.app.data.api

import com.example.app.data.models.AuthenticationRequest
import com.example.app.data.models.AuthenticationResponse
import com.example.app.data.models.HealthResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class ApiService {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
                coerceInputValues = true
                encodeDefaults = true
            })
        }
        engine {
            connectTimeout = 10000
            socketTimeout = 10000
        }
    }
    
    // Change this to your backend URL
    private val baseUrl = "http://192.168.1.14:8080" // Your computer's actual IP for external device
    // For Android emulator: "http://10.0.2.2:8080"
    
    suspend fun healthCheck(): HealthResponse {
        try {
            val response: HttpResponse = client.get("$baseUrl/api/health")
            println("Health check response status: ${response.status}")
            return response.body()
        } catch (e: Exception) {
            println("Health check failed: ${e.message}")
            throw Exception("Cannot connect to backend: ${e.message}")
        }
    }
    
    suspend fun authenticateDriver(faceEmbedding: List<Double>): AuthenticationResponse {
        try {
            val response: HttpResponse = client.post("$baseUrl/api/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(AuthenticationRequest(faceEmbedding))
            }
            println("Authentication response status: ${response.status}")
            return response.body()
        } catch (e: Exception) {
            println("Authentication failed: ${e.message}")
            throw Exception("Authentication request failed: ${e.message}")
        }
    }
    
    fun close() {
        try {
            client.close()
        } catch (e: Exception) {
            // Silent cleanup
        }
    }
}
