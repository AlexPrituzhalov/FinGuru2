package it.school.finguru;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import it.school.finguru.ui.MarketFragment;
import it.school.finguru.ui.PortfolioFragment;
import it.school.finguru.ui.TradeFragment;
import it.school.finguru.utils.MarketSimulator;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private TextView toolbarTitle;
    private MarketSimulator marketSimulator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        marketSimulator = MarketSimulator.getInstance(this);

        toolbarTitle = findViewById(R.id.toolbar_title);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_market) {
                selectedFragment = new MarketFragment();
                toolbarTitle.setText("Рынок");
            } else if (itemId == R.id.nav_portfolio) {
                selectedFragment = new PortfolioFragment();
                toolbarTitle.setText("Портфель");
            } else if (itemId == R.id.nav_trade) {
                selectedFragment = new TradeFragment();
                toolbarTitle.setText("Торговля");
            }

            if (selectedFragment != null) {
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragment_container, selectedFragment);
                transaction.commit();
            }
            return true;
        });

        // Load default fragment
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_market);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        marketSimulator.updatePrices();
    }
}