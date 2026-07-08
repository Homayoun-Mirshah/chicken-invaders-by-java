package chickeninvaders.ui;

import chickeninvaders.app.GameMain;
import chickeninvaders.util.AssetManager;
import chickeninvaders.util.FontManager;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class MainMenu extends JPanel {
    private final GameMain gameMain;
    private final BufferedImage background;

    private JLabel userStatusLabel;
    private JButton logoutButton;

    public MainMenu(GameMain gameMain) {
        this.gameMain = gameMain;
        this.background = AssetManager.loadImage("/assets/images/background/background.jpg");

        setLayout(new BorderLayout());

        add(createTitle(), BorderLayout.NORTH);
        add(createButtonPanel(), BorderLayout.CENTER);
        add(createUserPanel(), BorderLayout.SOUTH);

        refreshUserStatus();
    }

    private JLabel createTitle() {
        JLabel title = new JLabel("<html><div style='text-align:center;'>"
                + "CHICKEN<br>"
                + "INVADERS<br>"
                + "</div></html>", SwingConstants.CENTER);
        title.setFont(FontManager.loadFont
                ("/assets/fonts/GalacticModule-0voLR.ttf",
                Font.ITALIC,
                54,
                "Arial"));
        title.setForeground(Color.WHITE);
        title.setPreferredSize(new Dimension(GameMain.WIDTH, 200));
        return title;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton newGameButton = createMenuButton("New Game");
        JButton highScoresButton = createMenuButton("High Scores");
        JButton settingsButton = createMenuButton("Settings");
        JButton howToPlayButton = createMenuButton("How to Play");
        JButton exitButton = createMenuButton("Exit");

        newGameButton.addActionListener(e -> handleNewGame());
        highScoresButton.addActionListener(e -> showComingSoon("High Scores"));
        settingsButton.addActionListener(e -> showComingSoon("Settings"));
        howToPlayButton.addActionListener(e -> showComingSoon("How to Play"));
        exitButton.addActionListener(e -> gameMain.exitGame());

        panel.add(newGameButton);
        panel.add(Box.createVerticalStrut(12));
        panel.add(highScoresButton);
        panel.add(Box.createVerticalStrut(12));
        panel.add(settingsButton);
        panel.add(Box.createVerticalStrut(12));
        panel.add(howToPlayButton);
        panel.add(Box.createVerticalStrut(12));
        panel.add(exitButton);

        return panel;
    }

    private JPanel createUserPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);

        userStatusLabel = new JLabel("Not logged in");
        userStatusLabel.setForeground(Color.WHITE);

        logoutButton = createMenuButton("Logout");
        logoutButton.setPreferredSize(new Dimension(160, 36));
        logoutButton.setVisible(false);
        logoutButton.addActionListener(e -> handleLogout());

        panel.add(userStatusLabel);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(logoutButton);

        return panel;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);

        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(260, 42));
        button.setFont(FontManager.loadFont(
                "/assets/fonts/Siegra.ttf",
                Font.PLAIN,
                18,
                "Arial"));
        button.setFocusPainted(false);

        return button;
    }

    private void showComingSoon(String sectionName) {
        JOptionPane.showMessageDialog(
                this,
                sectionName + " will be added in the next steps.",
                "Coming Soon",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void handleNewGame() {
        if (gameMain.getSession().isLoggedIn()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Game screen will be added in the next steps.",
                    "Coming Soon",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            gameMain.showLoginPanel();
        }
    }

    private void handleLogout() {
        gameMain.getSession().logout();
        refreshUserStatus();

        JOptionPane.showMessageDialog(
                this,
                "You logged out successfully.",
                "Logout",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void refreshUserStatus() {
        if (gameMain.getSession().isLoggedIn()) {
            String username = gameMain.getSession().getCurrentUser().getUsername();

            userStatusLabel.setText("Logged in as: " + username);
            logoutButton.setVisible(true);
        } else {
            userStatusLabel.setText("Not logged in");
            logoutButton.setVisible(false);
        }

        revalidate();
        repaint();
    }
}