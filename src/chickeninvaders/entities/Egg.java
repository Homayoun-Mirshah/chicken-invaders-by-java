package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Egg {
    private static final int WIDTH = 24;
    private static final int HEIGHT = 30;

    private static final BufferedImage IMAGE =
            AssetManager.loadImage("/assets/images/chicken/egg.png");

    protected double x;
    protected double y;

    protected final double velocityX;
    protected final double velocityY;

    public Egg(double x, double y, double velocityX, double velocityY) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
    }

    public void update() {
        x += velocityX;
        y += velocityY;
    }

    public void draw(Graphics g) {
        int drawX = (int) Math.round(x);
        int drawY = (int) Math.round(y);

        if (IMAGE != null) {
            g.setColor(Color.WHITE);
            g.fillOval(
                    drawX + WIDTH / 5,
                    drawY +  HEIGHT / 5,
                    3 * WIDTH / 5,
                    3 * HEIGHT / 5
            );
            g.drawImage(
                    IMAGE,
                    drawX,
                    drawY,
                    WIDTH,
                    HEIGHT,
                    null
            );
        } else {
            g.setColor(Color.WHITE);
            g.fillOval(
                    drawX,
                    drawY,
                    WIDTH,
                    HEIGHT
            );
        }
    }

    public boolean isOutOfScreen(int panelWidth, int panelHeight) {
        return x + WIDTH < 0
                || x > panelWidth
                || y + HEIGHT < 0
                || y > panelHeight;
    }

    public Rectangle getBounds() {
        return new Rectangle(
                (int) Math.round(x),
                (int) Math.round(y),
                WIDTH,
                HEIGHT
        );
    }

    public static int getWidth() {
        return WIDTH;
    }

    public static int getHeight() {
        return HEIGHT;
    }
}