package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Plane {
    private int x;
    private int y;

    private final int width;
    private final int height;
    private final int speed;

    private final BufferedImage image;

    public Plane(int x, int y) {
        this.x = x;
        this.y = y;

        this.width = 60;
        this.height = 60;
        this.speed = 5;

        this.image = AssetManager.loadImage("/assets/images/airplane/1.png");
    }

    public void update(boolean movingLeft, boolean movingRight,
                       boolean movingUp, boolean movingDown,
                       int panelWidth, int panelHeight) {

        if (movingLeft) {
            x -= speed;
        }

        if (movingRight) {
            x += speed;
        }

        if (movingUp) {
            y -= speed;
        }

        if (movingDown) {
            y += speed;
        }

        keepInsidePanel(panelWidth, panelHeight);
    }

    private void keepInsidePanel(int panelWidth, int panelHeight) {
        if (x < 0) {
            x = 0;
        }

        if (x + width > panelWidth) {
            x = panelWidth - width;
        }

        if (y < 0) {
            y = 0;
        }

        if (y + height > panelHeight) {
            y = panelHeight - height;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(
                x,
                y,
                width,
                height
        );
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, width, height, null);
        } else {
            g.setColor(Color.CYAN);
            g.fillRect(x, y, width, height);
        }
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}