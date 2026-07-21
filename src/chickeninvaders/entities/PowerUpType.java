package chickeninvaders.entities;

public enum PowerUpType {
    ADD_FIRE(
            "A",
            "/assets/images/powerup/add_shot.png"
    ),

    RAPID_FIRE(
            "R",
            "/assets/images/powerup/fast_shot.png"
    ),

    EXTRA_LIFE(
            "L",
            "/assets/images/powerup/heal.png"
    ),

    SHIELD(
            "S",
            "/assets/images/powerup/shield.png"
    ),

    FREEZE(
            "F",
            "/assets/images/powerup/freeze.png"
    );

    private final String shortLabel;
    private final String imagePath;

    PowerUpType(
            String shortLabel,
            String imagePath) {

        this.shortLabel = shortLabel;
        this.imagePath = imagePath;
    }

    public String getShortLabel() {
        return shortLabel;
    }

    public String getImagePath() {
        return imagePath;
    }
}