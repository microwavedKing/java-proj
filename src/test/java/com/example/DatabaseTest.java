package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseTest {

    @TempDir
    Path tempDir;

    @Test
    void testConnectCreateSchemaAndSaveGames() throws Exception {
        String dbPath = tempDir.resolve("sub/games.db").toString();

        try (Connection connection = Database.connect(dbPath)) {
            assertTrue(Files.exists(Path.of(dbPath)));

            Database.createSchema(connection);
            assertEquals(1, queryInt(connection, "PRAGMA foreign_keys"));

            List<Game> games = List.of(
                    new Game(1, "A", "Wii", 2006, "Sports", "Nintendo", 1, 2, 3, 4, 10),
                    new Game(2, "B", "Wii", 2000, "Sports", null, 1, 2, 3, 4, 20),
                    new Game(3, "C", "PS", 2000, "Action", "Sony", 1, 2, 3, 4, 30)
            );

            Database.saveGames(connection, games);

            assertEquals(3, queryInt(connection, "SELECT COUNT(*) FROM games"));
            assertEquals(2, queryInt(connection, "SELECT COUNT(*) FROM platforms"));
            assertEquals(2, queryInt(connection, "SELECT COUNT(*) FROM genres"));
            assertEquals(2, queryInt(connection, "SELECT COUNT(*) FROM publishers"));
            assertEquals(1, queryInt(connection, "SELECT COUNT(*) FROM games WHERE publisher_id IS NULL"));
            assertEquals(1, queryInt(connection, "SELECT COUNT(*) FROM games WHERE year = 2006"));

            // Повторное создание схемы должно пересоздать таблицы.
            Database.createSchema(connection);
            assertEquals(0, queryInt(connection, "SELECT COUNT(*) FROM games"));
            assertEquals(0, queryInt(connection, "SELECT COUNT(*) FROM platforms"));
        }
    }

    private int queryInt(Connection connection, String sql) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}
