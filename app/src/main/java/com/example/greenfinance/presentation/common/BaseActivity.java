package com.example.greenfinance.presentation.common;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewbinding.ViewBinding;

public abstract class BaseActivity<VB extends ViewBinding, VM extends BaseViewModel> extends AppCompatActivity {

    protected VB binding;
    protected VM viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = inflateBinding();
        setContentView(binding.getRoot());
        
        viewModel = new ViewModelProvider(this).get(getViewModelClass());
        
        initViews();
        setupListeners();
        observeViewModel();
    }

    protected abstract VB inflateBinding();
    protected abstract Class<VM> getViewModelClass();
    
    protected void initViews() {}
    protected void setupListeners() {}
    protected void observeViewModel() {
        viewModel.loading.observe(this, loading -> onLoadingChanged(loading != null && loading));
        viewModel.error.observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                onErrorMessage(error);
            }
        });
    }

    protected void onLoadingChanged(boolean loading) {
    }

    protected void onErrorMessage(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }
}
