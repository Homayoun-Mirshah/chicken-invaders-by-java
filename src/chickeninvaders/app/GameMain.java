package chickeninvaders.app;

import chickeninvaders.ui.LoginPanel;
import chickeninvaders.ui.MainMenu;
import chickeninvaders.ui.RegisterPanel;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

public class GameMain {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    public static final String MAIN_MENU = "MAIN_MENU";
    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";

    private final JFrame frame;
    private final JPanel cards;
    private final CardLayout cardLayout;
    private final Session session;
    private final MainMenu mainMenu;

    public GameMain() {
        frame = new JFrame("Chicken Invaders");
        session = new Session();

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        mainMenu = new MainMenu(this);

        cards.add(mainMenu, MAIN_MENU);
        cards.add(new LoginPanel(this), LOGIN);
        cards.add(new RegisterPanel(this), REGISTER);

        frame.setContentPane(cards);
        frame.setSize(WIDTH, HEIGHT);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void showWindow() {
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

    public void exitGame() {
        frame.dispose();
    }
}