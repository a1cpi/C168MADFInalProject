package com.c168.madproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShoppingActivity extends BaseActivity {

    private static final int SORT_FILTER_REQUEST_CODE = 1;
    private ShoppingAdapter adapter;
    private RecyclerView recyclerView;
    private static final String TAG = "ShoppingActivity";

    private FloatingActionButton fabMain;
    private ExtendedFloatingActionButton fabSort, fabFilter;
    private LinearLayout fabMenu;
    private boolean isFabMenuOpen = false;

    private List<ShoppingItem> allShoppingItems = new ArrayList<>();
    private ArrayList<String> brands = new ArrayList<>();
    private ArrayList<String> websites = new ArrayList<>();
    private String lastSelectedSort;
    private ArrayList<String> lastSelectedBrands = new ArrayList<>();
    private ArrayList<String> lastSelectedWebsites = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shopping_ui);
        Log.d(TAG, "onCreate: Starting ShoppingActivity.");

        String query = getIntent().getStringExtra("SEARCH_QUERY");
        if (query == null) {
            query = ""; // Default to empty string if no query is provided
            Log.w(TAG, "No search query provided in Intent, defaulting to empty string.");
        }
        String clothingQuery = query + " clothing";

        String countryCode = "in";
        String languageCode = "en";
        String currencyCode = "INR";

        recyclerView = findViewById(R.id.rv_products);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ShoppingAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        fabMain = findViewById(R.id.fab_main);
        fabMenu = findViewById(R.id.fab_menu);
        fabSort = findViewById(R.id.fab_sort);
        fabFilter = findViewById(R.id.fab_filter);

        ImageView searchIcon = findViewById(R.id.search_icon);
        searchIcon.setOnClickListener(v -> {
            Intent intent = new Intent(ShoppingActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        fabMain.setOnClickListener(v -> {
            if (isFabMenuOpen) {
                closeFabMenu();
            } else {
                openFabMenu();
            }
        });

        fabSort.setOnClickListener(v -> openSortAndFilter("sort"));
        fabFilter.setOnClickListener(v -> openSortAndFilter("filter"));

        SerpApi serpApi = RetrofitClient.getClient("https://serpapi.com/").create(SerpApi.class);
        serpApi.searchShopping(clothingQuery, countryCode, languageCode, currencyCode, BuildConfig.SEARCH_API_KEY).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "API Response: " + response.body().toString());
                    Toast.makeText(ShoppingActivity.this, "API Connected Successfully", Toast.LENGTH_SHORT).show();
                    JsonArray shoppingResults = response.body().getAsJsonArray("shopping_results");
                    if (shoppingResults != null) {
                        Gson gson = new Gson();
                        allShoppingItems.clear();
                        for (JsonElement element : shoppingResults) {
                            try {
                                ShoppingItem item = gson.fromJson(element, ShoppingItem.class);
                                allShoppingItems.add(item);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing ShoppingItem: " + e.getMessage());
                                // Optionally, show a toast or handle the malformed item gracefully
                            }
                        }

                        HashSet<String> brandSet = new HashSet<>();
                        HashSet<String> websiteSet = new HashSet<>();
                        for (ShoppingItem item : allShoppingItems) {
                            if (item.getSource() != null && !item.getSource().isEmpty()) {
                                brandSet.add(item.getSource());
                                websiteSet.add(item.getSource());
                            }
                        }
                        brands.clear();
                        brands.addAll(brandSet);
                        websites.clear();
                        websites.addAll(websiteSet);

                        adapter.updateList(new ArrayList<>(allShoppingItems));
                    } else {
                        Log.e(TAG, "API Response 'shopping_results' is null or not a JsonArray.");
                        Toast.makeText(ShoppingActivity.this, "No shopping results found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorBody = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBody = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body: " + e.getMessage());
                    }
                    Log.e(TAG, "API Connection Error. Code: " + response.code() + ", Message: " + response.message() + ", Error Body: " + errorBody);
                    Toast.makeText(ShoppingActivity.this, "API Connection Error: " + response.message(), Toast.LENGTH_LONG).show();
                    // Handle error
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Log.e(TAG, "API Connection Failed: " + t.getMessage(), t);
                Toast.makeText(ShoppingActivity.this, "API Connection Failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                // Handle failure
            }
        });
    }

    private void openSortAndFilter(String section) {
        Intent intent = new Intent(ShoppingActivity.this, SortAndFilterActivity.class);
        intent.putExtra("expand_section", section);
        intent.putStringArrayListExtra("brands", brands);
        intent.putStringArrayListExtra("websites", websites);
        intent.putExtra("selected_sort", lastSelectedSort);
        intent.putStringArrayListExtra("selected_brands", lastSelectedBrands);
        intent.putStringArrayListExtra("selected_websites", lastSelectedWebsites);
        startActivityForResult(intent, SORT_FILTER_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SORT_FILTER_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            lastSelectedSort = data.getStringExtra("selected_sort");
            lastSelectedBrands = data.getStringArrayListExtra("selected_brands");
            lastSelectedWebsites = data.getStringArrayListExtra("selected_websites");

            applyFiltersAndSorting(lastSelectedSort, lastSelectedBrands, lastSelectedWebsites);
        }
    }

    private double parsePrice(String price) {
        if (price == null || price.isEmpty()) {
            return 0.0;
        }
        try {
            // Remove currency symbols, commas, and whitespace
            String cleanPrice = price.replaceAll("[^0-9.]", "");
            return Double.parseDouble(cleanPrice);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error parsing price: " + price + " - " + e.getMessage());
            return 0.0;
        }
    }

    private void applyFiltersAndSorting(String sort, ArrayList<String> brands, ArrayList<String> websites) {
        List<ShoppingItem> filteredList = new ArrayList<>(allShoppingItems);

        if (brands != null && !brands.isEmpty()) {
            filteredList = filteredList.stream()
                    .filter(item -> brands.contains(item.getSource()))
                    .collect(Collectors.toList());
        }

        if (websites != null && !websites.isEmpty()) {
            filteredList = filteredList.stream()
                    .filter(item -> websites.contains(item.getSource()))
                    .collect(Collectors.toList());
        }

        if (sort != null) {
            switch (sort) {
                case "High to Low":
                    Collections.sort(filteredList, (o1, o2) -> Double.compare(parsePrice(o2.getPrice()), parsePrice(o1.getPrice())));
                    break;
                case "Low to High":
                    Collections.sort(filteredList, (o1, o2) -> Double.compare(parsePrice(o1.getPrice()), parsePrice(o2.getPrice())));
                    break;
                case "Discount (High to Low)":
                    // Placeholder for discount sorting
                    break;
            }
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No products match the selected filters.", Toast.LENGTH_SHORT).show();
        }

        adapter.updateList(filteredList);
    }

    private void openFabMenu() {
        isFabMenuOpen = true;
        fabMain.animate().rotation(45f);
        fabMenu.setVisibility(View.VISIBLE);
        fabFilter.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200).setStartDelay(100).start();
        fabSort.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200).setStartDelay(150).start();
        fabSort.extend();
        fabFilter.extend();
    }

    private void closeFabMenu() {
        isFabMenuOpen = false;
        fabMain.animate().rotation(0f);
        fabSort.animate().alpha(0f).scaleX(0f).scaleY(0f).setDuration(200).setStartDelay(0).start();
        fabFilter.animate().alpha(0f).scaleX(0f).scaleY(0f).setDuration(200).setStartDelay(50).withEndAction(() -> fabMenu.setVisibility(View.GONE)).start();
        fabSort.shrink();
        fabFilter.shrink();
    }
}
