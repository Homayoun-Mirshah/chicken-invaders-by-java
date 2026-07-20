package chickeninvaders.game;

public record LevelConfig(int initialCellCounter,
                          double horizontalSpeed,
                          int dropDistance,
                          long eggDropInterval,
                          long fastShiftInterval,
                          int clearBonus) {

    public static LevelConfig forLevel(int level) {
        if (level == 1) {
            return new LevelConfig(
                    2,
                    0.5,
                    20,
                    3000,
                    0,
                    200
            );
        }

        if (level == 2) {
            return new LevelConfig(
                    2,
                    0.75,
                    20,
                    2000,
                    3000,
                    200
            );
        }

        if (level == 3) {
            return new LevelConfig(
                    3,
                    1,
                    25,
                    1500,
                    0,
                    200
            );
        }

        throw new IllegalArgumentException(
                "Level is not implemented yet: " + level
        );
    }
}