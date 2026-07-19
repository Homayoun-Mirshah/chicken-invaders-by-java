package chickeninvaders.game;

import chickeninvaders.app.GameMain;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class GamePanel extends JPanel implements KeyListener {

    private final GameMain gameMain;
    private final Timer timer;
    private final GameClock clock;
    private final InputState inputState;
    private final PlayerManager playerManager;
    private final ProjectileManager projectileManager;
    private final LevelManager levelManager;
    private final CollisionManager collisionManager;
    private final BackgroundManager backgroundManager;
    private final GameOverlay gameOverlay;

    private GameState state;
    private GameState stateBeforePause;

    private int score;

    public GamePanel(GameMain gameMain) {
        this.gameMain = gameMain;

        this.clock = new GameClock();
        this.inputState = new InputState();

        this.playerManager = new PlayerManager(clock, inputState);
        this.projectileManager = new ProjectileManager(clock, inputState);
        this.levelManager = new LevelManager();
        this.collisionManager = new CollisionManager(
                playerManager,
                projectileManager,
                levelManager
        );

        this.backgroundManager = new BackgroundManager();
        this.gameOverlay = new GameOverlay(clock);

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

        gameOverlay.startLevelIntro();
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

            score += collisionManager
                    .checkBulletEnemyCollisions(getWidth());

            collisionManager.checkEnemyPlayerCollisions(getWidth());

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

            score += collisionManager
                    .checkBulletEnemyCollisions(getWidth());

            collisionManager.checkEnemyPlayerCollisions(getWidth());
            collisionManager.checkEggPlayerCollisions();

            levelManager.removeEscapedEnemies(getHeight());

            if (!playerManager.isExploding()) {
                checkLevelComplete();
            }
        }
    }

    private void updateLevelIntro() {
        if (gameOverlay.isLevelIntroFinished()) {
            state = GameState.LEVEL_ENTERING;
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

        int panelWidth = getWidth();
        int panelHeight = getHeight();

        backgroundManager.draw(g, panelWidth, panelHeight);
        levelManager.draw(g);
        projectileManager.draw(g);

        boolean forcePlayerVisible =
                state == GameState.PAUSED || state == GameState.RESUME_COUNTDOWN;

        playerManager.draw(g, forcePlayerVisible);

        gameOverlay.drawHud(
                g,
                getCurrentUsername(),
                score,
                levelManager.getCurrentLevel(),
                playerManager.getLives(),
                projectileManager.getBulletCount(),
                levelManager.getEnemyCount(),
                levelManager.getCellCount()
        );

        gameOverlay.drawStateOverlay(
                g,
                state,
                panelWidth,
                panelHeight,
                levelManager.getCurrentLevel()
        );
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
        gameOverlay.startResumeCountdown();

        state = GameState.RESUME_COUNTDOWN;

        timer.start();
        repaint();
    }

    private void updateResumeCountdown() {
        if (!gameOverlay.isResumeCountdownFinished()) {
            return;
        }

        clock.resume();
        state = stateBeforePause;
    }

    private String getCurrentUsername() {
        if (gameMain.getSession().getCurrentUser() == null) {
            return "Guest";
        }

        return gameMain
                .getSession()
                .getCurrentUser()
                .getUsername();
    }
}