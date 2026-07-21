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

    private final long startTime;
    private final long fadeInDuration;
    private final long visibleDuration;
    private final long fadeOutDuration;

    private final boolean finalExplosion;

    private Explosion(BufferedImage image,
                      int centerX,
                      int centerY,
                      int width,
                      int height,
                      long fadeInDuration,
                      long visibleDuration,
                      long fadeOutDuration,
                      boolean finalExplosion,
                      long startTime) {

        this.image = image;
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;

        this.fadeInDuration = fadeInDuration;
        this.visibleDuration = visibleDuration;
        this.fadeOutDuration = fadeOutDuration;

        this.finalExplosion = finalExplosion;
        this.startTime = startTime;
    }

    public static Explosion createNormal(
            int centerX,
            int centerY,
            long startTime) {

        return new Explosion(
                NORMAL_IMAGE,
                centerX,
                centerY,
                110,
                110,
                350,
                700,
                350,
                false,
                startTime
        );
    }

    public static Explosion createFinal(
            int centerX,
            int centerY,
            long startTime) {

        return new Explosion(
                FINAL_IMAGE,
                centerX,
                centerY,
                200,
                200,
                800,
                1200,
                800,
                true,
                startTime
        );
    }

    public static Explosion createBossFirstPhase(
            int centerX,
            int centerY,
            long startTime) {

        return new Explosion(
                NORMAL_IMAGE,
                centerX,
                centerY,
                95,
                95,
                120,
                260,
                180,
                false,
                startTime
        );
    }

    public static Explosion createBossFinalPhase(
            int centerX,
            int centerY,
            long startTime) {

        return new Explosion(
                FINAL_IMAGE,
                centerX,
                centerY,
                270,
                270,
                300,
                700,
                450,
                true,
                startTime
        );
    }

    public void draw(Graphics g, long currentTime) {

        if (currentTime < startTime) {
            return;
        }

        float alpha = calculateAlpha(currentTime);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setComposite(
                AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha)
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

    private float calculateAlpha(long currentTime) {
        long elapsedTime = currentTime - startTime;

        if (elapsedTime < fadeInDuration) {
            return (float) elapsedTime / fadeInDuration;
        }

        long fadeOutStart = fadeInDuration + visibleDuration;

        if (elapsedTime < fadeOutStart) {
            return 1.0f;
        }

        long fadeOutElapsed = elapsedTime - fadeOutStart;

        if (fadeOutElapsed < fadeOutDuration) {
            return 1.0f - (float) fadeOutElapsed / fadeOutDuration;
        }

        return 0.0f;
    }

    public boolean isFadeInFinished(long currentTime) {
        long elapsedTime = currentTime - startTime;

        return elapsedTime >= fadeInDuration;
    }

    public boolean isFinished(long currentTime) {
        long totalDuration = fadeInDuration
                        + visibleDuration
                        + fadeOutDuration;

        return currentTime - startTime >= totalDuration;
    }

    public boolean isFinalExplosion() {
        return finalExplosion;
    }
}