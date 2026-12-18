package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvReader {

    public static List<Game> read(String filePath) throws IOException {
        List<Game> games = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // первая строка — заголовок, её пропускаем

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseLine(line);
                if (fields.size() < 11) {
                    System.out.println("Пропущена строка: " + line);
                    continue;
                }

                int rank = Integer.parseInt(fields.get(0).trim());
                String name = fields.get(1).trim();
                String platform = fields.get(2).trim();
                Integer year = parseYear(fields.get(3).trim());
                String genre = fields.get(4).trim();
                String publisher = parsePublisher(fields.get(5).trim());

                double naSales = Double.parseDouble(fields.get(6).trim());
                double euSales = Double.parseDouble(fields.get(7).trim());
                double jpSales = Double.parseDouble(fields.get(8).trim());
                double otherSales = Double.parseDouble(fields.get(9).trim());
                double globalSales = Double.parseDouble(fields.get(10).trim());

                Game game = new Game(rank, name, platform, year, genre, publisher,
                        naSales, euSales, jpSales, otherSales, globalSales);
                games.add(game);
            }
        }

        return games;
    }

    private static Integer parseYear(String value) {
        if (value.equals("N/A") || value.isEmpty()) {
            return null;
        }
        return Integer.valueOf(value);
    }

    private static String parsePublisher(String value) {
        if (value.equals("N/A") || value.isEmpty()) {
            return null;
        }
        return value;
    }

    // Разбирает одну строку CSV. Запятые внутри кавычек не считаются разделителями,
    // а две кавычки подряд внутри поля означают одну кавычку.
    private static List<String> parseLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        result.add(current.toString());
        return result;
    }
}
