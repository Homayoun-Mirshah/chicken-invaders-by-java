package chickeninvaders.game;

public class GameClock {
    private boolean paused;

    private long pauseStartedAt;
    private long totalPausedTime;

    public long now() {
        long currentRealTime;

        if (paused) {
            currentRealTime = pauseStartedAt;
        } else {
            currentRealTime = System.currentTimeMillis();
        }

        return currentRealTime - totalPausedTime;
    }

    public void pause() {
        if (paused) {
            return;
        }

        pauseStartedAt = System.currentTimeMillis();
        paused = true;
    }

    public void resume() {
        if (!paused) {
            return;
        }

        long currentRealTime = System.currentTimeMillis();

        totalPausedTime += currentRealTime - pauseStartedAt;

        paused = false;
    }

    public void reset() {
        paused = false;
        pauseStartedAt = 0;
        totalPausedTime = 0;
    }

    public boolean isPaused() {
        return paused;
    }
}