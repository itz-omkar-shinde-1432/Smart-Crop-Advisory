package com.example.smartcrop.repositories;

import android.app.Activity;
import androidx.annotation.NonNull;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class AuthRepository {
    
    private FirebaseAuth firebaseAuth;
    
    public AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
    }
    
    public interface OtpCallback {
        void onOtpSent(String verificationId);
        void onError(String error);
        void onAutoVerificationCompleted(PhoneAuthCredential credential);
    }
    
    public interface AuthCallback {
        void onSuccess();
        void onError(String error);
    }
    
    public void sendOtp(String phoneNumber, Activity activity, OtpCallback callback) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        callback.onAutoVerificationCompleted(credential);
                    }
                    
                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        callback.onError("Verification failed: " + e.getMessage());
                    }
                    
                    @Override
                    public void onCodeSent(@NonNull String verificationId,
                                         @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        callback.onOtpSent(verificationId);
                    }
                })
                .build();
        
        PhoneAuthProvider.verifyPhoneNumber(options);
    }
    
    public void verifyOtp(String verificationId, String otp, AuthCallback callback) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        signInWithCredential(credential, callback);
    }
    
    public void signInWithCredential(PhoneAuthCredential credential, AuthCallback callback) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onError("Authentication failed: " + 
                            (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                    }
                });
    }
}