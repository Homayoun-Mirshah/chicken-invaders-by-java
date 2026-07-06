package chickeninvaders.model;

public class User {
    private final String username;
    private final String password;
    private int highScore;

    private boolean musicOn;
    private boolean shotOn;
    private boolean crashOn;
    private boolean endOn;

    private int lastLevel;

    public User(String username, String password, int highScore,
                boolean musicOn, boolean shotOn, boolean crashOn, boolean endOn,
                int lastLevel) {

        this.username = username;
        this.password = password;
        this.highScore = highScore;

        this.musicOn = musicOn;
        this.shotOn = shotOn;
        this.crashOn = crashOn;
        this.endOn = endOn;

        this.lastLevel = lastLevel;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isMusicOn() {
        return musicOn;
    }

    public boolean isShotOn() {
        return shotOn;
    }

    public boolean isCrashOn() {
        return crashOn;
    }

    public boolean isEndOn() {
        return endOn;
    }

    public int getLastLevel() {
        return lastLevel;
    }

    public void setHighScore(int highScore) {
        this.highScore = highScore;
    }

    public void setMusicOn(boolean musicOn) {
        this.musicOn = musicOn;
    }

    public void setShotOn(boolean shotOn) {
        this.shotOn = shotOn;
    }

    public void setCrashOn(boolean crashOn) {
        this.crashOn = crashOn;
    }

    public void setEndOn(boolean endOn) {
        this.endOn = endOn;
    }

    public void setLastLevel(int lastLevel) {
        this.lastLevel = lastLevel;
    }
}