package chickeninvaders.db;

import chickeninvaders.model.HighScoreRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameDao {

    public void saveGameRecord(String username, int score, int lastLevel,
                               boolean musicOn, boolean shotOn,
                               boolean crashOn, boolean endOn) {

        String sql = """
                INSERT INTO games (
                    username, score, last_level, played_at,
                    music_on, shot_on, crash_on, end_on
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);
            statement.setInt(2, score);
            statement.setInt(3, lastLevel);
            statement.setString(4, LocalDateTime.now().toString());

            statement.setInt(5, booleanToInt(musicOn));
            statement.setInt(6, booleanToInt(shotOn));
            statement.setInt(7, booleanToInt(crashOn));
            statement.setInt(8, booleanToInt(endOn));

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save game record.", e);
        }
    }

    public List<HighScoreRow> getHighScores() {
        String sql = """
                SELECT g.username, g.score, g.last_level, g.played_at
                FROM games g
                WHERE g.id = (
                    SELECT g2.id
                    FROM games g2
                    WHERE g2.username = g.username
                    ORDER BY g2.score DESC, g2.played_at DESC
                    LIMIT 1
                )
                ORDER BY g.score DESC
                """;

        List<HighScoreRow> highScores = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                String username = resultSet.getString("username");
                int score = resultSet.getInt("score");
                int lastLevel = resultSet.getInt("last_level");
                String playedAt = resultSet.getString("played_at");

                HighScoreRow row = new HighScoreRow(username, score, lastLevel, playedAt);
                highScores.add(row);
            }

            return highScores;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load high scores.", e);
        }
    }

    private int booleanToInt(boolean value) {
        return value ? 1 : 0;
    }
}