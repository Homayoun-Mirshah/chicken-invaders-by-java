package chickeninvaders.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static final String DATABASE_URL = "jdbc:sqlite:game.db";

    private DatabaseManager() {
        // We do not need to create objects from this class.
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DATABASE_URL);

        // SQLite does not enforce foreign keys by default.
        // We enable it every time we open a new connection.
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public static void init() {
        createTables();
    }

    private static void createTables() {
        String[] ddl = {
                """
                CREATE TABLE IF NOT EXISTS users (
                    username TEXT PRIMARY KEY NOT NULL,
                    password TEXT NOT NULL,
                    high_score INTEGER DEFAULT 0,
                    music_on INTEGER DEFAULT 1,
                    shot_on INTEGER DEFAULT 1,
                    crash_on INTEGER DEFAULT 1,
                    end_on INTEGER DEFAULT 1,
                    last_level INTEGER DEFAULT 1
                );
                """,

                """
                CREATE TABLE IF NOT EXISTS games (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL,
                    score INTEGER NOT NULL,
                    last_level INTEGER NOT NULL,
                    played_at TEXT NOT NULL,
                    music_on INTEGER DEFAULT 1,
                    shot_on INTEGER DEFAULT 1,
                    crash_on INTEGER DEFAULT 1,
                    end_on INTEGER DEFAULT 1,
                    FOREIGN KEY (username) REFERENCES users(username)
                );
                """
        };

        try (
                Connection connection = getConnection();
                Statement statement = connection.createStatement()
        ) {
            for (String sql : ddl) {
                statement.executeUpdate(sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create database tables.", e);
        }
    }
}