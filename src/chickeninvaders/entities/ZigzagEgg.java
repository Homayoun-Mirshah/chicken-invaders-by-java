package chickeninvaders.entities;

public class ZigzagEgg extends Egg {
    private static final double ZIGZAG_AMPLITUDE = 20.0;
    private static final double PHASE_STEP = 0.2;

    private double baseX;
    private double baseY;

    private final double perpendicularX;
    private final double perpendicularY;

    private double phase;

    public ZigzagEgg(double x, double y,
                     double velocityX,
                     double velocityY) {

        super(x, y, velocityX, velocityY);

        baseX = x;
        baseY = y;
        phase = 0;

        double speed = Math.hypot(velocityX, velocityY);

        if (speed == 0) {
            perpendicularX = 0;
            perpendicularY = 0;

        } else {
            perpendicularX = -velocityY / speed;
            perpendicularY = velocityX / speed;
        }
    }

    @Override
    public void update() {

        baseX += velocityX;
        baseY += velocityY;

        phase += PHASE_STEP;

        double zigzagOffset = Math.sin(phase) * ZIGZAG_AMPLITUDE;

        x = baseX + perpendicularX * zigzagOffset;
        y = baseY + perpendicularY * zigzagOffset;
    }
}