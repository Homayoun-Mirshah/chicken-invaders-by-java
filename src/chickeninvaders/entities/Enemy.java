package chickeninvaders.entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class Enemy {
    protected int x;
    protected int y;

    protected int width;
    protected int height;

    protected int hp;
    protected int scoreValue;

    protected BufferedImage image;

    protected Cell cell;
    protected boolean movingToCell;

    private int cellMoveSpeed;
    private int movementDelayFrames;


    public Enemy(int x, int y,
                 int width, int height,
                 int hp, int scoreValue,
                 BufferedImage image,
                 Cell cell,
                 int cellMoveSpeed) {

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.hp = hp;
        this.scoreValue = scoreValue;
        this.image = image;
        this.cell = cell;
        this.cellMoveSpeed = cellMoveSpeed;

        movingToCell = cell != null;
        movementDelayFrames = 0;
    }

    public void update() {
        if (!movingToCell || cell == null) {
            return;
        }

        if (movementDelayFrames > 0) {
            movementDelayFrames--;
            return;
        }

        updateCellMovement();

        if (x == cell.getX() && y == cell.getY()) {
            movingToCell = false;
        }
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, width, height, null);
        } else {
            drawFallback(g);
        }
    }

    private void drawFallback(Graphics g) {
        g.setColor(Color.ORANGE);
        g.fillOval(x, y, width, height);

        g.setColor(Color.RED);
        g.drawOval(x, y, width, height);
    }

    public void move(int deltaX, int deltaY) {
        x += deltaX;
        y += deltaY;
    }

    protected void updateCellMovement() {
        x = moveTowards(
                x,
                cell.getX(),
                cellMoveSpeed
        );

        y = moveTowards(
                y,
                cell.getY(),
                cellMoveSpeed
        );
    }

    private int moveTowards(int current, int target, int speed) {
        if (current < target) {
            return Math.min(current + speed, target);
        }

        if (current > target) {
            return Math.max(current - speed, target);
        }

        return current;
    }

    public void moveToCell(Cell newCell, int moveSpeed) {

        if (newCell == null) {
            return;
        }

        cell = newCell;
        cellMoveSpeed = moveSpeed;
        movementDelayFrames = 0;
        movingToCell = true;
    }

    public void takeDamage(int damage) {
        hp -= damage;
    }

    public boolean isBoss() {
        return false;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean isOutOfScreen(int panelHeight) {
        return y >= panelHeight;
    }

    public boolean isMovingToCell() {
        return movingToCell;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Cell getCell() {
        return cell;
    }

    protected int getCellMoveSpeed() {
        return cellMoveSpeed;
    }

    public void setMovementDelayFrames(int delayFrames) {
        movementDelayFrames = Math.max(0, delayFrames);
    }
}