package com.example.greenfinance.presentation.common.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.viewbinding.ViewBinding;

import com.example.greenfinance.common.event.RefreshManager;

/**
 * 基础刷新Fragment
 * 实现生命周期感知的智能刷新策略，避免重复刷新与内存泄漏
 */
public abstract class BaseRefreshFragment<VB extends ViewBinding> extends Fragment {

    protected VB binding;
    private long lastRefreshTimestamp = 0L;
    private static final long REFRESH_INTERVAL = 1000L; // 1秒最小刷新间隔

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = inflateBinding(inflater, container);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews();
        setupRefreshSignals();
    }

    protected abstract VB inflateBinding(LayoutInflater inflater, ViewGroup container);

    protected abstract void initViews();

    protected abstract void onRefresh();

    protected abstract String[] getRefreshScopes();

    /**
     * 设置刷新信号监听
     * 自动处理生命周期感知的刷新逻辑
     */
    private void setupRefreshSignals() {
        String[] scopes = getRefreshScopes();
        if (scopes == null) return;

        for (String scope : scopes) {
            RefreshManager.getInstance().getSignal(scope).observe(getViewLifecycleOwner(), signal -> {
                if (signal == null) return;
                
                // 智能刷新策略：
                // 1. 仅在页面处于活跃状态时执行刷新
                // 2. 避免短时间内的重复刷新
                // 3. 如果当前不活跃，标记需要在下次 resume 时刷新 (可选)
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
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // 避免内存泄漏
    }
}
