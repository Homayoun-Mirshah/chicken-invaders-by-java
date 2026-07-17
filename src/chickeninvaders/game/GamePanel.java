package chickeninvaders.game;

import chickeninvaders.app.GameMain;
import chickeninvaders.entities.*;
import chickeninvaders.model.User;
import chickeninvaders.util.AssetManager;
import chickeninvaders.util.FontManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements KeyListener {
    private static final int ENEMY_EDGE_MARGIN = 20;
    private static final long LEVEL_INTRO_DURATION = 2500;
    private static final long LEVEL_INTRO_FADE_DURATION = 700;
    private static final long RESUME_COUNTDOWN_DURATION = 3000;

    private final GameMain gameMain;
    private final Timer timer;
    private final BufferedImage background;
    private final GameClock clock;
    private final InputState inputState;
    private final PlayerManager playerManager;
    private final ProjectileManager projectileManager;

    private GameState state;
    private GameState stateBeforePause;

    private long levelIntroStartTime;
    private long resumeCountdownStartTime;

    private int score;
    private int level;

    private final List<Enemy> initialEnemies = new ArrayList<>();
    private List<Enemy> enemies;
    private List<Cell> cells;
    private int enemyDirection;
    private LevelConfig levelConfig;
    private double enemyMovementFraction;

    public GamePanel(GameMain gameMain) {
        this.gameMain = gameMain;

        this.clock = new GameClock();
        this.inputState = new InputState();

        this.playerManager = new PlayerManager(clock, inputState);
        this.projectileManager = new ProjectileManager(clock, inputState);

        this.background = AssetManager.loadImage(
                "/assets/images/background/background2.jpg"
        );

        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(16, e -> gameLoop());
    }

    public void startNewGame() {
        clock.reset();
        inputState.clear();

        score = 0;

        playerManager.startNewGame(GameMain.WIDTH, GameMain.HEIGHT);
        projectileManager.startNewGame();

        enemies = new ArrayList<>();
        cells = new ArrayList<>();

        startLevel(1);

        timer.start();
    }

    private void startLevel(int newLevel) {
        level = newLevel;
        levelConfig = LevelConfig.forLevel(level);

        enemyDirection = 1;
        enemyMovementFraction = 0;

        enemies.clear();
        cells.clear();
        initialEnemies.clear();

        projectileManager.resetForLevel();

        createEnemiesForCurrentLevel();

        levelIntroStartTime = clock.now();
        state = GameState.LEVEL_INTRO;
    }

    public void stopGame() {
        timer.stop();
        inputState.clear();
    }

    public void requestFocusForGame() {
        requestFocusInWindow();
    }

    private void gameLoop() {
        updateGame();
        repaint();
    }

    private void updateGame() {
        if (state == GameState.PAUSED
                || state == GameState.GAME_OVER
                || state == GameState.WIN) {
            return;
        }

        if (state == GameState.RESUME_COUNTDOWN) {
            updateResumeCountdown();
            return;
        }

        playerManager.update(getWidth(), getHeight());

        if (playerManager.isDead()) {
            state = GameState.GAME_OVER;
            timer.stop();
            return;
        }

        if (state == GameState.LEVEL_INTRO) {
            updateLevelIntro();
            return;
        }

        projectileManager.handlePlayerShooting(playerManager);

        if (state == GameState.LEVEL_ENTERING) {
            projectileManager.update(getWidth(), getHeight());

            updateEnteringEnemies();

            checkBulletEnemyCollisions();
            checkEnemyPlaneCollisions();

            if (!playerManager.isExploding()) {
                checkLevelComplete();
            }

            if (state == GameState.LEVEL_ENTERING && initialEntranceFinished()) {
                state = GameState.RUNNING;
                projectileManager.startEnemyAttackTimer();
            }

            return;
        }

        if (state == GameState.RUNNING) {
            updateEnemies();

            projectileManager.tryDropEnemyEgg(
                    enemies,
                    levelConfig.getEggDropInterval(),
                    getHeight()
            );

            projectileManager.update(getWidth(), getHeight());

            checkBulletEnemyCollisions();
            checkEnemyPlaneCollisions();
            checkEggPlaneCollisions();

            removeEscapedEnemies();

            if (!playerManager.isExploding()) {
                checkLevelComplete();
            }
        }
    }

    private void updateLevelIntro() {
        long currentTime = clock.now();
        long elapsedTime = currentTime - levelIntroStartTime;

        if (elapsedTime >= LEVEL_INTRO_DURATION) {
            state = GameState.LEVEL_ENTERING;
        }
    }

    private void createEnemiesForCurrentLevel() {
        int rows = 5;
        int columns = 8;

        int startX = 120;
        int startY = 80;

        int horizontalGap = 70;
        int verticalGap = 60;

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int enemyX = startX + column * horizontalGap;
                int enemyY = startY + row * verticalGap;

                EnemyType enemyType = chooseEnemyType(row, column);

                Cell cell = new Cell(
                        row,
                        column,
                        enemyX,
                        enemyY,
                        enemyType,
                        levelConfig.getInitialCellCounter()
                );

                cells.add(cell);

                int spawnX;

                if ((row + column) % 2 == 0) {
                    spawnX = -cell.getWidth();
                } else {
                    spawnX = getWidth();
                }

                int spawnY = -cell.getHeight() - row * 25 - column * 8;

                Enemy enemy = createEnemyForCell(
                        cell,
                        spawnX,
                        spawnY,
                        true
                );

                enemies.add(enemy);
                initialEnemies.add(enemy);
            }
        }
    }

    private EnemyType chooseEnemyType(int row, int column) {
        if (level == 2 && (row + column) % 2 != 0) {
            return EnemyType.FAST;
        }

        return EnemyType.NORMAL;
    }

    private Enemy createEnemyForCell(Cell cell,
                                     int x, int y,
                                     boolean movingToCell) {

        if (cell.getEnemyType() == EnemyType.FAST) {
            return new FastEnemy(
                    x,
                    y,
                    1,
                    cell,
                    movingToCell
            );
        }

        return new NormalEnemy(
                x,
                y,
                2,
                cell,
                movingToCell
        );
    }

    private Enemy createReplacementEnemy(Cell cell) {
        int spawnX;

        if (Math.random() < 0.5) {
            spawnX = 0;
        } else {
            spawnX = getWidth() - cell.getWidth();
        }

        int spawnY = 0;

        return createEnemyForCell(
                cell,
                spawnX,
                spawnY,
                true
        );
    }

    private void updateEnteringEnemies() {
        if (enemies == null) {
            return;
        }

        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    private void updateEnemies() {
        if (enemies == null || enemies.isEmpty()
                || cells == null || cells.isEmpty()) {
            return;
        }

        enemyMovementFraction += levelConfig.getHorizontalSpeed();
        int movementPixels = (int) enemyMovementFraction;
        enemyMovementFraction -= movementPixels;

        int horizontalMovement = 0;
        int verticalMovement = 0;

        if (movementPixels > 0) {
            boolean reachedEdge = false;

            int rightEdge = getWidth() - ENEMY_EDGE_MARGIN;

            for (Cell cell : cells) {
                int nextX = cell.getX() + enemyDirection * movementPixels;

                if (enemyDirection > 0 && nextX + cell.getWidth() >= rightEdge) {

                    reachedEdge = true;
                    break;
                }

                if (enemyDirection < 0 && nextX <= ENEMY_EDGE_MARGIN) {
                    reachedEdge = true;
                    break;
                }
            }

            if (reachedEdge) {
                enemyDirection *= -1;
                verticalMovement = levelConfig.getDropDistance();
            } else {
                horizontalMovement = enemyDirection * movementPixels;
            }

            for (Cell cell : cells) {
                cell.move(horizontalMovement, verticalMovement);
            }

            for (Enemy enemy : enemies) {
                if (!enemy.isMovingToCell()) {
                    enemy.move(horizontalMovement, verticalMovement);
                }
            }
        }

        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    private boolean initialEntranceFinished() {
        for (int i = initialEnemies.size() - 1; i >= 0; i--) {
            Enemy enemy = initialEnemies.get(i);

            boolean enemyWasDestroyed = !enemies.contains(enemy);
            boolean enemyReachedCell = !enemy.isMovingToCell();

            if (enemyWasDestroyed || enemyReachedCell) {
                initialEnemies.remove(i);
            }
        }

        return initialEnemies.isEmpty();
    }

    private void checkBulletEnemyCollisions() {
        List<Bullet> bullets = projectileManager.getBullets();

        if (enemies == null) {
            return;
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);

            for (int j = enemies.size() - 1; j >= 0; j--) {
                Enemy enemy = enemies.get(j);

                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    enemy.takeDamage(1);
                    bullets.remove(i);

                    if (enemy.isDead()) {
                        defeatEnemy(j, true);
                    }

                    break;
                }
            }
        }
    }

    private void checkEggPlaneCollisions() {
        if (!playerManager.canBeHit()) {
            return;
        }

        List<Egg> eggs = projectileManager.getEggs();
        Rectangle playerBounds = playerManager.getBounds();

        for (int i = eggs.size() - 1; i >= 0; i--) {
            Egg egg = eggs.get(i);

            if (egg.getBounds().intersects(playerBounds)) {
                eggs.remove(i);
                playerManager.hit();
                return;
            }
        }
    }

    private void checkEnemyPlaneCollisions() {
        if (enemies == null || !playerManager.canBeHit()) {
            return;
        }

        Rectangle playerBounds = playerManager.getBounds();

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);

            if (enemy.getBounds().intersects(playerBounds)) {

                if (!enemy.isBoss()) {
                    defeatEnemy(i, false);
                }

                playerManager.hit();
                return;
            }
        }
    }

    private void defeatEnemy(int enemyIndex,
                             boolean giveScore) {

        Enemy enemy = enemies.get(enemyIndex);

        if (giveScore) {
            score += enemy.getScoreValue();
        }

        Cell cell = enemy.getCell();

        enemies.remove(enemyIndex);
        initialEnemies.remove(enemy);

        if (cell == null) {
            return;
        }

        cell.enemyDefeated();

        if (cell.needsReplacement()) {
            Enemy replacement = createReplacementEnemy(cell);

            enemies.add(replacement);
        } else {
            cells.remove(cell);
        }
    }

    private void removeEscapedEnemies() {
        if (enemies == null || enemies.isEmpty()) {
            return;
        }

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);

            if (enemy.isOutOfScreen(getHeight())) {
                Cell cell = enemy.getCell();

                enemies.remove(i);

                if (cell != null) {
                    cell.close();
                    cells.remove(cell);
                }
            }
        }
    }

    private void checkLevelComplete() {
        if (level == 1
                && cells != null
                && cells.isEmpty()) {

            score += 200;
            startLevel(2);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackground(g);
        drawEnemies(g);
        projectileManager.draw(g);

        boolean forcePlayerVisible =
                state == GameState.PAUSED || state == GameState.RESUME_COUNTDOWN;

        playerManager.draw(g, forcePlayerVisible);

        drawHud(g);

        if (state == GameState.LEVEL_INTRO) {
            drawLevelIntro(g);
        }

        if (state == GameState.GAME_OVER) {
            drawGameOver(g);
        }

        if (state == GameState.PAUSED) {
            drawPauseScreen(g);
        }

        if (state == GameState.RESUME_COUNTDOWN) {
            drawResumeCountdown(g);
        }
    }

    private void drawBackground(Graphics g) {
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void drawHud(Graphics g) {
        User user = gameMain.getSession().getCurrentUser();
        String username = user != null ? user.getUsername() : "Guest";

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));

        g.drawString("User: " + username, 20, 25);
        g.drawString("Score: " + score, 20, 50);
        g.drawString("Level: " + level, 20, 75);
        g.drawString("Lives: " + playerManager.getLives(), 20, 100);
        g.drawString("Bullets: " + projectileManager.getBulletCount(), 20, 125);
        g.drawString("Enemies: " + getEnemyCount(), 20, 150);
        g.drawString("Cells: " + getCellCount(), 20, 175);
    }

    private void drawEnemies(Graphics g) {
        if (enemies == null) {
            return;
        }

        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }
    }

    private void drawLevelIntro(Graphics g) {
        long elapsedTime = clock.now() - levelIntroStartTime;

        float alpha = 1.0f;

        long fadeStartTime = LEVEL_INTRO_DURATION - LEVEL_INTRO_FADE_DURATION;

        if (elapsedTime > fadeStartTime) {
            alpha = 1.0f - (float) (elapsedTime - fadeStartTime) / LEVEL_INTRO_FADE_DURATION;
        }

        alpha = Math.clamp(alpha, 0.0f, 1.0f);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setComposite(
                AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha)
        );

        int boxWidth = 360;
        int boxHeight = 140;

        int boxX = (getWidth() - boxWidth) / 2;
        int boxY = (getHeight() - boxHeight) / 2;

        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRoundRect(
                boxX,
                boxY,
                boxWidth,
                boxHeight,
                30,
                30
        );

        String levelText = "LEVEL " + level;
        String readyText = "GET READY!";

        g2.setColor(Color.WHITE);
        g2.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        42,
                        "Arial"));

        FontMetrics levelMetrics = g2.getFontMetrics();

        int levelX = (getWidth() - levelMetrics.stringWidth(levelText)) / 2;

        g2.drawString(
                levelText,
                levelX,
                boxY + 60
        );

        g2.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        20,
                        "Arial"));

        FontMetrics readyMetrics = g2.getFontMetrics();

        int readyX = (getWidth() - readyMetrics.stringWidth(readyText)) / 2;

        g2.drawString(
                readyText,
                readyX,
                boxY + 105
        );

        g2.dispose();
    }

    private void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(
                0,
                0,
                getWidth(),
                getHeight()
        );

        String title = "GAME OVER";
        String message = "Press ESC to return to the Main Menu";

        Font oldFont = g.getFont();

        g.setColor(Color.RED);
        g.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        42,
                        "Arial"));

        int titleX = (getWidth() - g.getFontMetrics().stringWidth(title)) / 2;

        g.drawString(
                title,
                titleX,
                getHeight() / 2
        );

        g.setColor(Color.WHITE);
        g.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        20,
                        "Arial"));

        int messageX = (getWidth() - g.getFontMetrics().stringWidth(message)) / 2;

        g.drawString(
                message,
                messageX,
                getHeight() / 2 + 45
        );

        g.setFont(oldFont);
    }

    private void drawPauseScreen(Graphics g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, getWidth(), getHeight());

        String title = "PAUSED";
        String message = "Press P to continue";

        Font oldFont = g.getFont();

        g.setColor(Color.WHITE);
        g.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        44,
                        "Arial"));

        int titleX = (getWidth() - g.getFontMetrics().stringWidth(title)) / 2;
        int titleY = getHeight() / 2;

        g.drawString(title, titleX, titleY);

        g.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        18,
                        "Arial"));

        int messageX = (getWidth() - g.getFontMetrics().stringWidth(message)) / 2;

        g.drawString(
                message,
                messageX,
                getHeight() / 2 + 45
        );

        g.setFont(oldFont);
    }

    private void drawResumeCountdown(Graphics g) {
        long elapsedTime = System.currentTimeMillis() - resumeCountdownStartTime;

        int countdownNumber;

        if (elapsedTime < 1000) {
            countdownNumber = 3;
        } else if (elapsedTime < 2000) {
            countdownNumber = 2;
        } else {
            countdownNumber = 1;
        }

        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 0, getWidth(), getHeight());

        String numberText = String.valueOf(countdownNumber);
        Font oldFont = g.getFont();

        g.setFont(FontManager.loadFont
                ("/assets/fonts/Sarpanch-Bold.ttf",
                        Font.ITALIC,
                        90,
                        "Arial"));

        g.setColor(Color.WHITE);

        int numberX = (getWidth() - g.getFontMetrics().stringWidth(numberText)) / 2;
        int numberY = getHeight() / 2 + g.getFontMetrics().getAscent() / 3;

        g.drawString(numberText, numberX, numberY);
        g.setFont(oldFont);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_P) {
            togglePause();
            return;
        }

        if (keyCode == KeyEvent.VK_ESCAPE) {
            stopGame();
            gameMain.showMainMenu();
            return;
        }

        if (state == GameState.PAUSED
                || state == GameState.RESUME_COUNTDOWN
                || state == GameState.GAME_OVER
                || state == GameState.WIN) {
            return;
        }

        inputState.pressKey(keyCode);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        inputState.releaseKey(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    private int getEnemyCount() {
        if (enemies == null) {
            return 0;
        }

        return enemies.size();
    }

    private int getCellCount() {
        if (cells == null) {
            return 0;
        }

        return cells.size();
    }

    private void togglePause() {
        if (state == GameState.GAME_OVER
                || state == GameState.WIN) {
            return;
        }

        if (state == GameState.PAUSED) {
            startResumeCountdown();
            return;
        }

        if (state == GameState.RESUME_COUNTDOWN) {
            return;
        }

        pauseGame();
    }

    private void pauseGame() {
        stateBeforePause = state;

        clock.pause();
        state = GameState.PAUSED;

        inputState.clear();

        timer.stop();
        repaint();
    }

    private void startResumeCountdown() {
        resumeCountdownStartTime = System.currentTimeMillis();

        state = GameState.RESUME_COUNTDOWN;

        timer.start();
        repaint();
    }

    private void updateResumeCountdown() {
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - resumeCountdownStartTime;

        if (elapsedTime < RESUME_COUNTDOWN_DURATION) {
            return;
        }

        clock.resume();
        state = stateBeforePause;
    }
}