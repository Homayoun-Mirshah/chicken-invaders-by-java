package chickeninvaders.util;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

public final class FontManager {

    private FontManager() {}

    public static Font loadFont(String path, int style, int size, String fallbackName) {
        try (InputStream inputStream = FontManager.class.getResourceAsStream(path)) {

            if (inputStream == null) {
                System.out.println("Font not found: " + path);
                return new Font(fallbackName, style, size);
            }

            Font font = Font.createFont(Font.TRUETYPE_FONT, inputStream);

            GraphicsEnvironment graphicsEnvironment =
                    GraphicsEnvironment.getLocalGraphicsEnvironment();

            graphicsEnvironment.registerFont(font);

            return font.deriveFont(style, size);

        } catch (FontFormatException | IOException e) {
            System.out.println("Could not load font: " + path);
            return new Font(fallbackName, style, size);
        }
    }
}