package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GameTest {

    @Test
    void testGetters() {
        Game game = new Game(1, "Wii Sports", "Wii", 2006, "Sports", "Nintendo",
                41.49, 29.02, 3.77, 8.46, 82.74);

        assertEquals(1, game.getRank());
        assertEquals("Wii Sports", game.getName());
        assertEquals("Wii", game.getPlatform());
        assertEquals(2006, game.getYear());
        assertEquals("Sports", game.getGenre());
        assertEquals("Nintendo", game.getPublisher());
        assertEquals(41.49, game.getNaSales());
        assertEquals(29.02, game.getEuSales());
        assertEquals(3.77, game.getJpSales());
        assertEquals(8.46, game.getOtherSales());
        assertEquals(82.74, game.getGlobalSales());
    }

    @Test
    void testNullYearAndPublisher() {
        Game game = new Game(2, "Unknown", "PC", null, "Action", null,
                1, 2, 3, 4, 10);

        assertNull(game.getYear());
        assertNull(game.getPublisher());
    }
}
