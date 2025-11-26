package com.example.juegofacial

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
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
    }

    fun startGame() {
        obstacleIdCounter = 0

        gameState = GameState(
            carPosition = 0f,
            difficulty = gameState.difficulty,
            gameSpeed = gameState.difficulty.initialSpeed,
            roadSegments = generateRoadSegments()
        )

        startGameLoop()
        startObstacleSpawner()
    }

    fun setDifficulty(difficulty: Difficulty) {
        gameState = gameState.copy(difficulty = difficulty)
    }

    fun updateCarPosition(headRotationY: Float) {
        if (gameState.isGameOver || screenWidth == 0f) return

        // Cabeza derecha = auto derecha (SIN invertir)
        val normalizedRotation = -(headRotationY / GameConfig.MAX_HEAD_ROTATION)
            .coerceIn(-1f, 1f)

        // Movimiento más suave y responsivo
        val targetPosition = normalizedRotation * 1.2f // Más amplitud
        val currentPosition = gameState.carPosition
        val newPosition = currentPosition + (targetPosition - currentPosition) * 0.3f

        // Volante gira en la MISMA dirección que la cabeza
        val targetSteering = -normalizedRotation * 450f // Mucha rotación para efecto visual
        val newSteering = gameState.steeringAngle +
                (targetSteering - gameState.steeringAngle) * 0.2f

        gameState = gameState.copy(
            carPosition = newPosition.coerceIn(-1.2f, 1.2f),
            steeringAngle = newSteering
        )
    }

    private fun generateRoadSegments(): List<RoadSegment> {
        return List(GameConfig.ROAD_SEGMENTS) { i ->
            val z = i * GameConfig.SEGMENT_LENGTH
            RoadSegment(z = z, curve = 0f)
        }
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (!gameState.isGameOver) {
                updateGame()
                delay(16L)
            }
        }
    }

    private fun startObstacleSpawner() {
        obstacleSpawnJob?.cancel()
        obstacleSpawnJob = viewModelScope.launch {
            while (!gameState.isGameOver) {
                spawnObstacle()
                delay(gameState.difficulty.obstacleSpawnDelay)
            }
        }
    }

    private fun spawnObstacle() {
        if (screenWidth == 0f) return

        val lane = Random.nextInt(3) - 1
        val lateralPosition = lane * 0.25f + (Random.nextFloat() - 0.5f) * 0.1f

        val type = when (Random.nextInt(10)) {
            in 0..5 -> ObstacleType.CAR
            in 6..8 -> ObstacleType.CONE
            else -> ObstacleType.BARRIER
        }

        val newObstacle = Obstacle(
            id = obstacleIdCounter++,
            z = 12f,
            x = lateralPosition,
            type = type
        )

        gameState = gameState.copy(
            obstacles = gameState.obstacles + newObstacle
        )
    }

    private fun updateGame() {
        val newRoadOffset = gameState.roadOffset + gameState.gameSpeed * 0.05f
        val newRoadCurve = sin(newRoadOffset * 0.08f) * gameState.difficulty.curveIntensity

        val updatedObstacles = gameState.obstacles
            .map { obstacle ->
                val newZ = obstacle.z - gameState.gameSpeed * 0.025f
                obstacle.copy(z = newZ)
            }
            .filter { it.z > -1f }

        val hasCollision = updatedObstacles.any { obstacle ->
            val distanceZ = kotlin.math.abs(obstacle.z)
            val distanceX = kotlin.math.abs(obstacle.x - gameState.carPosition)
            distanceZ < 0.6f && distanceX < 0.3f
        }

        if (hasCollision) {
            gameOver()
            return
        }

        val obstaclesPassed = gameState.obstacles.count { it.z < -0.5f }

        val updatedParticles = gameState.particles
            .map { it.update(gameState.gameSpeed) }
            .filter { it.isAlive() }

        val newParticles = List(GameConfig.PARTICLE_SPAWN_RATE) {
            val side = if (Random.nextBoolean()) -1f else 1f
            Particle(
                position = Offset(
                    screenWidth * 0.5f + side * screenWidth * 0.35f,
                    Random.nextFloat() * screenHeight * 0.4f
                ),
                velocity = gameState.gameSpeed * 2.5f,
                size = Random.nextFloat() * 4f + 3f
            )
        }

        val newDistance = gameState.distance + gameState.gameSpeed * 0.1f

        gameState = gameState.copy(
            obstacles = updatedObstacles,
            particles = updatedParticles + newParticles,
            score = gameState.score + obstaclesPassed,
            distance = newDistance,
            roadOffset = newRoadOffset,
            roadCurve = newRoadCurve,
            gameSpeed = (gameState.gameSpeed + gameState.difficulty.speedIncrement)
                .coerceAtMost(20f),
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