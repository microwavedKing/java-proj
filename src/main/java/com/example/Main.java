package com.example;

import java.sql.Connection;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        String csvPath = args.length > 0 ? args[0] : "data/vgsales.csv";
        String dbPath = args.length > 1 ? args[1] : "games.db";
        String chartPath = args.length > 2 ? args[2] : "charts/average_global_sales_by_platform.png";

        System.out.println("=== Семестровый проект. Вариант 8: Игры ===");
        System.out.println("Файл CSV: " + csvPath);

        List<Game> games = CsvReader.read(csvPath);
        System.out.println("Прочитано записей из CSV: " + games.size());
        System.out.println();

        try (Connection connection = Database.connect(dbPath)) {
            Database.createSchema(connection);
            Database.saveGames(connection, games);
            System.out.println("Данные сохранены в SQLite: " + dbPath);
            Database.printStats(connection);
            System.out.println();

            List<Queries.PlatformAverage> averages = Queries.averageGlobalSalesByPlatform(connection);
            Queries.printAverageTable(averages);
            System.out.println();

            Queries.GameSales europe2000 = Queries.bestGameInEurope2000(connection);
            Queries.printEurope2000(europe2000);
            System.out.println();

            Queries.SportGame sportJapan = Queries.bestSportsGameInJapan(connection);
            Queries.printSportJapan(sportJapan);
            System.out.println();

            Charts.saveAverageSalesChart(averages, chartPath);
            System.out.println("Диаграмма сохранена: " + chartPath);
        }
    }
}
