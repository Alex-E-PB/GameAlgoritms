package ec.edu.uce.algorithms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    static final int TILE_SIZE = 48;
    static final int ROWS = 11;
    static final int COLS = 14;

    // Map tile codes:
    // 0 = Dark Room (triggers Recursion), 1 = Wall, 2 = Lit Floor,
    // 3 = Bubble Sort Gate, 4 = Binary Search Chest O(log n),
    // 5 = Selection Sort Armory, 6 = Shell Sort Turbo Tile
    private final int[][] baseMap = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,0,0,0,1,0,0,0,0,1,0,0,4,1},
            {1,0,0,0,3,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,1,0,0,0,0,1,0,0,0,1},
            {1,1,0,1,1,1,3,1,1,1,1,0,1,1},
            {1,0,0,0,1,0,0,0,0,1,0,0,0,1},
            {1,0,0,0,0,0,5,0,0,0,0,0,0,1},
            {1,0,0,0,1,0,0,0,0,1,0,0,0,1},
            {1,1,0,1,1,1,1,1,1,1,1,0,1,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,6,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };
    private final int[][] map = new int[ROWS][COLS];
    private final int[][] tileGlow = new int[ROWS][COLS];

    static class Entity {
        double x, y;
        boolean isPlayer;
        Color color;
        String label;

        Entity(double x, double y, boolean isPlayer, Color color, String label) {
            this.x = x; this.y = y; this.isPlayer = isPlayer; this.color = color; this.label = label;
        }
    }

    static class Bullet {
        double x, y, vx, vy;
        Bullet(double x, double y, double vx, double vy) { this.x = x; this.y = y; this.vx = vx; this.vy = vy; }
    }

    private double playerX = 72, playerY = 72;
    private int facingAngle = 0; // 0=Right, 90=Up, 180=Left, 270=Down
    private int lives = 5;
    private int score = 0;
    private int combo = 1;
    private int enemiesDefeated = 0;
    private int roomsExplored = 0;

    // Temporary power-ups
    private boolean eatModeActive = false;
    private int eatModeTimer = 0;
    private int shellTurboTimer = 0;
    private boolean doubleShotActive = false;
    private final boolean[] keys = new boolean[256];

    private final List<Entity> enemies = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<Point> recursiveAnimQueue = new ArrayList<>();

    // Top feedback banner
    private String bannerTitle = "WELCOME TO THE ALGORITHM DUNGEON!";
    private String bannerDetail = "Move with WASD/Arrows and shoot across corridors with SPACE.";
    private Color bannerColor = new Color(41, 128, 185);
    private int bannerTimer = 240;

    // Step-by-step sorting visualizer
    private String activeAlgorithm = "IDLE";
    private String stepExplanation = "Step on a special tile or press 1, 2, or 3 to sort bars";
    private final int[] visualBars = {60, 15, 48, 10, 52, 24};
    private int idxA = -1, idxB = -1, currentGap = 0;
    private int b_i = 0, b_j = 0;
    private int s_i = 0, s_j = 1, s_min = 0;
    private int sh_gap = 3, sh_i = 3, sh_j = 3, sh_temp = 0;
    private boolean sh_inWhile = false;
    private int animTick = 0;

    // Live metrics and end-screen states
    private long iterativeFrame = 0;
    private int lastStackCalls = 0;
    private long quadraticOps = 0;
    private int insertionZComps = 0;
    private List<String> logNSteps = new ArrayList<>();
    private boolean showBenchmark = false;
    private boolean gameOver = false;
    private double tBubble = 0, tSelection = 0, tInsertion = 0, tShell = 0;

    private final Random rand = new Random();

    public GamePanel() {
        setPreferredSize(new Dimension(COLS * TILE_SIZE + 375, ROWS * TILE_SIZE));
        setBackground(new Color(18, 22, 32));
        setFocusable(true);
        addKeyListener(this);
        resetGame();
        new Timer(16, this).start(); // Iterative 60 FPS game loop (O(1) RAM)
    }

    private void showBanner(String title, String detail, Color color) {
        this.bannerTitle = title;
        this.bannerDetail = detail;
        this.bannerColor = color;
        this.bannerTimer = 230;
    }

    private void resetGame() {
        for (int r = 0; r < ROWS; r++) {
            map[r] = baseMap[r].clone();
            tileGlow[r] = new int[COLS];
        }
        playerX = 72; playerY = 72;
        facingAngle = 0;
        lives = 5; score = 0; combo = 1;
        enemiesDefeated = 0;
        roomsExplored = 1;
        eatModeActive = false; eatModeTimer = 0;
        shellTurboTimer = 0;
        doubleShotActive = false;
        showBenchmark = false;
        gameOver = false;
        activeAlgorithm = "IDLE";
        stepExplanation = "Step on a special tile or press 1, 2, or 3 to sort bars";
        logNSteps.clear();
        enemies.clear(); bullets.clear();
        recursiveAnimQueue.clear();

        SearchAndRecursion.exploreRoomRecursive(map, 1, 1, recursiveAnimQueue);
        lastStackCalls = recursiveAnimQueue.size();
        showBanner("RECURSION ACTIVATED (Flood-Fill)",
                "Lit up the starting room by stacking " + lastStackCalls + " calls in O(n) memory.",
                new Color(41, 128, 185));

        for (int i = 0; i < 4; i++) spawnEnemy();
    }

    private void spawnEnemy() {
        int r, c;
        do {
            r = 1 + rand.nextInt(ROWS - 2);
            c = 1 + rand.nextInt(COLS - 2);
        } while ((map[r][c] != 2 && map[r][c] != 0) || Math.hypot(c * TILE_SIZE - playerX, r * TILE_SIZE - playerY) < 140);
        enemies.add(new Entity(c * TILE_SIZE + 10, r * TILE_SIZE + 10, false, new Color(231, 76, 60), "Enemy"));
    }

    private void startSortingAnimation(String type) {
        for (int i = 0; i < visualBars.length; i++) {
            visualBars[i] = 12 + rand.nextInt(52);
        }
        activeAlgorithm = type;
        idxA = -1; idxB = -1; currentGap = 0;

        if (type.equals("BUBBLE")) {
            b_i = 0; b_j = 0;
            stepExplanation = "Comparing adjacent pairs (j vs j+1)...";
            showBanner("BUBBLE SORT ACTIVATED (Orange Gate)",
                    "Compares neighbors in pairs (red) and bubbles larger values right.",
                    new Color(230, 126, 34));
        } else if (type.equals("SELECTION")) {
            s_i = 0; s_j = 1; s_min = 0;
            stepExplanation = "Scanning forward to find the global minimum...";
            showBanner("SELECTION SORT ACTIVATED (Purple Power)",
                    "Finds the minimum value ahead and performs 1 swap per pass.",
                    new Color(155, 89, 182));
        } else if (type.equals("SHELL")) {
            sh_gap = visualBars.length / 2;
            sh_i = sh_gap; sh_j = sh_i; sh_temp = visualBars[sh_i]; sh_inWhile = false;
            stepExplanation = "Jumping across gap bridges = " + sh_gap + "...";
            showBanner("SHELL SORT ACTIVATED (Green Turbo)",
                    "Sorts using wide gap jumps (n/2 -> 1) and activates Speed Turbo.",
                    new Color(39, 174, 96));
        }
    }

    private void stepSortingAnimation() {
        int n = visualBars.length;
        if (activeAlgorithm.equals("BUBBLE")) {
            if (b_i < n - 1) {
                idxA = b_j; idxB = b_j + 1;
                stepExplanation = "Neighbors: [" + visualBars[idxA] + "] vs [" + visualBars[idxB] + "]";
                if (visualBars[b_j] > visualBars[b_j + 1]) {
                    int t = visualBars[b_j];
                    visualBars[b_j] = visualBars[b_j + 1];
                    visualBars[b_j + 1] = t;
                }
                b_j++;
                if (b_j >= n - 1 - b_i) { b_j = 0; b_i++; }
            } else {
                activeAlgorithm = "BUBBLE DONE";
                idxA = -1; idxB = -1;
                stepExplanation = "Sorted! Bars are ordered (press 1 to replay).";
                unlockBubbleGates();
                showBanner("BUBBLE SORT GATE UNLOCKED!",
                        "All 6 bars are sorted. You can now cross into the next rooms.",
                        new Color(46, 204, 113));
            }
        } else if (activeAlgorithm.equals("SELECTION")) {
            if (s_i < n - 1) {
                idxA = s_min; idxB = s_j;
                stepExplanation = "Current min [" + visualBars[s_min] + "] vs [" + visualBars[s_j] + "]";
                if (visualBars[s_j] < visualBars[s_min]) s_min = s_j;
                s_j++;
                if (s_j >= n) {
                    int t = visualBars[s_i];
                    visualBars[s_i] = visualBars[s_min];
                    visualBars[s_min] = t;
                    s_i++; s_min = s_i; s_j = s_i + 1;
                }
            } else {
                activeAlgorithm = "SELECTION DONE";
                idxA = -1; idxB = -1;
                stepExplanation = "Sorted! Eat Mode active (press 2 to replay).";
                eatModeActive = true;
                eatModeTimer = 600;
                score += 150;
                showBanner("SELECTION SORT POWER ACTIVATED!",
                        "Ghosts turned blue for 10s: touch them to eat them!",
                        new Color(155, 89, 182));
            }
        } else if (activeAlgorithm.equals("SHELL")) {
            if (sh_gap > 0) {
                currentGap = sh_gap;
                if (!sh_inWhile) {
                    if (sh_i < n) {
                        sh_temp = visualBars[sh_i];
                        sh_j = sh_i;
                        sh_inWhile = true;
                    } else {
                        sh_gap /= 2;
                        if (sh_gap > 0) sh_i = sh_gap;
                    }
                }
                if (sh_inWhile && sh_gap > 0) {
                    idxA = sh_j - sh_gap; idxB = sh_j;
                    stepExplanation = "Gap bridge=" + sh_gap + ": pos[" + idxA + "] vs pos[" + idxB + "]";
                    if (sh_j >= sh_gap && visualBars[sh_j - sh_gap] > sh_temp) {
                        visualBars[sh_j] = visualBars[sh_j - sh_gap];
                        sh_j -= sh_gap;
                    } else {
                        visualBars[sh_j] = sh_temp;
                        sh_inWhile = false;
                        sh_i++;
                    }
                }
            } else {
                activeAlgorithm = "SHELL DONE";
                idxA = -1; idxB = -1; currentGap = 0;
                stepExplanation = "Sorted! Speed Turbo active (press B for Benchmark).";
                shellTurboTimer = 600;
                score += 250;
                showBanner("SHELL SORT TURBO ACTIVATED!",
                        "Sorted via gap jumps. Extra speed for 10s! Press [B] for Benchmark.",
                        new Color(39, 174, 96));
            }
        }
    }

    private void unlockBubbleGates() {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (map[r][c] == 3) map[r][c] = 2;
        score += 100;
    }

    private void triggerBinarySearchChest() {
        int n = 10000;
        int[] keysArr = new int[n];
        for (int i = 0; i < n; i++) keysArr[i] = i * 3 + 7;
        int secretKey = keysArr[rand.nextInt(n)];
        logNSteps = SearchAndRecursion.binarySearchVisual(keysArr, secretKey);
        doubleShotActive = true;
        score += 300;
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (map[r][c] == 4) map[r][c] = 2;

        showBanner("BINARY SEARCH O(log n) COMPLETED",
                "Found the key among 10,000 codes in " + (logNSteps.size() - 1) + " steps. Double Shot unlocked!",
                new Color(241, 196, 15));
    }

    private void runBenchmarkTimes() {
        int n = 10000;
        int[] base = new Random(42).ints(n, 1, 50000).toArray();
        tBubble = Sorting.bubbleSort(base.clone()).timeMs();
        tSelection = Sorting.selectionSort(base.clone()).timeMs();
        tInsertion = Sorting.insertionSort(base.clone()).timeMs();
        tShell = Sorting.shellSort(base.clone()).timeMs();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        iterativeFrame++;
        if (bannerTimer > 0) bannerTimer--;

        if (!recursiveAnimQueue.isEmpty() && iterativeFrame % 2 == 0) {
            Point p = recursiveAnimQueue.remove(0);
            tileGlow[p.y][p.x] = 25;
        }
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (tileGlow[r][c] > 0) tileGlow[r][c]--;

        if (activeAlgorithm.equals("BUBBLE") || activeAlgorithm.equals("SELECTION") || activeAlgorithm.equals("SHELL")) {
            if (++animTick % 9 == 0) stepSortingAnimation();
        }

        if (gameOver || showBenchmark) { repaint(); return; }

        if (eatModeActive && --eatModeTimer <= 0) {
            eatModeActive = false;
            showBanner("POWER MODE ENDED", "Ghosts are dangerous again. Shoot with SPACE!", new Color(231, 76, 60));
        }
        if (shellTurboTimer > 0) shellTurboTimer--;

        // Player movement
        double dx = 0, dy = 0;
        if (keys[KeyEvent.VK_W] || keys[KeyEvent.VK_UP]) { dy -= 1; facingAngle = 90; }
        if (keys[KeyEvent.VK_S] || keys[KeyEvent.VK_DOWN]) { dy += 1; facingAngle = 270; }
        if (keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT]) { dx -= 1; facingAngle = 180; }
        if (keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT]) { dx += 1; facingAngle = 0; }

        if (dx != 0 || dy != 0) {
            double len = Math.hypot(dx, dy);
            double speed = (shellTurboTimer > 0) ? 5.2 : 3.6;
            double nx = playerX + (dx / len) * speed;
            double ny = playerY + (dy / len) * speed;
            if (!entityHitsWall(nx, playerY)) playerX = nx;
            if (!entityHitsWall(playerX, ny)) playerY = ny;
        }

        int centerR = (int) ((playerY + 14) / TILE_SIZE);
        int centerC = (int) ((playerX + 14) / TILE_SIZE);

        // 1. Dark room -> RECURSION
        if (map[centerR][centerC] == 0) {
            List<Point> newWave = new ArrayList<>();
            SearchAndRecursion.exploreRoomRecursive(map, centerR, centerC, newWave);
            lastStackCalls = newWave.size();
            recursiveAnimQueue.addAll(newWave);
            roomsExplored++;
            score += 50;
            showBanner("RECURSION ACTIVATED (Flood-Fill)",
                    "Room #" + roomsExplored + " lit up via " + lastStackCalls + " stacked recursive calls.",
                    new Color(52, 152, 219));
        }
        // 2. Binary Search Chest -> O(log n)
        if (map[centerR][centerC] == 4) triggerBinarySearchChest();
        // 3. Selection Sort Armory
        if (map[centerR][centerC] == 5) {
            map[centerR][centerC] = 2;
            startSortingAnimation("SELECTION");
        }
        // 4. Shell Sort Turbo Tile
        if (map[centerR][centerC] == 6) {
            map[centerR][centerC] = 2;
            startSortingAnimation("SHELL");
        }
        // 5. Bubble Sort Gate
        if (!activeAlgorithm.equals("BUBBLE")) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = centerR + dr, nc = centerC + dc;
                    if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && map[nr][nc] == 3) {
                        startSortingAnimation("BUBBLE");
                    }
                }
            }
        }

        // Ghosts AI -> Linear O(n)
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Entity en = enemies.get(i);
            double angle = Math.atan2(playerY - en.y, playerX - en.x);
            double dir = eatModeActive ? -1.1 : 1.3;
            double ex = en.x + Math.cos(angle) * dir;
            double ey = en.y + Math.sin(angle) * dir;
            if (!entityHitsWall(ex, en.y)) en.x = ex;
            if (!entityHitsWall(en.x, ey)) en.y = ey;

            if (Math.hypot(playerX - en.x, playerY - en.y) < 22) {
                if (eatModeActive) {
                    enemies.remove(i);
                    enemiesDefeated++;
                    combo = Math.min(combo + 1, 20);
                    score += 50 * combo;
                    spawnEnemy();
                } else {
                    lives--;
                    combo = 1;
                    en.x = 72; en.y = 420;
                    if (lives <= 0) {
                        runBenchmarkTimes();
                        gameOver = true;
                        return;
                    }
                    showBanner("HIT TAKEN!", lives + " lives remaining. Shoot from afar with SPACE.", new Color(231, 76, 60));
                }
            }
        }

        // Bullets vs Ghosts -> Quadratic O(n^2)
        quadraticOps = (long) bullets.size() * enemies.size();
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            b.x += b.vx;
            b.y += b.vy;

            if (bulletHitsWall(b.x, b.y)) {
                bullets.remove(i);
                continue;
            }

            for (int j = enemies.size() - 1; j >= 0; j--) {
                Entity en = enemies.get(j);
                if (Math.hypot(b.x - (en.x + 13), b.y - (en.y + 13)) < 22) {
                    enemies.remove(j);
                    bullets.remove(i);
                    enemiesDefeated++;
                    combo = Math.min(combo + 1, 20);
                    score += 25 * combo;
                    spawnEnemy();
                    break;
                }
            }
        }

        if (iterativeFrame % 220 == 0 && enemies.size() < 6) spawnEnemy();
        repaint();
    }

    private boolean entityHitsWall(double x, double y) {
        int[] off = {3, 23};
        for (int ox : off) for (int oy : off) {
            int c = (int) ((x + ox) / TILE_SIZE);
            int r = (int) ((y + oy) / TILE_SIZE);
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS || map[r][c] == 1 || map[r][c] == 3) return true;
        }
        return false;
    }

    private boolean bulletHitsWall(double bx, double by) {
        int[] off = {-3, 3};
        for (int ox : off) for (int oy : off) {
            int c = (int) ((bx + ox) / TILE_SIZE);
            int r = (int) ((by + oy) / TILE_SIZE);
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS || map[r][c] == 1 || map[r][c] == 3) return true;
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. DUNGEON MAP
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int x = c * TILE_SIZE, y = r * TILE_SIZE;
                int tile = map[r][c];

                if (tile == 1) {
                    g2.setColor(new Color(44, 52, 74));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                } else if (tile == 0) {
                    g2.setColor(new Color(26, 30, 42));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                    g2.setColor(new Color(110, 125, 160));
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                    g2.drawString("Dark", x + 13, y + 22);
                    g2.drawString("(Rec)", x + 12, y + 33);
                } else if (tile == 2) {
                    int b = tileGlow[r][c] * 3;
                    g2.setColor(new Color(Math.min(255, 225 + b), Math.min(255, 218 + b), Math.max(150, 195 - b)));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                } else if (tile == 3) {
                    g2.setColor(new Color(230, 126, 34));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g2.drawString("BUBBLE", x + 4, y + 21);
                    g2.drawString("SORT", x + 10, y + 33);
                } else if (tile == 4) {
                    g2.setColor(new Color(241, 196, 15));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g2.drawString("CHEST", x + 7, y + 21);
                    g2.drawString("O(log n)", x + 4, y + 33);
                } else if (tile == 5) {
                    g2.setColor(new Color(155, 89, 182));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g2.drawString("SELECT", x + 5, y + 21);
                    g2.drawString("SORT", x + 10, y + 33);
                } else if (tile == 6) {
                    g2.setColor(new Color(39, 174, 96));
                    g2.fillRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g2.drawString("SHELL", x + 8, y + 21);
                    g2.drawString("SORT", x + 10, y + 33);
                }
            }
        }

        // 2. LIVE INSERTION SORT (sorts Z-Order depth from top to bottom)
        List<Entity> allEntities = new ArrayList<>();
        Color playerColor = eatModeActive ? new Color(155, 89, 182)
                : (shellTurboTimer > 0 ? new Color(46, 204, 113) : new Color(241, 196, 15));
        allEntities.add(new Entity(playerX, playerY, true, playerColor, "YOU"));
        allEntities.addAll(enemies);
        insertionZComps = Sorting.insertionSortEntities(allEntities);

        for (int i = 0; i < allEntities.size(); i++) {
            Entity ent = allEntities.get(i);
            int ex = (int) ent.x;
            int ey = (int) ent.y;

            if (ent.isPlayer) {
                int mouthAngle = (int) (Math.abs(Math.sin(iterativeFrame * 0.25)) * 35);
                g2.setColor(ent.color);
                g2.fillArc(ex, ey, 28, 28, facingAngle + mouthAngle, 360 - mouthAngle * 2);
                g2.setColor(Color.BLACK);
                g2.drawArc(ex, ey, 28, 28, facingAngle + mouthAngle, 360 - mouthAngle * 2);
                int eyeX = (facingAngle == 180) ? ex + 14 : ex + 10;
                int eyeY = (facingAngle == 270) ? ey + 14 : ey + 5;
                g2.fillOval(eyeX, eyeY, 5, 5);
            } else {
                g2.setColor(eatModeActive ? new Color(52, 152, 219) : ent.color);
                g2.fillArc(ex, ey, 26, 22, 0, 180);
                g2.fillRect(ex, ey + 10, 26, 14);
                g2.setColor(Color.WHITE);
                g2.fillOval(ex + 5, ey + 6, 6, 7);
                g2.fillOval(ex + 15, ey + 6, 6, 7);
                g2.setColor(Color.BLACK);
                g2.fillOval(ex + 7, ey + 8, 3, 3);
                g2.fillOval(ex + 17, ey + 8, 3, 3);
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.setColor(new Color(40, 40, 40));
            g2.drawString("Z#" + (i + 1), ex + 4, ey - 2);
        }

        // 3. BULLETS WITH TRAIL
        for (Bullet b : bullets) {
            g2.setColor(new Color(52, 152, 219, 110));
            g2.fillOval((int) (b.x - b.vx - 4), (int) (b.y - b.vy - 4), 8, 8);
            g2.setColor(new Color(0, 210, 255));
            g2.fillOval((int) b.x - 5, (int) b.y - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawOval((int) b.x - 5, (int) b.y - 5, 10, 10);
        }

        // 4. TOP FEEDBACK BANNER
        if (bannerTimer > 0 && !gameOver && !showBenchmark) {
            g2.setColor(new Color(15, 20, 30, 225));
            g2.fillRoundRect(16, 12, COLS * TILE_SIZE - 32, 46, 12, 12);
            g2.setColor(bannerColor);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(16, 12, COLS * TILE_SIZE - 32, 46, 12, 12);
            g2.setStroke(new BasicStroke(1f));

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(bannerTitle, 28, 30);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.drawString(bannerDetail, 28, 47);
        }

        // 5. RIGHT HUD PANEL WITH LABELED METRIC CARDS
        int hx = COLS * TILE_SIZE + 12;
        int cardWidth = 352;

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("LIVES: " + lives + "   |   SCORE: " + score + "   |   COMBO: x" + combo, hx, 24);

        // CARD 1
        drawCard(g2, hx, 34, cardWidth, 80, "1. ITERATION O(1) vs. RECURSION O(n)", new Color(52, 152, 219));
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("• Game Loop (Iterative — O(1) fixed RAM): Frame #" + iterativeFrame, hx + 10, 66);
        g2.drawString("• Lit Rooms (Recursive — O(n) Call Stack): " + lastStackCalls + " calls", hx + 10, 83);
        long factIt = SearchAndRecursion.factorialIterative(combo);
        long factRec = SearchAndRecursion.factorialRecursive(combo);
        g2.drawString("• Combo Factorial (" + combo + "!): Iter=" + factIt + " | Rec=" + factRec, hx + 10, 100);

        // CARD 2
        drawCard(g2, hx, 122, cardWidth, 80, "2. LIVE BIG-O COMPLEXITY", new Color(231, 76, 60));
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("• Move Ghosts — Linear O(n): " + enemies.size() + " steps/frame", hx + 10, 154);
        g2.drawString("• Bullets vs Ghosts — Quadratic O(n²): " + bullets.size() + " × " + enemies.size() + " = " + quadraticOps, hx + 10, 171);
        g2.drawString("• Z-Order (60/sec) — Insertion Sort: " + insertionZComps + " comps", hx + 10, 188);

        // CARD 3
        drawCard(g2, hx, 210, cardWidth, 162, "3. STEP-BY-STEP SORTING (Zones / Keys 1-2-3)", new Color(46, 204, 113));
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("Status: " + activeAlgorithm + (currentGap > 0 ? " (Gap bridge = " + currentGap + ")" : ""), hx + 10, 241);
        g2.setColor(new Color(180, 220, 195));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString(stepExplanation, hx + 10, 257);

        for (int i = 0; i < visualBars.length; i++) {
            int bx = hx + 16 + i * 52;
            int barHeight = visualBars[i];
            int by = 332 - barHeight;

            if (i == idxA || i == idxB) g2.setColor(new Color(231, 76, 60));
            else if (activeAlgorithm.endsWith("DONE")) g2.setColor(new Color(46, 204, 113));
            else g2.setColor(new Color(52, 152, 219));

            g2.fillRect(bx, by, 36, barHeight);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString(String.valueOf(visualBars[i]), bx + 11, by - 3);
        }
        if (activeAlgorithm.equals("SHELL") && idxA >= 0 && idxB >= 0) {
            g2.setColor(Color.YELLOW);
            g2.drawArc(hx + 16 + idxA * 52 + 18, 334, (idxB - idxA) * 52, 14, 180, 180);
        }
        g2.setColor(Color.GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString("When all bars turn green, the algorithm has finished sorting.", hx + 10, 362);

        // CARD 4
        drawCard(g2, hx, 380, cardWidth, 88, "4. BINARY SEARCH O(log n) — YELLOW CHEST", new Color(241, 196, 15));
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        if (logNSteps.isEmpty()) {
            g2.drawString("Touch the yellow chest to search 10,000 keys", hx + 10, 412);
            g2.drawString("by halving the search range in ~13 steps.", hx + 10, 427);
        } else {
            int start = Math.max(0, logNSteps.size() - 4);
            for (int i = start; i < logNSteps.size(); i++) {
                g2.drawString(logNSteps.get(i), hx + 10, 410 + (i - start) * 14);
            }
        }

        g2.setColor(new Color(160, 175, 200));
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString("WASD/Arrows: Move  |  SPACE: Long-range shot", hx, 488);
        g2.drawString("Hotkeys: [1] Bubble  [2] Selection  [3] Shell  [B] Benchmark  [R] Restart", hx, 505);

        // 6A. GAME OVER SCREEN (ONLY WHEN LIVES REACH 0)
        if (gameOver) {
            g2.setColor(new Color(10, 14, 22, 240));
            g2.fillRect(35, 55, 600, 410);
            g2.setColor(new Color(231, 76, 60));
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            g2.drawString("GAME OVER — OUT OF LIVES", 180, 95);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("RUN SUMMARY:", 70, 132);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.drawString("• Final Score Achieved: " + score + " pts", 85, 155);
            g2.drawString("• Rooms Discovered via Recursion: " + roomsExplored + " rooms", 85, 176);
            g2.drawString("• Ghosts Defeated: " + enemiesDefeated, 85, 197);

            g2.setColor(new Color(243, 156, 18));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("FINAL BENCHMARK OF ALL 4 ALGORITHMS (n = 10,000 items):", 70, 232);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.drawString(String.format("1. Bubble Sort:    %.3f ms  (Slowest — O(n²))", tBubble), 85, 256);
            g2.drawString(String.format("2. Selection Sort: %.3f ms  (Minimal swaps — O(n²))", tSelection), 85, 278);
            g2.drawString(String.format("3. Insertion Sort: %.3f ms  (Best for small / nearly sorted lists)", tInsertion), 85, 300);
            g2.setColor(new Color(46, 204, 113));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(String.format("4. Shell Sort:     %.3f ms  (FASTEST! Uses gap jumps & O(1) RAM)", tShell), 85, 324);

            drawBenchmarkBars(g2, 85, 340);

            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("Press R to start a new game", 225, 445);
        }
        // 6B. MANUAL BENCHMARK OVERLAY (KEY B)
        else if (showBenchmark) {
            g2.setColor(new Color(10, 14, 22, 238));
            g2.fillRect(35, 65, 600, 390);
            g2.setColor(new Color(46, 204, 113));
            g2.setFont(new Font("SansSerif", Font.BOLD, 19));
            g2.drawString("LIVE BENCHMARK (n = 10,000 RANDOM ELEMENTS)", 80, 105);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.drawString(String.format("1. Bubble Sort:    %.3f ms  (Slow: O(n²))", tBubble), 80, 150);
            g2.drawString(String.format("2. Selection Sort: %.3f ms  (Slow: O(n²))", tSelection), 80, 180);
            g2.drawString(String.format("3. Insertion Sort: %.3f ms  (Adaptive if nearly sorted)", tInsertion), 80, 210);
            g2.setColor(new Color(46, 204, 113));
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.drawString(String.format("4. Shell Sort:     %.3f ms  (WINNER! Fast & O(1) extra RAM)", tShell), 80, 245);

            drawBenchmarkBars(g2, 80, 265);

            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.drawString("Conclusion: Use Shell Sort for large datasets and Insertion Sort for small lists (<30).", 70, 395);
            g2.drawString("Press B to close this chart and continue playing", 185, 428);
        }
    }

    private void drawBenchmarkBars(Graphics2D g2, int x, int y) {
        double maxT = Math.max(tBubble, 1.0);
        g2.setColor(new Color(231, 76, 60));
        g2.fillRect(x, y, (int) ((tBubble / maxT) * 450), 14);
        g2.setColor(new Color(230, 126, 34));
        g2.fillRect(x, y + 20, (int) ((tSelection / maxT) * 450), 14);
        g2.setColor(new Color(52, 152, 219));
        g2.fillRect(x, y + 40, (int) ((tInsertion / maxT) * 450), 14);
        g2.setColor(new Color(46, 204, 113));
        g2.fillRect(x, y + 60, Math.max(8, (int) ((tShell / maxT) * 450)), 14);
    }

    private void drawCard(Graphics2D g2, int x, int y, int w, int h, String title, Color borderColor) {
        g2.setColor(new Color(26, 32, 46));
        g2.fillRoundRect(x, y, w, h, 10, 10);
        g2.setColor(borderColor);
        g2.drawRoundRect(x, y, w, h, 10, 10);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(title, x + 10, y + 16);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k < 256) keys[k] = true;

        if (k == KeyEvent.VK_SPACE && !showBenchmark && !gameOver) {
            double vx = 0, vy = 0;
            double bulletSpeed = 9.0;
            if (facingAngle == 0) vx = bulletSpeed;
            else if (facingAngle == 90) vy = -bulletSpeed;
            else if (facingAngle == 180) vx = -bulletSpeed;
            else if (facingAngle == 270) vy = bulletSpeed;

            if (!doubleShotActive) {
                bullets.add(new Bullet(playerX + 14, playerY + 14, vx, vy));
            } else {
                double perpX = (vy != 0) ? 6 : 0;
                double perpY = (vx != 0) ? 6 : 0;
                bullets.add(new Bullet(playerX + 14 + perpX, playerY + 14 + perpY, vx, vy));
                bullets.add(new Bullet(playerX + 14 - perpX, playerY + 14 - perpY, vx, vy));
            }
        } else if (k == KeyEvent.VK_1) {
            startSortingAnimation("BUBBLE");
        } else if (k == KeyEvent.VK_2) {
            startSortingAnimation("SELECTION");
        } else if (k == KeyEvent.VK_3) {
            startSortingAnimation("SHELL");
        } else if (k == KeyEvent.VK_B && !gameOver) {
            if (!showBenchmark) runBenchmarkTimes();
            showBenchmark = !showBenchmark;
        } else if (k == KeyEvent.VK_R) {
            resetGame();
        }
    }

    @Override public void keyReleased(KeyEvent e) { if (e.getKeyCode() < 256) keys[e.getKeyCode()] = false; }
    @Override public void keyTyped(KeyEvent e) {}
}