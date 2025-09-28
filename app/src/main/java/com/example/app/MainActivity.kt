package com.example.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.util.Log
import com.example.app.ui.theme.APPTheme
import com.example.app.ui.main.MainScreen
// Commented out for UI development
// import com.example.app.ui.onboarding.OnboardingScreen1
// import com.example.app.ui.onboarding.OnboardingScreen2
// import com.example.app.ui.facedetection.FaceDetectionScreen
// import com.example.app.ui.facedetection.FaceRecognitionScreen
// import com.example.app.ui.facedetection.FaceCaptureHolder
import android.graphics.Bitmap

class MainActivity : ComponentActivity() {
    
    // Commented out for UI development
    // Activity result launcher for face detection
    // private val faceDetectionLauncher = registerForActivityResult(
    //     ActivityResultContracts.StartActivityForResult()
    // ) { result ->        
    //     if (result.resultCode == FaceDetectionActivity.RESULT_AUTHENTICATION_SUCCESS) {
    //         val driverName = result.data?.getStringExtra(FaceDetectionActivity.EXTRA_DRIVER_NAME)
    //         
    //         // Navigate to home screen in a clean state
    //         runOnUiThread {
    //             navigateToHome()
    //         }
    //     }
    // }
    
    private lateinit var mainNavController: androidx.navigation.NavHostController
    
    private fun navigateToHome() {
        mainNavController.navigate("home_root") {
            launchSingleTop = true
            popUpTo(mainNavController.graph.startDestinationId) {
                inclusive = true
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Prevent window focus issues
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )
        
        setContent {
            APPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    mainNavController = navController // Store reference for later use

                    NavHost(
                        navController = navController,
                        startDestination = "home_root" // Changed to start directly with home for UI development
                    ) {
                        // Commented out for UI development
                        // Main Screen - Fade Through animation when coming from onboarding
                        // composable(
                        //     route = "main",
                        //     enterTransition = {
                        //         fadeIn(
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     exitTransition = {
                        //         fadeOut(
                        //             animationSpec = tween(
                        //                 durationMillis = 200,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     }
                        // ) {
                        //     MainScreen(
                        //         onGetStarted = { navController.navigate("onboarding1") }
                        //     )
                        // }
                        
                        // Commented out for UI development
                        // Onboarding Screen 1 - Shared Axis (X) animation
                        // composable(
                        //     route = "onboarding1",
                        //     enterTransition = {
                        //         slideInHorizontally(
                        //             initialOffsetX = { fullWidth -> fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 400,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeIn(
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     exitTransition = {
                        //         slideOutHorizontally(
                        //             targetOffsetX = { fullWidth -> -fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeOut(
                        //             animationSpec = tween(
                        //                 durationMillis = 200,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     popEnterTransition = {
                        //         slideInHorizontally(
                        //             initialOffsetX = { fullWidth -> -fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 400,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeIn(
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     popExitTransition = {
                        //         slideOutHorizontally(
                        //             targetOffsetX = { fullWidth -> fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeOut(
                        //             animationSpec = tween(
                        //                 durationMillis = 200,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     }
                        // ) {
                        //     OnboardingScreen1(
                        //         onNext = { navController.navigate("onboarding2") },
                        //         onSkip = { navController.navigate("main") }
                        //     )
                        // }
                        
                        // Commented out for UI development
                        // Onboarding Screen 2 - Shared Axis (X) animation
                        // composable(
                        //     route = "onboarding2",
                        //     enterTransition = {
                        //         slideInHorizontally(
                        //             initialOffsetX = { fullWidth -> fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 400,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeIn(
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     exitTransition = {
                        //         slideOutHorizontally(
                        //             targetOffsetX = { fullWidth -> -fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeOut(
                        //             animationSpec = tween(
                        //                 durationMillis = 200,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     popEnterTransition = {
                        //         slideInHorizontally(
                        //             initialOffsetX = { fullWidth -> -fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 400,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeIn(
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     },
                        //     popExitTransition = {
                        //         slideOutHorizontally(
                        //             targetOffsetX = { fullWidth -> fullWidth },
                        //             animationSpec = tween(
                        //                 durationMillis = 300,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         ) + fadeOut(
                        //             animationSpec = tween(
                        //                 durationMillis = 200,
                        //                 easing = FastOutSlowInEasing
                        //             )
                        //         )
                        //     }
                        // ) {
                        //     OnboardingScreen2(
                        //         onNext = { 
                        //             val intent = Intent(this@MainActivity, FaceDetectionActivity::class.java)
                        //             faceDetectionLauncher.launch(intent)
                        //         },
                        //         onSkip = { 
                        //             val intent = Intent(this@MainActivity, FaceDetectionActivity::class.java)
                        //             faceDetectionLauncher.launch(intent)
                        //         }
                        //     )
                        // }
                        
                        // Home Root with bottom navigation
                        composable(
                            route = "home_root",
                            enterTransition = {
                                fadeIn(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            },
                            exitTransition = {
                                fadeOut(
                                    animationSpec = tween(
                                        durationMillis = 200,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        ) {
                            com.example.app.ui.home.HomeRoot()
                        }
                    }
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
    }
    
    override fun onPause() {
        super.onPause()
    }
    
    override fun onStop() {
        super.onStop()
    }
    
    override fun onDestroy() {
        super.onDestroy()
    }
}
