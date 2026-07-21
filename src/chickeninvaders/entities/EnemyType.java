package chickeninvaders.entities;

public enum EnemyType {
    NORMAL(55, 55),
    FAST(55, 55),
    ZIGZAG(55, 55);

    private final int width;
    private final int height;

    EnemyType(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}