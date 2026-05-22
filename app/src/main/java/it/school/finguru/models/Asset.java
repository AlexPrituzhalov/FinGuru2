package it.school.finguru.models;

public abstract class Asset {
    protected String id;
    protected String name;
    protected String symbol;
    protected double currentPrice;
    protected double changePercent;

    public Asset(String id, String name, String symbol, double currentPrice) {
        this.id = id;
        this.name = name;
        this.symbol = symbol;
        this.currentPrice = currentPrice;
        this.changePercent = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSymbol() { return symbol; }
    public double getCurrentPrice() { return currentPrice; }
    public double getChangePercent() { return changePercent; }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setChangePercent(double changePercent) {
        this.changePercent = changePercent;
    }

    public abstract String getType();
    public abstract double getRiskLevel();
}