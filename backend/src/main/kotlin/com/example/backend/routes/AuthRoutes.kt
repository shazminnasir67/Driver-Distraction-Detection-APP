package com.example.backend.routes

import com.example.backend.mongoDatabase
import com.example.backend.models.*
import com.example.backend.utils.FaceRecognitionUtils
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.bson.Document

fun Route.authRoutes() {
    route("/api") {
        
        // Health check endpoint
        get("/health") {
            call.respond(
                HealthResponse(
                    success = true,
                    data = "Backend service is running",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        
        // Test face authentication endpoint with mock data
        post("/auth/login/test") {
            try {
                val request = call.receive<AuthenticationRequest>()
                
                // Generate mock driver data for testing
                val mockDriver = Driver(
                    _id = "681f5a6eabb34c8434d551e4",
                    user_id = "c1855b64-7fdc-4d17-b479-6ce5624f5262",
                    fleet_manager_id = "dd255d70-4dce-4368-bf1f-553b9591ad55",
                    first_name = "Adeel",
                    last_name = "Shaikh",
                    email = "driver1@example.com",
                    phone = "+923000004001",
                    license_number = "379973287",
                    username = "adeelsheikh748",
                    account_status = "Active",
                    face_embedding_url = "mock_embedding",
                    created_at = System.currentTimeMillis(),
                    updated_at = System.currentTimeMillis(),
                    last_login = System.currentTimeMillis()
                )
                
                // Calculate mock similarity
                val mockEmbedding = FaceRecognitionUtils.generateMockEmbedding()
                val similarity = FaceRecognitionUtils.calculateCosineSimilarity(request.face_embedding, mockEmbedding)
                
                call.respond(
                    AuthenticationResponse(
                        success = true,
                        driver = mockDriver,
                        confidence = similarity,
                        message = "Test authentication successful"
                    )
                )
                
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    AuthenticationResponse(
                        success = false,
                        message = "Test authentication failed: ${e.message}"
                    )
                )
            }
        }
        
        // Face authentication endpoint
        post("/auth/login") {
            try {
                val request = call.receive<AuthenticationRequest>()
                
                // Get all active drivers
                val activeDrivers = mongoDatabase.driversCollection
                    .find(Document("account_status", "Active"))
                    .toList()
                
                var bestMatch: Document? = null
                var bestSimilarity = 0.0
                val threshold = 0.1 // Very low threshold for testing
                
                println("Processing ${activeDrivers.size} active drivers...")
                println("Received embedding with ${request.face_embedding.size} dimensions")
                println("First 5 values: ${request.face_embedding.take(5)}")
                
                // Save received embedding to file for debugging
                val embeddingFile = java.io.File("received_embedding.txt")
                embeddingFile.writeText("Received Face Embedding (${request.face_embedding.size} dimensions):\n")
                embeddingFile.appendText(request.face_embedding.joinToString(", "))
                embeddingFile.appendText("\n\nRange: ${request.face_embedding.minOrNull()} to ${request.face_embedding.maxOrNull()}")
                println("Saved received embedding to: ${embeddingFile.absolutePath}")
                
                for (driverDoc in activeDrivers) {
                    try {
                        val embeddingData = driverDoc.getString("face_embedding_url")
                        val userId = driverDoc.getString("user_id")
                        
                        println("Processing driver: $userId")
                        println("Embedding data type: ${if (embeddingData.startsWith("http")) "URL" else "ARRAY"}")
                        
                        val driverEmbedding = FaceRecognitionUtils.parseFaceEmbedding(embeddingData)
                        
                        if (driverEmbedding != null) {
                            println("Successfully parsed embedding with ${driverEmbedding.size} dimensions")
                            
                            // Save database embedding to file for comparison
                            val dbEmbeddingFile = java.io.File("database_embedding_$userId.txt")
                            dbEmbeddingFile.writeText("Database Embedding for Driver: $userId (${driverEmbedding.size} dimensions)\n")
                            dbEmbeddingFile.appendText(driverEmbedding.joinToString(", "))
                            dbEmbeddingFile.appendText("\n\nRange: ${driverEmbedding.minOrNull()} to ${driverEmbedding.maxOrNull()}")
                            println("Saved database embedding to: ${dbEmbeddingFile.absolutePath}")
                            
                            val similarity = FaceRecognitionUtils.calculateCosineSimilarity(
                                request.face_embedding,
                                driverEmbedding
                            )
                            
                            println("Similarity for $userId: $similarity")
                            println("Embedding comparison:")
                            println("  Received: ${request.face_embedding.take(10)}...")
                            println("  Database: ${driverEmbedding.take(10)}...")
                            
                            if (similarity > bestSimilarity && similarity >= threshold) {
                                bestSimilarity = similarity
                                bestMatch = driverDoc
                                println("New best match: $userId with similarity: $similarity")
                            }
                        } else {
                            println("Could not parse embedding for driver: $userId")
                            println("Raw embedding data: ${embeddingData?.take(100)}...")
                        }
                    } catch (e: Exception) {
                        println("Error parsing embedding for driver ${driverDoc.getString("user_id")}: ${e.message}")
                        e.printStackTrace()
                        continue
                    }
                }
                
                if (bestMatch != null) {
                    // Update last login
                    mongoDatabase.driversCollection.updateOne(
                        Document("user_id", bestMatch.getString("user_id")),
                        Document("\$set", Document(mapOf(
                            "last_login" to System.currentTimeMillis(),
                            "updated_at" to System.currentTimeMillis()
                        )))
                    )
                    
                    // Convert Document to Driver
                    val driver = Driver(
                        _id = bestMatch.getObjectId("_id").toString(),
                        user_id = bestMatch.getString("user_id") ?: "",
                        fleet_manager_id = bestMatch.getString("fleet_manager_id") ?: "",
                        first_name = bestMatch.getString("first_name") ?: "",
                        last_name = bestMatch.getString("last_name") ?: "",
                        email = bestMatch.getString("email") ?: "",
                        phone = bestMatch.getString("phone") ?: "",
                        license_number = bestMatch.getString("license_number") ?: "",
                        username = bestMatch.getString("username") ?: "",
                        account_status = bestMatch.getString("account_status") ?: "",
                        face_embedding_url = bestMatch.getString("face_embedding_url") ?: "",
                        created_at = FaceRecognitionUtils.normalizeTimestamp(bestMatch.get("created_at")),
                        updated_at = FaceRecognitionUtils.normalizeTimestamp(bestMatch.get("updated_at")),
                        last_login = FaceRecognitionUtils.normalizeTimestamp(bestMatch.get("last_login"))
                    )
                    
                    call.respond(
                        AuthenticationResponse(
                            success = true,
                            driver = driver,
                            confidence = bestSimilarity,
                            message = "Authentication successful"
                        )
                    )
                } else {
                    // Save summary of all similarities for debugging
                    val summaryFile = java.io.File("authentication_summary.txt")
                    summaryFile.writeText("Face Authentication Summary\n")
                    summaryFile.appendText("========================\n\n")
                    summaryFile.appendText("Received embedding: ${request.face_embedding.size} dimensions\n")
                    summaryFile.appendText("Processed ${activeDrivers.size} drivers\n")
                    summaryFile.appendText("Threshold: $threshold\n")
                    summaryFile.appendText("Best similarity found: $bestSimilarity\n")
                    summaryFile.appendText("Result: No matching driver found\n\n")
                    summaryFile.appendText("All embeddings saved to individual files for comparison.\n")
                    println("Saved authentication summary to: ${summaryFile.absolutePath}")
                    
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        AuthenticationResponse(
                            success = false,
                            message = "No matching driver found (best similarity: $bestSimilarity, threshold: $threshold)"
                        )
                    )
                }
                
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    AuthenticationResponse(
                        success = false,
                        message = "Authentication failed: ${e.message}"
                    )
                )
            }
        }
        
        // Get all active drivers
        get("/drivers/active") {
            try {
                val drivers = mongoDatabase.driversCollection
                    .find(Document("account_status", "Active"))
                    .toList()
                
                val driverList = drivers.map { driverDoc ->
                    Driver(
                        _id = driverDoc.getObjectId("_id").toString(),
                        user_id = driverDoc.getString("user_id") ?: "",
                        fleet_manager_id = driverDoc.getString("fleet_manager_id") ?: "",
                        first_name = driverDoc.getString("first_name") ?: "",
                        last_name = driverDoc.getString("last_name") ?: "",
                        email = driverDoc.getString("email") ?: "",
                        phone = driverDoc.getString("phone") ?: "",
                        license_number = driverDoc.getString("license_number") ?: "",
                        username = driverDoc.getString("username") ?: "",
                        account_status = driverDoc.getString("account_status") ?: "",
                        face_embedding_url = driverDoc.getString("face_embedding_url") ?: "",
                        created_at = FaceRecognitionUtils.normalizeTimestamp(driverDoc.get("created_at")),
                        updated_at = FaceRecognitionUtils.normalizeTimestamp(driverDoc.get("updated_at")),
                        last_login = FaceRecognitionUtils.normalizeTimestamp(driverDoc.get("last_login"))
                    )
                }
                
                call.respond(
                    DriversResponse(
                        success = true,
                        data = driverList
                    )
                )
                
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    DriversResponse(
                        success = false,
                        data = emptyList(),
                        message = "Failed to fetch active drivers: ${e.message}"
                    )
                )
            }
        }
        
        // Update last login
        put("/drivers/last-login") {
            try {
                val request = call.receive<UpdateLoginRequest>()
                
                val result = mongoDatabase.driversCollection.updateOne(
                    Document("user_id", request.user_id),
                    Document("\$set", Document(mapOf(
                        "last_login" to System.currentTimeMillis(),
                        "updated_at" to System.currentTimeMillis()
                    )))
                )
                
                val success = result.modifiedCount > 0
                
                call.respond(
                    UpdateLoginResponse(
                        success = success,
                        data = success
                    )
                )
                
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    UpdateLoginResponse(
                        success = false,
                        data = false,
                        message = "Failed to update last login: ${e.message}"
                    )
                )
            }
        }
    }
}
