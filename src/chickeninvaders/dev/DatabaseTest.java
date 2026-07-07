package chickeninvaders.dev;

import chickeninvaders.db.DatabaseManager;
import chickeninvaders.db.GameDao;
import chickeninvaders.db.UserDao;
import chickeninvaders.model.HighScoreRow;
import chickeninvaders.model.User;

import java.util.List;

public class DatabaseTest {
    public static void main(String[] args) {
        DatabaseManager.init();

        UserDao userDao = new UserDao();
        GameDao gameDao = new GameDao();

        String username = "test_user";
        String password = "1234";

        boolean registered = userDao.register(username, password);

        if (registered) {
            System.out.println("User registered successfully.");
        } else {
            System.out.println("Username already exists.");
        }

        User loggedInUser = userDao.login(username, password);

        if (loggedInUser != null) {
            System.out.println("Login successful.");
            System.out.println("Username: " + loggedInUser.getUsername());
            System.out.println("High Score before game: " + loggedInUser.getHighScore());
        } else {
            System.out.println("Login failed.");
            return;
        }

        int finalScore = 850;
        int lastLevel = 3;

        gameDao.saveGameRecord(
                username,
                finalScore,
                lastLevel,
                true,
                true,
                true,
                true
        );

        userDao.updateHighScore(username, finalScore);
        userDao.updateLastLevel(username, lastLevel);
        userDao.updateSoundSettings(username,
                false,
                true,
                false,
                true);

        User updatedUser = userDao.login(username, password);

        System.out.println("High Score after game: " + updatedUser.getHighScore());
        System.out.println("Last Level after game: " + updatedUser.getLastLevel());

        System.out.println("Music On after update: " + updatedUser.isMusicOn());
        System.out.println("Shot On after update: " + updatedUser.isShotOn());
        System.out.println("Crash On after update: " + updatedUser.isCrashOn());
        System.out.println("End On after update: " + updatedUser.isEndOn());

        System.out.println("---- High Scores ----");

        List<HighScoreRow> highScores = gameDao.getHighScores();

        for (HighScoreRow row : highScores) {
            System.out.println(
                    row.username()
                            + " | score: " + row.score()
                            + " | level: " + row.lastLevel()
                            + " | date: " + row.playedAt()
            );
        }
    }
}