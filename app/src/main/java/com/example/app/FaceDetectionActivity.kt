package com.example.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.app.ui.theme.APPTheme
import com.example.app.ui.facedetection.FaceDetectionScreen
import com.example.app.ui.facedetection.FaceRecognitionScreen
import com.example.app.ui.facedetection.FaceCaptureHolder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.graphics.Bitmap

class FaceDetectionActivity : ComponentActivity() {
    
    companion object {
        const val RESULT_AUTHENTICATION_SUCCESS = 100
        const val EXTRA_DRIVER_NAME = "driver_name"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            APPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "face_detection"
                    ) {
                        // Face Detection Screen
                        composable(route = "face_detection") {
                            FaceDetectionScreen(
                                onBackToMain = { 
                                    finish() // Close this activity and return to MainActivity
                                },
                                onNavigateToRecognition = { bmp: Bitmap ->
                                    FaceCaptureHolder.bitmap = bmp
                                    navController.navigate("face_recognition")
                                }
                            )
                        }

                        // Face Recognition Screen
                        composable(route = "face_recognition") {
                            val bmp = FaceCaptureHolder.bitmap
                            if (bmp != null) {
                                FaceRecognitionScreen(
                                    capturedBitmap = bmp,
                                    onBack = {
                                        FaceCaptureHolder.bitmap = null
                                        navController.popBackStack()
                                    },
                                    onAuthenticationSuccess = { driverName ->
                                        // Clear all face detection resources immediately
                                        FaceCaptureHolder.bitmap?.recycle()
                                        FaceCaptureHolder.bitmap = null
                                        
                                        // Return result to MainActivity
                                        val resultIntent = Intent().apply {
                                            putExtra(EXTRA_DRIVER_NAME, driverName)
                                        }
                                        setResult(RESULT_AUTHENTICATION_SUCCESS, resultIntent)
                                        finish() // Close this activity completely
                                    }
                                )
                            } else {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
    
    override fun onDestroy() {
        // Force cleanup of any remaining resources
        FaceCaptureHolder.bitmap?.recycle()
        FaceCaptureHolder.bitmap = null
        super.onDestroy()
    }
}