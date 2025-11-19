package com.example.assignmentsixq4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

// The main activity of the application.
class MainActivity : ComponentActivity() {
    // Lazily initialize the BallViewModel.
    private val viewModel: BallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Set the content of the activity to our main game composable.
        setContent {
            GyroscopeBallGame(viewModel)
        }
    }

    // Called when the app becomes visible to the user.
    override fun onResume() {
        super.onResume()
        // Start listening to sensor data.
        viewModel.startSensor()
    }

    // Called when the app is no longer in the foreground.
    override fun onPause() {
        super.onPause()
        // Stop listening to sensor data to save power.
        viewModel.stopSensor()
    }
}

// Composable function that defines the game's UI.
@Composable
fun GyroscopeBallGame(viewModel: BallViewModel) {
    // Collect the game state and ball position from the ViewModel.
    val ballPosition by viewModel.ballPosition.collectAsState()
    val gameState by viewModel.gameState.collectAsState()

    // A Canvas that fills the entire screen for custom drawing.
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Call the drawing functions.
        drawMaze()
        drawGoal(viewModel.goalArea) // Draw the goal area
        drawBall(ballPosition)
    }

    // Show a dialog when the game state is "WON".
    if (gameState == GameState.WON) {
        AlertDialog(
            onDismissRequest = { viewModel.restartGame() },
            title = { Text(text = "You Won!") },
            text = { Text(text = "Congratulations, you've completed the maze.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.restartGame() }
                ) {
                    Text("Restart")
                }
            }
        )
    }
}

// An extension function on DrawScope to draw the ball.
private fun DrawScope.drawBall(position: Offset) {
    drawCircle(
        color = Color.Red,
        radius = 50f,
        center = position
    )
}

// An extension function on DrawScope to draw the goal star.
private fun DrawScope.drawGoal(goalRect: androidx.compose.ui.geometry.Rect) {
    val starPath = createStarPath(center = goalRect.center, outerRadius = 80f, innerRadius = 40f)
    drawPath(
        path = starPath,
        color = Color.Yellow
    )
}

// Helper function to create a Path for a 5-pointed star.
private fun createStarPath(center: Offset, outerRadius: Float, innerRadius: Float): Path {
    return Path().apply {
        val numPoints = 5
        val angleIncrement = (2 * Math.PI / (numPoints * 2)).toFloat()
        var angle = -Math.PI.toFloat() / 2 // Start at the top point

        moveTo(center.x + outerRadius * cos(angle), center.y + outerRadius * sin(angle))
        for (i in 0 until numPoints * 2) {
            val radius = if (i % 2 == 0) outerRadius else innerRadius
            lineTo(center.x + radius * cos(angle), center.y + radius * sin(angle))
            angle += angleIncrement
        }
        close()
    }
}

// An extension function on DrawScope to draw the maze walls.
private fun DrawScope.drawMaze() {
    val wallColor = Color.Blue
    // Outer boundaries (for visual representation)
    drawRect(color = wallColor, topLeft = Offset(0f, 0f), size = Size(size.width, 10f)) // Top
    drawRect(color = wallColor, topLeft = Offset(0f, 0f), size = Size(10f, size.height)) // Left
    drawRect(color = wallColor, topLeft = Offset(size.width - 10f, 0f), size = Size(10f, size.height)) // Right
    drawRect(color = wallColor, topLeft = Offset(0f, size.height - 10f), size = Size(size.width, 10f)) // Bottom

    // Inner maze walls - these must match the Rects defined in the ViewModel
    drawRect(color = wallColor, topLeft = Offset(0f, 400f), size = Size(800f, 50f))
    drawRect(color = wallColor, topLeft = Offset(300f, 800f), size = Size(size.width - 300f, 50f))
    drawRect(color = wallColor, topLeft = Offset(0f, 1200f), size = Size(600f, 50f))
    drawRect(color = wallColor, topLeft = Offset(500f, 1600f), size = Size(size.width - 500f, 50f))
}
