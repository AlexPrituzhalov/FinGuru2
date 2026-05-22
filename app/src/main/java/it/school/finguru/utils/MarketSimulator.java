package it.school.finguru.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.*;
import it.school.finguru.models.*;

public class MarketSimulator {
    private static MarketSimulator instance;
    private Map<String, Asset> assets;
    private Portfolio portfolio;
    private Random random;
    private Context context;

    private MarketSimulator(Context context) {
        this.context = context.getApplicationContext();
        this.random = new Random();
        loadData();
    }

    public static synchronized MarketSimulator getInstance(Context context) {
        if (instance == null) {
            instance = new MarketSimulator(context);
        }
        return instance;
    }

    private void loadData() {
        assets = new HashMap<>();

        // Stocks
        assets.put("stock1", new Stock("stock1", "Apple Inc.", "AAPL", 175.50, 0.45));
        assets.put("stock2", new Stock("stock2", "Microsoft", "MSFT", 330.25, 0.40));
        assets.put("stock3", new Stock("stock3", "Amazon", "AMZN", 145.80, 0.55));
        assets.put("stock4", new Stock("stock4", "Google", "GOOGL", 138.90, 0.42));
        assets.put("stock5", new Stock("stock5", "Tesla", "TSLA", 240.30, 0.70));

        // Bonds
        assets.put("bond1", new Bond("bond1", "US Treasury 10Y", "UST10Y", 98.50, 4.2, 10));
        assets.put("bond2", new Bond("bond2", "Corporate Bond AAA", "CORPAAA", 102.30, 5.1, 5));
        assets.put("bond3", new Bond("bond3", "Municipal Bond", "MUNI", 97.80, 3.8, 7));

        // Load portfolio from SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences("finguru", Context.MODE_PRIVATE);
        String portfolioJson = prefs.getString("portfolio", null);

        if (portfolioJson != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<Portfolio>(){}.getType();
            portfolio = gson.fromJson(portfolioJson, type);
        } else {
            portfolio = new Portfolio();
        }
    }

    public void updatePrices() {
        for (Asset asset : assets.values()) {
            double change = (random.nextDouble() - 0.5) * 2 * asset.getRiskLevel();
            double newPrice = asset.getCurrentPrice() * (1 + change / 100);
            newPrice = Math.round(newPrice * 100.0) / 100.0;
            asset.setCurrentPrice(newPrice);
            asset.setChangePercent(change);
        }
        saveData();
    }

    public Map<String, Asset> getAssets() {
        return assets;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public boolean buyAsset(String assetId, int quantity) {
        Asset asset = assets.get(assetId);
        if (asset != null) {
            boolean success = portfolio.buyAsset(asset, quantity);
            if (success) {
                saveData();
            }
            return success;
        }
        return false;
    }

    public boolean sellAsset(String assetId, int quantity) {
        Asset asset = assets.get(assetId);
        if (asset != null) {
            boolean success = portfolio.sellAsset(asset, quantity);
            if (success) {
                saveData();
            }
            return success;
        }
        return false;
    }

    private void saveData() {
        SharedPreferences prefs = context.getSharedPreferences("finguru", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String portfolioJson = gson.toJson(portfolio);
        editor.putString("portfolio", portfolioJson);
        editor.apply();
    }

    public void resetGame() {
        portfolio = new Portfolio();
        saveData();
        updatePrices();
    }
}