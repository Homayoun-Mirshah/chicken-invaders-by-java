package chickeninvaders.game;

import chickeninvaders.entities.Enemy;
import chickeninvaders.entities.PowerUp;
import chickeninvaders.entities.PowerUpType;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PowerUpManager {
    private static final double DROP_CHANCE = 0.20;

    private final Random random;
    private final List<PowerUp> powerUps;

    public PowerUpManager() {
        random = new Random();
        powerUps = new ArrayList<>();
    }

    public void startNewGame() {
        powerUps.clear();
    }

    public void resetForLevel() {
        powerUps.clear();
    }

    public void trySpawnFromEnemy(Enemy enemy) {

        if (enemy == null || enemy.isBoss()) {
            return;
        }

        if (random.nextDouble() >= DROP_CHANCE) {
            return;
        }

        PowerUpType[] types = PowerUpType.values();
        PowerUpType randomType = types[random.nextInt(types.length)];

        int spawnX = enemy.getX()
                    + enemy.getWidth() / 2
                    - PowerUp.getWidth() / 2;

        int spawnY = enemy.getY()
                    + enemy.getHeight() / 2
                    - PowerUp.getHeight() / 2;

        powerUps.add(new PowerUp(spawnX, spawnY, randomType));
    }

    public void update(int panelHeight) {

        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp powerUp = powerUps.get(i);
            powerUp.update();

            if (powerUp.isOutOfScreen(panelHeight)) {
                powerUps.remove(i);
            }
        }
    }

    public List<PowerUpType> collectPowerUps(Rectangle playerBounds) {
        List<PowerUpType> collectedTypes = new ArrayList<>();

        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp powerUp = powerUps.get(i);

            if (!powerUp.getBounds().intersects(playerBounds)) {
                continue;
            }

            collectedTypes.add(powerUp.getType());

            powerUps.remove(i);
        }

        return collectedTypes;
    }

    public void draw(Graphics g) {
        for (PowerUp powerUp : powerUps) {
            powerUp.draw(g);
        }
    }

    public int getPowerUpCount() {
        return powerUps.size();
    }
}