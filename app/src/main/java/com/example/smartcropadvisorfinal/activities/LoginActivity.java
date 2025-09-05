package com.example.smartcrop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartcrop.R;
import com.example.smartcrop.viewmodels.AuthViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etPhoneNumber;
    private EditText etOtp;
    private Button btnSendOtp;
    private Button btnVerifyOtp;
    private ProgressBar progressBar;

    private AuthViewModel authViewModel;
    private String verificationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Check if user is already logged in
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        initViews();
        setupViewModel();
        setupClickListeners();
    }

    private void initViews() {
        etPhoneNumber = findViewById(R.id.et_phone_number);
        etOtp = findViewById(R.id.et_otp);
        btnSendOtp = findViewById(R.id.btn_send_otp);
        btnVerifyOtp = findViewById(R.id.btn_verify_otp);
        progressBar = findViewById(R.id.progress_bar);

        // Initially hide OTP verification UI
        etOtp.setVisibility(View.GONE);
        btnVerifyOtp.setVisibility(View.GONE);
    }

    private void setupViewModel() {
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        authViewModel.getVerificationId().observe(this, id -> {
            if (id != null) {
                this.verificationId = id;
                showOtpVerificationUI();
            }
        });

        authViewModel.getAuthResult().observe(this, isSuccess -> {
            progressBar.setVisibility(View.GONE);
            if (isSuccess) {
                // Check if user profile is complete
                Intent intent = new Intent(this, ProfileSetupActivity.class);
                startActivity(intent);
                finish();
            }
        });

        authViewModel.getErrorMessage().observe(this, error -> {
            progressBar.setVisibility(View.GONE);
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupClickListeners() {
        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnVerifyOtp.setOnClickListener(v -> verifyOtp());
    }

    private void sendOtp() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();

        if (TextUtils.isEmpty(phoneNumber)) {
            etPhoneNumber.setError(getString(R.string.error_phone_required));
            return;
        }

        if (phoneNumber.length() != 10) {
            etPhoneNumber.setError(getString(R.string.error_phone_invalid));
            return;
        }

        // Format phone number for Firebase (+91 prefix)
        String formattedPhone = "+91" + phoneNumber;

        progressBar.setVisibility(View.VISIBLE);
        authViewModel.sendOtp(formattedPhone, this);
    }

    private void verifyOtp() {
        String otp = etOtp.getText().toString().trim();

        if (TextUtils.isEmpty(otp)) {
            etOtp.setError(getString(R.string.error_otp_required));
            return;
        }

        if (otp.length() != 6) {
            etOtp.setError(getString(R.string.error_otp_invalid));
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        authViewModel.verifyOtp(verificationId, otp);
    }

    private void showOtpVerificationUI() {
        etOtp.setVisibility(View.VISIBLE);
        btnVerifyOtp.setVisibility(View.VISIBLE);
        btnSendOtp.setText(getString(R.string.resend_otp));

        Toast.makeText(this, getString(R.string.otp_sent), Toast.LENGTH_SHORT).show();
    }
}