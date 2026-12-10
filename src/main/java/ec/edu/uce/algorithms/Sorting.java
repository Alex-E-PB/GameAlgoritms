package ec.edu.uce.algorithms;

import java.util.List;

    public class Sorting {

        public record SortResult(long comparisons, long movements, double timeMs) {}

        // 1. BUBBLE SORT (with early-exit optimization)
        public static SortResult bubbleSort(int[] arr) {
            long comparisons = 0, movements = 0;
            long start = System.nanoTime();
            int n = arr.length;

            for (int i = 0; i < n - 1; i++) {
                boolean swapped = false;
                for (int j = 0; j < n - 1 - i; j++) {
                    comparisons++;
                    if (arr[j] > arr[j + 1]) {
                        int temp = arr[j];
                        arr[j] = arr[j + 1];
                        arr[j + 1] = temp;
                        movements += 2;
                        swapped = true;
                    }
                }
                if (!swapped) break;
            }
            return new SortResult(comparisons, movements, (System.nanoTime() - start) / 1_000_000.0);
        }

        // 2. SELECTION SORT (minimizes memory writes/swaps)
        public static SortResult selectionSort(int[] arr) {
            long comparisons = 0, movements = 0;
            long start = System.nanoTime();
            int n = arr.length;

            for (int i = 0; i < n - 1; i++) {
                int minIndex = i;
                for (int j = i + 1; j < n; j++) {
                    comparisons++;
                    if (arr[j] < arr[minIndex]) {
                        minIndex = j;
                    }
                }
                if (minIndex != i) {
                    int temp = arr[i];
                    arr[i] = arr[minIndex];
                    arr[minIndex] = temp;
                    movements += 2;
                }
            }
            return new SortResult(comparisons, movements, (System.nanoTime() - start) / 1_000_000.0);
        }

        // 3. INSERTION SORT (adaptive: O(n) when data is already nearly sorted)
        public static SortResult insertionSort(int[] arr) {
            long comparisons = 0, movements = 0;
            long start = System.nanoTime();
            int n = arr.length;

            for (int i = 1; i < n; i++) {
                int key = arr[i];
                int j = i - 1;
                while (j >= 0) {
                    comparisons++;
                    if (arr[j] > key) {
                        arr[j + 1] = arr[j];
                        movements++;
                        j--;
                    } else {
                        break;
                    }
                }
                arr[j + 1] = key;
                movements++;
            }
            return new SortResult(comparisons, movements, (System.nanoTime() - start) / 1_000_000.0);
        }

        // Live Insertion Sort used every frame to sort entities by Y-depth (Z-Order)
        public static int insertionSortEntities(List<GamePanel.Entity> list) {
            int comparisons = 0;
            for (int i = 1; i < list.size(); i++) {
                GamePanel.Entity key = list.get(i);
                int j = i - 1;
                while (j >= 0) {
                    comparisons++;
                    if (list.get(j).y > key.y) {
                        list.set(j + 1, list.get(j));
                        j--;
                    } else {
                        break; // Exits early because entities barely move between frames
                    }
                }
                list.set(j + 1, key);
            }
            return comparisons;
        }

        // 4. SHELL SORT (diminishing gap sequence: n/2, n/4... down to 1)
        public static SortResult shellSort(int[] arr) {
            long comparisons = 0, movements = 0;
            long start = System.nanoTime();
            int n = arr.length;

            for (int gap = n / 2; gap > 0; gap /= 2) {
                for (int i = gap; i < n; i++) {
                    int temp = arr[i];
                    int j = i;
                    while (j >= gap) {
                        comparisons++;
                        if (arr[j - gap] > temp) {
                            arr[j] = arr[j - gap];
                            movements++;
                            j -= gap;
                        } else {
                            break;
                        }
                    }
                    arr[j] = temp;
                    movements++;
                }
            }
            return new SortResult(comparisons, movements, (System.nanoTime() - start) / 1_000_000.0);
        }
    }

