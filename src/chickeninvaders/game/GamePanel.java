package chickeninvaders.game;

import chickeninvaders.app.GameMain;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class GamePanel extends JPanel implements KeyListener {

    private static final int FRAME_DELAY = 16;

    private final GameMain gameMain;
    private final GameEngine gameEngine;
    private final Timer timer;

    public GamePanel(GameMain gameMain) {
        this.gameMain = gameMain;

        gameEngine = new GameEngine();

        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(FRAME_DELAY, e -> gameLoop());
    }

    private void gameLoop() {
        gameEngine.update(getWidth(), getHeight());
        repaint();

        if (gameEngine.isGameFinished()) {
            timer.stop();
        }
    }

    public void startNewGame() {
        gameEngine.startNewGame(getWidth(), getHeight());
        timer.start();
    }

    public void stopGame() {
        timer.stop();
        gameEngine.stop();
    }

    public void requestFocusForGame() {
        requestFocusInWindow();
    }

    private void togglePause() {
        if (gameEngine.isPaused()) {
            boolean CountdownStarted =
                    gameEngine.startResumeCountdown();

            if (CountdownStarted) {
                timer.start();
                repaint();
            }

            return;
        }

        boolean paused = gameEngine.pauseGame();

        if (paused) {
            timer.stop();
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        gameEngine.draw(
                g,
                getWidth(),
                getHeight(),
                getCurrentUsername()
        );
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_P) {
            togglePause();
            return;
        }

        if (keyCode == KeyEvent.VK_ESCAPE) {
            stopGame();
            gameMain.showMainMenu();
            return;
        }

        gameEngine.pressKey(keyCode);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        gameEngine.releaseKey(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    private String getCurrentUsername() {
        if (gameMain.getSession().getCurrentUser() == null) {
            return "Guest";
        }

        return gameMain
                .getSession()
                .getCurrentUser()
                .getUsername();
    }
}