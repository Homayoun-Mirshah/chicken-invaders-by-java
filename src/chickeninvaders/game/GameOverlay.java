package chickeninvaders.game;

import chickeninvaders.util.FontManager;

import java.awt.*;

public class GameOverlay {
    private static final long LEVEL_INTRO_DURATION = 2500;
    private static final long LEVEL_INTRO_FADE_DURATION = 700;
    private static final long RESUME_COUNTDOWN_DURATION = 3000;
    private static final String BOLD_FONT_PATH =
            "/assets/fonts/Sarpanch-Bold.ttf";
    private static final String REGULAR_FONT_PATH =
            "/assets/fonts/Sarpanch-Regular.ttf";

    private final GameClock clock;

    private final Font hudFont;
    private final Font largeFont;
    private final Font mediumFont;
    private final Font pauseFont;
    private final Font countdownFont;

    private long levelIntroStartTime;
    private long resumeCountdownStartTime;

    public GameOverlay(GameClock clock) {
        this.clock = clock;

        Font baseBoldFont = FontManager.loadFont(
                BOLD_FONT_PATH,
                Font.ITALIC,
                12,
                "Arial"
        );

        Font baseRegularFont = FontManager.loadFont(
                REGULAR_FONT_PATH,
                Font.ITALIC,
                12,
                "Arial"
        );

        hudFont = baseRegularFont.deriveFont(Font.ITALIC, 16);
        largeFont = baseBoldFont.deriveFont(Font.ITALIC, 42);
        mediumFont = baseBoldFont.deriveFont(Font.ITALIC, 20);
        pauseFont = baseBoldFont.deriveFont(Font.ITALIC, 44);
        countdownFont = baseBoldFont.deriveFont(Font.ITALIC, 90);
    }

    public void startLevelIntro() {
        levelIntroStartTime = clock.now();
    }

    public boolean isLevelIntroFinished() {
        long elapsedTime = clock.now() - levelIntroStartTime;

        return elapsedTime >= LEVEL_INTRO_DURATION;
    }

    public void startResumeCountdown() {
        resumeCountdownStartTime = System.currentTimeMillis();
    }

    public boolean isResumeCountdownFinished() {
        long elapsedTime = System.currentTimeMillis() - resumeCountdownStartTime;

        return elapsedTime >= RESUME_COUNTDOWN_DURATION;
    }

    public void drawHud(Graphics g,
                        String username,
                        int score,
                        int level,
                        int lives,
                        int bulletCount,
                        int enemyCount,
                        int cellCount) {

        Font oldFont = g.getFont();

        g.setColor(Color.WHITE);
        g.setFont(hudFont);

        g.drawString("User: " + username, 20, 25);
        g.drawString("Score: " + score, 20, 50);
        g.drawString("Level: " + level, 20, 75);
        g.drawString("Lives: " + lives, 20, 100);
        g.drawString("Bullets: " + bulletCount, 20, 125);
        g.drawString("Enemies: " + enemyCount, 20, 150);
        g.drawString("Cells: " + cellCount, 20, 175);

        g.setFont(oldFont);
    }

    public void drawStateOverlay(Graphics g,
                                 GameState state,
                                 int panelWidth,
                                 int panelHeight,
                                 int level) {

        if (state == GameState.LEVEL_INTRO) {
            drawLevelIntro(g, panelWidth, panelHeight, level);
            return;
        }

        if (state == GameState.LEVEL_COMPLETE) {
            drawBossDefeated(g, panelWidth, panelHeight);
            return;
        }

        if (state == GameState.GAME_OVER) {
            drawGameOver(g, panelWidth, panelHeight);
            return;
        }

        if (state == GameState.PAUSED) {
            drawPauseScreen(g, panelWidth, panelHeight);
            return;
        }

        if (state == GameState.RESUME_COUNTDOWN) {
            drawResumeCountdown(g, panelWidth, panelHeight);
        }
    }

    private void drawLevelIntro(Graphics g,
                                int panelWidth,
                                int panelHeight,
                                int level) {

        long elapsedTime = clock.now() - levelIntroStartTime;

        float alpha = 1.0f;

        long fadeStartTime =
                LEVEL_INTRO_DURATION - LEVEL_INTRO_FADE_DURATION;

        if (elapsedTime > fadeStartTime) {
            alpha -= (float) (elapsedTime - fadeStartTime) / LEVEL_INTRO_FADE_DURATION;
        }

        alpha = Math.clamp(alpha, 0.0f, 1.0f);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setComposite(
                AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha)
        );

