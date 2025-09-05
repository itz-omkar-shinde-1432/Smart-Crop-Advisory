package com.example.smartcrop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android:widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartcrop.R;
import com.example.smartcrop.models.FarmerProfile;
import com.example.smartcrop.viewmodels.ProfileViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Arrays;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    
    private EditText etFarmerName;
    private EditText etLocation;
    private EditText etPhone;
    private Spinner spinnerLanguage;
    private Spinner spinnerCrops;
    private Button btnUpdateProfile;
    
    private ProfileViewModel profileViewModel;
    private FarmerProfile currentProfile;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        initViews();
        setupSpinners();
        setupViewModel();
        setupClickListeners();
        
        getSupportActionBar().setTitle(getString(R.string.my_profile));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        loadProfile();
    }
    
    private void initViews() {
        etFarmerName = findViewById(R.id.et_farmer_name);
        etLocation = findViewById(R.id.et_location);
        etPhone = findViewById(R.id.et_phone);
        spinnerLanguage = findViewById(R.id.spinner_language);
        spinnerCrops = findViewById(R.id.spinner_crops);
        btnUpdateProfile = findViewById(R.id.btn_update_profile);
        
        // Phone field is read-only
        etPhone.setEnabled(false);
    }
    
    private void setupSpinners() {
        List<String> languages = Arrays.asList("English", "हिंदी (Hindi)", "ਪੰਜਾਬੀ (Punjabi)");
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_dropdown_item, languages);
        spinnerLanguage.setAdapter(languageAdapter);
        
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
        
        profileViewModel.getProfile().observe(this, profile -> {
            if (profile != null) {
                currentProfile = profile;
                populateFields(profile);
            }
        });
        
        profileViewModel.getSaveResult().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            }
        });
        
        profileViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupClickListeners() {
        btnUpdateProfile.setOnClickListener(v -> updateProfile());
    }
    
    private void loadProfile() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        profileViewModel.loadProfile(userId);
    }
    
    private void populateFields(FarmerProfile profile) {
        etFarmerName.setText(profile.getName());
        etLocation.setText(profile.getLocation());
        etPhone.setText(profile.getPhone());
        
        // Set spinner selections
        if (profile.getPreferredLanguage() != null) {
            ArrayAdapter<String> languageAdapter = (ArrayAdapter<String>) spinnerLanguage.getAdapter();
            int languagePosition = languageAdapter.getPosition(profile.getPreferredLanguage());
            if (languagePosition >= 0) {
                spinnerLanguage.setSelection(languagePosition);
            }
        }
        
        if (profile.getPrimaryCrops() != null) {
            ArrayAdapter<String> cropsAdapter = (ArrayAdapter<String>) spinnerCrops.getAdapter();
            int cropsPosition = cropsAdapter.getPosition(profile.getPrimaryCrops());
            if (cropsPosition >= 0) {
                spinnerCrops.setSelection(cropsPosition);
            }
        }
    }
    
    private void updateProfile() {
        if (currentProfile == null) return;
        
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
        
        currentProfile.setName(name);
        currentProfile.setLocation(location);
        currentProfile.setPreferredLanguage(language);
        currentProfile.setPrimaryCrops(crops);
        
        profileViewModel.updateProfile(currentProfile);
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.profile_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menu_logout:
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}