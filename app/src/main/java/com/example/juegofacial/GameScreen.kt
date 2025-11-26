package com.example.juegofacial

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
    onBackToMenu: () -> Unit = {}
) {
    val gameState = viewModel.gameState
    val density = LocalDensity.current

    // Animación de pulso para el score
    val infiniteTransition = rememberInfiniteTransition(label = "score_pulse")
    val scorePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4A90E2),
                        Color(0xFF7FB3D5),
                        Color(0xFFAFD5EA)
                    )
                )
            )
    ) {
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
            drawRealisticCockpitView(gameState)
        }

        // HUD Premium con animaciones
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Score con efecto de pulso
                Surface(
                    modifier = Modifier.graphicsLayer {
                        scaleX = if (gameState.score > 0) scorePulse else 1f
                        scaleY = if (gameState.score > 0) scorePulse else 1f
                    },
                    shape = RoundedCornerShape(30.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF00E676),
                                        Color(0xFF1DE9B6),
                                        Color(0xFF00E676)
                                    )
                                )
                            )
                            .padding(horizontal = 40.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "${gameState.score}",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.3f),
                                    offset = Offset(2f, 2f),
                                    blurRadius = 4f
                                )
                            )
                        )
                    }
                }

                // Métricas modernas
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ModernMetric(
                        icon = "📏",
                        value = "${gameState.distance.toInt()}",
                        unit = "m"
                    )
                    ModernMetric(
                        icon = "⚡",
                        value = "${(gameState.gameSpeed * 15).toInt()}",
                        unit = "km/h"
                    )
                }
            }
        }

        // Game Over profesional
        AnimatedVisibility(
            visible = gameState.isGameOver,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF000000).copy(alpha = 0.7f),
                                Color(0xFF000000).copy(alpha = 0.95f)
                            ),
                            radius = 1200f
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
                        text = "💥",
                        fontSize = 80.sp
                    )

                    Text(
                        text = "GAME OVER",
                        color = Color(0xFFFF5252),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF1E1E1E).copy(alpha = 0.95f),
                        shadowElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "PUNTUACIÓN FINAL",
                                color = Color.Gray,
                                fontSize = 14.sp,
                                letterSpacing = 2.sp
                            )

                            Text(
                                text = "${gameState.score}",
                                color = Color(0xFF00E676),
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Black
                            )

                            Divider(
                                color = Color.Gray.copy(alpha = 0.3f),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(32.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("DISTANCIA", color = Color.Gray, fontSize = 12.sp)
                                    Text(
                                        "${gameState.distance.toInt()}m",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("DIFICULTAD", color = Color.Gray, fontSize = 12.sp)
                                    Text(
                                        gameState.difficulty.displayName,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.restartGame() },
                        modifier = Modifier
                            .height(64.dp)
                            .width(240.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E676)
                        ),
                        shape = RoundedCornerShape(32.dp),
                        elevation = ButtonDefaults.buttonElevation(8.dp)
                    ) {
                        Text(
                            "🔄 REINTENTAR",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }

                    OutlinedButton(
                        onClick = onBackToMenu,
                        modifier = Modifier
                            .height(64.dp)
                            .width(240.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(32.dp)
                    ) {
                        Text(
                            "🏠 MENÚ PRINCIPAL",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.startGame()
    }
}

@Composable
fun ModernMetric(icon: String, value: String, unit: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Black.copy(alpha = 0.6f),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = icon, fontSize = 20.sp)
            Text(
                text = value,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = unit,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        }
    }
}

private fun DrawScope.drawRealisticCockpitView(gameState: GameState) {
    val centerX = size.width / 2f
    val horizon = size.height * 0.32f

    // 1. Entorno
    drawEnvironment(horizon)

    // 2. Carretera realista (MÁS ESTRECHA)
    drawNarrowRoad(gameState, horizon, centerX)

    // 3. Obstáculos
    gameState.obstacles.forEach { obstacle ->
        drawRealisticObstacle(obstacle, gameState, horizon, centerX)
    }

    // 4. Partículas de velocidad
    gameState.particles.forEach { particle ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = particle.alpha * 0.8f),
                    Color.Transparent
                ),
                radius = particle.size * 2f
            ),
            radius = particle.size,
            center = particle.position
        )
    }

    // 5. INTERIOR DEL AUTO (crucial para realismo)
    drawCarInterior(gameState.steeringAngle, centerX)
}

