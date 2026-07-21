package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class PowerUp {
    private static final int WIDTH = 30;
    private static final int HEIGHT = 30;

    private static final int FALL_SPEED = 2;

    private int x;
    private int y;

    private final PowerUpType type;
    private final BufferedImage image;

    public PowerUp(int x, int y, PowerUpType type) {
        this.x = x;
        this.y = y;
        this.type = type;

        image = AssetManager.loadImage(
                type.getImagePath()
        );
    }

    public void update() {
        y += FALL_SPEED;
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(
                    image,
                    x,
                    y,
                    WIDTH,
                    HEIGHT,
                    null
            );

            return;
        }

        drawFallback(g);
    }

    private void drawFallback(Graphics g) {
        Font oldFont = g.getFont();

        g.setColor(getFallbackColor());
        g.fillRoundRect(
                x,
                y,
                WIDTH,
                HEIGHT,
                16,
                16
        );

        g.setColor(Color.WHITE);
        g.drawRoundRect(
                x,
                y,
                WIDTH,
                HEIGHT,
                16,
                16
        );

        g.setFont(oldFont.deriveFont(Font.BOLD, 22f));

        String label = type.getShortLabel();

        int labelX = x + (WIDTH - g.getFontMetrics().stringWidth(label)) / 2;
        int labelY = y + (HEIGHT + g.getFontMetrics().getAscent()) / 2 - 3;

        g.drawString(label, labelX, labelY);
        g.setFont(oldFont);
    }

    private Color getFallbackColor() {
        return switch (type) {
            case ADD_FIRE ->
                    new Color(230, 120, 40);

            case RAPID_FIRE ->
                    new Color(220, 50, 50);

            case EXTRA_LIFE ->
                    new Color(70, 200, 90);

            case SHIELD ->
                    new Color(70, 170, 240);

            case FREEZE ->
                    new Color(120, 210, 240);
        };
    }

    public boolean isOutOfScreen(int panelHeight) {
        return y >= panelHeight;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public PowerUpType getType() {
        return type;
    }

    public static int getWidth() {
        return WIDTH;
    }

    public static int getHeight() {
        return HEIGHT;
    }
}