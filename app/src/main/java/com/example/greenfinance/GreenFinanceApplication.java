package com.example.greenfinance;

import android.app.Application;
import android.util.Log;
import com.example.greenfinance.common.util.SecurePreferences;

public class GreenFinanceApplication extends Application {
    private static final String TAG = "GreenFinanceApp";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Initializing Application");
        
        // 全局初始化安全存储
        try {
            SecurePreferences.init(this);
            Log.d(TAG, "SecurePreferences initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize SecurePreferences", e);
        }
    }
}
