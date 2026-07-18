package chickeninvaders.game;

import chickeninvaders.entities.Cell;
import chickeninvaders.entities.Enemy;
import chickeninvaders.entities.EnemyType;
import chickeninvaders.entities.FastEnemy;
import chickeninvaders.entities.NormalEnemy;

import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

public class LevelManager {
    private static final int ENEMY_EDGE_MARGIN = 20;

    private static final int GRID_ROWS = 5;
    private static final int GRID_COLUMNS = 8;
    private static final int GRID_START_X = 120;
    private static final int GRID_START_Y = 80;
    private static final int GRID_HORIZONTAL_GAP = 70;
    private static final int GRID_VERTICAL_GAP = 60;

    private final List<Enemy> enemies;
    private final List<Enemy> initialEnemies;
    private final List<Cell> cells;

    private int currentLevel;
    private int enemyDirection;
    private int escapedEnemyCount;

    private double enemyMovementFraction;

    private LevelConfig levelConfig;

    public LevelManager() {
        enemies = new ArrayList<>();
        initialEnemies = new ArrayList<>();
        cells = new ArrayList<>();
    }

    public void startLevel(int newLevel, int panelWidth) {

        currentLevel = newLevel;
        levelConfig = LevelConfig.forLevel(currentLevel);

        enemyDirection = 1;
        enemyMovementFraction = 0;
        escapedEnemyCount = 0;

        enemies.clear();
        initialEnemies.clear();
        cells.clear();

        createEnemiesForCurrentLevel(panelWidth);
    }

    private void createEnemiesForCurrentLevel(int panelWidth) {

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
                        levelConfig.getInitialCellCounter()
                );

                cells.add(cell);

                int spawnX;

                if ((row + column) % 2 == 0) {
                    spawnX = -cell.getWidth();
                } else {
                    spawnX = panelWidth;
                }

                int spawnY = -cell.getHeight()
                             - row * 25
                             - column * 8;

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

        if (currentLevel == 2 && (row + column) % 2 != 0) {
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
                spawnY,
                true
        );
    }

    public void updateEnteringEnemies() {
        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    public void updateRunningEnemies(int panelWidth) {

        if (enemies.isEmpty() || cells.isEmpty()) {
            return;
        }

        enemyMovementFraction += levelConfig.getHorizontalSpeed();
        int movementPixels = (int) enemyMovementFraction;
        enemyMovementFraction -= movementPixels;

        int horizontalMovement = 0;
        int verticalMovement = 0;

        if (movementPixels > 0) {
            boolean reachedEdge = false;

            int rightEdge = panelWidth - ENEMY_EDGE_MARGIN;

            for (Cell cell : cells) {
                int nextX = cell.getX() + enemyDirection * movementPixels;

                boolean reachedRightEdge = enemyDirection > 0
                        && nextX + cell.getWidth() >= rightEdge;

                boolean reachedLeftEdge = enemyDirection < 0
                        && nextX <= ENEMY_EDGE_MARGIN;

                if (reachedRightEdge || reachedLeftEdge) {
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

        // Replacement enemies may still be
        // moving toward their moving cells.
        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    public boolean initialEntranceFinished() {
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

        if (cell == null) {
            return earnedScore;
        }

        cell.enemyDefeated();

        if (cell.needsReplacement()) {
            Enemy replacement = createReplacementEnemy(cell, panelWidth);
            enemies.add(replacement);
        } else {
            cells.remove(cell);
        }

        return earnedScore;
    }

    public void removeEscapedEnemies(int panelHeight) {

        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);

            if (!enemy.isOutOfScreen(panelHeight)) {
                continue;
            }

            escapedEnemyCount++;

            Cell cell = enemy.getCell();

            enemies.remove(i);
            initialEnemies.remove(enemy);

            if (cell != null) {
                cell.close();
                cells.remove(cell);
            }
        }
    }

    public boolean isLevelComplete() {
        return cells.isEmpty();
    }

    public boolean isPerfectClear() {
        return isLevelComplete() && escapedEnemyCount == 0;
    }

    public void draw(Graphics g) {
        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }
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

    public int getCellCount() {
        return cells.size();
    }

    public long getEggDropInterval() {
        return levelConfig.getEggDropInterval();
    }

    public int getClearBonus() {
        return levelConfig.getClearBonus();
    }

    public int getEscapedEnemyCount() {
        return escapedEnemyCount;
    }
}