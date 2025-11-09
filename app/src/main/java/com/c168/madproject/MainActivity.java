package com.c168.madproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button addEditMeasurementsButton = findViewById(R.id.addEditMeasurementsButton);
        addEditMeasurementsButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserProfilesActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String selectedProfileName = prefs.getString("SELECTED_PROFILE_NAME", null);

        TextView searchingFor = findViewById(R.id.tv_searching_for);
        if (selectedProfileName != null) {
            searchingFor.setText("searching for " + selectedProfileName);
            searchingFor.setVisibility(View.VISIBLE);
        } else {
            searchingFor.setVisibility(View.GONE);
        }
    }
}
