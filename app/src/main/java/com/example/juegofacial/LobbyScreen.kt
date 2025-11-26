package com.example.juegofacial

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class Screen {
    MAIN_MENU,
    DIFFICULTY_SELECT,
    RECORDS,
    GAME
}

@Composable
fun LobbyScreen(
    onStartGame: (Difficulty) -> Unit,
    highScores: Map<Difficulty, Int>,
    onExit: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.MAIN_MENU) }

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
            )
    ) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()).togetherWith(
                    slideOutHorizontally { -it } + fadeOut()
                )
            },
            label = "screen_transition"
        ) { screen ->
            when (screen) {
                Screen.MAIN_MENU -> PremiumMainMenu(
                    onPlay = { currentScreen = Screen.DIFFICULTY_SELECT },
                    onRecords = { currentScreen = Screen.RECORDS },
                    onExit = onExit
                )
                Screen.DIFFICULTY_SELECT -> PremiumDifficultySelect(
                    onDifficultySelected = { difficulty ->
                        onStartGame(difficulty)
                    },
                    onBack = { currentScreen = Screen.MAIN_MENU }
                )
                Screen.RECORDS -> PremiumRecords(
                    highScores = highScores,
                    onBack = { currentScreen = Screen.MAIN_MENU }
                )
                else -> {}
            }
        }
    }

    BackHandler(enabled = currentScreen != Screen.MAIN_MENU) {
        currentScreen = Screen.MAIN_MENU
    }
}

@Composable
fun PremiumMainMenu(
    onPlay: () -> Unit,
    onRecords: () -> Unit,
    onExit: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_anim")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val logoRotation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            // Logo animado
            Text(
                text = "🏎️",
                fontSize = 120.sp,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        rotationZ = logoRotation
                    }
            )

            // Título con efecto neón
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "FACE",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 8.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color(0xFF00E676),
                                offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                                blurRadius = 30f
                            )
                        )
                    )
                    Text(
                        text = "RACING",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00E676),
                        letterSpacing = 8.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color(0xFF00E676),
                                offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                                blurRadius = 30f
                            )
                        )
                    )
                }
            }

            Text(
                text = "Controla con tu cara",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botones premium
            PremiumMenuButton(
                text = "JUGAR",
                icon = "🎮",
                gradient = listOf(Color(0xFF00E676), Color(0xFF00C853)),
                onClick = onPlay
            )

            PremiumMenuButton(
                text = "RÉCORDS",
                icon = "🏆",
                gradient = listOf(Color(0xFFFFD700), Color(0xFFFFA726)),
                onClick = onRecords
            )

            PremiumMenuButton(
                text = "SALIR",
                icon = "🚪",
                gradient = listOf(Color(0xFFFF5252), Color(0xFFD32F2F)),
                onClick = onExit
            )
        }
    }
}

@Composable
fun PremiumMenuButton(
    text: String,
    icon: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "button_scale"
    )

    Surface(
        modifier = Modifier
            .width(300.dp)
            .height(75.dp)
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
            },
        shape = RoundedCornerShape(40.dp),
        color = Color.Transparent,
        shadowElevation = if (isPressed) 4.dp else 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = gradient
                    )
                )
                .border(
                    width = 3.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.5f),
                            Color.White.copy(alpha = 0.2f)
                        )
                    ),
                    shape = RoundedCornerShape(40.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = icon, fontSize = 32.sp)
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

@Composable
fun PremiumDifficultySelect(
    onDifficultySelected: (Difficulty) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "SELECCIONA",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
            Text(
                text = "DIFICULTAD",
                color = Color(0xFF00E676),
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Difficulty.entries.forEach { difficulty ->
                PremiumDifficultyCard(
                    difficulty = difficulty,
                    onClick = { onDifficultySelected(difficulty) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .width(300.dp)
                    .height(65.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = BorderStroke(3.dp, Color.White.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⬅️", fontSize = 24.sp)
                    Text(
                        "VOLVER",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumDifficultyCard(
    difficulty: Difficulty,
    onClick: () -> Unit
) {
    val backgroundColor = when (difficulty) {
        Difficulty.EASY -> listOf(Color(0xFF4CAF50), Color(0xFF66BB6A))
        Difficulty.MEDIUM -> listOf(Color(0xFFFFA726), Color(0xFFFFB74D))
        Difficulty.HARD -> listOf(Color(0xFFE53935), Color(0xFFEF5350))
    }

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        label = "card_scale"
    )

    Surface(
        modifier = Modifier
            .width(320.dp)
            .height(140.dp)
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
            },
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = if (isPressed) 6.dp else 16.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(colors = backgroundColor)
                )
                .border(
                    width = 3.dp,
                    color = Color.White.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxHeight()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = difficulty.emoji,
                        fontSize = 40.sp
                    )
                    Text(
                        text = difficulty.displayName.uppercase(),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    text = difficulty.description,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

@Composable
fun PremiumRecords(
    highScores: Map<Difficulty, Int>,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "🏆",
                fontSize = 90.sp
            )

            Text(
                text = "RÉCORDS",
                color = Color(0xFFFFD700),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color(0xFFFFD700),
                        offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                        blurRadius = 30f
                    )
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Difficulty.entries.forEach { difficulty ->
                PremiumRecordCard(
                    difficulty = difficulty,
                    score = highScores[difficulty] ?: 0
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .width(300.dp)
                    .height(65.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = BorderStroke(3.dp, Color.White.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⬅️", fontSize = 24.sp)
                    Text(
                        "VOLVER",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumRecordCard(
    difficulty: Difficulty,
    score: Int
) {
    val backgroundColor = when (difficulty) {
        Difficulty.EASY -> Color(0xFF4CAF50)
        Difficulty.MEDIUM -> Color(0xFFFFA726)
        Difficulty.HARD -> Color(0xFFE53935)
    }

    Surface(
        modifier = Modifier
            .width(340.dp)
            .height(100.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF1E1E1E).copy(alpha = 0.9f),
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 3.dp,
                    color = backgroundColor.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = difficulty.emoji,
                        fontSize = 36.sp
                    )
                    Column {
                        Text(
                            text = difficulty.displayName,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = difficulty.description,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = backgroundColor.copy(alpha = 0.2f)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = score.toString(),
                            color = Color(0xFF00E676),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}