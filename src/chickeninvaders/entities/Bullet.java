package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Bullet {
    private static final int WIDTH = 12;
    private static final int HEIGHT = 30;
    private static final int SPEED = 10;

    private static final BufferedImage IMAGE =
            AssetManager.loadImage("/assets/images/airplane/shot.png");

    private int x;
    private int y;

    public Bullet(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        y -= SPEED;
    }

    public void draw(Graphics g) {
        if (IMAGE != null) {
            g.drawImage(IMAGE, x, y, WIDTH, HEIGHT, null);
        } else {
            drawSimpleBullet(g);
        }
    }

    private void drawSimpleBullet(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillRoundRect(x, y, WIDTH, HEIGHT, 8, 8);
    }

    public boolean isOutOfScreen() {
        return y + HEIGHT < 0;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public static int getWidth() {
        return WIDTH;
    }

    public static int getHeight() {
        return HEIGHT;
    }
}