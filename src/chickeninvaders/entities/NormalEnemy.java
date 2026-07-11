package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.image.BufferedImage;

public class NormalEnemy extends Enemy {
    private static final BufferedImage IMAGE =
            AssetManager.loadImage("/assets/images/chicken/normal_chicken.png");

    public NormalEnemy(int x, int y) {
        super(x, y, 55, 55, 1, 10, IMAGE);
    }
}