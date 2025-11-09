package com.c168.madproject;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ViewHolder> {

    private final Context context;
    private List<ShoppingItem> shoppingItems;
    private Profile userProfile;
    private Map<String, Map<String, Map<String, Map<String, Double>>>> sizeCharts;

    public ShoppingAdapter(Context context, List<ShoppingItem> shoppingItems) {
        this.context = context;
        this.shoppingItems = shoppingItems;
        loadUserProfile();
        loadSizeCharts();
    }

    private void loadUserProfile() {
        AppDatabase db = AppDatabase.getDatabase(context.getApplicationContext());
        ProfileDao profileDao = db.profileDao();
        new Thread(() -> {
            List<Profile> profiles = profileDao.getAllProfiles();
            if (profiles != null && !profiles.isEmpty()) {
                userProfile = profiles.get(0);
            }
        }).start();
    }

    private void loadSizeCharts() {
        new Thread(() -> {
            try {
                AssetManager assetManager = context.getAssets();
                InputStream inputStream = assetManager.open("size_charts.json");
                InputStreamReader reader = new InputStreamReader(inputStream);
                Type type = new TypeToken<Map<String, Map<String, Map<String, Map<String, Double>>>>>() {}.getType();
                sizeCharts = new Gson().fromJson(reader, type);
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> notifyDataSetChanged());
                }
            } catch (IOException e) {
                e.printStackTrace();
                sizeCharts = null;
            }
        }).start();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = shoppingItems.get(position);
        holder.brandName.setText(item.getSource());
        holder.productName.setText(item.getTitle());
        holder.productPrice.setText(item.getPrice());

        String recommendedSize = getRecommendation(item.getSource(), item.getTitle(), "women"); // Assuming female user for now
        holder.recommendedSize.setText(recommendedSize);

        Glide.with(context).load(item.getThumbnail()).into(holder.productImage);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductActivity.class);
            intent.putExtra("PRODUCT_TITLE", item.getTitle());
            intent.putExtra("PRODUCT_PRICE", item.getPrice());
            intent.putExtra("PRODUCT_IMAGE_URL", item.getThumbnail());
            intent.putExtra("PRODUCT_SOURCE", item.getSource());
            intent.putExtra("PRODUCT_URL", item.getLink());
            intent.putStringArrayListExtra("PRODUCT_IMAGES", (ArrayList<String>) item.getImages());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return shoppingItems.size();
    }

    public void updateList(List<ShoppingItem> newList) {
        shoppingItems = newList;
        notifyDataSetChanged();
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
                if (userProfile.footLength != 0 && footLength != null && userProfile.footLength > footLength) {
                    matches = false;
                }
            } else {
                Double bust = measurements.get("bust");
                Double waist = measurements.get("waist");
                Double hips = measurements.get("hips");

                if ((userProfile.bust != 0 && bust != null && userProfile.bust > bust) ||
                        (userProfile.waist != 0 && waist != null && userProfile.waist > waist) ||
                        (userProfile.hips != 0 && hips != null && userProfile.hips > hips)) {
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

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView brandName;
        TextView productName;
        TextView productPrice;
        TextView recommendedSize;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.iv_product_image);
            brandName = itemView.findViewById(R.id.tv_brand_name);
            productName = itemView.findViewById(R.id.tv_product_name);
            productPrice = itemView.findViewById(R.id.tv_product_price);
            recommendedSize = itemView.findViewById(R.id.tv_recommended_size);
        }
    }
}
