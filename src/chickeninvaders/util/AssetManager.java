package chickeninvaders.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class AssetManager {

    private AssetManager() {
    }

    public static BufferedImage loadImage(String path) {
        try {
            URL url = AssetManager.class.getResource(path);

            if (url == null) {
                System.out.println("Image not found: " + path);
                return null;
            }

            return ImageIO.read(url);

        } catch (IOException e) {
            System.out.println("Could not load image: " + path);
            return null;
        }
    }
}