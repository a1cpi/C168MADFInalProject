package com.c168.madproject;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        View searchBar = findViewById(R.id.search_bar_container);
        if (searchBar != null) {
            searchBar.setOnClickListener(v -> {
                Intent intent = new Intent(this, SearchActivity.class);
                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(this, v, "search_bar");
                startActivity(intent, options.toBundle());
            });
        }
    }
}
