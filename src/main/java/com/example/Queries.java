package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Queries {

    public static final String SQL_AVERAGE_GLOBAL_SALES =
            "SELECT p.name AS platform, AVG(g.global_sales) AS avg_sales " +
            "FROM games g " +
            "JOIN platforms p ON p.id = g.platform_id " +
            "GROUP BY p.id, p.name " +
            "ORDER BY avg_sales DESC";

    public static final String SQL_BEST_EUROPE_2000 =
            "SELECT g.name, p.name AS platform, g.eu_sales " +
            "FROM games g " +
            "JOIN platforms p ON p.id = g.platform_id " +
            "WHERE g.year = 2000 " +
            "ORDER BY g.eu_sales DESC " +
            "LIMIT 1";

    public static final String SQL_BEST_SPORT_JAPAN =
            "SELECT g.name, p.name AS platform, g.year, g.jp_sales " +
            "FROM games g " +
            "JOIN genres ge ON ge.id = g.genre_id " +
            "JOIN platforms p ON p.id = g.platform_id " +
            "WHERE ge.name = 'Sports' " +
            "AND g.year BETWEEN 2000 AND 2006 " +
            "ORDER BY g.jp_sales DESC " +
            "LIMIT 1";

    public static class PlatformAverage {
        public String platform;
        public double averageSales;

        public PlatformAverage(String platform, double averageSales) {
            this.platform = platform;
            this.averageSales = averageSales;
        }
    }

    public static class GameSales {
        public String name;
        public String platform;
        public double sales;

        public GameSales(String name, String platform, double sales) {
            this.name = name;
            this.platform = platform;
            this.sales = sales;
        }
    }

    public static class SportGame {
        public String name;
        public String platform;
        public int year;
        public double sales;

        public SportGame(String name, String platform, int year, double sales) {
            this.name = name;
            this.platform = platform;
            this.year = year;
            this.sales = sales;
        }
    }

    // Запрос 1: средние глобальные продажи по платформам.
    public static List<PlatformAverage> averageGlobalSalesByPlatform(Connection connection) throws SQLException {
        List<PlatformAverage> result = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(SQL_AVERAGE_GLOBAL_SALES);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                result.add(new PlatformAverage(
                        resultSet.getString("platform"),
                        resultSet.getDouble("avg_sales")
                ));
            }
        }
        return result;
    }

    // Запрос 2: игра с максимальными продажами в Европе за 2000 год.
    public static GameSales bestGameInEurope2000(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_BEST_EUROPE_2000);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return new GameSales(
                        resultSet.getString("name"),
                        resultSet.getString("platform"),
                        resultSet.getDouble("eu_sales")
                );
            }
        }
        return null;
    }

    // Запрос 3: спортивная игра 2000-2006 годов с максимальными продажами в Японии.
    public static SportGame bestSportsGameInJapan(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_BEST_SPORT_JAPAN);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return new SportGame(
                        resultSet.getString("name"),
                        resultSet.getString("platform"),
                        resultSet.getInt("year"),
                        resultSet.getDouble("jp_sales")
                );
            }
        }
        return null;
    }

    public static void printAverageTable(List<PlatformAverage> rows) {
        System.out.println("Запрос 1. Средние глобальные продажи по платформам:");
        System.out.println("SQL: " + SQL_AVERAGE_GLOBAL_SALES);
        System.out.printf("%-10s %16s%n", "Платформа", "Средние продажи");
        System.out.println("--------------------------------");
        for (PlatformAverage row : rows) {
            System.out.printf(Locale.US, "%-10s %16.2f%n", row.platform, row.averageSales);
        }
    }

    public static void printEurope2000(GameSales game) {
        System.out.println("Запрос 2. Игра с самым высоким показателем продаж в Европе за 2000 год:");
        System.out.println("SQL: " + SQL_BEST_EUROPE_2000);
        if (game == null) {
            System.out.println("Игра не найдена");
        } else {
            System.out.printf(Locale.US, "%s (%s) — продажи в Европе: %.2f млн копий%n",
                    game.name, game.platform, game.sales);
        }
    }

    public static void printSportJapan(SportGame game) {
        System.out.println("Запрос 3. Спортивная игра 2000–2006 годов с самыми высокими продажами в Японии:");
        System.out.println("SQL: " + SQL_BEST_SPORT_JAPAN);
        if (game == null) {
            System.out.println("Игра не найдена");
        } else {
            System.out.printf(Locale.US, "%s (%s, %d) — продажи в Японии: %.2f млн копий%n",
                    game.name, game.platform, game.year, game.sales);
        }
    }
}
