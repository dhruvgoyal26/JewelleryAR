package com.example.jewelleryar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.camera.view.PreviewView;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.core.Preview;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ExperimentalGetImage;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceLandmark;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.concurrent.ExecutionException;
import java.util.ArrayList;
import java.util.List;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.View;
import android.app.Dialog;
import android.view.Window;
import android.view.ViewGroup;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;

@ExperimentalGetImage
public class MainActivity extends AppCompatActivity {

    private PreviewView previewView;
    private OverlayView overlayView;
    private RecyclerView rvFilters;
    private Button btnEstimate;
    private TextView textSelectedJewellery;
    private LinearLayout layoutSelectedInfo;
    private JewelleryItem selectedItem = null;

    // Live Rate Service
    private LiveRateService liveRateService;
    private double currentGoldRate = 7200.0;
    private double currentSilverRate = 88.0;

    // Category tabs
    private TextView tabAll, tabEarrings, tabNecklaces, tabPendants;
    private TextView activeTab;

    // All jewellery items
    private List<JewelleryItem> allItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        previewView = findViewById(R.id.cameraPreview);
        overlayView = findViewById(R.id.overlay);
        rvFilters = findViewById(R.id.rvFilters);
        btnEstimate = findViewById(R.id.btnEstimate);
        textSelectedJewellery = findViewById(R.id.textSelectedJewellery);
        layoutSelectedInfo = findViewById(R.id.layoutSelectedInfo);


        // Category Tabs
        tabAll = findViewById(R.id.tabAll);
        tabEarrings = findViewById(R.id.tabEarrings);
        tabNecklaces = findViewById(R.id.tabNecklaces);
        tabPendants = findViewById(R.id.tabPendants);
        activeTab = tabAll;

        buildItemDatabase();
        setupCategoryTabs();
        showFiltersByCategory("all");
        fetchLiveRates();
        setupBottomNav();

        btnEstimate.setOnClickListener(v -> {
            if (selectedItem != null) {
                showEstimateDialog(selectedItem);
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 100);
        } else {
            startCamera();
        }
    }

    private void buildItemDatabase() {
        // ===== EARRINGS (5) =====
        allItems.add(new JewelleryItem("E1", "Gold Jhumka", R.drawable.gold_earrings, 8.5, 12.0, "Gold", "earring", false)); // Single
        allItems.add(new JewelleryItem("E2", "Kundan Earring", R.drawable.earring_kundan, 10.2, 15.0, "Gold", "earring", true)); // Pair
        allItems.add(new JewelleryItem("E3", "Chandbali", R.drawable.earring_chandbali, 12.0, 14.0, "Gold", "earring", true)); // Pair
        allItems.add(new JewelleryItem("E4", "Gold Bali", R.drawable.earring_hoop, 4.0, 10.0, "Gold", "earring", true)); // Pair
        allItems.add(new JewelleryItem("E5", "Ruby Stud", R.drawable.earring_stud, 3.5, 8.0, "Gold", "earring", true)); // Pair

        // ===== NECKLACES (Full Sets) =====
        allItems.add(new JewelleryItem("N1", "Gold Haar", R.drawable.gold_necklace, 45.0, 12.0, "Gold", "necklace", true));
        allItems.add(new JewelleryItem("N2", "Temple Necklace", R.drawable.necklace_temple, 55.0, 14.0, "Gold", "necklace", true));
        allItems.add(new JewelleryItem("N3", "Kundan Necklace", R.drawable.necklace_kundan, 50.0, 13.0, "Gold", "necklace", true));
        allItems.add(new JewelleryItem("N4", "Rani Necklace", R.drawable.necklace_rani, 65.0, 12.0, "Gold", "necklace", true));
        allItems.add(new JewelleryItem("N5", "Gold Choker", R.drawable.necklace_choker, 35.0, 15.0, "Gold", "necklace", true));

        // ===== PENDANTS (Single Lockets) =====
        allItems.add(new JewelleryItem("P1", "Gold Pendant", R.drawable.short_pendant, 15.0, 12.0, "Gold", "short_necklace", false));
        allItems.add(new JewelleryItem("P2", "Ruby Drop", R.drawable.pendant_ruby, 12.0, 10.0, "Gold", "short_necklace", false));
        allItems.add(new JewelleryItem("P3", "Square Pandal", R.drawable.pendant_square, 10.0, 8.0, "Gold", "short_necklace", false));
        allItems.add(new JewelleryItem("P4", "Long Chain Pendant", R.drawable.pendant_long_chain, 22.0, 8.0, "Gold", "long_necklace", false));
        allItems.add(new JewelleryItem("P5", "Mangalsutra", R.drawable.pendant_mangalsutra, 18.0, 10.0, "Gold", "long_necklace", false));
    }

