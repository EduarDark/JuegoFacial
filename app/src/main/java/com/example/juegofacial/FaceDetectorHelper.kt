package com.example.juegofacial

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

class FaceDetectorHelper(
    private val onFaceDetected: (headRotationY: Float, headRotationZ: Float) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.15f)
            .enableTracking()
            .build()
    )

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image

        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            detector.process(image)
                .addOnSuccessListener { faces ->
                    if (faces.isNotEmpty()) {
                        val face = faces[0]

                        // headEulerAngleY: giro horizontal (izquierda/derecha)
                        val headRotationY = face.headEulerAngleY

                        // headEulerAngleZ: inclinación
                        val headRotationZ = face.headEulerAngleZ

                        onFaceDetected(headRotationY, headRotationZ)

                        Log.d("FaceDetector", "✅ Cara detectada - Rotation Y: $headRotationY")
                    } else {
                        Log.d("FaceDetector", "⚠️ No se detectó ninguna cara")
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("FaceDetector", "❌ Error en detección facial", e)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    fun close() {
        detector.close()
    }
}