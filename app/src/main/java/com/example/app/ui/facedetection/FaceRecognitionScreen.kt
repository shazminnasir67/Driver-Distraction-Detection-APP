package com.example.app.ui.facedetection

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Shader
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Build
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.InstructionGray
import com.example.app.ui.theme.PrimaryNeon

@Composable
fun FaceRecognitionScreen(
    capturedBitmap: Bitmap,
    onBack: () -> Unit,
    onAuthenticationSuccess: (String) -> Unit = {}, // Driver name callback
    onRetry: () -> Unit = {} // Retry callback
) {
    val context = LocalContext.current
    val viewModel: FaceRecognitionViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    
    // Initialize repository and start authentication with delay
    LaunchedEffect(capturedBitmap) {
        viewModel.initializeRepository(context)
        viewModel.checkBackendConnection()
        
        // Add a small delay to show the scanning animation
        kotlinx.coroutines.delay(2000)
        viewModel.authenticateFace(capturedBitmap)
    }
    
    // Note: Do not auto-navigate on success; wait for user to press Continue
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Text(
                text = "Face Recognition",
                color = HeadingWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp, 16.dp),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Image holder (same ratio box as camera preview area)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp)
            ) {
                Image(
                    bitmap = capturedBitmap.asImageBitmap(),
                    contentDescription = "Captured Face",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .shadow(0.dp)
                        .graphicsLayer(
                            // Mirror horizontally to match front camera preview and scale down
                            scaleX = -1f,
                            scaleY = 1f
                        ),
                    contentScale = ContentScale.Crop
                )

                // Animated scan line overlay (only while processing)
                if (state.isProcessing) {
                    val transition = rememberInfiniteTransition(label = "scan-line")
                    val yOffset by transition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 2600, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "yOffset"
                    )
                    Canvas(modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(16.dp))
                    ) {
                        val bandThickness = 6.dp.toPx()
                        val tailLength = 96.dp.toPx()
                        val y = yOffset * size.height
                        val top = (y - tailLength).coerceAtLeast(0f)
                        val bottom = (y + bandThickness + tailLength).coerceAtMost(size.height)

                        // Gradient tail: transparent -> PrimaryNeon -> transparent
                        val neon = com.example.app.ui.theme.PrimaryNeon
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    neon.copy(alpha = 0.25f),
                                    neon.copy(alpha = 0.6f),
                                    neon.copy(alpha = 0.25f),
                                    Color.Transparent
                                ),
                                startY = top,
                                endY = bottom
                            ),
                            topLeft = androidx.compose.ui.geometry.Offset(0f, top),
                            size = androidx.compose.ui.geometry.Size(size.width, bottom - top)
                        )

                        // Core bright band
                        drawRect(
                            color = neon,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, y),
                            size = androidx.compose.ui.geometry.Size(size.width, bandThickness)
                        )
                    }
                }

                // Dimmed overlay dialogs for success/error
                if (state.isAuthenticated || state.errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.7f))
                    ) {
                        val isSuccess = state.isAuthenticated
                        val title = if (isSuccess) "Face Verified" else "Face Not Detected"
                        val message = if (isSuccess) {
                            "Identity confirmed. Real-time drowsiness monitoring is now active. You're ready to start your trip safely."
                        } else {
                            "We couldn't verify your identity. Please ensure your face is fully visible and well-lit for accurate recognition."
                        }
                        val icon = if (isSuccess) R.drawable.solid_check else R.drawable.warning_rounded

                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(16.dp))
                                .background(HeadingWhite)
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = icon),
                                contentDescription = null,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = title,
                                color = Color(0xFF111111),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = message,
                                color = Color(0xFF5B5B5B),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    if (isSuccess) {
                                        // CRITICAL: Clean up ALL resources BEFORE navigation
                                        viewModel.resetState() // This now calls repository?.cleanup()
                                        
                                        // Use Main dispatcher for UI navigation
                                        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
                                            kotlinx.coroutines.delay(100)
                                            onAuthenticationSuccess("${state.driver?.first_name} ${state.driver?.last_name}")
                                        }
                                    } else {
                                        // Reset state and go back to face detection screen
                                        viewModel.resetState()
                                        onBack()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSuccess) PrimaryNeon else Color(0xFF111111),
                                    contentColor = if (isSuccess) Color(0xFF111111) else HeadingWhite
                                ),
                                shape = RoundedCornerShape(28.dp)
                            ) {
                                Text(text = if (isSuccess) "Continue" else "Retry", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            // Instruction text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp, 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.info_outlined),
                    contentDescription = "Info",
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Please wait while we verify your face from our database." ,
                    color = InstructionGray,
                    fontSize = 16.sp
                )
            }

            // Back button (always Cancel)
            Button(
                onClick = { onBack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .height(46.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.app.ui.theme.DisabledGray.copy(alpha = 0.72f),
                    contentColor = HeadingWhite
                ),
                enabled = !(state.isAuthenticated || state.errorMessage != null),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = "Cancel",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun FaceRecognitionStatusOverlay(
    state: FaceRecognitionState,
    modifier: Modifier = Modifier
) {
    // Deprecated overlay UI kept for reference; now dialogs handle result states.
}
