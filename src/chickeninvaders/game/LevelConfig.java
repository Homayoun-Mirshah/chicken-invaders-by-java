package chickeninvaders.game;

public record LevelConfig(int initialCellCounter,
                          double horizontalSpeed,
                          int dropDistance,
                          long eggDropInterval,
                          long fastShiftInterval,
                          int clearBonus,
                          boolean bossLevel) {

    public static LevelConfig forLevel(int level) {
        if (level == 1) {
            return new LevelConfig(
                    2,
                    1,
                    20,
                    3000,
                    0,
                    200,
                    false
            );
        }

        if (level == 2) {
            return new LevelConfig(
                    2,
                    1.5,
                    20,
                    2000,
                    3000,
                    200,
                    false
            );
        }

        if (level == 3) {
            return new LevelConfig(
                    3,
                    2,
                    25,
                    1500,
                    0,
                    200,
                    false
            );
        }

        if (level == 4) {
            return new LevelConfig(
                    0,
                    2,
                    0,
                    1500,
                    0,
                    0,
                    true
            );
        }

        throw new IllegalArgumentException(
                "Level is not implemented yet: " + level
        );
    }
}