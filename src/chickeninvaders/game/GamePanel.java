package chickeninvaders.game;

import chickeninvaders.app.GameMain;
import chickeninvaders.entities.Bullet;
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
    private final int fireCooldown = 200;

    private GameState state;

    private int score;
    private int level;
    private int lives;
    private int frameCounter;

    private long lastShotTime;

    private Plane plane;
    private List<Bullet> bullets;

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

    private void updateBullets() {
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update();

            if (bullet.isOutOfScreen()) {
                bullets.remove(i);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackground(g);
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
}