package it.school.finguru.models;

public class Stock extends Asset {
    private double volatility;

    public Stock(String id, String name, String symbol, double currentPrice, double volatility) {
        super(id, name, symbol, currentPrice);
        this.volatility = volatility;
    }

    @Override
    public String getType() {
        return "Акция";
    }

    @Override
    public double getRiskLevel() {
        return volatility;
    }

    public double getVolatility() { return volatility; }
}