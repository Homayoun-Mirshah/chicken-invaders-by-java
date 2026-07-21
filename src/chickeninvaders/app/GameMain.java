package chickeninvaders.app;

import chickeninvaders.game.GamePanel;
import chickeninvaders.ui.LoginPanel;
import chickeninvaders.ui.MainMenu;
import chickeninvaders.ui.RegisterPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameMain {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    public static final String MAIN_MENU = "MAIN_MENU";
    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String GAME = "GAME";

    private final JFrame frame;
    private final JPanel cards;
    private final CardLayout cardLayout;
    private final Session session;
    private final MainMenu mainMenu;
    private final GamePanel gamePanel;


    public GameMain() {
        frame = new JFrame("Chicken Invaders");
        session = new Session();

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        mainMenu = new MainMenu(this);
        gamePanel = new GamePanel(this);

        cards.add(mainMenu, MAIN_MENU);
        cards.add(new LoginPanel(this), LOGIN);
        cards.add(new RegisterPanel(this), REGISTER);
        cards.add(gamePanel, GAME);

        frame.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        frame.setContentPane(cards);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                if (gamePanel.isShowing()) {
                    SwingUtilities.invokeLater(gamePanel::requestFocusForGame);
                }
            }
        });
    }

    public void showWindow() {
        showMainMenu();
        frame.setVisible(true);
    }

    public Session getSession() {
        return session;
    }

    public void showMainMenu() {
        mainMenu.refreshUserStatus();
        cardLayout.show(cards, MAIN_MENU);
    }

    public void showLoginPanel() {
        cardLayout.show(cards, LOGIN);
    }

    public void showRegisterPanel() {
        cardLayout.show(cards, REGISTER);
    }

    public void showGamePanel() {
        cardLayout.show(cards, GAME);

        cards.revalidate();
        cards.repaint();

        SwingUtilities.invokeLater(() -> {
            gamePanel.startNewGame();
            gamePanel.requestFocusForGame();
        });
    }

    public void exitGame() {
        frame.dispose();
    }
}