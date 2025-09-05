package com.example.smartcrop.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartcrop.models.MarketPrice;
import com.example.smartcrop.repositories.MarketRepository;

import java.util.List;

public class MarketViewModel extends ViewModel {
    
    private MarketRepository marketRepository;
    private MutableLiveData<List<MarketPrice>> marketPrices = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    public MarketViewModel() {
        marketRepository = new MarketRepository();
        isLoading.setValue(false);
    }
    
    public void loadMarketPrices() {
        isLoading.setValue(true);
        
        marketRepository.getMarketPrices(new MarketRepository.MarketCallback() {
            @Override
            public void onSuccess(List<MarketPrice> prices) {
                marketPrices.setValue(prices);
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
    public LiveData<List<MarketPrice>> getMarketPrices() { return marketPrices; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}