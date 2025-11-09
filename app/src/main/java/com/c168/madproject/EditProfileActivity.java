package com.c168.madproject;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private AppDatabase db;
    private ProfileDao profileDao;
    private int profileId = -1;
    private Profile profile;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_profiles);

        db = AppDatabase.getDatabase(getApplicationContext());
        profileDao = db.profileDao();

        if (getIntent().hasExtra("PROFILE_ID")) {
            profileId = getIntent().getIntExtra("PROFILE_ID", -1);
            loadProfile();
        } else {
            profile = new Profile();
        }

        Button saveButton = findViewById(R.id.btn_save_profile);
        saveButton.setOnClickListener(v -> saveProfile());
    }

    private void loadProfile() {
        new Thread(() -> {
            profile = profileDao.getProfileById(profileId);
            if (profile != null) {
                runOnUiThread(() -> {
                    EditText name = findViewById(R.id.et_name);
                    name.setText(profile.name);

                    // Height
                    EditText height = findViewById(R.id.et_height_value);
                    height.setText(String.valueOf(profile.height));
                    RadioGroup heightUnit = findViewById(R.id.rg_height_unit);
                    if ("in".equals(profile.heightUnit)) {
                        heightUnit.check(R.id.rb_height_in);
                    } else {
                        heightUnit.check(R.id.rb_height_cm);
                    }

                    // Hips
                    EditText hips = findViewById(R.id.et_hips_value);
                    hips.setText(String.valueOf(profile.hips));
                    RadioGroup hipsUnit = findViewById(R.id.rg_hips_unit);
                    if ("in".equals(profile.hipsUnit)) {
                        hipsUnit.check(R.id.rb_hips_in);
                    } else {
                        hipsUnit.check(R.id.rb_hips_cm);
                    }

                    // Waist
                    EditText waist = findViewById(R.id.et_waist_value);
                    waist.setText(String.valueOf(profile.waist));
                    RadioGroup waistUnit = findViewById(R.id.rg_waist_unit);
                    if ("in".equals(profile.waistUnit)) {
                        waistUnit.check(R.id.rb_waist_in);
                    } else {
                        waistUnit.check(R.id.rb_waist_cm);
                    }

                    // Inseam
                    EditText inseam = findViewById(R.id.et_inseam_value);
                    inseam.setText(String.valueOf(profile.inseam));
                    RadioGroup inseamUnit = findViewById(R.id.rg_inseam_unit);
                    if ("in".equals(profile.inseamUnit)) {
                        inseamUnit.check(R.id.rb_inseam_in);
                    } else {
                        inseamUnit.check(R.id.rb_inseam_cm);
                    }

                    // Bust
                    EditText bust = findViewById(R.id.et_bust_value);
                    bust.setText(String.valueOf(profile.bust));
                    RadioGroup bustUnit = findViewById(R.id.rg_bust_unit);
                    if ("in".equals(profile.bustUnit)) {
                        bustUnit.check(R.id.rb_bust_in);
                    } else {
                        bustUnit.check(R.id.rb_bust_cm);
                    }

                    // Underbust
                    EditText underbust = findViewById(R.id.et_underbust_value);
                    underbust.setText(String.valueOf(profile.underbust));
                    RadioGroup underbustUnit = findViewById(R.id.rg_underbust_unit);
                    if ("in".equals(profile.underbustUnit)) {
                        underbustUnit.check(R.id.rb_underbust_in);
                    } else {
                        underbustUnit.check(R.id.rb_underbust_cm);
                    }

                    // Foot length
                    EditText footLength = findViewById(R.id.et_foot_length_value);
                    footLength.setText(String.valueOf(profile.footLength));
                    RadioGroup footLengthUnit = findViewById(R.id.rg_foot_length_unit);
                    if ("in".equals(profile.footLengthUnit)) {
                        footLengthUnit.check(R.id.rb_foot_length_in);
                    } else {
                        footLengthUnit.check(R.id.rb_foot_length_cm);
                    }

                    // Foot width
                    EditText footWidth = findViewById(R.id.et_foot_width_value);
                    footWidth.setText(String.valueOf(profile.footWidth));
                    RadioGroup footWidthUnit = findViewById(R.id.rg_foot_width_unit);
                    if ("in".equals(profile.footWidthUnit)) {
                        footWidthUnit.check(R.id.rb_foot_width_in);
                    } else {
                        footWidthUnit.check(R.id.rb_foot_width_cm);
                    }
                });
            }
        }).start();
    }

    private void saveProfile() {
        new Thread(() -> {
            EditText name = findViewById(R.id.et_name);
            profile.name = name.getText().toString();

            // Height
            EditText heightEditText = findViewById(R.id.et_height_value);
            if (!TextUtils.isEmpty(heightEditText.getText())) {
                float height = Float.parseFloat(heightEditText.getText().toString());
                RadioGroup heightUnitGroup = findViewById(R.id.rg_height_unit);
                int selectedHeightUnitId = heightUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedHeightUnit = findViewById(selectedHeightUnitId);
                if ("cm".equalsIgnoreCase(selectedHeightUnit.getText().toString())) {
                    height = MeasurementConverter.cmToInches(height);
                }
                profile.height = height;
                profile.heightUnit = "in";
            }

            // Hips
            EditText hipsEditText = findViewById(R.id.et_hips_value);
            if (!TextUtils.isEmpty(hipsEditText.getText())) {
                float hips = Float.parseFloat(hipsEditText.getText().toString());
                RadioGroup hipsUnitGroup = findViewById(R.id.rg_hips_unit);
                int selectedHipsUnitId = hipsUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedHipsUnit = findViewById(selectedHipsUnitId);
                if ("cm".equalsIgnoreCase(selectedHipsUnit.getText().toString())) {
                    hips = MeasurementConverter.cmToInches(hips);
                }
                profile.hips = hips;
                profile.hipsUnit = "in";
            }

            // Waist
            EditText waistEditText = findViewById(R.id.et_waist_value);
            if (!TextUtils.isEmpty(waistEditText.getText())) {
                float waist = Float.parseFloat(waistEditText.getText().toString());
                RadioGroup waistUnitGroup = findViewById(R.id.rg_waist_unit);
                int selectedWaistUnitId = waistUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedWaistUnit = findViewById(selectedWaistUnitId);
                if ("cm".equalsIgnoreCase(selectedWaistUnit.getText().toString())) {
                    waist = MeasurementConverter.cmToInches(waist);
                }
                profile.waist = waist;
                profile.waistUnit = "in";
            }

            // Inseam
            EditText inseamEditText = findViewById(R.id.et_inseam_value);
            if (!TextUtils.isEmpty(inseamEditText.getText())) {
                float inseam = Float.parseFloat(inseamEditText.getText().toString());
                RadioGroup inseamUnitGroup = findViewById(R.id.rg_inseam_unit);
                int selectedInseamUnitId = inseamUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedInseamUnit = findViewById(selectedInseamUnitId);
                if ("cm".equalsIgnoreCase(selectedInseamUnit.getText().toString())) {
                    inseam = MeasurementConverter.cmToInches(inseam);
                }
                profile.inseam = inseam;
                profile.inseamUnit = "in";
            }

            // Bust
            EditText bustEditText = findViewById(R.id.et_bust_value);
            if (!TextUtils.isEmpty(bustEditText.getText())) {
                float bust = Float.parseFloat(bustEditText.getText().toString());
                RadioGroup bustUnitGroup = findViewById(R.id.rg_bust_unit);
                int selectedBustUnitId = bustUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedBustUnit = findViewById(selectedBustUnitId);
                if ("cm".equalsIgnoreCase(selectedBustUnit.getText().toString())) {
                    bust = MeasurementConverter.cmToInches(bust);
                }
                profile.bust = bust;
                profile.bustUnit = "in";
            }

            // Underbust
            EditText underbustEditText = findViewById(R.id.et_underbust_value);
            if (!TextUtils.isEmpty(underbustEditText.getText())) {
                float underbust = Float.parseFloat(underbustEditText.getText().toString());
                RadioGroup underbustUnitGroup = findViewById(R.id.rg_underbust_unit);
                int selectedUnderbustUnitId = underbustUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedUnderbustUnit = findViewById(selectedUnderbustUnitId);
                if ("cm".equalsIgnoreCase(selectedUnderbustUnit.getText().toString())) {
                    underbust = MeasurementConverter.cmToInches(underbust);
                }
                profile.underbust = underbust;
                profile.underbustUnit = "in";
            }

            // Foot length
            EditText footLengthEditText = findViewById(R.id.et_foot_length_value);
            if (!TextUtils.isEmpty(footLengthEditText.getText())) {
                float footLength = Float.parseFloat(footLengthEditText.getText().toString());
                RadioGroup footLengthUnitGroup = findViewById(R.id.rg_foot_length_unit);
                int selectedFootLengthUnitId = footLengthUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedFootLengthUnit = findViewById(selectedFootLengthUnitId);
                if ("cm".equalsIgnoreCase(selectedFootLengthUnit.getText().toString())) {
                    footLength = MeasurementConverter.cmToInches(footLength);
                }
                profile.footLength = footLength;
                profile.footLengthUnit = "in";
            }

            // Foot width
            EditText footWidthEditText = findViewById(R.id.et_foot_width_value);
            if (!TextUtils.isEmpty(footWidthEditText.getText())) {
                float footWidth = Float.parseFloat(footWidthEditText.getText().toString());
                RadioGroup footWidthUnitGroup = findViewById(R.id.rg_foot_width_unit);
                int selectedFootWidthUnitId = footWidthUnitGroup.getCheckedRadioButtonId();
                RadioButton selectedFootWidthUnit = findViewById(selectedFootWidthUnitId);
                if ("cm".equalsIgnoreCase(selectedFootWidthUnit.getText().toString())) {
                    footWidth = MeasurementConverter.cmToInches(footWidth);
                }
                profile.footWidth = footWidth;
                profile.footWidthUnit = "in";
            }

            if (profileId == -1) {
                profileDao.insert(profile);
            } else {
                profileDao.update(profile);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show();
                finish(); // Close the activity and go back to the list
            });

        }).start();
    }
}
