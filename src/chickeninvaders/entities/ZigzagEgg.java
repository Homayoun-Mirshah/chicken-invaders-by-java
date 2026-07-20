package chickeninvaders.entities;

public class ZigzagEgg extends Egg {
    private static final double HORIZONTAL_AMPLITUDE = 20.0;
    private static final double PHASE_STEP = 0.2;

    private final double centerX;

    private double phase;

    public ZigzagEgg(double x, double y, double verticalSpeed) {
        super(x, y, 0, verticalSpeed);

        centerX = x;
        phase = 0;
    }

    @Override
    public void update() {
        y += velocityY;

        phase += PHASE_STEP;
        x = centerX + Math.sin(phase) * HORIZONTAL_AMPLITUDE;
    }
}