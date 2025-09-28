package com.example.backend


import com.example.backend.database.MongoDatabase

import com.example.backend.routes.*

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import kotlinx.serialization.json.Json

// Global MongoDB instance
val mongoDatabase = MongoDatabase()

fun main() {
    println("Starting backend server on http://0.0.0.0:8080")
    println("Your computer IP: 192.168.1.14")
    println("Backend will be accessible at: http://192.168.1.14:8080")
    
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
            coerceInputValues = true
        })
    }
    
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.AccessControlAllowOrigin)
        allowNonSimpleContentTypes = true
        anyHost() // In production, specify your Android app's origin
    }
    
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(HttpStatusCode.InternalServerError, "Internal Server Error: ${cause.message}")
        }
    }
    
    routing {
        // Root endpoint
        get("/") {
            call.respond(mapOf(
                "message" to "Driver Alert Backend API",
                "version" to "1.0.0",
                "status" to "running"
            ))
        }
        
        // Include auth routes
        authRoutes()
    }
}
