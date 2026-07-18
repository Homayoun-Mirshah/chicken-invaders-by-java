package chickeninvaders.game;

import chickeninvaders.app.GameMain;
import chickeninvaders.entities.Bullet;
import chickeninvaders.entities.Egg;
import chickeninvaders.entities.Enemy;
import chickeninvaders.model.User;
import chickeninvaders.util.AssetManager;
import chickeninvaders.util.FontManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.List;

public class GamePanel extends JPanel implements KeyListener {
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
    private final LevelManager levelManager;

    private GameState state;
    private GameState stateBeforePause;

    private long levelIntroStartTime;
    private long resumeCountdownStartTime;

    private int score;

    public GamePanel(GameMain gameMain) {
        this.gameMain = gameMain;

        this.clock = new GameClock();
        this.inputState = new InputState();

        this.playerManager = new PlayerManager(clock, inputState);
        this.projectileManager = new ProjectileManager(clock, inputState);
        this.levelManager = new LevelManager();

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

        startLevel(1);

        timer.start();
    }

    private void startLevel(int newLevel) {
        projectileManager.resetForLevel();
        levelManager.startLevel(newLevel, getWidth());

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
            levelManager.updateEnteringEnemies();

            checkBulletEnemyCollisions();
            checkEnemyPlaneCollisions();

            if (!playerManager.isExploding()) {
                checkLevelComplete();
            }

            if (state == GameState.LEVEL_ENTERING
                    && levelManager.initialEntranceFinished()) {

                state = GameState.RUNNING;
                projectileManager.startEnemyAttackTimer();
            }

            return;
        }

        if (state == GameState.RUNNING) {
            levelManager.updateRunningEnemies(getWidth());

            projectileManager.tryDropEnemyEgg(
                    levelManager.getEnemies(),
                    levelManager.getEggDropInterval(),
                    getHeight()
            );

            projectileManager.update(getWidth(), getHeight());

            checkBulletEnemyCollisions();
            checkEnemyPlaneCollisions();
            checkEggPlaneCollisions();

            levelManager.removeEscapedEnemies(getHeight());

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

    private void checkBulletEnemyCollisions() {
        List<Bullet> bullets = projectileManager.getBullets();
        List<Enemy> enemies = levelManager.getEnemies();

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);

            for (int j = enemies.size() - 1; j >= 0; j--) {
                Enemy enemy = enemies.get(j);

                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    enemy.takeDamage(1);
                    bullets.remove(i);

                    if (enemy.isDead()) {
                        score += levelManager.defeatEnemy(j, true, getWidth());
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
        if (!playerManager.canBeHit()) {
            return;
        }

        List<Enemy> enemies = levelManager.getEnemies();
        Rectangle playerBounds = playerManager.getBounds();

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);

            if (enemy.getBounds().intersects(playerBounds)) {

                if (!enemy.isBoss()) {
                    levelManager.defeatEnemy(i, false, getWidth());
                }

                playerManager.hit();
                return;
            }
        }
    }

    private void checkLevelComplete() {
        if (!levelManager.isLevelComplete()) {
            return;
        }

        int completedLevel = levelManager.getCurrentLevel();

        if (completedLevel == 1) {
            if (levelManager.isPerfectClear()) {
                score += levelManager.getClearBonus();
            }

            startLevel(2);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackground(g);
        levelManager.draw(g);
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
        g.drawString("Level: " + levelManager.getCurrentLevel(), 20, 75);
        g.drawString("Lives: " + playerManager.getLives(), 20, 100);
        g.drawString("Bullets: " + projectileManager.getBulletCount(), 20, 125);
        g.drawString("Enemies: " + levelManager.getEnemyCount(), 20, 150);
        g.drawString("Cells: " + levelManager.getCellCount(), 20, 175);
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

        String levelText = "LEVEL " + levelManager.getCurrentLevel();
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