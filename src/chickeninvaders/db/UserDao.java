package chickeninvaders.db;

import chickeninvaders.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {

    public boolean isUsernameTaken(String username) {
        String sql = "SELECT username FROM users WHERE username = ?";

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check username.", e);
        }
    }

    public boolean register(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        username = username.trim();
        password = password.trim();

        if (isUsernameTaken(username)) {
            return false;
        }

        String sql = """
            INSERT INTO users (username, password)
            VALUES (?, ?)
            """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);
            statement.setString(2, password);

            statement.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to register user.", e);
        }
    }

    public User login(String username, String password) {
        String sql = """
                SELECT *
                FROM users
                WHERE username = ? AND password = ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return readUserFromResultSet(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to login user.", e);
        }
    }

    private User readUserFromResultSet(ResultSet resultSet) throws SQLException {
        String username = resultSet.getString("username");
        String password = resultSet.getString("password");
        int highScore = resultSet.getInt("high_score");

        boolean musicOn = intToBoolean(resultSet.getInt("music_on"));
        boolean shotOn = intToBoolean(resultSet.getInt("shot_on"));
        boolean crashOn = intToBoolean(resultSet.getInt("crash_on"));
        boolean endOn = intToBoolean(resultSet.getInt("end_on"));

        int lastLevel = resultSet.getInt("last_level");

        return new User(
                username,
                password,
                highScore,
                musicOn,
                shotOn,
                crashOn,
                endOn,
                lastLevel
        );
    }

    private boolean intToBoolean(int value) {
        return value == 1;
    }
}