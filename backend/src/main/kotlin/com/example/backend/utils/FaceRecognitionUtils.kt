package com.example.backend.utils

import kotlin.math.sqrt

object FaceRecognitionUtils {
    
    /**
     * Calculate cosine similarity between two face embeddings
     */
    fun calculateCosineSimilarity(embedding1: List<Double>, embedding2: List<Double>): Double {
        if (embedding1.size != embedding2.size) {
            return 0.0
        }
        
        val dotProduct = embedding1.zip(embedding2) { a, b -> a * b }.sum()
        val norm1 = sqrt(embedding1.sumOf { it * it })
        val norm2 = sqrt(embedding2.sumOf { it * it })
        
        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0
        }
        
        return dotProduct / (norm1 * norm2)
    }
    
    /**
     * Normalize timestamp field to Unix timestamp in milliseconds
     */
    fun normalizeTimestamp(value: Any?): Long {
        return when (value) {
            null -> System.currentTimeMillis()
            is Long -> {
                // Check if it's in seconds (convert to milliseconds)
                if (value < 10000000000L) value * 1000 else value
            }
            is Int -> {
                // Check if it's in seconds (convert to milliseconds)
                if (value < 10000000000) value.toLong() * 1000 else value.toLong()
            }
            is String -> {
                try {
                    // Handle ISO format
                    val dt = java.time.Instant.parse(value.replace("Z", "+00:00"))
                    dt.toEpochMilli()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }
            }
            else -> System.currentTimeMillis()
        }
    }
    
    /**
     * Parse face embedding from JSON string stored in database
     */
    fun parseFaceEmbedding(embeddingData: String): List<Double>? {
        return try {
            // First check if it's a URL (like in your database)
            if (embeddingData.startsWith("http")) {
                // For now, return null since we can't fetch from URL
                // In production, you'd fetch the embedding from the URL
                println("Warning: Face embedding is stored as URL: $embeddingData")
                return null
            }
            
            // Check if it's already a JSON array string
            if (embeddingData.startsWith("[") && embeddingData.endsWith("]")) {
                // Try to parse as JSON array
                kotlinx.serialization.json.Json.decodeFromString<List<Double>>(embeddingData)
            } else {
                // Try to parse as regular JSON
                kotlinx.serialization.json.Json.decodeFromString<List<Double>>(embeddingData)
            }
        } catch (e: Exception) {
            println("Error parsing face embedding: ${e.message}")
            println("Embedding data: ${embeddingData.take(100)}...")
            null
        }
    }
    
    /**
     * Generate a mock embedding for testing purposes
     */
    fun generateMockEmbedding(): List<Double> {
        return (1..128).map { kotlin.random.Random.nextDouble(-1.0, 1.0) }
    }
}
