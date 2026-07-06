package chickeninvaders;

import chickeninvaders.app.GameMain;
import chickeninvaders.db.DatabaseManager;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.init();

        SwingUtilities.invokeLater(() -> {
            GameMain gameMain = new GameMain();
            gameMain.showWindow();
        });
    }
}