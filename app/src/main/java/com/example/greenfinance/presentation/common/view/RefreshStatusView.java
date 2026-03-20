package com.example.greenfinance.presentation.common.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.greenfinance.R;

/**
 * 刷新状态可视化组件
 * 提供加载中、失败重试、空数据三种状态交互
 */
public class RefreshStatusView extends FrameLayout {
    
    private View layoutLoading;
    private View layoutError;
    private View layoutEmpty;
    
    private ProgressBar progressBar;
    private TextView tvError;
    private TextView tvEmpty;
    private View btnRetry;

    private OnRetryListener retryListener;

    public interface OnRetryListener {
        void onRetry();
    }

    public RefreshStatusView(@NonNull Context context) {
        this(context, null);
    }

    public RefreshStatusView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.view_refresh_status, this, true);
        
        layoutLoading = findViewById(R.id.layout_loading);
        layoutError = findViewById(R.id.layout_error);
        layoutEmpty = findViewById(R.id.layout_empty);
        
        progressBar = findViewById(R.id.progress_bar);
        tvError = findViewById(R.id.tv_error_msg);
        tvEmpty = findViewById(R.id.tv_empty_msg);
        btnRetry = findViewById(R.id.btn_retry);
        
        btnRetry.setOnClickListener(v -> {
            if (retryListener != null) {
                showLoading();
                retryListener.onRetry();
            }
        });
        
        showNone();
    }

    public void setOnRetryListener(OnRetryListener listener) {
        this.retryListener = listener;
    }

    public void showLoading() {
        layoutLoading.setVisibility(VISIBLE);
        layoutError.setVisibility(GONE);
        layoutEmpty.setVisibility(GONE);
    }

    public void showError(String msg) {
        layoutLoading.setVisibility(GONE);
        layoutError.setVisibility(VISIBLE);
        layoutEmpty.setVisibility(GONE);
        if (msg != null && !msg.isEmpty()) {
            tvError.setText(msg);
        }
    }

    public void showEmpty(String msg) {
        layoutLoading.setVisibility(GONE);
        layoutError.setVisibility(GONE);
        layoutEmpty.setVisibility(VISIBLE);
        if (msg != null && !msg.isEmpty()) {
            tvEmpty.setText(msg);
        }
    }

    public void showNone() {
        layoutLoading.setVisibility(GONE);
        layoutError.setVisibility(GONE);
        layoutEmpty.setVisibility(GONE);
    }
}
