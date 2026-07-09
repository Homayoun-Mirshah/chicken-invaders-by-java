package chickeninvaders.game;

import chickeninvaders.app.GameMain;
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

public class GamePanel extends JPanel implements KeyListener {
    private final GameMain gameMain;
    private final Timer timer;
    private final BufferedImage background;

    private GameState state;

    private int score;
    private int level;
    private int lives;
    private int frameCounter;

    private Plane plane;

    private boolean movingLeft;
    private boolean movingRight;
    private boolean movingUp;
    private boolean movingDown;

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

        movingLeft = false;
        movingRight = false;
        movingUp = false;
        movingDown = false;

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
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackground(g);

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
    }

    private void drawTestText(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));

        g.drawString("Game Panel is running...", 260, 280);
        g.drawString("Press ESC to return to Main Menu", 220, 320);
        g.drawString("Frames: " + frameCounter, 330, 360);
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
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}