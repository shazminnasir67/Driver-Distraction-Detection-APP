package com.example.backend.models

import kotlinx.serialization.Serializable

@Serializable
data class Driver(
    val _id: String,
    val user_id: String,
    val fleet_manager_id: String,
    val first_name: String,
    val last_name: String,
    val email: String,
    val phone: String,
    val license_number: String,
    val username: String,
    val account_status: String,
    val face_embedding_url: String,
    val created_at: Long,
    val updated_at: Long,
    val last_login: Long? = null
)

@Serializable
data class AuthenticationRequest(
    val face_embedding: List<Double>
)

@Serializable
data class AuthenticationResponse(
    val success: Boolean,
    val driver: Driver? = null,
    val confidence: Double? = null,
    val message: String
)

@Serializable
data class DriversResponse(
    val success: Boolean,
    val data: List<Driver>,
    val message: String? = null
)

@Serializable
data class UpdateLoginRequest(
    val user_id: String
)

@Serializable
data class UpdateLoginResponse(
    val success: Boolean,
    val data: Boolean,
    val message: String? = null
)

@Serializable
data class HealthResponse(
    val success: Boolean,
    val data: String,
    val timestamp: Long
)
