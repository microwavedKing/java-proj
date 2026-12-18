package com.example;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {

    public static Connection connect(String dbPath) throws Exception {
        Path path = Paths.get(dbPath);
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    public static void createSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");

            statement.execute("DROP TABLE IF EXISTS games");
            statement.execute("DROP TABLE IF EXISTS platforms");
            statement.execute("DROP TABLE IF EXISTS genres");
            statement.execute("DROP TABLE IF EXISTS publishers");

            statement.execute(
                    "CREATE TABLE platforms (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE)"
            );

            statement.execute(
                    "CREATE TABLE genres (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE)"
            );

            statement.execute(
                    "CREATE TABLE publishers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE)"
            );

            statement.execute(
                    "CREATE TABLE games (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "rank INTEGER NOT NULL, " +
                    "name TEXT NOT NULL, " +
                    "platform_id INTEGER NOT NULL, " +
                    "year INTEGER, " +
                    "genre_id INTEGER NOT NULL, " +
                    "publisher_id INTEGER, " +
                    "na_sales REAL NOT NULL, " +
                    "eu_sales REAL NOT NULL, " +
                    "jp_sales REAL NOT NULL, " +
                    "other_sales REAL NOT NULL, " +
                    "global_sales REAL NOT NULL, " +
                    "FOREIGN KEY (platform_id) REFERENCES platforms(id), " +
                    "FOREIGN KEY (genre_id) REFERENCES genres(id), " +
                    "FOREIGN KEY (publisher_id) REFERENCES publishers(id))"
            );
        }
    }

    public static void saveGames(Connection connection, List<Game> games) throws SQLException {
        Map<String, Integer> platformIds = new HashMap<>();
        Map<String, Integer> genreIds = new HashMap<>();
        Map<String, Integer> publisherIds = new HashMap<>();

        String insertGameSql =
                "INSERT INTO games (rank, name, platform_id, year, genre_id, publisher_id, " +
                "na_sales, eu_sales, jp_sales, other_sales, global_sales) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        connection.setAutoCommit(false);

        try (PreparedStatement gameStatement = connection.prepareStatement(insertGameSql)) {
            for (Game game : games) {
                int platformId = getId(connection, platformIds, "platforms", game.getPlatform());
                int genreId = getId(connection, genreIds, "genres", game.getGenre());

                Integer publisherId = null;
                if (game.getPublisher() != null) {
                    publisherId = getId(connection, publisherIds, "publishers", game.getPublisher());
                }

                gameStatement.setInt(1, game.getRank());
                gameStatement.setString(2, game.getName());
                gameStatement.setInt(3, platformId);
                if (game.getYear() == null) {
                    gameStatement.setNull(4, java.sql.Types.INTEGER);
                } else {
                    gameStatement.setInt(4, game.getYear());
                }
                gameStatement.setInt(5, genreId);
                if (publisherId == null) {
                    gameStatement.setNull(6, java.sql.Types.INTEGER);
                } else {
                    gameStatement.setInt(6, publisherId);
                }
                gameStatement.setDouble(7, game.getNaSales());
                gameStatement.setDouble(8, game.getEuSales());
                gameStatement.setDouble(9, game.getJpSales());
                gameStatement.setDouble(10, game.getOtherSales());
                gameStatement.setDouble(11, game.getGlobalSales());
                gameStatement.addBatch();
            }

            gameStatement.executeBatch();
        }

        connection.commit();
        connection.setAutoCommit(true);
    }

    private static int getId(Connection connection, Map<String, Integer> cache,
                             String tableName, String value) throws SQLException {
        if (cache.containsKey(value)) {
            return cache.get(value);
        }

        // tableName приходит только из кода (platforms/genres/publishers), не из CSV.
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT OR IGNORE INTO " + tableName + " (name) VALUES (?)")) {
            insert.setString(1, value);
            insert.executeUpdate();
        }

        try (PreparedStatement select = connection.prepareStatement(
                "SELECT id FROM " + tableName + " WHERE name = ?")) {
            select.setString(1, value);
            try (ResultSet resultSet = select.executeQuery()) {
                if (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    cache.put(value, id);
                    return id;
                }
            }
        }

        throw new SQLException("Не удалось получить id для " + value);
    }

    public static void printStats(Connection connection) throws SQLException {
        System.out.println("Таблицы БД: games, platforms, genres, publishers (3НФ)");
        System.out.println("Всего записей в games: " + countRows(connection, "games"));
        System.out.println("Платформ: " + countRows(connection, "platforms"));
        System.out.println("Жанров: " + countRows(connection, "genres"));
        System.out.println("Издателей: " + countRows(connection, "publishers"));
    }

    private static int countRows(Connection connection, String tableName) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }
}
