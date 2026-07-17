package chickeninvaders.game;

import java.awt.event.KeyEvent;

public class InputState {
    private boolean movingLeft;
    private boolean movingRight;
    private boolean movingUp;
    private boolean movingDown;
    private boolean shooting;

    public void pressKey(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT
                || keyCode == KeyEvent.VK_A) {
            movingLeft = true;
        }

        if (keyCode == KeyEvent.VK_RIGHT
                || keyCode == KeyEvent.VK_D) {
            movingRight = true;
        }

        if (keyCode == KeyEvent.VK_UP
                || keyCode == KeyEvent.VK_W) {
            movingUp = true;
        }

        if (keyCode == KeyEvent.VK_DOWN
                || keyCode == KeyEvent.VK_S) {
            movingDown = true;
        }

        if (keyCode == KeyEvent.VK_SPACE) {
            shooting = true;
        }
    }

    public void releaseKey(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT
                || keyCode == KeyEvent.VK_A) {
            movingLeft = false;
        }

        if (keyCode == KeyEvent.VK_RIGHT
                || keyCode == KeyEvent.VK_D) {
            movingRight = false;
        }

        if (keyCode == KeyEvent.VK_UP
                || keyCode == KeyEvent.VK_W) {
            movingUp = false;
        }

        if (keyCode == KeyEvent.VK_DOWN
                || keyCode == KeyEvent.VK_S) {
            movingDown = false;
        }

        if (keyCode == KeyEvent.VK_SPACE) {
            shooting = false;
        }
    }

    public void clearMovement() {
        movingLeft = false;
        movingRight = false;
        movingUp = false;
        movingDown = false;
    }

    public void clear() {
        clearMovement();
        shooting = false;
    }

    public boolean isMovingLeft() {
        return movingLeft;
    }

    public boolean isMovingRight() {
        return movingRight;
    }

    public boolean isMovingUp() {
        return movingUp;
    }

    public boolean isMovingDown() {
        return movingDown;
    }

    public boolean isShooting() {
        return shooting;
    }

    public void setShooting(boolean shooting) {
        this.shooting = shooting;
    }
}