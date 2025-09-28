package com.example.backend

import com.example.backend.database.MongoDatabase

fun main() {
    println("Testing MongoDB connection...")
    
    try {
        val mongoDatabase = MongoDatabase()
        
        // Test connection by counting documents
        val count = mongoDatabase.driversCollection.countDocuments()
        println("✅ MongoDB connection successful!")
        println("📊 Found $count drivers in the database")
        
        // Test fetching one document to verify structure
        val sampleDriver = mongoDatabase.driversCollection.find().first()
        if (sampleDriver != null) {
            println("📋 Sample driver structure:")
            sampleDriver.forEach { key, value ->
                println("   $key: $value")
            }
        }
        
        mongoDatabase.close()
        println("✅ Connection test completed successfully!")
        
    } catch (e: Exception) {
        println("❌ MongoDB connection failed: ${e.message}")
        e.printStackTrace()
    }
}
