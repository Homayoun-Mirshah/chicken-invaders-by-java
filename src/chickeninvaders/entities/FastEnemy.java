package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.image.BufferedImage;

public class FastEnemy extends Enemy {
    private static final int WIDTH = 55;
    private static final int HEIGHT = 55;
    private static final int SCORE_VALUE = 15;
    private static final int CELL_ENTRY_SPEED = 6;

    private static final BufferedImage IMAGE =
            AssetManager.loadImage(
                    "/assets/images/chicken/fast_chicken.png"
            );

    public FastEnemy(int x, int y, int hp,
                     Cell cell) {

        super(
                x,
                y,
                WIDTH,
                HEIGHT,
                hp,
                SCORE_VALUE,
                IMAGE,
                cell,
                CELL_ENTRY_SPEED
        );
    }
}