private fun DrawScope.drawEnvironment(horizon: Float) {
    // Sol brillante
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFDE7).copy(alpha = 0.5f),
                Color(0xFFFFEB3B).copy(alpha = 0.3f),
                Color.Transparent
            ),
            radius = 120f
        ),
        radius = 120f,
        center = Offset(size.width * 0.75f, horizon * 0.4f)
    )

    drawCircle(
        color = Color(0xFFFDD835),
        radius = 50f,
        center = Offset(size.width * 0.75f, horizon * 0.4f)
    )

    // Montañas en capas
    val mountain1 = Path().apply {
        moveTo(0f, horizon)
        lineTo(size.width * 0.3f, horizon - 120f)
        lineTo(size.width * 0.6f, horizon - 80f)
        lineTo(size.width, horizon - 100f)
        lineTo(size.width, horizon)
        close()
    }
    drawPath(mountain1, color = Color(0xFF2E7D32).copy(alpha = 0.7f))

    // Césped
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF388E3C),
                Color(0xFF1B5E20)
            ),
            startY = horizon,
            endY = size.height
        ),
        topLeft = Offset(0f, horizon),
        size = Size(size.width, size.height - horizon)
    )
}

private fun DrawScope.drawNarrowRoad(
    gameState: GameState,
    horizon: Float,
    centerX: Float
) {
    val numSegments = 70

    for (i in 0 until numSegments) {
        val z = i.toFloat() / numSegments
        val scale = 0.15f + z * z * 0.85f
        val y = horizon + (size.height - horizon - 250f) * z * z

        if (y > horizon && y < size.height - 200f) {
            val curveAmount = sin(gameState.roadOffset * 0.06f + z * 2f) *
                    gameState.difficulty.curveIntensity * 0.35f

            // Compensar por posición del jugador para el efecto de doblar
            val playerOffset = gameState.carPosition * scale * size.width * 0.15f
            val roadCenterX = centerX + (curveAmount * scale * size.width * 0.4f) - playerOffset

            // Carretera MÁS ESTRECHA (solo 40% del ancho)
            val roadWidth = size.width * scale * 0.4f
            val leftEdge = roadCenterX - roadWidth / 2f
            val rightEdge = roadCenterX + roadWidth / 2f

            val segmentHeight = (size.height - horizon - 250f) / numSegments * 2f

            val isDark = ((i + (gameState.roadOffset * 0.6f).toInt()) % 3) == 0
            val roadColor = if (isDark) Color(0xFF424242) else Color(0xFF505050)

            // Asfalto
            drawRect(
                color = roadColor,
                topLeft = Offset(leftEdge, y),
                size = Size(roadWidth, segmentHeight)
            )

            // Bordes blancos
            val borderWidth = 10f * scale
            drawRect(
                color = Color.White.copy(alpha = 0.9f),
                topLeft = Offset(leftEdge - borderWidth, y),
                size = Size(borderWidth, segmentHeight)
            )
            drawRect(
                color = Color.White.copy(alpha = 0.9f),
                topLeft = Offset(rightEdge, y),
                size = Size(borderWidth, segmentHeight)
            )

            // Línea central
            if (i % 2 == 0) {
                val lineWidth = 14f * scale
                drawRoundRect(
                    color = Color(0xFFFDD835),
                    topLeft = Offset(roadCenterX - lineWidth / 2f, y),
                    size = Size(lineWidth, segmentHeight * 0.75f),
                    cornerRadius = CornerRadius(3f * scale, 3f * scale)
                )
            }
        }
    }
}

private fun DrawScope.drawRealisticObstacle(
    obstacle: Obstacle,
    gameState: GameState,
    horizon: Float,
    centerX: Float
) {
    val normalizedZ = (obstacle.z + 1f) / 13f

    if (normalizedZ > 0.05f && normalizedZ < 1f) {
        val z = 1f - normalizedZ
        val scale = 0.15f + z * z * 0.85f
        val y = horizon + (size.height - horizon - 250f) * z * z

        val curveAmount = sin(gameState.roadOffset * 0.06f + z * 2f) *
                gameState.difficulty.curveIntensity * 0.35f

        val playerOffset = gameState.carPosition * scale * size.width * 0.15f
        val roadCenterX = centerX + (curveAmount * scale * size.width * 0.4f) - playerOffset

        val obstacleX = roadCenterX + (obstacle.x * scale * size.width * 0.15f)
        val obstacleWidth = 100f * scale
        val obstacleHeight = 120f * scale

        // Sombra
        drawOval(
            color = Color.Black.copy(alpha = 0.4f * scale),
            topLeft = Offset(obstacleX - obstacleWidth * 0.7f, y + 5f),
            size = Size(obstacleWidth * 1.4f, 18f * scale)
        )

        when (obstacle.type) {
            ObstacleType.CAR -> draw3DCar(
                Offset(obstacleX, y),
                obstacleWidth,
                obstacleHeight,
                scale
            )
            ObstacleType.CONE -> draw3DCone(
                Offset(obstacleX, y),
                obstacleWidth * 0.35f,
                obstacleHeight * 0.6f,
                scale
            )
            ObstacleType.BARRIER -> draw3DBarrier(
                Offset(obstacleX, y),
                obstacleWidth * 0.7f,
                obstacleHeight * 0.4f,
                scale
            )
        }
    }
}

