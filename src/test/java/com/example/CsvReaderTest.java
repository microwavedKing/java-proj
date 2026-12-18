package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void testReadCsv() throws Exception {
        Path csv = tempDir.resolve("games.csv");
        String content =
                "Rank,Name,Platform,Year,Genre,Publisher,NA_Sales,EU_Sales,JP_Sales,Other_Sales,Global_Sales\n" +
                "1,Wii Sports,Wii,2006,Sports,Nintendo,41.49,29.02,3.77,8.46,82.74\n" +
                "945,\"Hey You, Pikachu!\",N64,1998,Simulation,N/A,0.83,0.06,0.93,0,1.83\n" +
                "1000,\"Game \"\"X\"\"\",PC,N/A,Action,N/A,1,2,3,4,10\n" +
                "\n";
        Files.writeString(csv, content);

        List<Game> games = CsvReader.read(csv.toString());

        assertEquals(3, games.size());

        Game first = games.get(0);
        assertEquals(1, first.getRank());
        assertEquals("Wii Sports", first.getName());
        assertEquals("Wii", first.getPlatform());
        assertEquals(2006, first.getYear());
        assertEquals("Sports", first.getGenre());
        assertEquals("Nintendo", first.getPublisher());
        assertEquals(41.49, first.getNaSales());
        assertEquals(29.02, first.getEuSales());
        assertEquals(3.77, first.getJpSales());
        assertEquals(8.46, first.getOtherSales());
        assertEquals(82.74, first.getGlobalSales());

        assertEquals("Hey You, Pikachu!", games.get(1).getName());
        assertNull(games.get(1).getPublisher());

        assertEquals("Game \"X\"", games.get(2).getName());
        assertNull(games.get(2).getYear());
        assertNull(games.get(2).getPublisher());
    }

    @Test
    void testSkipBrokenLine() throws Exception {
        Path csv = tempDir.resolve("broken.csv");
        Files.writeString(csv, """
                Rank,Name,Platform,Year,Genre,Publisher,NA_Sales,EU_Sales,JP_Sales,Other_Sales,Global_Sales
                1,Broken,line
                """);

        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            List<Game> games = CsvReader.read(csv.toString());
            assertTrue(games.isEmpty());
            assertTrue(out.toString().contains("Пропущена строка"));
        } finally {
            System.setOut(oldOut);
        }
    }
}
