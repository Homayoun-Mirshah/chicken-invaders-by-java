package chickeninvaders.entities;

public class Cell {
    private final int row;
    private final int column;

    private int x;
    private int y;

    private int remainingEnemies;

    public Cell(int row, int column, int x, int y, int remainingEnemies) {
        this.row = row;
        this.column = column;
        this.x = x;
        this.y = y;
        this.remainingEnemies = remainingEnemies;
    }

    public void move(int deltaX, int deltaY) {
        x += deltaX;
        y += deltaY;
    }

    public void enemyDefeated() {
        if (remainingEnemies > 0) {
            remainingEnemies--;
        }
    }

    public boolean needsReplacement() {
        return remainingEnemies > 0;
    }

    public void close() {
        remainingEnemies = 0;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getRemainingEnemies() {
        return remainingEnemies;
    }
}