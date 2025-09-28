package com.example.app.ui.facedetection

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facedetector.FaceDetector
import com.google.mediapipe.tasks.vision.facedetector.FaceDetectorResult

data class FaceDetectionState(
    val isFaceDetected: Boolean = false,
    val isFacePresent: Boolean = false,
    val isProcessing: Boolean = false,
    val isCameraReady: Boolean = false,
    val faceBoundingBox: Rect? = null,   // ✅ back to Rect
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val hasCaptured: Boolean = false,
    val capturedBitmap: Bitmap? = null
)

class FaceDetectionViewModel : ViewModel() {
    private val _faceDetectionState = MutableStateFlow(FaceDetectionState())
    val faceDetectionState: StateFlow<FaceDetectionState> = _faceDetectionState.asStateFlow()
    
    private var camera: Camera? = null
    private var imageAnalyzer: ImageAnalysis? = null
    private var mediaPipeDetector: FaceDetector? = null
    @Volatile private var lastFrame: Bitmap? = null
    private var lastValidBox: Rect? = null
    private var stableStartTimeMs: Long = 0L
    private var cameraReadyAtMs: Long = 0L
    private var appContext: Context? = null

    fun initializeCamera(context: Context): PreviewView {
        ensureMediaPipeInitialized(context)
        // Keep application context for later unbind/cleanup
        appContext = context.applicationContext
        return PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    private fun ensureMediaPipeInitialized(context: Context) {
        if (mediaPipeDetector != null) return
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("face_detection_short_range.tflite")
            .build()
        val options = com.google.mediapipe.tasks.vision.facedetector.FaceDetector.FaceDetectorOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setMinDetectionConfidence(0.5f)
            .setResultListener { result: FaceDetectorResult, _ ->
                handleMediaPipeResult(result)
            }
            .setErrorListener { e ->
                e.printStackTrace()
                _faceDetectionState.value = _faceDetectionState.value.copy(
                    isFaceDetected = false,
                    isProcessing = false
                )
            }
            .build()
        mediaPipeDetector = FaceDetector.createFromOptions(context, options)
    }

    private fun isFaceValid(
        boundingBox: Rect,
        imageWidth: Int,
        imageHeight: Int
    ): Boolean {
        val faceWidth = boundingBox.width()
        val faceHeight = boundingBox.height()
        val minFaceSize = (minOf(imageWidth, imageHeight) * 0.35f).toInt()
        if (faceWidth < minFaceSize || faceHeight < minFaceSize) return false

        val centerX = boundingBox.centerX()
        val centerY = boundingBox.centerY()
        val marginX = (imageWidth * 0.18f).toInt()
        val marginY = (imageHeight * 0.18f).toInt()
        if (centerX < marginX || centerX > imageWidth - marginX ||
            centerY < marginY || centerY > imageHeight - marginY
        ) return false

        // Approximate straightness check using aspect ratio (upright face not too skewed)
        val aspectRatio = faceWidth.toFloat() / faceHeight.toFloat()
        if (aspectRatio < 0.75f || aspectRatio > 1.35f) return false

        return true
    }

    private fun computeIoU(a: Rect, b: Rect): Float {
        val interLeft = maxOf(a.left, b.left)
        val interTop = maxOf(a.top, b.top)
        val interRight = minOf(a.right, b.right)
        val interBottom = minOf(a.bottom, b.bottom)
        if (interRight <= interLeft || interBottom <= interTop) return 0f
        val interArea = (interRight - interLeft) * (interBottom - interTop)
        val areaA = a.width() * a.height()
        val areaB = b.width() * b.height()
        val union = areaA + areaB - interArea
        if (union <= 0) return 0f
        return interArea.toFloat() / union.toFloat()
    }

    private inner class FaceAnalyzer : ImageAnalysis.Analyzer {
        override fun analyze(imageProxy: ImageProxy) {
            try {
                val width = imageProxy.width
                val height = imageProxy.height
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                imageProxy.planes[0].buffer.rewind()
                bitmap.copyPixelsFromBuffer(imageProxy.planes[0].buffer)

                val matrix = Matrix().apply {
                    postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())
                }
                val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

                val frameTime = SystemClock.uptimeMillis()
                val mpImage = BitmapImageBuilder(rotated).build()
                mediaPipeDetector?.detectAsync(mpImage, frameTime)
                                
                                _faceDetectionState.value = _faceDetectionState.value.copy(
                    imageWidth = rotated.width,
                    imageHeight = rotated.height
                )
                lastFrame = rotated
            } catch (e: Exception) {
                        e.printStackTrace()
                _faceDetectionState.value = _faceDetectionState.value.copy(isProcessing = false)
            } finally {
                imageProxy.close()
            }
        }
    }
    
