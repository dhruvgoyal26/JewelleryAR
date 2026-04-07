package com.example.jewelleryar;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

public class LiveRateService {

    private static final String TAG = "LiveRateService";

    public LiveRateService() {
        // Default constructor
    }

    // Static rates from provided image
    // Gold 99.50 = 158500 (per 10g) -> 15850.0 per gram
    // Silver 99.99 = 263000 -> 263.0 per gram (assuming per kg for silver) 
    // Note: Estimation logic uses per gram.
    private static final double STATIC_GOLD_RATE_PER_G = 15850.0;
    private static final double STATIC_SILVER_RATE_PER_G = 263.0; 

    private double goldRatePerGram = STATIC_GOLD_RATE_PER_G;
    private double silverRatePerGram = STATIC_SILVER_RATE_PER_G;

    // USD/Oz rates and exchange rates from image
    private double goldUsdPerOz = 5018.10;
    private double goldUsdPerGram = goldUsdPerOz / 31.1035;
    private double silverUsdPerOz = 80.58;
    private double silverUsdPerGram = silverUsdPerOz / 31.1035;
    private double usdToInrRate = 92.49;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface RateCallback {
        void onRatesUpdated(double goldRate, double silverRate);
        default void onFullRatesUpdated(double goldRate, double silverRate,
                double goldUsdOz, double goldUsdGram, double silverUsdOz, double silverUsdGram, double usdToInr) {
            onRatesUpdated(goldRate, silverRate);
        }
        void onError(String message);
    }

    public void fetchLiveRates(RateCallback callback) {
        // Return static data immediately without network call
        mainHandler.post(() -> {
            callback.onFullRatesUpdated(
                goldRatePerGram, silverRatePerGram,
                goldUsdPerOz, goldUsdPerGram, silverUsdPerOz, silverUsdPerGram, usdToInrRate);
        });
    }

    public double getGoldRate() {
        return goldRatePerGram;
    }

    public double getSilverRate() {
        return silverRatePerGram;
    }
}
