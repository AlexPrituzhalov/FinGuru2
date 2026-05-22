package it.school.finguru.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import it.school.finguru.R;
import it.school.finguru.models.Asset;
import it.school.finguru.utils.MarketSimulator;

public class PortfolioFragment extends Fragment {

    private RecyclerView recyclerView;
    private PortfolioAdapter adapter;
    private MarketSimulator marketSimulator;
    private TextView balanceText, totalValueText, profitLossText;
    private MaterialButton resetButton;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_portfolio, container, false);

        marketSimulator = MarketSimulator.getInstance(requireContext());

        balanceText = view.findViewById(R.id.balance_text);
        totalValueText = view.findViewById(R.id.total_value_text);
        profitLossText = view.findViewById(R.id.profit_loss_text);
        resetButton = view.findViewById(R.id.reset_button);
        recyclerView = view.findViewById(R.id.portfolio_recycler);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        resetButton.setOnClickListener(v -> {
            marketSimulator.resetGame();
            updateUI();
        });

        updateUI();

        return view;
    }

    private void updateUI() {
        double balance = marketSimulator.getPortfolio().getBalance();
        double totalValue = marketSimulator.getPortfolio().getTotalValue(marketSimulator.getAssets());
        double profitLoss = totalValue - 10000; // Initial investment

        balanceText.setText(String.format("Баланс: $%.2f", balance));
        totalValueText.setText(String.format("Общая стоимость: $%.2f", totalValue));

        if (profitLoss >= 0) {
            profitLossText.setTextColor(0xFF4CAF50);
            profitLossText.setText(String.format("Прибыль/Убыток: +$%.2f", profitLoss));
        } else {
            profitLossText.setTextColor(0xFFF44336);
            profitLossText.setText(String.format("Прибыль/Убыток: -$%.2f", Math.abs(profitLoss)));
        }

        List<HoldingItem> holdings = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : marketSimulator.getPortfolio().getHoldings().entrySet()) {
            Asset asset = marketSimulator.getAssets().get(entry.getKey());
            if (asset != null) {
                holdings.add(new HoldingItem(asset, entry.getValue()));
            }
        }

        if (adapter == null) {
            adapter = new PortfolioAdapter(holdings);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateHoldings(holdings);
        }
    }

    private class HoldingItem {
        Asset asset;
        int quantity;

        HoldingItem(Asset asset, int quantity) {
            this.asset = asset;
            this.quantity = quantity;
        }
    }

    private class PortfolioAdapter extends RecyclerView.Adapter<PortfolioAdapter.ViewHolder> {
        private List<HoldingItem> holdings;

        PortfolioAdapter(List<HoldingItem> holdings) {
            this.holdings = holdings;
        }

        void updateHoldings(List<HoldingItem> newHoldings) {
            this.holdings = newHoldings;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_holding, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            HoldingItem item = holdings.get(position);
            Asset asset = item.asset;
            int quantity = item.quantity;

            holder.nameText.setText(asset.getName());
            holder.symbolText.setText(asset.getSymbol());
            holder.quantityText.setText(String.format("Количество: %d", quantity));
            holder.priceText.setText(String.format("Цена: $%.2f", asset.getCurrentPrice()));

            double totalValue = asset.getCurrentPrice() * quantity;
            holder.totalText.setText(String.format("Общая стоимость: $%.2f", totalValue));

            double profitLoss = marketSimulator.getPortfolio().getProfitLoss(asset);
            if (profitLoss >= 0) {
                holder.profitLossText.setTextColor(0xFF4CAF50);
                holder.profitLossText.setText(String.format("P/L: +$%.2f", profitLoss));
            } else {
                holder.profitLossText.setTextColor(0xFFF44336);
                holder.profitLossText.setText(String.format("P/L: -$%.2f", Math.abs(profitLoss)));
            }
        }

        @Override
        public int getItemCount() {
            return holdings.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText, symbolText, quantityText, priceText, totalText, profitLossText;

            ViewHolder(View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.holding_name);
                symbolText = itemView.findViewById(R.id.holding_symbol);
                quantityText = itemView.findViewById(R.id.holding_quantity);
                priceText = itemView.findViewById(R.id.holding_price);
                totalText = itemView.findViewById(R.id.holding_total);
                profitLossText = itemView.findViewById(R.id.holding_pl);
            }
        }
    }
}
