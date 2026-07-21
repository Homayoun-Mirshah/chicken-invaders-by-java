package chickeninvaders.game;

import chickeninvaders.entities.Explosion;
import chickeninvaders.entities.Plane;

import java.awt.*;

public class PlayerManager {
    private static final int INITIAL_LIVES = 3;
    private static final int MAX_LIVES = 5;

    private static final long SHIELD_DURATION = 10_000;

    private static final long BLINK_DURATION = 3000;
    private static final long BLINK_INTERVAL = 120;

    private final GameClock clock;
    private final InputState inputState;

    private Plane plane;
    private PlaneState planeState;
    private Explosion activeExplosion;

    private int lives;

    private long blinkStartTime;
    private long shieldEndTime;

    public PlayerManager(GameClock clock, InputState inputState) {
        this.clock = clock;
        this.inputState = inputState;
    }

    public void startNewGame(int panelWidth, int panelHeight) {

        plane = new Plane(0, 0);

        int planeX = panelWidth / 2 - plane.getWidth() / 2;
        int planeY = panelHeight - 120;

        plane.setPosition(planeX, planeY);

        lives = INITIAL_LIVES;

        planeState = PlaneState.NORMAL;
        activeExplosion = null;
        blinkStartTime = 0;
        shieldEndTime = 0;
    }

    public void update(int panelWidth, int panelHeight) {
        updateState();

        if (!canMove()) {
            return;
        }

        plane.update(
                inputState.isMovingLeft(),
                inputState.isMovingRight(),
                inputState.isMovingUp(),
                inputState.isMovingDown(),
                panelWidth,
                panelHeight
        );
    }

    private void updateState() {
        long currentTime = clock.now();

        if (planeState == PlaneState.EXPLODING
                && activeExplosion != null
                && activeExplosion.isFinished(currentTime)) {

            boolean wasFinalExplosion = activeExplosion.isFinalExplosion();

            activeExplosion = null;

            if (wasFinalExplosion) {
                planeState = PlaneState.DEAD;
                return;
            }

            planeState = PlaneState.BLINKING;
            blinkStartTime = currentTime;
        }

        if (planeState == PlaneState.BLINKING) {
            long elapsedTime = currentTime - blinkStartTime;

            if (elapsedTime >= BLINK_DURATION) {
                planeState = PlaneState.NORMAL;
            }
        }
    }

    public void hit() {
        if (!canBeHit()) {
            return;
        }

        lives--;
        inputState.setShooting(false);

        int explosionCenterX = plane.getX() + plane.getWidth() / 2;
        int explosionCenterY = plane.getY() + plane.getHeight() / 2;

        long currentTime = clock.now();

        if (lives <= 0) {
            lives = 0;

            activeExplosion = Explosion.createFinal(
                    explosionCenterX,
                    explosionCenterY,
                    currentTime
            );
        } else {
            activeExplosion = Explosion.createNormal(
                    explosionCenterX,
                    explosionCenterY,
                    currentTime
            );
        }

        planeState = PlaneState.EXPLODING;

    }

    public void draw(Graphics g, boolean forcePlaneVisible) {

        if (plane == null) {
            return;
        }

        long currentTime = clock.now();

        if (shouldDrawPlane(forcePlaneVisible, currentTime)) {
            if (isShieldActive()) {
                drawShield(g);
            }

            plane.draw(g);
        }

        if (activeExplosion != null) {
            activeExplosion.draw(g, currentTime);
        }
    }

    private boolean shouldDrawPlane(boolean forcePlaneVisible, long currentTime) {

        if (plane == null || planeState == PlaneState.DEAD) {
            return false;
        }

        // During Pause and countdown, always show
        // the plane so the player knows its position.
        if (forcePlaneVisible) {
            return true;
        }

        if (planeState == PlaneState.BLINKING) {
            long elapsedTime = currentTime - blinkStartTime;
            long blinkNumber = elapsedTime / BLINK_INTERVAL;

            return blinkNumber % 2 == 0;
        }

        boolean hiddenByFinalExplosion =
                planeState == PlaneState.EXPLODING
                        && activeExplosion != null
                        && activeExplosion.isFinalExplosion()
                        && activeExplosion.isFadeInFinished(currentTime);

        return !hiddenByFinalExplosion;
    }

    private void drawShield(Graphics g) {
        Rectangle planeBounds = plane.getBounds();

        Graphics2D g2 = (Graphics2D) g.create();

        float alpha =
                (float) (0.55 + 0.20 * Math.sin(clock.now() / 120.0));

        g2.setComposite(
                AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha)
        );

        g2.setColor(
                new Color(80, 220, 255)
        );

        g2.setStroke(new BasicStroke(3f));

        int shieldMargin = 9;

        g2.drawOval(
                planeBounds.x - shieldMargin,
                planeBounds.y - shieldMargin,
                planeBounds.width + shieldMargin * 2,
                planeBounds.height + shieldMargin * 2
        );

        g2.dispose();
    }

    private boolean canMove() {
        return plane != null
                && (planeState == PlaneState.NORMAL
                || planeState == PlaneState.BLINKING);
    }

    public boolean canBeHit() {
        return plane != null
                && planeState == PlaneState.NORMAL
                && !isShieldActive();
    }

    public boolean canShoot() {
        return plane != null
                && (planeState == PlaneState.NORMAL
                || planeState == PlaneState.BLINKING);
    }

    public boolean isExploding() {
        return planeState == PlaneState.EXPLODING;
    }

    public boolean isDead() {
        return planeState == PlaneState.DEAD;
    }

    public Rectangle getBounds() {
        if (plane == null) {
            return new Rectangle();
        }

        return plane.getBounds();
    }

    public int getCenterX() {
        if (plane == null) {
            return 0;
        }

        return plane.getX() + plane.getWidth() / 2;
    }

    public int getTopY() {
        if (plane == null) {
            return 0;
        }

        return plane.getY();
    }

    public int getLives() {
        return lives;
    }

    public void addLife() {
        if (lives < MAX_LIVES) {
            lives++;
        }
    }

    public void activateShield() {
        shieldEndTime =
                clock.now()
                        + SHIELD_DURATION;
    }

    public boolean isShieldActive() {
        return clock.now()
                < shieldEndTime;
    }

    public long getShieldRemainingTime() {
        return Math.max(
                0,
                shieldEndTime
                        - clock.now()
        );
    }

    public boolean canCollectPowerUps() {
        return plane != null
                && (planeState
                == PlaneState.NORMAL
                || planeState
                == PlaneState.BLINKING);
    }
}