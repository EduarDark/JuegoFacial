package com.example.juegofacial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val gameState = viewModel.gameState
    val density = LocalDensity.current
    var roadOffset by remember { mutableStateOf(0f) }

    // Animación del offset de la carretera
    LaunchedEffect(gameState.isGameOver) {
        if (!gameState.isGameOver) {
            while (true) {
                kotlinx.coroutines.delay(16L)
                roadOffset = (roadOffset + gameState.gameSpeed) % 100f
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            )
    ) {
        // Canvas del juego
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    with(density) {
                        viewModel.setScreenSize(
                            coordinates.size.width.toFloat(),
                            coordinates.size.height.toFloat()
                        )
                    }
                }
        ) {
            drawEnhancedGame(gameState, roadOffset)
        }

        // HUD mejorado
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 50.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Score con estilo
            Box(
                modifier = Modifier
                    .background(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "${gameState.score}",
                    color = Color(0xFF00FF88),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Velocímetro
            Text(
                text = "VELOCIDAD: ${(gameState.gameSpeed * 12).toInt()} km/h",
                modifier = Modifier.padding(top = 8.dp),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Game Over overlay mejorado
        if (gameState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.7f),
                                Color.Black.copy(alpha = 0.95f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text(
                        text = "💥 CRASH!",
                        color = Color(0xFFFF4444),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Box(
                        modifier = Modifier
                            .background(
                                color = Color(0xFF1A1A2E).copy(alpha = 0.9f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "PUNTUACIÓN",
                                color = Color.Gray,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${gameState.score}",
                                color = Color(0xFF00FF88),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.restartGame() },
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .height(56.dp)
                            .width(200.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00FF88),
                            contentColor = Color.Black
                        )
                    ) {
                        Text(
                            "🔄 REINTENTAR",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Iniciar juego automáticamente
    LaunchedEffect(Unit) {
        viewModel.startGame()
    }
}

private fun DrawScope.drawEnhancedGame(gameState: GameState, roadOffset: Float) {
    val roadWidth = size.width * 0.75f
    val roadLeft = (size.width - roadWidth) / 2f

    // Dibujar césped a los lados
    drawRect(
        color = Color(0xFF1B4332),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height)
    )

    // Dibujar carretera con perspectiva
    val roadGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF2D2D2D),
            Color(0xFF454545),
            Color(0xFF454545),
            Color(0xFF2D2D2D)
        ),
        startX = roadLeft,
        endX = roadLeft + roadWidth
    )

    drawRect(
        brush = roadGradient,
        topLeft = Offset(roadLeft, 0f),
        size = Size(roadWidth, size.height)
    )

    // Bordes de la carretera
    drawRect(
        color = Color.White,
        topLeft = Offset(roadLeft, 0f),
        size = Size(8f, size.height)
    )
    drawRect(
        color = Color.White,
        topLeft = Offset(roadLeft + roadWidth - 8f, 0f),
        size = Size(8f, size.height)
    )

    // Líneas centrales animadas con perspectiva
    val lineWidth = 12f
    val lineHeight = 50f
    val lineSpacing = 30f
    val numLines = (size.height / (lineHeight + lineSpacing)).toInt() + 2

    for (i in 0..numLines) {
        val progress = (i * (lineHeight + lineSpacing) + roadOffset) / size.height
        val y = (i * (lineHeight + lineSpacing) + roadOffset) % size.height
        val scale = 0.3f + (progress * 0.7f)
        val currentLineWidth = lineWidth * scale

        drawRoundRect(
            color = Color(0xFFFFD700).copy(alpha = 0.9f),
            topLeft = Offset(size.width / 2 - currentLineWidth / 2, y),
            size = Size(currentLineWidth, lineHeight * scale),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    // Dibujar partículas de velocidad
    gameState.particles.forEach { particle ->
        drawCircle(
            color = Color.White.copy(alpha = particle.alpha * 0.6f),
            radius = particle.size,
            center = particle.position
        )
    }

    // Dibujar obstáculos mejorados
    gameState.obstacles.forEach { obstacle ->
        drawEnhancedObstacle(obstacle)
    }

    // Dibujar auto mejorado
    drawEnhancedCar(gameState.carPosition)
}

private fun DrawScope.drawEnhancedObstacle(obstacle: Obstacle) {
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFF6B6B),
            Color(0xFFEE5A6F),
            Color(0xFFC44569)
        )
    )

    // Cuerpo del obstáculo
    drawRoundRect(
        brush = gradient,
        topLeft = obstacle.position,
        size = obstacle.size,
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Sombra
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.4f),
        topLeft = Offset(obstacle.position.x + 4f, obstacle.position.y + 4f),
        size = obstacle.size,
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Detalles (ventanas)
    drawRoundRect(
        color = Color(0xFF8B0000).copy(alpha = 0.5f),
        topLeft = Offset(obstacle.position.x + 10f, obstacle.position.y + 10f),
        size = Size(obstacle.size.width - 20f, 20f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Brillo
    drawRoundRect(
        color = Color.White.copy(alpha = 0.3f),
        topLeft = Offset(obstacle.position.x + 5f, obstacle.position.y + 5f),
        size = Size(obstacle.size.width / 3, 15f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawEnhancedCar(position: Offset) {
    val carWidth = GameConfig.CAR_WIDTH
    val carHeight = GameConfig.CAR_HEIGHT

    // Sombra del auto
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.5f),
        topLeft = Offset(position.x + 6f, position.y + 6f),
        size = Size(carWidth, carHeight),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Cuerpo principal con gradiente
    val carGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF00D9FF),
            Color(0xFF0099CC),
            Color(0xFF006699)
        )
    )

    drawRoundRect(
        brush = carGradient,
        topLeft = position,
        size = Size(carWidth, carHeight),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Parabrisas
    drawRoundRect(
        color = Color(0xFF87CEEB).copy(alpha = 0.7f),
        topLeft = Offset(position.x + 10f, position.y + 10f),
        size = Size(carWidth - 20f, 35f),
        cornerRadius = CornerRadius(10f, 10f)
    )

    // Luces traseras
    drawCircle(
        color = Color(0xFFFF0000),
        radius = 6f,
        center = Offset(position.x + 15f, position.y + carHeight - 15f)
    )
    drawCircle(
        color = Color(0xFFFF0000),
        radius = 6f,
        center = Offset(position.x + carWidth - 15f, position.y + carHeight - 15f)
    )

    // Luces delanteras
    drawCircle(
        color = Color(0xFFFFFFFF),
        radius = 6f,
        center = Offset(position.x + 15f, position.y + 15f)
    )
    drawCircle(
        color = Color(0xFFFFFFFF),
        radius = 6f,
        center = Offset(position.x + carWidth - 15f, position.y + 15f)
    )

    // Brillo en el techo
    drawRoundRect(
        color = Color.White.copy(alpha = 0.4f),
        topLeft = Offset(position.x + 8f, position.y + 8f),
        size = Size(carWidth / 2.5f, 20f),
        cornerRadius = CornerRadius(10f, 10f)
    )

    // Contorno
    drawRoundRect(
        color = Color(0xFF004466),
        topLeft = position,
        size = Size(carWidth, carHeight),
        cornerRadius = CornerRadius(16f, 16f),
        style = Stroke(width = 2f)
    )
}