package chickeninvaders.ui;

import chickeninvaders.app.GameMain;
import chickeninvaders.db.UserDao;
import chickeninvaders.util.FontManager;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class RegisterPanel extends JPanel {
    private final GameMain gameMain;
    private final UserDao userDao;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterPanel(GameMain gameMain) {
        this.gameMain = gameMain;
        this.userDao = new UserDao();

        setBackground(Color.BLACK);
        setLayout(new GridBagLayout());

        addComponents();
    }

    private void addComponents() {
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(FontManager.loadFont(
                "/assets/fonts/Siegra.ttf",
                Font.PLAIN,
                40,
                "Arial"
        ));
        usernameField = new JTextField(16);
        passwordField = new JPasswordField(16);
        confirmPasswordField = new JPasswordField(16);

        usernameField.setFont(FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                18,
                "Arial"
        ));
        passwordField.setFont(FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                18,
                "Arial"
        ));
        confirmPasswordField.setFont(FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                18,
                "Arial"
        ));

        usernameField.setHorizontalAlignment(JTextField.CENTER);
        passwordField.setHorizontalAlignment(JPasswordField.CENTER);
        confirmPasswordField.setHorizontalAlignment(JPasswordField.CENTER);

        passwordField.setEchoChar('*');
        confirmPasswordField.setEchoChar('*');

        JButton registerButton = new JButton("Register");
        JButton backButton = new JButton("Back");

        registerButton.setFont(FontManager.loadFont(
                "/assets/fonts/Siegra.ttf",
                Font.PLAIN,
                20,
                "Arial"
        ));
        backButton.setFont(FontManager.loadFont(
                "/assets/fonts/Siegra.ttf",
                Font.PLAIN,
                20,
                "Arial"
        ));

        registerButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> gameMain.showMainMenu());

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(createLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(createLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        add(createLabel("Confirm Password:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        add(confirmPasswordField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        add(registerButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        add(backButton, gbc);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(FontManager.loadFont(
                "/assets/fonts/Siegra.ttf",
                Font.PLAIN,
                20,
                "Arial"
        ));
        return label;
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        if (username.isEmpty()) {
            showError("Username cannot be empty.");
            return;
        }

        if (password.isEmpty()) {
            showError("Password cannot be empty.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        try {
            boolean registered = userDao.register(username, password);

            if (registered) {
                UIManager.put("OptionPane.messageFont", FontManager.loadFont(
                        "/assets/fonts/Sarpanch-Bold.ttf",
                        Font.PLAIN,
                        13,
                        "Arial"));
                UIManager.put("OptionPane.buttonFont", FontManager.loadFont(
                        "/assets/fonts/Sarpanch-Bold.ttf",
                        Font.PLAIN,
                        13,
                        "Arial"));

                JOptionPane.showMessageDialog(
                        this,
                        "Registration successful. You can login in the next step.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearFields();
                gameMain.showMainMenu();

            } else {
                showError("This username already exists.");
            }

        } catch (RuntimeException e) {
            showError("Database error. Please try again.");
        }
    }

    private void showError(String message) {
        UIManager.put("OptionPane.messageFont", FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                13,
                "Arial"));
        UIManager.put("OptionPane.buttonFont", FontManager.loadFont(
                "/assets/fonts/Sarpanch-Bold.ttf",
                Font.PLAIN,
                13,
                "Arial"));

        JOptionPane.showMessageDialog(
                this,
                message,
                "Registration Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}