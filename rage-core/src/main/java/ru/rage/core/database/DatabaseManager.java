package ru.rage.core.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());

    private final String url;
    private Connection connection;

    public DatabaseManager(String databasePath) {
        this.url = "jdbc:sqlite:" + databasePath;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url);
        }
        return connection;
    }

    public void initialize() {
        try (Connection conn = getConnection()) {
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS player_stats ("
                            + "uuid TEXT PRIMARY KEY,"
                            + "kills INTEGER DEFAULT 0,"
                            + "deaths INTEGER DEFAULT 0,"
                            + "kd REAL DEFAULT 0,"
                            + "streak INTEGER DEFAULT 0,"
                            + "max_streak INTEGER DEFAULT 0,"
                            + "playtime_seconds INTEGER DEFAULT 0,"
                            + "duel_wins TEXT DEFAULT '{}',"
                            + "duel_losses TEXT DEFAULT '{}'"
                            + ")"
            );
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize SQLite database", e);
        }
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
