package it.school.finguru.models;

public class Bond extends Asset {
    private double couponRate;
    private int maturityYears;

    public Bond(String id, String name, String symbol, double currentPrice, double couponRate, int maturityYears) {
        super(id, name, symbol, currentPrice);
        this.couponRate = couponRate;
        this.maturityYears = maturityYears;
    }

    @Override
    public String getType() {
        return "Облигация";
    }

    @Override
    public double getRiskLevel() {
        return 0.3; // Bonds are less risky
    }

    public double getCouponRate() { return couponRate; }
    public int getMaturityYears() { return maturityYears; }
}