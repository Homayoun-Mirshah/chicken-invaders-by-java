package chickeninvaders.ui;

import chickeninvaders.app.GameMain;
import chickeninvaders.db.UserDao;
import chickeninvaders.util.FontManager;
import chickeninvaders.util.UIStyle;

import javax.swing.*;
import java.awt.*;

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
                "/assets/fonts/Sarpanch-ExtraBold.ttf",
                Font.ITALIC,
                40,
                "Arial"
        ));

        usernameField = UIStyle.createTextField(16);
        passwordField = UIStyle.createPasswordField(16);
        confirmPasswordField = UIStyle.createPasswordField(16);

        JButton registerButton = createButton("Register");
        JButton backButton = createButton("Back");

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
        add(createLabel("Username: "), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(createLabel("Password: "), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        add(createLabel("Confirm Password: "), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        add(confirmPasswordField, gbc);

        gbc.insets = new Insets(16, 8, 8, 8);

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
        return label;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(180, 40));
        button.setMinimumSize(new Dimension(180, 40));
        button.setFocusPainted(false);

        return button;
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
                JOptionPane.showMessageDialog(
                        this,
                        "Registration successful. Now you can login.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearFields();
                gameMain.showLoginPanel();

            } else {
                showError("This username already exists.");
            }

        } catch (RuntimeException e) {
            showError("Database error. Please try again.");
        }
    }

    private void showError(String message) {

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