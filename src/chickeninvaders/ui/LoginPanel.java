package chickeninvaders.ui;

import chickeninvaders.app.GameMain;
import chickeninvaders.db.UserDao;
import chickeninvaders.model.User;
import chickeninvaders.util.FontManager;
import chickeninvaders.util.UIStyle;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final GameMain gameMain;
    private final UserDao userDao;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel(GameMain gameMain) {
        this.gameMain = gameMain;
        this.userDao = new UserDao();

        setBackground(Color.BLACK);
        setLayout(new GridBagLayout());

        addComponents();
    }

    private void addComponents() {
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel titleLabel = new JLabel(" Login ");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(FontManager.loadFont(
                "/assets/fonts/Sarpanch-ExtraBold.ttf",
                Font.ITALIC,
                40,
                "Arial"
        ));

        usernameField = UIStyle.createTextField(16);
        passwordField = UIStyle.createPasswordField(16);

        JButton loginButton = createButton("Login");
        JButton registerButton = createButton("Register");
        JButton backButton = createButton("Back");

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> gameMain.showRegisterPanel());
        backButton.addActionListener(e -> gameMain.showMainMenu());

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridwidth = 6;

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

        gbc.gridwidth = 3;

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(createLabel("Username: "), gbc);

        gbc.gridx = 3;
        gbc.gridy = 1;
        add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(createLabel("Password: "), gbc);

        gbc.gridx = 3;
        gbc.gridy = 2;
        add(passwordField, gbc);

        gbc.insets = new Insets(16, 8, 8, 8);
        gbc.gridwidth = 2;

        gbc.gridx =0;
        gbc.gridy = 3;
        add(backButton, gbc);

        gbc.gridx = 2;
        gbc.gridy = 3;
        add(loginButton, gbc);

        gbc.gridx = 4;
        gbc.gridy = 3;
        add(registerButton, gbc);

    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(140, 40));
        button.setMinimumSize(new Dimension(140, 40));
        button.setFocusPainted(false);

        return button;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty()) {
            showError("Username cannot be empty.");
            return;
        }

        if (password.isEmpty()) {
            showError("Password cannot be empty.");
            return;
        }

        try {
            User user = userDao.login(username, password);

            if (user != null) {
                gameMain.getSession().login(user);

                showMessage("Welcome, " + user.getUsername() + "!");

                clearFields();
                gameMain.showMainMenu();

            } else {
                showError("Username or password is wrong.");
            }

        } catch (RuntimeException e) {
            showError("Database error. Please try again.");
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Login",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Login Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }
}