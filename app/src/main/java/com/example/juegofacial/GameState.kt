
package com.example.juegofacial

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.random.Random

data class GameState(
    val carPosition: Offset = Offset(0f, 0f),
    val obstacles: List<Obstacle> = emptyList(),
    val score: Int = 0,
    val isGameOver: Boolean = false,
    val gameSpeed: Float = 8f
)

data class Obstacle(
    val id: Int,
    val position: Offset,
    val size: Size = Size(80f, 80f)
) {
    fun moveDown(speed: Float): Obstacle {
        return copy(position = Offset(position.x, position.y + speed))
    }

    fun isOffScreen(screenHeight: Float): Boolean {
        return position.y > screenHeight
    }

    fun collidesWith(carRect: androidx.compose.ui.geometry.Rect): Boolean {
        val obstacleRect = androidx.compose.ui.geometry.Rect(
            position,
            size
        )
        return obstacleRect.overlaps(carRect)
    }
}

object GameConfig {
    const val CAR_WIDTH = 80f
    const val CAR_HEIGHT = 120f
    const val OBSTACLE_SPAWN_DELAY = 1500L // milisegundos
    const val HEAD_ROTATION_MULTIPLIER = 25f // Sensibilidad del movimiento
    const val MAX_HEAD_ROTATION = 30f // Grados máximos esperados
}