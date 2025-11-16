
package com.example.juegofacial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val gameState = viewModel.gameState
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF2C3E50))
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
            drawGame(gameState)
        }

        // Score
        Text(
            text = "Score: ${gameState.score}",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        // Game Over overlay
        if (gameState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "GAME OVER",
                        color = Color.Red,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Score Final: ${gameState.score}",
                        color = Color.White,
                        fontSize = 28.sp
                    )

                    Button(
                        onClick = { viewModel.restartGame() },
                        modifier = Modifier.padding(top = 20.dp)
                    ) {
                        Text("Reiniciar", fontSize = 20.sp)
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

private fun DrawScope.drawGame(gameState: GameState) {
    // Dibujar carretera
    drawRect(
        color = Color(0xFF34495E),
        topLeft = Offset.Zero,
        size = Size(size.width, size.height)
    )

    // Dibujar líneas de carretera
    val lineWidth = 10f
    val lineHeight = 60f
    val lineSpacing = 40f
    val numLines = (size.height / (lineHeight + lineSpacing)).toInt() + 2

    for (i in 0..numLines) {
        val y = (i * (lineHeight + lineSpacing)) % size.height
        drawRect(
            color = Color.White.copy(alpha = 0.5f),
            topLeft = Offset(size.width / 2 - lineWidth / 2, y),
            size = Size(lineWidth, lineHeight)
        )
    }

    // Dibujar obstáculos
    gameState.obstacles.forEach { obstacle ->
        drawRoundRect(
            color = Color(0xFFE74C3C),
            topLeft = obstacle.position,
            size = obstacle.size,
            cornerRadius = CornerRadius(8f, 8f)
        )
    }

    // Dibujar auto (un rectángulo redondeado azul)
    drawRoundRect(
        color = Color(0xFF3498DB),
        topLeft = gameState.carPosition,
        size = Size(GameConfig.CAR_WIDTH, GameConfig.CAR_HEIGHT),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Dibujar ventanas del auto
    drawRoundRect(
        color = Color(0xFF2980B9),
        topLeft = Offset(
            gameState.carPosition.x + 10f,
            gameState.carPosition.y + 10f
        ),
        size = Size(GameConfig.CAR_WIDTH - 20f, 30f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}