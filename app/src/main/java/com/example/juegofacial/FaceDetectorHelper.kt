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
            .setMinFaceSize(0.15f) // Detectar caras más pequeñas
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
                        // Positivo = cabeza girada a la derecha
                        // Negativo = cabeza girada a la izquierda
                        val headRotationY = face.headEulerAngleY

                        // headEulerAngleZ: inclinación (arriba/abajo)
                        val headRotationZ = face.headEulerAngleZ

                        onFaceDetected(headRotationY, headRotationZ)

                        Log.d("FaceDetector", "Rotation Y: $headRotationY, Z: $headRotationZ")
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("FaceDetector", "Error en detección facial", e)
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