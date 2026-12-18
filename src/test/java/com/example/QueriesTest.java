package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueriesTest {

    @TempDir
    Path tempDir;

    private Connection openSampleDatabase() throws Exception {
        Connection connection = Database.connect(tempDir.resolve("games.db").toString());
        Database.createSchema(connection);
        Database.saveGames(connection, List.of(
                new Game(1, "Driver 2", "PS", 2000, "Racing", "Infogrames", 1, 2.1, 0.1, 0.5, 4.0),
                new Game(2, "Wii Sports", "Wii", 2006, "Sports", "Nintendo", 2, 1.0, 3.77, 0.5, 8.0),
                new Game(3, "Mario Tennis", "N64", 2000, "Sports", "Nintendo", 1, 0.5, 1.06, 0.5, 2.0),
                new Game(4, "Old Sport", "NES", 1999, "Sports", "Nintendo", 1, 9.9, 9.9, 0.5, 1.0),
                new Game(5, "Action Game", "PS", 2001, "Action", "Sony", 1, 1.2, 0.5, 0.5, 2.0)
        ));
        return connection;
    }

    @Test
    void testAverageGlobalSalesByPlatform() throws Exception {
        try (Connection connection = openSampleDatabase()) {
            List<Queries.PlatformAverage> result = Queries.averageGlobalSalesByPlatform(connection);

            assertEquals(4, result.size());
            assertEquals("Wii", result.get(0).platform);
            assertEquals(8.0, result.get(0).averageSales);
            assertEquals("PS", result.get(1).platform);
            assertEquals(3.0, result.get(1).averageSales);
            assertEquals("N64", result.get(2).platform);
            assertEquals(2.0, result.get(2).averageSales);
            assertEquals("NES", result.get(3).platform);
            assertEquals(1.0, result.get(3).averageSales);
        }
    }

    @Test
    void testBestGameInEurope2000() throws Exception {
        try (Connection connection = openSampleDatabase()) {
            Queries.GameSales game = Queries.bestGameInEurope2000(connection);

            assertEquals("Driver 2", game.name);
            assertEquals("PS", game.platform);
            assertEquals(2.1, game.sales);
        }
    }

    @Test
    void testBestSportsGameInJapan() throws Exception {
        try (Connection connection = openSampleDatabase()) {
            Queries.SportGame game = Queries.bestSportsGameInJapan(connection);

            assertEquals("Wii Sports", game.name);
            assertEquals("Wii", game.platform);
            assertEquals(2006, game.year);
            assertEquals(3.77, game.sales);
        }
    }

    @Test
    void testPrintMethods() throws Exception {
        try (Connection connection = openSampleDatabase()) {
            String output = captureOutput(() -> {
                Queries.printAverageTable(Queries.averageGlobalSalesByPlatform(connection));
                Queries.printEurope2000(Queries.bestGameInEurope2000(connection));
                Queries.printSportJapan(Queries.bestSportsGameInJapan(connection));
            });

            assertTrue(output.contains("Запрос 1:"));
            assertTrue(output.contains("Wii"));
            assertTrue(output.contains("8.00"));
            assertTrue(output.contains("Запрос 2:"));
            assertTrue(output.contains("Driver 2"));
            assertTrue(output.contains("2.10"));
            assertTrue(output.contains("Запрос 3:"));
            assertTrue(output.contains("Wii Sports"));
            assertTrue(output.contains("3.77"));
        }
    }

    @Test
    void testPrintNotFound() throws Exception {
        String output = captureOutput(() -> {
            Queries.printEurope2000(null);
            Queries.printSportJapan(null);
        });

        assertEquals(2, output.split("Игра не найдена", -1).length - 1);
    }

    private String captureOutput(ThrowingRunnable runnable) throws Exception {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            runnable.run();
        } finally {
            System.setOut(oldOut);
        }
        return out.toString();
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
