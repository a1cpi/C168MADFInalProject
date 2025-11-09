package com.c168.madproject;

import android.content.res.AssetManager;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class ProductActivity extends BaseActivity implements ThumbnailAdapter.OnThumbnailClickListener {

    private ImageView productImageView;
    private Profile userProfile;
    private Map<String, Map<String, Map<String, Map<String, Double>>>> sizeCharts;
    private WebView webView;
    private FrameLayout webViewContainer;
    private LinearLayout productDetailsContainer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.product_page);

        loadUserProfile();
        loadSizeCharts();

        // Get data from intent
        String productTitle = getIntent().getStringExtra("PRODUCT_TITLE");
        String productPrice = getIntent().getStringExtra("PRODUCT_PRICE");
        String productImageUrl = getIntent().getStringExtra("PRODUCT_IMAGE_URL");
        String productSource = getIntent().getStringExtra("PRODUCT_SOURCE");
        List<String> productImages = getIntent().getStringArrayListExtra("PRODUCT_IMAGES");
        String productUrl = getIntent().getStringExtra("PRODUCT_URL");

        // Find views
        productImageView = findViewById(R.id.iv_product_image);
        TextView brandNameTextView = findViewById(R.id.tv_brand_name);
        TextView productNameTextView = findViewById(R.id.tv_product_name);
        TextView productPriceTextView = findViewById(R.id.tv_product_price);
        RecyclerView thumbnailsRecyclerView = findViewById(R.id.rv_thumbnails);
        Button goToStoreButton = findViewById(R.id.btn_go_to_store);
        webView = findViewById(R.id.webview);
        webViewContainer = findViewById(R.id.webview_container);
        productDetailsContainer = findViewById(R.id.product_details_container);
        FloatingActionButton backToProductButton = findViewById(R.id.btn_back_to_product);

        // Set data to views
        brandNameTextView.setText(productSource);
        productNameTextView.setText(productTitle);
        productPriceTextView.setText(productPrice);

        Glide.with(this).load(productImageUrl).into(productImageView);

        if (productImages != null && !productImages.isEmpty()) {
            ThumbnailAdapter thumbnailAdapter = new ThumbnailAdapter(this, productImages, this);
            thumbnailsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            thumbnailsRecyclerView.setAdapter(thumbnailAdapter);
        }

        webView.setWebViewClient(new WebViewClient());

        goToStoreButton.setOnClickListener(v -> {
            if (productUrl != null && !productUrl.isEmpty()) {
                webView.loadUrl(productUrl);
                productDetailsContainer.setVisibility(View.GONE);
                webViewContainer.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(this, "Product URL not available", Toast.LENGTH_SHORT).show();
            }
        });

        backToProductButton.setOnClickListener(v -> {
            productDetailsContainer.setVisibility(View.VISIBLE);
            webViewContainer.setVisibility(View.GONE);
        });
    }

    @Override
    public void onBackPressed() {
        if (webViewContainer.getVisibility() == View.VISIBLE) {
            productDetailsContainer.setVisibility(View.VISIBLE);
            webViewContainer.setVisibility(View.GONE);
        } else {
            super.onBackPressed();
        }
    }

    private void loadUserProfile() {
        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
        ProfileDao profileDao = db.profileDao();
        new Thread(() -> {
            List<Profile> profiles = profileDao.getAllProfiles();
            if (profiles != null && !profiles.isEmpty()) {
                userProfile = profiles.get(0);
                updateRecommendation();
            }
        }).start();
    }

    private void loadSizeCharts() {
        new Thread(() -> {
            try {
                AssetManager assetManager = getAssets();
                InputStream inputStream = assetManager.open("size_charts.json");
                InputStreamReader reader = new InputStreamReader(inputStream);
                Type type = new TypeToken<Map<String, Map<String, Map<String, Map<String, Double>>>>>() {}.getType();
                sizeCharts = new Gson().fromJson(reader, type);
                updateRecommendation();
            } catch (IOException e) {
                e.printStackTrace();
                sizeCharts = null;
            }
        }).start();
    }

    private void updateRecommendation() {
        if (userProfile != null && sizeCharts != null) {
            runOnUiThread(() -> {
                TextView recommendedSizeTextView = findViewById(R.id.tv_recommended_size);
                String productSource = getIntent().getStringExtra("PRODUCT_SOURCE");
                String productTitle = getIntent().getStringExtra("PRODUCT_TITLE");
                String recommendedSize = getRecommendation(productSource, productTitle, "women"); // Assuming female user for now
                recommendedSizeTextView.setText(recommendedSize);
            });
        }
    }


    private String getRecommendation(String productSource, String productTitle, String gender) {
        if (userProfile == null) {
            return "Enter measurements for recommendations";
        }

        if (sizeCharts == null) {
            return "Loading recommendations...";
        }

        String brand = findBrandAlias(productSource);
        if (!sizeCharts.containsKey(brand)) {
            return "Size chart unavailable";
        }

        Map<String, Map<String, Map<String, Double>>> brandCategories = sizeCharts.get(brand);
        if (brandCategories == null) {
            return "Size chart unavailable";
        }

        String category = productTitle.toLowerCase().contains("shoe") || productTitle.toLowerCase().contains("sneaker") ? "footwear_" + gender : gender;

        if (!brandCategories.containsKey(category) && brandCategories.containsKey("unisex")) {
            category = "unisex";
        } else if (!brandCategories.containsKey(category)) {
            return "Size chart for this category unavailable";
        }

        Map<String, Map<String, Double>> categorySizeChart = brandCategories.get(category);
        if (categorySizeChart == null) {
            return "Size chart unavailable";
        }

        for (Map.Entry<String, Map<String, Double>> entry : categorySizeChart.entrySet()) {
            String size = entry.getKey();
            Map<String, Double> measurements = entry.getValue();
            if (measurements == null) continue;

            boolean matches = true;
            if (category.startsWith("footwear")) {
                Double footLength = measurements.get("footLength");
                if (footLength != null && userProfile.footLength > footLength) {
                    matches = false;
                }
            } else {
                Double bust = measurements.get("bust");
                Double waist = measurements.get("waist");
                Double hips = measurements.get("hips");

                if ((bust != null && userProfile.bust > bust) ||
                    (waist != null && userProfile.waist > waist) ||
                    (hips != null && userProfile.hips > hips)) {
                    matches = false;
                }
            }

            if (matches) {
                return "Size " + size + " recommended";
            }
        }

        return "Size not available";
    }

    private String findBrandAlias(String brand) {
        if (sizeCharts.containsKey(brand)) {
            return brand;
        }
        for (String key : sizeCharts.keySet()) {
            if (brand.toLowerCase().contains(key.toLowerCase())) {
                return key;
            }
        }
        return brand;
    }

    @Override
    public void onThumbnailClick(String imageUrl) {
        Glide.with(this).load(imageUrl).into(productImageView);
    }
}
