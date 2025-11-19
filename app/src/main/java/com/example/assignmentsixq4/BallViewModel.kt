package com.example.assignmentsixq4

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Enum to represent the current state of the game.
enum class GameState {
    PLAYING,
    WON
}

// ViewModel to manage the game's state and sensor interactions.
class BallViewModel(application: Application) : AndroidViewModel(application) {

    // System service to manage sensors.
    private val sensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    // The gyroscope sensor instance.
    private val gyroscopeSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    // A state flow to hold the ball's current position (x, y).
    private val _ballPosition = MutableStateFlow(Offset(150f, 150f)) // Starting position
    // Expose the ball position as an immutable StateFlow for the UI to observe.
    val ballPosition = _ballPosition.asStateFlow()

    // A state flow to hold the current game state.
    private val _gameState = MutableStateFlow(GameState.PLAYING)
    val gameState = _gameState.asStateFlow()

    private val ballRadius = 50f
    private val startingPosition = Offset(150f, 150f)

    // Define the maze walls as a list of Rect objects.
    private val walls = listOf(
        // Outer boundaries (assuming screen size for simplicity, adjust as needed)
        Rect(0f, 0f, 1080f, 10f), // Top
        Rect(0f, 0f, 10f, 2200f), // Left
        Rect(1070f, 0f, 1080f, 2200f), // Right
        Rect(0f, 2190f, 1080f, 2200f), // Bottom
        // Inner maze walls
        Rect(0f, 400f, 800f, 450f),
        Rect(300f, 800f, 1080f, 850f),
        Rect(0f, 1200f, 600f, 1250f),
        Rect(500f, 1600f, 1080f, 1650f)
    )

    // Define the goal area for the maze.
    val goalArea = Rect(880f, 1990f, 1080f, 2190f)

    // Listener to receive updates from the gyroscope sensor.
    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            // Only update the ball's position if the game is in the "PLAYING" state.
            if (_gameState.value != GameState.PLAYING) return

            event?.let {
                // Calculate the potential new position based on sensor data.
                val dx = -it.values[1] * 15 // Tilt left/right
                val dy = it.values[0] * 15  // Tilt forward/backward

                var newX = _ballPosition.value.x + dx
                var newY = _ballPosition.value.y + dy

                // Create a bounding box for the ball at its potential new position.
                val ballRect = Rect(
                    left = newX - ballRadius,
                    top = newY - ballRadius,
                    right = newX + ballRadius,
                    bottom = newY + ballRadius
                )

                // Check for collisions with each wall.
                var collided = false
                for (wall in walls) {
                    if (ballRect.overlaps(wall)) {
                        collided = true
                        break // A collision was found, no need to check other walls.
                    }
                }

                // If no collision, update the position. Otherwise, keep the old one.
                if (!collided) {
                    _ballPosition.value = Offset(newX, newY)

                    // After moving, check if the ball has reached the goal.
                    val ballCenterRect = Rect(center = _ballPosition.value, radius = 1f)
                    if (ballCenterRect.overlaps(goalArea)) {
                        _gameState.value = GameState.WON
                    }
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // This method is not needed for this example, but it's required to implement.
        }
    }

    // Function to restart the game.
    fun restartGame() {
        _ballPosition.value = startingPosition // Reset ball to the start.
        _gameState.value = GameState.PLAYING // Set the game state back to playing.
    }

    // Registers the sensor listener to start receiving updates.
    fun startSensor() {
        sensorManager.registerListener(
            sensorListener,
            gyroscopeSensor,
            SensorManager.SENSOR_DELAY_GAME // Use a delay suitable for games.
        )
    }

    // Unregisters the sensor listener to stop receiving updates and save battery.
    fun stopSensor() {
        sensorManager.unregisterListener(sensorListener)
    }
}
