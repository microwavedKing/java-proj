package com.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

public class Charts {

    public static void saveAverageSalesChart(List<Queries.PlatformAverage> rows, String outputPath) throws Exception {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Queries.PlatformAverage row : rows) {
            dataset.addValue(row.averageSales, "Средние продажи", row.platform);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Средние глобальные продажи по платформам",
                "Платформа",
                "Продажи, млн копий",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        chart.setBackgroundPaint(Color.WHITE);
        if (chart.getTitle() != null) {
            chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 20));
        }

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        xAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        xAxis.setLabelFont(new Font("SansSerif", Font.PLAIN, 14));

        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        yAxis.setLabelFont(new Font("SansSerif", Font.PLAIN, 14));
        yAxis.setNumberFormatOverride(java.text.NumberFormat.getNumberInstance(Locale.US));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(65, 131, 215));
        renderer.setMaximumBarWidth(0.08);
        renderer.setDefaultItemLabelsVisible(false);

        Path path = Paths.get(outputPath);
        if (path.toAbsolutePath().getParent() != null) {
            Files.createDirectories(path.toAbsolutePath().getParent());
        }

        ChartUtils.saveChartAsPNG(new File(outputPath), chart, 1200, 650);
    }
}
