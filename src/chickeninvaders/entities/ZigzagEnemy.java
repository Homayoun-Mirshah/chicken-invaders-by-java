package chickeninvaders.entities;

import chickeninvaders.util.AssetManager;

import java.awt.image.BufferedImage;

public class ZigzagEnemy extends Enemy {
    private static final int WIDTH = 55;
    private static final int HEIGHT = 55;

    private static final int SCORE_VALUE = 20;
    private static final int CELL_ENTRY_SPEED = 4;

    private static final double ZIGZAG_CYCLES = 3.0;
    private static final double MAX_ZIGZAG_AMPLITUDE = 45.0;

    private static final BufferedImage IMAGE =
            AssetManager.loadImage(
                    "/assets/images/chicken/zigzag_chicken.png"
            );

    private int movementStartX;
    private int movementStartY;

    private double movementProgress;
    private double progressStep;

    public ZigzagEnemy(int x, int y, int hp,
                       Cell cell) {

        super(
                x,
                y,
                WIDTH,
                HEIGHT,
                hp,
                SCORE_VALUE,
                IMAGE,
                cell,
                CELL_ENTRY_SPEED
        );

        resetZigzagPath();
    }

    @Override
    protected void updateCellMovement() {
        movementProgress =
                Math.min(1.0, movementProgress + progressStep);

        int targetX = cell.getX();
        int targetY = cell.getY();

        double pathX = targetX - movementStartX;
        double pathY = targetY - movementStartY;
        double pathLength = Math.hypot(pathX, pathY);

        double baseX =
                movementStartX + pathX * movementProgress;

        double baseY =
                movementStartY + pathY * movementProgress;

        double zigzagAmplitude =
                Math.min(MAX_ZIGZAG_AMPLITUDE, pathLength * 0.25);

        double wave =
                Math.sin(2.0 * Math.PI * ZIGZAG_CYCLES * movementProgress);

        double fade =
                Math.sin(Math.PI * movementProgress);

        double zigzagOffset = zigzagAmplitude * wave * fade;

        double perpendicularX = 0;
        double perpendicularY = 0;

        if (pathLength > 0) {
            perpendicularX = -pathY / pathLength;
            perpendicularY = pathX / pathLength;
        }

        x = (int) Math.round(baseX + perpendicularX * zigzagOffset);
        y = (int) Math.round(baseY + perpendicularY * zigzagOffset);

        if (movementProgress >= 1.0) {
            x = targetX;
            y = targetY;
        }
    }

    @Override
    public void moveToCell(Cell newCell, int moveSpeed) {
        super.moveToCell(newCell, moveSpeed);
        resetZigzagPath();
    }

    private void resetZigzagPath() {
        movementStartX = x;
        movementStartY = y;

        movementProgress = 0;

        double distance = Math.hypot(
                cell.getX() - x,
                cell.getY() - y
        );

        int estimatedFrames =
                Math.max(1, (int) Math.ceil(distance / getCellMoveSpeed()));

        progressStep = 1.0 / estimatedFrames;
    }
}