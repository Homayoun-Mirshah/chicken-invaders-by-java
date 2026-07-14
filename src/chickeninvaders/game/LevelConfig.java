package chickeninvaders.game;

public class LevelConfig {
    private final int initialCellCounter;
    private final double horizontalSpeed;
    private final int dropDistance;

    public LevelConfig(int initialCellCounter,
                       double horizontalSpeed,
                       int dropDistance) {

        this.initialCellCounter = initialCellCounter;
        this.horizontalSpeed = horizontalSpeed;
        this.dropDistance = dropDistance;
    }

    public int getInitialCellCounter() {
        return initialCellCounter;
    }

    public double getHorizontalSpeed() {
        return horizontalSpeed;
    }

    public int getDropDistance() {
        return dropDistance;
    }

    public static LevelConfig forLevel(int level) {
        if (level == 1) {
            return new LevelConfig(2, 1.0, 20);
        }

        if (level == 2) {
            return new LevelConfig(2, 1.5, 20);
        }

        throw new IllegalArgumentException(
                "Level is not implemented yet: " + level
        );
    }
}