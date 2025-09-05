package com.example.smartcrop.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartcrop.R;
import com.example.smartcrop.viewmodels.WeatherViewModel;

public class WeatherActivity extends AppCompatActivity {
    
    private TextView tvTemperature;
    private TextView tvDescription;
    private TextView tvHumidity;
    private TextView tvWindSpeed;
    private TextView tvFarmingAdvice;
    private ProgressBar progressBar;
    
    private WeatherViewModel weatherViewModel;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);
        
        initViews();
        setupViewModel();
        
        getSupportActionBar().setTitle(getString(R.string.weather_title));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        // Load weather data
        weatherViewModel.loadWeatherData();
    }
    
    private void initViews() {
        tvTemperature = findViewById(R.id.tv_temperature);
        tvDescription = findViewById(R.id.tv_description);
        tvHumidity = findViewById(R.id.tv_humidity);
        tvWindSpeed = findViewById(R.id.tv_wind_speed);
        tvFarmingAdvice = findViewById(R.id.tv_farming_advice);
        progressBar = findViewById(R.id.progress_bar);
    }
    
    private void setupViewModel() {
        weatherViewModel = new ViewModelProvider(this).get(WeatherViewModel.class);
        
        weatherViewModel.getWeatherData().observe(this, weatherData -> {
            if (weatherData != null) {
                tvTemperature.setText(weatherData.getTemperature() + "°C");
                tvDescription.setText(weatherData.getDescription());
                tvHumidity.setText("Humidity: " + weatherData.getHumidity() + "%");
                tvWindSpeed.setText("Wind: " + weatherData.getWindSpeed() + " km/h");
                tvFarmingAdvice.setText(weatherData.getFarmingAdvice());
            }
        });
        
        weatherViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
        
        weatherViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}