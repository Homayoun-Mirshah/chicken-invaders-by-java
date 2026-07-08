package chickeninvaders.util;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import java.awt.Font;

public final class UIStyle {

    private UIStyle() {}

    public static void apply() {
        Font buttonFont = FontManager.loadFont(
                "/assets/fonts/Sarpanch-ExtraBold.ttf",
                Font.ITALIC,
                20,
                "Arial"
        );

        Font labelFont = FontManager.loadFont(
                "/assets/fonts/Sarpanch-Regular.ttf",
                Font.ITALIC,
                20,
                "Arial"
        );

        Font fieldFont = FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                18,
                "Arial"
        );

        Font optionPaneFont = FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                13,
                "Arial"
        );

        UIManager.put("Button.font", buttonFont);
        UIManager.put("Label.font", labelFont);
        UIManager.put("TextField.font", fieldFont);
        UIManager.put("PasswordField.font", fieldFont);

        UIManager.put("OptionPane.messageFont", optionPaneFont);
        UIManager.put("OptionPane.buttonFont", optionPaneFont);
    }

    public static JTextField createTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setHorizontalAlignment(JTextField.CENTER);
        return textField;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField passwordField = new JPasswordField(columns);
        passwordField.setHorizontalAlignment(JPasswordField.CENTER);
        passwordField.setEchoChar('*');
        return passwordField;
    }
}