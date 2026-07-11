package chickeninvaders.game;

import chickeninvaders.app.GameMain;
import chickeninvaders.entities.Bullet;
import chickeninvaders.entities.Enemy;
import chickeninvaders.entities.NormalEnemy;
import chickeninvaders.entities.Plane;
import chickeninvaders.model.User;
import chickeninvaders.util.AssetManager;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements KeyListener {
    private final GameMain gameMain;
    private final Timer timer;
    private final BufferedImage background;
    private final int fireCooldown = 300;

    private GameState state;

    private int score;
    private int level;
    private int lives;
    private int frameCounter;

    private long lastShotTime;

    private Plane plane;
    private List<Bullet> bullets;
    private List<Enemy> enemies;

    private boolean movingLeft;
    private boolean movingRight;
    private boolean movingUp;
    private boolean movingDown;
    private boolean shooting;

    public GamePanel(GameMain gameMain) {
        this.gameMain = gameMain;
        this.background = AssetManager.loadImage("/assets/images/background/background2.jpg");

        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(16, e -> gameLoop());
    }

    public void startNewGame() {
        score = 0;
        level = 1;
        lives = 3;
        frameCounter = 0;
        state = GameState.RUNNING;

        int planeX = GameMain.WIDTH / 2 - 35;
        int planeY = GameMain.HEIGHT - 120;

        plane = new Plane(planeX, planeY);

        bullets = new ArrayList<>();
        enemies = new ArrayList<>();
        createTestEnemies();

        movingLeft = false;
        movingRight = false;
        movingUp = false;
        movingDown = false;
        shooting = false;

        lastShotTime = 0;

        timer.start();
    }

    public void stopGame() {
        timer.stop();
    }

    public void requestFocusForGame() {
        requestFocusInWindow();
    }

    private void gameLoop() {
        updateGame();
        repaint();
    }

    private void updateGame() {
        if (state != GameState.RUNNING) {
            return;
        }

        frameCounter++;

        if (plane != null) {
            plane.update(
                    movingLeft,
                    movingRight,
                    movingUp,
                    movingDown,
                    getWidth(),
                    getHeight()
            );
        }

        handleShooting();
        updateBullets();
        updateEnemies();
        checkBulletEnemyCollisions();
    }

    private void handleShooting() {
        if (!shooting || plane == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();

        if (currentTime - lastShotTime < fireCooldown) {
            return;
        }

        int bulletX = plane.getX() + plane.getWidth() / 2 - Bullet.getWidth() / 2;
        int bulletY = plane.getY() - Bullet.getHeight() / 2;

        bullets.add(new Bullet(bulletX, bulletY));

        lastShotTime = currentTime;
    }

    private void createTestEnemies() {
        int startX = 120;
        int startY = 90;
        int gap = 70;

        for (int i = 0; i < 8; i++) {
            int enemyX = startX + i * gap;
            enemies.add(new NormalEnemy(enemyX, startY));
        }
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

    private void updateEnemies() {
        if (enemies == null) {
            return;
        }

        for (Enemy enemy : enemies) {
            enemy.update();
        }
    }

    private void checkBulletEnemyCollisions() {
        if (bullets == null || enemies == null) {
            return;
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);

            for (int j = enemies.size() - 1; j >= 0; j--) {
                Enemy enemy = enemies.get(j);

                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    enemy.takeDamage(1);
                    bullets.remove(i);

                    if (enemy.isDead()) {
                        score += enemy.getScoreValue();
                        enemies.remove(j);
                    }

                    break;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackground(g);
        drawEnemies(g);
        drawBullets(g);

        if (plane != null) {
            plane.draw(g);
        }

        drawHud(g);
        drawTestText(g);
    }

    private void drawBackground(Graphics g) {
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void drawHud(Graphics g) {
        User user = gameMain.getSession().getCurrentUser();
        String username = user != null ? user.getUsername() : "Guest";

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));

        g.drawString("User: " + username, 20, 25);
        g.drawString("Score: " + score, 20, 50);
        g.drawString("Level: " + level, 20, 75);
        g.drawString("Lives: " + lives, 20, 100);
        g.drawString("Bullets: " + getBulletCount(), 20, 125);
        g.drawString("Enemies: " + getEnemyCount(), 20, 150);
    }

    private void drawTestText(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));

        g.drawString("Game Panel is running...", 260, 280);
        g.drawString("Press ESC to return to Main Menu", 220, 320);
        g.drawString("Frames: " + frameCounter, 330, 360);
    }

    private void drawBullets(Graphics g) {
        if (bullets == null) {
            return;
        }

        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }
    }

    private void drawEnemies(Graphics g) {
        if (enemies == null) {
            return;
        }

        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_ESCAPE) {
            stopGame();
            gameMain.showMainMenu();
        }

        if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            movingLeft = true;
        }

        if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            movingRight = true;
        }

        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            movingUp = true;
        }

        if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            movingDown = true;
        }

        if (keyCode == KeyEvent.VK_SPACE) {
            shooting = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            movingLeft = false;
        }

        if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            movingRight = false;
        }

        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            movingUp = false;
        }

        if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            movingDown = false;
        }

        if (keyCode == KeyEvent.VK_SPACE) {
            shooting = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    private int getBulletCount() {
        if (bullets == null) {
            return 0;
        }

        return bullets.size();
    }

    private int getEnemyCount() {
        if (enemies == null) {
            return 0;
        }

        return enemies.size();
    }
}