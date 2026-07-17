package chickeninvaders.entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class Enemy {
    private static final int CELL_ENTRY_SPEED = 4;

    protected int x;
    protected int y;

    protected int width;
    protected int height;

    protected int hp;
    protected int scoreValue;

    protected BufferedImage image;

    protected Cell cell;
    protected boolean movingToCell;


    public Enemy(int x, int y,
                 int width, int height,
                 int hp, int scoreValue,
                 BufferedImage image,
                 Cell cell,
                 boolean movingToCell) {

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.hp = hp;
        this.scoreValue = scoreValue;
        this.image = image;
        this.cell = cell;
        this.movingToCell = movingToCell;
    }

    public void update() {
        if (!movingToCell || cell == null) {
            return;
        }

        x = moveTowards(x, cell.getX(), CELL_ENTRY_SPEED);
        y = moveTowards(y, cell.getY(), CELL_ENTRY_SPEED);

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

    private int moveTowards(int current, int target, int speed) {
        if (current < target) {
            return Math.min(current + speed, target);
        }

        if (current > target) {
            return Math.max(current - speed, target);
        }

        return current;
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
}