    private fun handleMediaPipeResult(result: FaceDetectorResult) {
        val detections = result.detections()
        if (detections == null || detections.isEmpty()) {
            _faceDetectionState.value = _faceDetectionState.value.copy(
                isFaceDetected = false,
                isFacePresent = false,
                isProcessing = false,
                faceBoundingBox = null
            )
            return
        }

        val detection = detections[0]
        val bbox = detection.boundingBox()
        val rect = Rect(
            bbox.left.toInt(),
            bbox.top.toInt(),
            bbox.right.toInt(),
            bbox.bottom.toInt()
        )

        val current = _faceDetectionState.value
        val imageWidth = if (current.imageWidth > 0) current.imageWidth else rect.right
        val imageHeight = if (current.imageHeight > 0) current.imageHeight else rect.bottom

        // Stability gating to avoid jittery captures
        val now = SystemClock.uptimeMillis()
        if (cameraReadyAtMs == 0L && _faceDetectionState.value.isCameraReady) {
            cameraReadyAtMs = now
        }

        val valid = isFaceValid(rect, imageWidth, imageHeight)
        val iouStable = lastValidBox?.let { computeIoU(rect, it) >= 0.7f } ?: false
        if (valid) {
            if (iouStable) {
                if (stableStartTimeMs == 0L) stableStartTimeMs = now
            } else {
                stableStartTimeMs = 0L
            }
            lastValidBox = rect
        } else {
            stableStartTimeMs = 0L
            lastValidBox = null
        }

        val passedCooldown = (now - cameraReadyAtMs) >= 1000L
        // Require stable, centered face for at least 5 seconds before capture
        val shouldCapture = !current.hasCaptured && valid && iouStable && passedCooldown && (stableStartTimeMs != 0L) && (now - stableStartTimeMs >= 5_000L)

        val nextState = current.copy(
            isFaceDetected = valid,
            isFacePresent = true,
            isProcessing = false,
            faceBoundingBox = rect,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            hasCaptured = current.hasCaptured || shouldCapture,
            capturedBitmap = if (shouldCapture) cropFaceFromLastFrame(rect) else current.capturedBitmap
        )
        _faceDetectionState.value = nextState
    }

    private fun cropFaceFromLastFrame(boundingBox: Rect): Bitmap? {
        // Capture the full camera view (already rotated) instead of cropping to the face box
        val source = lastFrame ?: return null
        return try { source.copy(Bitmap.Config.ARGB_8888, false) } catch (_: Exception) { null }
    }

    fun bindToLifecycle(lifecycleOwner: androidx.lifecycle.LifecycleOwner, previewView: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
                
                val preview = Preview.Builder()
                    .setTargetAspectRatio(AspectRatio.RATIO_16_9) // ✅ still valid in 1.3.1
                    .build()
                preview.setSurfaceProvider(previewView.surfaceProvider)
                
                imageAnalyzer = ImageAnalysis.Builder()
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analyzer ->
                        analyzer.setAnalyzer(ContextCompat.getMainExecutor(previewView.context), FaceAnalyzer())
                    }
                
                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalyzer
                )
                
                _faceDetectionState.value =
                    _faceDetectionState.value.copy(isCameraReady = true)
            } catch (e: Exception) {
                e.printStackTrace()
                _faceDetectionState.value =
                    _faceDetectionState.value.copy(isCameraReady = false)
            }
        }, ContextCompat.getMainExecutor(previewView.context))
    }

    fun startFaceDetection() {
        viewModelScope.launch {
            _faceDetectionState.value =
                _faceDetectionState.value.copy(isProcessing = true)
        }
    }

    fun stopFaceDetection() {
        viewModelScope.launch {
            _faceDetectionState.value = FaceDetectionState()
        }
        
        // Release MediaPipe detector first
        mediaPipeDetector?.close()
        mediaPipeDetector = null
        
        // Reset variables
        camera = null
        imageAnalyzer = null
        lastFrame = null
        lastValidBox = null
        stableStartTimeMs = 0L
        cameraReadyAtMs = 0L
        
        // Properly unbind camera and release resources
        try {
            val context = appContext ?: return
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    cameraProvider.unbindAll() // Unbind all camera use cases
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        stopFaceDetection()
        mediaPipeDetector?.close()
        mediaPipeDetector = null
    }
}
