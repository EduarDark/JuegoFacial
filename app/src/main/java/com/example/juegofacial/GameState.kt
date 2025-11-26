package com.example.juegofacial

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.random.Random

data class GameState(
    val carPosition: Float = 0f, // Posición horizontal del jugador (-1 a 1)
    val roadCurve: Float = 0f, // Curvatura actual de la carretera
    val roadOffset: Float = 0f, // Offset para animación
    val obstacles: List<Obstacle> = emptyList(),
    val roadSegments: List<RoadSegment> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val steeringAngle: Float = 0f, // Ángulo del volante
    val score: Int = 0,
    val distance: Float = 0f,
    val isGameOver: Boolean = false,
    val gameSpeed: Float = 8f,
    val highScore: Int = 0,
    val difficulty: Difficulty = Difficulty.MEDIUM
)

enum class Difficulty(
    val displayName: String,
    val initialSpeed: Float,
    val obstacleSpawnDelay: Long,
    val speedIncrement: Float,
    val emoji: String,
    val description: String,
    val curveIntensity: Float
) {
    EASY(
        displayName = "Fácil",
        initialSpeed = 6f,
        obstacleSpawnDelay = 2500L,
        speedIncrement = 0.0005f,
        emoji = "🟢",
        description = "Perfecto para principiantes",
        curveIntensity = 0.3f
    ),
    MEDIUM(
        displayName = "Medio",
        initialSpeed = 8f,
        obstacleSpawnDelay = 2000L,
        speedIncrement = 0.001f,
        emoji = "🟡",
        description = "Balance entre desafío y diversión",
        curveIntensity = 0.5f
    ),
    HARD(
        displayName = "Difícil",
        initialSpeed = 11f,
        obstacleSpawnDelay = 1500L,
        speedIncrement = 0.002f,
        emoji = "🔴",
        description = "Solo para expertos",
        curveIntensity = 0.8f
    )
}

data class RoadSegment(
    val z: Float, // Profundidad (distancia)
    val curve: Float, // Curvatura en este segmento
    val width: Float = 1f
) {
    fun project(screenHeight: Float, cameraDepth: Float = 0.8f): ProjectedSegment {
        val scale = cameraDepth / (z + cameraDepth)
        val projectedY = screenHeight * (1f - scale)
        val projectedWidth = scale * screenHeight * width
        return ProjectedSegment(
            y = projectedY,
            width = projectedWidth,
            scale = scale
        )
    }
}

data class ProjectedSegment(
    val y: Float,
    val width: Float,
    val scale: Float
)

data class Obstacle(
    val id: Int,
    val z: Float, // Profundidad
    val x: Float, // Posición lateral (-1 a 1)
    val type: ObstacleType = ObstacleType.CAR
) {
    fun moveTowardsPlayer(speed: Float): Obstacle {
        return copy(z = z - speed)
    }

    fun isOffScreen(): Boolean {
        return z < -0.5f
    }

    fun collidesWith(playerX: Float, playerZ: Float = 0f): Boolean {
        val distance = kotlin.math.abs(z - playerZ)
        val lateralDistance = kotlin.math.abs(x - playerX)
        return distance < 0.3f && lateralDistance < 0.15f
    }
}

enum class ObstacleType {
    CAR,
    CONE,
    BARRIER
}

data class Particle(
    val position: Offset,
    val velocity: Float,
    val alpha: Float = 1f,
    val size: Float = 4f
) {
    fun update(speed: Float): Particle {
        return copy(
            position = Offset(position.x, position.y + velocity + speed),
            alpha = (alpha - 0.02f).coerceAtLeast(0f)
        )
    }

    fun isAlive(): Boolean = alpha > 0f
}

object GameConfig {
    const val HEAD_ROTATION_MULTIPLIER = 0.03f // Sensibilidad del movimiento
    const val MAX_HEAD_ROTATION = 30f
    const val PARTICLE_SPAWN_RATE = 5
    const val ROAD_SEGMENTS = 100
    const val SEGMENT_LENGTH = 0.05f
    const val STEERING_SMOOTHNESS = 0.15f // Suavizado del volante
}