# Assignment Six – Q4: Gyroscope-Controlled Ball Game

## Overview
**Gyroscope-Controlled Ball Game** is a simple physics-style maze game built with **Jetpack Compose** and **Canvas**.  
A ball moves around the screen based on the **phone’s tilt**, and your goal is to **guide the ball to the star** without getting stuck on the walls.

---

## Features
- 🎮 **Tilt-Based Controls**
  - Uses the **gyroscope** to detect phone tilt  
  - Ball movement responds to device orientation (forward, backward, left, right)

- ⚪ **Ball Movement**
  - A circle (ball) is drawn on a **Canvas**  
  - Position updates in real time based on gyroscope data  

- ⭐ **Goal: Reach the Star**
  - A star on the screen marks the **finish point**  
  - The objective of the game is to **navigate the ball to the star**

- 🧱 **Maze & Obstacles**
  - Static walls and obstacles rendered on the Canvas  
  - You must carefully navigate around them to reach the star

- 🎨 **Compose UI**
  - Smooth drawing and updates using Jetpack Compose’s Canvas API  
  - Lightweight, responsive game loop

---

## How to Run
```bash
git clone https://github.com/cangokmen/CS501-AssignmentSixQ4
# Open in Android Studio and run on a physical device
# (A real device is required for gyroscope input)
```

## How to Use
1. **Launch the app** on a physical Android device.
2. **Hold the phone flat** and gently tilt it:
   - Tilt forward/backward to move the ball up or down  
   - Tilt left/right to move the ball sideways  
3. **Navigate the ball through the maze** while avoiding walls and obstacles.
4. Your goal is to **reach the star** with the ball to complete the level.
