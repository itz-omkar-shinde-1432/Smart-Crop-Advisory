package com.example.smartcrop.viewmodels;

import android.graphics.Bitmap;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartcrop.models.PestDetectionResult;
import com.example.smartcrop.repositories.PestDetectionRepository;
import com.example.smartcrop.utils.TFLiteHelper;

public class PestDetectionViewModel extends ViewModel {
    
    private PestDetectionRepository repository;
    private MutableLiveData<PestDetectionResult> detectionResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    public PestDetectionViewModel() {
        repository = new PestDetectionRepository();
        isLoading.setValue(false);
    }
    
    public void detectPest(Bitmap imageBitmap, TFLiteHelper tfliteHelper) {
        isLoading.setValue(true);
        
        repository.detectPest(imageBitmap, tfliteHelper, new PestDetectionRepository.DetectionCallback() {
            @Override
            public void onSuccess(PestDetectionResult result) {
                detectionResult.setValue(result);
                isLoading.setValue(false);
            }
            
            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                isLoading.setValue(false);
            }
        });
    }
    
    // Getters
    public LiveData<PestDetectionResult> getDetectionResult() { return detectionResult; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}