package com.c168.madproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class UserProfilesActivity extends AppCompatActivity {

    private AppDatabase db;
    private ProfileDao profileDao;
    private ProfileAdapter adapter;
    private RecyclerView rvProfiles;
    private List<Profile> profiles = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_profiles);

        db = AppDatabase.getDatabase(getApplicationContext());
        profileDao = db.profileDao();

        rvProfiles = findViewById(R.id.rv_profiles);
        rvProfiles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProfileAdapter(this, profiles, profileDao);
        rvProfiles.setAdapter(adapter);

        Button createNewProfileButton = findViewById(R.id.btn_create_new_profile);
        createNewProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(UserProfilesActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfiles();
    }

    private void loadProfiles() {
        new Thread(() -> {
            List<Profile> updatedProfiles = profileDao.getAllProfiles();
            runOnUiThread(() -> {
                profiles.clear();
                profiles.addAll(updatedProfiles);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }
}
