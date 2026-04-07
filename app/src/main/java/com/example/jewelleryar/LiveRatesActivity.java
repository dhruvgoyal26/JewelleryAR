package com.example.jewelleryar;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Random;

public class LiveRatesActivity extends AppCompatActivity {

    private TextView textGoldProduct, textSilverProduct;
    private final Handler updateHandler = new Handler();
    private final Random random = new Random();

    // Store base values
    private final double[][] futureBase = {
        {158345, 158400}, // Gold
        {259150, 259800}, // Silver
        {163108, 163401}, // Gold Next
        {265765, 266647}  // Silver Next
    };

    private final double[][] spotBase = {
        {5018.10, 5019.95}, // Gold $
        {80.58, 80.65},     // Silver $
        {92.49, 92.54}      // INR $
    };

    // Store current (fluctuated) values to compare in the next tick
    private final double[][] currentFuture = new double[4][2];
    private final double[][] currentSpot = new double[3][2];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_rates);

        textGoldProduct = findViewById(R.id.textGoldProduct);
        textSilverProduct = findViewById(R.id.textSilverProduct);

        // Initialize current values with base
        for(int i=0; i<4; i++) {
            currentFuture[i][0] = futureBase[i][0];
            currentFuture[i][1] = futureBase[i][1];
        }
        for(int i=0; i<3; i++) {
            currentSpot[i][0] = spotBase[i][0];
            currentSpot[i][1] = spotBase[i][1];
        }

        // Start marquee ticker
        TextView textTicker = findViewById(R.id.textTicker);
        textTicker.setHorizontallyScrolling(true);
        textTicker.postDelayed(() -> textTicker.setSelected(true), 500);

        // Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_liverate);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_camera) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_shop) {
                startActivity(new Intent(this, ShopLocationActivity.class));
                return true;
            } else if (id == R.id.nav_contact) {
                startActivity(new Intent(this, ContactUsActivity.class));
                return true;
            }
            return id == R.id.nav_liverate;
        });

        startLiveUpdates();
    }

    private final Runnable liveUpdateRunnable = new Runnable() {
        @Override
        public void run() {
            updateFluctuatingRates();
            updateHandler.postDelayed(this, 1000); // Repeat every second
        }
    };

    private void startLiveUpdates() {
        updateHandler.post(liveUpdateRunnable);
    }

    private void updateFluctuatingRates() {
        // PRODUCT
        textGoldProduct.setText(String.valueOf(158500 + random.nextInt(5)));
        textSilverProduct.setText(String.valueOf(263000 + random.nextInt(10)));

        // FUTURE
        updateRowWithTrend(findViewById(R.id.rowGoldFuture), "GOLD", 0, currentFuture, futureBase[0], 160673, 157540, 50, false);
        updateRowWithTrend(findViewById(R.id.rowSilverFuture), "SILVER", 1, currentFuture, futureBase[1], 269186, 254474, 100, false);
        updateRowWithTrend(findViewById(R.id.rowGoldNextFuture), "GOLD Next", 2, currentFuture, futureBase[2], 165268, 162502, 50, false);
        updateRowWithTrend(findViewById(R.id.rowSilverNextFuture), "SILVER Next", 3, currentFuture, futureBase[3], 275648, 261982, 100, false);

        // SPOT
        updateRowWithTrend(findViewById(R.id.rowGoldSpot), "GOLD $", 0, currentSpot, spotBase[0], 5128.43, 5009.84, 1.0, true);
        updateRowWithTrend(findViewById(R.id.rowSilverSpot), "SILVER $", 1, currentSpot, spotBase[1], 85.45, 79.46, 0.05, true);
        updateRowWithTrend(findViewById(R.id.rowInrSpot), "INR $", 2, currentSpot, spotBase[2], 92.53, 92.26, 0.02, true);
    }

    private void updateRowWithTrend(View row, String label, int index, double[][] currentArray, double[] base, 
                                   double high, double low, double maxVar, boolean isUsd) {
        if (row == null) return;

        double prevBid = currentArray[index][0];
        double prevAsk = currentArray[index][1];

        // New values
        double newBid = base[0] + (random.nextDouble() * 2 - 1) * maxVar;
        double newAsk = base[1] + (random.nextDouble() * 2 - 1) * maxVar;
        
        // Update storage
        currentArray[index][0] = newBid;
        currentArray[index][1] = newAsk;

        TextView textLabel = row.findViewById(R.id.textLabel);
        textLabel.setText(label);
        
        TextView tvBid = row.findViewById(R.id.textBid);
        TextView tvAsk = row.findViewById(R.id.textAsk);
        View indBid = row.findViewById(R.id.indicatorBid);
        View indAsk = row.findViewById(R.id.indicatorAsk);

        if (isUsd) {
            tvBid.setText(String.format("%.2f", newBid));
            tvAsk.setText(String.format("%.2f", newAsk));
        } else {
            tvBid.setText(String.valueOf((int)newBid));
            tvAsk.setText(String.valueOf((int)newAsk));
        }

        updateIndicator(indBid, newBid, prevBid);
        updateIndicator(indAsk, newAsk, prevAsk);

        ((TextView) row.findViewById(R.id.textHigh)).setText(String.format(isUsd ? "%.2f" : "%.0f", high));
        ((TextView) row.findViewById(R.id.textLow)).setText(String.format(isUsd ? "%.2f" : "%.0f", low));
        
        if (label.contains("$")) {
            textLabel.setTextColor(Color.BLACK);
        }
    }

    private void updateIndicator(View indicator, double newValue, double oldValue) {
        if (indicator == null) return;
        if (newValue > oldValue) {
            indicator.setVisibility(View.VISIBLE);
            indicator.setBackgroundColor(Color.GREEN);
        } else if (newValue < oldValue) {
            indicator.setVisibility(View.VISIBLE);
            indicator.setBackgroundColor(Color.RED);
        } else {
            indicator.setVisibility(View.INVISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        updateHandler.removeCallbacks(liveUpdateRunnable);
    }
}