    private void setupCategoryTabs() {
        View.OnClickListener tabClickListener = v -> {
            resetTabStyle(activeTab);
            activeTab = (TextView) v;
            setActiveTabStyle(activeTab);

            String tag = "";
            if (v.getId() == R.id.tabAll) tag = "all";
            else if (v.getId() == R.id.tabEarrings) tag = "earring";
            else if (v.getId() == R.id.tabNecklaces) tag = "necklace";
            else if (v.getId() == R.id.tabPendants) tag = "pendant";
            showFiltersByCategory(tag);
        };

        tabAll.setOnClickListener(tabClickListener);
        tabEarrings.setOnClickListener(tabClickListener);
        tabNecklaces.setOnClickListener(tabClickListener);
        tabPendants.setOnClickListener(tabClickListener);
    }

    private void resetTabStyle(TextView tab) {
        tab.setTextColor(Color.parseColor("#FFF8E1"));
        tab.setBackgroundColor(Color.TRANSPARENT);
        tab.setTypeface(null, Typeface.NORMAL);
    }

    private void setActiveTabStyle(TextView tab) {
        tab.setTextColor(Color.parseColor("#FFFFFF"));
        tab.setBackgroundResource(R.drawable.bg_tab_active);
        tab.setTypeface(null, Typeface.BOLD);
    }

    private void showFiltersByCategory(String category) {
        List<JewelleryItem> filtered = new ArrayList<>();

        if ("all".equals(category)) {
            filtered.addAll(allItems);
        } else {
            for (JewelleryItem item : allItems) {
                String cat = item.getCategory();
                if (category.equals("earring") && "earring".equalsIgnoreCase(cat)) {
                    filtered.add(item);
                } else if (category.equals("necklace") && "necklace".equalsIgnoreCase(cat)) {
                    filtered.add(item);
                } else if (category.equals("pendant") &&
                        ("short_necklace".equalsIgnoreCase(cat) || "long_necklace".equalsIgnoreCase(cat))) {
                    filtered.add(item);
                }
            }
        }

        FilterAdapter adapter = new FilterAdapter(filtered, item -> {
            selectedItem = item;
            textSelectedJewellery.setText(item.getName());
            layoutSelectedInfo.setVisibility(View.VISIBLE);
            overlayView.setSelectedJewellery(item.getImageResId(), item.getCategory(), item.isPair());
        });

        rvFilters.setLayoutManager(new GridLayoutManager(this, 5));
        rvFilters.setAdapter(adapter);
    }