        int boxWidth = 360;
        int boxHeight = 140;

        int boxX = (panelWidth - boxWidth) / 2;
        int boxY = (panelHeight - boxHeight) / 2;

        g2.setColor(
                new Color(0, 0, 0, 190)
        );

        g2.fillRoundRect(
                boxX,
                boxY,
                boxWidth,
                boxHeight,
                30,
                30
        );

        String levelText = "LEVEL " + level;
        String readyText = "GET READY!";

        g2.setColor(Color.WHITE);
        g2.setFont(largeFont);

        drawCenteredString(
                g2,
                levelText,
                panelWidth,
                boxY + 60
        );

        g2.setFont(mediumFont);

        drawCenteredString(
                g2,
                readyText,
                panelWidth,
                boxY + 105
        );

        g2.dispose();
    }

    private void drawGameOver(Graphics g,
                              int panelWidth,
                              int panelHeight) {

        g.setColor(
                new Color(0, 0, 0, 190)
        );

        g.fillRect(
                0,
                0,
                panelWidth,
                panelHeight
        );

        String title = "GAME OVER";
        String message = "Press ESC to return to the Main Menu";

        Font oldFont = g.getFont();

        g.setColor(Color.RED);
        g.setFont(largeFont);

        drawCenteredString(
                g,
                title,
                panelWidth,
                panelHeight / 2
        );

        g.setColor(Color.WHITE);
        g.setFont(mediumFont);

        drawCenteredString(
                g,
                message,
                panelWidth,
                panelHeight / 2 + 45
        );

        g.setFont(oldFont);
    }

    private void drawPauseScreen(Graphics g,
                                 int panelWidth,
                                 int panelHeight) {

        g.setColor(
                new Color(0, 0, 0, 170)
        );

        g.fillRect(0, 0, panelWidth, panelHeight);

        String title = "PAUSED";
        String message = "Press P to continue";

        Font oldFont = g.getFont();

        g.setColor(Color.WHITE);
        g.setFont(pauseFont);

        drawCenteredString(
                g,
                title,
                panelWidth,
                panelHeight / 2
        );

        g.setFont(mediumFont);

        drawCenteredString(
                g,
                message,
                panelWidth,
                panelHeight / 2 + 45
        );

        g.setFont(oldFont);
    }

    private void drawResumeCountdown(Graphics g,
                                     int panelWidth,
                                     int panelHeight) {

        long elapsedTime =
                System.currentTimeMillis() - resumeCountdownStartTime;

        int countdownNumber;

        if (elapsedTime < 1000) {
            countdownNumber = 3;
        } else if (elapsedTime < 2000) {
            countdownNumber = 2;
        } else {
            countdownNumber = 1;
        }

        g.setColor(
                new Color(0, 0, 0, 140)
        );

        g.fillRect(0, 0, panelWidth, panelHeight);

        Font oldFont = g.getFont();

        g.setColor(Color.WHITE);
        g.setFont(countdownFont);

        String numberText = String.valueOf(countdownNumber);

        int numberY = panelHeight / 2 + g.getFontMetrics().getAscent() / 3;

        drawCenteredString(
                g,
                numberText,
                panelWidth,
                numberY
        );

        g.setFont(oldFont);
    }

    public void drawBossHealthBar(Graphics g,
                                  int panelWidth,
                                  int currentHp,
                                  int maxHp) {

        if (maxHp <= 0) {
            return;
        }

        double healthRatio = (double) currentHp / maxHp;

        healthRatio = Math.clamp(healthRatio, 0, 1);

        int barWidth = 360;
        int barHeight = 24;

        int barX = (panelWidth - barWidth) / 2;
        int barY = barHeight - 5;

        int filledWidth =
                (int) Math.round(barWidth * healthRatio);

        int red = (int) Math.round(255 * (1 - healthRatio));

        int green = (int) Math.round(255 * healthRatio);

        Font oldFont = g.getFont();

        g.setFont(hudFont);
        g.setColor(Color.WHITE);

        g.drawString("BOSS  " + currentHp + " / " + maxHp, barX, barY);
        g.setColor(new Color(40, 40, 40));

        g.fillRoundRect(
                barX,
                barHeight,
                barWidth,
                barHeight,
                12,
                12
        );

        g.setColor(new Color(red, green, 40));

        g.fillRoundRect(
                barX,
                barHeight,
                filledWidth,
                barHeight,
                12,
                12
        );

        g.setColor(Color.WHITE);

        g.drawRoundRect(
                barX,
                barHeight,
                barWidth,
                barHeight,
                12,
                12
        );

        g.setFont(oldFont);
    }

    private void drawBossDefeated(Graphics g,
                                  int panelWidth,
                                  int panelHeight) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int bandHeight = 220;
        int bandY = (panelHeight - bandHeight) / 2;

        float[] gradientPositions = {
                0.0f,
                0.18f,
                0.50f,
                0.82f,
                1.0f
        };

        Color[] gradientColors = {
                new Color(5, 5, 8, 0),
                new Color(5, 5, 8, 190),
                new Color(3, 3, 6, 245),
                new Color(5, 5, 8, 190),
                new Color(5, 5, 8, 0)
        };

        LinearGradientPaint bandPaint =
                new LinearGradientPaint(
                        0,
                        bandY,
                        0,
                        bandY + bandHeight,
                        gradientPositions,
                        gradientColors
                );

        g2.setPaint(bandPaint);

        g2.fillRect(0, bandY, panelWidth, bandHeight);

        g2.setColor(new Color(150, 112, 58, 115));
        g2.fillRect(0, bandY + 28, panelWidth, 1);
        g2.fillRect(0, bandY + bandHeight - 29, panelWidth, 1);

        Font oldFont = g2.getFont();

        Font bossTitleFont =
                largeFont.deriveFont(Font.PLAIN, 44f);

        Font defeatedFont =
                largeFont.deriveFont(Font.PLAIN, 52f);

        g2.setFont(bossTitleFont);

        drawCenteredShadowedString(
                g2,
                "THE FEATHERED TYRANT",
                panelWidth,
                bandY + 85,
                new Color(190, 190, 190),
                new Color(0, 0, 0, 220)
        );

        g2.setFont(defeatedFont);

        drawCenteredShadowedString(
                g2,
                "VANQUISHED",
                panelWidth,
                bandY + 143,
                new Color(181, 137, 72),
                new Color(0, 0, 0, 230)
        );

        g2.setFont(mediumFont);

        drawCenteredShadowedString(
                g2,
                "The galaxy draws breath once more.",
                panelWidth,
                bandY + 184,
                new Color(175, 175, 175),
                new Color(0, 0, 0, 210)
        );

        g2.setFont(oldFont);
        g2.dispose();
    }

    private void drawCenteredString(Graphics g,
                                    String text,
                                    int panelWidth,
                                    int y) {

        FontMetrics metrics = g.getFontMetrics();

        int x = (panelWidth - metrics.stringWidth(text)) / 2;

        g.drawString(text, x, y);
    }

    private void drawCenteredShadowedString(Graphics g,
                                            String text,
                                            int panelWidth,
                                            int y,
                                            Color textColor,
                                            Color shadowColor) {

        FontMetrics metrics = g.getFontMetrics();

        int x = (panelWidth - metrics.stringWidth(text)) / 2;

        g.setColor(shadowColor);
        g.drawString(text, x + 3, y + 3);

        g.setColor(textColor);
        g.drawString(text, x, y);
    }

    public void drawPowerUpStatus(Graphics g,
                                  int panelWidth,
                                  int fireLevel,
                                  long rapidFireRemaining,
                                  long shieldRemaining,
                                  long freezeRemaining) {

        Font oldFont = g.getFont();

        g.setFont(hudFont);
        g.setColor(Color.WHITE);

        int x = panelWidth - 190;
        int y = 25;

        g.drawString("Fire: x" + fireLevel, x, y);

        if (rapidFireRemaining > 0) {
            y += 25;
            g.drawString("Rapid: " + formatSeconds(rapidFireRemaining) + "s", x, y);
        }

        if (shieldRemaining > 0) {
            y += 25;
            g.drawString("Shield: " + formatSeconds(shieldRemaining) + "s", x, y);
        }

        if (freezeRemaining > 0) {
            y += 25;
            g.drawString("Freeze: " + formatSeconds(freezeRemaining) + "s", x, y);
        }

        g.setFont(oldFont);
    }

    private String formatSeconds(long milliseconds) {
        double seconds = milliseconds / 1000.0;

        return String.format("%.1f", seconds);
    }
}