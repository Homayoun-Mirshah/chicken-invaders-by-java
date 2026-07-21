package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class BossLevel4 extends Boss {

    private enum AttackPattern {
        CARDINAL,
        DIAGONAL
    }

    private static final int WIDTH = 180;
    private static final int HEIGHT = 140;

    private static final int HP = 100;
    private static final int ENRAGED_HP = 40;

    private static final int SCORE_VALUE = 500;

    private static final int START_Y = 75;
    private static final int EDGE_MARGIN = 20;

    private static final double ENTRANCE_SPEED = 3.0;
    private static final double VERTICAL_AMPLITUDE = 80.0;
    private static final double VERTICAL_PHASE_STEP = 0.025;

    private static final double EGG_SPEED = 4.0;
    private static final double ENRAGED_MOVE_MULTIPLIER = 2;
    private static final double ENRAGED_ATTACK_INTERVAL_MULTIPLIER = 0.30;

    private static final BufferedImage IMAGE =
            AssetManager.loadImage(
                    "/assets/images/chicken/boss1.png"
            );

    private final double normalHorizontalSpeed;
    private final double baseY;

    private boolean enraged;

    private double exactX;
    private double verticalPhase;

    private int horizontalDirection;

    private AttackPattern nextAttackPattern;

    public BossLevel4(int panelWidth, double horizontalSpeed) {

        super(
                (panelWidth - WIDTH) / 2,
                -HEIGHT,
                START_Y,
                WIDTH,
                HEIGHT,
                HP,
                SCORE_VALUE,
                IMAGE,
                ENTRANCE_SPEED
        );

        enraged = false;

        normalHorizontalSpeed = horizontalSpeed;

        exactX = x;
        baseY = START_Y;

        verticalPhase = 0;
        horizontalDirection = 1;

        nextAttackPattern = AttackPattern.CARDINAL;
    }

    @Override
    public void updateBoss(int panelWidth) {

        double movementMultiplier =
                isEnraged() ? ENRAGED_MOVE_MULTIPLIER : 1.0;

        double currentHorizontalSpeed =
                normalHorizontalSpeed * movementMultiplier;

        exactX += horizontalDirection * currentHorizontalSpeed;

        double minimumX = EDGE_MARGIN;
        double maximumX = panelWidth - WIDTH - EDGE_MARGIN;

        if (exactX <= minimumX) {
            exactX = minimumX;
            horizontalDirection = 1;

        } else if (exactX >= maximumX) {
            exactX = maximumX;
            horizontalDirection = -1;
        }

        verticalPhase += VERTICAL_PHASE_STEP * movementMultiplier;

        double exactY =
                baseY + Math.sin(verticalPhase) * VERTICAL_AMPLITUDE;

        x = (int) Math.round(exactX);
        y = (int) Math.round(exactY);
    }

    @Override
    public long getAttackInterval(long normalInterval) {
        if (!isEnraged()) {
            return normalInterval;
        }

        return Math.round(
                normalInterval * ENRAGED_ATTACK_INTERVAL_MULTIPLIER
        );
    }

    @Override
    public List<Egg> createAttackEggs() {

        List<Egg> attackEggs = new ArrayList<>();

        double eggX = x + width / 2.0 - Egg.getWidth() / 2.0;
        double eggY = y + height / 2.0 - Egg.getHeight() / 2.0;

        if (nextAttackPattern == AttackPattern.CARDINAL) {
            addCardinalAttack(attackEggs, eggX, eggY);
            nextAttackPattern = AttackPattern.DIAGONAL;
        } else {
            addDiagonalAttack(attackEggs, eggX, eggY);
            nextAttackPattern = AttackPattern.CARDINAL;
        }

        return attackEggs;
    }

    private void addCardinalAttack(List<Egg> attackEggs,
                                   double eggX, double eggY) {

        // Up
        attackEggs.add(
                createAttackEgg(eggX, eggY, 0, -EGG_SPEED)
        );

        // Down
        attackEggs.add(
                createAttackEgg(eggX, eggY, 0, EGG_SPEED)
        );

        // Left
        attackEggs.add(
                createAttackEgg(eggX, eggY, -EGG_SPEED, 0)
        );

        // Right
        attackEggs.add(
                createAttackEgg(eggX, eggY, EGG_SPEED, 0)
        );
    }

    private void addDiagonalAttack(
            List<Egg> attackEggs,
            double eggX,
            double eggY) {

        double diagonalSpeed = EGG_SPEED / Math.sqrt(2);

        // Up-left
        attackEggs.add(
                createAttackEgg(eggX, eggY, -diagonalSpeed, -diagonalSpeed)
        );

        // Up-right
        attackEggs.add(
                createAttackEgg(eggX, eggY, diagonalSpeed, -diagonalSpeed)
        );

        // Down-left
        attackEggs.add(
                createAttackEgg(eggX, eggY, -diagonalSpeed, diagonalSpeed)
        );

        // Down-right
        attackEggs.add(
                createAttackEgg(eggX, eggY, diagonalSpeed, diagonalSpeed)
        );
    }

    private Egg createAttackEgg(
            double eggX,
            double eggY,
            double velocityX,
            double velocityY) {

        if (isEnraged()) {
            return new ZigzagEgg(
                    eggX,
                    eggY,
                    velocityX,
                    velocityY
            );
        }

        return new Egg(
                eggX,
                eggY,
                velocityX,
                velocityY
        );
    }

    private boolean isEnraged() {
        return enraged;
    }

    @Override
    public boolean shouldStartEnrageTransition() {
        return !enraged
                && getHp() <= ENRAGED_HP
                && !isDead();
    }

    @Override
    public void activateEnragedMode() {
        enraged = true;
    }
}