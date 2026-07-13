package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.image.BufferedImage;

public class NormalEnemy extends Enemy {
    private static final int WIDTH = 55;
    private static final int HEIGHT = 55;
    private static final int SCORE_VALUE = 10;

    private static final BufferedImage IMAGE =
            AssetManager.loadImage("/assets/images/chicken/normal_chicken.png");

    public NormalEnemy(int x, int y, int hp,
                       Cell cell, boolean movingToCell) {

        super(
                x,
                y,
                WIDTH,
                HEIGHT,
                hp,
                SCORE_VALUE,
                IMAGE,
                cell,
                movingToCell
        );
    }

    public static int getDefaultWidth() {
        return WIDTH;
    }
}