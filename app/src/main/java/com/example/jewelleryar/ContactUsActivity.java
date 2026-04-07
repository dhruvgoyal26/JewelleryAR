package com.example.jewelleryar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ContactUsActivity extends AppCompatActivity {

    private static final String PHONE_NUMBER = "+919368332547";
    private static final String WHATSAPP_NUMBER = "+919368332547";
    private static final String EMAIL = "dhruvagarwalgoyal@gmail.com";
    private static final String INSTAGRAM_URL = "https://www.instagram.com/ana.ndjewellers";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        Button btnCall = findViewById(R.id.btnCall);
        android.view.View btnWhatsApp = findViewById(R.id.btnWhatsApp);
        Button btnEmail = findViewById(R.id.btnEmail);
        android.view.View btnInstagram = findViewById(R.id.btnInstagram);

        btnCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + PHONE_NUMBER));
            startActivity(callIntent);
        });

        btnWhatsApp.setOnClickListener(v -> {
            String url = "https://wa.me/" + WHATSAPP_NUMBER.replace("+", "") +
                    "?text=" + Uri.encode("Hello! I am interested in your jewellery.");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        });

        btnEmail.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + EMAIL));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Jewellery Enquiry");
            startActivity(emailIntent);
        });

        btnInstagram.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_URL))));

        // Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_contact);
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
            } else if (id == R.id.nav_shop) {
                startActivity(new Intent(this, ShopLocationActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_contact) {
                return true;
            }
            return false;
        });
    }
}
