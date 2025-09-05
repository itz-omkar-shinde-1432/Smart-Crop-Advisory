package com.example.smartcrop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartcrop.R;
import com.example.smartcrop.models.FarmerProfile;
import com.example.smartcrop.viewmodels.ProfileViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Arrays;
import java.util.List;

public class ProfileSetupActivity extends AppCompatActivity {
    
    private EditText etFarmerName;
    private EditText etLocation;
    private Spinner spinnerLanguage;
    private Spinner spinnerCrops;
    private Button btnSaveProfile;
    
    private ProfileViewModel profileViewModel;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);
        
        initViews();
        setupSpinners();
        setupViewModel();
        setupClickListeners();
        
        getSupportActionBar().setTitle(getString(R.string.profile_setup_title));
    }
    
    private void initViews() {
        etFarmerName = findViewById(R.id.et_farmer_name);
        etLocation = findViewById(R.id.et_location);
        spinnerLanguage = findViewById(R.id.spinner_language);
        spinnerCrops = findViewById(R.id.spinner_crops);
        btnSaveProfile = findViewById(R.id.btn_save_profile);
    }
    
    private void setupSpinners() {
        // Language spinner
        List<String> languages = Arrays.asList("English", "हिंदी (Hindi)", "ਪੰਜਾਬੀ (Punjabi)");
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_dropdown_item, languages);
        spinnerLanguage.setAdapter(languageAdapter);
        
        // Crops spinner
        List<String> crops = Arrays.asList(
            "Wheat (गेहूं)", "Rice (चावल)", "Cotton (कपास)", 
            "Sugarcane (गन्ना)", "Maize (मक्का)", "Potato (आलू)",
            "Tomato (टमाटर)", "Onion (प्याज)", "Other"
        );
        ArrayAdapter<String> cropsAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, crops);
        spinnerCrops.setAdapter(cropsAdapter);
    }
    
    private void setupViewModel() {
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        profileViewModel.getSaveResult().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            }
        });
        
        profileViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupClickListeners() {
        btnSaveProfile.setOnClickListener(v -> saveProfile());
    }
    
    private void saveProfile() {
        String name = etFarmerName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String language = spinnerLanguage.getSelectedItem().toString();
        String crops = spinnerCrops.getSelectedItem().toString();
        
        if (name.isEmpty()) {
            etFarmerName.setError("Name is required");
            return;
        }
        
        if (location.isEmpty()) {
            etLocation.setError("Location is required");
            return;
        }
        
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String phone = FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber();
        
        FarmerProfile profile = new FarmerProfile();
        profile.setUid(userId);
        profile.setName(name);
        profile.setPhone(phone);
        profile.setLocation(location);
        profile.setPreferredLanguage(language);
        profile.setPrimaryCrops(crops);
        
        profileViewModel.saveProfile(profile);
    }
}