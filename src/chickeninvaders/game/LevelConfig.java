package chickeninvaders.game;

public class LevelConfig {
    private final int initialCellCounter;
    private final double horizontalSpeed;
    private final int dropDistance;
    private final long eggDropInterval;
    private final int clearBonus;

    public LevelConfig(int initialCellCounter,
                       double horizontalSpeed,
                       int dropDistance,
                       long eggDropInterval,
                       int clearBonus) {

        this.initialCellCounter = initialCellCounter;
        this.horizontalSpeed = horizontalSpeed;
        this.dropDistance = dropDistance;
        this.eggDropInterval = eggDropInterval;
        this.clearBonus = clearBonus;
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

    public long getEggDropInterval() {
        return eggDropInterval;
    }

    public static LevelConfig forLevel(int level) {
        if (level == 1) {
            return new LevelConfig(
                    2,
                    1.0,
                    20,
                    3000,
                    200
            );
        }

        if (level == 2) {
            return new LevelConfig(
                    2,
                    1.5,
                    20,
                    2000,
                    200
            );
        }

        throw new IllegalArgumentException(
                "Level is not implemented yet: " + level
        );
    }

    public int getClearBonus() {
        return clearBonus;
    }
}