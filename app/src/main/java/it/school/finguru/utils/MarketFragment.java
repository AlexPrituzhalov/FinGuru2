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
import it.school.finguru.R;
import it.school.finguru.models.Asset;
import it.school.finguru.utils.MarketSimulator;

public class MarketFragment extends Fragment {

    private RecyclerView recyclerView;
    private MarketAdapter adapter;
    private MarketSimulator marketSimulator;
    private TextView totalValueText;
    private MaterialButton refreshButton;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_market, container, false);

        marketSimulator = MarketSimulator.getInstance(requireContext());

        recyclerView = view.findViewById(R.id.market_recycler);
        totalValueText = view.findViewById(R.id.total_value_text);
        refreshButton = view.findViewById(R.id.refresh_button);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        refreshButton.setOnClickListener(v -> {
            marketSimulator.updatePrices();
            updateUI();
        });

        updateUI();

        return view;
    }

    private void updateUI() {
        List<Asset> assetList = new ArrayList<>(marketSimulator.getAssets().values());
        if (adapter == null) {
            adapter = new MarketAdapter(assetList);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateAssets(assetList);
        }

        double totalValue = marketSimulator.getPortfolio().getTotalValue(marketSimulator.getAssets());
        totalValueText.setText(String.format("Общая стоимость портфеля: $%.2f", totalValue));
    }

    private class MarketAdapter extends RecyclerView.Adapter<MarketAdapter.ViewHolder> {
        private List<Asset> assets;

        MarketAdapter(List<Asset> assets) {
            this.assets = assets;
        }

        void updateAssets(List<Asset> newAssets) {
            this.assets = newAssets;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_asset, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Asset asset = assets.get(position);
            holder.nameText.setText(asset.getName());
            holder.symbolText.setText(asset.getSymbol());
            holder.typeText.setText(asset.getType());
            holder.priceText.setText(String.format("$%.2f", asset.getCurrentPrice()));

            String changeStr = String.format("%+.2f%%", asset.getChangePercent());
            holder.changeText.setText(changeStr);

            if (asset.getChangePercent() >= 0) {
                holder.changeText.setTextColor(0xFF4CAF50);
            } else {
                holder.changeText.setTextColor(0xFFF44336);
            }

            holder.riskText.setText(String.format("Риск: %.0f%%", asset.getRiskLevel() * 100));
        }

        @Override
        public int getItemCount() {
            return assets.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText, symbolText, typeText, priceText, changeText, riskText;

            ViewHolder(View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.asset_name);
                symbolText = itemView.findViewById(R.id.asset_symbol);
                typeText = itemView.findViewById(R.id.asset_type);
                priceText = itemView.findViewById(R.id.asset_price);
                changeText = itemView.findViewById(R.id.asset_change);
                riskText = itemView.findViewById(R.id.asset_risk);
            }
        }
    }
}
