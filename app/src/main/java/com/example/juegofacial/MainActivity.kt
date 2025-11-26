package com.example.juegofacial

import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.juegofacial.ui.theme.JuegoFacialTheme

class MainActivity : ComponentActivity() {
    private var hasPermission by mutableStateOf(false)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasPermission = isGranted
        Log.d("MainActivity", "Permiso de cámara: ${if (isGranted) "✅ Otorgado" else "❌ Denegado"}")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MainActivity", "🚀 Iniciando aplicación...")

        // Solicitar permiso de cámara
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)

        setContent {
            JuegoFacialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (hasPermission) {
                        GameApp(
                            onExit = { finish() }
                        )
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
fun GameApp(onExit: () -> Unit) {
    val viewModel: GameViewModel = viewModel()
    var currentScreen by remember { mutableStateOf(Screen.MAIN_MENU) }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }

    // High scores por dificultad
    var highScores by remember {
        mutableStateOf(mapOf(
            Difficulty.EASY to 0,
            Difficulty.MEDIUM to 0,
            Difficulty.HARD to 0
        ))
    }

    // Actualizar high score cuando termina el juego
    LaunchedEffect(viewModel.gameState.isGameOver) {
        if (viewModel.gameState.isGameOver && viewModel.gameState.score > 0) {
            val currentDifficulty = viewModel.gameState.difficulty
            val currentHighScore = highScores[currentDifficulty] ?: 0
            if (viewModel.gameState.score > currentHighScore) {
                highScores = highScores.toMutableMap().apply {
                    put(currentDifficulty, viewModel.gameState.score)
                }
            }
        }
    }

    when (currentScreen) {
        Screen.MAIN_MENU, Screen.DIFFICULTY_SELECT, Screen.RECORDS -> {
            LobbyScreen(
                onStartGame = { difficulty ->
                    selectedDifficulty = difficulty
                    viewModel.setDifficulty(difficulty)
                    currentScreen = Screen.GAME
                },
                highScores = highScores,
                onExit = onExit
            )
        }
        Screen.GAME -> {
            FaceRacingGame(
                viewModel = viewModel,
                onBackToMenu = {
                    currentScreen = Screen.MAIN_MENU
                }
            )
        }
    }
}

@Composable
fun FaceRacingGame(
    viewModel: GameViewModel,
    onBackToMenu: () -> Unit
) {
    var showInstructions by remember { mutableStateOf(true) }
    var faceDetectionCount by remember { mutableStateOf(0) }

    // Cuando el juego termina, volver al menú después de un delay
    LaunchedEffect(viewModel.gameState.isGameOver) {
        if (viewModel.gameState.isGameOver) {
            showInstructions = true
            faceDetectionCount = 0
        }
    }

    // Log para debug
    LaunchedEffect(Unit) {
        Log.d("FaceRacingGame", "🎮 Juego iniciado")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Vista previa de la cámara
        CameraPreview(
            onFaceDetected = { headRotationY, _ ->
                faceDetectionCount++
                viewModel.updateCarPosition(headRotationY)
                if (showInstructions) {
                    showInstructions = false
                }

                // Log cada 30 frames
                if (faceDetectionCount % 30 == 0) {
                    Log.d("FaceRacingGame", "📊 Detecciones: $faceDetectionCount, Rotación: $headRotationY")
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.15f)
        )

        // Juego superpuesto
        GameScreen(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize(),
            onBackToMenu = onBackToMenu
        )

        // Indicador de cámara y debug
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color.Red.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .border(
                        width = 2.dp,
                        color = Color.Red,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📹",
                    fontSize = 24.sp
                )
            }
        }

        // Instrucciones iniciales
        if (showInstructions && !viewModel.gameState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = "🏎️",
                        fontSize = 72.sp
                    )

                    Text(
                        text = "¡PREPÁRATE!",
                        color = Color(0xFF00FF88),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Mostrar dificultad seleccionada
                    Text(
                        text = "${viewModel.gameState.difficulty.emoji} ${viewModel.gameState.difficulty.displayName}",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Box(
                        modifier = Modifier
                            .background(
                                color = Color(0xFF1A1A2E).copy(alpha = 0.9f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            InstructionItem(
                                emoji = "⬅️",
                                text = "Inclina la cabeza a la IZQUIERDA"
                            )
                            InstructionItem(
                                emoji = "➡️",
                                text = "Inclina la cabeza a la DERECHA"
                            )
                            InstructionItem(
                                emoji = "🚫",
                                text = "Evita los obstáculos rojos"
                            )
                        }
                    }

                    Text(
                        text = "Mueve tu cabeza para empezar",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InstructionItem(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = emoji,
            fontSize = 32.sp,
            modifier = Modifier.padding(end = 16.dp)
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PermissionScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "📸",
                fontSize = 80.sp
            )

            Text(
                text = "Permiso de Cámara",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFF1A1A2E).copy(alpha = 0.9f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(24.dp)
            ) {
                Text(
                    text = "Este juego usa la cámara frontal para detectar el movimiento de tu cara y controlar el auto",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            Button(
                onClick = onRequestPermission,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .height(56.dp)
                    .width(240.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00FF88),
                    contentColor = Color.Black
                )
            ) {
                Text(
                    "✓ Permitir Cámara",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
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