private fun DrawScope.draw3DCar(
    position: Offset,
    width: Float,
    height: Float,
    scale: Float
) {
    val x = position.x - width / 2f
    val y = position.y - height

    // Carrocería con volumen
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEF5350),
                Color(0xFFD32F2F),
                Color(0xFFB71C1C)
            )
        ),
        topLeft = Offset(x, y),
        size = Size(width, height),
        cornerRadius = CornerRadius(10f * scale, 10f * scale)
    )

    // Ventanas
    if (scale > 0.35f) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1565C0).copy(alpha = 0.8f),
                    Color(0xFF0D47A1).copy(alpha = 0.9f)
                )
            ),
            topLeft = Offset(x + width * 0.15f, y + height * 0.12f),
            size = Size(width * 0.7f, height * 0.35f),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )
    }

    // Luces traseras brillantes
    if (scale > 0.25f) {
        listOf(x + width * 0.15f, x + width * 0.85f).forEach { lightX ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF1744),
                        Color(0xFFC62828)
                    )
                ),
                radius = 7f * scale,
                center = Offset(lightX, y + height - 12f * scale)
            )
        }
    }

    // Brillo en el techo
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.3f),
                Color.Transparent
            )
        ),
        topLeft = Offset(x + width * 0.2f, y + height * 0.05f),
        size = Size(width * 0.6f, height * 0.15f),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
}

private fun DrawScope.draw3DCone(
    position: Offset,
    width: Float,
    height: Float,
    scale: Float
) {
    val x = position.x
    val y = position.y

    val conePath = Path().apply {
        moveTo(x - width / 2f, y)
        lineTo(x, y - height)
        lineTo(x + width / 2f, y)
        close()
    }

    drawPath(
        path = conePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFF6D00),
                Color(0xFFFF9100)
            )
        )
    )

    if (scale > 0.3f) {
        listOf(0.6f, 0.35f).forEach { ratio ->
            drawRect(
                color = Color.White,
                topLeft = Offset(x - width * 0.45f, y - height * ratio),
                size = Size(width * 0.9f, height * 0.12f)
            )
        }
    }
}

private fun DrawScope.draw3DBarrier(
    position: Offset,
    width: Float,
    height: Float,
    scale: Float
) {
    val x = position.x - width / 2f
    val y = position.y - height

    drawRoundRect(
        color = Color(0xFF212121),
        topLeft = Offset(x, y),
        size = Size(width, height),
        cornerRadius = CornerRadius(5f * scale, 5f * scale)
    )

    val stripeCount = 6
    for (i in 0 until stripeCount) {
        if (i % 2 == 0) {
            drawRect(
                color = Color(0xFFFDD835),
                topLeft = Offset(x + (width / stripeCount) * i, y),
                size = Size(width / stripeCount, height)
            )
        }
    }
}

