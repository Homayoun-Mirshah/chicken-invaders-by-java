package chickeninvaders.game;

import chickeninvaders.entities.Boss;

import java.awt.*;

public class GameEngine {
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

    public GameEngine() {
        clock = new GameClock();
        inputState = new InputState();

        playerManager = new PlayerManager(clock, inputState);
        projectileManager = new ProjectileManager(clock,inputState);
        levelManager = new LevelManager();
        collisionManager = new CollisionManager(
                playerManager,
                projectileManager,
                levelManager
        );

        backgroundManager = new BackgroundManager();
        gameOverlay = new GameOverlay(clock);
    }

    public void startNewGame(int panelWidth, int panelHeight) {

        clock.reset();
        inputState.clear();

        score = 0;

        playerManager.startNewGame(panelWidth, panelHeight);
        projectileManager.startNewGame();

        startLevel(1, panelWidth);
    }

    private void startLevel(int newLevel, int panelWidth) {

        projectileManager.resetForLevel();
        levelManager.startLevel(newLevel, panelWidth);
        gameOverlay.startLevelIntro();

        state = GameState.LEVEL_INTRO;
    }

    public void update(int panelWidth, int panelHeight) {

        if (state == null
                || state == GameState.PAUSED
                || state == GameState.LEVEL_COMPLETE
                || state == GameState.GAME_OVER
                || state == GameState.WIN) {

            return;
        }

        if (state == GameState.RESUME_COUNTDOWN) {
            updateResumeCountdown();
            return;
        }

        if (state == GameState.BOSS_TRANSITION) {
            updateBossTransition(panelWidth, panelHeight);

            return;
        }

        playerManager.update(panelWidth, panelHeight);

        if (playerManager.isDead()) {
            state = GameState.GAME_OVER;
            return;
        }

        if (state == GameState.LEVEL_INTRO) {
            updateLevelIntro();
            return;
        }

        projectileManager.handlePlayerShooting(playerManager);

        if (state == GameState.LEVEL_ENTERING) {
            updateLevelEntering(panelWidth, panelHeight);
            return;
        }

        if (state == GameState.RUNNING) {
            updateRunning(panelWidth, panelHeight);
        }
    }

    private void updateLevelIntro() {
        if (gameOverlay.isLevelIntroFinished()) {
            state = GameState.LEVEL_ENTERING;
        }
    }

    private void updateLevelEntering(int panelWidth, int panelHeight) {

        projectileManager.update(panelWidth, panelHeight);
        levelManager.updateEnteringEnemies();

        score += collisionManager.checkBulletEnemyCollisions(panelWidth, clock.now());

        if (enterBossTransition()) {
            return;
        }

        collisionManager.checkEnemyPlayerCollisions(panelWidth);

        if (!playerManager.isExploding()) {
            checkLevelComplete(panelWidth);
        }

        if (state == GameState.LEVEL_ENTERING
                && levelManager.initialEntranceFinished()) {

            state = GameState.RUNNING;

            if (!levelManager.isBossLevel()) {
                levelManager.startFastShiftTimer(clock.now());
            }

            projectileManager.startEnemyAttackTimer();
        }
    }

    private void updateRunning(int panelWidth, int panelHeight) {

        levelManager.updateRunningEnemies(panelWidth, clock.now());

        Boss boss = levelManager.getBoss();

        long attackInterval =
                levelManager.getCurrentEnemyAttackInterval();

        if (boss != null) {
            projectileManager.tryFireBossAttack(boss, attackInterval);
        } else {
            projectileManager.tryDropEnemyEgg(
                    levelManager.getEnemies(),
                    attackInterval,
                    panelHeight
            );
        }

        projectileManager.update(panelWidth, panelHeight);

        score += collisionManager
                .checkBulletEnemyCollisions(panelWidth, clock.now());

        if (enterBossTransition()) {
            return;
        }

        collisionManager.checkEnemyPlayerCollisions(panelWidth);
        collisionManager.checkEggPlayerCollisions();
        levelManager.removeEscapedEnemies(panelHeight);

        if (!playerManager.isExploding()) {
            checkLevelComplete(panelWidth);
        }
    }

