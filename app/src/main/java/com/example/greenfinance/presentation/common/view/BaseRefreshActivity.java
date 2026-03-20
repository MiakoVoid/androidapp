package com.example.greenfinance.presentation.common.view;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Lifecycle;
import androidx.viewbinding.ViewBinding;

import com.example.greenfinance.common.event.RefreshManager;

/**
 * 基础刷新Activity
 * 实现生命周期感知的智能刷新策略
 */
public abstract class BaseRefreshActivity<VB extends ViewBinding> extends AppCompatActivity {

    protected VB binding;
    private long lastRefreshTimestamp = 0L;
    private static final long REFRESH_INTERVAL = 1000L;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = inflateBinding(getLayoutInflater());
        setContentView(binding.getRoot());
        
        initViews();
        setupRefreshSignals();
    }

    protected abstract VB inflateBinding(LayoutInflater inflater);

    protected abstract void initViews();

    protected abstract void onRefresh();

    protected abstract String[] getRefreshScopes();

    private void setupRefreshSignals() {
        String[] scopes = getRefreshScopes();
        if (scopes == null) return;

        for (String scope : scopes) {
            RefreshManager.getInstance().getSignal(scope).observe(this, signal -> {
                if (signal == null) return;
                
                if (getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
                    long current = System.currentTimeMillis();
                    if (current - lastRefreshTimestamp >= REFRESH_INTERVAL) {
                        lastRefreshTimestamp = current;
                        onRefresh();
                    }
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
