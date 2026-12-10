================================================================================
VISUAL ALGORITHM DUNGEON — JAVA SWING LABORATORY
================================================================================

1. PROJECT STRUCTURE
Package: ec.edu.uce.algorithms
  - Main.java                : Application entry point (launches the game window).
  - GamePanel.java           : 60 FPS game engine, controls, and live HUD metrics.
  - Sorting.java             : Bubble, Selection, Insertion, and Shell Sort.
  - SearchAndRecursion.java  : Recursive Flood-Fill, Factorial, and Binary Search.

2. HOW TO RUN
  1. Open the project in your Java IDE (IntelliJ IDEA, NetBeans, Eclipse, or VS Code)
     using JDK 17 or higher.
  2. Locate and run the main class:
     src/ec/edu/uce/algorithms/Main.java

  (Optional terminal execution from the src folder):
     javac ec/edu/uce/algorithms/*.java
     java ec.edu.uce.algorithms.Main

3. CONTROLS
  - W / A / S / D or Arrow Keys : Move character through the dungeon.
  - SPACE                       : Fire long-range projectile in facing direction.
  - 1 / 2 / 3                   : Trigger Bubble (1), Selection (2), or Shell (3) Sort.
  - B                           : Toggle the 10,000-element live Benchmark chart.
  - R                           : Restart the game.

4. HOW IT WORKS (ALGORITHM & COMPLEXITY SUMMARY)
This Pac-Man-style dungeon visualizes algorithmic complexity, memory behavior,
and sorting/searching algorithms in real time:

  * Iteration O(1) vs. Recursion O(n) [HUD Card 1]:
    - Game Loop (Iterative): Runs at 60 FPS using fixed O(1) memory to avoid
      StackOverflowError.
    - Dark Rooms (Recursive Flood-Fill): Stepping onto dark tiles triggers a
      recursive function that illuminates all connected floor tiles until hitting
      walls (base case), displaying the Call Stack depth.
    - Combo Multiplier: Computes n! (capped at n <= 20) both iteratively and
      recursively to verify identical outputs.

  * Live Big-O Complexity [HUD Card 2 & Card 4]:
    - O(1) Constant: Direct matrix tile lookups and score updates.
    - O(log n) Logarithmic: Touching the Yellow Chest runs Binary Search across
      10,000 sorted keys, finding the secret key in ~13 steps to unlock Double Shot.
    - O(n) Linear: Ghost pursuit AI updates proportionally to active enemies.
    - O(n^2) Quadratic: Nested loop checks every active bullet against every ghost.

  * Sorting Algorithms [HUD Card 3 & Entity Z-Order]:
    - Insertion Sort (Active every frame): Sorts the player and ghosts by Y-axis
      depth (Z#1, Z#2...) in nearly O(n) time because entity positions barely
      change between frames (adaptive performance).
    - Bubble Sort (Orange Gates / Key 1): Compares adjacent pairs to sort 6 bars
      and unlock passages.
    - Selection Sort (Purple Tile / Key 2): Finds the minimum element per pass
      (minimizing memory swaps) and activates 10s Eat Mode (blue edible ghosts).
    - Shell Sort (Green Tile / Key 3): Sorts via diminishing gap jumps (n/2 -> 1)
      to activate 10s Speed Turbo and outperforms all O(n^2) algorithms in the
      10,000-element Benchmark.
================================================================================
