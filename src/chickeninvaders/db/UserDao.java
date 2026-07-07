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

    // Updates only if the new score is greater than the old high score.
    public void updateHighScore(String username, int newScore) {
        String sql = """
            UPDATE users
            SET high_score = ?
            WHERE username = ? AND ? > high_score
            """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, newScore);
            statement.setString(2, username);
            statement.setInt(3, newScore);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update high score.", e);
        }
    }

    public void updateLastLevel(String username, int lastLevel) {
        String sql = """
            UPDATE users
            SET last_level = ?
            WHERE username = ?
            """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, lastLevel);
            statement.setString(2, username);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update last level.", e);
        }
    }

    public void updateSoundSettings(String username,
                                    boolean musicOn,
                                    boolean shotOn,
                                    boolean crashOn,
                                    boolean endOn) {
        String sql = """
            UPDATE users
            SET music_on = ?,
                shot_on = ?,
                crash_on = ?,
                end_on = ?
            WHERE username = ?
            """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, booleanToInt(musicOn));
            statement.setInt(2, booleanToInt(shotOn));
            statement.setInt(3, booleanToInt(crashOn));
            statement.setInt(4, booleanToInt(endOn));
            statement.setString(5, username);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update sound settings.", e);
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

    private int booleanToInt(boolean value) {
        return value ? 1 : 0;
    }
}
