package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @TempDir
    Path tempDir;

    @Test
    void testMain() throws Exception {
        Path csv = tempDir.resolve("games.csv");
        Files.writeString(csv, """
                Rank,Name,Platform,Year,Genre,Publisher,NA_Sales,EU_Sales,JP_Sales,Other_Sales,Global_Sales
                1,Driver 2,PS,2000,Racing,Infogrames,1,2.1,0.1,0.5,4.0
                2,Wii Sports,Wii,2006,Sports,Nintendo,2,1.0,3.77,0.5,8.0
                3,Action Game,PS,2001,Action,Sony,1,1.2,0.5,0.5,2.0
                """);
        Path db = tempDir.resolve("games.db");
        Path chart = tempDir.resolve("chart.png");

        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            Main.main(new String[]{csv.toString(), db.toString(), chart.toString()});
        } finally {
            System.setOut(oldOut);
        }

        assertTrue(Files.exists(db));
        assertTrue(Files.exists(chart));
        String text = out.toString();
        assertTrue(text.contains("Запрос 1:"));
        assertTrue(text.contains("Запрос 2:"));
        assertTrue(text.contains("Driver 2"));
        assertTrue(text.contains("Запрос 3:"));
        assertTrue(text.contains("Wii Sports"));
    }
}
