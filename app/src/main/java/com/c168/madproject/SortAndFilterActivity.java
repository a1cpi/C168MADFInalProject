package com.c168.madproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class SortAndFilterActivity extends AppCompatActivity {

    private LinearLayout sortBySection, filterSection;
    private RadioGroup sortByOptions;
    private LinearLayout filterOptions;
    private ImageView sortByArrow, filterArrow;
    private LinearLayout brandsContainer, websitesContainer;
    private CheckBox selectAllBrands, selectAllWebsites;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sort_and_filter);

        sortBySection = findViewById(R.id.sort_by_section);
        filterSection = findViewById(R.id.filter_section);
        sortByOptions = findViewById(R.id.sort_by_options);
        filterOptions = findViewById(R.id.filter_options);
        sortByArrow = findViewById(R.id.sort_by_arrow);
        filterArrow = findViewById(R.id.filter_arrow);
        brandsContainer = findViewById(R.id.brands_container);
        websitesContainer = findViewById(R.id.websites_container);
        selectAllBrands = findViewById(R.id.select_all_brands);
        selectAllWebsites = findViewById(R.id.select_all_websites);

        setupExpandableSection(sortBySection, sortByOptions, sortByArrow);
        setupExpandableSection(filterSection, filterOptions, filterArrow);

        Intent intent = getIntent();
        ArrayList<String> brands = intent.getStringArrayListExtra("brands");
        ArrayList<String> websites = intent.getStringArrayListExtra("websites");
        String selectedSort = intent.getStringExtra("selected_sort");
        ArrayList<String> selectedBrands = intent.getStringArrayListExtra("selected_brands");
        ArrayList<String> selectedWebsites = intent.getStringArrayListExtra("selected_websites");

        if (brands != null) {
            populateCheckBoxes(brandsContainer, brands.toArray(new String[0]), selectedBrands);
        }
        if (websites != null) {
            populateCheckBoxes(websitesContainer, websites.toArray(new String[0]), selectedWebsites);
        }

        if (selectedSort != null) {
            for (int i = 0; i < sortByOptions.getChildCount(); i++) {
                RadioButton radioButton = (RadioButton) sortByOptions.getChildAt(i);
                if (radioButton.getText().toString().equals(selectedSort)) {
                    radioButton.setChecked(true);
                    break;
                }
            }
        }

        selectAllBrands.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setAllCheckBoxes(brandsContainer, isChecked);
        });

        selectAllWebsites.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setAllCheckBoxes(websitesContainer, isChecked);
        });

        String expandSection = intent.getStringExtra("expand_section");
        if (expandSection != null) {
            switch (expandSection) {
                case "sort":
                    expandSection(sortByOptions, sortByArrow);
                    break;
                case "filter":
                    expandSection(filterOptions, filterArrow);
                    break;
            }
        }

        Button cancelButton = findViewById(R.id.cancel_button);
        cancelButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        Button applyButton = findViewById(R.id.apply_button);
        applyButton.setOnClickListener(v -> {
            Intent resultIntent = new Intent();

            int selectedSortId = sortByOptions.getCheckedRadioButtonId();
            if (selectedSortId != -1) {
                RadioButton selectedSortButton = findViewById(selectedSortId);
                resultIntent.putExtra("selected_sort", selectedSortButton.getText().toString());
            }

            resultIntent.putExtra("selected_brands", getSelectedCheckBoxes(brandsContainer));
            resultIntent.putExtra("selected_websites", getSelectedCheckBoxes(websitesContainer));

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    private void setAllCheckBoxes(LinearLayout container, boolean isChecked) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof CheckBox) {
                ((CheckBox) child).setChecked(isChecked);
            }
        }
    }

    private ArrayList<String> getSelectedCheckBoxes(LinearLayout container) {
        ArrayList<String> selected = new ArrayList<>();
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) child;
                if (checkBox.isChecked()) {
                    selected.add(checkBox.getText().toString());
                }
            }
        }
        return selected;
    }

    private void setupExpandableSection(View header, View content, ImageView arrow) {
        header.setOnClickListener(v -> {
            if (content.getVisibility() == View.GONE) {
                expandSection(content, arrow);
            } else {
                collapseSection(content, arrow);
            }
        });
    }

    private void expandSection(View content, ImageView arrow) {
        content.setVisibility(View.VISIBLE);
        arrow.setRotation(180);
    }

    private void collapseSection(View content, ImageView arrow) {
        content.setVisibility(View.GONE);
        arrow.setRotation(0);
    }

    private void populateCheckBoxes(LinearLayout container, String[] items, ArrayList<String> selectedItems) {
        for (String item : items) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(item);
            if (selectedItems != null && selectedItems.contains(item)) {
                checkBox.setChecked(true);
            }
            container.addView(checkBox);
        }
    }
}