    private void fetchLiveRates() {
        liveRateService = new LiveRateService();
        liveRateService.fetchLiveRates(new LiveRateService.RateCallback() {
            @Override
            public void onRatesUpdated(double goldRate, double silverRate) {
                currentGoldRate = goldRate;
                currentSilverRate = silverRate;
            }

            @Override
            public void onError(String message) {
                Log.e("LiveRate", "Error: " + message);
            }
        });
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_camera);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_liverate) {
                startActivity(new Intent(this, LiveRatesActivity.class));
                return true;
            } else if (id == R.id.nav_camera) {
                return true;
            } else if (id == R.id.nav_shop) {
                startActivity(new Intent(this, ShopLocationActivity.class));
                return true;
            } else if (id == R.id.nav_contact) {
                startActivity(new Intent(this, ContactUsActivity.class));
                return true;
            }
            return false;
        });
    }

    @ExperimentalGetImage
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;

                FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                        .build();
                FaceDetector detector = FaceDetection.getClient(options);

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), imageProxy -> {
                    if (imageProxy.getImage() != null) {
                        InputImage image = InputImage.fromMediaImage(
                                imageProxy.getImage(),
                                imageProxy.getImageInfo().getRotationDegrees());

                        detector.process(image)
                                .addOnSuccessListener(faces -> {
                                    for (Face face : faces) {
                                        float faceLeft = face.getBoundingBox().left;
                                        float faceRight = face.getBoundingBox().right;
                                        float faceTop = face.getBoundingBox().top;
                                        float faceBottom = face.getBoundingBox().bottom;

                                        int rotation = imageProxy.getImageInfo().getRotationDegrees();
                                        boolean isImageFlipped = rotation == 90 || rotation == 270;
                                        float imageWidth = isImageFlipped ? image.getHeight() : image.getWidth();
                                        float imageHeight = isImageFlipped ? image.getWidth() : image.getHeight();

                                        float viewWidth = previewView.getWidth();
                                        float viewHeight = previewView.getHeight();

                                        float scaleX = viewWidth / imageWidth;
                                        float scaleY = viewHeight / imageHeight;
                                        float scale = Math.max(scaleX, scaleY);

                                        float scaledImageWidth = imageWidth * scale;
                                        float scaledImageHeight = imageHeight * scale;
                                        float offsetX = (viewWidth - scaledImageWidth) / 2.0f;
                                        float offsetY = (viewHeight - scaledImageHeight) / 2.0f;

                                        FaceLandmark leftEar = face.getLandmark(FaceLandmark.LEFT_EAR);
                                        FaceLandmark rightEar = face.getLandmark(FaceLandmark.RIGHT_EAR);
                                        FaceLandmark mouthBottom = face.getLandmark(FaceLandmark.MOUTH_BOTTOM);

                                        float leftEarX = -1, earY = -1, rightEarX = -1;
                                        float neckX = -1, neckY = -1;

                                        if (leftEar != null && rightEar != null) {
                                            leftEarX = leftEar.getPosition().x;
                                            rightEarX = rightEar.getPosition().x;
                                            earY = (leftEar.getPosition().y + rightEar.getPosition().y) / 2.0f;

                                            leftEarX = (leftEarX * scale) + offsetX;
                                            rightEarX = (rightEarX * scale) + offsetX;
                                            earY = (earY * scale) + offsetY;

                                            leftEarX = viewWidth - leftEarX;
                                            rightEarX = viewWidth - rightEarX;

                                            float temp = leftEarX;
                                            leftEarX = rightEarX;
                                            rightEarX = temp;
                                        }

                                        if (mouthBottom != null) {
                                            float faceHeight = faceBottom - faceTop;
                                            neckX = (faceLeft + faceRight) / 2.0f;
                                            neckY = mouthBottom.getPosition().y + (faceHeight * 0.50f);

                                            neckX = (neckX * scale) + offsetX;
                                            neckY = (neckY * scale) + offsetY;
                                            neckX = viewWidth - neckX;
                                        } else {
                                            neckX = face.getBoundingBox().centerX();
                                            neckY = faceBottom + (faceBottom - faceTop) * 0.05f;
                                            neckX = (neckX * scale) + offsetX;
                                            neckY = (neckY * scale) + offsetY;
                                            neckX = viewWidth - neckX;
                                        }

                                        float scaledFaceWidth = (faceRight - faceLeft) * scale;
                                        overlayView.updateCoordinates(leftEarX, earY, rightEarX, earY, neckX, neckY, scaledFaceWidth);
                                    }
                                })
                                .addOnFailureListener(e -> Log.e("Face", "Detection failed: " + e.getMessage()))
                                .addOnCompleteListener(task -> imageProxy.close());
                    } else {
                        imageProxy.close();
                    }
                });

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Log.e("Camera", "Failed: " + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            }
        }
    }

    private void showEstimateDialog(JewelleryItem item) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_estimate);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView textItemName = dialog.findViewById(R.id.textItemName);
        TextView textWeight = dialog.findViewById(R.id.textWeight);
        TextView textLiveRateLabel = dialog.findViewById(R.id.textLiveRateLabel);
        TextView textLiveRate = dialog.findViewById(R.id.textLiveRate);
        TextView textMakingCharges = dialog.findViewById(R.id.textMakingCharges);
        TextView textTotalPrice = dialog.findViewById(R.id.textTotalPrice);
        Button btnEnquire = dialog.findViewById(R.id.btnEnquire);

        double rateToUse = (item.getMetalType() != null && item.getMetalType().equalsIgnoreCase("Silver"))
                ? currentSilverRate : currentGoldRate;

        textItemName.setText(item.getName());
        textWeight.setText(String.format("%.1f g", item.getWeightInGrams()));

        String metalLabel = (item.getMetalType() != null) ? item.getMetalType() : "Gold";
        textLiveRateLabel.setText(String.format("%s Rate (per g)", metalLabel));
        textLiveRate.setText(String.format("₹%.0f", rateToUse));

        double makingChargeValue = (item.getWeightInGrams() * rateToUse) * (item.getMakingChargePercentage() / 100.0);
        textMakingCharges.setText(String.format("₹%.0f (%.0f%%)", makingChargeValue, item.getMakingChargePercentage()));

        double total = (item.getWeightInGrams() * rateToUse) + makingChargeValue;
        textTotalPrice.setText(String.format("₹%,.0f", total));

        btnEnquire.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, ContactUsActivity.class));
        });

        dialog.show();
    }
}