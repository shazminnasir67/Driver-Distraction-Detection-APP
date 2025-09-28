package com.example.app.ui.facedetection

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.models.AuthenticationResponse
import com.example.app.data.models.Driver
import com.example.app.data.repository.FaceRecognitionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FaceRecognitionState(
    val isProcessing: Boolean = false,
    val isAuthenticated: Boolean = false,
    val authenticationResult: AuthenticationResponse? = null,
    val errorMessage: String? = null,
    val driver: Driver? = null
)

class FaceRecognitionViewModel : ViewModel() {
    
    private val _state = MutableStateFlow(FaceRecognitionState())
    val state: StateFlow<FaceRecognitionState> = _state.asStateFlow()
    
    private var repository: FaceRecognitionRepository? = null
    
    fun initializeRepository(context: Context) {
        repository = FaceRecognitionRepository(context)
    }
    
    fun authenticateFace(capturedBitmap: Bitmap) {
        val repo = repository ?: return
        
        _state.value = _state.value.copy(
            isProcessing = true,
            errorMessage = null
        )
        
        viewModelScope.launch {
            try {
                val result = repo.authenticateFace(capturedBitmap)
                
                _state.value = _state.value.copy(
                    isProcessing = false,
                    isAuthenticated = result.success,
                    authenticationResult = result,
                    driver = result.driver,
                    errorMessage = if (!result.success) result.message else null
                )
                
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isProcessing = false,
                    errorMessage = "Authentication failed: ${e.message}"
                )
            }
        }
    }
    
    fun checkBackendConnection() {
        val repo = repository ?: return
        
        viewModelScope.launch {
            try {
                val connectionMessage = repo.testConnection()
                println("Backend connection test: $connectionMessage")
                
                val isHealthy = repo.checkBackendHealth()
                if (!isHealthy) {
                    _state.value = _state.value.copy(
                        errorMessage = "Server is down. Please try again later."
                    )
                } else {
                    println("Backend connection successful!")
                }
            } catch (e: Exception) {
                println("Backend connection error: ${e.message}")
                _state.value = _state.value.copy(
                    errorMessage = "Server is down. Please try again later."
                )
            }
        }
    }
    
    fun resetState() {
        // Force cleanup of ML resources BEFORE clearing state
        repository?.cleanup()
        
        _state.value = FaceRecognitionState()
    }
    
    fun retryAuthentication(faceBitmap: Bitmap) {
        resetState()
        authenticateFace(faceBitmap)
    }
    
    override fun onCleared() {
        super.onCleared()
        repository?.cleanup()
    }
}
