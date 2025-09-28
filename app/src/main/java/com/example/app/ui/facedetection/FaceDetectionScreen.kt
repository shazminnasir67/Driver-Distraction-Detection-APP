package com.example.app.ui.facedetection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalContext
import android.os.Build
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.camera.view.PreviewView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import com.example.app.R
import com.example.app.ui.theme.DisabledGray
import com.example.app.ui.theme.PrimaryNeon
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.InstructionGray
import com.example.app.ui.theme.ParagraphGray
import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.ui.graphics.asComposeRenderEffect

@Composable
fun FaceDetectionScreen(
    onBackToMain: () -> Unit,
    onNavigateToRecognition: (android.graphics.Bitmap) -> Unit
) {
    val viewModel: FaceDetectionViewModel = viewModel()
    val faceDetectionState by viewModel.faceDetectionState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Check camera permission
    val hasCameraPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startFaceDetection()
        }
    }

    // Start face detection when screen is displayed
    LaunchedEffect(Unit) {
        if (hasCameraPermission) {
            viewModel.startFaceDetection()
        } else {
            // Request camera permission
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Ensure camera resources are released when leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopFaceDetection()
        }
    }

    // Recognition transition after 10s from capture
    LaunchedEffect(faceDetectionState.hasCaptured) {
        if (faceDetectionState.hasCaptured) {
            val captured = faceDetectionState.capturedBitmap
            if (captured != null) {
                // Stop camera before navigation to prevent surface issues
                viewModel.stopFaceDetection()
                kotlinx.coroutines.delay(300) // Longer delay for complete cleanup
                onNavigateToRecognition(captured)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark) // Using theme background color
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header - Centered
            Text(
                text = "Face Detection",
                color = HeadingWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp, 16.dp),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            // Camera View or Captured Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp)
            ) {
                run {
                    // Camera Preview
                    if (hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = viewModel.initializeCamera(ctx)
                                previewView
                            },
                            update = { previewView ->
                                viewModel.bindToLifecycle(lifecycleOwner, previewView)
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        // Placeholder when no permission
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.3f))
                                .clip(RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Camera Preview",
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        }
                    }
                }


                // Permission request message
                if (!hasCameraPermission) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(
                                Color.Black.copy(alpha = 0.8f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Camera Permission Required",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "This app needs camera access for face detection. Please grant permission when prompted.",
                                color = Color.White,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryNeon,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("Grant Permission")
                            }
                        }
                    }
                }

                // Status Overlay
                if (faceDetectionState.isCameraReady) {
                    FaceDetectionStatusOverlay(
                        isDetected = faceDetectionState.isFaceDetected,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp)
                    )
                }

                // Face Bounding Box Overlay (during detection)
                if (faceDetectionState.isCameraReady && faceDetectionState.faceBoundingBox != null) {
                    FaceBoundingBoxOverlay(
                        boundingBox = faceDetectionState.faceBoundingBox!!,
                        imageWidth = faceDetectionState.imageWidth,
                        imageHeight = faceDetectionState.imageHeight,
                        modifier = Modifier.fillMaxSize(),
                        isValid = faceDetectionState.isFaceDetected
                    )
                }
            }

            // Info Text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp, 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.info_outlined),
                    contentDescription = "Info",
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = when {
                        !faceDetectionState.isCameraReady -> "Initializing camera..."
                        faceDetectionState.isFacePresent && !faceDetectionState.isFaceDetected -> "Center your face inside the guide."
                        faceDetectionState.isFaceDetected -> "Perfect! Keep still while we capture your face."
                        else -> "Position your face in the center, ensure good lighting, and look straight at the camera."
                    },
                    color = InstructionGray,
                    fontSize = 16.sp
                )
            }

            // Cancel Button
            Button(
                onClick = onBackToMain,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .height(46.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DisabledGray.copy(alpha = 0.72f) ,
                    contentColor = HeadingWhite
                ),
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
fun FaceDetectionStatusOverlay(
    isDetected: Boolean,
    modifier: Modifier = Modifier
) {
    // Glassmorphism effect
    Box(
        modifier = modifier
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(24.dp)
            )
            .graphicsLayer {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    renderEffect = RenderEffect
                        .createBlurEffect(24f, 24f, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
            }


            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        HeadingWhite.copy(alpha = 0.14f),
                        HeadingWhite.copy(alpha = 0.06f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = HeadingWhite.copy(alpha = 0.2f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 24.dp, vertical = 10.dp)
    )
    {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Status Icon - No background color
            Image(
                painter = painterResource(
                    id = if (isDetected) R.drawable.check_one else R.drawable.cross_circle_outline
                ),
                contentDescription = if (isDetected) "Face Detected" else "Face Not Detected",
                modifier = Modifier.size(20.dp)
            )

            // Status Text
            Text(
                text = if (isDetected) "Face Detected" else "Face Not Detected",
                color = HeadingWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// FaceRecognitionStatusOverlay is defined in FaceRecognitionScreen.kt
@Composable
fun FaceBoundingBoxOverlay(
    boundingBox: android.graphics.Rect,
    imageWidth: Int,
    imageHeight: Int,
    modifier: Modifier = Modifier,
    isValid: Boolean = true
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Get canvas (PreviewView) dimensions
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Ratios for scaling
            val imageRatio = imageWidth.toFloat() / imageHeight.toFloat()
            val viewRatio = canvasWidth / canvasHeight

            val scale: Float
            val offsetX: Float
            val offsetY: Float

            if (viewRatio > imageRatio) {
                // Black bars left/right → scale by height
                scale = canvasHeight / imageHeight
                offsetX = (canvasWidth - imageWidth * scale) / 2f
                offsetY = 0f
            } else {
                // Black bars top/bottom → scale by width
                scale = canvasWidth / imageWidth
                offsetX = 0f
                offsetY = (canvasHeight - imageHeight * scale) / 2f
            }

            // Enlarge bounding box in image space, then map to view
            val expandFactor = 1.5f // 20% larger
            val bbLeftImg = boundingBox.left.toFloat()
            val bbTopImg = boundingBox.top.toFloat()
            val bbRightImg = boundingBox.right.toFloat()
            val bbBottomImg = boundingBox.bottom.toFloat()

            val bbCenterX = (bbLeftImg + bbRightImg) / 2f
            val bbCenterY = (bbTopImg + bbBottomImg) / 2f
            val bbWidth = (bbRightImg - bbLeftImg) * expandFactor
            val bbHeight = (bbBottomImg - bbTopImg) * expandFactor

            val expandedLeftImg = (bbCenterX - bbWidth / 2f).coerceAtLeast(0f)
            val expandedTopImg = (bbCenterY - bbHeight / 2f).coerceAtLeast(0f)
            val expandedRightImg = (bbCenterX + bbWidth / 2f).coerceAtMost(imageWidth.toFloat())
            val expandedBottomImg = (bbCenterY + bbHeight / 2f).coerceAtMost(imageHeight.toFloat())

            // Apply scaling + offset to expanded box
            var left = expandedLeftImg * scale + offsetX
            val top = expandedTopImg * scale + offsetY
            var right = expandedRightImg * scale + offsetX
            val bottom = expandedBottomImg * scale + offsetY

            // ✅ Flip horizontally for front camera
            val flippedLeft = canvasWidth - right
            val flippedRight = canvasWidth - left
            left = flippedLeft
            right = flippedRight

            // Rounded rectangle path
            val path = androidx.compose.ui.graphics.Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = left,
                        top = top,
                        right = right,
                        bottom = bottom,
                        radiusX = 16.dp.toPx(),
                        radiusY = 16.dp.toPx()
                    )
                )
            }

            // Draw dashed neon rectangle
            drawPath(
                path = path,
                color = if (isValid) PrimaryNeon else Color.Red,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 4.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(20f, 10f), 0f
                    )
                )
            )
        }
    }
}

