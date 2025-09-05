package com.example.smartcrop.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcrop.R;
import com.example.smartcrop.adapters.MarketPriceAdapter;
import com.example.smartcrop.viewmodels.MarketViewModel;

import java.util.ArrayList;

public class MarketActivity extends AppCompatActivity {
    
    private SearchView searchView;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private MarketPriceAdapter adapter;
    
    private MarketViewModel marketViewModel;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_market);
        
        initViews();
        setupRecyclerView();
        setupViewModel();
        setupSearchView();
        
        getSupportActionBar().setTitle(getString(R.string.market_title));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        // Load market data
        marketViewModel.loadMarketPrices();
    }
    
    private void initViews() {
        searchView = findViewById(R.id.search_view);
        recyclerView = findViewById(R.id.rv_market_prices);
        progressBar = findViewById(R.id.progress_bar);
    }
    
    private void setupRecyclerView() {
        adapter = new MarketPriceAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    
    private void setupViewModel() {
        marketViewModel = new ViewModelProvider(this).get(MarketViewModel.class);
        
        marketViewModel.getMarketPrices().observe(this, prices -> {
            if (prices != null) {
                adapter.updatePrices(prices);
            }
        });
        
        marketViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
        
        marketViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return false;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return false;
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}