private fun DrawScope.drawCarInterior(steeringAngle: Float, centerX: Float) {
    // TABLERO COMPLETO (ocupa los lados)
    val dashHeight = size.height * 0.45f

    // Panel izquierdo del tablero
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF0D0D0D),
                Color(0xFF1A1A1A),
                Color.Transparent
            ),
            startX = 0f,
            endX = size.width * 0.25f
        ),
        topLeft = Offset(0f, size.height - dashHeight),
        size = Size(size.width * 0.25f, dashHeight)
    )

    // Panel derecho del tablero
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF1A1A1A),
                Color(0xFF0D0D0D)
            ),
            startX = size.width * 0.75f,
            endX = size.width
        ),
        topLeft = Offset(size.width * 0.75f, size.height - dashHeight),
        size = Size(size.width * 0.25f, dashHeight)
    )

    // Dashboard central inferior
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF0D0D0D).copy(alpha = 0.7f),
                Color(0xFF000000)
            ),
            startY = size.height - dashHeight * 0.7f,
            endY = size.height
        ),
        topLeft = Offset(0f, size.height - dashHeight * 0.7f),
        size = Size(size.width, dashHeight * 0.7f)
    )

    // Columnas del parabrisas (marco A)
    val pillarWidth = 80f
    val pillarHeight = size.height * 0.55f

    // Columna izquierda
    drawPath(
        path = Path().apply {
            moveTo(0f, 0f)
            lineTo(pillarWidth, pillarHeight * 0.3f)
            lineTo(pillarWidth * 0.7f, pillarHeight)
            lineTo(0f, pillarHeight)
            close()
        },
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF0D0D0D),
                Color(0xFF1A1A1A)
            )
        )
    )

    // Columna derecha
    drawPath(
        path = Path().apply {
            moveTo(size.width, 0f)
            lineTo(size.width - pillarWidth, pillarHeight * 0.3f)
            lineTo(size.width - pillarWidth * 0.7f, pillarHeight)
            lineTo(size.width, pillarHeight)
            close()
        },
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF1A1A1A),
                Color(0xFF0D0D0D)
            )
        )
    )

    // Línea superior del dashboard
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF00E676).copy(alpha = 0.4f),
                Color.Transparent
            )
        ),
        start = Offset(0f, size.height - dashHeight * 0.7f),
        end = Offset(size.width, size.height - dashHeight * 0.7f),
        strokeWidth = 3f
    )

    // VOLANTE GRANDE Y REALISTA
    drawProfessionalWheel(steeringAngle, centerX)
}

private fun DrawScope.drawProfessionalWheel(angle: Float, centerX: Float) {
    val wheelX = centerX
    val wheelY = size.height - 200f
    val radius = 190f

    // Sombra difuminada grande
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.6f),
                Color.Black.copy(alpha = 0.2f),
                Color.Transparent
            ),
            radius = radius + 50f
        ),
        radius = radius + 40f,
        center = Offset(wheelX, wheelY + 20f)
    )

    rotate(degrees = angle, pivot = Offset(wheelX, wheelY)) {
        // Aro exterior metálico
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2C2C2C),
                    Color(0xFF1A1A1A),
                    Color(0xFF0D0D0D)
                ),
                radius = radius
            ),
            radius = radius,
            center = Offset(wheelX, wheelY)
        )

        // Anillo cromado
        drawCircle(
            color = Color(0xFF3C3C3C),
            radius = radius - 8f,
            center = Offset(wheelX, wheelY)
        )

        // Área de agarre con textura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1A1A1A),
                    Color(0xFF0D0D0D)
                ),
                radius = radius - 50f
            ),
            radius = radius - 50f,
            center = Offset(wheelX, wheelY)
        )

        // Centro del volante
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2C2C2C),
                    Color(0xFF1A1A1A)
                ),
                radius = 75f
            ),
            radius = 75f,
            center = Offset(wheelX, wheelY)
        )

        // Radios del volante (3 gruesos)
        for (i in 0 until 3) {
            val spokeAngle = (i * 120f) * PI.toFloat() / 180f
            val innerRadius = 75f
            val outerRadius = radius - 50f

            val startX = wheelX + cos(spokeAngle) * innerRadius
            val startY = wheelY + sin(spokeAngle) * innerRadius
            val endX = wheelX + cos(spokeAngle) * outerRadius
            val endY = wheelY + sin(spokeAngle) * outerRadius

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF4C4C4C),
                        Color(0xFF3C3C3C),
                        Color(0xFF2C2C2C)
                    ),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY)
                ),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 32f,
                cap = StrokeCap.Round
            )
        }

        // Logo central premium
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF00E676),
                    Color(0xFF00C853)
                ),
                radius = 40f
            ),
            radius = 40f,
            center = Offset(wheelX, wheelY)
        )

        drawCircle(
            color = Color(0xFF0D0D0D),
            radius = 25f,
            center = Offset(wheelX, wheelY)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF00E676),
                    Color(0xFF00C853)
                ),
                radius = 12f
            ),
            radius = 12f,
            center = Offset(wheelX, wheelY)
        )
    }

    // Indicador de dirección fuera del volante
    val indicatorY = wheelY - radius - 30f
    drawRoundRect(
        color = if (abs(angle) > 10f) Color(0xFFFF5252) else Color(0xFF00E676),
        topLeft = Offset(wheelX - 25f, indicatorY),
        size = Size(50f, 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
}