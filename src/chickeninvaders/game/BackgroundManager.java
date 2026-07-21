package chickeninvaders.game;

import chickeninvaders.util.AssetManager;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class BackgroundManager {
    private static final String BACKGROUND_PATH =
            "/assets/images/background/background2.jpg";

    private final BufferedImage background;

    public BackgroundManager() {
        background = AssetManager.loadImage(BACKGROUND_PATH);
    }

    public void draw(Graphics g, int panelWidth, int panelHeight) {

        if (background != null) {
            g.drawImage(
                    background,
                    0,
                    0,
                    panelWidth,
                    panelHeight,
                    null
            );

            return;
        }

        g.setColor(Color.BLACK);
        g.fillRect(
                0,
                0,
                panelWidth,
                panelHeight
        );
    }
}