    private void updateBossTransition(int panelWidth, int panelHeight) {
        projectileManager.update(panelWidth, panelHeight);

        boolean explosionsFinished =
                levelManager.isBossTransitionFinished(clock.now());

        boolean projectilesFinished =
                !projectileManager.hasActiveProjectiles();

        if (!explosionsFinished || !projectilesFinished) {
            return;
        }

        boolean bossWasDefeated =
                levelManager.isBossDeathTransition();

        score += levelManager.completeBossTransition();

        if (bossWasDefeated) {
            inputState.clear();
            state = GameState.LEVEL_COMPLETE;

            return;
        }

        projectileManager.startEnemyAttackTimer();
        state = GameState.RUNNING;
    }

    private boolean enterBossTransition() {

        if (!levelManager.isBossTransitionActive()) {
            return false;
        }

        inputState.clear();
        state = GameState.BOSS_TRANSITION;

        return true;
    }

    private void checkLevelComplete(int panelWidth) {

        if (!levelManager.isLevelComplete()) {
            return;
        }

        int completedLevel = levelManager.getCurrentLevel();

        if (!levelManager.isBossLevel()) {
            if (levelManager.isPerfectClear()) {
                score += levelManager.getClearBonus();
            }

            startLevel(completedLevel + 1, panelWidth);

            return;
        }

            inputState.clear();
            state = GameState.LEVEL_COMPLETE;
    }

    public boolean pauseGame() {
        if (!canPause()) {
            return false;
        }

        stateBeforePause = state;
        state = GameState.PAUSED;

        inputState.clear();
        clock.pause();

        return true;
    }

    public boolean startResumeCountdown() {
        if (state != GameState.PAUSED) {
            return false;
        }

        gameOverlay.startResumeCountdown();

        state = GameState.RESUME_COUNTDOWN;

        return true;
    }

    private void updateResumeCountdown() {
        if (!gameOverlay.isResumeCountdownFinished()) {
            return;
        }

        clock.resume();
        state = stateBeforePause;
    }

    private boolean canPause() {
        return state != null
                && state != GameState.PAUSED
                && state != GameState.BOSS_TRANSITION
                && state != GameState.LEVEL_COMPLETE
                && state != GameState.RESUME_COUNTDOWN
                && state != GameState.GAME_OVER
                && state != GameState.WIN;
    }

    public boolean isPaused() {
        return state == GameState.PAUSED;
    }

    public boolean isGameFinished() {
        return state == GameState.GAME_OVER
                || state == GameState.WIN;
    }

    public void pressKey(int keyCode) {
        if (!acceptsPlayerInput()) {
            return;
        }

        inputState.pressKey(keyCode);
    }

    public void releaseKey(int keyCode) {
        inputState.releaseKey(keyCode);
    }

    private boolean acceptsPlayerInput() {
        return state != null
                && state != GameState.PAUSED
                && state != GameState.BOSS_TRANSITION
                && state != GameState.LEVEL_COMPLETE
                && state != GameState.RESUME_COUNTDOWN
                && state != GameState.GAME_OVER
                && state != GameState.WIN;
    }

    public void stop() {
        inputState.clear();
    }

    public void draw(
            Graphics g,
            int panelWidth,
            int panelHeight,
            String username) {

        backgroundManager.draw(g, panelWidth, panelHeight);

        if (state == null) {
            return;
        }

        levelManager.draw(g, clock.now());
        projectileManager.draw(g);

        boolean forcePlayerVisible =
                state == GameState.PAUSED
                        || state == GameState.RESUME_COUNTDOWN
                        ||state == GameState.BOSS_TRANSITION;

        playerManager.draw(g, forcePlayerVisible);

        gameOverlay.drawHud(
                g,
                username,
                score,
                levelManager.getCurrentLevel(),
                playerManager.getLives(),
                projectileManager.getBulletCount(),
                levelManager.getEnemyCount(),
                levelManager.getActiveCellCount()
        );

        Boss boss = levelManager.getBoss();

        if (boss != null) {
            gameOverlay.drawBossHealthBar(
                    g,
                    panelWidth,
                    boss.getHp(),
                    boss.getMaxHp()
            );
        }

        gameOverlay.drawStateOverlay(
                g,
                state,
                panelWidth,
                panelHeight,
                levelManager.getCurrentLevel()
        );
    }
}