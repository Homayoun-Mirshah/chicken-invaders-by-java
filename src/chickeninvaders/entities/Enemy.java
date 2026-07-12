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

    public Enemy(int x, int y, int width, int height, int hp, int scoreValue, BufferedImage image) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.hp = hp;
        this.scoreValue = scoreValue;
        this.image = image;
    }

    public void update() {
        /* TODO */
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

    public void takeDamage(int damage) {
        hp -= damage;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean isOutOfScreen(int panelHeight) {
        return y >= panelHeight;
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
}