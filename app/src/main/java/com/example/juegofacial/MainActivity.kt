package com.example.juegofacial

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.juegofacial.ui.theme.JuegoFacialTheme

class MainActivity : ComponentActivity() {
    private var hasPermission by mutableStateOf(false)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasPermission = isGranted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Solicitar permiso de cámara
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)

        setContent {
            JuegoFacialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (hasPermission) {
                        FaceRacingGame()
                    } else {
                        PermissionScreen(
                            onRequestPermission = {
                                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FaceRacingGame() {
    val viewModel: GameViewModel = GameViewModel()

    Box(modifier = Modifier.fillMaxSize()) {
        // Vista previa de la cámara (semi-transparente para ver el juego)
        CameraPreview(
            onFaceDetected = { headRotationY, _ ->
                viewModel.updateCarPosition(headRotationY)
            },
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.3f) // Semi-transparente
        )

        // Juego superpuesto
        GameScreen(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun PermissionScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Permiso de Cámara Requerido",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Este juego necesita acceso a la cámara para detectar tu rostro",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Button(onClick = onRequestPermission) {
                Text("Permitir Cámara")
            }
        }
    }
}

@Composable
fun Modifier.alpha(alpha: Float): Modifier {
    return this.then(
        androidx.compose.ui.Modifier.graphicsLayer(alpha = alpha)
    )
}