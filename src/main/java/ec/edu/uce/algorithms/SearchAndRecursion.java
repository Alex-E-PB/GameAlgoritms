package ec.edu.uce.algorithms;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class SearchAndRecursion {

    // RECURSION — O(n) Call Stack memory:
    // Flood-fills all connected dark tiles (0) until hitting walls (1) or gates (3)
    public static void exploreRoomRecursive(int[][] map, int r, int c, List<Point> callOrder) {
        // BASE CASE: Stop recursion if out of bounds, wall (1), gate (3), or already lit (2)
        if (r < 0 || r >= map.length || c < 0 || c >= map[0].length || map[r][c] != 0) {
            return;
        }
        map[r][c] = 2; // Mark tile as lit/explored
        callOrder.add(new Point(c, r)); // Record step for visual wave animation

        exploreRoomRecursive(map, r + 1, c, callOrder); // Down
        exploreRoomRecursive(map, r - 1, c, callOrder); // Up
        exploreRoomRecursive(map, r, c + 1, callOrder); // Right
        exploreRoomRecursive(map, r, c - 1, callOrder); // Left
    }

    // ITERATION O(1) vs. RECURSION O(n): Factorial combo multiplier (capped at n <= 20 to avoid long overflow)
    public static long factorialIterative(int n) {
        int limit = Math.min(Math.max(n, 1), 20);
        long result = 1;
        for (int i = 2; i <= limit; i++) {
            result *= i;
        }
        return result;
    }

    public static long factorialRecursive(int n) {
        int limit = Math.min(Math.max(n, 1), 20);
        if (limit <= 1) return 1; // Base case
        return limit * factorialRecursive(limit - 1);
    }

    // LOGARITHMIC COMPLEXITY — O(log n): Halves the search interval at each step
    public static List<String> binarySearchVisual(int[] sortedArray, int target) {
        List<String> stepHistory = new ArrayList<>();
        int left = 0;
        int right = sortedArray.length - 1;
        int step = 1;

        while (left <= right) {
            int mid = (left + right) / 2;
            stepHistory.add("Step " + step + ": Range [" + left + ".." + right + "] -> Mid #" + mid + " (" + sortedArray[mid] + ")");
            if (sortedArray[mid] == target) {
                stepHistory.add("FOUND in " + step + " steps out of " + sortedArray.length + " keys!");
                break;
            } else if (sortedArray[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
            step++;
        }
        return stepHistory;
    }
}
