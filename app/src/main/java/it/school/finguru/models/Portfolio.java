package it.school.finguru.models;

import java.util.HashMap;
import java.util.Map;

public class Portfolio {
    private double balance;
    private Map<String, Integer> holdings; // assetId -> quantity
    private Map<String, Double> purchasePrices;

    public Portfolio() {
        this.balance = 10000.0; // Starting balance $10,000
        this.holdings = new HashMap<>();
        this.purchasePrices = new HashMap<>();
    }

    public double getBalance() { return balance; }
    public Map<String, Integer> getHoldings() { return holdings; }

    public boolean buyAsset(Asset asset, int quantity) {
        double cost = asset.getCurrentPrice() * quantity;
        if (cost <= balance) {
            balance -= cost;
            holdings.put(asset.getId(), holdings.getOrDefault(asset.getId(), 0) + quantity);
            purchasePrices.put(asset.getId(), asset.getCurrentPrice());
            return true;
        }
        return false;
    }

    public boolean sellAsset(Asset asset, int quantity) {
        int currentQuantity = holdings.getOrDefault(asset.getId(), 0);
        if (currentQuantity >= quantity) {
            double revenue = asset.getCurrentPrice() * quantity;
            balance += revenue;

            int newQuantity = currentQuantity - quantity;
            if (newQuantity == 0) {
                holdings.remove(asset.getId());
                purchasePrices.remove(asset.getId());
            } else {
                holdings.put(asset.getId(), newQuantity);
            }
            return true;
        }
        return false;
    }

    public double getTotalValue(Map<String, Asset> assets) {
        double total = balance;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Asset asset = assets.get(entry.getKey());
            if (asset != null) {
                total += asset.getCurrentPrice() * entry.getValue();
            }
        }
        return total;
    }

    public double getProfitLoss(Asset asset) {
        Double purchasePrice = purchasePrices.get(asset.getId());
        if (purchasePrice != null) {
            return (asset.getCurrentPrice() - purchasePrice) * holdings.get(asset.getId());
        }
        return 0;
    }
}
