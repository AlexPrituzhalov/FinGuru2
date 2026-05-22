package it.school.finguru.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import it.school.finguru.R;
import it.school.finguru.models.Asset;
import it.school.finguru.utils.MarketSimulator;

public class TradeFragment extends Fragment {

    private Spinner assetSpinner;
    private EditText quantityInput;
    private MaterialButton buyButton, sellButton;
    private TextView selectedAssetInfo, balanceText;
    private MarketSimulator marketSimulator;
    private List<Asset> assetList;
    private Asset selectedAsset;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_trade, container, false);

        marketSimulator = MarketSimulator.getInstance(requireContext());

        assetSpinner = view.findViewById(R.id.asset_spinner);
        quantityInput = view.findViewById(R.id.quantity_input);
        buyButton = view.findViewById(R.id.buy_button);
        sellButton = view.findViewById(R.id.sell_button);
        selectedAssetInfo = view.findViewById(R.id.selected_asset_info);
        balanceText = view.findViewById(R.id.balance_text);

        updateBalance();

        assetList = new ArrayList<>(marketSimulator.getAssets().values());
        List<String> assetNames = new ArrayList<>();
        for (Asset asset : assetList) {
            assetNames.add(asset.getName() + " (" + asset.getSymbol() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, assetNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        assetSpinner.setAdapter(adapter);

        assetSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAsset = assetList.get(position);
                updateAssetInfo();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedAsset = null;
            }
        });

        buyButton.setOnClickListener(v -> executeBuy());
        sellButton.setOnClickListener(v -> executeSell());

        return view;
    }

    private void updateBalance() {
        balanceText.setText(String.format("Баланс: $%.2f", marketSimulator.getPortfolio().getBalance()));
    }

    private void updateAssetInfo() {
        if (selectedAsset != null) {
            String info = String.format("Тип: %s\nЦена: $%.2f\nРиск: %.0f%%\nИзменение: %+.2f%%",
                    selectedAsset.getType(),
                    selectedAsset.getCurrentPrice(),
                    selectedAsset.getRiskLevel() * 100,
                    selectedAsset.getChangePercent());
            selectedAssetInfo.setText(info);
        }
    }

    private void executeBuy() {
        if (selectedAsset == null) {
            Toast.makeText(getContext(), "Выберите актив", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = quantityInput.getText().toString();
        if (quantityStr.isEmpty()) {
            Toast.makeText(getContext(), "Введите количество", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(quantityStr);
        if (quantity <= 0) {
            Toast.makeText(getContext(), "Количество должно быть больше 0", Toast.LENGTH_SHORT).show();
            return;
        }

        double cost = selectedAsset.getCurrentPrice() * quantity;
        if (cost > marketSimulator.getPortfolio().getBalance()) {
            Toast.makeText(getContext(), "Недостаточно средств!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = marketSimulator.buyAsset(selectedAsset.getId(), quantity);
        if (success) {
            Toast.makeText(getContext(), String.format("Куплено %d %s за $%.2f", quantity, selectedAsset.getSymbol(), cost), Toast.LENGTH_LONG).show();
            updateBalance();
            quantityInput.setText("");
        } else {
            Toast.makeText(getContext(), "Ошибка при покупке", Toast.LENGTH_SHORT).show();
        }
    }

    private void executeSell() {
        if (selectedAsset == null) {
            Toast.makeText(getContext(), "Выберите актив", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = quantityInput.getText().toString();
        if (quantityStr.isEmpty()) {
            Toast.makeText(getContext(), "Введите количество", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(quantityStr);
        if (quantity <= 0) {
            Toast.makeText(getContext(), "Количество должно быть больше 0", Toast.LENGTH_SHORT).show();
            return;
        }

        int currentQuantity = marketSimulator.getPortfolio().getHoldings().getOrDefault(selectedAsset.getId(), 0);
        if (currentQuantity < quantity) {
            Toast.makeText(getContext(), "У вас нет столько активов!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = marketSimulator.sellAsset(selectedAsset.getId(), quantity);
        if (success) {
            double revenue = selectedAsset.getCurrentPrice() * quantity;
            Toast.makeText(getContext(), String.format("Продано %d %s за $%.2f", quantity, selectedAsset.getSymbol(), revenue), Toast.LENGTH_LONG).show();
            updateBalance();
            quantityInput.setText("");
        } else {
            Toast.makeText(getContext(), "Ошибка при продаже", Toast.LENGTH_SHORT).show();
        }
    }
}
