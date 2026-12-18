package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartsTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAverageSalesChart() throws Exception {
        List<Queries.PlatformAverage> rows = List.of(
                new Queries.PlatformAverage("Wii", 8.0),
                new Queries.PlatformAverage("PS", 3.0),
                new Queries.PlatformAverage("PC", 1.5)
        );
        Path chartPath = tempDir.resolve("charts/test.png");

        Charts.saveAverageSalesChart(rows, chartPath.toString());

        assertTrue(Files.exists(chartPath));
        assertTrue(Files.size(chartPath) > 1000);
        byte[] bytes = Files.readAllBytes(chartPath);
        assertEquals((byte) 0x89, bytes[0]);
        assertEquals('P', bytes[1]);
        assertEquals('N', bytes[2]);
        assertEquals('G', bytes[3]);
    }
}
