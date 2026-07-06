package chickeninvaders.dev;

import chickeninvaders.db.DatabaseManager;
import chickeninvaders.db.UserDao;
import chickeninvaders.model.User;

public class DatabaseTest {
    public static void main(String[] args) {
        DatabaseManager.init();

        UserDao userDao = new UserDao();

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
            System.out.println("High Score: " + loggedInUser.getHighScore());
            System.out.println("Last Level: " + loggedInUser.getLastLevel());
            System.out.println("Music On: " + loggedInUser.isMusicOn());
        } else {
            System.out.println("Login failed.");
        }
    }
}