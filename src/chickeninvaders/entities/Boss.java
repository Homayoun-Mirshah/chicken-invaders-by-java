package chickeninvaders.entities;

import java.awt.image.BufferedImage;
import java.util.List;

public abstract class Boss extends Enemy {

    private final int maxHp;
    private final int entranceTargetY;

    private final double entranceSpeed;

    private double entranceExactY;
    private boolean entranceFinished;

    protected Boss(
            int x,
            int startY,
            int entranceTargetY,
            int width,
            int height,
            int hp,
            int scoreValue,
            BufferedImage image,
            double entranceSpeed) {

        super(
                x,
                startY,
                width,
                height,
                hp,
                scoreValue,
                image,
                null,
                0
        );

        maxHp = hp;

        this.entranceTargetY = entranceTargetY;
        this.entranceSpeed = entranceSpeed;

        entranceExactY = startY;
        entranceFinished = startY >= entranceTargetY;
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    public int getHp() {
        return Math.max(0, hp);
    }

    public int getMaxHp() {
        return maxHp;
    }

    public abstract void updateBoss(int panelWidth);

    public void updateEntrance() {

        if (entranceFinished) {
            return;
        }

        entranceExactY += entranceSpeed;

        if (entranceExactY >= entranceTargetY) {
            entranceExactY = entranceTargetY;
            entranceFinished = true;
        }

        y = (int) Math.round(entranceExactY);
    }

    public abstract List<Egg> createAttackEggs();

    public long getAttackInterval(long normalInterval) {
        return normalInterval;
    }

    public boolean shouldStartEnrageTransition() {
        return false;
    }

    public boolean isEntranceFinished() {
        return entranceFinished;
    }

    public void activateEnragedMode() {
    }
}