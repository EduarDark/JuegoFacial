
package com.example.juegofacial

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel : ViewModel() {
    var gameState by mutableStateOf(GameState())
        private set

    var screenWidth by mutableStateOf(0f)
    var screenHeight by mutableStateOf(0f)

    private var gameLoopJob: Job? = null
    private var obstacleSpawnJob: Job? = null
    private var obstacleIdCounter = 0

    fun setScreenSize(width: Float, height: Float) {
        screenWidth = width
        screenHeight = height

        // Inicializar posición del auto
        gameState = gameState.copy(
            carPosition = Offset(
                x = (width - GameConfig.CAR_WIDTH) / 2f,
                y = height - GameConfig.CAR_HEIGHT - 100f
            )
        )
    }

    fun startGame() {
        gameState = GameState(
            carPosition = Offset(
                x = (screenWidth - GameConfig.CAR_WIDTH) / 2f,
                y = screenHeight - GameConfig.CAR_HEIGHT - 100f
            )
        )

        startGameLoop()
        startObstacleSpawner()
    }

    fun updateCarPosition(headRotationY: Float) {
        if (gameState.isGameOver || screenWidth == 0f) return

        // Mapear rotación de cabeza a posición en pantalla
        // headRotationY va de -30 a +30 aproximadamente
        val normalizedRotation = (headRotationY / GameConfig.MAX_HEAD_ROTATION).coerceIn(-1f, 1f)

        // Calcular nueva posición X
        val centerX = screenWidth / 2f
        val newX = centerX + (normalizedRotation * centerX) - (GameConfig.CAR_WIDTH / 2f)

        // Limitar a los bordes de la pantalla
        val clampedX = newX.coerceIn(0f, screenWidth - GameConfig.CAR_WIDTH)

        gameState = gameState.copy(
            carPosition = gameState.carPosition.copy(x = clampedX)
        )
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (!gameState.isGameOver) {
                updateGame()
                delay(16L) // ~60 FPS
            }
        }
    }

    private fun startObstacleSpawner() {
        obstacleSpawnJob?.cancel()
        obstacleSpawnJob = viewModelScope.launch {
            while (!gameState.isGameOver) {
                spawnObstacle()
                delay(GameConfig.OBSTACLE_SPAWN_DELAY)
            }
        }
    }

    private fun spawnObstacle() {
        if (screenWidth == 0f) return

        val randomX = Random.nextFloat() * (screenWidth - 80f)
        val newObstacle = Obstacle(
            id = obstacleIdCounter++,
            position = Offset(randomX, -100f)
        )

        gameState = gameState.copy(
            obstacles = gameState.obstacles + newObstacle
        )
    }

    private fun updateGame() {
        // Mover obstáculos
        val updatedObstacles = gameState.obstacles
            .map { it.moveDown(gameState.gameSpeed) }
            .filter { !it.isOffScreen(screenHeight) }

        // Verificar colisiones
        val carRect = Rect(
            gameState.carPosition,
            Size(GameConfig.CAR_WIDTH, GameConfig.CAR_HEIGHT)
        )

        val hasCollision = updatedObstacles.any { it.collidesWith(carRect) }

        if (hasCollision) {
            gameOver()
            return
        }

        // Incrementar score por obstáculos evitados
        val obstaclesPassed = gameState.obstacles.size - updatedObstacles.size

        // Actualizar partículas
        val updatedParticles = gameState.particles
            .map { it.update(gameState.gameSpeed) }
            .filter { it.isAlive() }

        // Generar nuevas partículas
        val newParticles = List(GameConfig.PARTICLE_SPAWN_RATE) {
            Particle(
                position = Offset(
                    Random.nextFloat() * screenWidth,
                    -10f
                ),
                velocity = Random.nextFloat() * 3f + 2f,
                size = Random.nextFloat() * 3f + 2f
            )
        }

        gameState = gameState.copy(
            obstacles = updatedObstacles,
            particles = updatedParticles + newParticles,
            score = gameState.score + obstaclesPassed,
            gameSpeed = (gameState.gameSpeed + 0.001f).coerceAtMost(15f), // Aumentar velocidad gradualmente
            highScore = maxOf(gameState.highScore, gameState.score + obstaclesPassed)
        )
    }

    private fun gameOver() {
        gameState = gameState.copy(isGameOver = true)
        gameLoopJob?.cancel()
        obstacleSpawnJob?.cancel()
    }

    fun restartGame() {
        startGame()
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        obstacleSpawnJob?.cancel()
    }
}