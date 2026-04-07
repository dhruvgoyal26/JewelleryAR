package com.example.jewelleryar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ShopLocationActivity extends AppCompatActivity {

    private static final String MAPS_LINK = "https://maps.app.goo.gl/HFfVhRVeHV22oJ2a6";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_location);

        Button btnOpenMaps = findViewById(R.id.btnOpenMaps);

        btnOpenMaps.setOnClickListener(v -> {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MAPS_LINK)));
        });

        // Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_shop);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_liverate) {
                startActivity(new Intent(this, LiveRatesActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_camera) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_contact) {
                startActivity(new Intent(this, ContactUsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_shop) {
                return true;
            }
            return false;
        });
    }
}
