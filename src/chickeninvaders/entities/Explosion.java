package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Explosion {
    private static final BufferedImage NORMAL_IMAGE =
            AssetManager.loadImage(
                    "/assets/images/airplane/Explosion.png"
            );

    private static final BufferedImage FINAL_IMAGE =
            AssetManager.loadImage(
                    "/assets/images/airplane/Explosion2.png"
            );

    private final BufferedImage image;

    private final int centerX;
    private final int centerY;
    private final int width;
    private final int height;

    private final long fadeInDuration;
    private final long visibleDuration;
    private final long fadeOutDuration;

    private final boolean finalExplosion;
    private final long startTime;

    private Explosion(BufferedImage image,
                      int centerX,
                      int centerY,
                      int width,
                      int height,
                      long fadeInDuration,
                      long visibleDuration,
                      long fadeOutDuration,
                      boolean finalExplosion) {

        this.image = image;
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
        this.fadeInDuration = fadeInDuration;
        this.visibleDuration = visibleDuration;
        this.fadeOutDuration = fadeOutDuration;
        this.finalExplosion = finalExplosion;

        this.startTime = System.currentTimeMillis();
    }

    public static Explosion createNormal(int centerX, int centerY) {
        return new Explosion(
                NORMAL_IMAGE,
                centerX,
                centerY,
                110,
                110,
                300,
                700,
                100,
                false
        );
    }

    public static Explosion createFinal(int centerX, int centerY) {
        return new Explosion(
                FINAL_IMAGE,
                centerX,
                centerY,
                200,
                200,
                1000,
                1200,
                500,
                true
        );
    }

    public void draw(Graphics g) {
        float alpha = calculateAlpha();

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setComposite(
                AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        alpha
                )
        );

        int drawX = centerX - width / 2;
        int drawY = centerY - height / 2;

        if (image != null) {
            g2.drawImage(
                    image,
                    drawX,
                    drawY,
                    width,
                    height,
                    null
            );
        } else {
            g2.setColor(Color.ORANGE);
            g2.fillOval(drawX, drawY, width, height);
        }

        g2.dispose();
    }

    private float calculateAlpha() {
        long elapsedTime =
                System.currentTimeMillis() - startTime;

        if (elapsedTime < fadeInDuration) {
            return (float) elapsedTime / fadeInDuration;
        }

        long fadeOutStart =
                fadeInDuration + visibleDuration;

        if (elapsedTime < fadeOutStart) {
            return 1.0f;
        }

        long fadeOutElapsed =
                elapsedTime - fadeOutStart;

        if (fadeOutElapsed < fadeOutDuration) {
            return 1.0f
                    - (float) fadeOutElapsed
                    / fadeOutDuration;
        }

        return 0.0f;
    }

    public boolean isFadeInFinished() {
        long elapsedTime =
                System.currentTimeMillis() - startTime;

        return elapsedTime >= fadeInDuration;
    }

    public boolean isFinished() {
        long totalDuration =
                fadeInDuration
                        + visibleDuration
                        + fadeOutDuration;

        return System.currentTimeMillis() - startTime
                >= totalDuration;
    }

    public boolean isFinalExplosion() {
        return finalExplosion;
    }
}