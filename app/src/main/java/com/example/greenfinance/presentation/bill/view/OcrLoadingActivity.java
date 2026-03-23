package com.example.greenfinance.presentation.bill.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.greenfinance.R;
import com.example.greenfinance.common.event.OcrResultBus;
import com.example.greenfinance.data.remote.api.ApiClient;

/**
 * OCR 识别等待界面
 * 在 FloatingCaptureService 完成识别期间展示，并将识别结果跳转到确认界面
 */
public class OcrLoadingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr_loading);

        // 设置全屏沉浸
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        // 保持屏幕常亮以确保识别完成
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // 重置识别结果总线
        OcrResultBus.clear();

        // 监听识别结果
        OcrResultBus.result().observe(this, bills -> {
            if (bills != null && !bills.isEmpty()) {
                String billsJson = ApiClient.getGson().toJson(bills);
                Intent intent = new Intent(this, OcrResultConfirmActivity.class);
                intent.putExtra(OcrResultConfirmActivity.EXTRA_BILL_JSON, billsJson);
                startActivity(intent);
                finish();
            }
        });

        // 监听识别错误
        OcrResultBus.error().observe(this, msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // 注册返回键回调以替代已过时的 onBackPressed()
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // 正在识别中，提示用户等待或清理总线后退出
                OcrResultBus.clear();
                finish();
            }
        });
    }
}
