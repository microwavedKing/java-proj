package com.example;

public class Game {
    private int rank;
    private String name;
    private String platform;
    private Integer year;
    private String genre;
    private String publisher;
    private double naSales;
    private double euSales;
    private double jpSales;
    private double otherSales;
    private double globalSales;

    public Game(int rank, String name, String platform, Integer year, String genre, String publisher,
                double naSales, double euSales, double jpSales, double otherSales, double globalSales) {
        this.rank = rank;
        this.name = name;
        this.platform = platform;
        this.year = year;
        this.genre = genre;
        this.publisher = publisher;
        this.naSales = naSales;
        this.euSales = euSales;
        this.jpSales = jpSales;
        this.otherSales = otherSales;
        this.globalSales = globalSales;
    }

    public int getRank() {
        return rank;
    }

    public String getName() {
        return name;
    }

    public String getPlatform() {
        return platform;
    }

    public Integer getYear() {
        return year;
    }

    public String getGenre() {
        return genre;
    }

    public String getPublisher() {
        return publisher;
    }

    public double getNaSales() {
        return naSales;
    }

    public double getEuSales() {
        return euSales;
    }

    public double getJpSales() {
        return jpSales;
    }

    public double getOtherSales() {
        return otherSales;
    }

    public double getGlobalSales() {
        return globalSales;
    }
}
