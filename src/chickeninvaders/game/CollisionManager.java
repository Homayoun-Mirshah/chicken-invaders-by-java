package chickeninvaders.game;

import chickeninvaders.entities.Boss;
import chickeninvaders.entities.Bullet;
import chickeninvaders.entities.Egg;
import chickeninvaders.entities.Enemy;

import java.awt.Rectangle;
import java.util.List;

public class CollisionManager {
    private final PlayerManager playerManager;
    private final ProjectileManager projectileManager;
    private final LevelManager levelManager;
    private final PowerUpManager powerUpManager;

    public CollisionManager(
            PlayerManager playerManager,
            ProjectileManager projectileManager,
            LevelManager levelManager,
            PowerUpManager powerUpManager) {

        this.playerManager = playerManager;
        this.projectileManager = projectileManager;
        this.levelManager = levelManager;
        this.powerUpManager = powerUpManager;
    }

    public int checkBulletEnemyCollisions(int panelWidth, long currentTime) {

        List<Bullet> bullets = projectileManager.getBullets();
        List<Enemy> enemies = levelManager.getEnemies();

        int earnedScore = 0;

        for (int i = bullets.size() - 1; i >= 0; i--) {

            Bullet bullet = bullets.get(i);

            for (int j = enemies.size() - 1; j >= 0; j--) {

                Enemy enemy = enemies.get(j);

                if (!bullet.getBounds().intersects(enemy.getBounds())) {
                    continue;
                }

                enemy.takeDamage(1);
                bullets.remove(i);

                if (enemy instanceof Boss boss) {

                    if (boss.isDead()) {
                        levelManager.startBossDeathTransition(currentTime);

                        return earnedScore;
                    }

                    if (boss.shouldStartEnrageTransition()) {
                        levelManager.startBossEnrageTransition(currentTime);

                        return earnedScore;
                    }

                    break;
                }

                if (enemy.isDead()) {
                    powerUpManager.trySpawnFromEnemy(enemy);

                    earnedScore +=
                            levelManager.defeatEnemy(j, true, panelWidth);
                }

                break;
            }
        }

        return earnedScore;
    }

    public void checkEnemyPlayerCollisions(int panelWidth) {

        if (!playerManager.canBeHit()) {
            return;
        }

        List<Enemy> enemies = levelManager.getEnemies();
        Rectangle playerBounds = playerManager.getBounds();

        for (int i = enemies.size() - 1; i >= 0; i--) {

            Enemy enemy = enemies.get(i);

            if (!enemy.getBounds().intersects(playerBounds)) {
                continue;
            }

            if (!enemy.isBoss()) {
                levelManager.defeatEnemy(i, false, panelWidth);
            }

            playerManager.hit();
            return;
        }
    }

    public void checkEggPlayerCollisions() {
        if (!playerManager.canBeHit()) {
            return;
        }

        List<Egg> eggs = projectileManager.getEggs();
        Rectangle playerBounds = playerManager.getBounds();

        for (int i = eggs.size() - 1; i >= 0; i--) {

            Egg egg = eggs.get(i);

            if (!egg.getBounds().intersects(playerBounds)) {
                continue;
            }

            eggs.remove(i);
            playerManager.hit();
            return;
        }
    }
}