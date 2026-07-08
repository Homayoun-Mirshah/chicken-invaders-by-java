package chickeninvaders;

import chickeninvaders.app.GameMain;
import chickeninvaders.db.DatabaseManager;
import chickeninvaders.util.UIStyle;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.init();

        SwingUtilities.invokeLater(() -> {
            UIStyle.apply();

            GameMain gameMain = new GameMain();
            gameMain.showWindow();
        });
    }
}