package com.example.smartcrop.viewmodels;

import android.app.Activity;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartcrop.repositories.AuthRepository;
import com.google.firebase.auth.PhoneAuthCredential;

public class AuthViewModel extends ViewModel {
    
    private AuthRepository authRepository;
    private MutableLiveData<String> verificationId = new MutableLiveData<>();
    private MutableLiveData<Boolean> authResult = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    public AuthViewModel() {
        authRepository = new AuthRepository();
    }
    
    public void sendOtp(String phoneNumber, Activity activity) {
        authRepository.sendOtp(phoneNumber, activity, new AuthRepository.OtpCallback() {
            @Override
            public void onOtpSent(String verificationId) {
                AuthViewModel.this.verificationId.setValue(verificationId);
            }
            
            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
            }
            
            @Override
            public void onAutoVerificationCompleted(PhoneAuthCredential credential) {
                // Auto verification completed, sign in directly
                authRepository.signInWithCredential(credential, new AuthRepository.AuthCallback() {
                    @Override
                    public void onSuccess() {
                        authResult.setValue(true);
                    }
                    
                    @Override
                    public void onError(String error) {
                        errorMessage.setValue(error);
                    }
                });
            }
        });
    }
    
    public void verifyOtp(String verificationId, String otp) {
        authRepository.verifyOtp(verificationId, otp, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                authResult.setValue(true);
            }
            
            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
            }
        });
    }
    
    // Getters for LiveData
    public MutableLiveData<String> getVerificationId() { return verificationId; }
    public MutableLiveData<Boolean> getAuthResult() { return authResult; }
    public MutableLiveData<String> getErrorMessage() { return errorMessage; }
}