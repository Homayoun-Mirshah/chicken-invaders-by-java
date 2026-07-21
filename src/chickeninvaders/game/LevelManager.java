package chickeninvaders.game;

import chickeninvaders.entities.*;

import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LevelManager {

    private enum BossTransition {
        NONE,
        ENRAGE,
        DEATH
    }

    private static final long BOSS_EXPLOSION_DELAY = 400;
    private static final long SMALL_EXPLOSION_GAP = 380;

    private static final int ENEMY_EDGE_MARGIN = 20;

    private static final int INITIAL_HORIZONTAL_OFFSET = 400;
    private static final int INITIAL_TOP_MARGIN = 40 ;
    private static final int INITIAL_ROW_GAP = 45;
    private static final int INITIAL_COLUMN_DELAY_FRAMES = 12;

    private static final int GRID_ROWS = 5;
    private static final int GRID_COLUMNS = 8;
    private static final int GRID_START_X = 120;
    private static final int GRID_START_Y = 40;
    private static final int GRID_HORIZONTAL_GAP = 70;
    private static final int GRID_VERTICAL_GAP = 60;
    private static final int FAST_SHIFT_SPEED = 3;

    private final Random random;

    private final List<Enemy> enemies;
    private final List<Enemy> initialEnemies;
    private final List<Explosion> bossExplosions;

    private Boss boss;
    private BossTransition bossTransition;

    private LevelConfig levelConfig;
    private Cell[][] cellGrid;
    private FastEnemy shiftingFastEnemy;
    private Enemy shiftingOtherEnemy;

    private boolean fastShiftTimerStarted;

    private int currentLevel;
    private int enemyDirection;
    private int escapedEnemyCount;

    private long lastFastShiftTime;

    private double enemyMovementFraction;

    public LevelManager() {
        random = new Random();
        enemies = new ArrayList<>();
        initialEnemies = new ArrayList<>();

        bossExplosions = new ArrayList<>();
        bossTransition = BossTransition.NONE;
    }

    public void startLevel(int newLevel, int panelWidth) {

        currentLevel = newLevel;
        levelConfig = LevelConfig.forLevel(currentLevel);

        enemyDirection = 1;
        enemyMovementFraction = 0;
        escapedEnemyCount = 0;

        shiftingFastEnemy = null;
        shiftingOtherEnemy = null;
        boss = null;

        lastFastShiftTime = 0;
        fastShiftTimerStarted = false;

        enemies.clear();
        initialEnemies.clear();

        bossExplosions.clear();
        bossTransition = BossTransition.NONE;

        if (levelConfig.bossLevel()) {
            cellGrid = null;
            createBossLevel(panelWidth);
        } else {
            cellGrid = new Cell[GRID_ROWS][GRID_COLUMNS];

            createEnemiesForCurrentLevel();
        }
    }

    private void createEnemiesForCurrentLevel() {

        for (int row = 0; row < GRID_ROWS; row++) {

            for (int column = 0; column < GRID_COLUMNS; column++) {

                int enemyX = GRID_START_X + column * GRID_HORIZONTAL_GAP;
                int enemyY = GRID_START_Y + row * GRID_VERTICAL_GAP;

                EnemyType enemyType = chooseEnemyType(row, column);

                Cell cell = new Cell(
                        row,
                        column,
                        enemyX,
                        enemyY,
                        enemyType,
                        levelConfig.initialCellCounter()
                );

                cellGrid[row][column] = cell;

                int spawnX = getInitialSpawnX(cell);
                int spawnY = getInitialSpawnY(cell);

                Enemy enemy = createEnemyForCell(
                        cell,
                        spawnX,
                        spawnY
                );

                enemy.setMovementDelayFrames(
                        getInitialDelayFrames(column)
                );

                enemies.add(enemy);
                initialEnemies.add(enemy);
            }
        }
    }

    private void createBossLevel(int panelWidth) {
        if (currentLevel == 4) {
            boss = new BossLevel4(panelWidth, levelConfig.horizontalSpeed());
            enemies.add(boss);

            return;
        }

        throw new IllegalArgumentException(
                "This level is not a Boss level: " + currentLevel
        );
    }

    private int getInitialSpawnX(Cell cell) {
        boolean isInLeftHalf = cell.getColumn() < GRID_COLUMNS / 2;

        int horizontalOffset = isInLeftHalf ?
                - INITIAL_HORIZONTAL_OFFSET : INITIAL_HORIZONTAL_OFFSET;

        return cell.getX() + horizontalOffset;
    }

    private int getInitialSpawnY(Cell cell) {
        int rowsAboveBottom = GRID_ROWS - cell.getRow() - 1;

        return -cell.getHeight()
                - INITIAL_TOP_MARGIN
                - rowsAboveBottom * INITIAL_ROW_GAP;
    }

    private int getInitialDelayFrames(int column) {

        int leftCenterColumn = GRID_COLUMNS / 2 - 1;
        int rightCenterColumn = GRID_COLUMNS / 2;

        int distanceFromCenter =
                Math.min(
                        Math.abs(column - leftCenterColumn),
                        Math.abs(column - rightCenterColumn)
                );

        return distanceFromCenter * INITIAL_COLUMN_DELAY_FRAMES;
    }

    private EnemyType chooseEnemyType(int row, int column) {

        boolean alternateCell = (row + column) % 2 != 0;

        if (currentLevel == 2 && alternateCell) {
            return EnemyType.FAST;
        }

        if (currentLevel == 3 && alternateCell) {
            return EnemyType.ZIGZAG;
        }

        return EnemyType.NORMAL;
    }

    private Enemy createEnemyForCell(Cell cell, int x, int y) {
        EnemyType enemyType = cell.getEnemyType();

        if (enemyType == EnemyType.FAST) {
            return new FastEnemy(
                    x,
                    y,
                    1,
                    cell
            );
        }

        if (enemyType == EnemyType.ZIGZAG) {
            return new ZigzagEnemy(
                    x,
                    y,
                    2,
                    cell
            );
        }

        return new NormalEnemy(
                x,
                y,
                2,
                cell
        );
    }

    private Enemy createReplacementEnemy(Cell cell, int panelWidth) {

        int spawnX;

        if (Math.random() < 0.5) {
            spawnX = 0;
        } else {
            spawnX = panelWidth - cell.getWidth();
        }

        int spawnY = 0;

        return createEnemyForCell(
                cell,
                spawnX,
                spawnY
        );
    }

    public void updateEnteringEnemies() {

        if (boss != null) {
            boss.updateEntrance();
            return;
        }

        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    public void updateRunningEnemies(int panelWidth, long currentTime) {

        if (boss != null) {
            boss.updateBoss(panelWidth);
            return;
        }

        if (enemies.isEmpty()) {
            return;
        }

        updateFastShiftState();
        tryStartFastShift(currentTime);

        enemyMovementFraction += levelConfig.horizontalSpeed();
        int movementPixels = (int) enemyMovementFraction;
        enemyMovementFraction -= movementPixels;

        int horizontalMovement = 0;
        int verticalMovement = 0;

        if (movementPixels > 0) {
            boolean reachedEdge = gridWillReachEdge(panelWidth, movementPixels);

            if (reachedEdge) {
                enemyDirection *= -1;

                verticalMovement = levelConfig.dropDistance();
            } else {
                horizontalMovement = enemyDirection * movementPixels;
            }

            moveCells(horizontalMovement, verticalMovement);

            for (Enemy enemy : enemies) {
                if (!enemy.isMovingToCell()) {
                    enemy.move(horizontalMovement, verticalMovement);
                }
            }
        }

        // Replacement enemies may still be
        // moving toward their moving cells.
        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    private void moveCells(int horizontalMovement, int verticalMovement) {
        for (Cell[] row : cellGrid) {
            for (Cell cell : row) {

                if (cell != null) {
                    cell.move(horizontalMovement, verticalMovement);
                }
            }
        }
    }

    public boolean initialEntranceFinished() {

        if (boss != null) {
            return boss.isEntranceFinished();
        }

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

    private void tryStartFastShift(long currentTime) {
        long shiftInterval = levelConfig.fastShiftInterval();

        if (shiftInterval <= 0
                || !fastShiftTimerStarted
                || fastShiftInProgress()) {

            return;
        }

        if (currentTime - lastFastShiftTime < shiftInterval) {
            return;
        }

        FastEnemy fastEnemy = chooseSettledFastEnemy();

        if (fastEnemy == null) {
            lastFastShiftTime = currentTime;
            return;
        }

        Cell sourceCell = fastEnemy.getCell();

        int direction = random.nextBoolean() ? 1 : -1;
        int targetColumn = sourceCell.getColumn() + direction;

        if (targetColumn < 0 || targetColumn >= GRID_COLUMNS) {
            direction *= -1;
            targetColumn = sourceCell.getColumn() + direction;
        }

        Cell targetCell = cellGrid[sourceCell.getRow()][targetColumn];

        Enemy targetEnemy = findEnemyInCell(targetCell);

        if (targetEnemy != null && targetEnemy.isMovingToCell()) {
            lastFastShiftTime = currentTime;
            return;
        }

        sourceCell.swapContentWith(targetCell);
        fastEnemy.moveToCell(targetCell, FAST_SHIFT_SPEED);

        if (targetEnemy != null) {
            targetEnemy.moveToCell(sourceCell, FAST_SHIFT_SPEED);
        }

        shiftingFastEnemy = fastEnemy;
        shiftingOtherEnemy = targetEnemy;

        lastFastShiftTime = currentTime;
    }

    public void startFastShiftTimer(
            long currentTime) {

        lastFastShiftTime = currentTime;
        fastShiftTimerStarted = true;
    }

    private FastEnemy chooseSettledFastEnemy() {
        List<FastEnemy> candidates = new ArrayList<>();

        for (Enemy enemy : enemies) {
            if (enemy instanceof FastEnemy fastEnemy && !fastEnemy.isMovingToCell()) {

                candidates.add(fastEnemy);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        int randomIndex = random.nextInt(candidates.size());

        return candidates.get(randomIndex);
    }

    private Enemy findEnemyInCell(Cell targetCell) {
        for (Enemy enemy : enemies) {
            if (enemy.getCell() == targetCell) {
                return enemy;
            }
        }

        return null;
    }

    private void updateFastShiftState() {
        if (shiftingFastEnemy == null) {
            return;
        }

        boolean fastEnemyFinished =
                !enemies.contains(shiftingFastEnemy)
                        || !shiftingFastEnemy.isMovingToCell();

        boolean otherEnemyFinished =
                shiftingOtherEnemy == null
                        || !enemies.contains(shiftingOtherEnemy)
                        || !shiftingOtherEnemy.isMovingToCell();

        if (fastEnemyFinished && otherEnemyFinished) {
            shiftingFastEnemy = null;
            shiftingOtherEnemy = null;
        }
    }

    public int defeatEnemy(
            int enemyIndex,
            boolean giveScore,
            int panelWidth) {

        if (enemyIndex < 0 || enemyIndex >= enemies.size()) {
            return 0;
        }

        Enemy enemy = enemies.get(enemyIndex);

        int earnedScore = 0;

        if (giveScore) {
            earnedScore = enemy.getScoreValue();
        }

        Cell cell = enemy.getCell();

        enemies.remove(enemyIndex);
        initialEnemies.remove(enemy);

        if (enemy == boss) {
            boss = null;
        }

        if (cell == null) {
            return earnedScore;
        }

        cell.enemyDefeated();

        if (cell.needsReplacement()) {
            Enemy replacement = createReplacementEnemy(cell, panelWidth);
            enemies.add(replacement);
        }

        return earnedScore;
    }

    public void removeEscapedEnemies(int panelHeight) {

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);

            if (enemy.isBoss() || !enemy.isOutOfScreen(panelHeight)) {
                continue;
            }

            escapedEnemyCount++;

            Cell cell = enemy.getCell();

            enemies.remove(i);
            initialEnemies.remove(enemy);

            if (cell != null) {
                cell.close();
            }
        }
    }

    private boolean gridWillReachEdge(int panelWidth, int movementPixels) {

        int rightEdge = panelWidth - ENEMY_EDGE_MARGIN;

        for (Cell[] row : cellGrid) {
            for (Cell cell : row) {

                if (cell == null) {
                    continue;
                }

                int nextX = cell.getX() + enemyDirection * movementPixels;

                boolean reachedRightEdge =
                        enemyDirection > 0 && nextX + cell.getWidth() >= rightEdge;

                boolean reachedLeftEdge =
                        enemyDirection < 0 && nextX <= ENEMY_EDGE_MARGIN;

                if (reachedRightEdge || reachedLeftEdge) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isLevelComplete() {
        if (levelConfig.bossLevel()) {
            return boss == null;
        }

        return getActiveCellCount() == 0;
    }

    public boolean isPerfectClear() {
        if (levelConfig.bossLevel()) {
            return false;
        }

        return isLevelComplete() && escapedEnemyCount == 0;
    }

    public void draw(Graphics g, long currentTime) {

        for (Enemy enemy : enemies) {
            if (enemy == boss && shouldHideBoss(currentTime)) {
                continue;
            }

            enemy.draw(g);
        }

        for (Explosion explosion : bossExplosions) {
            explosion.draw(g, currentTime);
        }
    }

    private boolean fastShiftInProgress() {
        return shiftingFastEnemy != null;
    }

    List<Enemy> getEnemies() {
        return enemies;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getEnemyCount() {
        return enemies.size();
    }

    public int getActiveCellCount() {
        if (cellGrid == null) {
            return 0;
        }

        int activeCellCount = 0;

        for (Cell[] row : cellGrid) {
            for (Cell cell : row) {
                if (cell.needsReplacement()) {
                    activeCellCount++;
                }
            }
        }

        return activeCellCount;
    }

    public long getEggDropInterval() {
        return levelConfig.eggDropInterval();
    }

    public int getClearBonus() {
        return levelConfig.clearBonus();
    }

    public boolean isBossLevel() {
        return levelConfig != null
                && levelConfig.bossLevel();
    }

    Boss getBoss() {
        return boss;
    }

    public long getCurrentEnemyAttackInterval() {
        long normalInterval = levelConfig.eggDropInterval();

        if (boss == null) {
            return normalInterval;
        }

        return boss.getAttackInterval(normalInterval);
    }

    public void startBossEnrageTransition(long currentTime) {

        if (boss == null
                || bossTransition != BossTransition.NONE
                || !boss.shouldStartEnrageTransition()) {

            return;
        }

        bossTransition = BossTransition.ENRAGE;

        bossExplosions.clear();

        int leftExplosionX =
                boss.getX() + boss.getWidth() / 3;

        int rightExplosionX =
                boss.getX() + boss.getWidth() * 2 / 3;

        int upperExplosionY =
                boss.getY() + boss.getHeight() / 3;

        int lowerExplosionX =
                boss.getX() + boss.getWidth() / 2;

        int lowerExplosionY =
                boss.getY() + boss.getHeight() * 2 / 3;

        long firstExplosionTime =
                currentTime + BOSS_EXPLOSION_DELAY;

        long secondExplosionTime =
                firstExplosionTime + SMALL_EXPLOSION_GAP;

        long thirdExplosionTime =
                secondExplosionTime + SMALL_EXPLOSION_GAP;

        bossExplosions.add(
                Explosion.createBossFirstPhase(
                        leftExplosionX,
                        upperExplosionY,
                        firstExplosionTime
                )
        );

        bossExplosions.add(
                Explosion.createBossFirstPhase(
                        rightExplosionX,
                        upperExplosionY,
                        secondExplosionTime
                )
        );

        bossExplosions.add(
                Explosion.createBossFirstPhase(
                        lowerExplosionX,
                        lowerExplosionY,
                        thirdExplosionTime
                )
        );
    }

    public void startBossDeathTransition(long currentTime) {

        if (boss == null || bossTransition != BossTransition.NONE) {
            return;
        }

        bossTransition = BossTransition.DEATH;

        bossExplosions.clear();

        int explosionCenterX =
                boss.getX() + boss.getWidth() / 2;

        int explosionCenterY =
                boss.getY() + boss.getHeight() / 2;

        bossExplosions.add(
                Explosion.createBossFinalPhase(
                        explosionCenterX,
                        explosionCenterY,
                        currentTime + BOSS_EXPLOSION_DELAY
                )
        );
    }

    public int completeBossTransition() {

        if (bossTransition == BossTransition.ENRAGE) {

            if (boss != null) {
                boss.activateEnragedMode();
            }

            bossExplosions.clear();
            bossTransition = BossTransition.NONE;

            return 0;
        }

        if (bossTransition== BossTransition.DEATH) {
            int earnedScore = 0;

            if (boss != null) {
                earnedScore = boss.getScoreValue();
                enemies.remove(boss);
                boss = null;
            }

            bossExplosions.clear();
            bossTransition = BossTransition.NONE;

            return earnedScore;
        }

        return 0;
    }

    public boolean isBossTransitionActive() {
        return bossTransition != BossTransition.NONE;
    }

    public boolean isBossDeathTransition() {
        return bossTransition == BossTransition.DEATH;
    }

    public boolean isBossTransitionFinished(long currentTime) {

        if (bossTransition == BossTransition.NONE) {
            return false;
        }

        for (Explosion explosion : bossExplosions) {
            if (!explosion.isFinished(currentTime)) {
                return false;
            }
        }

        return true;
    }

    private boolean shouldHideBoss(long currentTime) {
        if (bossTransition != BossTransition.DEATH) {
            return false;
        }

        for (Explosion explosion : bossExplosions) {
            if (explosion.isFinalExplosion()
                    && explosion.isFadeInFinished(currentTime)) {

                return true;
            }
        }

        return false;
    }
}