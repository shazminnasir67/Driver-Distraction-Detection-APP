package com.example.backend.database

import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import org.bson.Document

class MongoDatabase {
    private val mongoUri = "mongodb+srv://alviawan97:SMSzRZrR6nsUSwyV@cluster0.syz8muv.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0"
    
    private val client: MongoClient = MongoClients.create(mongoUri)
    private val database: MongoDatabase = client.getDatabase("distract_alert")
    val driversCollection: MongoCollection<Document> = database.getCollection("drivers")
    
    fun close() {
        client.close()
    }
}
