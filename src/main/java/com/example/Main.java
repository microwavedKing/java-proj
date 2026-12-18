package com.example;

import java.sql.Connection;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        String csvPath = args.length > 0 ? args[0] : "data/vgsales.csv";
        String dbPath = args.length > 1 ? args[1] : "games.db";
        String chartPath = args.length > 2 ? args[2] : "charts/average_global_sales_by_platform.png";

        List<Game> games = CsvReader.read(csvPath);

        try (Connection connection = Database.connect(dbPath)) {
            Database.createSchema(connection);
            Database.saveGames(connection, games);

            List<Queries.PlatformAverage> averages = Queries.averageGlobalSalesByPlatform(connection);
            Queries.printAverageTable(averages);

            Queries.GameSales europe2000 = Queries.bestGameInEurope2000(connection);
            Queries.printEurope2000(europe2000);

            Queries.SportGame sportJapan = Queries.bestSportsGameInJapan(connection);
            Queries.printSportJapan(sportJapan);

            Charts.saveAverageSalesChart(averages, chartPath);
        }
    }
}
