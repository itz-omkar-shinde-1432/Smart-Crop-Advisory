package com.example.smartcrop.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartcrop.models.WeatherData;
import com.example.smartcrop.repositories.WeatherRepository;

public class WeatherViewModel extends ViewModel {
    
    private WeatherRepository weatherRepository;
    private MutableLiveData<WeatherData> weatherData = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    public WeatherViewModel() {
        weatherRepository = new WeatherRepository();
        isLoading.setValue(false);
    }
    
    public void loadWeatherData() {
        isLoading.setValue(true);
        
        weatherRepository.getCurrentWeather(new WeatherRepository.WeatherCallback() {
            @Override
            public void onSuccess(WeatherData data) {
                weatherData.setValue(data);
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
    public LiveData<WeatherData> getWeatherData() { return weatherData; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}