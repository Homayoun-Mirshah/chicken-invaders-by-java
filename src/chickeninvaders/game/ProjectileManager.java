package chickeninvaders.game;

import chickeninvaders.entities.*;

import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

public class ProjectileManager {
    private static final long DEFAULT_FIRE_COOLDOWN = 300;
    private static final double NORMAL_EGG_SPEED = 4;

    private final GameClock clock;
    private final InputState inputState;

    private final List<Bullet> bullets;
    private final List<Egg> eggs;

    private long fireCooldown;
    private long lastShotTime;
    private long lastEggDropTime;

    public ProjectileManager(GameClock clock,
                             InputState inputState) {

        this.clock = clock;
        this.inputState = inputState;

        bullets = new ArrayList<>();
        eggs = new ArrayList<>();

        fireCooldown = DEFAULT_FIRE_COOLDOWN;
    }

    public void startNewGame() {
        bullets.clear();
        eggs.clear();

        fireCooldown = DEFAULT_FIRE_COOLDOWN;
        lastShotTime = 0;
        lastEggDropTime = 0;
    }

    public void resetForLevel() {
        bullets.clear();
        eggs.clear();

        inputState.setShooting(false);

        lastShotTime = 0;
        lastEggDropTime = 0;
    }

    public void handlePlayerShooting(PlayerManager playerManager) {
        if (!inputState.isShooting() || !playerManager.canShoot()) {
            return;
        }

        long currentTime = clock.now();

        if (currentTime - lastShotTime < fireCooldown) {
            return;
        }

        int bulletX = playerManager.getCenterX() - Bullet.getWidth() / 2;
        int bulletY = playerManager.getTopY() - Bullet.getHeight() / 2;

        bullets.add(new Bullet(bulletX, bulletY));

        lastShotTime = currentTime;
    }

    public void startEnemyAttackTimer() {
        lastEggDropTime = clock.now();
    }

    public void tryDropEnemyEgg(List<Enemy> enemies,
                                long eggDropInterval,
                                int panelHeight) {

        if (enemies == null || enemies.isEmpty()) {
            return;
        }

        long currentTime = clock.now();

        if (currentTime - lastEggDropTime < eggDropInterval) {
            return;
        }

        List<Enemy> readyEnemies = new ArrayList<>();

        for (Enemy enemy : enemies) {

            if (enemy.isBoss()) {
                continue;
            }

            boolean isInsideScreen = enemy.getY() >= 0
                    && enemy.getY() + enemy.getHeight() <= panelHeight;

            if (!enemy.isMovingToCell() && isInsideScreen) {
                readyEnemies.add(enemy);
            }
        }

        if (readyEnemies.isEmpty()) {
            return;
        }

        int randomIndex = (int) (Math.random() * readyEnemies.size());

        Enemy selectedEnemy = readyEnemies.get(randomIndex);

        int eggX = selectedEnemy.getX()
                + selectedEnemy.getWidth() / 2
                - Egg.getWidth() / 2;

        int eggY = selectedEnemy.getY()
                + selectedEnemy.getHeight();

        if (selectedEnemy instanceof ZigzagEnemy) {
            eggs.add(
                    new ZigzagEgg(eggX, eggY, 0, NORMAL_EGG_SPEED)
            );

        } else {
            eggs.add(
                    new Egg(eggX, eggY, 0, NORMAL_EGG_SPEED)
            );
        }

        lastEggDropTime = currentTime;
    }

    public void tryFireBossAttack(Boss boss, long attackInterval) {
        if (boss == null) {
            return;
        }

        long currentTime = clock.now();

        if (currentTime - lastEggDropTime < attackInterval) {
            return;
        }

        eggs.addAll(boss.createAttackEggs());

        lastEggDropTime = currentTime;
    }

    public void update(int panelWidth, int panelHeight) {
        updateBullets();
        updateEggs(panelWidth, panelHeight);
    }

    private void updateBullets() {
        for (int i = bullets.size() - 1; i >= 0; i--) {

            Bullet bullet = bullets.get(i);
            bullet.update();

            if (bullet.isOutOfScreen()) {
                bullets.remove(i);
            }
        }
    }

    private void updateEggs(int panelWidth, int panelHeight) {
        for (int i = eggs.size() - 1; i >= 0; i--) {

            Egg egg = eggs.get(i);
            egg.update();

            if (egg.isOutOfScreen(panelWidth, panelHeight)) {
                eggs.remove(i);
            }
        }
    }

    public void draw(Graphics g) {
        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        for (Egg egg : eggs) {
            egg.draw(g);
        }
    }

    List<Bullet> getBullets() {
        return bullets;
    }

    List<Egg> getEggs() {
        return eggs;
    }

    public int getBulletCount() {
        return bullets.size();
    }

    public boolean hasActiveProjectiles() {
        return !bullets.isEmpty() || !eggs.isEmpty();
    }
}